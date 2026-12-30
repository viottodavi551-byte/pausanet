package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppPreferences
import com.example.ui.components.ClassicCrownIcon

private val SetOrange = Color(0xFFFF6A3D)
private val SetOrangeTrack = Color(0xFFFFCEBF)
private val SetGold = Color(0xFFEBC14B)
private val SetInk = Color(0xFF1F2430)
private val SetMuted = Color(0xFF7B8190)
private val SetSectionBg = Color(0xFFF3F4F6)
private val SetDivider = Color(0xFFECEEF3)

@Composable
fun ClassicSettingsScreen(
    prefs: AppPreferences,
    onToggleAutoPreWarm: (Boolean) -> Unit,
    onToggleNotificationControl: () -> Unit,
    onOpenRulesSheet: () -> Unit,
    onOpenGoldScreen: () -> Unit,
    onOpenSplitTunnel: () -> Unit,
    onOpenAdvancedEngineSheet: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    BackHandler(onBack = onClose)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Orange top bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(SetOrange)
                .statusBarsPadding()
                .height(56.dp)
                .padding(horizontal = 4.dp)
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("classic_settings_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Definições",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                color = Color.White
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
        ) {
            SettingsSectionLabel("Conexões")

            SettingsNavRow(
                icon = Icons.Outlined.Description,
                title = "Protocolos",
                onClick = onOpenRulesSheet,
                testTag = "classic_settings_protocols"
            )
            HorizontalDivider(color = SetDivider, thickness = 0.7.dp, modifier = Modifier.padding(start = 58.dp))

            SettingsNavRow(
                icon = Icons.Outlined.PowerSettingsNew,
                title = "Kill Switch",
                showCrown = true,
                onClick = onOpenGoldScreen,
                testTag = "classic_settings_kill_switch"
            )
            HorizontalDivider(color = SetDivider, thickness = 0.7.dp, modifier = Modifier.padding(start = 58.dp))

            SettingsSwitchRow(
                icon = Icons.Outlined.Shield,
                title = "Conexão automática",
                subtitle = "Mantém o túnel local pré-aquecido (0 ms) no Turbo VPN",
                checked = prefs.engineConfig.preWarmTunnelEnabled,
                onCheckedChange = onToggleAutoPreWarm,
                testTag = "classic_settings_auto_connect"
            )
            HorizontalDivider(color = SetDivider, thickness = 0.7.dp, modifier = Modifier.padding(start = 58.dp))

            SettingsNavRow(
                icon = Icons.Outlined.VpnKey,
                title = "VPN sempre ativa",
                subtitle = "Abrir ajustes de VPN do Android para restabelecimento automático",
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_VPN_SETTINGS))
                    }
                },
                testTag = "classic_settings_always_on"
            )

            SettingsSectionLabel("Funções")

            SettingsNavRow(
                icon = Icons.Outlined.Dns,
                title = "DNS inteligente",
                showCrown = true,
                onClick = onOpenGoldScreen,
                testTag = "classic_settings_smart_dns"
            )
            HorizontalDivider(color = SetDivider, thickness = 0.7.dp, modifier = Modifier.padding(start = 58.dp))

            SettingsNavRow(
                icon = Icons.Outlined.FilterAlt,
                title = "Tunelamento Dividido",
                onClick = onOpenSplitTunnel,
                testTag = "classic_settings_split_tunnel"
            )

            SettingsSectionLabel("Geral")

            SettingsSwitchRow(
                icon = Icons.Outlined.Notifications,
                title = "Notificação",
                subtitle = "Mostrar notificação rápida do Turbo VPN na barra do sistema",
                checked = prefs.notificationControlEnabled,
                onCheckedChange = { onToggleNotificationControl() },
                testTag = "classic_settings_notification"
            )
            HorizontalDivider(color = SetDivider, thickness = 0.7.dp, modifier = Modifier.padding(start = 58.dp))

            SettingsNavRow(
                icon = Icons.Outlined.Tune,
                title = "Ajustes avançados do motor",
                subtitle = "Prioridade alta da thread, trava Wi-Fi e permissões",
                onClick = onOpenAdvancedEngineSheet,
                testTag = "classic_settings_advanced_engine"
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingsSectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp
        ),
        color = SetMuted,
        modifier = Modifier
            .fillMaxWidth()
            .background(SetSectionBg)
            .padding(horizontal = 18.dp, vertical = 10.dp)
    )
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    showCrown: Boolean = false,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF8C919E),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(18.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp
                    ),
                    color = SetInk
                )
                if (showCrown) {
                    Spacer(modifier = Modifier.width(8.dp))
                    ClassicCrownIcon(
                        color = SetGold,
                        filled = true,
                        size = 18.dp
                    )
                }
            }
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    ),
                    color = SetMuted
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = Color(0xFFB5BAC5),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF8C919E),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(18.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp
                ),
                color = SetInk
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                ),
                color = SetMuted
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = SetOrange,
                checkedTrackColor = SetOrangeTrack,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFD6DAE2),
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}
