package com.example.service

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import com.example.model.CrosshairColor
import com.example.model.CrosshairStyle

/**
 * Purely visual, non-touchable center-screen reference reticle & vertical drag-aim guide overlay.
 * ZERO touch injection, ZERO Accessibility abuse, ZERO memory reading, ZERO game modification (100% ban-safe).
 */
class FloatingCrosshairView(
    context: Context,
    private var style: CrosshairStyle = CrosshairStyle.CROSS,
    private var colorSpec: CrosshairColor = CrosshairColor.CYAN,
    private var dragGuideEnabled: Boolean = false,
    private var dragGuideHeightDp: Int = 88,
    private var headMarkerEnabled: Boolean = true,
    private var scalePercent: Int = 100,
    private var alphaPercent: Int = 90
) : View(context) {

    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = withAlpha(colorSpec.argb.toInt(), alphaPercent)
        strokeWidth = dp(2f)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = withAlpha(0xFF000000.toInt(), (alphaPercent * 0.72f).toInt())
        strokeWidth = dp(3.8f)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = withAlpha(colorSpec.argb.toInt(), alphaPercent)
        style = Paint.Style.FILL
    }

    private val guideLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = withAlpha(colorSpec.argb.toInt(), (alphaPercent * 0.62f).toInt())
        strokeWidth = dp(1.4f)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        pathEffect = DashPathEffect(floatArrayOf(dp(5f), dp(4f)), 0f)
    }

    private val guideTickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = withAlpha(colorSpec.argb.toInt(), (alphaPercent * 0.75f).toInt())
        strokeWidth = dp(1.5f)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val headBracketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = withAlpha(colorSpec.argb.toInt(), (alphaPercent * 0.50f).toInt())
        strokeWidth = dp(1.2f)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val headLockRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = withAlpha(0xFF00E676.toInt(), (alphaPercent * 0.70f).toInt())
        strokeWidth = dp(1.3f)
        style = Paint.Style.STROKE
    }

    private val chevronPath = Path()

    fun updateConfig(
        newStyle: CrosshairStyle,
        newColor: CrosshairColor,
        newDragGuideEnabled: Boolean,
        newDragGuideHeightDp: Int,
        newHeadMarkerEnabled: Boolean,
        newScalePercent: Int,
        newAlphaPercent: Int
    ) {
        if (style == newStyle &&
            colorSpec == newColor &&
            dragGuideEnabled == newDragGuideEnabled &&
            dragGuideHeightDp == newDragGuideHeightDp &&
            headMarkerEnabled == newHeadMarkerEnabled &&
            scalePercent == newScalePercent &&
            alphaPercent == newAlphaPercent
        ) return

        style = newStyle
        colorSpec = newColor
        dragGuideEnabled = newDragGuideEnabled
        dragGuideHeightDp = newDragGuideHeightDp
        headMarkerEnabled = newHeadMarkerEnabled
        scalePercent = newScalePercent.coerceIn(70, 150)
        alphaPercent = newAlphaPercent.coerceIn(35, 100)

        val base = newColor.argb.toInt()
        strokePaint.color = withAlpha(base, alphaPercent)
        outlinePaint.color = withAlpha(0xFF000000.toInt(), (alphaPercent * 0.72f).toInt())
        fillPaint.color = withAlpha(base, alphaPercent)
        guideLinePaint.color = withAlpha(base, (alphaPercent * 0.62f).toInt())
        guideTickPaint.color = withAlpha(base, (alphaPercent * 0.75f).toInt())
        headBracketPaint.color = withAlpha(base, (alphaPercent * 0.50f).toInt())
        headLockRingPaint.color = withAlpha(0xFF00E676.toInt(), (alphaPercent * 0.70f).toInt())
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = if (dragGuideEnabled) dp(28f) else height / 2f
        val s = scalePercent / 100f
        val gap = dp(4f) * s
        val arm = dp(9f) * s
        val ringR = dp(8f) * s
        val dotR = dp(2.4f) * s

        // Subtle Head-Zone Lock Target Ring slightly above center reticle:
        // keeps player resting the main reticle at upper chest/neck before dragging up
        if (headMarkerEnabled) {
            val headY = (cy - dp(15f) * s).coerceAtLeast(dp(7f))
            val headR = dp(4.2f) * s
            canvas.drawCircle(cx, headY, headR, headLockRingPaint)
            canvas.drawPoint(cx, headY, fillPaint)
            canvas.drawLine(cx, headY + headR + dp(1.5f), cx, cy - dp(4f) * s, headBracketPaint)
        }

        // Optional purely-visual Drag-Head alignment rail (below crosshair)
        if (dragGuideEnabled) {
            val railStartY = cy + dp(12f) * s
            val railEndY = (railStartY + dp(dragGuideHeightDp.toFloat())).coerceAtMost(height - dp(6f))

            // Subtle horizontal head-level framing wings
            val wingGap = dp(18f) * s
            val wingLen = dp(10f) * s
            canvas.drawLine(cx - wingGap - wingLen, cy, cx - wingGap, cy, headBracketPaint)
            canvas.drawLine(cx + wingGap, cy, cx + wingGap + wingLen, cy, headBracketPaint)

            // Vertical dashed straight-drag guide line
            canvas.drawLine(cx, railStartY, cx, railEndY, guideLinePaint)

            // Upward chevron direction ticks for muscle-memory vertical drag
            val step = dp(24f)
            var y = railEndY - dp(8f)
            while (y > railStartY + dp(8f)) {
                val cw = dp(5.2f) * s
                val ch = dp(4.2f) * s
                chevronPath.reset()
                chevronPath.moveTo(cx - cw, y + ch)
                chevronPath.lineTo(cx, y)
                chevronPath.lineTo(cx + cw, y + ch)
                canvas.drawPath(chevronPath, guideTickPaint)
                y -= step
            }

            // Small anchor dot at bottom of drag rail
            canvas.drawCircle(cx, railEndY, dp(2.2f) * s, guideTickPaint)
        }

        // Main center reticle
        when (style) {
            CrosshairStyle.DOT -> {
                outlinePaint.style = Paint.Style.FILL
                canvas.drawCircle(cx, cy, dotR + dp(1.2f), outlinePaint)
                canvas.drawCircle(cx, cy, dotR, fillPaint)
                outlinePaint.style = Paint.Style.STROKE
            }
            CrosshairStyle.RING -> {
                canvas.drawCircle(cx, cy, ringR, outlinePaint)
                canvas.drawCircle(cx, cy, ringR, strokePaint)
                canvas.drawCircle(cx, cy, dp(1.8f) * s, fillPaint)
            }
            CrosshairStyle.PRECISION -> {
                // T-shaped headshot-friendly open top reticle (unobstructed view of enemy head)
                val segs = listOf(
                    floatArrayOf(cx - gap - arm, cy, cx - gap, cy),
                    floatArrayOf(cx + gap, cy, cx + gap + arm, cy),
                    floatArrayOf(cx, cy + gap, cx, cy + gap + arm)
                )
                for (seg in segs) {
                    canvas.drawLine(seg[0], seg[1], seg[2], seg[3], outlinePaint)
                    canvas.drawLine(seg[0], seg[1], seg[2], seg[3], strokePaint)
                }
                canvas.drawCircle(cx, cy, dp(1.9f) * s, fillPaint)
            }
            CrosshairStyle.CROSS -> {
                val segments = listOf(
                    floatArrayOf(cx - gap - arm, cy, cx - gap, cy),
                    floatArrayOf(cx + gap, cy, cx + gap + arm, cy),
                    floatArrayOf(cx, cy - gap - arm, cx, cy - gap),
                    floatArrayOf(cx, cy + gap, cx, cy + gap + arm)
                )
                for (seg in segments) {
                    canvas.drawLine(seg[0], seg[1], seg[2], seg[3], outlinePaint)
                    canvas.drawLine(seg[0], seg[1], seg[2], seg[3], strokePaint)
                }
                canvas.drawCircle(cx, cy, dp(1.4f) * s, fillPaint)
            }
        }
    }

    private fun withAlpha(color: Int, percent: Int): Int {
        val a = ((percent.coerceIn(0, 100) / 100f) * 255f).toInt().coerceIn(0, 255)
        return (color and 0x00FFFFFF) or (a shl 24)
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}
