package com.example.service

import android.annotation.SuppressLint
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import com.example.data.AppPreferencesRepository
import com.example.data.InstalledAppsProvider
import com.example.data.RuntimeStateHolder
import com.example.model.AppPreferences
import com.example.model.ConnectionMode
import com.example.model.CutDirection
import com.example.model.PauseLogEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.abs
import kotlin.math.sqrt

class OverlayControllerService : Service(), SensorEventListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var windowManager: WindowManager
    private lateinit var repo: AppPreferencesRepository
    private lateinit var appsProvider: InstalledAppsProvider
    private var sensorManager: SensorManager? = null

    private var singleBubbleView: FloatingBubbleView? = null
    private var singleBubbleParams: WindowManager.LayoutParams? = null

    private var upBubbleView: FloatingBubbleView? = null
    private var upBubbleParams: WindowManager.LayoutParams? = null
    private var downBubbleView: FloatingBubbleView? = null
    private var downBubbleParams: WindowManager.LayoutParams? = null

    private var quickMenuView: LinearLayout? = null
    private var crosshairView: CrosshairOverlayView? = null

    private var currentPrefs: AppPreferences = AppPreferences()
    private var activePackages: List<String> = emptyList()
    private var activeMode: ConnectionMode = ConnectionMode.BASIC

    private var countdownJob: Job? = null
    private var longPressJob: Job? = null
    private var lastShakeMillis: Long = 0L
    private var pauseSourceLabel: String = "Bolha"
    private var pauseDirectionLabel: String = "Tudo"
    private var pausedStartMillis: Long = 0L
    private var standbyNoOverlay: Boolean = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WindowManager::class.java)
        repo = AppPreferencesRepository(applicationContext)
        appsProvider = InstalledAppsProvider(applicationContext)
        sensorManager = getSystemService(SensorManager::class.java)

        scope.launch {
            repo.preferencesFlow.collectLatest { prefs ->
                currentPrefs = prefs
                RuntimeStateHolder.setLivePreferences(prefs)
                if (prefs.selectedPackages.isNotEmpty() && !RuntimeStateHolder.runtimeState.value.isPaused) {
                    activePackages = prefs.selectedPackages
                    activeMode = prefs.mode
                }
                if (RuntimeStateHolder.runtimeState.value.isRunning) {
                    if (!standbyNoOverlay) {
                        syncBubbleOverlays()
                        syncCrosshairOverlay()
                        syncShakeListener()
                    }
                    updateNotification()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val pkgs = intent.getStringArrayListExtra(EXTRA_PACKAGES)
                    ?: currentPrefs.selectedPackages
                activePackages = pkgs
                val modeId = intent.getStringExtra(EXTRA_MODE_ID)
                activeMode = ConnectionMode.entries.firstOrNull { it.id == modeId } ?: currentPrefs.mode

                standbyNoOverlay = false
                startForegroundSafe()
                RuntimeStateHolder.updateRuntime {
                    it.copy(
                        isRunning = true,
                        isUpPaused = false,
                        isDownPaused = false,
                        remainingSeconds = 0,
                        connectedSinceMillis = System.currentTimeMillis(),
                        sessionBytesTransferred = 0L,
                        activePackages = activePackages,
                        activeMode = activeMode,
                        activeDirection = currentPrefs.trafficRule.direction,
                        vpnError = null
                    )
                }
                syncBubbleOverlays()
                syncCrosshairOverlay()
                syncShakeListener()
                if (currentPrefs.engineConfig.preWarmTunnelEnabled && activePackages.isNotEmpty()) {
                    NetPauseVpnService.prepareIdleTunnel(this, activePackages, buildAppSummary())
                }
                updateNotification()
            }
            ACTION_START_STANDBY -> {
                val pkgs = intent.getStringArrayListExtra(EXTRA_PACKAGES)
                    ?: currentPrefs.selectedPackages
                activePackages = pkgs
                standbyNoOverlay = true
                removeCrosshairOverlay()
                removeSingleBubble()
                removeDualBubbles()
                startForegroundSafe()
                RuntimeStateHolder.updateRuntime {
                    it.copy(
                        isRunning = true,
                        isUpPaused = false,
                        isDownPaused = false,
                        remainingSeconds = 0,
                        connectedSinceMillis = System.currentTimeMillis(),
                        sessionBytesTransferred = 0L,
                        activePackages = activePackages,
                        vpnError = null
                    )
                }
                NetPauseVpnService.prepareIdleTunnel(this, activePackages, buildAppSummary())
                updateNotification()
            }
            ACTION_TOGGLE_PAUSE -> {
                if (!RuntimeStateHolder.runtimeState.value.isRunning) return START_NOT_STICKY
                val source = intent.getStringExtra(EXTRA_SOURCE) ?: "Notificação"
                toggleDefaultRule(source)
            }
            ACTION_TOGGLE_UP -> {
                if (!RuntimeStateHolder.runtimeState.value.isRunning) return START_NOT_STICKY
                toggleDirection(isUpload = true, source = intent.getStringExtra(EXTRA_SOURCE) ?: "Bolha UP")
            }
            ACTION_TOGGLE_DOWN -> {
                if (!RuntimeStateHolder.runtimeState.value.isRunning) return START_NOT_STICKY
                toggleDirection(isUpload = false, source = intent.getStringExtra(EXTRA_SOURCE) ?: "Bolha DOWN")
            }
            ACTION_STOP -> {
                shutdownEverything()
            }
            ACTION_SYNC_OVERLAY -> {
                if (RuntimeStateHolder.runtimeState.value.isRunning) {
                    syncBubbleOverlays()
                    syncCrosshairOverlay()
                    syncShakeListener()
                }
            }
        }
        return START_STICKY
    }

    private fun startForegroundSafe() {
        val state = RuntimeStateHolder.runtimeState.value
        val notification = NotificationHelper.buildServiceNotification(
            context = this,
            isPaused = state.isPaused,
            remainingSeconds = state.remainingSeconds,
            appSummary = buildAppSummary(),
            showActions = currentPrefs.notificationControlEnabled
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

    private fun toggleDefaultRule(source: String) {
        val state = RuntimeStateHolder.runtimeState.value
        if (state.isPaused) {
            vibrateTap(24L)
            resumeAll(recordLog = true)
            return
        }
        vibrateTap(42L)
        val dir = currentPrefs.trafficRule.direction
        val wantUp = dir == CutDirection.BOTH || dir == CutDirection.UPLOAD ||
            (dir == CutDirection.CUSTOM && currentPrefs.trafficRule.uploadRule.isFiltering())
        val wantDown = dir == CutDirection.BOTH || dir == CutDirection.DOWNLOAD ||
            (dir == CutDirection.CUSTOM && currentPrefs.trafficRule.downloadRule.isFiltering())

        if (!wantUp && !wantDown) {
            applyPauseFlags(upPaused = true, downPaused = true, source = source, dirLabel = "Tudo")
        } else {
            applyPauseFlags(upPaused = wantUp, downPaused = wantDown, source = source, dirLabel = dir.label)
        }
    }

    private fun toggleDirection(isUpload: Boolean, source: String) {
        val state = RuntimeStateHolder.runtimeState.value
        val nextUp = if (isUpload) !state.isUpPaused else state.isUpPaused
        val nextDown = if (!isUpload) !state.isDownPaused else state.isDownPaused
        vibrateTap(if (nextUp || nextDown) 38L else 22L)
        if (!nextUp && !nextDown) {
            resumeAll(recordLog = true)
        } else {
            val label = when {
                nextUp && nextDown -> "Tudo"
                nextUp -> "Upload"
                else -> "Download"
            }
            applyPauseFlags(upPaused = nextUp, downPaused = nextDown, source = source, dirLabel = label)
        }
    }

    private fun applyPauseFlags(
        upPaused: Boolean,
        downPaused: Boolean,
        source: String,
        dirLabel: String
    ) {
        val packages = activePackages.ifEmpty { currentPrefs.selectedPackages }
        if (packages.isEmpty()) return

        val wasPaused = RuntimeStateHolder.runtimeState.value.isPaused
        if (!wasPaused) {
            pausedStartMillis = System.currentTimeMillis()
        }
        pauseSourceLabel = source
        pauseDirectionLabel = dirLabel

        val autoSec = when (activeMode) {
            ConnectionMode.MANUAL -> 0
            ConnectionMode.TIMED -> currentPrefs.bubbleConfig.autoResumeSeconds.coerceAtLeast(3)
            ConnectionMode.BASIC -> currentPrefs.bubbleConfig.autoResumeSeconds
        }

        // 0ms fast path: flip volatile flags BEFORE touching notification or service intents
        RuntimeStateHolder.setFastPauseFlags(upPaused, downPaused)
        RuntimeStateHolder.updateRuntime {
            it.copy(
                isRunning = true,
                isUpPaused = upPaused,
                isDownPaused = downPaused,
                remainingSeconds = if (!wasPaused) autoSec else it.remainingSeconds,
                pausedSinceMillis = pausedStartMillis,
                activePackages = packages,
                activeDirection = currentPrefs.trafficRule.direction,
                vpnError = null
            )
        }

        if (!currentPrefs.engineConfig.preWarmTunnelEnabled) {
            NetPauseVpnService.startPausedTunnel(this, packages, buildAppSummary())
        } else {
            // Ensure tunnel is warmed (no-op if already open!)
            NetPauseVpnService.startPausedTunnel(this, packages, buildAppSummary())
        }
        refreshAllBubbles()
        updateNotification()

        if (!wasPaused && autoSec > 0) {
            countdownJob?.cancel()
            countdownJob = scope.launch {
                var left = autoSec
                while (isActive && left > 0) {
                    delay(1000L)
                    left--
                    RuntimeStateHolder.updateRuntime { it.copy(remainingSeconds = left) }
                    refreshAllBubbles()
                    updateNotification()
                }
                if (isActive && RuntimeStateHolder.runtimeState.value.isPaused) {
                    resumeAll(recordLog = true)
                }
            }
        }
    }

    private fun resumeAll(recordLog: Boolean) {
        countdownJob?.cancel()
        countdownJob = null

        val wasPausedSince = pausedStartMillis
        val packages = activePackages.ifEmpty { currentPrefs.selectedPackages }
        pausedStartMillis = 0L

        // 0ms fast path: immediately unblock packet flow in memory
        RuntimeStateHolder.setFastPauseFlags(false, false)
        if (!currentPrefs.engineConfig.preWarmTunnelEnabled) {
            NetPauseVpnService.stopTunnel(this)
        }
        RuntimeStateHolder.updateRuntime {
            it.copy(
                isUpPaused = false,
                isDownPaused = false,
                remainingSeconds = 0,
                pausedSinceMillis = 0L
            )
        }
        refreshAllBubbles()
        updateNotification()

        if (recordLog && wasPausedSince > 0L) {
            val durationSec = ((System.currentTimeMillis() - wasPausedSince) / 1000L).toInt().coerceAtLeast(1)
            val appNames = packages.map { appsProvider.getAppLabel(it) }
            val entry = PauseLogEntry(
                id = UUID.randomUUID().toString(),
                appNames = appNames,
                startedAtMillis = wasPausedSince,
                durationSeconds = durationSec,
                source = pauseSourceLabel,
                directionLabel = pauseDirectionLabel
            )
            scope.launch(Dispatchers.IO) { repo.appendHistory(entry) }
        }
    }

    private fun syncBubbleOverlays() {
        if (!Settings.canDrawOverlays(this)) return
        if (currentPrefs.engineConfig.dualButtonsEnabled) {
            removeSingleBubble()
            ensureDualBubbles()
        } else {
            removeDualBubbles()
            ensureSingleBubble()
        }
        refreshAllBubbles()
    }

    private fun ensureSingleBubble() {
        if (singleBubbleView != null) return
        val density = resources.displayMetrics.density
        val sizePx = (currentPrefs.bubbleConfig.sizeDp * density).toInt().coerceAtLeast((56 * density).toInt())
        val view = FloatingBubbleView(this)
        val params = createOverlayParams(
            sizePx = sizePx,
            startX = (resources.displayMetrics.widthPixels - sizePx) / 2,
            startY = (resources.displayMetrics.heightPixels * 0.44f).toInt()
        )
        attachDragAndTap(
            view = view,
            params = params,
            onTap = { toggleDefaultRule("Bolha") },
            onLongPress = { showQuickMenu(params) }
        )
        runCatching {
            windowManager.addView(view, params)
            singleBubbleView = view
            singleBubbleParams = params
        }
    }

    private fun ensureDualBubbles() {
        val density = resources.displayMetrics.density
        val sizePx = ((currentPrefs.bubbleConfig.sizeDp * 0.88f) * density).toInt().coerceAtLeast((54 * density).toInt())
        val screenW = resources.displayMetrics.widthPixels
        val baseY = (resources.displayMetrics.heightPixels * 0.42f).toInt()

        if (upBubbleView == null) {
            val view = FloatingBubbleView(this)
            val params = createOverlayParams(
                sizePx = sizePx,
                startX = (screenW * 0.34f - sizePx / 2f).toInt().coerceAtLeast(16),
                startY = baseY
            )
            attachDragAndTap(
                view = view,
                params = params,
                onTap = { toggleDirection(isUpload = true, source = "Bolha UP") },
                onLongPress = { showQuickMenu(params) }
            )
            runCatching {
                windowManager.addView(view, params)
                upBubbleView = view
                upBubbleParams = params
            }
        }

        if (downBubbleView == null) {
            val view = FloatingBubbleView(this)
            val params = createOverlayParams(
                sizePx = sizePx,
                startX = (screenW * 0.66f - sizePx / 2f).toInt().coerceAtMost(screenW - sizePx - 16),
                startY = baseY
            )
            attachDragAndTap(
                view = view,
                params = params,
                onTap = { toggleDirection(isUpload = false, source = "Bolha DOWN") },
                onLongPress = { showQuickMenu(params) }
            )
            runCatching {
                windowManager.addView(view, params)
                downBubbleView = view
                downBubbleParams = params
            }
        }
    }

    private fun createOverlayParams(sizePx: Int, startX: Int, startY: Int): WindowManager.LayoutParams {
        return WindowManager.LayoutParams(
            sizePx,
            sizePx,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = startX
            y = startY
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun attachDragAndTap(
        view: FloatingBubbleView,
        params: WindowManager.LayoutParams,
        onTap: () -> Unit,
        onLongPress: () -> Unit
    ) {
        val touchSlop = ViewConfiguration.get(this).scaledTouchSlop
        var startX = 0
        var startY = 0
        var downRawX = 0f
        var downRawY = 0f
        var moved = false
        var longPressed = false

        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    dismissQuickMenu()
                    startX = params.x
                    startY = params.y
                    downRawX = event.rawX
                    downRawY = event.rawY
                    moved = false
                    longPressed = false
                    longPressJob?.cancel()
                    longPressJob = scope.launch {
                        delay(520L)
                        if (!moved) {
                            longPressed = true
                            vibrateTap(30L)
                            onLongPress()
                        }
                    }
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downRawX).toInt()
                    val dy = (event.rawY - downRawY).toInt()
                    if (abs(dx) > touchSlop || abs(dy) > touchSlop) {
                        moved = true
                        longPressJob?.cancel()
                    }
                    if (moved) {
                        val screenW = resources.displayMetrics.widthPixels
                        val screenH = resources.displayMetrics.heightPixels
                        params.x = (startX + dx).coerceIn(0, (screenW - params.width).coerceAtLeast(0))
                        params.y = (startY + dy).coerceIn(0, (screenH - params.height).coerceAtLeast(0))
                        runCatching { windowManager.updateViewLayout(view, params) }
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    longPressJob?.cancel()
                    if (!moved && !longPressed && event.action == MotionEvent.ACTION_UP) {
                        onTap()
                    } else if (moved && currentPrefs.bubbleConfig.snapToEdge) {
                        val screenW = resources.displayMetrics.widthPixels
                        val mid = params.x + params.width / 2
                        params.x = if (mid < screenW / 2) 0 else (screenW - params.width).coerceAtLeast(0)
                        runCatching { windowManager.updateViewLayout(view, params) }
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun refreshAllBubbles() {
        val state = RuntimeStateHolder.runtimeState.value
        val density = resources.displayMetrics.density
        val firstPkg = activePackages.firstOrNull() ?: currentPrefs.selectedPackages.firstOrNull()
        val icon = firstPkg?.let { appsProvider.getAppIconBitmap(it, 96) }

        singleBubbleView?.let { view ->
            val params = singleBubbleParams
            val sizePx = (currentPrefs.bubbleConfig.sizeDp * density).toInt().coerceAtLeast((52 * density).toInt())
            if (params != null && (params.width != sizePx || params.height != sizePx)) {
                params.width = sizePx
                params.height = sizePx
                runCatching { windowManager.updateViewLayout(view, params) }
            }
            val tag = when (currentPrefs.trafficRule.direction) {
                CutDirection.BOTH -> null
                CutDirection.UPLOAD -> "UP"
                CutDirection.DOWNLOAD -> "DOWN"
                CutDirection.CUSTOM -> "CUST"
            }
            val accentOverride = when (currentPrefs.trafficRule.direction) {
                CutDirection.UPLOAD -> Color.parseColor("#F59E0B")
                CutDirection.DOWNLOAD -> Color.parseColor("#06B6D4")
                else -> null
            }
            view.updateState(
                config = currentPrefs.bubbleConfig,
                isPaused = state.isPaused,
                remainingSeconds = state.remainingSeconds,
                appIcon = icon,
                centerTag = tag,
                accentColorOverride = accentOverride
            )
        }

        val dualSizePx = ((currentPrefs.bubbleConfig.sizeDp * 0.88f) * density).toInt().coerceAtLeast((52 * density).toInt())
        upBubbleView?.let { view ->
            val params = upBubbleParams
            if (params != null && (params.width != dualSizePx || params.height != dualSizePx)) {
                params.width = dualSizePx
                params.height = dualSizePx
                runCatching { windowManager.updateViewLayout(view, params) }
            }
            view.updateState(
                config = currentPrefs.bubbleConfig.copy(showAppIcon = false),
                isPaused = state.isUpPaused,
                remainingSeconds = if (state.isUpPaused) state.remainingSeconds else 0,
                appIcon = null,
                centerTag = "▲ UP",
                accentColorOverride = Color.parseColor("#F59E0B")
            )
        }

        downBubbleView?.let { view ->
            val params = downBubbleParams
            if (params != null && (params.width != dualSizePx || params.height != dualSizePx)) {
                params.width = dualSizePx
                params.height = dualSizePx
                runCatching { windowManager.updateViewLayout(view, params) }
            }
            view.updateState(
                config = currentPrefs.bubbleConfig.copy(showAppIcon = false),
                isPaused = state.isDownPaused,
                remainingSeconds = if (state.isDownPaused) state.remainingSeconds else 0,
                appIcon = null,
                centerTag = "▼ DN",
                accentColorOverride = Color.parseColor("#06B6D4")
            )
        }
    }

    private fun showQuickMenu(anchor: WindowManager.LayoutParams) {
        if (!Settings.canDrawOverlays(this)) return
        dismissQuickMenu()
        val density = resources.displayMetrics.density

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            val padH = (10 * density).toInt()
            val padV = (6 * density).toInt()
            setPadding(padH, padV, padH, padV)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F21A1C20"))
                cornerRadius = 24f * density
                setStroke((1 * density).toInt().coerceAtLeast(1), Color.parseColor("#44FFFFFF"))
            }
        }

        fun makeAction(label: String, textColor: Int, onClick: () -> Unit): TextView {
            return TextView(this).apply {
                text = label
                setTextColor(textColor)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
                val padX = (10 * density).toInt()
                val padY = (8 * density).toInt()
                setPadding(padX, padY, padX, padY)
                setOnClickListener {
                    dismissQuickMenu()
                    onClick()
                }
            }
        }

        container.addView(makeAction("Tudo", Color.parseColor("#EF4444")) {
            scope.launch { repo.updateTrafficRule(currentPrefs.trafficRule.copy(direction = CutDirection.BOTH)) }
            applyPauseFlags(true, true, "Menu rápido", "Tudo")
        })
        container.addView(makeAction("UP", Color.parseColor("#F59E0B")) {
            scope.launch { repo.updateTrafficRule(currentPrefs.trafficRule.copy(direction = CutDirection.UPLOAD)) }
            applyPauseFlags(true, false, "Menu rápido", "Upload")
        })
        container.addView(makeAction("DOWN", Color.parseColor("#06B6D4")) {
            scope.launch { repo.updateTrafficRule(currentPrefs.trafficRule.copy(direction = CutDirection.DOWNLOAD)) }
            applyPauseFlags(false, true, "Menu rápido", "Download")
        })
        val firstPkg = activePackages.firstOrNull() ?: currentPrefs.selectedPackages.firstOrNull()
        if (firstPkg != null) {
            container.addView(makeAction("Abrir", Color.parseColor("#60B2FF")) {
                packageManager.getLaunchIntentForPackage(firstPkg)?.let {
                    it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching { startActivity(it) }
                }
            })
        }
        container.addView(makeAction("Sair", Color.parseColor("#9CA3AF")) { shutdownEverything() })

        val menuParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            val screenW = resources.displayMetrics.widthPixels
            val screenH = resources.displayMetrics.heightPixels
            val targetY = anchor.y - (52 * density).toInt()
            y = if (targetY < (60 * density).toInt()) anchor.y + anchor.height + (10 * density).toInt() else targetY.coerceAtMost(screenH - 120)
            x = (anchor.x - (70 * density).toInt()).coerceIn((8 * density).toInt(), (screenW - (280 * density).toInt()).coerceAtLeast(8))
        }

        runCatching {
            windowManager.addView(container, menuParams)
            quickMenuView = container
        }

        scope.launch {
            delay(4800L)
            if (quickMenuView === container) dismissQuickMenu()
        }
    }

    private fun dismissQuickMenu() {
        val view = quickMenuView ?: return
        runCatching { windowManager.removeView(view) }
        quickMenuView = null
    }

    private fun removeSingleBubble() {
        singleBubbleView?.let { runCatching { windowManager.removeView(it) } }
        singleBubbleView = null
        singleBubbleParams = null
    }

    private fun removeDualBubbles() {
        upBubbleView?.let { runCatching { windowManager.removeView(it) } }
        upBubbleView = null
        upBubbleParams = null
        downBubbleView?.let { runCatching { windowManager.removeView(it) } }
        downBubbleView = null
        downBubbleParams = null
    }

    private fun syncCrosshairOverlay() {
        val shouldShow = RuntimeStateHolder.runtimeState.value.isRunning &&
            currentPrefs.crosshairConfig.enabled &&
            Settings.canDrawOverlays(this)

        if (!shouldShow) {
            removeCrosshairOverlay()
            return
        }

        val density = resources.displayMetrics.density
        val sizePx = (currentPrefs.crosshairConfig.sizeDp * density).toInt().coerceAtLeast((20 * density).toInt())
        val existing = crosshairView
        if (existing != null) {
            val params = existing.layoutParams as? WindowManager.LayoutParams
            if (params != null && (params.width != sizePx || params.height != sizePx)) {
                params.width = sizePx
                params.height = sizePx
                runCatching { windowManager.updateViewLayout(existing, params) }
            }
            existing.updateConfig(currentPrefs.crosshairConfig)
            return
        }

        val view = CrosshairOverlayView(this).apply { updateConfig(currentPrefs.crosshairConfig) }
        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.CENTER }
        runCatching {
            windowManager.addView(view, params)
            crosshairView = view
        }
    }

    private fun removeCrosshairOverlay() {
        crosshairView?.let { runCatching { windowManager.removeView(it) } }
        crosshairView = null
    }

    private fun syncShakeListener() {
        val manager = sensorManager ?: return
        manager.unregisterListener(this)
        if (RuntimeStateHolder.runtimeState.value.isRunning && currentPrefs.shakeEnabled) {
            val accel = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return
            manager.registerListener(this, accel, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || !currentPrefs.shakeEnabled) return
        if (!RuntimeStateHolder.runtimeState.value.isRunning) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        val gForce = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH
        val threshold = 3.2f - (currentPrefs.shakeSensitivity.coerceIn(0.1f, 1f) * 1.45f)
        val now = System.currentTimeMillis()
        if (gForce > threshold && now - lastShakeMillis > 1200L) {
            lastShakeMillis = now
            toggleDefaultRule("Agitar")
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun updateNotification() {
        if (!RuntimeStateHolder.runtimeState.value.isRunning) return
        val state = RuntimeStateHolder.runtimeState.value
        NotificationHelper.updateNotification(
            context = this,
            isPaused = state.isPaused,
            remainingSeconds = state.remainingSeconds,
            appSummary = buildAppSummary(),
            showActions = currentPrefs.notificationControlEnabled
        )
    }

    private fun buildAppSummary(): String {
        val pkgs = activePackages.ifEmpty { currentPrefs.selectedPackages }
        if (pkgs.isEmpty()) return "Nenhum app"
        val first = appsProvider.getAppLabel(pkgs.first())
        return if (pkgs.size == 1) first else "$first +${pkgs.size - 1}"
    }

    private fun vibrateTap(ms: Long) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(ms)
            }
        }
    }

    private fun overlayWindowType(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
    }

    private fun shutdownEverything() {
        countdownJob?.cancel()
        longPressJob?.cancel()
        sensorManager?.unregisterListener(this)
        if (RuntimeStateHolder.runtimeState.value.isPaused) {
            resumeAll(recordLog = true)
        }
        NetPauseVpnService.shutdown(this)
        dismissQuickMenu()
        removeCrosshairOverlay()
        removeSingleBubble()
        removeDualBubbles()

        standbyNoOverlay = false
        RuntimeStateHolder.updateRuntime {
            it.copy(
                isRunning = false,
                isUpPaused = false,
                isDownPaused = false,
                remainingSeconds = 0,
                pausedSinceMillis = 0L,
                connectedSinceMillis = 0L,
                sessionBytesTransferred = 0L
            )
        }
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        stopSelf()
    }

    override fun onDestroy() {
        sensorManager?.unregisterListener(this)
        countdownJob?.cancel()
        longPressJob?.cancel()
        dismissQuickMenu()
        removeCrosshairOverlay()
        removeSingleBubble()
        removeDualBubbles()
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.example.action.OVERLAY_START"
        const val ACTION_START_STANDBY = "com.example.action.OVERLAY_START_STANDBY"
        const val ACTION_STOP = "com.example.action.OVERLAY_STOP"
        const val ACTION_TOGGLE_PAUSE = "com.example.action.OVERLAY_TOGGLE_PAUSE"
        const val ACTION_TOGGLE_UP = "com.example.action.OVERLAY_TOGGLE_UP"
        const val ACTION_TOGGLE_DOWN = "com.example.action.OVERLAY_TOGGLE_DOWN"
        const val ACTION_SYNC_OVERLAY = "com.example.action.OVERLAY_SYNC"
        const val EXTRA_PACKAGES = "extra_packages"
        const val EXTRA_MODE_ID = "extra_mode_id"
        const val EXTRA_SOURCE = "extra_source"

        fun startStandby(context: Context, packages: List<String>) {
            val intent = Intent(context, OverlayControllerService::class.java).apply {
                action = ACTION_START_STANDBY
                putStringArrayListExtra(EXTRA_PACKAGES, ArrayList(packages))
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun start(context: Context, packages: List<String>, mode: ConnectionMode) {
            val intent = Intent(context, OverlayControllerService::class.java).apply {
                action = ACTION_START
                putStringArrayListExtra(EXTRA_PACKAGES, ArrayList(packages))
                putExtra(EXTRA_MODE_ID, mode.id)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun togglePause(context: Context, source: String = "App") {
            val intent = Intent(context, OverlayControllerService::class.java).apply {
                action = ACTION_TOGGLE_PAUSE
                putExtra(EXTRA_SOURCE, source)
            }
            runCatching { context.startService(intent) }
        }

        fun toggleUpload(context: Context, source: String = "App UP") {
            val intent = Intent(context, OverlayControllerService::class.java).apply {
                action = ACTION_TOGGLE_UP
                putExtra(EXTRA_SOURCE, source)
            }
            runCatching { context.startService(intent) }
        }

        fun toggleDownload(context: Context, source: String = "App DOWN") {
            val intent = Intent(context, OverlayControllerService::class.java).apply {
                action = ACTION_TOGGLE_DOWN
                putExtra(EXTRA_SOURCE, source)
            }
            runCatching { context.startService(intent) }
        }

        fun stop(context: Context) {
            val intent = Intent(context, OverlayControllerService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching { context.startService(intent) }
        }
    }
}
