package com.example.service

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View
import com.example.model.WeaponClass

/**
 * Draggable + Lockable Custom HUD Fire-Button Sweet-Spot & Weapon-Matched Swipe-Path overlay.
 * - UNLOCKED: Drag directly onto Free Fire's Fire Button, resize via BTN -/+ on HUD, then tap LOCK.
 * - LOCKED: Window receives FLAG_NOT_TOUCHABLE so 100% of touches pass straight through to Free Fire.
 */
class FloatingFireZoneGuideView(
    context: Context,
    private var fireScalePct: Int = 44,
    private var isLocked: Boolean = false,
    private var weaponClass: WeaponClass = WeaponClass.ONE_TAP
) : View(context) {

    private val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xAA0D1118.toInt()
        style = Paint.Style.FILL
    }

    private val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x55FFFFFF
        strokeWidth = dp(1.1f)
        style = Paint.Style.STROKE
    }

    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xDD00E5FF.toInt()
        strokeWidth = dp(1.8f)
        style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(dp(5f), dp(3.5f)), 0f)
    }

    private val innerGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x1E00E5FF
        style = Paint.Style.FILL
    }

    private val lanePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xCC00E676.toInt()
        strokeWidth = dp(1.6f)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        pathEffect = DashPathEffect(floatArrayOf(dp(5f), dp(3.5f)), 0f)
    }

    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xEE00E676.toInt()
        strokeWidth = dp(1.9f)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xF5F4F7FC.toInt()
        textSize = dp(8.8f)
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
    }

    private val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xEEFFB300.toInt()
        style = Paint.Style.FILL
    }

    private val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF0A0D12.toInt()
        textSize = dp(7.8f)
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }

    private val arrowPath = Path()
    private val dragPath = Path()
    private val rectF = RectF()

    init {
        applyVisualState()
    }

    fun updateState(
        newFireScalePct: Int,
        newLocked: Boolean,
        newWeaponClass: WeaponClass = weaponClass
    ) {
        val clamped = newFireScalePct.coerceIn(35, 65)
        if (fireScalePct == clamped && isLocked == newLocked && weaponClass == newWeaponClass) return
        fireScalePct = clamped
        isLocked = newLocked
        weaponClass = newWeaponClass
        applyVisualState()
        invalidate()
    }

    private fun applyVisualState() {
        val accent = when (weaponClass) {
            WeaponClass.ALL_ROUND -> 0x00E676
            WeaponClass.ONE_TAP -> 0x00E5FF
            WeaponClass.SMG_DRAG -> 0x00E676
            WeaponClass.AR_PRECISION -> 0xA88BFF
            WeaponClass.AWM_SNIPER -> 0xFFB300
        }
        ringPaint.color = ((if (isLocked) 0x77 else 0xDD) shl 24) or accent
        innerGlowPaint.color = ((if (isLocked) 0x0D else 0x22) shl 24) or accent
        lanePaint.color = ((if (isLocked) 0x6A else 0xCC) shl 24) or accent
        arrowPaint.color = ((if (isLocked) 0x7A else 0xEE) shl 24) or accent
        labelPaint.color = if (isLocked) 0xAAFFFFFF.toInt() else 0xF5F4F7FC.toInt()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width * 0.50f
        val radius = dp((fireScalePct * 0.58f).coerceIn(18f, 38f))
        val circleCy = (height - radius - dp(12f)).coerceAtLeast(dp(56f))

        if (!isLocked) {
            rectF.set(dp(2f), dp(2f), width - dp(2f), height - dp(2f))
            canvas.drawRoundRect(rectF, dp(16f), dp(16f), cardBgPaint)
            canvas.drawRoundRect(rectF, dp(16f), dp(16f), cardBorderPaint)

            rectF.set(dp(10f), dp(6f), width - dp(10f), dp(22f))
            canvas.drawRoundRect(rectF, dp(99f), dp(99f), badgePaint)
            canvas.drawText("DRAG TO FIRE BTN", cx, dp(16.8f), badgeTextPaint)
        } else {
            canvas.drawText("${weaponClass.shortCode} • ${fireScalePct}%", cx, dp(13f), labelPaint)
        }

        // Weapon-matched drag path directly above the Fire Button center
        val baseTop = if (isLocked) dp(24f) else dp(34f)
        val laneBottom = circleCy - radius - dp(4f)
        val laneHeight = (laneBottom - baseTop).coerceAtLeast(0f)
        val topTarget = when (weaponClass) {
            WeaponClass.ALL_ROUND -> laneBottom - laneHeight * 0.78f
            WeaponClass.ONE_TAP -> laneBottom - laneHeight * 0.85f
            WeaponClass.SMG_DRAG -> baseTop
            WeaponClass.AR_PRECISION -> laneBottom - laneHeight * 0.55f
            WeaponClass.AWM_SNIPER -> laneBottom - laneHeight * 0.35f
        }

        if (laneBottom > topTarget + dp(10f)) {
            dragPath.reset()
            when (weaponClass) {
                WeaponClass.ONE_TAP -> {
                    // Subtle right-to-up J-flick curve matching Free Fire 1-tap muscle memory
                    dragPath.moveTo(cx + dp(10f), circleCy - radius * 0.35f)
                    dragPath.quadTo(cx + dp(12f), laneBottom - dp(4f), cx, topTarget)
                }
                WeaponClass.ALL_ROUND -> {
                    // Smooth slight-curve universal upward drag for both SG flicks & SMG/AR pulls
                    dragPath.moveTo(cx + dp(4f), laneBottom)
                    dragPath.quadTo(cx + dp(5f), laneBottom - laneHeight * 0.35f, cx, topTarget)
                }
                WeaponClass.SMG_DRAG, WeaponClass.AR_PRECISION -> {
                    dragPath.moveTo(cx, laneBottom)
                    dragPath.lineTo(cx, topTarget)
                }
                WeaponClass.AWM_SNIPER -> {
                    dragPath.moveTo(cx, laneBottom)
                    dragPath.lineTo(cx, topTarget)
                }
            }
            canvas.drawPath(dragPath, lanePaint)

            arrowPath.reset()
            arrowPath.moveTo(cx - dp(5.5f), topTarget + dp(6.5f))
            arrowPath.lineTo(cx, topTarget)
            arrowPath.lineTo(cx + dp(5.5f), topTarget + dp(6.5f))
            canvas.drawPath(arrowPath, arrowPaint)
        }

        // Target Fire Button circle + crosshair center dot
        canvas.drawCircle(cx, circleCy, radius, innerGlowPaint)
        canvas.drawCircle(cx, circleCy, radius, ringPaint)
        canvas.drawCircle(cx, circleCy, dp(2.0f), labelPaint)
        if (!isLocked) {
            val hint = when (weaponClass) {
                WeaponClass.ALL_ROUND -> "ALL ${fireScalePct}%"
                WeaponClass.ONE_TAP -> "J-FLICK ${fireScalePct}%"
                WeaponClass.SMG_DRAG -> "DRAG ${fireScalePct}%"
                WeaponClass.AR_PRECISION -> "BURST ${fireScalePct}%"
                WeaponClass.AWM_SNIPER -> "SWITCH ${fireScalePct}%"
            }
            canvas.drawText(hint, cx, circleCy + dp(13f), labelPaint)
        }
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}
