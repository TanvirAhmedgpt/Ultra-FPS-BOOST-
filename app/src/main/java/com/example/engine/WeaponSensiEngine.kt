package com.example.engine

import com.example.model.DeviceProfile
import com.example.model.FreeFireHeadshotPlan
import com.example.model.HeadshotFeel
import com.example.model.SensiPreset
import com.example.model.WeaponClass

/**
 * Computes device-calibrated Free Fire OB49–OB50+ sensitivity values on the official 0–200 scale,
 * optimal fire-button size, and crisp anti-shake micro-DPI targets for 1-Tap SG/DE, SMG Drag,
 * AR Scope, and Double AWM / Quick-Switch Sniper playstyles.
 *
 * Includes the [HeadshotFeel] fine-tuner (STEADY / PRO / SNAP) so players can instantly dial out
 * over-flicks (aim flies above head) or chest-locks (aim stops on chest).
 */
object WeaponSensiEngine {

    fun calculate(
        profile: DeviceProfile,
        weaponClass: WeaponClass,
        feel: HeadshotFeel = HeadshotFeel.PRO
    ): FreeFireHeadshotPlan {
        return calculate(
            totalRamMb = profile.totalRamMb,
            maxRefreshHz = profile.maxSupportedRefreshRateHz,
            weaponClass = weaponClass,
            feel = feel
        )
    }

    fun calculate(
        totalRamMb: Long,
        maxRefreshHz: Float,
        weaponClass: WeaponClass,
        feel: HeadshotFeel = HeadshotFeel.PRO
    ): FreeFireHeadshotPlan {
        // Gentle hardware dampening keeps v2.1.0-style crisp 1-tap snap even on 90/120Hz phones
        // while avoiding overshoot above the enemy's head.
        val hardwareDampening = when {
            totalRamMb >= 10_000L && maxRefreshHz >= 115f -> -6
            totalRamMb >= 7_000L && maxRefreshHz >= 88f -> -4
            totalRamMb >= 4_500L -> -2
            else -> 0
        }
        val d = feel.sliderDelta
        val b = feel.boostDeltaPct

        return when (weaponClass) {
            WeaponClass.ONE_TAP -> FreeFireHeadshotPlan(
                weaponClass = weaponClass,
                general = (195 + hardwareDampening + d).coerceIn(178, 200),
                redDot = (186 + hardwareDampening + d).coerceIn(168, 198),
                scope2x = (164 + hardwareDampening + d).coerceIn(146, 178),
                scope4x = (152 + hardwareDampening + d).coerceIn(136, 168),
                sniperScope = (98 + d / 2).coerceIn(88, 112),
                freeLook = (138 + d / 2).coerceIn(120, 154),
                fireButtonSizePct = if (maxRefreshHz >= 90f) 42 else 45,
                recommendedPreset = if (feel == HeadshotFeel.STEADY) SensiPreset.BALANCED else SensiPreset.FAST_DRAG,
                recommendedBoostPct = ((if (totalRamMb >= 8_000L) 7 else 8) + b).coerceIn(4, 14),
                quickTipEn = "Chest start • Short J-drag • ${feel.shortCode} (${if (d >= 0) "+$d" else "$d"})",
                quickTipBn = "বুক থেকে হালকা J-ড্র্যাগ • Fire ৪২–৪৫% • ${feel.labelBn}",
                dragTechniqueEn = "OB50 0–200 • Start crosshair near chest/neck, then flick fast upward (or tight J-curve) from a low Fire Button (42–45%). Aim over head? Pick STEADY. Sticks on chest? Pick SNAP.",
                dragTechniqueBn = "০–২০০ স্কেল • এইম বুক/ঘাড়ে রেখে নিচের Fire Button (৪২–৪৫%) থেকে দ্রুত হালকা J-ড্র্যাগ করুন। মাথার উপর দিয়ে গেলে STEADY, বুকে আটকে গেলে SNAP দিন।"
            )

            WeaponClass.SMG_DRAG -> FreeFireHeadshotPlan(
                weaponClass = weaponClass,
                general = (188 + hardwareDampening + d).coerceIn(172, 198),
                redDot = (178 + hardwareDampening + d).coerceIn(162, 190),
                scope2x = (162 + hardwareDampening + d).coerceIn(146, 174),
                scope4x = (150 + hardwareDampening + d).coerceIn(136, 164),
                sniperScope = (96 + d / 2).coerceIn(86, 108),
                freeLook = (132 + d / 2).coerceIn(118, 148),
                fireButtonSizePct = 46,
                recommendedPreset = if (feel == HeadshotFeel.SNAP) SensiPreset.FAST_DRAG else SensiPreset.BALANCED,
                recommendedBoostPct = ((if (totalRamMb >= 8_000L) 5 else 6) + b).coerceIn(3, 12),
                quickTipEn = "Smooth steady drag • Anti-shake • ${feel.shortCode}",
                quickTipBn = "স্মুথ ড্র্যাগ ধরে রাখুন • অ্যান্টি-শেক • ${feel.labelBn}",
                dragTechniqueEn = "OB50 0–200 • Keep reticle at upper chest while strafing, then pull steadily upward matching enemy movement. Moderate DPI prevents SMG spray shake.",
                dragTechniqueBn = "০–২০০ স্কেল • শত্রুর নড়াচড়ার সাথে তাল মিলিয়ে বুক থেকে স্মুথভাবে উপরে ড্র্যাগ ধরে রাখুন। এতে MP40/UMP স্প্রে কাঁপে না।"
            )

            WeaponClass.AR_PRECISION -> FreeFireHeadshotPlan(
                weaponClass = weaponClass,
                general = (180 + hardwareDampening + d).coerceIn(166, 192),
                redDot = (170 + hardwareDampening + d).coerceIn(156, 184),
                scope2x = (160 + hardwareDampening + d).coerceIn(146, 172),
                scope4x = (152 + hardwareDampening + d).coerceIn(138, 164),
                sniperScope = (94 + d / 2).coerceIn(84, 106),
                freeLook = (124 + d / 2).coerceIn(112, 138),
                fireButtonSizePct = 48,
                recommendedPreset = SensiPreset.BALANCED,
                recommendedBoostPct = (4 + b).coerceIn(2, 10),
                quickTipEn = "2–3 shot bursts • Steady 2x/4x • ${feel.shortCode}",
                quickTipBn = "২–৩ গুলি বার্স্ট • স্থির 2x/4x • ${feel.labelBn}",
                dragTechniqueEn = "OB50 0–200 • Fire controlled 2–3 round bursts with subtle upward pull on mid/long range targets. Balanced 2x/4x prevents scope bounce.",
                dragTechniqueBn = "০–২০০ স্কেল • মিড/লং রেঞ্জে ২–৩ গুলি বার্স্ট করে হালকা উপরে টানুন। ব্যালেন্সড 2x/4x স্কোপকে স্থির রাখে।"
            )

            WeaponClass.AWM_SNIPER -> FreeFireHeadshotPlan(
                weaponClass = weaponClass,
                general = (176 + hardwareDampening + d).coerceIn(162, 188),
                redDot = (166 + hardwareDampening + d).coerceIn(150, 178),
                scope2x = (150 + hardwareDampening + d).coerceIn(136, 162),
                scope4x = (138 + hardwareDampening + d).coerceIn(124, 150),
                sniperScope = (100 + (hardwareDampening / 2) + (d / 2)).coerceIn(90, 110),
                freeLook = (120 + d / 2).coerceIn(108, 134),
                fireButtonSizePct = 48,
                recommendedPreset = SensiPreset.BALANCED,
                recommendedBoostPct = (4 + b).coerceIn(2, 9),
                quickTipEn = "Fire → Quick-Switch → Fire • Steady FPS • ${feel.shortCode}",
                quickTipBn = "ফায়ার → কুইক সুইচ → ফায়ার • স্থির FPS • ${feel.labelBn}",
                dragTechniqueEn = "Double AWM Fast Reload (0–200) • Turn ON 'Quick Weapon Switch' + set AWM Sniping to 'Normal'. Sequence: Fire A → Tap Quick-Switch → Fire B. Keep FPS steady for crisp switch timing.",
                dragTechniqueBn = "ডাবল AWM ফাস্ট সুইচ (০–২০০) • সেটিংসে 'Quick Weapon Switch' ON ও AWM Sniping 'Normal' রাখুন। নিয়ম: ফায়ার A → কুইক সুইচ → ফায়ার B। স্থির হাই FPS রাখলে সুইচ সবচেয়ে দ্রুত হয়!"
            )
        }
    }
}
