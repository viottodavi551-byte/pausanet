package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CrosshairConfig
import com.example.model.CutDirection
import com.example.model.FloatingBubbleConfig
import com.example.model.LiveTrafficStats
import com.example.model.TrafficRuleConfig
import com.example.ui.theme.BgGraphite
import com.example.ui.theme.BgGridLine
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.StatusActiveGreen
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun FloatingPreviewStage(
    bubbleConfig: FloatingBubbleConfig,
    crosshairConfig: CrosshairConfig,
    trafficRule: TrafficRuleConfig,
    dualButtonsEnabled: Boolean,
    appIcon: Bitmap?,
    isServiceRunning: Boolean,
    isUpPaused: Boolean,
    isDownPaused: Boolean,
    remainingSeconds: Int,
    stats: LiveTrafficStats,
    onSingleBubbleTap: () -> Unit,
    onUpBubbleTap: () -> Unit,
    onDownBubbleTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    var singleOffset by remember { mutableStateOf(Offset.Zero) }
    var upOffset by remember { mutableStateOf(Offset.Zero) }
    var downOffset by remember { mutableStateOf(Offset.Zero) }

    val isAnyPaused = isUpPaused || isDownPaused
    val singleAccent = when (trafficRule.direction) {
        CutDirection.UPLOAD -> StatusAmber
        CutDirection.DOWNLOAD -> StatusCyan
        else -> bubbleConfig.pauseColor
    }
    val singleTag = when (trafficRule.direction) {
        CutDirection.BOTH -> null
        CutDirection.UPLOAD -> "UP"
        CutDirection.DOWNLOAD -> "DOWN"
        CutDirection.CUSTOM -> "CUST"
    }

    val cdPreview = stringResource(R.string.cd_floating_preview)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(BgGraphite)
    ) {
        val maxOffsetX = with(density) { (maxWidth / 2 - (bubbleConfig.sizeDp / 2).dp - 12.dp).toPx().coerceAtLeast(24f) }
        val maxOffsetY = with(density) { (maxHeight / 2 - (bubbleConfig.sizeDp / 2).dp - 24.dp).toPx().coerceAtLeast(24f) }

        // Graph-paper technical grid background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stepPx = 22.dp.toPx()
            var x = 0f
            while (x <= size.width) {
                drawLine(BgGridLine, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += stepPx
            }
            var y = 0f
            while (y <= size.height) {
                drawLine(BgGridLine, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += stepPx
            }
            val glowColor = when {
                isUpPaused && isDownPaused -> bubbleConfig.pauseColor
                isUpPaused -> StatusAmber
                isDownPaused -> StatusCyan
                else -> Color(0xFF1E88FF)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor.copy(alpha = if (isAnyPaused) 0.14f else 0.06f), Color.Transparent),
                    center = Offset(size.width / 2f, size.height * 0.56f),
                    radius = size.minDimension * 0.65f
                ),
                radius = size.minDimension * 0.65f,
                center = Offset(size.width / 2f, size.height * 0.56f)
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, BgGraphite.copy(alpha = 0.85f)),
                    startY = size.height * 0.72f,
                    endY = size.height
                )
            )
        }

        // Top live UP & DOWN status/telemetry pills
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 10.dp, start = 14.dp)
        ) {
            val upRule = trafficRule.effectiveUploadRule(isUpPaused)
            val downRule = trafficRule.effectiveDownloadRule(isDownPaused)

            DirectionTelemetryPill(
                label = "▲ UP",
                status = if (isUpPaused) upRule.summaryText() else if (isServiceRunning) formatRate(stats.upBytesPerSec) else "Livre",
                droppedCount = if (isServiceRunning) stats.upPacketsDropped else 0L,
                isActiveFilter = isUpPaused,
                accentColor = StatusAmber
            )
            DirectionTelemetryPill(
                label = "▼ DN",
                status = if (isDownPaused) downRule.summaryText() else if (isServiceRunning) formatRate(stats.downBytesPerSec) else "Livre",
                droppedCount = if (isServiceRunning) stats.downPacketsDropped else 0L,
                isActiveFilter = isDownPaused,
                accentColor = StatusCyan
            )
        }

        if (crosshairConfig.enabled) {
            CrosshairPreviewBadge(
                config = crosshairConfig,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 14.dp)
            )
        }

        if (dualButtonsEnabled) {
            // Two independent draggable bubbles: ▲ UP and ▼ DN
            val upScale by animateFloatAsState(
                targetValue = if (isUpPaused) 1.08f else 1f,
                animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
                label = "up_scale"
            )
            val downScale by animateFloatAsState(
                targetValue = if (isDownPaused) 1.08f else 1f,
                animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
                label = "down_scale"
            )
            val dualConfig = bubbleConfig.copy(
                sizeDp = (bubbleConfig.sizeDp * 0.90f).coerceIn(58f, 84f),
                showAppIcon = false
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset {
                        IntOffset(
                            (upOffset.x - with(density) { 58.dp.toPx() }).roundToInt(),
                            upOffset.y.roundToInt()
                        )
                    }
                    .scale(upScale)
                    .alpha(bubbleConfig.opacity.coerceIn(0.4f, 1f))
                    .testTag("floating_preview_up_button")
                    .pointerInput(maxOffsetX, maxOffsetY) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            upOffset = Offset(
                                (upOffset.x + dragAmount.x).coerceIn(-maxOffsetX, maxOffsetX),
                                (upOffset.y + dragAmount.y).coerceIn(-maxOffsetY, maxOffsetY)
                            )
                        }
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button,
                        onClick = onUpBubbleTap
                    )
            ) {
                FloatingBubbleDisc(
                    config = dualConfig,
                    appIcon = null,
                    isPaused = isUpPaused,
                    isServiceRunning = isServiceRunning,
                    remainingSeconds = if (isUpPaused) remainingSeconds else 0,
                    centerTextOverride = "▲ UP",
                    accentOverride = StatusAmber
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset {
                        IntOffset(
                            (downOffset.x + with(density) { 58.dp.toPx() }).roundToInt(),
                            downOffset.y.roundToInt()
                        )
                    }
                    .scale(downScale)
                    .alpha(bubbleConfig.opacity.coerceIn(0.4f, 1f))
                    .testTag("floating_preview_down_button")
                    .pointerInput(maxOffsetX, maxOffsetY) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            downOffset = Offset(
                                (downOffset.x + dragAmount.x).coerceIn(-maxOffsetX, maxOffsetX),
                                (downOffset.y + dragAmount.y).coerceIn(-maxOffsetY, maxOffsetY)
                            )
                        }
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button,
                        onClick = onDownBubbleTap
                    )
            ) {
                FloatingBubbleDisc(
                    config = dualConfig,
                    appIcon = null,
                    isPaused = isDownPaused,
                    isServiceRunning = isServiceRunning,
                    remainingSeconds = if (isDownPaused) remainingSeconds else 0,
                    centerTextOverride = "▼ DN",
                    accentOverride = StatusCyan
                )
            }
        } else {
            // Single draggable frosted floating disc
            val scale by animateFloatAsState(
                targetValue = if (isAnyPaused) 1.07f else 1f,
                animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
                label = "bubble_scale"
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset { IntOffset(singleOffset.x.roundToInt(), singleOffset.y.roundToInt()) }
                    .scale(scale)
                    .alpha(bubbleConfig.opacity.coerceIn(0.4f, 1f))
                    .size((bubbleConfig.sizeDp + 20f).dp)
                    .testTag("floating_preview_button")
                    .semantics { contentDescription = cdPreview }
                    .pointerInput(maxOffsetX, maxOffsetY, bubbleConfig.snapToEdge) {
                        detectDragGestures(
                            onDragEnd = {
                                if (bubbleConfig.snapToEdge) {
                                    val targetX = if (singleOffset.x < 0f) -maxOffsetX else maxOffsetX
                                    singleOffset = Offset(targetX, singleOffset.y)
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                singleOffset = Offset(
                                    (singleOffset.x + dragAmount.x).coerceIn(-maxOffsetX, maxOffsetX),
                                    (singleOffset.y + dragAmount.y).coerceIn(-maxOffsetY, maxOffsetY)
                                )
                            }
                        )
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button,
                        onClick = onSingleBubbleTap
                    )
            ) {
                FloatingBubbleDisc(
                    config = bubbleConfig,
                    appIcon = appIcon,
                    isPaused = isAnyPaused,
                    isServiceRunning = isServiceRunning,
                    remainingSeconds = remainingSeconds,
                    bottomTag = singleTag,
                    accentOverride = singleAccent
                )
            }
        }

        val hintText = when {
            isServiceRunning && isUpPaused && isDownPaused -> "Upload e Download pausados"
            isServiceRunning && isUpPaused -> "Upload cortado • Download livre"
            isServiceRunning && isDownPaused -> "Download cortado • Upload livre"
            isServiceRunning -> "Serviço ativo • toque para aplicar regra"
            dualButtonsEnabled -> "Arraste ou toque nas bolhas ▲ UP e ▼ DN"
            else -> stringResource(R.string.preview_hint_idle)
        }
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        ) {
            Text(
                text = hintText,
                style = MaterialTheme.typography.labelSmall,
                color = if (isAnyPaused) singleAccent else TextSecondary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun DirectionTelemetryPill(
    label: String,
    status: String,
    droppedCount: Long,
    isActiveFilter: Boolean,
    accentColor: Color
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.border(
            1.dp,
            if (isActiveFilter) accentColor.copy(alpha = 0.6f) else BorderSubtle,
            RoundedCornerShape(10.dp)
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isActiveFilter) accentColor else TextPrimary
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = if (droppedCount > 0) "$status ($droppedCount)" else status,
                style = MaterialTheme.typography.labelSmall,
                color = if (isActiveFilter) accentColor else TextSecondary
            )
        }
    }
}

@Composable
fun FloatingBubbleDisc(
    config: FloatingBubbleConfig,
    appIcon: Bitmap?,
    isPaused: Boolean,
    isServiceRunning: Boolean,
    remainingSeconds: Int,
    centerTextOverride: String? = null,
    bottomTag: String? = null,
    accentOverride: Color? = null,
    modifier: Modifier = Modifier
) {
    val diameterDp = config.sizeDp.dp
    val pauseColor = accentOverride ?: config.pauseColor

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(diameterDp + 16.dp)
    ) {
        Canvas(modifier = Modifier.size(diameterDp)) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            val outerColor = if (isPaused) pauseColor.copy(alpha = 0.85f) else Color(0xFF9EA5B0)
            val midColor = if (isPaused) pauseColor.copy(alpha = 0.25f) else Color(0xFF31353D)
            val coreColor = Color(0xFF0C0D10)

            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(0.0f to coreColor, 0.55f to midColor, 1.0f to outerColor),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
            drawCircle(
                color = if (isPaused) pauseColor else if (isServiceRunning) StatusActiveGreen.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.36f),
                radius = radius,
                center = center,
                style = Stroke(width = if (isPaused) 2.2.dp.toPx() else 1.2.dp.toPx())
            )
            if (isPaused) {
                drawCircle(
                    color = pauseColor.copy(alpha = 0.35f),
                    radius = radius + 4.dp.toPx(),
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )
            }
            if (!(isPaused && remainingSeconds > 0) && centerTextOverride == null) {
                val dotRadius = radius * 0.20f
                drawCircle(color = if (isPaused) pauseColor else Color.White, radius = dotRadius, center = center)
                drawCircle(color = if (isPaused) Color.White else Color(0xFF15171B), radius = dotRadius * 0.48f, center = center)
            }
        }

        when {
            isPaused && remainingSeconds > 0 -> {
                Text(
                    text = "${remainingSeconds}s",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                    color = Color.White
                )
            }
            centerTextOverride != null -> {
                Text(
                    text = centerTextOverride,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                    color = if (isPaused) Color.White else pauseColor
                )
            }
        }

        if (!bottomTag.isNullOrBlank()) {
            Surface(
                color = if (isPaused) pauseColor else Color(0xDD181A1F),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp)
            ) {
                Text(
                    text = bottomTag,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }

        if (config.showAppIcon && appIcon != null) {
            val badgeSize = (config.sizeDp * 0.28f).coerceIn(20f, 28f).dp
            val angleRad = Math.toRadians(-108.0)
            val orbitDp = config.sizeDp * 0.46f
            val offsetX = (orbitDp * cos(angleRad)).dp
            val offsetY = (orbitDp * sin(angleRad)).dp

            Box(
                modifier = Modifier
                    .offset(x = offsetX, y = offsetY)
                    .size(badgeSize)
                    .clip(CircleShape)
                    .background(Color(0xFF181A1F))
                    .border(1.5.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = appIcon.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .size(badgeSize - 2.dp)
                        .clip(CircleShape)
                )
            }
        }
    }
}

@Composable
private fun CrosshairPreviewBadge(
    config: CrosshairConfig,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.84f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Canvas(modifier = Modifier.size(22.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val half = size.minDimension / 2f - 1.dp.toPx()
                val gap = half * 0.30f
                val stroke = config.thicknessDp.dp.toPx().coerceIn(1.2f, 4f)
                drawCircle(config.color.copy(alpha = 0.7f), radius = half * 0.62f, style = Stroke(stroke))
                drawLine(config.color, Offset(cx - half, cy), Offset(cx - gap, cy), stroke, StrokeCap.Round)
                drawLine(config.color, Offset(cx + gap, cy), Offset(cx + half, cy), stroke, StrokeCap.Round)
                drawLine(config.color, Offset(cx, cy - half), Offset(cx, cy - gap), stroke, StrokeCap.Round)
                drawLine(config.color, Offset(cx, cy + gap), Offset(cx, cy + half), stroke, StrokeCap.Round)
                drawCircle(config.color, radius = stroke, center = Offset(cx, cy))
            }
            Text("Mira", style = MaterialTheme.typography.labelSmall, color = config.color)
        }
    }
}

private fun formatRate(bytesPerSec: Long): String = when {
    bytesPerSec >= 1_000_000 -> String.format("%.1f MB/s", bytesPerSec / 1_000_000.0)
    bytesPerSec >= 1_000 -> "${bytesPerSec / 1_000} KB/s"
    bytesPerSec > 0 -> "$bytesPerSec B/s"
    else -> "Livre"
}
