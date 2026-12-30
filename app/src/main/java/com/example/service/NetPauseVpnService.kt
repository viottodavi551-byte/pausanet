package com.example.service

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.net.VpnService
import android.net.wifi.WifiManager
import android.os.Build
import android.os.ParcelFileDescriptor
import com.example.data.RuntimeStateHolder

/**
 * Local per-app VPN service supporting independent Upload & Download rules.
 * - Pre-warmed mode (0 ms): keeps TUN + high-priority PacketRelayEngine open in pass-through
 *   mode so pause/resume flips lock-free @Volatile flags in <1ms.
 * - On-demand mode: opens TUN only while paused and closes it on resume to save battery.
 */
class NetPauseVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private var relayEngine: PacketRelayEngine? = null
    private var wifiLock: WifiManager.WifiLock? = null
    private var activeTunnelPackages: List<String> = emptyList()

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PREPARE_IDLE -> {
                val packages = intent.getStringArrayListExtra(EXTRA_PACKAGES).orEmpty()
                val summary = intent.getStringExtra(EXTRA_APP_SUMMARY) ?: "Apps selecionados"
                promoteForegroundIfPossible(isPaused = false, summary = summary)
                establishLocalRelayTunnel(packages, isIdleStandby = true)
            }
            ACTION_START_PAUSED -> {
                val packages = intent.getStringArrayListExtra(EXTRA_PACKAGES).orEmpty()
                val summary = intent.getStringExtra(EXTRA_APP_SUMMARY) ?: "Apps selecionados"
                promoteForegroundIfPossible(isPaused = true, summary = summary)
                establishLocalRelayTunnel(packages, isIdleStandby = false)
            }
            ACTION_STOP_TUNNEL -> {
                closeTunnel()
            }
            ACTION_SHUTDOWN -> {
                closeTunnel()
                stopForegroundCompat()
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun promoteForegroundIfPossible(isPaused: Boolean, summary: String) {
        val notification = NotificationHelper.buildServiceNotification(
            context = this,
            isPaused = isPaused,
            remainingSeconds = RuntimeStateHolder.runtimeState.value.remainingSeconds,
            appSummary = summary,
            showActions = RuntimeStateHolder.livePreferences.value.notificationControlEnabled
        )
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NotificationHelper.NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(NotificationHelper.NOTIFICATION_ID, notification)
            }
        }
    }

    private fun establishLocalRelayTunnel(packages: List<String>, isIdleStandby: Boolean) {
        val normalized = packages.filter { it != packageName }.distinct()
        if (vpnInterface != null && relayEngine != null && normalized == activeTunnelPackages) {
            syncWifiLock()
            return
        }
        closeTunnel()

        val builder = Builder()
            .setSession("PausaNet Local")
            .setMtu(PacketRelayEngine.TUN_MTU)
            .addAddress("10.215.173.1", 32)
            .addRoute("0.0.0.0", 0)
            .addDnsServer("1.1.1.1")
            .addDnsServer("8.8.8.8")
            .setBlocking(true)

        var addedCount = 0
        if (normalized.isNotEmpty()) {
            for (pkg in normalized) {
                try {
                    builder.addAllowedApplication(pkg)
                    addedCount++
                } catch (_: PackageManager.NameNotFoundException) {
                    // Skip uninstalled apps
                }
            }
        } else if (isIdleStandby) {
            // In Classic standby with no target apps picked yet, exclude ourselves so connectivity stays normal
            runCatching { builder.addDisallowedApplication(packageName) }
            addedCount = 1
        }

        if (addedCount == 0) {
            if (!isIdleStandby) {
                RuntimeStateHolder.updateRuntime {
                    it.copy(
                        isUpPaused = false,
                        isDownPaused = false,
                        vpnError = "Selecione ao menos um aplicativo válido."
                    )
                }
            }
            return
        }

        val pfd = runCatching { builder.establish() }.getOrNull()
        if (pfd == null) {
            RuntimeStateHolder.updateRuntime {
                it.copy(
                    isUpPaused = false,
                    isDownPaused = false,
                    vpnError = "Permissão de VPN revogada ou indisponível."
                )
            }
            return
        }

        activeTunnelPackages = normalized
        vpnInterface = pfd
        syncWifiLock()

        val highPriority = RuntimeStateHolder.livePreferences.value.engineConfig.highPriorityThread
        val engine = PacketRelayEngine(
            vpnService = this,
            tunnelFd = pfd.fileDescriptor,
            highPriority = highPriority,
            ruleProvider = {
                val upFlag = RuntimeStateHolder.fastUpPaused
                val downFlag = RuntimeStateHolder.fastDownPaused
                val ruleConfig = RuntimeStateHolder.livePreferences.value.trafficRule
                val effUp = ruleConfig.effectiveUploadRule(upFlag)
                val effDown = ruleConfig.effectiveDownloadRule(downFlag)
                effUp to effDown
            }
        )
        relayEngine = engine
        engine.start()
        RuntimeStateHolder.updateRuntime { it.copy(vpnError = null) }
    }

    private fun syncWifiLock() {
        val wantLock = RuntimeStateHolder.livePreferences.value.engineConfig.wifiLowLatencyLock
        if (!wantLock) {
            releaseWifiLock()
            return
        }
        if (wifiLock?.isHeld == true) return
        runCatching {
            val wm = applicationContext.getSystemService(WifiManager::class.java) ?: return
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                WifiManager.WIFI_MODE_FULL_LOW_LATENCY
            } else {
                @Suppress("DEPRECATION")
                WifiManager.WIFI_MODE_FULL_HIGH_PERF
            }
            wifiLock = wm.createWifiLock(mode, "PausaNet:LowLatencyVpn").apply {
                setReferenceCounted(false)
                acquire()
            }
        }
    }

    private fun releaseWifiLock() {
        runCatching {
            if (wifiLock?.isHeld == true) wifiLock?.release()
        }
        wifiLock = null
    }

    private fun closeTunnel() {
        relayEngine?.stop()
        relayEngine = null
        activeTunnelPackages = emptyList()
        releaseWifiLock()
        runCatching { vpnInterface?.close() }
        vpnInterface = null
    }

    private fun stopForegroundCompat() {
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
    }

    override fun onRevoke() {
        closeTunnel()
        RuntimeStateHolder.updateRuntime {
            it.copy(
                isRunning = false,
                isUpPaused = false,
                isDownPaused = false,
                remainingSeconds = 0,
                pausedSinceMillis = 0L,
                connectedSinceMillis = 0L,
                sessionBytesTransferred = 0L,
                vpnError = "A VPN foi desconectada pelo sistema."
            )
        }
        stopForegroundCompat()
        stopSelf()
        super.onRevoke()
    }

    override fun onDestroy() {
        closeTunnel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_PREPARE_IDLE = "com.example.action.VPN_PREPARE_IDLE"
        const val ACTION_START_PAUSED = "com.example.action.VPN_START_PAUSED"
        const val ACTION_STOP_TUNNEL = "com.example.action.VPN_STOP_TUNNEL"
        const val ACTION_SHUTDOWN = "com.example.action.VPN_SHUTDOWN"
        const val EXTRA_PACKAGES = "extra_packages"
        const val EXTRA_APP_SUMMARY = "extra_app_summary"

        fun prepareIdleTunnel(context: Context, packages: List<String>, appSummary: String) {
            val intent = Intent(context, NetPauseVpnService::class.java).apply {
                action = ACTION_PREPARE_IDLE
                putStringArrayListExtra(EXTRA_PACKAGES, ArrayList(packages))
                putExtra(EXTRA_APP_SUMMARY, appSummary)
            }
            startServiceSafe(context, intent)
        }

        fun startPausedTunnel(context: Context, packages: List<String>, appSummary: String) {
            val intent = Intent(context, NetPauseVpnService::class.java).apply {
                action = ACTION_START_PAUSED
                putStringArrayListExtra(EXTRA_PACKAGES, ArrayList(packages))
                putExtra(EXTRA_APP_SUMMARY, appSummary)
            }
            startServiceSafe(context, intent)
        }

        fun stopTunnel(context: Context) {
            val intent = Intent(context, NetPauseVpnService::class.java).apply {
                action = ACTION_STOP_TUNNEL
            }
            runCatching { context.startService(intent) }
        }

        fun shutdown(context: Context) {
            val intent = Intent(context, NetPauseVpnService::class.java).apply {
                action = ACTION_SHUTDOWN
            }
            runCatching { context.startService(intent) }
        }

        private fun startServiceSafe(context: Context, intent: Intent) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                runCatching { context.startForegroundService(intent) }
                    .onFailure { context.startService(intent) }
            } else {
                context.startService(intent)
            }
        }
    }
}
