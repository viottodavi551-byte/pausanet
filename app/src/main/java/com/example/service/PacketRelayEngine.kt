package com.example.service

import android.net.VpnService
import android.os.Process
import android.os.SystemClock
import com.example.data.RuntimeStateHolder
import com.example.model.DirectionRule
import com.example.model.LiveTrafficStats
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.FileDescriptor
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.nio.ByteBuffer
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random

/**
 * High-priority local IPv4 packet relay enabling independent Upload & Download
 * cutting, packet loss, added latency, and pulse gating per selected app without root.
 */
class PacketRelayEngine(
    private val vpnService: VpnService,
    private val tunnelFd: FileDescriptor,
    private val highPriority: Boolean,
    private val ruleProvider: () -> Pair<DirectionRule, DirectionRule>
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val running = AtomicBoolean(true)
    private val writeLock = Any()

    private val outputStream = FileOutputStream(tunnelFd)
    private val udpSessions = ConcurrentHashMap<FlowKey, UdpSession>()
    private val tcpSessions = ConcurrentHashMap<FlowKey, TcpSession>()

    private val upForwarded = AtomicLong(0L)
    private val upDropped = AtomicLong(0L)
    private val downForwarded = AtomicLong(0L)
    private val downDropped = AtomicLong(0L)
    private val upBytesWindow = AtomicLong(0L)
    private val downBytesWindow = AtomicLong(0L)

    private var readerThread: Thread? = null
    private var statsJob: Job? = null
    private var cleanupJob: Job? = null

    fun start() {
        readerThread = Thread({
            if (highPriority) {
                runCatching { Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_DISPLAY) }
            }
            readLoop()
        }, "PausaNet-TunReader").apply {
            priority = if (highPriority) Thread.MAX_PRIORITY else Thread.NORM_PRIORITY
            isDaemon = true
            start()
        }

        statsJob = scope.launch {
            var lastTick = SystemClock.elapsedRealtime()
            while (isActive && running.get()) {
                delay(450L)
                val now = SystemClock.elapsedRealtime()
                val elapsedSec = ((now - lastTick).coerceAtLeast(1L)) / 1000.0
                lastTick = now
                val upWin = upBytesWindow.getAndSet(0L)
                val downWin = downBytesWindow.getAndSet(0L)
                val upRate = (upWin / elapsedSec).toLong()
                val downRate = (downWin / elapsedSec).toLong()
                RuntimeStateHolder.updateRuntime { state ->
                    state.copy(
                        sessionBytesTransferred = state.sessionBytesTransferred + upWin + downWin,
                        stats = LiveTrafficStats(
                            upPacketsForwarded = upForwarded.get(),
                            upPacketsDropped = upDropped.get(),
                            downPacketsForwarded = downForwarded.get(),
                            downPacketsDropped = downDropped.get(),
                            upBytesPerSec = upRate,
                            downBytesPerSec = downRate
                        )
                    )
                }
            }
        }

        cleanupJob = scope.launch {
            while (isActive && running.get()) {
                delay(5000L)
                val now = SystemClock.elapsedRealtime()
                udpSessions.entries.removeIf { (_, session) ->
                    if (now - session.lastActiveMs > 30_000L) {
                        session.close()
                        true
                    } else false
                }
                tcpSessions.entries.removeIf { (_, session) ->
                    if (!session.alive || now - session.lastActiveMs > 60_000L) {
                        session.close()
                        true
                    } else false
                }
            }
        }
    }

    fun stop() {
        if (!running.getAndSet(false)) return
        statsJob?.cancel()
        cleanupJob?.cancel()
        readerThread?.interrupt()
        readerThread = null
        udpSessions.values.forEach { it.close() }
        udpSessions.clear()
        tcpSessions.values.forEach { it.close() }
        tcpSessions.clear()
        runCatching { outputStream.close() }
        scope.cancel()
        RuntimeStateHolder.updateRuntime {
            it.copy(stats = LiveTrafficStats())
        }
    }

    private fun readLoop() {
        val directBuf = ByteBuffer.allocateDirect(32767)
        val packetCopy = ByteArray(32767)
        runCatching {
            FileInputStream(tunnelFd).use { input ->
                val channel = input.channel
                while (running.get() && !Thread.currentThread().isInterrupted) {
                    directBuf.clear()
                    val length = channel.read(directBuf)
                    if (length < 0) break
                    if (length == 0) continue

                    directBuf.flip()
                    directBuf.get(packetCopy, 0, length)
                    handleOutboundPacket(packetCopy, length)
                }
            }
        }
    }

    private fun handleOutboundPacket(raw: ByteArray, length: Int) {
        if (length < 20) return
        val version = (raw[0].toInt() ushr 4) and 0x0F
        val (upRule, downRule) = ruleProvider()

        // Fast-path: when cutting 100% in both directions, drop immediately without opening sockets
        if (upRule.cutAll && downRule.cutAll) {
            upDropped.incrementAndGet()
            return
        }

        if (version != 4) {
            // Non-IPv4 packets: drop when upload is cut or count as forwarded fallback
            if (upRule.cutAll) upDropped.incrementAndGet()
            return
        }

        val ihl = (raw[0].toInt() and 0x0F) * 4
        if (ihl < 20 || length < ihl) return
        val protocol = raw[9].toInt() and 0xFF
        val srcIp = readInt(raw, 12)
        val dstIp = readInt(raw, 16)

        when (protocol) {
            PROTO_UDP -> handleUdpOutbound(raw, length, ihl, srcIp, dstIp, upRule)
            PROTO_TCP -> handleTcpOutbound(raw, length, ihl, srcIp, dstIp, upRule)
            else -> {
                if (shouldDrop(upRule)) upDropped.incrementAndGet()
            }
        }
    }

    private fun handleUdpOutbound(
        raw: ByteArray,
        length: Int,
        ihl: Int,
        srcIp: Int,
        dstIp: Int,
        upRule: DirectionRule
    ) {
        if (length < ihl + 8) return
        val srcPort = readUShort(raw, ihl)
        val dstPort = readUShort(raw, ihl + 2)
        val payloadOffset = ihl + 8
        val payloadLen = (length - payloadOffset).coerceAtLeast(0)

        if (shouldDrop(upRule)) {
            upDropped.incrementAndGet()
            return
        }

        val key = FlowKey(srcIp, srcPort, dstIp, dstPort, PROTO_UDP)
        val payload = raw.copyOfRange(payloadOffset, payloadOffset + payloadLen)
        val session = udpSessions.getOrPut(key) {
            createUdpSession(key) ?: run {
                upDropped.incrementAndGet()
                return
            }
        }
        session.lastActiveMs = SystemClock.elapsedRealtime()

        val delayMs = upRule.delayMs.coerceIn(0, 800)
        if (delayMs > 0) {
            scope.launch {
                delay(delayMs.toLong())
                if (running.get() && session.send(payload)) {
                    upForwarded.incrementAndGet()
                    upBytesWindow.addAndGet(payload.size.toLong())
                }
            }
        } else {
            if (session.send(payload)) {
                upForwarded.incrementAndGet()
                upBytesWindow.addAndGet(payload.size.toLong())
            } else {
                upDropped.incrementAndGet()
            }
        }
    }

    private fun createUdpSession(key: FlowKey): UdpSession? {
        return runCatching {
            val socket = DatagramSocket()
            if (!vpnService.protect(socket)) {
                socket.close()
                return null
            }
            socket.soTimeout = 0
            val dstAddress = InetAddress.getByAddress(intToBytes(key.dstIp))
            val session = UdpSession(key, socket, dstAddress)
            scope.launch {
                if (highPriority) {
                    runCatching { Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_DISPLAY) }
                }
                val recvBuf = ByteArray(16384)
                val packet = DatagramPacket(recvBuf, recvBuf.size)
                runCatching {
                    while (running.get() && !socket.isClosed) {
                        socket.receive(packet)
                        session.lastActiveMs = SystemClock.elapsedRealtime()
                        val (_, downRule) = ruleProvider()
                        if (shouldDrop(downRule)) {
                            downDropped.incrementAndGet()
                            continue
                        }
                        val data = packet.data.copyOfRange(packet.offset, packet.offset + packet.length)
                        val tunPacket = buildUdpIpv4Packet(
                            srcIp = key.dstIp,
                            dstIp = key.srcIp,
                            srcPort = key.dstPort,
                            dstPort = key.srcPort,
                            payload = data
                        )
                        val delayMs = downRule.delayMs.coerceIn(0, 800)
                        if (delayMs > 0) {
                            scope.launch {
                                delay(delayMs.toLong())
                                if (running.get()) {
                                    writeTunPacket(tunPacket)
                                    downForwarded.incrementAndGet()
                                    downBytesWindow.addAndGet(data.size.toLong())
                                }
                            }
                        } else {
                            writeTunPacket(tunPacket)
                            downForwarded.incrementAndGet()
                            downBytesWindow.addAndGet(data.size.toLong())
                        }
                    }
                }
                session.close()
                udpSessions.remove(key)
            }
            session
        }.getOrNull()
    }

    private fun handleTcpOutbound(
        raw: ByteArray,
        length: Int,
        ihl: Int,
        srcIp: Int,
        dstIp: Int,
        upRule: DirectionRule
    ) {
        if (length < ihl + 20) return
        val srcPort = readUShort(raw, ihl)
        val dstPort = readUShort(raw, ihl + 2)
        val seq = readUInt(raw, ihl + 4)
        val dataOffset = ((raw[ihl + 12].toInt() ushr 4) and 0x0F) * 4
        if (length < ihl + dataOffset) return
        val flags = raw[ihl + 13].toInt() and 0xFF
        val payloadOffset = ihl + dataOffset
        val payloadLen = (length - payloadOffset).coerceAtLeast(0)

        val isSyn = (flags and TCP_SYN) != 0
        val isFin = (flags and TCP_FIN) != 0
        val isRst = (flags and TCP_RST) != 0

        val key = FlowKey(srcIp, srcPort, dstIp, dstPort, PROTO_TCP)

        if (isRst) {
            tcpSessions.remove(key)?.close()
            return
        }

        if (isSyn && !tcpSessions.containsKey(key)) {
            if (shouldDrop(upRule)) {
                upDropped.incrementAndGet()
                return
            }
            startTcpSession(key, seq)
            return
        }

        val session = tcpSessions[key] ?: return
        session.lastActiveMs = SystemClock.elapsedRealtime()

        if (payloadLen > 0) {
            if (shouldDrop(upRule)) {
                upDropped.incrementAndGet()
                return
            }
            val data = raw.copyOfRange(payloadOffset, payloadOffset + payloadLen)
            val delayMs = upRule.delayMs.coerceIn(0, 800)
            if (delayMs > 0) {
                scope.launch {
                    delay(delayMs.toLong())
                    if (running.get() && session.send(data, seq + payloadLen)) {
                        upForwarded.incrementAndGet()
                        upBytesWindow.addAndGet(data.size.toLong())
                    }
                }
            } else {
                if (session.send(data, seq + payloadLen)) {
                    upForwarded.incrementAndGet()
                    upBytesWindow.addAndGet(data.size.toLong())
                } else {
                    upDropped.incrementAndGet()
                }
            }
        }

        if (isFin) {
            val nextAck = seq + payloadLen + 1L
            session.clientNextSeq = nextAck
            writeTunPacket(
                buildTcpIpv4Packet(
                    srcIp = key.dstIp,
                    dstIp = key.srcIp,
                    srcPort = key.dstPort,
                    dstPort = key.srcPort,
                    seq = session.serverSeq,
                    ack = nextAck,
                    flags = TCP_FIN or TCP_ACK,
                    payload = EMPTY_BYTES
                )
            )
            tcpSessions.remove(key)?.close()
        }
    }

    private fun startTcpSession(key: FlowKey, clientSynSeq: Long) {
        val session = TcpSession(key, clientNextSeq = clientSynSeq + 1L)
        tcpSessions[key] = session

        scope.launch {
            runCatching {
                val socket = Socket()
                if (!vpnService.protect(socket)) {
                    socket.close()
                    session.close()
                    tcpSessions.remove(key)
                    return@launch
                }
                socket.tcpNoDelay = true
                val dstAddr = InetAddress.getByAddress(intToBytes(key.dstIp))
                socket.connect(InetSocketAddress(dstAddr, key.dstPort), 4000)
                session.attach(socket)

                // Reply SYN+ACK to client so handshake completes cleanly
                writeTunPacket(
                    buildTcpIpv4Packet(
                        srcIp = key.dstIp,
                        dstIp = key.srcIp,
                        srcPort = key.dstPort,
                        dstPort = key.srcPort,
                        seq = session.serverSeq,
                        ack = session.clientNextSeq,
                        flags = TCP_SYN or TCP_ACK,
                        payload = EMPTY_BYTES
                    )
                )
                session.serverSeq += 1L

                val input = socket.getInputStream()
                val buf = ByteArray(1400)
                while (running.get() && session.alive && !socket.isClosed) {
                    val read = input.read(buf)
                    if (read < 0) break
                    if (read == 0) continue
                    session.lastActiveMs = SystemClock.elapsedRealtime()
                    val (_, downRule) = ruleProvider()
                    if (shouldDrop(downRule)) {
                        downDropped.incrementAndGet()
                        continue
                    }
                    val data = buf.copyOfRange(0, read)
                    val seqToUse = session.serverSeq
                    session.serverSeq += read.toLong()
                    val tunPacket = buildTcpIpv4Packet(
                        srcIp = key.dstIp,
                        dstIp = key.srcIp,
                        srcPort = key.dstPort,
                        dstPort = key.srcPort,
                        seq = seqToUse,
                        ack = session.clientNextSeq,
                        flags = TCP_PSH or TCP_ACK,
                        payload = data
                    )
                    val delayMs = downRule.delayMs.coerceIn(0, 800)
                    if (delayMs > 0) {
                        scope.launch {
                            delay(delayMs.toLong())
                            if (running.get()) {
                                writeTunPacket(tunPacket)
                                downForwarded.incrementAndGet()
                                downBytesWindow.addAndGet(data.size.toLong())
                            }
                        }
                    } else {
                        writeTunPacket(tunPacket)
                        downForwarded.incrementAndGet()
                        downBytesWindow.addAndGet(data.size.toLong())
                    }
                }
            }.onFailure {
                // Send RST to close client socket cleanly if remote refused or timed out
                writeTunPacket(
                    buildTcpIpv4Packet(
                        srcIp = key.dstIp,
                        dstIp = key.srcIp,
                        srcPort = key.dstPort,
                        dstPort = key.srcPort,
                        seq = session.serverSeq,
                        ack = session.clientNextSeq,
                        flags = TCP_RST or TCP_ACK,
                        payload = EMPTY_BYTES
                    )
                )
            }
            session.close()
            tcpSessions.remove(key)
        }
    }

    private fun shouldDrop(rule: DirectionRule): Boolean {
        if (rule.cutAll) return true
        if (rule.pulseEnabled) {
            val onMs = rule.pulseOnMs.coerceAtLeast(100).toLong()
            val offMs = rule.pulseOffMs.coerceAtLeast(100).toLong()
            val phase = SystemClock.elapsedRealtime() % (onMs + offMs)
            if (phase >= onMs) return true
        }
        if (rule.lossPercent > 0 && Random.nextInt(100) < rule.lossPercent.coerceIn(0, 100)) {
            return true
        }
        return false
    }

    private fun writeTunPacket(packet: ByteArray) {
        synchronized(writeLock) {
            runCatching { outputStream.write(packet) }
        }
    }

    private fun sendAck(session: TcpSession) {
        writeTunPacket(
            buildTcpIpv4Packet(
                srcIp = session.key.dstIp,
                dstIp = session.key.srcIp,
                srcPort = session.key.dstPort,
                dstPort = session.key.srcPort,
                seq = session.serverSeq,
                ack = session.clientNextSeq,
                flags = TCP_ACK,
                payload = EMPTY_BYTES
            )
        )
    }

    private inner class UdpSession(
        val key: FlowKey,
        val socket: DatagramSocket,
        val dstAddress: InetAddress
    ) {
        @Volatile
        var lastActiveMs: Long = SystemClock.elapsedRealtime()

        fun send(payload: ByteArray): Boolean {
            return runCatching {
                val pkt = DatagramPacket(payload, payload.size, dstAddress, key.dstPort)
                socket.send(pkt)
                true
            }.getOrDefault(false)
        }

        fun close() {
            runCatching { socket.close() }
        }
    }

    private inner class TcpSession(
        val key: FlowKey,
        @Volatile var clientNextSeq: Long
    ) {
        @Volatile
        var serverSeq: Long = Random.nextLong(10_000L, 900_000L)
        @Volatile
        var lastActiveMs: Long = SystemClock.elapsedRealtime()
        @Volatile
        var alive: Boolean = true
        private var socket: Socket? = null

        fun attach(sock: Socket) {
            socket = sock
        }

        fun send(data: ByteArray, newClientAck: Long): Boolean {
            val sock = socket ?: return false
            return runCatching {
                sock.getOutputStream().write(data)
                sock.getOutputStream().flush()
                clientNextSeq = newClientAck
                sendAck(this)
                true
            }.getOrDefault(false)
        }

        fun close() {
            alive = false
            runCatching { socket?.close() }
            socket = null
        }
    }

    private data class FlowKey(
        val srcIp: Int,
        val srcPort: Int,
        val dstIp: Int,
        val dstPort: Int,
        val protocol: Int
    )

    companion object {
        private const val PROTO_TCP = 6
        private const val PROTO_UDP = 17
        private const val TCP_FIN = 0x01
        private const val TCP_SYN = 0x02
        private const val TCP_RST = 0x04
        private const val TCP_PSH = 0x08
        private const val TCP_ACK = 0x10
        private val EMPTY_BYTES = ByteArray(0)

        private fun readUShort(buf: ByteArray, off: Int): Int =
            ((buf[off].toInt() and 0xFF) shl 8) or (buf[off + 1].toInt() and 0xFF)

        private fun readInt(buf: ByteArray, off: Int): Int =
            ((buf[off].toInt() and 0xFF) shl 24) or
                ((buf[off + 1].toInt() and 0xFF) shl 16) or
                ((buf[off + 2].toInt() and 0xFF) shl 8) or
                (buf[off + 3].toInt() and 0xFF)

        private fun readUInt(buf: ByteArray, off: Int): Long =
            readInt(buf, off).toLong() and 0xFFFFFFFFL

        private fun writeUShort(buf: ByteArray, off: Int, value: Int) {
            buf[off] = ((value ushr 8) and 0xFF).toByte()
            buf[off + 1] = (value and 0xFF).toByte()
        }

        private fun writeInt(buf: ByteArray, off: Int, value: Int) {
            buf[off] = ((value ushr 24) and 0xFF).toByte()
            buf[off + 1] = ((value ushr 16) and 0xFF).toByte()
            buf[off + 2] = ((value ushr 8) and 0xFF).toByte()
            buf[off + 3] = (value and 0xFF).toByte()
        }

        private fun intToBytes(value: Int): ByteArray = byteArrayOf(
            ((value ushr 24) and 0xFF).toByte(),
            ((value ushr 16) and 0xFF).toByte(),
            ((value ushr 8) and 0xFF).toByte(),
            (value and 0xFF).toByte()
        )

        private fun ipChecksum(buf: ByteArray, start: Int, len: Int): Int {
            var sum = 0L
            var i = start
            val end = start + len
            while (i + 1 < end) {
                sum += (((buf[i].toInt() and 0xFF) shl 8) or (buf[i + 1].toInt() and 0xFF)).toLong()
                i += 2
            }
            if (i < end) {
                sum += ((buf[i].toInt() and 0xFF) shl 8).toLong()
            }
            while ((sum ushr 16) != 0L) {
                sum = (sum and 0xFFFFL) + (sum ushr 16)
            }
            return (sum.inv() and 0xFFFFL).toInt()
        }

        private fun transportChecksum(
            buf: ByteArray,
            srcIp: Int,
            dstIp: Int,
            proto: Int,
            transportStart: Int,
            transportLen: Int
        ): Int {
            var sum = 0L
            sum += ((srcIp ushr 16) and 0xFFFF).toLong()
            sum += (srcIp and 0xFFFF).toLong()
            sum += ((dstIp ushr 16) and 0xFFFF).toLong()
            sum += (dstIp and 0xFFFF).toLong()
            sum += proto.toLong()
            sum += transportLen.toLong()

            var i = transportStart
            val end = transportStart + transportLen
            while (i + 1 < end) {
                sum += (((buf[i].toInt() and 0xFF) shl 8) or (buf[i + 1].toInt() and 0xFF)).toLong()
                i += 2
            }
            if (i < end) {
                sum += ((buf[i].toInt() and 0xFF) shl 8).toLong()
            }
            while ((sum ushr 16) != 0L) {
                sum = (sum and 0xFFFFL) + (sum ushr 16)
            }
            return (sum.inv() and 0xFFFFL).toInt()
        }

        private fun buildUdpIpv4Packet(
            srcIp: Int,
            dstIp: Int,
            srcPort: Int,
            dstPort: Int,
            payload: ByteArray
        ): ByteArray {
            val udpLen = 8 + payload.size
            val totalLen = 20 + udpLen
            val pkt = ByteArray(totalLen)
            pkt[0] = 0x45.toByte()
            writeUShort(pkt, 2, totalLen)
            pkt[8] = 64.toByte()
            pkt[9] = PROTO_UDP.toByte()
            writeInt(pkt, 12, srcIp)
            writeInt(pkt, 16, dstIp)
            writeUShort(pkt, 10, ipChecksum(pkt, 0, 20))

            writeUShort(pkt, 20, srcPort)
            writeUShort(pkt, 22, dstPort)
            writeUShort(pkt, 24, udpLen)
            System.arraycopy(payload, 0, pkt, 28, payload.size)
            val csum = transportChecksum(pkt, srcIp, dstIp, PROTO_UDP, 20, udpLen)
            writeUShort(pkt, 26, if (csum == 0) 0xFFFF else csum)
            return pkt
        }

        private fun buildTcpIpv4Packet(
            srcIp: Int,
            dstIp: Int,
            srcPort: Int,
            dstPort: Int,
            seq: Long,
            ack: Long,
            flags: Int,
            payload: ByteArray
        ): ByteArray {
            val tcpLen = 20 + payload.size
            val totalLen = 20 + tcpLen
            val pkt = ByteArray(totalLen)
            pkt[0] = 0x45.toByte()
            writeUShort(pkt, 2, totalLen)
            pkt[8] = 64.toByte()
            pkt[9] = PROTO_TCP.toByte()
            writeInt(pkt, 12, srcIp)
            writeInt(pkt, 16, dstIp)
            writeUShort(pkt, 10, ipChecksum(pkt, 0, 20))

            writeUShort(pkt, 20, srcPort)
            writeUShort(pkt, 22, dstPort)
            writeInt(pkt, 24, (seq and 0xFFFFFFFFL).toInt())
            writeInt(pkt, 28, (ack and 0xFFFFFFFFL).toInt())
            pkt[32] = 0x50.toByte() // 20 bytes header
            pkt[33] = flags.toByte()
            writeUShort(pkt, 34, 65535)
            System.arraycopy(payload, 0, pkt, 40, payload.size)
            val csum = transportChecksum(pkt, srcIp, dstIp, PROTO_TCP, 20, tcpLen)
            writeUShort(pkt, 36, csum)
            return pkt
        }
    }
}
