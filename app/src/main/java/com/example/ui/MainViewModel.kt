package com.example.ui

import android.Manifest
import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.VpnService
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferencesRepository
import com.example.data.InstalledAppsProvider
import com.example.data.RuntimeStateHolder
import com.example.model.AppPreferences
import com.example.model.AppTab
import com.example.model.ConnectionMode
import com.example.model.CrosshairConfig
import com.example.model.CutDirection
import com.example.model.EngineConfig
import com.example.model.FloatingBubbleConfig
import com.example.model.InstalledAppInfo
import com.example.model.PermissionsState
import com.example.model.SavedProfile
import com.example.model.ServiceRuntimeState
import com.example.model.TrafficRuleConfig
import com.example.service.OverlayControllerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val repo = AppPreferencesRepository(context)
    val appsProvider = InstalledAppsProvider(context)

    val preferences: StateFlow<AppPreferences> = repo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AppPreferences()
    )

    private val _isPrefsLoaded = MutableStateFlow(false)
    val isPrefsLoaded: StateFlow<Boolean> = _isPrefsLoaded.asStateFlow()

    val runtimeState: StateFlow<ServiceRuntimeState> = RuntimeStateHolder.runtimeState

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _isLoadingApps = MutableStateFlow(false)
    val isLoadingApps: StateFlow<Boolean> = _isLoadingApps.asStateFlow()

    private val _permissions = MutableStateFlow(PermissionsState())
    val permissions: StateFlow<PermissionsState> = _permissions.asStateFlow()

    private val _previewUpPaused = MutableStateFlow(false)
    val previewUpPaused: StateFlow<Boolean> = _previewUpPaused.asStateFlow()

    private val _previewDownPaused = MutableStateFlow(false)
    val previewDownPaused: StateFlow<Boolean> = _previewDownPaused.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    init {
        refreshPermissions()
        loadInstalledApps()
        viewModelScope.launch {
            repo.preferencesFlow.collect { prefs ->
                RuntimeStateHolder.setLivePreferences(prefs)
                if (!_isPrefsLoaded.value) _isPrefsLoaded.value = true
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun clearMessage() {
        _userMessage.value = null
    }

    fun showMessage(msg: String) {
        _userMessage.value = msg
    }

    fun refreshPermissions() {
        val overlayOk = Settings.canDrawOverlays(context)
        val vpnOk = VpnService.prepare(context) == null
        val notifOk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        _permissions.value = PermissionsState(
            overlayGranted = overlayOk,
            vpnPrepared = vpnOk,
            notificationsGranted = notifOk
        )
    }

    fun loadInstalledApps() {
        if (_isLoadingApps.value) return
        viewModelScope.launch {
            _isLoadingApps.value = true
            _installedApps.value = runCatching { appsProvider.loadLaunchableApps() }
                .getOrDefault(emptyList())
            _isLoadingApps.value = false
        }
    }

    fun getAppLabel(packageName: String): String = appsProvider.getAppLabel(packageName)

    fun getAppIcon(packageName: String): Bitmap? = appsProvider.getAppIconBitmap(packageName, 96)

    fun togglePackageSelected(packageName: String) {
        val current = preferences.value.selectedPackages.toMutableList()
        if (current.contains(packageName)) current.remove(packageName) else current.add(packageName)
        viewModelScope.launch { repo.setSelectedPackages(current) }
    }

    fun removePackage(packageName: String) {
        val updated = preferences.value.selectedPackages.filterNot { it == packageName }
        viewModelScope.launch { repo.setSelectedPackages(updated) }
    }

    fun setConnectionMode(mode: ConnectionMode) {
        viewModelScope.launch { repo.setConnectionMode(mode) }
    }

    fun setCutDirection(direction: CutDirection) {
        val next = preferences.value.trafficRule.copy(direction = direction)
        viewModelScope.launch { repo.updateTrafficRule(next) }
        // Keep preview coherent with chosen direction
        when (direction) {
            CutDirection.BOTH -> {
                if (_previewUpPaused.value || _previewDownPaused.value) {
                    _previewUpPaused.value = true
                    _previewDownPaused.value = true
                }
            }
            CutDirection.UPLOAD -> {
                _previewUpPaused.value = true
                _previewDownPaused.value = false
            }
            CutDirection.DOWNLOAD -> {
                _previewUpPaused.value = false
                _previewDownPaused.value = true
            }
            CutDirection.CUSTOM -> Unit
        }
    }

    fun updateTrafficRule(rule: TrafficRuleConfig) {
        viewModelScope.launch { repo.updateTrafficRule(rule) }
    }

    fun updateEngineConfig(config: EngineConfig) {
        viewModelScope.launch { repo.updateEngineConfig(config) }
    }

    fun setClassicModeEnabled(enabled: Boolean) {
        viewModelScope.launch { repo.setClassicModeEnabled(enabled) }
    }

    fun setAllowLandscape(enabled: Boolean) {
        viewModelScope.launch { repo.setAllowLandscape(enabled) }
    }

    fun setClassicSelectedServer(serverId: String) {
        viewModelScope.launch { repo.setClassicSelectedServerId(serverId) }
    }

    fun toggleClassicFavoriteServer(serverId: String) {
        val current = preferences.value.classicFavoriteServerIds.toMutableList()
        if (current.contains(serverId)) current.remove(serverId) else current.add(serverId)
        viewModelScope.launch { repo.setClassicFavoriteServerIds(current) }
    }

    fun toggleDualButtons() {
        val current = preferences.value.engineConfig
        val next = current.copy(dualButtonsEnabled = !current.dualButtonsEnabled)
        viewModelScope.launch {
            repo.updateEngineConfig(next)
            _userMessage.value = if (next.dualButtonsEnabled) {
                "Modo 2 botões flutuantes (UP e DOWN) ativado"
            } else {
                "Modo 1 botão flutuante ativado"
            }
        }
    }

    fun updateBubbleConfig(config: FloatingBubbleConfig) {
        viewModelScope.launch { repo.updateBubbleConfig(config) }
    }

    fun updateCrosshairConfig(config: CrosshairConfig) {
        viewModelScope.launch { repo.updateCrosshairConfig(config) }
    }

    fun toggleShakeEnabled() {
        val next = !preferences.value.shakeEnabled
        viewModelScope.launch {
            repo.setShakeEnabled(next)
            _userMessage.value = if (next) "Agitar telefone ativado" else "Agitar telefone desativado"
        }
    }

    fun setShakeSensitivity(value: Float) {
        viewModelScope.launch { repo.setShakeSensitivity(value) }
    }

    fun toggleNotificationControl() {
        val next = !preferences.value.notificationControlEnabled
        viewModelScope.launch {
            repo.setNotificationControlEnabled(next)
            _userMessage.value = if (next) "Botão na notificação ativado" else "Botão na notificação desativado"
        }
    }

    fun togglePreviewSingle() {
        val any = _previewUpPaused.value || _previewDownPaused.value
        if (any) {
            _previewUpPaused.value = false
            _previewDownPaused.value = false
        } else {
            when (preferences.value.trafficRule.direction) {
                CutDirection.BOTH -> {
                    _previewUpPaused.value = true
                    _previewDownPaused.value = true
                }
                CutDirection.UPLOAD -> _previewUpPaused.value = true
                CutDirection.DOWNLOAD -> _previewDownPaused.value = true
                CutDirection.CUSTOM -> {
                    _previewUpPaused.value = preferences.value.trafficRule.uploadRule.isFiltering()
                    _previewDownPaused.value = preferences.value.trafficRule.downloadRule.isFiltering()
                }
            }
        }
    }

    fun togglePreviewUp() {
        _previewUpPaused.value = !_previewUpPaused.value
    }

    fun togglePreviewDown() {
        _previewDownPaused.value = !_previewDownPaused.value
    }

    fun startServiceNow() {
        val pkgs = preferences.value.selectedPackages
        if (pkgs.isEmpty()) {
            _userMessage.value = "Escolha ao menos um aplicativo primeiro."
            return
        }
        OverlayControllerService.start(context, pkgs, preferences.value.mode)
    }

    fun startStandbyVpn() {
        OverlayControllerService.startStandby(context, preferences.value.selectedPackages)
    }

    fun stopServiceNow() {
        OverlayControllerService.stop(context)
    }

    fun toggleRealPause() {
        val state = runtimeState.value
        if (state.isRunning && preferences.value.engineConfig.preWarmTunnelEnabled) {
            val anyPaused = state.isPaused
            val dir = preferences.value.trafficRule.direction
            val nextUp = !anyPaused && (dir == CutDirection.BOTH || dir == CutDirection.UPLOAD ||
                (dir == CutDirection.CUSTOM && preferences.value.trafficRule.uploadRule.isFiltering()))
            val nextDown = !anyPaused && (dir == CutDirection.BOTH || dir == CutDirection.DOWNLOAD ||
                (dir == CutDirection.CUSTOM && preferences.value.trafficRule.downloadRule.isFiltering()))
            RuntimeStateHolder.setFastPauseFlags(nextUp, nextDown)
        }
        OverlayControllerService.togglePause(context, source = "App")
    }

    fun toggleRealUpload() {
        val state = runtimeState.value
        if (state.isRunning && preferences.value.engineConfig.preWarmTunnelEnabled) {
            RuntimeStateHolder.setFastPauseFlags(!state.isUpPaused, state.isDownPaused)
        }
        OverlayControllerService.toggleUpload(context, source = "App UP")
    }

    fun toggleRealDownload() {
        val state = runtimeState.value
        if (state.isRunning && preferences.value.engineConfig.preWarmTunnelEnabled) {
            RuntimeStateHolder.setFastPauseFlags(state.isUpPaused, !state.isDownPaused)
        }
        OverlayControllerService.toggleDownload(context, source = "App DOWN")
    }

    fun launchTargetApp(packageName: String) {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(intent) }
        } else {
            _userMessage.value = "Não foi possível abrir este aplicativo."
        }
    }

    fun saveCurrentAsProfile(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            _userMessage.value = "Digite um nome para o perfil."
            return
        }
        val prefs = preferences.value
        val profile = SavedProfile(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            packageNames = prefs.selectedPackages,
            mode = prefs.mode,
            bubbleConfig = prefs.bubbleConfig,
            trafficRule = prefs.trafficRule,
            dualButtonsEnabled = prefs.engineConfig.dualButtonsEnabled,
            createdAtMillis = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repo.saveProfile(profile)
            _userMessage.value = "Perfil \"$trimmed\" salvo."
        }
    }

    fun applyProfile(profile: SavedProfile) {
        viewModelScope.launch {
            repo.setSelectedPackages(profile.packageNames)
            repo.setConnectionMode(profile.mode)
            repo.updateBubbleConfig(profile.bubbleConfig)
            repo.updateTrafficRule(profile.trafficRule)
            repo.updateEngineConfig(preferences.value.engineConfig.copy(dualButtonsEnabled = profile.dualButtonsEnabled))
            _selectedTab.value = AppTab.HOME
            _userMessage.value = "Perfil \"${profile.name}\" aplicado."
        }
    }

    fun deleteProfile(profileId: String) {
        viewModelScope.launch {
            repo.deleteProfile(profileId)
            _userMessage.value = "Perfil removido."
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repo.clearHistory()
            _userMessage.value = "Histórico limpo."
        }
    }

    fun resetDefaults() {
        viewModelScope.launch {
            repo.resetDefaults()
            _userMessage.value = "Configurações restauradas."
        }
    }

    fun prepareVpnIntent(): Intent? = VpnService.prepare(context)
}
