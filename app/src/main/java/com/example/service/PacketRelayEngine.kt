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
import java.net.InetAddress
import java.net.InetSocketAddress
import java.nio.ByteBuffer
import java.nio.channels.DatagramChannel
import java.nio.channels.SelectionKey
import java.nio.channels.Selector
import java.nio.channels.SocketChannel
import java.util.PriorityQueue
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random

/**
 * Local IPv4 packet relay enabling independent Upload & Download cutting,
 * packet loss, added latency and pulse gating per selected app without root.
 *
 * Threading: one thread reads the TUN interface and one thread owns every
 * session and non-blocking socket through a single Selector.
 */
class PacketRelayEngine(
    private val vpnService: VpnService,
    private val tunnelFd: FileDescriptor,
    private val highPriority: Boolean,
    private val ruleProvider: () -> Pair<DirectionRule, DirectionRule>
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val running = AtomicBoolean(true)

    private val outputStream = FileOutputStream(tunnelFd)
    private val selector: Selector = Selector.open()
    private val udpSessions = HashMap<FlowKey, UdpSession>()
    private val tcpSessions = HashMap<FlowKey, TcpSession>()

    private val inbound = ArrayBlockingQueue<Packet>(QUEUE_SIZE)
    private val pool = ArrayBlockingQueue<Packet>(QUEUE_SIZE)
    private val timers = PriorityQueue<Timer>()
    private var timerOrder = 0L
    private val udpBuffer = ByteBuffer.allocateDirect(65535)
    private val tcpBuffer = ByteBuffer.allocateDirect(MSS)

    private val upForwarded = AtomicLong(0L)
    private val upDropped = AtomicLong(0L)
    private val downForwarded = AtomicLong(0L)
    private val downDropped = AtomicLong(0L)
    private val upBytesWindow = AtomicLong(0L)
    private val downBytesWindow = AtomicLong(0L)

    private var readerThread: Thread? = null
    private var relayThread: Thread? = null
    private var statsJob: Job? = null

    fun start() {
        relayThread = newThread("PausaNet-Relay") { relayLoop() }
        readerThread = newThread("PausaNet-TunReader") { readLoop() }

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
    }

    fun stop() {
        if (!running.getAndSet(false)) return
        statsJob?.cancel()
        readerThread?.interrupt()
        readerThread = null
        selector.wakeup()
        runCatching { relayThread?.join(500L) }
        relayThread = null
        runCatching { outputStream.close() }
        scope.cancel()
        RuntimeStateHolder.updateRuntime {
            it.copy(stats = LiveTrafficStats())
        }
    }

    private fun newThread(name: String, block: () -> Unit): Thread =
        Thread({
            if (highPriority) {
                runCatching { Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_DISPLAY) }
            }
            block()
        }, name).apply {
            isDaemon = true
            start()
        }

    private fun readLoop() {
        val directBuf = ByteBuffer.allocateDirect(32767)
        runCatching {
            val channel = FileInputStream(tunnelFd).channel
            while (running.get()) {
                directBuf.clear()
                val length = channel.read(directBuf)
                if (length < 0) break
                if (length == 0) continue
                directBuf.flip()

                var packet = pool.poll()
                if (packet == null || packet.data.size < length) {
                    packet = Packet(ByteArray(maxOf(length, 2048)))
                }
                directBuf.get(packet.data, 0, length)
                packet.length = length
                if (inbound.offer(packet)) selector.wakeup() else upDropped.incrementAndGet()
            }
        }
    }

    private fun relayLoop() {
        var lastCleanup = SystemClock.elapsedRealtime()
        try {
            while (running.get()) {
                var timeout = 1000L
                timers.peek()?.let { timeout = minOf(timeout, it.dueMs - SystemClock.elapsedRealtime()) }
                if (tcpSessions.values.any { it.held }) timeout = minOf(timeout, HOLD_POLL_MS)

                if (inbound.isNotEmpty() || timeout <= 0L) selector.selectNow() else selector.select(timeout)

                val keys = selector.selectedKeys().iterator()
                while (keys.hasNext()) {
                    val key = keys.next()
                    keys.remove()
                    when (val session = key.attachment()) {
                        is UdpSession -> onUdpReady(session, key)
                        is TcpSession -> onTcpReady(session, key)
                    }
                }

                var processed = 0
                while (processed++ < QUEUE_SIZE) {
                    val packet = inbound.poll() ?: break
                    runCatching { handleOutboundPacket(packet.data, packet.length) }
                    pool.offer(packet)
                }

                val now = SystemClock.elapsedRealtime()
                while (true) {
                    val timer = timers.peek() ?: break
                    if (timer.dueMs > now) break
                    timers.poll()
                    runCatching { timer.action() }
                }

                tcpSessions.values.forEach { if (it.held) resumeIfAllowed(it) }

                if (now - lastCleanup >= 5000L) {
                    lastCleanup = now
                    cleanup(now)
                }
            }
        } finally {
            udpSessions.values.forEach { runCatching { it.channel.close() } }
            udpSessions.clear()
            tcpSessions.values.forEach { runCatching { it.channel.close() } }
            tcpSessions.clear()
            runCatching { selector.close() }
        }
    }

    private fun schedule(dueMs: Long, action: () -> Unit) {
        timers.add(Timer(dueMs, timerOrder++, action))
    }

    private fun cleanup(now: Long) {
        udpSessions.values.filter {
            now - it.lastActiveMs > if (it.key.dstPort == PORT_DNS) 10_000L else 60_000L
        }.forEach { closeUdp(it) }
        tcpSessions.values.filter { now - it.lastActiveMs > TCP_IDLE_MS }.forEach { resetTcp(it) }
    }

    private fun handleOutboundPacket(raw: ByteArray, length: Int) {
        if (length < 20) return
        val version = (raw[0].toInt() ushr 4) and 0x0F
        val (upRule, _) = ruleProvider()

        if (version != 4) {
            upDropped.incrementAndGet()
            return
        }

        val ihl = (raw[0].toInt() and 0x0F) * 4
        val total = minOf(readUShort(raw, 2), length)
        if (ihl < 20 || total < ihl) return
        // IP reassembly is not implemented, so fragmented datagrams are discarded.
        if ((readUShort(raw, 6) and 0x3FFF) != 0) {
            upDropped.incrementAndGet()
            return
        }
        val protocol = raw[9].toInt() and 0xFF
        val srcIp = readInt(raw, 12)
        val dstIp = readInt(raw, 16)

        when (protocol) {
            PROTO_UDP -> handleUdpOutbound(raw, total, ihl, srcIp, dstIp, upRule)
            PROTO_TCP -> handleTcpOutbound(raw, total, ihl, srcIp, dstIp, upRule)
            else -> upDropped.incrementAndGet()
        }
    }

    // region UDP

    private fun handleUdpOutbound(
        raw: ByteArray,
        length: Int,
        ihl: Int,
        srcIp: Int,
        dstIp: Int,
        upRule: DirectionRule
    ) {
        if (length < ihl + 8) return
        if (shouldDrop(upRule)) {
            upDropped.incrementAndGet()
            return
        }
        val key = FlowKey(srcIp, readUShort(raw, ihl), dstIp, readUShort(raw, ihl + 2), PROTO_UDP)
        val session = udpSessions[key] ?: createUdpSession(key) ?: run {
            upDropped.incrementAndGet()
            return
        }
        session.lastActiveMs = SystemClock.elapsedRealtime()

        val offset = ihl + 8
        val size = length - offset
        val delayMs = upRule.delayMs.coerceIn(0, 800)
        if (delayMs > 0) {
            val copy = raw.copyOfRange(offset, length)
            schedule(SystemClock.elapsedRealtime() + delayMs) { sendUdp(session, ByteBuffer.wrap(copy)) }
        } else {
            sendUdp(session, ByteBuffer.wrap(raw, offset, size))
        }
    }

    private fun sendUdp(session: UdpSession, payload: ByteBuffer) {
        val size = payload.remaining()
        val sent = runCatching { session.channel.write(payload) }.getOrDefault(-1)
        if (sent == size) {
            upForwarded.incrementAndGet()
            upBytesWindow.addAndGet(size.toLong())
        } else {
            upDropped.incrementAndGet()
        }
    }

    private fun createUdpSession(key: FlowKey): UdpSession? {
        var channel: DatagramChannel? = null
        return runCatching {
            val opened = DatagramChannel.open()
            channel = opened
            check(vpnService.protect(opened.socket()))
            opened.configureBlocking(false)
            opened.connect(InetSocketAddress(InetAddress.getByAddress(intToBytes(key.dstIp)), key.dstPort))
            val session = UdpSession(key, opened)
            opened.register(selector, SelectionKey.OP_READ, session)
            udpSessions[key] = session
            session
        }.onFailure { runCatching { channel?.close() } }.getOrNull()
    }

    private fun onUdpReady(session: UdpSession, selectionKey: SelectionKey) {
        if (!selectionKey.isValid) return
        runCatching {
            // Bounded so that one busy flow cannot starve the others.
            repeat(32) {
                udpBuffer.clear()
                if (session.channel.read(udpBuffer) <= 0) return
                udpBuffer.flip()
                session.lastActiveMs = SystemClock.elapsedRealtime()
                val (_, downRule) = ruleProvider()
                if (shouldDrop(downRule)) {
                    downDropped.incrementAndGet()
                } else {
                    val data = ByteArray(minOf(udpBuffer.remaining(), 65507))
                    udpBuffer.get(data)
                    val key = session.key
                    val packet = buildUdpIpv4Packet(key.dstIp, key.srcIp, key.dstPort, key.srcPort, data)
                    val delayMs = downRule.delayMs.coerceIn(0, 800)
                    if (delayMs > 0) {
                        schedule(session.lastActiveMs + delayMs) { deliver(packet, data.size) }
                    } else {
                        deliver(packet, data.size)
                    }
                }
            }
        }.onFailure { closeUdp(session) }
    }

    private fun closeUdp(session: UdpSession) {
        udpSessions.remove(session.key, session)
        runCatching { session.channel.close() }
    }

    // endregion

    // region TCP

    private fun handleTcpOutbound(
        raw: ByteArray,
        length: Int,
        ihl: Int,
        srcIp: Int,
        dstIp: Int,
        upRule: DirectionRule
    ) {
        if (length < ihl + 20) return
        val seq = readUInt(raw, ihl + 4)
        val ack = readUInt(raw, ihl + 8)
        val dataOffset = ((raw[ihl + 12].toInt() ushr 4) and 0x0F) * 4
        if (dataOffset < 20 || length < ihl + dataOffset) return
        val flags = raw[ihl + 13].toInt() and 0xFF
        val window = readUShort(raw, ihl + 14)
        var offset = ihl + dataOffset
        var size = length - offset
        val isFin = (flags and TCP_FIN) != 0

        val key = FlowKey(srcIp, readUShort(raw, ihl), dstIp, readUShort(raw, ihl + 2), PROTO_TCP)

        if ((flags and TCP_RST) != 0) {
            tcpSessions[key]?.let { closeTcp(it) }
            return
        }

        var session = tcpSessions[key]
        if ((flags and TCP_SYN) != 0) {
            if (session != null && session.clientIsn == seq) return
            session?.let { closeTcp(it) }
            if (shouldDrop(upRule)) {
                upDropped.incrementAndGet()
                return
            }
            startTcpSession(key, seq, window)
            return
        }

        if (session == null) {
            // Unknown flow (e.g. the tunnel was rebuilt): reset so the app reconnects at once.
            val resetSeq = if ((flags and TCP_ACK) != 0) ack else 0L
            writeTunPacket(
                buildTcpIpv4Packet(
                    dstIp, srcIp, key.dstPort, key.srcPort, resetSeq,
                    seq + size + if (isFin) 1 else 0, TCP_RST or TCP_ACK, 0, EMPTY_BYTES, 0
                )
            )
            return
        }
        if (!session.connected) return
        session.lastActiveMs = SystemClock.elapsedRealtime()

        if ((flags and TCP_ACK) != 0 && seqDiff(ack, session.clientAck) >= 0 &&
            seqDiff(session.serverSeq, ack) >= 0
        ) {
            session.clientAck = ack
            session.clientWindow = window
        }

        if (size > 0 || isFin) {
            // Positive overlap means part of this segment was already received.
            val overlap = seqDiff(session.clientNextSeq, seq)
            if (overlap < 0 || overlap > size) {
                sendControl(session, TCP_ACK)
            } else {
                offset += overlap
                size -= overlap
                var accepted = true
                if (size > 0) {
                    if (shouldDrop(upRule)) {
                        // Left unacknowledged so that the app retransmits it.
                        upDropped.incrementAndGet()
                        accepted = false
                    } else if (size > session.receiveWindow()) {
                        sendControl(session, TCP_ACK)
                        accepted = false
                    } else {
                        queueUpload(session, raw.copyOfRange(offset, offset + size), upRule)
                    }
                }
                if (accepted) {
                    if (isFin && !session.clientFin) {
                        session.clientFin = true
                        session.clientNextSeq = (session.clientNextSeq + 1L) and SEQ_MASK
                        flushUpload(session)
                    }
                    sendControl(session, TCP_ACK)
                }
            }
        }

        closeIfFinished(session)
        updateInterest(session)
    }

    private fun startTcpSession(key: FlowKey, clientSynSeq: Long, window: Int) {
        var channel: SocketChannel? = null
        runCatching {
            val opened = SocketChannel.open()
            channel = opened
            check(vpnService.protect(opened.socket()))
            opened.configureBlocking(false)
            opened.socket().tcpNoDelay = true
            val session = TcpSession(key, opened, clientSynSeq)
            session.clientWindow = window
            session.selectionKey = opened.register(selector, SelectionKey.OP_CONNECT, session)
            tcpSessions[key] = session
            val address = InetAddress.getByAddress(intToBytes(key.dstIp))
            if (opened.connect(InetSocketAddress(address, key.dstPort))) onConnected(session)
            schedule(SystemClock.elapsedRealtime() + CONNECT_TIMEOUT_MS) {
                if (!session.connected && tcpSessions[key] === session) resetTcp(session)
            }
        }.onFailure {
            tcpSessions.remove(key)
            runCatching { channel?.close() }
            writeTunPacket(
                buildTcpIpv4Packet(
                    key.dstIp, key.srcIp, key.dstPort, key.srcPort, 0L,
                    clientSynSeq + 1L, TCP_RST or TCP_ACK, 0, EMPTY_BYTES, 0
                )
            )
        }
    }

    private fun onConnected(session: TcpSession) {
        session.connected = true
        sendControl(session, TCP_SYN or TCP_ACK, MSS)
        session.serverSeq = (session.serverSeq + 1L) and SEQ_MASK
        updateInterest(session)
    }

    private fun onTcpReady(session: TcpSession, selectionKey: SelectionKey) {
        if (!selectionKey.isValid) return
        runCatching {
            if (selectionKey.isConnectable && session.channel.finishConnect()) onConnected(session)
            if (selectionKey.isValid && selectionKey.isWritable) flushUpload(session)
            if (selectionKey.isValid && selectionKey.isReadable) readFromServer(session)
            closeIfFinished(session)
            updateInterest(session)
        }.onFailure { resetTcp(session) }
    }

    private fun queueUpload(session: TcpSession, data: ByteArray, upRule: DirectionRule) {
        session.clientNextSeq = (session.clientNextSeq + data.size) and SEQ_MASK
        session.pendingBytes += data.size
        val now = SystemClock.elapsedRealtime()
        val due = maxOf(now + upRule.delayMs.coerceIn(0, 800), session.upDueMs)
        session.upDueMs = due
        val enqueue = {
            if (session.channel.isOpen) {
                session.pending.add(ByteBuffer.wrap(data))
                flushUpload(session)
                updateInterest(session)
            }
        }
        if (due > now) {
            session.delayedUploads++
            schedule(due) {
                session.delayedUploads--
                enqueue()
            }
        } else {
            enqueue()
        }
    }

    private fun flushUpload(session: TcpSession) {
        if (!session.channel.isOpen) return
        runCatching {
            val windowBefore = session.receiveWindow()
            while (true) {
                val buffer = session.pending.peek() ?: break
                val written = session.channel.write(buffer)
                session.pendingBytes -= written
                upBytesWindow.addAndGet(written.toLong())
                if (buffer.hasRemaining()) break
                session.pending.poll()
                upForwarded.incrementAndGet()
            }
            if (windowBefore < MSS && session.receiveWindow() >= MSS) sendControl(session, TCP_ACK)
            if (session.clientFin && !session.outputClosed &&
                session.pending.isEmpty() && session.delayedUploads == 0
            ) {
                session.outputClosed = true
                session.channel.socket().shutdownOutput()
            }
        }.onFailure { resetTcp(session) }
    }

    private fun readFromServer(session: TcpSession) {
        repeat(16) {
            val (_, downRule) = ruleProvider()
            // TCP bytes cannot be discarded, so a download cut pauses the socket instead.
            if (isGated(downRule)) {
                if (!session.held) downDropped.incrementAndGet()
                session.held = true
                return
            }
            val room = session.clientWindow - seqDiff(session.serverSeq, session.clientAck)
            if (room <= 0 || session.serverEof) return
            tcpBuffer.clear()
            tcpBuffer.limit(minOf(room, MSS))
            val read = session.channel.read(tcpBuffer)
            if (read == 0) return

            val now = SystemClock.elapsedRealtime()
            session.lastActiveMs = now
            // Simulated loss on TCP behaves like a retransmission: extra latency.
            var delayMs = downRule.delayMs.coerceIn(0, 800)
            if (read > 0 && isLost(downRule)) {
                downDropped.incrementAndGet()
                delayMs += LOSS_RETRANSMIT_MS
            }
            val due = maxOf(now + delayMs, session.downDueMs)
            session.downDueMs = due

            val data = if (read > 0) ByteArray(read).also { tcpBuffer.flip(); tcpBuffer.get(it) } else EMPTY_BYTES
            val flags = if (read < 0) TCP_FIN or TCP_ACK else TCP_PSH or TCP_ACK
            val seq = session.serverSeq
            session.serverSeq = (seq + if (read < 0) 1 else read) and SEQ_MASK
            if (read < 0) session.serverEof = true

            val send = {
                if (tcpSessions[session.key] === session || read < 0) {
                    val packet = buildTcpIpv4Packet(
                        session.key.dstIp, session.key.srcIp, session.key.dstPort, session.key.srcPort,
                        seq, session.clientNextSeq, flags, session.receiveWindow(), data, 0
                    )
                    if (data.isEmpty()) writeTunPacket(packet) else deliver(packet, data.size)
                }
            }
            if (due > now) schedule(due) { send() } else send()
            if (read < 0) return
        }
    }

    private fun resumeIfAllowed(session: TcpSession) {
        if (!isGated(ruleProvider().second)) {
            session.held = false
            updateInterest(session)
        }
    }

    private fun updateInterest(session: TcpSession) {
        val key = session.selectionKey ?: return
        if (!key.isValid || !session.connected) return
        var ops = 0
        val room = session.clientWindow - seqDiff(session.serverSeq, session.clientAck)
        if (!session.held && !session.serverEof && room > 0) ops = SelectionKey.OP_READ
        if (session.pending.isNotEmpty()) ops = ops or SelectionKey.OP_WRITE
        key.interestOps(ops)
    }

    private fun sendControl(session: TcpSession, flags: Int, mss: Int = 0) {
        writeTunPacket(
            buildTcpIpv4Packet(
                session.key.dstIp, session.key.srcIp, session.key.dstPort, session.key.srcPort,
                session.serverSeq, session.clientNextSeq, flags, session.receiveWindow(), EMPTY_BYTES, mss
            )
        )
    }

    private fun closeIfFinished(session: TcpSession) {
        if (session.clientFin && session.outputClosed && session.serverEof &&
            session.clientAck == session.serverSeq
        ) {
            closeTcp(session)
        }
    }

    private fun resetTcp(session: TcpSession) {
        if (tcpSessions[session.key] !== session) return
        sendControl(session, TCP_RST or TCP_ACK)
        closeTcp(session)
    }

    private fun closeTcp(session: TcpSession) {
        tcpSessions.remove(session.key, session)
        session.held = false
        runCatching { session.channel.close() }
    }

    // endregion

    private fun isGated(rule: DirectionRule): Boolean {
        if (rule.cutAll) return true
        if (rule.pulseEnabled) {
            val onMs = rule.pulseOnMs.coerceAtLeast(100).toLong()
            val offMs = rule.pulseOffMs.coerceAtLeast(100).toLong()
            if (SystemClock.elapsedRealtime() % (onMs + offMs) >= onMs) return true
        }
        return false
    }

    private fun isLost(rule: DirectionRule): Boolean =
        rule.lossPercent > 0 && Random.nextInt(100) < rule.lossPercent.coerceIn(0, 100)

    private fun shouldDrop(rule: DirectionRule): Boolean = isGated(rule) || isLost(rule)

    private fun deliver(packet: ByteArray, payloadSize: Int) {
        writeTunPacket(packet)
        downForwarded.incrementAndGet()
        downBytesWindow.addAndGet(payloadSize.toLong())
    }

    private fun writeTunPacket(packet: ByteArray) {
        if (running.get()) runCatching { outputStream.write(packet) }
    }

    private class Packet(val data: ByteArray) {
        var length = 0
    }

    private class Timer(val dueMs: Long, val order: Long, val action: () -> Unit) : Comparable<Timer> {
        override fun compareTo(other: Timer): Int =
            if (dueMs != other.dueMs) dueMs.compareTo(other.dueMs) else order.compareTo(other.order)
    }

    private class UdpSession(val key: FlowKey, val channel: DatagramChannel) {
        var lastActiveMs: Long = SystemClock.elapsedRealtime()
    }

    private class TcpSession(val key: FlowKey, val channel: SocketChannel, val clientIsn: Long) {
        var selectionKey: SelectionKey? = null
        var clientNextSeq: Long = (clientIsn + 1L) and SEQ_MASK
        var serverSeq: Long = Random.nextLong(10_000L, 900_000L)
        var clientAck: Long = serverSeq + 1L
        var clientWindow: Int = 0
        var lastActiveMs: Long = SystemClock.elapsedRealtime()
        val pending = java.util.ArrayDeque<ByteBuffer>()
        var pendingBytes = 0
        var delayedUploads = 0
        var upDueMs = 0L
        var downDueMs = 0L
        var connected = false
        var held = false
        var clientFin = false
        var outputClosed = false
        var serverEof = false

        fun receiveWindow(): Int = (65535 - pendingBytes).coerceAtLeast(0)
    }

    private data class FlowKey(
        val srcIp: Int,
        val srcPort: Int,
        val dstIp: Int,
        val dstPort: Int,
        val protocol: Int
    )

    companion object {
        const val TUN_MTU = 1400
        private const val PROTO_TCP = 6
        private const val PROTO_UDP = 17
        private const val TCP_FIN = 0x01
        private const val TCP_SYN = 0x02
        private const val TCP_RST = 0x04
        private const val TCP_PSH = 0x08
        private const val TCP_ACK = 0x10
        private const val PORT_DNS = 53
        private const val MSS = TUN_MTU - 40
        private const val QUEUE_SIZE = 512
        private const val SEQ_MASK = 0xFFFFFFFFL
        private const val HOLD_POLL_MS = 20L
        private const val LOSS_RETRANSMIT_MS = 200
        private const val CONNECT_TIMEOUT_MS = 10_000L
        private const val TCP_IDLE_MS = 10 * 60_000L
        private val EMPTY_BYTES = ByteArray(0)

        /** Signed distance between two 32-bit TCP sequence numbers. */
        private fun seqDiff(a: Long, b: Long): Int = (a - b).toInt()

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
            window: Int,
            payload: ByteArray,
            mss: Int
        ): ByteArray {
            val headerLen = if (mss > 0) 24 else 20
            val tcpLen = headerLen + payload.size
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
            pkt[32] = ((headerLen / 4) shl 4).toByte()
            pkt[33] = flags.toByte()
            writeUShort(pkt, 34, window)
            if (mss > 0) {
                pkt[40] = 2
                pkt[41] = 4
                writeUShort(pkt, 42, mss)
            }
            System.arraycopy(payload, 0, pkt, 20 + headerLen, payload.size)
            val csum = transportChecksum(pkt, srcIp, dstIp, PROTO_TCP, 20, tcpLen)
            writeUShort(pkt, 36, csum)
            return pkt
        }
    }
}
