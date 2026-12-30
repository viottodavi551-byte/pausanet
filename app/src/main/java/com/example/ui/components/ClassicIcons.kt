package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Clean 3-point royal crown icon matching Classic Mode top bar, drawer, and server list.
 */
@Composable
fun ClassicCrownIcon(
    color: Color,
    filled: Boolean = false,
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        val crownPath = Path().apply {
            moveTo(w * 0.14f, h * 0.72f)
            lineTo(w * 0.08f, h * 0.28f)
            lineTo(w * 0.34f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.18f)
            lineTo(w * 0.66f, h * 0.50f)
            lineTo(w * 0.92f, h * 0.28f)
            lineTo(w * 0.86f, h * 0.72f)
            close()
        }

        val strokeW = (w * 0.075f).coerceAtLeast(1.4.dp.toPx())
        if (filled) {
            drawPath(crownPath, color = color, style = Fill)
            // Soft bottom band
            drawLine(
                color = color,
                start = Offset(w * 0.15f, h * 0.82f),
                end = Offset(w * 0.85f, h * 0.82f),
                strokeWidth = strokeW * 1.15f,
                cap = StrokeCap.Round
            )
            // Tiny jewel dots on the 3 peaks
            drawCircle(color, radius = w * 0.065f, center = Offset(w * 0.09f, h * 0.26f))
            drawCircle(color, radius = w * 0.072f, center = Offset(w * 0.50f, h * 0.16f))
            drawCircle(color, radius = w * 0.065f, center = Offset(w * 0.91f, h * 0.26f))
        } else {
            drawPath(
                crownPath,
                color = color,
                style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawLine(
                color = color,
                start = Offset(w * 0.17f, h * 0.84f),
                end = Offset(w * 0.83f, h * 0.84f),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            // Small peak circles
            drawCircle(color, radius = w * 0.048f, center = Offset(w * 0.08f, h * 0.26f))
            drawCircle(color, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.15f))
            drawCircle(color, radius = w * 0.048f, center = Offset(w * 0.92f, h * 0.26f))
        }
    }
}

/**
 * Hanging "43% OFF" coral-red price tag badge inside a soft cream circle with sparkles,
 * matching the "Apenas 24 horas" demo banner.
 */
@Composable
fun ClassicDiscountTagIcon(
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(Color(0xFFFFF1CE))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Hanging string from top center to tag eyelet
            drawLine(
                color = Color(0xFFD99A6C),
                start = Offset(w * 0.48f, 0f),
                end = Offset(w * 0.46f, h * 0.24f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Tiny gold sparkles around the tag
            drawSparkle(Offset(w * 0.18f, h * 0.28f), 4.dp.toPx(), Color(0xFFFFC145))
            drawSparkle(Offset(w * 0.84f, h * 0.34f), 3.2.dp.toPx(), Color(0xFFFFC145))
            drawCircle(Color(0xFFFFC145), radius = 1.8.dp.toPx(), center = Offset(w * 0.22f, h * 0.78f))
            drawCircle(Color(0xFFFF9866), radius = 1.6.dp.toPx(), center = Offset(w * 0.80f, h * 0.72f))

            // Slightly tilted hanging price tag body
            val tagPath = Path().apply {
                moveTo(w * 0.46f, h * 0.17f)
                lineTo(w * 0.70f, h * 0.27f)
                lineTo(w * 0.74f, h * 0.78f)
                quadraticTo(w * 0.74f, h * 0.85f, w * 0.67f, h * 0.86f)
                lineTo(w * 0.32f, h * 0.90f)
                quadraticTo(w * 0.25f, h * 0.90f, w * 0.24f, h * 0.83f)
                lineTo(w * 0.22f, h * 0.33f)
                close()
            }
            drawPath(
                path = tagPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFF6D5A), Color(0xFFE63935))
                )
            )
            // White eyelet hole
            drawCircle(
                color = Color(0xFFFFF1CE),
                radius = 3.dp.toPx(),
                center = Offset(w * 0.46f, h * 0.27f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .offset(x = (-1).dp, y = 7.dp)
                .rotate(-5f)
        ) {
            Text(
                text = "43%",
                color = Color.White,
                fontSize = 11.sp,
                lineHeight = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "OFF",
                color = Color.White.copy(alpha = 0.95f),
                fontSize = 7.5.sp,
                lineHeight = 8.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Draws a concentric layered shield silhouette behind the connected hero emblem, timer, and button.
 */
fun DrawScope.drawClassicConcentricShield(
    center: Offset,
    outerWidth: Float,
    outerHeight: Float
) {
    // Outer wide subtle shield
    val outer = shieldPath(center, outerWidth, outerHeight)
    drawPath(outer, color = Color.White.copy(alpha = 0.055f))
    drawPath(outer, color = Color.White.copy(alpha = 0.05f), style = Stroke(width = 1.6.dp.toPx()))

    // Middle crisp layered shield
    val mid = shieldPath(center.copy(y = center.y + outerHeight * 0.015f), outerWidth * 0.72f, outerHeight * 0.74f)
    drawPath(mid, color = Color.White.copy(alpha = 0.08f))
    drawPath(mid, color = Color.White.copy(alpha = 0.07f), style = Stroke(width = 1.4.dp.toPx()))

    // Inner bright shield framing the emblem and "Desligar" button
    val inner = shieldPath(center.copy(y = center.y + outerHeight * 0.025f), outerWidth * 0.50f, outerHeight * 0.52f)
    drawPath(inner, color = Color.White.copy(alpha = 0.06f))
}

private fun shieldPath(center: Offset, w: Float, h: Float): Path = Path().apply {
    val halfW = w / 2f
    val topY = center.y - h * 0.48f
    val shoulderY = center.y - h * 0.30f
    val lowerY = center.y + h * 0.14f
    val tipY = center.y + h * 0.50f

    moveTo(center.x, topY)
    lineTo(center.x + halfW, shoulderY)
    lineTo(center.x + halfW * 0.94f, lowerY)
    quadraticTo(center.x + halfW * 0.65f, center.y + h * 0.36f, center.x, tipY)
    quadraticTo(center.x - halfW * 0.65f, center.y + h * 0.36f, center.x - halfW * 0.94f, lowerY)
    lineTo(center.x - halfW, shoulderY)
    close()
}

private fun DrawScope.drawSparkle(center: Offset, r: Float, color: Color) {
    drawLine(
        color = color,
        start = Offset(center.x - r, center.y),
        end = Offset(center.x + r, center.y),
        strokeWidth = 1.4.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = Offset(center.x, center.y - r),
        end = Offset(center.x, center.y + r),
        strokeWidth = 1.4.dp.toPx(),
        cap = StrokeCap.Round
    )
}

enum class ClassicRabbitPose {
    SITTING,
    RUNNING,
    RESTING
}

/**
 * Clean vector rabbit silhouette icon for Classic Mode states (idle sitting,
 * connecting/drawer running, and connected resting).
 */
@Composable
fun ClassicRabbitIcon(
    color: Color,
    pose: ClassicRabbitPose = ClassicRabbitPose.SITTING,
    size: Dp = 72.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val sx = this.size.width / 100f
        val sy = this.size.height / 100f

        val path = when (pose) {
            ClassicRabbitPose.SITTING -> Path().apply {
                moveTo(43f * sx, 29f * sy)
                cubicTo(36f * sx, 22f * sy, 31f * sx, 13f * sy, 33f * sx, 11f * sy)
                cubicTo(35f * sx, 9f * sy, 42f * sx, 15f * sy, 47.5f * sx, 25f * sy)
                cubicTo(48f * sx, 25f * sy, 48.5f * sx, 24.5f * sy, 49f * sx, 24f * sy)
                cubicTo(49f * sx, 14f * sy, 52f * sx, 5f * sy, 56f * sx, 6f * sy)
                cubicTo(59f * sx, 7f * sy, 58f * sx, 17f * sy, 55.5f * sx, 25.5f * sy)
                cubicTo(61.5f * sx, 26f * sy, 68f * sx, 29f * sy, 72f * sx, 33.5f * sy)
                cubicTo(74f * sx, 36.5f * sy, 70f * sx, 39f * sy, 65f * sx, 40f * sy)
                cubicTo(61f * sx, 41f * sy, 59f * sx, 44f * sy, 59f * sx, 47.5f * sy)
                cubicTo(63f * sx, 52.5f * sy, 67f * sx, 59f * sy, 67f * sx, 66f * sy)
                cubicTo(67f * sx, 71f * sy, 69.5f * sx, 75f * sy, 66.5f * sx, 77f * sy)
                cubicTo(64.5f * sx, 78f * sy, 62f * sx, 76f * sy, 61f * sx, 72f * sy)
                cubicTo(59.5f * sx, 68f * sy, 57f * sx, 67f * sy, 56f * sx, 71f * sy)
                cubicTo(57f * sx, 77f * sy, 58f * sx, 82f * sy, 57f * sx, 86f * sy)
                cubicTo(63f * sx, 86f * sy, 71f * sx, 86f * sy, 72f * sx, 89f * sy)
                cubicTo(73f * sx, 92f * sy, 63f * sx, 92f * sy, 48f * sx, 92f * sy)
                cubicTo(37f * sx, 92f * sy, 30f * sx, 91f * sy, 28f * sx, 87f * sy)
                cubicTo(25f * sx, 86f * sy, 20f * sx, 84f * sy, 20f * sx, 79f * sy)
                cubicTo(20f * sx, 75f * sy, 24f * sx, 73f * sy, 28f * sx, 73f * sy)
                cubicTo(27f * sx, 61f * sy, 32f * sx, 49f * sy, 40.5f * sx, 41f * sy)
                cubicTo(43.5f * sx, 38f * sy, 43.5f * sx, 33f * sy, 43f * sx, 29f * sy)
                close()
            }

            ClassicRabbitPose.RUNNING -> Path().apply {
                moveTo(42f * sx, 43f * sy)
                cubicTo(33f * sx, 46f * sy, 24f * sx, 52f * sy, 19f * sx, 60f * sy)
                cubicTo(14f * sx, 58f * sy, 11f * sx, 61f * sy, 13f * sx, 65f * sy)
                cubicTo(14f * sx, 67f * sy, 17f * sx, 68f * sy, 20f * sx, 67f * sy)
                cubicTo(15f * sx, 73f * sy, 9f * sx, 77f * sy, 4f * sx, 80f * sy)
                cubicTo(3f * sx, 82f * sy, 7f * sx, 84f * sy, 14f * sx, 81f * sy)
                cubicTo(22f * sx, 78f * sy, 30f * sx, 74f * sy, 36f * sx, 69f * sy)
                cubicTo(44f * sx, 63f * sy, 54f * sx, 59f * sy, 62f * sx, 60f * sy)
                cubicTo(69f * sx, 64f * sy, 78f * sx, 70f * sy, 86f * sx, 73f * sy)
                cubicTo(90f * sx, 74f * sy, 91f * sx, 71f * sy, 87f * sx, 68f * sy)
                cubicTo(79f * sx, 62f * sy, 73f * sx, 56f * sy, 69f * sx, 51f * sy)
                cubicTo(76f * sx, 52f * sy, 85f * sx, 55f * sy, 90f * sx, 53f * sy)
                cubicTo(93f * sx, 52f * sy, 90f * sx, 48f * sy, 82f * sx, 46f * sy)
                cubicTo(75f * sx, 44f * sy, 70f * sx, 42f * sy, 69f * sx, 39f * sy)
                cubicTo(74f * sx, 39f * sy, 80f * sx, 37f * sy, 81f * sx, 33f * sy)
                cubicTo(81f * sx, 29f * sy, 74f * sx, 25f * sy, 65f * sx, 25f * sy)
                cubicTo(58f * sx, 25f * sy, 53f * sx, 28f * sy, 50f * sx, 32f * sy)
                cubicTo(40f * sx, 21f * sy, 26f * sx, 15f * sy, 21f * sx, 18f * sy)
                cubicTo(19f * sx, 20f * sy, 28f * sx, 28f * sy, 41f * sx, 35f * sy)
                cubicTo(34f * sx, 34f * sy, 23f * sx, 32f * sy, 21f * sx, 35f * sy)
                cubicTo(20f * sx, 38f * sy, 30f * sx, 42f * sy, 42f * sx, 43f * sy)
                close()
            }

            ClassicRabbitPose.RESTING -> Path().apply {
                moveTo(48f * sx, 46f * sy)
                cubicTo(37f * sx, 48f * sy, 27f * sx, 53f * sy, 21f * sx, 61f * sy)
                cubicTo(16f * sx, 59f * sy, 12f * sx, 63f * sy, 14f * sx, 68f * sy)
                cubicTo(15f * sx, 72f * sy, 19f * sx, 73f * sy, 23f * sx, 72f * sy)
                cubicTo(28f * sx, 76f * sy, 40f * sx, 78f * sy, 56f * sx, 78f * sy)
                cubicTo(69f * sx, 78f * sy, 82f * sx, 77f * sy, 87f * sx, 74f * sy)
                cubicTo(90f * sx, 72f * sy, 88f * sx, 68f * sy, 82f * sx, 68f * sy)
                cubicTo(74f * sx, 68f * sy, 68f * sx, 67f * sy, 65f * sx, 63f * sy)
                cubicTo(64f * sx, 57f * sy, 67f * sx, 51f * sy, 72f * sx, 48f * sy)
                cubicTo(78f * sx, 48f * sy, 85f * sx, 46f * sy, 86f * sx, 42f * sy)
                cubicTo(86f * sx, 38f * sy, 79f * sx, 34f * sy, 70f * sx, 34f * sy)
                cubicTo(64f * sx, 34f * sy, 60f * sx, 36f * sy, 57f * sx, 39f * sy)
                cubicTo(49f * sx, 27f * sy, 36f * sx, 17f * sy, 32f * sx, 20f * sy)
                cubicTo(30f * sx, 22f * sy, 38f * sx, 32f * sy, 48f * sx, 41f * sy)
                cubicTo(40f * sx, 36f * sy, 29f * sx, 32f * sy, 27f * sx, 35f * sy)
                cubicTo(26f * sx, 38f * sy, 35f * sx, 44f * sy, 48f * sx, 46f * sy)
                close()
            }
        }

        drawPath(path = path, color = color, style = Fill)
    }
}

/**
 * Diagonal carrot silhouette icon (leaves pointing top-right, tip bottom-left)
 * for the Classic Mode circular orange connect button.
 */
@Composable
fun ClassicCarrotIcon(
    color: Color = Color.White,
    cutoutColor: Color = Color(0xFFFF6A3D),
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(size)
            .rotate(45f)
    ) {
        val sx = this.size.width / 100f
        val sy = this.size.height / 100f

        // Center leaf
        val leafMid = Path().apply {
            moveTo(50f * sx, 31f * sy)
            cubicTo(46f * sx, 22f * sy, 46f * sx, 12f * sy, 50f * sx, 10f * sy)
            cubicTo(54f * sx, 12f * sy, 54f * sx, 22f * sy, 50f * sx, 31f * sy)
            close()
        }
        // Left leaf
        val leafLeft = Path().apply {
            moveTo(48f * sx, 31f * sy)
            cubicTo(41f * sx, 26f * sy, 33f * sx, 19f * sy, 34f * sx, 15f * sy)
            cubicTo(36f * sx, 12f * sy, 43f * sx, 19f * sy, 48f * sx, 31f * sy)
            close()
        }
        // Right leaf
        val leafRight = Path().apply {
            moveTo(52f * sx, 31f * sy)
            cubicTo(59f * sx, 26f * sy, 67f * sx, 19f * sy, 66f * sx, 15f * sy)
            cubicTo(64f * sx, 12f * sy, 57f * sx, 19f * sy, 52f * sx, 31f * sy)
            close()
        }
        // Carrot body
        val body = Path().apply {
            moveTo(50f * sx, 88f * sy)
            cubicTo(47f * sx, 88f * sy, 41f * sx, 68f * sy, 37f * sx, 50f * sy)
            cubicTo(35f * sx, 40f * sy, 41f * sx, 34f * sy, 50f * sx, 34f * sy)
            cubicTo(59f * sx, 34f * sy, 65f * sx, 40f * sy, 63f * sx, 50f * sy)
            cubicTo(59f * sx, 68f * sy, 53f * sx, 88f * sy, 50f * sx, 88f * sy)
            close()
        }

        drawPath(path = leafLeft, color = color, style = Fill)
        drawPath(path = leafMid, color = color, style = Fill)
        drawPath(path = leafRight, color = color, style = Fill)
        drawPath(path = body, color = color, style = Fill)

        val grooveStroke = 3.8f * sx
        drawLine(
            color = cutoutColor,
            start = Offset(38f * sx, 48f * sy),
            end = Offset(49f * sx, 48f * sy),
            strokeWidth = grooveStroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = cutoutColor,
            start = Offset(50f * sx, 58f * sy),
            end = Offset(60f * sx, 58f * sy),
            strokeWidth = grooveStroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = cutoutColor,
            start = Offset(43f * sx, 69f * sy),
            end = Offset(51f * sx, 69f * sy),
            strokeWidth = grooveStroke,
            cap = StrokeCap.Round
        )
    }
}


