package com.example.service

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View

/**
 * Draggable + Lockable Custom HUD Fire-Button Sweet-Spot & Drag-Lane overlay.
 * - UNLOCKED: User can drag this overlay directly onto their Free Fire Fire Button,
 *   resize it via BTN -/+ on the HUD, then tap LOCK so it stays permanently pinned.
 * - LOCKED: Window receives FLAG_NOT_TOUCHABLE so 100% of drags pass through directly
 *   to Free Fire's real Fire Button without moving or blocking touches.
 */
class FloatingFireZoneGuideView(
    context: Context,
    private var fireScalePct: Int = 44,
    private var isLocked: Boolean = false
) : View(context) {

    private val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x44061020
        style = Paint.Style.FILL
    }

    private val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xCC00E5FF.toInt()
        strokeWidth = dp(1.5f)
        style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(dp(6f), dp(4f)), 0f)
    }

    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xDD00E5FF.toInt()
        strokeWidth = dp(2.2f)
        style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(dp(5f), dp(4f)), 0f)
    }

    private val innerGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x2800E5FF
        style = Paint.Style.FILL
    }

    private val lanePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xCC00E676.toInt()
        strokeWidth = dp(1.8f)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        pathEffect = DashPathEffect(floatArrayOf(dp(6f), dp(4f)), 0f)
    }

    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xEE00E676.toInt()
        strokeWidth = dp(2.2f)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xF5FFFFFF.toInt()
        textSize = dp(9.5f)
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
    }

    private val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xDDFFB300.toInt()
        style = Paint.Style.FILL
    }

    private val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF040812.toInt()
        textSize = dp(8.2f)
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }

    private val arrowPath = Path()
    private val rectF = RectF()

    init {
        applyVisualState()
    }

    fun updateState(newFireScalePct: Int, newLocked: Boolean) {
        val clamped = newFireScalePct.coerceIn(35, 65)
        if (fireScalePct == clamped && isLocked == newLocked) return
        fireScalePct = clamped
        isLocked = newLocked
        applyVisualState()
        invalidate()
    }

    private fun applyVisualState() {
        ringPaint.color = if (isLocked) 0x8800E676.toInt() else 0xDD00E5FF.toInt()
        innerGlowPaint.color = if (isLocked) 0x1000E676 else 0x2A00E5FF
        lanePaint.color = if (isLocked) 0x7700E676 else 0xCC00E676.toInt()
        arrowPaint.color = if (isLocked) 0x8800E676.toInt() else 0xEE00E676.toInt()
        labelPaint.color = if (isLocked) 0xBBFFFFFF.toInt() else 0xF5FFFFFF.toInt()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width * 0.50f
        val radius = dp((fireScalePct * 0.58f).coerceIn(18f, 38f))
        val circleCy = (height - radius - dp(12f)).coerceAtLeast(dp(56f))

        // When UNLOCKED show crisp draggable frame & move hint so player knows they can drag it
        if (!isLocked) {
            rectF.set(dp(2f), dp(2f), width - dp(2f), height - dp(2f))
            canvas.drawRoundRect(rectF, dp(14f), dp(14f), cardBgPaint)
            canvas.drawRoundRect(rectF, dp(14f), dp(14f), cardBorderPaint)

            // Top status pill badge
            rectF.set(dp(10f), dp(6f), width - dp(10f), dp(22f))
            canvas.drawRoundRect(rectF, dp(99f), dp(99f), badgePaint)
            canvas.drawText("DRAG TO FIRE BTN", cx, dp(17f), badgeTextPaint)
        } else {
            canvas.drawText("LOCKED • ${fireScalePct}%", cx, dp(13f), labelPaint)
        }

        // Upward drag lane extending straight above the Fire Button center
        val laneTop = if (isLocked) dp(24f) else dp(34f)
        val laneBottom = circleCy - radius - dp(4f)
        if (laneBottom > laneTop + dp(10f)) {
            canvas.drawLine(cx, laneBottom, cx, laneTop, lanePaint)
            arrowPath.reset()
            arrowPath.moveTo(cx - dp(6f), laneTop + dp(7f))
            arrowPath.lineTo(cx, laneTop)
            arrowPath.lineTo(cx + dp(6f), laneTop + dp(7f))
            canvas.drawPath(arrowPath, arrowPaint)
        }

        // Target Fire Button circle + crosshair center dot
        canvas.drawCircle(cx, circleCy, radius, innerGlowPaint)
        canvas.drawCircle(cx, circleCy, radius, ringPaint)
        canvas.drawCircle(cx, circleCy, dp(2.2f), labelPaint)
        if (!isLocked) {
            canvas.drawText("FIRE ${fireScalePct}%", cx, circleCy + dp(13f), labelPaint)
        }
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}
