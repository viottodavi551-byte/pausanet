package com.example.service

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.View
import com.example.model.FloatingBubbleConfig
import kotlin.math.min

/**
 * Custom Canvas view replicating the frosted radial floating control disc
 * with direction badge (ALL / ▲ UP / ▼ DN), countdown, and target app icon.
 */
@SuppressLint("ViewConstructor")
class FloatingBubbleView(context: Context) : View(context) {

    private var config: FloatingBubbleConfig = FloatingBubbleConfig()
    private var isPaused: Boolean = false
    private var remainingSeconds: Int = 0
    private var appIconBitmap: Bitmap? = null
    private var centerTag: String? = null
    private var accentColorOverride: Int? = null

    private val density = context.resources.displayMetrics.density
    private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val centerDotPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val centerInnerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#181A1F")
    }
    private val badgeStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f * density
        color = Color.parseColor("#60FFFFFF")
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val tagBgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tagRect = RectF()
    private val iconClipPath = Path()
    private val badgeRect = RectF()

    fun updateState(
        config: FloatingBubbleConfig,
        isPaused: Boolean,
        remainingSeconds: Int,
        appIcon: Bitmap?,
        centerTag: String? = null,
        accentColorOverride: Int? = null
    ) {
        this.config = config
        this.isPaused = isPaused
        this.remainingSeconds = remainingSeconds
        this.appIconBitmap = appIcon
        this.centerTag = centerTag
        this.accentColorOverride = accentColorOverride
        alpha = config.opacity.coerceIn(0.35f, 1f)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val cx = w / 2f
        val cy = h / 2f
        val pad = 4f * density
        val radius = min(w, h) / 2f - pad

        val stateAccent = accentColorOverride ?: if (isPaused) config.pauseColorInt else Color.parseColor("#22C55E")

        val outerColor = if (isPaused) {
            Color.argb(
                220,
                Color.red(stateAccent),
                Color.green(stateAccent),
                Color.blue(stateAccent)
            )
        } else {
            Color.parseColor("#9AA1AC")
        }
        val midColor = if (isPaused) {
            Color.argb(120, Color.red(stateAccent) / 3, Color.green(stateAccent) / 3, Color.blue(stateAccent) / 3)
        } else {
            Color.parseColor("#2C3038")
        }
        val coreColor = Color.parseColor("#0D0E11")

        circlePaint.shader = RadialGradient(
            cx,
            cy,
            radius,
            intArrayOf(coreColor, midColor, outerColor),
            floatArrayOf(0.0f, 0.56f, 1.0f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, radius, circlePaint)

        rimPaint.strokeWidth = if (isPaused) 2.2f * density else 1.5f * density
        rimPaint.color = if (isPaused) stateAccent else Color.parseColor("#66FFFFFF")
        canvas.drawCircle(cx, cy, radius, rimPaint)

        if (isPaused) {
            glowPaint.strokeWidth = 3f * density
            glowPaint.color = Color.argb(
                145,
                Color.red(stateAccent),
                Color.green(stateAccent),
                Color.blue(stateAccent)
            )
            canvas.drawCircle(cx, cy, radius + 1.5f * density, glowPaint)
        }

        // Center content: countdown -> tag -> classic hollow dot
        when {
            isPaused && remainingSeconds > 0 -> {
                textPaint.textSize = radius * 0.50f
                val fm = textPaint.fontMetrics
                val textY = cy - (fm.ascent + fm.descent) / 2f
                canvas.drawText("${remainingSeconds}s", cx, textY, textPaint)
            }
            !centerTag.isNullOrBlank() && centerTag!!.startsWith("▲") || !centerTag.isNullOrBlank() && centerTag!!.startsWith("▼") -> {
                textPaint.textSize = radius * 0.42f
                val fm = textPaint.fontMetrics
                val textY = cy - (fm.ascent + fm.descent) / 2f
                canvas.drawText(centerTag!!, cx, textY, textPaint)
            }
            else -> {
                val outerDot = radius * 0.20f
                centerDotPaint.color = if (isPaused) stateAccent else Color.WHITE
                canvas.drawCircle(cx, cy, outerDot, centerDotPaint)

                centerInnerPaint.color = if (isPaused) Color.WHITE else Color.parseColor("#181A1F")
                canvas.drawCircle(cx, cy, outerDot * 0.48f, centerInnerPaint)
            }
        }

        // Small bottom direction pill when single bubble has a specific tag (UP / DN / CUST)
        val tag = centerTag
        if (!tag.isNullOrBlank() && !tag.startsWith("▲") && !tag.startsWith("▼")) {
            textPaint.textSize = (radius * 0.28f).coerceAtLeast(8.5f * density)
            val tw = textPaint.measureText(tag)
            val pillW = tw + 10f * density
            val pillH = textPaint.textSize + 5f * density
            val top = cy + radius - pillH * 0.72f
            tagRect.set(cx - pillW / 2f, top, cx + pillW / 2f, top + pillH)
            tagBgPaint.color = if (isPaused) stateAccent else Color.parseColor("#DD181A1F")
            canvas.drawRoundRect(tagRect, pillH / 2f, pillH / 2f, tagBgPaint)
            val fm = textPaint.fontMetrics
            val ty = tagRect.centerY() - (fm.ascent + fm.descent) / 2f
            canvas.drawText(tag, cx, ty, textPaint)
        }

        // App icon badge perched on upper-left rim
        val icon = appIconBitmap
        if (config.showAppIcon && icon != null) {
            val badgeRadius = (radius * 0.29f).coerceIn(10f * density, 15f * density)
            val badgeAngleRad = Math.toRadians(-108.0)
            val bx = cx + (radius - badgeRadius * 0.25f) * Math.cos(badgeAngleRad).toFloat()
            val by = cy + (radius - badgeRadius * 0.25f) * Math.sin(badgeAngleRad).toFloat()

            canvas.drawCircle(bx, by, badgeRadius + 1.5f * density, badgeBgPaint)
            iconClipPath.reset()
            iconClipPath.addCircle(bx, by, badgeRadius, Path.Direction.CW)
            canvas.save()
            canvas.clipPath(iconClipPath)
            badgeRect.set(bx - badgeRadius, by - badgeRadius, bx + badgeRadius, by + badgeRadius)
            canvas.drawBitmap(icon, null, badgeRect, null)
            canvas.restore()
            canvas.drawCircle(bx, by, badgeRadius, badgeStrokePaint)
        }
    }
}
