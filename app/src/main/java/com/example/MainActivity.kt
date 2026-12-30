package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppTab
import com.example.ui.MainViewModel
import com.example.ui.components.AppPickerBottomSheet
import com.example.ui.components.BubbleCustomizationSheet
import com.example.ui.components.CrosshairCustomizationSheet
import com.example.ui.components.SimpleInfoDialog
import com.example.ui.components.TrafficRulesSheet
import com.example.ui.screens.ClassicModeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfilesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BgGraphite
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.NavBarBg
import com.example.ui.theme.NavPillActive
import com.example.ui.theme.PausaNetTheme
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            PausaNetTheme {
                PausaNetAppRoot(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissions()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PausaNetAppRoot(viewModel: MainViewModel) {
    val context = LocalContext.current
    val isPrefsLoaded by viewModel.isPrefsLoaded.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val runtime by viewModel.runtimeState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val isLoadingApps by viewModel.isLoadingApps.collectAsStateWithLifecycle()
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()
    val previewUpPaused by viewModel.previewUpPaused.collectAsStateWithLifecycle()
    val previewDownPaused by viewModel.previewDownPaused.collectAsStateWithLifecycle()
    val userMessage by viewModel.userMessage.collectAsStateWithLifecycle()

    LaunchedEffect(prefs.allowLandscape, isPrefsLoaded) {
        if (isPrefsLoaded) {
            (context as? Activity)?.requestedOrientation = if (prefs.allowLandscape) {
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            } else {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        }
    }

    var showAppPicker by remember { mutableStateOf(false) }
    var showBubbleSheet by remember { mutableStateOf(false) }
    var showRulesSheet by remember { mutableStateOf(false) }
    var showCrosshairSheet by remember { mutableStateOf(false) }
    var showClassicSettingsSheet by remember { mutableStateOf(false) }
    var showQuickHelp by remember { mutableStateOf(false) }
    var showOverlayDialog by remember { mutableStateOf(false) }
    var showVpnDialog by remember { mutableStateOf(false) }
    var pendingStartAction by remember { mutableStateOf<String?>(null) } // "full" or "standby"
    var classicConnectTrigger by remember { mutableStateOf(0) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(userMessage) {
        val msg = userMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearMessage()
    }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.refreshPermissions()
    }

    val overlaySettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshPermissions()
        if (pendingStartAction == "full" && Settings.canDrawOverlays(context)) {
            val vpnIntent = viewModel.prepareVpnIntent()
            if (vpnIntent != null) {
                showVpnDialog = true
            } else {
                pendingStartAction = null
                viewModel.startServiceNow()
            }
        }
    }

    val vpnConsentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        viewModel.refreshPermissions()
        val action = pendingStartAction
        pendingStartAction = null
        if (result.resultCode == Activity.RESULT_OK) {
            when (action) {
                "full" -> viewModel.startServiceNow()
                "standby" -> {
                    viewModel.startStandbyVpn()
                    classicConnectTrigger++
                }
            }
        } else {
            viewModel.showMessage("Autorização de VPN cancelada.")
        }
    }

    fun launchOverlayPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
        runCatching { overlaySettingsLauncher.launch(intent) }
    }

    fun launchVpnConsent() {
        val vpnIntent = viewModel.prepareVpnIntent()
        if (vpnIntent != null) {
            runCatching { vpnConsentLauncher.launch(vpnIntent) }
        } else {
            viewModel.refreshPermissions()
            when (pendingStartAction) {
                "full" -> {
                    pendingStartAction = null
                    viewModel.startServiceNow()
                }
                "standby" -> {
                    pendingStartAction = null
                    viewModel.startStandbyVpn()
                    classicConnectTrigger++
                }
            }
        }
    }

    fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permissions.notificationsGranted) {
            notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun attemptStartService() {
        if (prefs.selectedPackages.isEmpty()) {
            viewModel.showMessage("Escolha ao menos um aplicativo para pausar.")
            showAppPicker = true
            return
        }
        viewModel.refreshPermissions()
        requestNotificationPermissionIfNeeded()

        if (!Settings.canDrawOverlays(context)) {
            pendingStartAction = "full"
            showOverlayDialog = true
            return
        }
        val vpnIntent = viewModel.prepareVpnIntent()
        if (vpnIntent != null) {
            pendingStartAction = "full"
            showVpnDialog = true
            return
        }
        viewModel.startServiceNow()
    }

    fun requestClassicStandbyConnect() {
        viewModel.refreshPermissions()
        requestNotificationPermissionIfNeeded()
        val vpnIntent = viewModel.prepareVpnIntent()
        if (vpnIntent != null) {
            pendingStartAction = "standby"
            showVpnDialog = true
            return
        }
        viewModel.startStandbyVpn()
        classicConnectTrigger++
    }

    fun disconnectClassicStandby() {
        viewModel.stopServiceNow()
    }

    // Hold blank dark background for a few ms until DataStore loads last UI mode (prevents mode flash on force-stop reopen)
    if (!isPrefsLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BgGraphite)
        )
        return
    }

    if (prefs.classicModeEnabled) {
        ClassicModeScreen(
            prefs = prefs,
            runtime = runtime,
            classicConnectTrigger = classicConnectTrigger,
            installedApps = installedApps,
            isLoadingApps = isLoadingApps,
            getAppIcon = viewModel::getAppIcon,
            onLoadInstalledApps = viewModel::loadInstalledApps,
            onTogglePackage = viewModel::togglePackageSelected,
            onRequestStandbyConnect = ::requestClassicStandbyConnect,
            onDisconnectStandby = ::disconnectClassicStandby,
            onSelectServer = viewModel::setClassicSelectedServer,
            onToggleFavoriteServer = viewModel::toggleClassicFavoriteServer,
            onToggleAutoPreWarm = { enabled ->
                viewModel.updateEngineConfig(prefs.engineConfig.copy(preWarmTunnelEnabled = enabled))
            },
            onToggleNotificationControl = viewModel::toggleNotificationControl,
            onOpenRulesSheet = { showRulesSheet = true },
            onOpenSettingsSheet = { showClassicSettingsSheet = true },
            onAboutReturnToAdvanced = {
                viewModel.setClassicModeEnabled(false)
                viewModel.selectTab(AppTab.HOME)
            }
        )
    } else {
        Scaffold(
            containerColor = BgGraphite,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavBarBg)
                ) {
                    HorizontalDivider(color = BorderSubtle, thickness = 0.8.dp)
                    NavigationBar(
                        containerColor = NavBarBg,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 0.dp
                    ) {
                        val items = listOf(
                            Triple(AppTab.HOME, Icons.Filled.Home, Icons.Outlined.Home),
                            Triple(AppTab.PROFILES, Icons.Filled.Layers, Icons.Outlined.Layers),
                            Triple(AppTab.SETTINGS, Icons.Filled.Settings, Icons.Outlined.Settings)
                        )
                        items.forEach { (tab, filledIcon, outlinedIcon) ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) filledIcon else outlinedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TextPrimary,
                                    selectedTextColor = TextPrimary,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = NavPillActive
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(BgGraphite)
            ) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "tab_content"
                ) { tab ->
                    when (tab) {
                        AppTab.HOME -> HomeScreen(
                            prefs = prefs,
                            runtime = runtime,
                            previewUpPaused = previewUpPaused,
                            previewDownPaused = previewDownPaused,
                            getAppLabel = viewModel::getAppLabel,
                            getAppIcon = viewModel::getAppIcon,
                            onSingleBubbleTap = {
                                if (runtime.isRunning) viewModel.toggleRealPause()
                                else viewModel.togglePreviewSingle()
                            },
                            onUpBubbleTap = {
                                if (runtime.isRunning) viewModel.toggleRealUpload()
                                else viewModel.togglePreviewUp()
                            },
                            onDownBubbleTap = {
                                if (runtime.isRunning) viewModel.toggleRealDownload()
                                else viewModel.togglePreviewDown()
                            },
                            onSelectMode = viewModel::setConnectionMode,
                            onSelectDirection = viewModel::setCutDirection,
                            onOpenRulesSheet = { showRulesSheet = true },
                            onToggleDualButtons = viewModel::toggleDualButtons,
                            onOpenAppPicker = {
                                viewModel.loadInstalledApps()
                                showAppPicker = true
                            },
                            onRemoveApp = viewModel::removePackage,
                            onOpenTargetApp = viewModel::launchTargetApp,
                            onStartService = ::attemptStartService,
                            onTogglePause = viewModel::toggleRealPause,
                            onToggleUpload = viewModel::toggleRealUpload,
                            onToggleDownload = viewModel::toggleRealDownload,
                            onStopService = viewModel::stopServiceNow,
                            onOpenBubbleCustomization = { showBubbleSheet = true },
                            onToggleShake = viewModel::toggleShakeEnabled,
                            onToggleNotificationControl = viewModel::toggleNotificationControl,
                            onOpenCrosshairCustomization = { showCrosshairSheet = true },
                            onOpenQuickHelp = { showQuickHelp = true },
                            onSwitchToClassic = { viewModel.setClassicModeEnabled(true) }
                        )
                        AppTab.PROFILES -> ProfilesScreen(
                            prefs = prefs,
                            getAppLabel = viewModel::getAppLabel,
                            onSaveProfile = viewModel::saveCurrentAsProfile,
                            onApplyProfile = viewModel::applyProfile,
                            onDeleteProfile = viewModel::deleteProfile,
                            onClearHistory = viewModel::clearHistory,
                            onBackHome = { viewModel.selectTab(AppTab.HOME) }
                        )
                        AppTab.SETTINGS -> SettingsScreen(
                            prefs = prefs,
                            permissions = permissions,
                            onEngineConfigChange = viewModel::updateEngineConfig,
                            onClassicModeChange = viewModel::setClassicModeEnabled,
                            onAllowLandscapeChange = viewModel::setAllowLandscape,
                            onRequestOverlayPermission = ::launchOverlayPermissionSettings,
                            onRequestVpnPermission = ::launchVpnConsent,
                            onRequestNotificationPermission = ::requestNotificationPermissionIfNeeded,
                            onOpenBatterySettings = {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                                }
                            },
                            onShakeSensitivityChange = viewModel::setShakeSensitivity,
                            onDefaultTimerChange = { sec ->
                                viewModel.updateBubbleConfig(prefs.bubbleConfig.copy(autoResumeSeconds = sec))
                            },
                            onResetDefaults = viewModel::resetDefaults,
                            onBackHome = { viewModel.selectTab(AppTab.HOME) }
                        )
                    }
                }
            }
        }
    }

    if (showClassicSettingsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showClassicSettingsSheet = false },
            sheetState = sheetState,
            containerColor = SurfaceCard
        ) {
            SettingsScreen(
                prefs = prefs,
                permissions = permissions,
                onEngineConfigChange = viewModel::updateEngineConfig,
                onClassicModeChange = { enabled ->
                    viewModel.setClassicModeEnabled(enabled)
                    if (!enabled) showClassicSettingsSheet = false
                },
                onAllowLandscapeChange = viewModel::setAllowLandscape,
                onRequestOverlayPermission = ::launchOverlayPermissionSettings,
                onRequestVpnPermission = ::launchVpnConsent,
                onRequestNotificationPermission = ::requestNotificationPermissionIfNeeded,
                onOpenBatterySettings = {
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                    }
                },
                onShakeSensitivityChange = viewModel::setShakeSensitivity,
                onDefaultTimerChange = { sec ->
                    viewModel.updateBubbleConfig(prefs.bubbleConfig.copy(autoResumeSeconds = sec))
                },
                onResetDefaults = viewModel::resetDefaults,
                onBackHome = { showClassicSettingsSheet = false },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showAppPicker) {
        AppPickerBottomSheet(
            apps = installedApps,
            isLoading = isLoadingApps,
            selectedPackages = prefs.selectedPackages,
            getIcon = viewModel::getAppIcon,
            onTogglePackage = viewModel::togglePackageSelected,
            onDismiss = { showAppPicker = false }
        )
    }

    if (showBubbleSheet) {
        val firstIcon = prefs.selectedPackages.firstOrNull()?.let { viewModel.getAppIcon(it) }
        BubbleCustomizationSheet(
            config = prefs.bubbleConfig,
            appIcon = firstIcon,
            onChange = viewModel::updateBubbleConfig,
            onDismiss = { showBubbleSheet = false }
        )
    }

    if (showRulesSheet) {
        TrafficRulesSheet(
            trafficRule = prefs.trafficRule,
            engineConfig = prefs.engineConfig,
            onRuleChange = viewModel::updateTrafficRule,
            onEngineChange = viewModel::updateEngineConfig,
            onDismiss = { showRulesSheet = false }
        )
    }

    if (showCrosshairSheet) {
        CrosshairCustomizationSheet(
            config = prefs.crosshairConfig,
            onChange = viewModel::updateCrosshairConfig,
            onDismiss = { showCrosshairSheet = false }
        )
    }

    if (showQuickHelp) {
        SimpleInfoDialog(
            title = stringResource(R.string.quick_activation_help_title),
            body = stringResource(R.string.quick_activation_help_body),
            onConfirm = { showQuickHelp = false },
            onDismiss = { showQuickHelp = false }
        )
    }

    if (showOverlayDialog) {
        SimpleInfoDialog(
            title = stringResource(R.string.perm_overlay_title),
            body = stringResource(R.string.perm_overlay_desc),
            confirmLabel = stringResource(R.string.perm_grant),
            dismissLabel = stringResource(R.string.cancel),
            onConfirm = {
                showOverlayDialog = false
                launchOverlayPermissionSettings()
            },
            onDismiss = {
                showOverlayDialog = false
                pendingStartAction = null
            }
        )
    }

    if (showVpnDialog) {
        SimpleInfoDialog(
            title = stringResource(R.string.perm_vpn_title),
            body = stringResource(R.string.perm_vpn_desc),
            confirmLabel = stringResource(R.string.perm_grant),
            dismissLabel = stringResource(R.string.cancel),
            onConfirm = {
                showVpnDialog = false
                launchVpnConsent()
            },
            onDismiss = {
                showVpnDialog = false
                pendingStartAction = null
            }
        )
    }
}
