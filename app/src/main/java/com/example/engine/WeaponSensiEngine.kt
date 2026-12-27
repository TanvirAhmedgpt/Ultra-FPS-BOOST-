package com.example.engine

import com.example.model.DeviceProfile
import com.example.model.FreeFireHeadshotPlan
import com.example.model.SensiPreset
import com.example.model.WeaponClass

/**
 * Computes device-calibrated Free Fire OB46–OB50+ sensitivity values on the official 0–200 scale,
 * optimal fire-button size, and anti-shake micro-DPI targets for 1-Tap SG/DE, SMG Drag,
 * AR Scope, and Double AWM / Quick-Switch Sniper playstyles.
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
        // Higher RAM & 90/120Hz displays register touch faster, so tighten slightly on 0–200 scale
        // to avoid overshooting above the enemy's head.
        val hardwareDampening = when {
            totalRamMb >= 10_000L && maxRefreshHz >= 115f -> -10
            totalRamMb >= 7_000L && maxRefreshHz >= 88f -> -6
            totalRamMb >= 4_500L -> -3
            else -> 0
        }

        return when (weaponClass) {
            WeaponClass.ONE_TAP -> FreeFireHeadshotPlan(
                weaponClass = weaponClass,
                general = (192 + hardwareDampening).coerceIn(176, 198),
                redDot = (182 + hardwareDampening).coerceIn(168, 190),
                scope2x = (158 + hardwareDampening).coerceIn(144, 168),
                scope4x = (146 + hardwareDampening).coerceIn(132, 156),
                sniperScope = 96,
                freeLook = 132,
                fireButtonSizePct = if (maxRefreshHz >= 90f) 42 else 45,
                recommendedPreset = SensiPreset.FAST_DRAG,
                recommendedBoostPct = if (totalRamMb >= 8_000L) 7 else 9,
                quickTipEn = "Chest start • Short J-drag up • Fire 42–45%",
                quickTipBn = "বুক থেকে হালকা J-ড্র্যাগ • Fire ৪২–৪৫%",
                dragTechniqueEn = "0–200 Scale • Start reticle near chest/neck, then flick quickly upward (or gentle J-curve) from a low Fire Button (42–45%). Release cleanly after 1 shot.",
                dragTechniqueBn = "০–২০০ স্কেল • এইম শত্রুর বুক/ঘাড়ে রেখে নিচের দিকের Fire Button (৪২–৪৫%) থেকে দ্রুত সোজা বা হালকা J-ড্র্যাগ করে ছেড়ে দিন।"
            )

            WeaponClass.SMG_DRAG -> FreeFireHeadshotPlan(
                weaponClass = weaponClass,
                general = (185 + hardwareDampening).coerceIn(172, 192),
                redDot = (175 + hardwareDampening).coerceIn(162, 184),
                scope2x = (160 + hardwareDampening).coerceIn(148, 168),
                scope4x = (148 + hardwareDampening).coerceIn(136, 158),
                sniperScope = 94,
                freeLook = 126,
                fireButtonSizePct = 46,
                recommendedPreset = SensiPreset.BALANCED,
                recommendedBoostPct = if (totalRamMb >= 8_000L) 4 else 6,
                quickTipEn = "Smooth steady drag • Anti-shake +4–6%",
                quickTipBn = "স্মুথ ড্র্যাগ ধরে রাখুন • অ্যান্টি-শেক +৪–৬%",
                dragTechniqueEn = "0–200 Scale • Keep crosshair at upper chest while moving, then drag steadily upward matching enemy strafe speed. Moderate boost avoids spray shake.",
                dragTechniqueBn = "০–২০০ স্কেল • শত্রুর নড়াচড়ার সাথে তাল মিলিয়ে বুক থেকে স্মুথভাবে উপরে ড্র্যাগ ধরে রাখুন। হালকা DPI (+৪–৬%) স্প্রে কাঁপতে দেয় না।"
            )

            WeaponClass.AR_PRECISION -> FreeFireHeadshotPlan(
                weaponClass = weaponClass,
                general = (178 + hardwareDampening).coerceIn(164, 186),
                redDot = (168 + hardwareDampening).coerceIn(156, 178),
                scope2x = (158 + hardwareDampening).coerceIn(146, 166),
                scope4x = (150 + hardwareDampening).coerceIn(138, 160),
                sniperScope = 92,
                freeLook = 120,
                fireButtonSizePct = 48,
                recommendedPreset = SensiPreset.BALANCED,
                recommendedBoostPct = 4,
                quickTipEn = "2–3 shot bursts • Steady 2x/4x lock",
                quickTipBn = "২–৩ গুলি বার্স্ট • স্থির 2x/4x কন্ট্রোল",
                dragTechniqueEn = "0–200 Scale • Fire controlled 2–3 round bursts with subtle upward pull on mid/long range targets. Balanced 2x/4x prevents scope bounce.",
                dragTechniqueBn = "০–২০০ স্কেল • মিড/লং রেঞ্জে ২–৩ গুলি বার্স্ট করে হালকা উপরে টানুন। ব্যালেন্সড 2x/4x স্কোপকে স্থির রাখে।"
            )

            WeaponClass.AWM_SNIPER -> FreeFireHeadshotPlan(
                weaponClass = weaponClass,
                general = (172 + hardwareDampening).coerceIn(158, 180),
                redDot = (162 + hardwareDampening).coerceIn(148, 172),
                scope2x = (146 + hardwareDampening).coerceIn(134, 156),
                scope4x = (134 + hardwareDampening).coerceIn(122, 144),
                sniperScope = (98 + (hardwareDampening / 2)).coerceIn(88, 102),
                freeLook = 115,
                fireButtonSizePct = 48,
                recommendedPreset = SensiPreset.BALANCED,
                recommendedBoostPct = 2,
                quickTipEn = "Fire → Quick-Switch → Fire • Keep steady FPS",
                quickTipBn = "ফায়ার → কুইক সুইচ → ফায়ার • স্থির FPS রাখুন",
                dragTechniqueEn = "Double AWM Fast Reload (0–200 Scale) • Turn ON 'Quick Weapon Switch' + set AWM Sniping to 'Normal'. Sequence: Fire A → Tap Quick-Switch → Fire B. Keep FPS steady (NOT dropped) for crisp switch timing & low touch lag.",
                dragTechniqueBn = "ডাবল AWM ফাস্ট সুইচ (০–২০০ স্কেল) • সেটিংসে 'Quick Weapon Switch' ON ও AWM Sniping 'Normal' রাখুন। নিয়ম: ফায়ার A → কুইক সুইচ → ফায়ার B। ফ্রেম ড্রপ নয়, বরং স্থির 60/90/120 FPS রাখলে সুইচ টাইমিং সবচেয়ে দ্রুত হয়!"
            )
        }
    }
}
