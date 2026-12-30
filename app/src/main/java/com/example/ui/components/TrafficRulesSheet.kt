package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CutDirection
import com.example.model.DirectionRule
import com.example.model.EngineConfig
import com.example.model.TrafficRuleConfig
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrafficRulesSheet(
    trafficRule: TrafficRuleConfig,
    engineConfig: EngineConfig,
    onRuleChange: (TrafficRuleConfig) -> Unit,
    onEngineChange: (EngineConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = stringResource(R.string.rules_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Ajuste envio e recebimento de forma independente. Ao personalizar perda, atraso ou pulso, o modo muda para Personalizado automaticamente.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            DirectionRuleCard(
                title = stringResource(R.string.rules_upload_title),
                icon = Icons.Outlined.ArrowUpward,
                accentColor = StatusAmber,
                rule = trafficRule.uploadRule,
                testTagPrefix = "rule_upload",
                onRuleChange = { updated ->
                    onRuleChange(
                        trafficRule.copy(
                            direction = CutDirection.CUSTOM,
                            uploadRule = updated
                        )
                    )
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            DirectionRuleCard(
                title = stringResource(R.string.rules_download_title),
                icon = Icons.Outlined.ArrowDownward,
                accentColor = StatusCyan,
                rule = trafficRule.downloadRule,
                testTagPrefix = "rule_download",
                onRuleChange = { updated ->
                    onRuleChange(
                        trafficRule.copy(
                            direction = CutDirection.CUSTOM,
                            downloadRule = updated
                        )
                    )
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Engine & Priority Card
            Surface(
                color = SurfaceCardElevated,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Bolt,
                            contentDescription = null,
                            tint = BrandBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.engine_section_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    SheetSwitchRow(
                        title = stringResource(R.string.engine_pre_warm),
                        subtitle = stringResource(R.string.engine_pre_warm_desc),
                        checked = engineConfig.preWarmTunnelEnabled,
                        accent = BrandBlue,
                        onCheckedChange = { onEngineChange(engineConfig.copy(preWarmTunnelEnabled = it)) },
                        testTag = "switch_pre_warm"
                    )
                    SheetSwitchRow(
                        title = stringResource(R.string.engine_high_priority),
                        subtitle = stringResource(R.string.engine_high_priority_desc),
                        checked = engineConfig.highPriorityThread,
                        accent = BrandBlue,
                        onCheckedChange = { onEngineChange(engineConfig.copy(highPriorityThread = it)) },
                        testTag = "switch_high_priority"
                    )
                    SheetSwitchRow(
                        title = stringResource(R.string.engine_wifi_lock),
                        subtitle = stringResource(R.string.engine_wifi_lock_desc),
                        checked = engineConfig.wifiLowLatencyLock,
                        accent = BrandBlue,
                        onCheckedChange = { onEngineChange(engineConfig.copy(wifiLowLatencyLock = it)) },
                        testTag = "switch_wifi_lock"
                    )
                    SheetSwitchRow(
                        title = stringResource(R.string.engine_dual_buttons),
                        subtitle = stringResource(R.string.engine_dual_buttons_desc),
                        checked = engineConfig.dualButtonsEnabled,
                        accent = BrandBlue,
                        onCheckedChange = { onEngineChange(engineConfig.copy(dualButtonsEnabled = it)) },
                        testTag = "switch_dual_buttons"
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("rules_sheet_done_button")
            ) {
                Text(stringResource(R.string.done))
            }
        }
    }
}

@Composable
private fun DirectionRuleCard(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    rule: DirectionRule,
    testTagPrefix: String,
    onRuleChange: (DirectionRule) -> Unit
) {
    Surface(
        color = SurfaceCardElevated,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.18f))
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = rule.summaryText(),
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onRuleChange(rule.copy(cutAll = !rule.cutAll)) }
                    .padding(vertical = 4.dp)
                    .testTag("${testTagPrefix}_cut_all")
            ) {
                Text(
                    text = stringResource(R.string.rules_cut_100),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = rule.cutAll,
                    onCheckedChange = { onRuleChange(rule.copy(cutAll = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = accentColor
                    )
                )
            }

            AnimatedVisibility(visible = !rule.cutAll) {
                Column(modifier = Modifier.padding(top = 6.dp)) {
                    CompactRuleSlider(
                        label = stringResource(R.string.rules_loss_percent),
                        valueText = "${rule.lossPercent}%",
                        value = rule.lossPercent.toFloat(),
                        range = 0f..100f,
                        accent = accentColor,
                        onValueChange = { onRuleChange(rule.copy(lossPercent = it.toInt())) }
                    )
                    CompactRuleSlider(
                        label = stringResource(R.string.rules_delay_ms),
                        valueText = "${rule.delayMs} ms",
                        value = rule.delayMs.toFloat(),
                        range = 0f..800f,
                        accent = accentColor,
                        onValueChange = { onRuleChange(rule.copy(delayMs = (it.toInt() / 10) * 10)) }
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onRuleChange(rule.copy(pulseEnabled = !rule.pulseEnabled)) }
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.rules_pulse_enable),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = rule.pulseEnabled,
                            onCheckedChange = { onRuleChange(rule.copy(pulseEnabled = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = accentColor
                            )
                        )
                    }
                    AnimatedVisibility(visible = rule.pulseEnabled) {
                        Column {
                            CompactRuleSlider(
                                label = stringResource(R.string.rules_pulse_on),
                                valueText = "${rule.pulseOnMs} ms",
                                value = rule.pulseOnMs.toFloat(),
                                range = 100f..2000f,
                                accent = accentColor,
                                onValueChange = { onRuleChange(rule.copy(pulseOnMs = (it.toInt() / 50) * 50)) }
                            )
                            CompactRuleSlider(
                                label = stringResource(R.string.rules_pulse_off),
                                valueText = "${rule.pulseOffMs} ms",
                                value = rule.pulseOffMs.toFloat(),
                                range = 100f..2000f,
                                accent = accentColor,
                                onValueChange = { onRuleChange(rule.copy(pulseOffMs = (it.toInt() / 50) * 50)) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactRuleSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(text = valueText, style = MaterialTheme.typography.labelMedium, color = accent)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent
            )
        )
    }
}

@Composable
private fun SheetSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp)
            .testTag(testTag)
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
                checkedTrackColor = accent
            )
        )
    }
}
