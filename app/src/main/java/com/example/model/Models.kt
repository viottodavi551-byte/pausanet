package com.example.model

import androidx.compose.ui.graphics.Color

enum class ConnectionMode(val id: String, val label: String, val shortDesc: String) {
    BASIC("basic", "Conexão básica", "Pausa imediata sob demanda"),
    TIMED("timed", "Pausa temporizada", "Retoma automaticamente ao fim do tempo"),
    MANUAL("manual", "Somente manual", "Fica pausado até você tocar novamente")
}

enum class CutDirection(val id: String, val label: String, val shortLabel: String) {
    BOTH("both", "Tudo", "▲▼ Tudo"),
    UPLOAD("upload", "Upload", "▲ UP"),
    DOWNLOAD("download", "Download", "▼ DOWN"),
    CUSTOM("custom", "Personalizado", "Custom");

    companion object {
        fun fromId(id: String): CutDirection =
            entries.firstOrNull { it.id == id } ?: BOTH
    }
}

enum class BubbleColorPreset(val id: String, val label: String, val colorLong: Long) {
    RED("red", "Coral", 0xFFEF4444),
    AMBER("amber", "Âmbar", 0xFFF59E0B),
    BLUE("blue", "Azul", 0xFF1E88FF),
    PURPLE("purple", "Violeta", 0xFFA855F7),
    CYAN("cyan", "Ciano", 0xFF06B6D4);

    val color: Color get() = Color(colorLong)

    companion object {
        fun fromId(id: String): BubbleColorPreset =
            entries.firstOrNull { it.id == id } ?: RED
    }
}

data class DirectionRule(
    val cutAll: Boolean = true,
    val lossPercent: Int = 0,
    val delayMs: Int = 0,
    val pulseEnabled: Boolean = false,
    val pulseOnMs: Int = 400,
    val pulseOffMs: Int = 400
) {
    fun summaryText(): String = when {
        cutAll -> "Corte 100%"
        pulseEnabled -> "Pulso ${pulseOffMs}ms"
        lossPercent > 0 && delayMs > 0 -> "${lossPercent}% • ${delayMs}ms"
        lossPercent > 0 -> "Perda ${lossPercent}%"
        delayMs > 0 -> "Atraso ${delayMs}ms"
        else -> "Livre"
    }

    fun isFiltering(): Boolean = cutAll || lossPercent > 0 || delayMs > 0 || pulseEnabled
}

data class TrafficRuleConfig(
    val direction: CutDirection = CutDirection.BOTH,
    val uploadRule: DirectionRule = DirectionRule(cutAll = true),
    val downloadRule: DirectionRule = DirectionRule(cutAll = true)
) {
    /**
     * Resolves the effective upload rule when the given direction is paused.
     */
    fun effectiveUploadRule(isUpPaused: Boolean): DirectionRule {
        if (!isUpPaused) return DirectionRule(cutAll = false)
        return when (direction) {
            CutDirection.BOTH -> DirectionRule(cutAll = true)
            CutDirection.UPLOAD -> DirectionRule(cutAll = true)
            CutDirection.DOWNLOAD -> DirectionRule(cutAll = false)
            CutDirection.CUSTOM -> uploadRule
        }
    }

    /**
     * Resolves the effective download rule when the given direction is paused.
     */
    fun effectiveDownloadRule(isDownPaused: Boolean): DirectionRule {
        if (!isDownPaused) return DirectionRule(cutAll = false)
        return when (direction) {
            CutDirection.BOTH -> DirectionRule(cutAll = true)
            CutDirection.UPLOAD -> DirectionRule(cutAll = false)
            CutDirection.DOWNLOAD -> DirectionRule(cutAll = true)
            CutDirection.CUSTOM -> downloadRule
        }
    }
}

data class EngineConfig(
    val highPriorityThread: Boolean = true,
    val wifiLowLatencyLock: Boolean = true,
    val dualButtonsEnabled: Boolean = false,
    val preWarmTunnelEnabled: Boolean = true
)

data class LiveTrafficStats(
    val upPacketsForwarded: Long = 0L,
    val upPacketsDropped: Long = 0L,
    val downPacketsForwarded: Long = 0L,
    val downPacketsDropped: Long = 0L,
    val upBytesPerSec: Long = 0L,
    val downBytesPerSec: Long = 0L
)

data class FloatingBubbleConfig(
    val sizeDp: Float = 76f,
    val opacity: Float = 0.88f,
    val snapToEdge: Boolean = false,
    val showAppIcon: Boolean = true,
    val pauseColorId: String = BubbleColorPreset.RED.id,
    val autoResumeSeconds: Int = 10
) {
    val pauseColor: Color get() = BubbleColorPreset.fromId(pauseColorId).color
    val pauseColorInt: Int get() = BubbleColorPreset.fromId(pauseColorId).colorLong.toInt()
}

data class CrosshairConfig(
    val enabled: Boolean = false,
    val sizeDp: Float = 28f,
    val thicknessDp: Float = 2f,
    val colorId: String = BubbleColorPreset.CYAN.id
) {
    val color: Color get() = BubbleColorPreset.fromId(colorId).color
    val colorInt: Int get() = BubbleColorPreset.fromId(colorId).colorLong.toInt()
}

data class SavedProfile(
    val id: String,
    val name: String,
    val packageNames: List<String>,
    val mode: ConnectionMode,
    val bubbleConfig: FloatingBubbleConfig,
    val trafficRule: TrafficRuleConfig = TrafficRuleConfig(),
    val dualButtonsEnabled: Boolean = false,
    val createdAtMillis: Long
)

data class PauseLogEntry(
    val id: String,
    val appNames: List<String>,
    val startedAtMillis: Long,
    val durationSeconds: Int,
    val source: String,
    val directionLabel: String = "Tudo"
)

data class InstalledAppInfo(
    val packageName: String,
    val label: String
)

data class AppPreferences(
    val selectedPackages: List<String> = emptyList(),
    val mode: ConnectionMode = ConnectionMode.BASIC,
    val bubbleConfig: FloatingBubbleConfig = FloatingBubbleConfig(),
    val crosshairConfig: CrosshairConfig = CrosshairConfig(),
    val trafficRule: TrafficRuleConfig = TrafficRuleConfig(),
    val engineConfig: EngineConfig = EngineConfig(),
    val shakeEnabled: Boolean = false,
    val shakeSensitivity: Float = 0.55f,
    val notificationControlEnabled: Boolean = true,
    val classicModeEnabled: Boolean = false,
    val allowLandscape: Boolean = true,
    val classicSelectedServerId: String = "auto",
    val classicFavoriteServerIds: List<String> = emptyList(),
    val profiles: List<SavedProfile> = emptyList(),
    val history: List<PauseLogEntry> = emptyList()
)

data class ServiceRuntimeState(
    val isRunning: Boolean = false,
    val isUpPaused: Boolean = false,
    val isDownPaused: Boolean = false,
    val remainingSeconds: Int = 0,
    val pausedSinceMillis: Long = 0L,
    val connectedSinceMillis: Long = 0L,
    val sessionBytesTransferred: Long = 0L,
    val activePackages: List<String> = emptyList(),
    val activeMode: ConnectionMode = ConnectionMode.BASIC,
    val activeDirection: CutDirection = CutDirection.BOTH,
    val stats: LiveTrafficStats = LiveTrafficStats(),
    val vpnError: String? = null
) {
    val isPaused: Boolean get() = isUpPaused || isDownPaused
}

data class PermissionsState(
    val overlayGranted: Boolean = false,
    val vpnPrepared: Boolean = false,
    val notificationsGranted: Boolean = true
)

enum class AppTab(val label: String) {
    HOME("Início"),
    PROFILES("Perfis"),
    SETTINGS("Configurações")
}

val AUTO_RESUME_OPTIONS: List<Pair<Int, String>> = listOf(
    0 to "Manual",
    3 to "3s",
    5 to "5s",
    10 to "10s",
    30 to "30s",
    60 to "1 min",
    300 to "5 min"
)
