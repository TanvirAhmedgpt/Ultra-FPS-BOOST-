package com.example.service

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import com.example.model.CrosshairColor
import com.example.model.CrosshairStyle
import com.example.model.WeaponClass

/**
 * Purely visual, non-touchable center-screen reference reticle & weapon-matched drag-aim rail.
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
    private var alphaPercent: Int = 90,
    private var weaponClass: WeaponClass = WeaponClass.ONE_TAP
) : View(context) {

    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = withAlpha(colorSpec.argb.toInt(), alphaPercent)
        strokeWidth = dp(1.6f)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = withAlpha(0xFF000000.toInt(), (alphaPercent * 0.78f).toInt())
        strokeWidth = dp(3.0f)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = withAlpha(colorSpec.argb.toInt(), alphaPercent)
        style = Paint.Style.FILL
    }

    private val guideLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = withAlpha(colorSpec.argb.toInt(), (alphaPercent * 0.52f).toInt())
        strokeWidth = dp(1.25f)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        pathEffect = DashPathEffect(floatArrayOf(dp(4f), dp(4f)), 0f)
    }

    private val guideTickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = withAlpha(colorSpec.argb.toInt(), (alphaPercent * 0.72f).toInt())
        strokeWidth = dp(1.35f)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val headBracketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = withAlpha(colorSpec.argb.toInt(), (alphaPercent * 0.45f).toInt())
        strokeWidth = dp(1.1f)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val headLockRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = withAlpha(0xFF00E676.toInt(), (alphaPercent * 0.75f).toInt())
        strokeWidth = dp(1.2f)
        style = Paint.Style.STROKE
    }

    private val chevronPath = Path()
    private val jHookPath = Path()

    fun updateConfig(
        newStyle: CrosshairStyle,
        newColor: CrosshairColor,
        newDragGuideEnabled: Boolean,
        newDragGuideHeightDp: Int,
        newHeadMarkerEnabled: Boolean,
        newScalePercent: Int,
        newAlphaPercent: Int,
        newWeaponClass: WeaponClass = weaponClass
    ) {
        if (style == newStyle &&
            colorSpec == newColor &&
            dragGuideEnabled == newDragGuideEnabled &&
            dragGuideHeightDp == newDragGuideHeightDp &&
            headMarkerEnabled == newHeadMarkerEnabled &&
            scalePercent == newScalePercent &&
            alphaPercent == newAlphaPercent &&
            weaponClass == newWeaponClass
        ) return

        style = newStyle
        colorSpec = newColor
        dragGuideEnabled = newDragGuideEnabled
        dragGuideHeightDp = newDragGuideHeightDp
        headMarkerEnabled = newHeadMarkerEnabled
        scalePercent = newScalePercent.coerceIn(70, 150)
        alphaPercent = newAlphaPercent.coerceIn(35, 100)
        weaponClass = newWeaponClass

        val base = newColor.argb.toInt()
        strokePaint.color = withAlpha(base, alphaPercent)
        outlinePaint.color = withAlpha(0xFF000000.toInt(), (alphaPercent * 0.78f).toInt())
        fillPaint.color = withAlpha(base, alphaPercent)
        guideLinePaint.color = withAlpha(base, (alphaPercent * 0.52f).toInt())
        guideTickPaint.color = withAlpha(base, (alphaPercent * 0.72f).toInt())
        headBracketPaint.color = withAlpha(base, (alphaPercent * 0.45f).toInt())
        headLockRingPaint.color = withAlpha(0xFF00E676.toInt(), (alphaPercent * 0.75f).toInt())
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = if (dragGuideEnabled) dp(28f) else height / 2f
        val s = scalePercent / 100f
        val gap = dp(3.8f) * s
        val arm = dp(8.5f) * s
        val ringR = dp(7.6f) * s
        val dotR = dp(2.1f) * s

        // Weapon-matched Head-Zone elevation ring (kept super subtle so enemy heads stay unobstructed)
        if (headMarkerEnabled) {
            val headOffset = when (weaponClass) {
                WeaponClass.ALL_ROUND -> dp(13.8f) * s
                WeaponClass.ONE_TAP -> dp(14.5f) * s
                WeaponClass.SMG_DRAG -> dp(13.5f) * s
                WeaponClass.AR_PRECISION -> dp(12f) * s
                WeaponClass.AWM_SNIPER -> dp(0f) // Sniper shoots straight center — no elevated ring!
            }
            if (headOffset > 0f) {
                val headY = (cy - headOffset).coerceAtLeast(dp(6f))
                val headR = dp(3.8f) * s
                canvas.drawCircle(cx, headY, headR, headLockRingPaint)
                canvas.drawCircle(cx, headY, dp(1.0f) * s, fillPaint)
                canvas.drawLine(cx, headY + headR + dp(1.5f), cx, cy - dp(4.5f) * s, headBracketPaint)
            }
        }

        // Weapon-matched tactical drag rail
        if (dragGuideEnabled && weaponClass != WeaponClass.AWM_SNIPER) {
            val effectiveHeightDp = when (weaponClass) {
                WeaponClass.ALL_ROUND -> (dragGuideHeightDp * 0.85f).coerceIn(48f, 108f)
                WeaponClass.ONE_TAP -> (dragGuideHeightDp * 0.78f).coerceIn(44f, 96f)
                WeaponClass.SMG_DRAG -> dragGuideHeightDp.toFloat().coerceIn(56f, 128f)
                WeaponClass.AR_PRECISION -> (dragGuideHeightDp * 0.56f).coerceIn(36f, 72f)
                WeaponClass.AWM_SNIPER -> 0f
            }
            val railStartY = cy + dp(12f) * s
            val railEndY = (railStartY + dp(effectiveHeightDp)).coerceAtMost(height - dp(6f))

            // Clean open side framing wings
            val wingGap = dp(17f) * s
            val wingLen = dp(7.5f) * s
            canvas.drawLine(cx - wingGap - wingLen, cy, cx - wingGap, cy, headBracketPaint)
            canvas.drawLine(cx + wingGap, cy, cx + wingGap + wingLen, cy, headBracketPaint)

            if (weaponClass == WeaponClass.ONE_TAP) {
                // Crisp subtle J-hook curve hint at bottom of rail for 1-tap flicks
                jHookPath.reset()
                jHookPath.moveTo(cx + dp(7f) * s, railEndY - dp(3f))
                jHookPath.quadTo(cx + dp(3f) * s, railEndY + dp(4f), cx, railEndY - dp(6f))
                jHookPath.lineTo(cx, railStartY)
                canvas.drawPath(jHookPath, guideLinePaint)
            } else {
                canvas.drawLine(cx, railStartY, cx, railEndY, guideLinePaint)
            }

            // Upward chevron direction ticks
            val step = if (weaponClass == WeaponClass.SMG_DRAG) dp(22f) else dp(28f)
            var y = railEndY - dp(10f)
            while (y > railStartY + dp(6f)) {
                val cw = dp(4.5f) * s
                val ch = dp(3.6f) * s
                chevronPath.reset()
                chevronPath.moveTo(cx - cw, y + ch)
                chevronPath.lineTo(cx, y)
                chevronPath.lineTo(cx + cw, y + ch)
                canvas.drawPath(chevronPath, guideTickPaint)
                y -= step
            }

            canvas.drawCircle(cx, railEndY, dp(1.8f) * s, guideTickPaint)
        }

        // Main center reticle (clean carbon-sharp precision strokes)
        when (style) {
            CrosshairStyle.DOT -> {
                outlinePaint.style = Paint.Style.FILL
                canvas.drawCircle(cx, cy, dotR + dp(1.0f), outlinePaint)
                canvas.drawCircle(cx, cy, dotR, fillPaint)
                outlinePaint.style = Paint.Style.STROKE
            }
            CrosshairStyle.RING -> {
                canvas.drawCircle(cx, cy, ringR, outlinePaint)
                canvas.drawCircle(cx, cy, ringR, strokePaint)
                canvas.drawCircle(cx, cy, dp(1.5f) * s, fillPaint)
            }
            CrosshairStyle.PRECISION -> {
                // Open-top T-reticle (leaves enemy head fully visible)
                val segs = listOf(
                    floatArrayOf(cx - gap - arm, cy, cx - gap, cy),
                    floatArrayOf(cx + gap, cy, cx + gap + arm, cy),
                    floatArrayOf(cx, cy + gap, cx, cy + gap + arm)
                )
                for (seg in segs) {
                    canvas.drawLine(seg[0], seg[1], seg[2], seg[3], outlinePaint)
                    canvas.drawLine(seg[0], seg[1], seg[2], seg[3], strokePaint)
                }
                canvas.drawCircle(cx, cy, dp(1.6f) * s, fillPaint)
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
                canvas.drawCircle(cx, cy, dp(1.25f) * s, fillPaint)
            }
        }
    }

    private fun withAlpha(color: Int, percent: Int): Int {
        val a = ((percent.coerceIn(0, 100) / 100f) * 255f).toInt().coerceIn(0, 255)
        return (color and 0x00FFFFFF) or (a shl 24)
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}
