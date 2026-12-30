package com.example.service

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import com.example.model.CrosshairConfig
import kotlin.math.min

/**
 * Non-interactive floating reticle overlay toggled from Display Utilities -> Mira.
 */
@SuppressLint("ViewConstructor")
class CrosshairOverlayView(context: Context) : View(context) {

    private var config: CrosshairConfig = CrosshairConfig()
    private val density = context.resources.displayMetrics.density

    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    fun updateConfig(config: CrosshairConfig) {
        this.config = config
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val half = min(width, height) / 2f - 2f * density
        val strokePx = (config.thicknessDp * density).coerceAtLeast(1.5f)
        val gap = (half * 0.28f).coerceAtLeast(4f * density)

        strokePaint.color = config.colorInt
        strokePaint.strokeWidth = strokePx
        dotPaint.color = config.colorInt

        // Outer subtle ring
        strokePaint.alpha = 180
        canvas.drawCircle(cx, cy, half * 0.62f, strokePaint)

        // Four tick lines
        strokePaint.alpha = 240
        canvas.drawLine(cx - half, cy, cx - gap, cy, strokePaint)
        canvas.drawLine(cx + gap, cy, cx + half, cy, strokePaint)
        canvas.drawLine(cx, cy - half, cx, cy - gap, strokePaint)
        canvas.drawLine(cx, cy + gap, cx, cy + half, strokePaint)

        // Center dot
        canvas.drawCircle(cx, cy, strokePx * 1.15f, dotPaint)
    }
}
