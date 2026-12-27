package com.example.service

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.view.View

/**
 * Purely visual, non-touchable Custom HUD Fire-Button Sweet-Spot & Drag-Lane overlay.
 * Helps Free Fire players align their Fire Button at bottom-right (42%–48% size) with
 * clear upward drag headroom in Training Ground / Custom HUD settings. Zero touch injection.
 */
class FloatingFireZoneGuideView(
    context: Context,
    private var recommendedFirePct: Int = 44
) : View(context) {

    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xAA00E5FF.toInt()
        strokeWidth = dp(2f)
        style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(dp(5f), dp(4f)), 0f)
    }

    private val innerGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x2200E5FF
        style = Paint.Style.FILL
    }

    private val lanePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xAA00E676.toInt()
        strokeWidth = dp(1.8f)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        pathEffect = DashPathEffect(floatArrayOf(dp(6f), dp(4f)), 0f)
    }

    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xCC00E676.toInt()
        strokeWidth = dp(2f)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xEEFFFFFF.toInt()
        textSize = dp(9.5f)
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
    }

    private val arrowPath = Path()

    fun updateFirePct(firePct: Int) {
        if (recommendedFirePct == firePct) return
        recommendedFirePct = firePct
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width * 0.50f
        val circleCy = height - dp(40f)
        val radius = dp((recommendedFirePct * 0.52f).coerceIn(18f, 28f))

        // Drag lane extending straight upward from Fire Button center
        val laneTop = dp(18f)
        val laneBottom = circleCy - radius - dp(4f)
        if (laneBottom > laneTop + dp(12f)) {
            canvas.drawLine(cx, laneBottom, cx, laneTop, lanePaint)
            arrowPath.reset()
            arrowPath.moveTo(cx - dp(6f), laneTop + dp(7f))
            arrowPath.lineTo(cx, laneTop)
            arrowPath.lineTo(cx + dp(6f), laneTop + dp(7f))
            canvas.drawPath(arrowPath, arrowPaint)
        }

        // Sweet-spot Fire Button target circle
        canvas.drawCircle(cx, circleCy, radius, innerGlowPaint)
        canvas.drawCircle(cx, circleCy, radius, ringPaint)
        canvas.drawText("FIRE ${recommendedFirePct}%", cx, circleCy + dp(3.5f), labelPaint)
        canvas.drawText("DRAG UP", cx, dp(12f), labelPaint)
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}
