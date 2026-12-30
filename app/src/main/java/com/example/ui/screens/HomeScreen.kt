package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CallSplit
import androidx.compose.material.icons.outlined.CenterFocusWeak
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppPreferences
import com.example.model.ConnectionMode
import com.example.model.CutDirection
import com.example.model.ServiceRuntimeState
import com.example.ui.components.FloatingPreviewStage
import com.example.ui.theme.BgGraphite
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.StatusActiveGreen
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.SurfaceControl
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    prefs: AppPreferences,
    runtime: ServiceRuntimeState,
    previewUpPaused: Boolean,
    previewDownPaused: Boolean,
    getAppLabel: (String) -> String,
    getAppIcon: (String) -> Bitmap?,
    onSingleBubbleTap: () -> Unit,
    onUpBubbleTap: () -> Unit,
    onDownBubbleTap: () -> Unit,
    onSelectMode: (ConnectionMode) -> Unit,
    onSelectDirection: (CutDirection) -> Unit,
    onOpenRulesSheet: () -> Unit,
    onToggleDualButtons: () -> Unit,
    onOpenAppPicker: () -> Unit,
    onRemoveApp: (String) -> Unit,
    onOpenTargetApp: (String) -> Unit,
    onStartService: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleUpload: () -> Unit,
    onToggleDownload: () -> Unit,
    onStopService: () -> Unit,
    onOpenBubbleCustomization: () -> Unit,
    onToggleShake: () -> Unit,
    onToggleNotificationControl: () -> Unit,
    onOpenCrosshairCustomization: () -> Unit,
    onOpenQuickHelp: () -> Unit,
    onSwitchToClassic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val firstPkg = prefs.selectedPackages.firstOrNull()
    val firstIcon = remember(firstPkg) { firstPkg?.let { getAppIcon(it) } }
    val showUp = if (runtime.isRunning) runtime.isUpPaused else previewUpPaused
    val showDown = if (runtime.isRunning) runtime.isDownPaused else previewDownPaused

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgGraphite)
    ) {
        TopBrandBar(
            runtime = runtime,
            pauseColor = prefs.bubbleConfig.pauseColor,
            highPriority = prefs.engineConfig.highPriorityThread,
            onSwitchToClassic = onSwitchToClassic
        )

        BoxWithConstraints(modifier = Modifier.weight(1f)) {
            val isWide = maxWidth >= 700.dp
            if (isWide) {
                Row(modifier = Modifier.fillMaxSize()) {
                    FloatingPreviewStage(
                        bubbleConfig = prefs.bubbleConfig,
                        crosshairConfig = prefs.crosshairConfig,
                        trafficRule = prefs.trafficRule,
                        dualButtonsEnabled = prefs.engineConfig.dualButtonsEnabled,
                        appIcon = firstIcon,
                        isServiceRunning = runtime.isRunning,
                        isUpPaused = showUp,
                        isDownPaused = showDown,
                        remainingSeconds = runtime.remainingSeconds,
                        stats = runtime.stats,
                        onSingleBubbleTap = onSingleBubbleTap,
                        onUpBubbleTap = onUpBubbleTap,
                        onDownBubbleTap = onDownBubbleTap,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    HomeControlsColumn(
                        prefs = prefs,
                        runtime = runtime,
                        getAppLabel = getAppLabel,
                        getAppIcon = getAppIcon,
                        onSelectMode = onSelectMode,
                        onSelectDirection = onSelectDirection,
                        onOpenRulesSheet = onOpenRulesSheet,
                        onToggleDualButtons = onToggleDualButtons,
                        onOpenAppPicker = onOpenAppPicker,
                        onRemoveApp = onRemoveApp,
                        onOpenTargetApp = onOpenTargetApp,
                        onStartService = onStartService,
                        onTogglePause = onTogglePause,
                        onToggleUpload = onToggleUpload,
                        onToggleDownload = onToggleDownload,
                        onStopService = onStopService,
                        onOpenBubbleCustomization = onOpenBubbleCustomization,
                        onToggleShake = onToggleShake,
                        onToggleNotificationControl = onToggleNotificationControl,
                        onOpenCrosshairCustomization = onOpenCrosshairCustomization,
                        onOpenQuickHelp = onOpenQuickHelp,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    FloatingPreviewStage(
                        bubbleConfig = prefs.bubbleConfig,
                        crosshairConfig = prefs.crosshairConfig,
                        trafficRule = prefs.trafficRule,
                        dualButtonsEnabled = prefs.engineConfig.dualButtonsEnabled,
                        appIcon = firstIcon,
                        isServiceRunning = runtime.isRunning,
                        isUpPaused = showUp,
                        isDownPaused = showDown,
                        remainingSeconds = runtime.remainingSeconds,
                        stats = runtime.stats,
                        onSingleBubbleTap = onSingleBubbleTap,
                        onUpBubbleTap = onUpBubbleTap,
                        onDownBubbleTap = onDownBubbleTap,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(276.dp)
                    )
                    HomeControlsColumn(
                        prefs = prefs,
                        runtime = runtime,
                        getAppLabel = getAppLabel,
                        getAppIcon = getAppIcon,
                        onSelectMode = onSelectMode,
                        onSelectDirection = onSelectDirection,
                        onOpenRulesSheet = onOpenRulesSheet,
                        onToggleDualButtons = onToggleDualButtons,
                        onOpenAppPicker = onOpenAppPicker,
                        onRemoveApp = onRemoveApp,
                        onOpenTargetApp = onOpenTargetApp,
                        onStartService = onStartService,
                        onTogglePause = onTogglePause,
                        onToggleUpload = onToggleUpload,
                        onToggleDownload = onToggleDownload,
                        onStopService = onStopService,
                        onOpenBubbleCustomization = onOpenBubbleCustomization,
                        onToggleShake = onToggleShake,
                        onToggleNotificationControl = onToggleNotificationControl,
                        onOpenCrosshairCustomization = onOpenCrosshairCustomization,
                        onOpenQuickHelp = onOpenQuickHelp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TopBrandBar(
    runtime: ServiceRuntimeState,
    pauseColor: Color,
    highPriority: Boolean,
    onSwitchToClassic: () -> Unit
) {
    val dotColor by animateColorAsState(
        targetValue = when {
            runtime.isUpPaused && runtime.isDownPaused -> pauseColor
            runtime.isUpPaused -> StatusAmber
            runtime.isDownPaused -> StatusCyan
            runtime.isRunning -> StatusActiveGreen
            else -> TextSecondary
        },
        label = "status_dot"
    )
    val statusText = when {
        runtime.isUpPaused && runtime.isDownPaused -> {
            if (runtime.remainingSeconds > 0) "Pausada • ${runtime.remainingSeconds}s" else "Pausada"
        }
        runtime.isUpPaused -> "UP cortado"
        runtime.isDownPaused -> "DOWN cortado"
        runtime.isRunning -> stringResource(R.string.status_active)
        highPriority -> "Pronta • Alta"
        else -> stringResource(R.string.status_ready)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        val cdLogo = stringResource(R.string.cd_app_logo)
        Canvas(
            modifier = Modifier
                .size(26.dp)
                .semantics { contentDescription = cdLogo }
        ) {
            val stroke = 2.6.dp.toPx()
            drawCircle(
                color = BrandBlue,
                radius = size.minDimension / 2f - stroke / 2f,
                style = Stroke(stroke)
            )
            val barW = size.width * 0.14f
            val barH = size.height * 0.44f
            val topY = (size.height - barH) / 2f
            drawRoundRect(
                color = TextPrimary,
                topLeft = Offset(size.width * 0.31f, topY),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
            drawRoundRect(
                color = TextPrimary,
                topLeft = Offset(size.width * 0.55f, topY),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )

        IconButton(
            onClick = onSwitchToClassic,
            modifier = Modifier.testTag("switch_to_classic_button")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceCard)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
            ) {
                Icon(
                    imageVector = Icons.Outlined.Bolt,
                    contentDescription = stringResource(R.string.cd_switch_classic),
                    tint = Color(0xFFFF6A3D),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(6.dp))

        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.border(
                width = 1.dp,
                color = if (runtime.isRunning) dotColor.copy(alpha = 0.45f) else BorderSubtle,
                shape = RoundedCornerShape(10.dp)
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (runtime.isRunning) dotColor else TextPrimary
                )
            }
        }
    }
}

@Composable
private fun HomeControlsColumn(
    prefs: AppPreferences,
    runtime: ServiceRuntimeState,
    getAppLabel: (String) -> String,
    getAppIcon: (String) -> Bitmap?,
    onSelectMode: (ConnectionMode) -> Unit,
    onSelectDirection: (CutDirection) -> Unit,
    onOpenRulesSheet: () -> Unit,
    onToggleDualButtons: () -> Unit,
    onOpenAppPicker: () -> Unit,
    onRemoveApp: (String) -> Unit,
    onOpenTargetApp: (String) -> Unit,
    onStartService: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleUpload: () -> Unit,
    onToggleDownload: () -> Unit,
    onStopService: () -> Unit,
    onOpenBubbleCustomization: () -> Unit,
    onToggleShake: () -> Unit,
    onToggleNotificationControl: () -> Unit,
    onOpenCrosshairCustomization: () -> Unit,
    onOpenQuickHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    var modeMenuExpanded by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        // Mode dropdown selector
        Box {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { modeMenuExpanded = true }
                    .padding(horizontal = 4.dp, vertical = 10.dp)
                    .testTag("mode_selector_button")
            ) {
                Icon(Icons.Outlined.Bolt, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = prefs.mode.label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.width(2.dp))
                Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
            }

            DropdownMenu(
                expanded = modeMenuExpanded,
                onDismissRequest = { modeMenuExpanded = false },
                containerColor = SurfaceCardElevated
            ) {
                ConnectionMode.entries.forEach { mode ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (mode == prefs.mode) BrandBlueSoft else TextPrimary
                                )
                                Text(
                                    text = mode.shortDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        },
                        onClick = {
                            modeMenuExpanded = false
                            onSelectMode(mode)
                        }
                    )
                }
            }
        }

        // Selected Apps + UP/DOWN Direction Selector Card
        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.selected_apps),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onOpenAppPicker,
                        modifier = Modifier.testTag("edit_selected_apps_button")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                                .background(SurfaceCardElevated)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = stringResource(R.string.cd_edit_apps),
                                tint = TextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                if (prefs.selectedPackages.isEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceCardElevated.copy(alpha = 0.65f))
                            .clickable(onClick = onOpenAppPicker)
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .testTag("empty_select_apps_row")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(BrandBlue.copy(alpha = 0.16f))
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, tint = BrandBlueSoft, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.select_apps_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        prefs.selectedPackages.forEach { pkg ->
                            val label = remember(pkg) { getAppLabel(pkg) }
                            val icon = remember(pkg) { getAppIcon(pkg) }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onOpenTargetApp(pkg) }
                                    .padding(vertical = 3.dp, horizontal = 2.dp)
                            ) {
                                if (icon != null) {
                                    Image(
                                        bitmap = icon.asImageBitmap(),
                                        contentDescription = label,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(SurfaceControl)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onRemoveApp(pkg) },
                                    modifier = Modifier.testTag("remove_app_$pkg")
                                ) {
                                    Icon(
                                        Icons.Outlined.RemoveCircleOutline,
                                        contentDescription = stringResource(R.string.cd_remove_app),
                                        tint = TextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))

                // Quick Direction Selector Row: Tudo / UP / DOWN / Custom
                Text(
                    text = "O que cortar",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CutDirection.entries.forEach { dir ->
                        val selected = prefs.trafficRule.direction == dir
                        val accent = when (dir) {
                            CutDirection.BOTH -> prefs.bubbleConfig.pauseColor
                            CutDirection.UPLOAD -> StatusAmber
                            CutDirection.DOWNLOAD -> StatusCyan
                            CutDirection.CUSTOM -> BrandBlue
                        }
                        Surface(
                            color = if (selected) accent.copy(alpha = 0.22f) else SurfaceCardElevated,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .border(
                                    1.dp,
                                    if (selected) accent else BorderSubtle,
                                    RoundedCornerShape(10.dp)
                                )
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    if (dir == CutDirection.CUSTOM) {
                                        onSelectDirection(dir)
                                        onOpenRulesSheet()
                                    } else {
                                        onSelectDirection(dir)
                                    }
                                }
                                .testTag("direction_chip_${dir.id}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = dir.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) accent else TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                if (!runtime.vpnError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = runtime.vpnError,
                        style = MaterialTheme.typography.bodySmall,
                        color = prefs.bubbleConfig.pauseColor
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Primary CTA ("Iniciar" / live controls)
                if (!runtime.isRunning) {
                    Button(
                        onClick = onStartService,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_service_button")
                    ) {
                        Icon(Icons.Outlined.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.action_start), style = MaterialTheme.typography.labelLarge)
                    }
                } else if (prefs.engineConfig.dualButtonsEnabled) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = onToggleUpload,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (runtime.isUpPaused) StatusAmber else SurfaceControl,
                                contentColor = if (runtime.isUpPaused) Color.Black else TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("toggle_up_button")
                        ) {
                            Text(if (runtime.isUpPaused) "Liberar UP" else "▲ UP", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                        Button(
                            onClick = onToggleDownload,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (runtime.isDownPaused) StatusCyan else SurfaceControl,
                                contentColor = if (runtime.isDownPaused) Color.Black else TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("toggle_down_button")
                        ) {
                            Text(if (runtime.isDownPaused) "Liberar DN" else "▼ DOWN", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onStopService,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("stop_service_button")
                        ) {
                            Icon(Icons.Outlined.Stop, contentDescription = "Parar", modifier = Modifier.size(18.dp))
                        }
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = onTogglePause,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (runtime.isPaused) StatusActiveGreen else prefs.bubbleConfig.pauseColor,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(50.dp)
                                .testTag("toggle_pause_button")
                        ) {
                            Icon(
                                imageVector = if (runtime.isPaused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (runtime.isPaused) stringResource(R.string.action_resume) else stringResource(R.string.action_pause),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = onStopService,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                            modifier = Modifier
                                .weight(0.9f)
                                .height(50.dp)
                                .testTag("stop_service_button")
                        ) {
                            Icon(Icons.Outlined.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Parar", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Utilitários section
        Text(
            text = stringResource(R.string.utilities),
            style = MaterialTheme.typography.titleSmall,
            color = TextSecondary,
            modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
        )

        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    UtilityGroupHeader(
                        icon = Icons.Outlined.Link,
                        title = stringResource(R.string.util_advanced_customization)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        UtilityCircleButton(
                            icon = Icons.Outlined.CenterFocusWeak,
                            label = stringResource(R.string.util_floating_button),
                            isActive = false,
                            onClick = onOpenBubbleCustomization,
                            testTag = "util_floating_button"
                        )
                        UtilityCircleButton(
                            icon = Icons.Outlined.Tune,
                            label = stringResource(R.string.util_rules_up_down),
                            isActive = prefs.trafficRule.direction == CutDirection.CUSTOM,
                            onClick = onOpenRulesSheet,
                            testTag = "util_rules_button"
                        )
                        UtilityCircleButton(
                            icon = Icons.Outlined.CallSplit,
                            label = stringResource(R.string.util_dual_buttons),
                            isActive = prefs.engineConfig.dualButtonsEnabled,
                            onClick = onToggleDualButtons,
                            testTag = "util_dual_buttons"
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        UtilityGroupHeader(
                            icon = Icons.Outlined.Smartphone,
                            title = stringResource(R.string.util_quick_activation),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onOpenQuickHelp,
                            modifier = Modifier.testTag("quick_activation_help_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.HelpOutline,
                                contentDescription = stringResource(R.string.cd_help_quick_activation),
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        UtilityCircleButton(
                            icon = Icons.Outlined.Vibration,
                            label = stringResource(R.string.util_shake_phone),
                            isActive = prefs.shakeEnabled,
                            onClick = onToggleShake,
                            testTag = "util_shake_button"
                        )
                        UtilityCircleButton(
                            icon = Icons.Outlined.NotificationsActive,
                            label = stringResource(R.string.util_notification_control),
                            isActive = prefs.notificationControlEnabled,
                            onClick = onToggleNotificationControl,
                            testTag = "util_notification_button"
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    UtilityGroupHeader(
                        icon = Icons.Outlined.DashboardCustomize,
                        title = stringResource(R.string.util_display)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        UtilityCircleButton(
                            icon = Icons.Outlined.TrackChanges,
                            label = stringResource(R.string.util_crosshair),
                            isActive = prefs.crosshairConfig.enabled,
                            onClick = onOpenCrosshairCustomization,
                            testTag = "util_crosshair_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UtilityGroupHeader(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Icon(imageVector = icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
    }
}

@Composable
private fun UtilityCircleButton(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val bgColor by animateColorAsState(
        targetValue = if (isActive) BrandBlue.copy(alpha = 0.22f) else SurfaceControl,
        label = "util_bg"
    )
    val iconColor by animateColorAsState(
        targetValue = if (isActive) BrandBlueSoft else TextPrimary,
        label = "util_icon"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive) BrandBlue else BorderSubtle,
        label = "util_border"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(88.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(bgColor)
                .border(1.dp, borderColor, CircleShape)
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = iconColor, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isActive) BrandBlueSoft else TextSecondary,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}
