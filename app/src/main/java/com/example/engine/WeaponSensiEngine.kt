package com.example.engine

import com.example.model.DeviceProfile
import com.example.model.FreeFireHeadshotPlan
import com.example.model.SensiPreset
import com.example.model.WeaponClass

/**
 * Computes device-calibrated Free Fire headshot slider values, optimal fire-button size,
 * and anti-shake micro-DPI targets per weapon class (1-Tap SG/DE, SMG Drag, AR Scope).
 */
object WeaponSensiEngine {

    fun calculate(profile: DeviceProfile, weaponClass: WeaponClass): FreeFireHeadshotPlan {
        return calculate(
            totalRamMb = profile.totalRamMb,
            maxRefreshHz = profile.maxSupportedRefreshRateHz,
            weaponClass = weaponClass
        )
    }

    fun calculate(
        totalRamMb: Long,
        maxRefreshHz: Float,
        weaponClass: WeaponClass
    ): FreeFireHeadshotPlan {
        // Higher RAM / higher Hz phones already have faster touch sampling and less input lag,
        // so sliders tighten slightly to prevent overshooting above the enemy's head.
        val hardwareDampening = when {
            totalRamMb >= 10_000L && maxRefreshHz >= 115f -> -6
            totalRamMb >= 7_000L && maxRefreshHz >= 88f -> -3
            totalRamMb >= 4_500L -> -1
            else -> 0
        }

        return when (weaponClass) {
            WeaponClass.ONE_TAP -> FreeFireHeadshotPlan(
                weaponClass = weaponClass,
                general = (100 + hardwareDampening).coerceIn(90, 100),
                redDot = (98 + hardwareDampening).coerceIn(88, 100),
                scope2x = (88 + hardwareDampening).coerceIn(76, 95),
                scope4x = (80 + hardwareDampening).coerceIn(68, 90),
                sniperScope = 62,
                freeLook = 72,
                fireButtonSizePct = if (maxRefreshHz >= 90f) 42 else 44,
                recommendedPreset = SensiPreset.FAST_DRAG,
                recommendedBoostPct = if (totalRamMb >= 8_000L) 7 else 9,
                dragTechniqueEn = "Start aim at chest/neck • Quick straight or slight J-drag up from low Fire Button (42–44%), then release.",
                dragTechniqueBn = "এইম শত্রুর বুক/ঘাড়ে রেখে নিচে থাকা Fire Button (৪২–৪৪%) থেকে দ্রুত সোজা বা হালকা J-ড্র্যাগ উপরে টানুন।"
            )

            WeaponClass.SMG_DRAG -> FreeFireHeadshotPlan(
                weaponClass = weaponClass,
                general = (98 + hardwareDampening).coerceIn(88, 100),
                redDot = (94 + hardwareDampening).coerceIn(84, 98),
                scope2x = (85 + hardwareDampening).coerceIn(74, 92),
                scope4x = (76 + hardwareDampening).coerceIn(66, 86),
                sniperScope = 58,
                freeLook = 68,
                fireButtonSizePct = 46,
                recommendedPreset = SensiPreset.BALANCED,
                recommendedBoostPct = if (totalRamMb >= 8_000L) 4 else 6,
                dragTechniqueEn = "Rest reticle at upper chest • Smooth continuous upward drag matching target movement without shaking screen.",
                dragTechniqueBn = "রেটিকেল বুক বরাবর রেখে শত্রুর নড়াচড়া অনুযায়ী স্মুথভাবে উপরে ড্র্যাগ ধরে রাখুন (+৪–৬% অ্যান্টি-শেক)।"
            )

            WeaponClass.AR_PRECISION -> FreeFireHeadshotPlan(
                weaponClass = weaponClass,
                general = (94 + hardwareDampening).coerceIn(84, 98),
                redDot = (90 + hardwareDampening).coerceIn(80, 95),
                scope2x = (84 + hardwareDampening).coerceIn(74, 90),
                scope4x = (78 + hardwareDampening).coerceIn(68, 86),
                sniperScope = 55,
                freeLook = 65,
                fireButtonSizePct = 48,
                recommendedPreset = SensiPreset.BALANCED,
                recommendedBoostPct = 4,
                dragTechniqueEn = "Tap 2–3 burst shots or micro-drag upward at mid-range; lower 2x/4x prevents scope bounce.",
                dragTechniqueBn = "মিড-রেঞ্জে ২–৩ গুলি বার্স্ট বা হালকা উপরে ড্র্যাগ দিন; ব্যালেন্সড 2x/4x স্কোপ কাঁপতে দেবে না।"
            )
        }
    }
}
