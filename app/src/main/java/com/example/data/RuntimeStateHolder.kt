package com.example.data

import com.example.model.AppPreferences
import com.example.model.ServiceRuntimeState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Shared in-process state bus synchronizing the Compose UI, OverlayControllerService,
 * and NetPauseVpnService. Volatile fast flags give <1ms switching inside the hot TUN loop.
 */
object RuntimeStateHolder {
    private val _runtimeState = MutableStateFlow(ServiceRuntimeState())
    val runtimeState: StateFlow<ServiceRuntimeState> = _runtimeState.asStateFlow()

    private val _livePreferences = MutableStateFlow(AppPreferences())
    val livePreferences: StateFlow<AppPreferences> = _livePreferences.asStateFlow()

    @Volatile
    var fastUpPaused: Boolean = false
        private set

    @Volatile
    var fastDownPaused: Boolean = false
        private set

    fun setFastPauseFlags(upPaused: Boolean, downPaused: Boolean) {
        fastUpPaused = upPaused
        fastDownPaused = downPaused
    }

    fun updateRuntime(transform: (ServiceRuntimeState) -> ServiceRuntimeState) {
        _runtimeState.update { prev ->
            val next = transform(prev)
            fastUpPaused = next.isUpPaused
            fastDownPaused = next.isDownPaused
            next
        }
    }

    fun setLivePreferences(prefs: AppPreferences) {
        _livePreferences.value = prefs
    }
}
