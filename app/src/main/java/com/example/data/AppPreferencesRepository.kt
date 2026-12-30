package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppPreferences
import com.example.model.BubbleColorPreset
import com.example.model.ConnectionMode
import com.example.model.CrosshairConfig
import com.example.model.CutDirection
import com.example.model.DirectionRule
import com.example.model.EngineConfig
import com.example.model.FloatingBubbleConfig
import com.example.model.PauseLogEntry
import com.example.model.SavedProfile
import com.example.model.TrafficRuleConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore(name = "pausanet_preferences")

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_PACKAGES = stringPreferencesKey("selected_packages_json")
        val CONNECTION_MODE = stringPreferencesKey("connection_mode")
        val BUBBLE_SIZE = floatPreferencesKey("bubble_size_dp")
        val BUBBLE_OPACITY = floatPreferencesKey("bubble_opacity")
        val BUBBLE_SNAP = booleanPreferencesKey("bubble_snap_edge")
        val BUBBLE_SHOW_ICON = booleanPreferencesKey("bubble_show_icon")
        val BUBBLE_PAUSE_COLOR = stringPreferencesKey("bubble_pause_color")
        val AUTO_RESUME_SEC = intPreferencesKey("auto_resume_seconds")

        val CROSSHAIR_ENABLED = booleanPreferencesKey("crosshair_enabled")
        val CROSSHAIR_SIZE = floatPreferencesKey("crosshair_size_dp")
        val CROSSHAIR_THICKNESS = floatPreferencesKey("crosshair_thickness_dp")
        val CROSSHAIR_COLOR = stringPreferencesKey("crosshair_color")

        val CUT_DIRECTION = stringPreferencesKey("cut_direction")
        val UP_CUT_ALL = booleanPreferencesKey("up_cut_all")
        val UP_LOSS = intPreferencesKey("up_loss_percent")
        val UP_DELAY = intPreferencesKey("up_delay_ms")
        val UP_PULSE_EN = booleanPreferencesKey("up_pulse_enabled")
        val UP_PULSE_ON = intPreferencesKey("up_pulse_on_ms")
        val UP_PULSE_OFF = intPreferencesKey("up_pulse_off_ms")

        val DOWN_CUT_ALL = booleanPreferencesKey("down_cut_all")
        val DOWN_LOSS = intPreferencesKey("down_loss_percent")
        val DOWN_DELAY = intPreferencesKey("down_delay_ms")
        val DOWN_PULSE_EN = booleanPreferencesKey("down_pulse_enabled")
        val DOWN_PULSE_ON = intPreferencesKey("down_pulse_on_ms")
        val DOWN_PULSE_OFF = intPreferencesKey("down_pulse_off_ms")

        val HIGH_PRIORITY = booleanPreferencesKey("engine_high_priority")
        val WIFI_LOW_LATENCY = booleanPreferencesKey("engine_wifi_low_latency")
        val DUAL_BUTTONS = booleanPreferencesKey("engine_dual_buttons")
        val PRE_WARM_TUNNEL = booleanPreferencesKey("engine_pre_warm_tunnel")
        val CLASSIC_MODE = booleanPreferencesKey("ui_classic_mode")
        val ALLOW_LANDSCAPE = booleanPreferencesKey("ui_allow_landscape")
        val CLASSIC_SERVER_ID = stringPreferencesKey("classic_selected_server_id")
        val CLASSIC_FAVORITES_JSON = stringPreferencesKey("classic_favorite_servers_json")

        val SHAKE_ENABLED = booleanPreferencesKey("shake_enabled")
        val SHAKE_SENSITIVITY = floatPreferencesKey("shake_sensitivity")
        val NOTIF_CONTROL = booleanPreferencesKey("notif_control_enabled")

        val PROFILES_JSON = stringPreferencesKey("profiles_json")
        val HISTORY_JSON = stringPreferencesKey("history_json")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        mapPreferences(prefs)
    }

    private fun mapPreferences(prefs: Preferences): AppPreferences {
        val modeId = prefs[Keys.CONNECTION_MODE] ?: ConnectionMode.BASIC.id
        val mode = ConnectionMode.entries.firstOrNull { it.id == modeId } ?: ConnectionMode.BASIC

        val bubbleConfig = FloatingBubbleConfig(
            sizeDp = prefs[Keys.BUBBLE_SIZE] ?: 76f,
            opacity = prefs[Keys.BUBBLE_OPACITY] ?: 0.88f,
            snapToEdge = prefs[Keys.BUBBLE_SNAP] ?: false,
            showAppIcon = prefs[Keys.BUBBLE_SHOW_ICON] ?: true,
            pauseColorId = prefs[Keys.BUBBLE_PAUSE_COLOR] ?: BubbleColorPreset.RED.id,
            autoResumeSeconds = prefs[Keys.AUTO_RESUME_SEC] ?: 10
        )

        val crosshairConfig = CrosshairConfig(
            enabled = prefs[Keys.CROSSHAIR_ENABLED] ?: false,
            sizeDp = prefs[Keys.CROSSHAIR_SIZE] ?: 28f,
            thicknessDp = prefs[Keys.CROSSHAIR_THICKNESS] ?: 2f,
            colorId = prefs[Keys.CROSSHAIR_COLOR] ?: BubbleColorPreset.CYAN.id
        )

        val trafficRule = TrafficRuleConfig(
            direction = CutDirection.fromId(prefs[Keys.CUT_DIRECTION] ?: CutDirection.BOTH.id),
            uploadRule = DirectionRule(
                cutAll = prefs[Keys.UP_CUT_ALL] ?: true,
                lossPercent = prefs[Keys.UP_LOSS] ?: 0,
                delayMs = prefs[Keys.UP_DELAY] ?: 0,
                pulseEnabled = prefs[Keys.UP_PULSE_EN] ?: false,
                pulseOnMs = prefs[Keys.UP_PULSE_ON] ?: 400,
                pulseOffMs = prefs[Keys.UP_PULSE_OFF] ?: 400
            ),
            downloadRule = DirectionRule(
                cutAll = prefs[Keys.DOWN_CUT_ALL] ?: true,
                lossPercent = prefs[Keys.DOWN_LOSS] ?: 0,
                delayMs = prefs[Keys.DOWN_DELAY] ?: 0,
                pulseEnabled = prefs[Keys.DOWN_PULSE_EN] ?: false,
                pulseOnMs = prefs[Keys.DOWN_PULSE_ON] ?: 400,
                pulseOffMs = prefs[Keys.DOWN_PULSE_OFF] ?: 400
            )
        )

        val engineConfig = EngineConfig(
            highPriorityThread = prefs[Keys.HIGH_PRIORITY] ?: true,
            wifiLowLatencyLock = prefs[Keys.WIFI_LOW_LATENCY] ?: true,
            dualButtonsEnabled = prefs[Keys.DUAL_BUTTONS] ?: false,
            preWarmTunnelEnabled = prefs[Keys.PRE_WARM_TUNNEL] ?: true
        )

        return AppPreferences(
            selectedPackages = decodeStringList(prefs[Keys.SELECTED_PACKAGES]),
            mode = mode,
            bubbleConfig = bubbleConfig,
            crosshairConfig = crosshairConfig,
            trafficRule = trafficRule,
            engineConfig = engineConfig,
            shakeEnabled = prefs[Keys.SHAKE_ENABLED] ?: false,
            shakeSensitivity = prefs[Keys.SHAKE_SENSITIVITY] ?: 0.55f,
            notificationControlEnabled = prefs[Keys.NOTIF_CONTROL] ?: true,
            classicModeEnabled = prefs[Keys.CLASSIC_MODE] ?: false,
            allowLandscape = prefs[Keys.ALLOW_LANDSCAPE] ?: true,
            classicSelectedServerId = prefs[Keys.CLASSIC_SERVER_ID] ?: "auto",
            classicFavoriteServerIds = decodeStringList(prefs[Keys.CLASSIC_FAVORITES_JSON]),
            profiles = decodeProfiles(prefs[Keys.PROFILES_JSON]),
            history = decodeHistory(prefs[Keys.HISTORY_JSON])
        )
    }

    suspend fun setSelectedPackages(packages: List<String>) {
        context.dataStore.edit { it[Keys.SELECTED_PACKAGES] = encodeStringList(packages.distinct()) }
    }

    suspend fun setConnectionMode(mode: ConnectionMode) {
        context.dataStore.edit { it[Keys.CONNECTION_MODE] = mode.id }
    }

    suspend fun updateBubbleConfig(config: FloatingBubbleConfig) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BUBBLE_SIZE] = config.sizeDp
            prefs[Keys.BUBBLE_OPACITY] = config.opacity
            prefs[Keys.BUBBLE_SNAP] = config.snapToEdge
            prefs[Keys.BUBBLE_SHOW_ICON] = config.showAppIcon
            prefs[Keys.BUBBLE_PAUSE_COLOR] = config.pauseColorId
            prefs[Keys.AUTO_RESUME_SEC] = config.autoResumeSeconds
        }
    }

    suspend fun updateCrosshairConfig(config: CrosshairConfig) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CROSSHAIR_ENABLED] = config.enabled
            prefs[Keys.CROSSHAIR_SIZE] = config.sizeDp
            prefs[Keys.CROSSHAIR_THICKNESS] = config.thicknessDp
            prefs[Keys.CROSSHAIR_COLOR] = config.colorId
        }
    }

    suspend fun updateTrafficRule(rule: TrafficRuleConfig) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CUT_DIRECTION] = rule.direction.id
            prefs[Keys.UP_CUT_ALL] = rule.uploadRule.cutAll
            prefs[Keys.UP_LOSS] = rule.uploadRule.lossPercent.coerceIn(0, 100)
            prefs[Keys.UP_DELAY] = rule.uploadRule.delayMs.coerceIn(0, 800)
            prefs[Keys.UP_PULSE_EN] = rule.uploadRule.pulseEnabled
            prefs[Keys.UP_PULSE_ON] = rule.uploadRule.pulseOnMs.coerceIn(100, 3000)
            prefs[Keys.UP_PULSE_OFF] = rule.uploadRule.pulseOffMs.coerceIn(100, 3000)

            prefs[Keys.DOWN_CUT_ALL] = rule.downloadRule.cutAll
            prefs[Keys.DOWN_LOSS] = rule.downloadRule.lossPercent.coerceIn(0, 100)
            prefs[Keys.DOWN_DELAY] = rule.downloadRule.delayMs.coerceIn(0, 800)
            prefs[Keys.DOWN_PULSE_EN] = rule.downloadRule.pulseEnabled
            prefs[Keys.DOWN_PULSE_ON] = rule.downloadRule.pulseOnMs.coerceIn(100, 3000)
            prefs[Keys.DOWN_PULSE_OFF] = rule.downloadRule.pulseOffMs.coerceIn(100, 3000)
        }
    }

    suspend fun updateEngineConfig(config: EngineConfig) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HIGH_PRIORITY] = config.highPriorityThread
            prefs[Keys.WIFI_LOW_LATENCY] = config.wifiLowLatencyLock
            prefs[Keys.DUAL_BUTTONS] = config.dualButtonsEnabled
            prefs[Keys.PRE_WARM_TUNNEL] = config.preWarmTunnelEnabled
        }
    }

    suspend fun setClassicModeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CLASSIC_MODE] = enabled }
    }

    suspend fun setAllowLandscape(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ALLOW_LANDSCAPE] = enabled }
    }

    suspend fun setClassicSelectedServerId(serverId: String) {
        context.dataStore.edit { it[Keys.CLASSIC_SERVER_ID] = serverId }
    }

    suspend fun setClassicFavoriteServerIds(ids: List<String>) {
        context.dataStore.edit { it[Keys.CLASSIC_FAVORITES_JSON] = encodeStringList(ids.distinct()) }
    }

    suspend fun setShakeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHAKE_ENABLED] = enabled }
    }

    suspend fun setShakeSensitivity(value: Float) {
        context.dataStore.edit { it[Keys.SHAKE_SENSITIVITY] = value.coerceIn(0.1f, 1f) }
    }

    suspend fun setNotificationControlEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIF_CONTROL] = enabled }
    }

    suspend fun saveProfile(profile: SavedProfile) {
        context.dataStore.edit { prefs ->
            val current = decodeProfiles(prefs[Keys.PROFILES_JSON]).toMutableList()
            current.removeAll { it.id == profile.id }
            current.add(0, profile)
            prefs[Keys.PROFILES_JSON] = encodeProfiles(current)
        }
    }

    suspend fun deleteProfile(profileId: String) {
        context.dataStore.edit { prefs ->
            val updated = decodeProfiles(prefs[Keys.PROFILES_JSON]).filterNot { it.id == profileId }
            prefs[Keys.PROFILES_JSON] = encodeProfiles(updated)
        }
    }

    suspend fun appendHistory(entry: PauseLogEntry) {
        context.dataStore.edit { prefs ->
            val current = decodeHistory(prefs[Keys.HISTORY_JSON]).toMutableList()
            current.add(0, entry)
            prefs[Keys.HISTORY_JSON] = encodeHistory(current.take(50))
        }
    }

    suspend fun clearHistory() {
        context.dataStore.edit { it[Keys.HISTORY_JSON] = "[]" }
    }

    suspend fun resetDefaults() {
        context.dataStore.edit { prefs ->
            val savedProfiles = prefs[Keys.PROFILES_JSON]
            val selected = prefs[Keys.SELECTED_PACKAGES]
            prefs.clear()
            if (savedProfiles != null) prefs[Keys.PROFILES_JSON] = savedProfiles
            if (selected != null) prefs[Keys.SELECTED_PACKAGES] = selected
        }
    }

    private fun encodeStringList(items: List<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }

    private fun decodeStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val value = arr.optString(i)
                    if (value.isNotBlank()) add(value)
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeRule(rule: DirectionRule): JSONObject = JSONObject()
        .put("cutAll", rule.cutAll)
        .put("loss", rule.lossPercent)
        .put("delay", rule.delayMs)
        .put("pulseEn", rule.pulseEnabled)
        .put("pulseOn", rule.pulseOnMs)
        .put("pulseOff", rule.pulseOffMs)

    private fun decodeRule(obj: JSONObject?): DirectionRule {
        if (obj == null) return DirectionRule(cutAll = true)
        return DirectionRule(
            cutAll = obj.optBoolean("cutAll", true),
            lossPercent = obj.optInt("loss", 0),
            delayMs = obj.optInt("delay", 0),
            pulseEnabled = obj.optBoolean("pulseEn", false),
            pulseOnMs = obj.optInt("pulseOn", 400),
            pulseOffMs = obj.optInt("pulseOff", 400)
        )
    }

    private fun encodeProfiles(items: List<SavedProfile>): String {
        val arr = JSONArray()
        items.forEach { p ->
            val obj = JSONObject()
                .put("id", p.id)
                .put("name", p.name)
                .put("packages", JSONArray(p.packageNames))
                .put("mode", p.mode.id)
                .put("sizeDp", p.bubbleConfig.sizeDp.toDouble())
                .put("opacity", p.bubbleConfig.opacity.toDouble())
                .put("snap", p.bubbleConfig.snapToEdge)
                .put("showIcon", p.bubbleConfig.showAppIcon)
                .put("pauseColorId", p.bubbleConfig.pauseColorId)
                .put("autoResumeSec", p.bubbleConfig.autoResumeSeconds)
                .put("cutDir", p.trafficRule.direction.id)
                .put("upRule", encodeRule(p.trafficRule.uploadRule))
                .put("downRule", encodeRule(p.trafficRule.downloadRule))
                .put("dualButtons", p.dualButtonsEnabled)
                .put("createdAt", p.createdAtMillis)
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodeProfiles(raw: String?): List<SavedProfile> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val pkgArr = obj.optJSONArray("packages") ?: JSONArray()
                    val pkgs = buildList {
                        for (j in 0 until pkgArr.length()) {
                            val s = pkgArr.optString(j)
                            if (s.isNotBlank()) add(s)
                        }
                    }
                    val modeId = obj.optString("mode", ConnectionMode.BASIC.id)
                    val mode = ConnectionMode.entries.firstOrNull { it.id == modeId } ?: ConnectionMode.BASIC
                    add(
                        SavedProfile(
                            id = obj.optString("id"),
                            name = obj.optString("name"),
                            packageNames = pkgs,
                            mode = mode,
                            bubbleConfig = FloatingBubbleConfig(
                                sizeDp = obj.optDouble("sizeDp", 76.0).toFloat(),
                                opacity = obj.optDouble("opacity", 0.88).toFloat(),
                                snapToEdge = obj.optBoolean("snap", false),
                                showAppIcon = obj.optBoolean("showIcon", true),
                                pauseColorId = obj.optString("pauseColorId", BubbleColorPreset.RED.id),
                                autoResumeSeconds = obj.optInt("autoResumeSec", 10)
                            ),
                            trafficRule = TrafficRuleConfig(
                                direction = CutDirection.fromId(obj.optString("cutDir", CutDirection.BOTH.id)),
                                uploadRule = decodeRule(obj.optJSONObject("upRule")),
                                downloadRule = decodeRule(obj.optJSONObject("downRule"))
                            ),
                            dualButtonsEnabled = obj.optBoolean("dualButtons", false),
                            createdAtMillis = obj.optLong("createdAt", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeHistory(items: List<PauseLogEntry>): String {
        val arr = JSONArray()
        items.forEach { e ->
            val obj = JSONObject()
                .put("id", e.id)
                .put("apps", JSONArray(e.appNames))
                .put("startedAt", e.startedAtMillis)
                .put("durationSec", e.durationSeconds)
                .put("source", e.source)
                .put("direction", e.directionLabel)
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodeHistory(raw: String?): List<PauseLogEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val appsArr = obj.optJSONArray("apps") ?: JSONArray()
                    val apps = buildList {
                        for (j in 0 until appsArr.length()) {
                            val s = appsArr.optString(j)
                            if (s.isNotBlank()) add(s)
                        }
                    }
                    add(
                        PauseLogEntry(
                            id = obj.optString("id"),
                            appNames = apps,
                            startedAtMillis = obj.optLong("startedAt", 0L),
                            durationSeconds = obj.optInt("durationSec", 0),
                            source = obj.optString("source", "Bolha"),
                            directionLabel = obj.optString("direction", "Tudo")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
