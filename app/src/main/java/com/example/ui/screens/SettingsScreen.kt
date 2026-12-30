package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AUTO_RESUME_OPTIONS
import com.example.model.AppPreferences
import com.example.model.EngineConfig
import com.example.model.PermissionsState
import com.example.ui.theme.BgGraphite
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.StatusActiveGreen
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusPausedRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: AppPreferences,
    permissions: PermissionsState,
    onEngineConfigChange: (EngineConfig) -> Unit,
    onClassicModeChange: (Boolean) -> Unit,
    onAllowLandscapeChange: (Boolean) -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestVpnPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onShakeSensitivityChange: (Float) -> Unit,
    onDefaultTimerChange: (Int) -> Unit,
    onResetDefaults: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackHome)

    var showResetConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgGraphite)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = stringResource(R.string.tab_settings),
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Permissions checklist card
        Text(
            text = stringResource(R.string.settings_permissions),
            style = MaterialTheme.typography.titleSmall,
            color = TextSecondary,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
        ) {
            Column {
                PermissionRow(
                    icon = Icons.Outlined.Layers,
                    title = stringResource(R.string.perm_overlay_title),
                    subtitle = stringResource(R.string.perm_overlay_desc),
                    granted = permissions.overlayGranted,
                    onClick = onRequestOverlayPermission
                )
                HorizontalDivider(color = BorderSubtle)
                PermissionRow(
                    icon = Icons.Outlined.VpnKey,
                    title = stringResource(R.string.perm_vpn_title),
                    subtitle = stringResource(R.string.perm_vpn_desc),
                    granted = permissions.vpnPrepared,
                    onClick = onRequestVpnPermission
                )
                HorizontalDivider(color = BorderSubtle)
                PermissionRow(
                    icon = Icons.Outlined.Notifications,
                    title = stringResource(R.string.perm_notif_title),
                    subtitle = stringResource(R.string.perm_notif_desc),
                    granted = permissions.notificationsGranted,
                    onClick = onRequestNotificationPermission
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Engine Priority & Dual Buttons card
        Text(
            text = stringResource(R.string.engine_section_title),
            style = MaterialTheme.typography.titleSmall,
            color = TextSecondary,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                EngineToggleRow(
                    title = stringResource(R.string.engine_pre_warm),
                    subtitle = stringResource(R.string.engine_pre_warm_desc),
                    checked = prefs.engineConfig.preWarmTunnelEnabled,
                    onCheckedChange = { onEngineConfigChange(prefs.engineConfig.copy(preWarmTunnelEnabled = it)) }
                )
                HorizontalDivider(color = BorderSubtle)
                EngineToggleRow(
                    title = stringResource(R.string.engine_high_priority),
                    subtitle = stringResource(R.string.engine_high_priority_desc),
                    checked = prefs.engineConfig.highPriorityThread,
                    onCheckedChange = { onEngineConfigChange(prefs.engineConfig.copy(highPriorityThread = it)) }
                )
                HorizontalDivider(color = BorderSubtle)
                EngineToggleRow(
                    title = stringResource(R.string.engine_wifi_lock),
                    subtitle = stringResource(R.string.engine_wifi_lock_desc),
                    checked = prefs.engineConfig.wifiLowLatencyLock,
                    onCheckedChange = { onEngineConfigChange(prefs.engineConfig.copy(wifiLowLatencyLock = it)) }
                )
                HorizontalDivider(color = BorderSubtle)
                EngineToggleRow(
                    title = stringResource(R.string.engine_dual_buttons),
                    subtitle = stringResource(R.string.engine_dual_buttons_desc),
                    checked = prefs.engineConfig.dualButtonsEnabled,
                    onCheckedChange = { onEngineConfigChange(prefs.engineConfig.copy(dualButtonsEnabled = it)) }
                )
                HorizontalDivider(color = BorderSubtle)
                EngineToggleRow(
                    title = stringResource(R.string.classic_mode_title),
                    subtitle = stringResource(R.string.classic_mode_desc),
                    checked = prefs.classicModeEnabled,
                    onCheckedChange = onClassicModeChange
                )
                HorizontalDivider(color = BorderSubtle)
                EngineToggleRow(
                    title = "Permitir tela deitada",
                    subtitle = "Ativa ou desativa a rotação horizontal do aplicativo",
                    checked = prefs.allowLandscape,
                    onCheckedChange = onAllowLandscapeChange
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Triggers & behavior card
        Text(
            text = stringResource(R.string.settings_triggers),
            style = MaterialTheme.typography.titleSmall,
            color = TextSecondary,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.settings_shake_sensitivity),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "${(prefs.shakeSensitivity * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrandBlueSoft
                    )
                }
                Slider(
                    value = prefs.shakeSensitivity,
                    onValueChange = onShakeSensitivityChange,
                    valueRange = 0.1f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = BrandBlue,
                        activeTrackColor = BrandBlue
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.settings_default_timer),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AUTO_RESUME_OPTIONS.forEach { (sec, label) ->
                        FilterChip(
                            selected = prefs.bubbleConfig.autoResumeSeconds == sec,
                            onClick = { onDefaultTimerChange(sec) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandBlue.copy(alpha = 0.22f),
                                selectedLabelColor = BrandBlueSoft
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = BorderSubtle)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenBatterySettings)
                        .padding(top = 14.dp, bottom = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BatteryChargingFull,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_battery_opt),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.settings_battery_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Local VPN privacy card
        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = StatusActiveGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.settings_privacy_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.settings_privacy_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        TextButton(
            onClick = { showResetConfirm = true },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .testTag("reset_defaults_button")
        ) {
            Icon(
                imageVector = Icons.Outlined.RestartAlt,
                contentDescription = null,
                tint = StatusPausedRed,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.settings_reset), color = StatusPausedRed)
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = SurfaceCard,
            title = {
                Text(
                    text = stringResource(R.string.settings_reset),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.settings_reset_confirm),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetDefaults()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusPausedRed, contentColor = Color.White)
                ) {
                    Text(stringResource(R.string.settings_reset))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(stringResource(R.string.cancel), color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (granted) StatusActiveGreen else StatusAmber,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        if (granted) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = stringResource(R.string.perm_granted),
                tint = StatusActiveGreen,
                modifier = Modifier.size(20.dp)
            )
        } else {
            Text(
                text = stringResource(R.string.perm_grant),
                style = MaterialTheme.typography.labelMedium,
                color = BrandBlueSoft
            )
        }
    }
}

@Composable
private fun EngineToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = BrandBlue
            )
        )
    }
}
