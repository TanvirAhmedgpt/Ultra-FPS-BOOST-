package com.example.engine

import com.example.model.DeviceProfile
import com.example.model.FreeFireHeadshotPlan
import com.example.model.HeadshotFeel
import com.example.model.SensiPreset
import com.example.model.WeaponClass

/**
 * Computes device-calibrated Free Fire OB49–OB50+ sensitivity values on the official 0–200 scale,
 * optimal fire-button size, and safe micro-DPI targets for 1-Tap SG/DE, SMG Drag,
 * AR Scope, and Double AWM / Quick-Switch Sniper playstyles.
 *
 * IMPORTANT: Free Fire sensitivity sliders MUST be set manually inside
 * Free Fire → Settings → Sensitivity. Non-root apps cannot (and should not)
 * tamper with game files directly.
 *
 * High DPI alone does NOT land headshots — excessive DPI causes overshoot and shake.
 * This engine dampens targets for high-Hz / wide-dp displays and exposes the
 * [HeadshotFeel] miss-fixer (STEADY / PRO / SNAP).
 */
object WeaponSensiEngine {

    fun calculate(
        profile: DeviceProfile,
        weaponClass: WeaponClass,
        feel: HeadshotFeel = HeadshotFeel.PRO,
        smallestWidthDp: Int = 411
    ): FreeFireHeadshotPlan {
        return calculate(
            totalRamMb = profile.totalRamMb,
            maxRefreshHz = profile.maxSupportedRefreshRateHz,
            weaponClass = weaponClass,
            feel = feel,
            smallestWidthDp = smallestWidthDp
        )
    }

    fun calculate(
        totalRamMb: Long,
        maxRefreshHz: Float,
        weaponClass: WeaponClass,
        feel: HeadshotFeel = HeadshotFeel.PRO
    ): FreeFireHeadshotPlan = calculate(
        totalRamMb = totalRamMb,
        maxRefreshHz = maxRefreshHz,
        weaponClass = weaponClass,
        feel = feel,
        smallestWidthDp = 411
    )

    fun calculate(
        totalRamMb: Long,
        maxRefreshHz: Float,
        weaponClass: WeaponClass,
        feel: HeadshotFeel,
        smallestWidthDp: Int
    ): FreeFireHeadshotPlan {
        // Hardware + display-width dampening prevents over-flicking on 90/120Hz or already-wide screens.
        val hardwareDampening = when {
            totalRamMb >= 10_000L && maxRefreshHz >= 115f -> -6
            totalRamMb >= 7_000L && maxRefreshHz >= 88f -> -4
            totalRamMb >= 4_500L -> -2
            else -> 0
        }
        val widthBoostAdj = when {
            smallestWidthDp >= 445 -> -2
            smallestWidthDp in 1..365 -> 1
            else -> 0
        }
        val widthSliderAdj = when {
            smallestWidthDp >= 445 -> -3
            smallestWidthDp in 1..365 -> 2
            else -> 0
        }
        val d = feel.sliderDelta
        val b = feel.boostDeltaPct

        return when (weaponClass) {
            WeaponClass.ALL_ROUND -> FreeFireHeadshotPlan(
                weaponClass = weaponClass,
                general = (190 + hardwareDampening + widthSliderAdj + d).coerceIn(170, 200),
                redDot = (180 + hardwareDampening + widthSliderAdj + d).coerceIn(160, 196),
                scope2x = (160 + hardwareDampening + widthSliderAdj + d).coerceIn(144, 176),
                scope4x = (149 + hardwareDampening + widthSliderAdj + d).coerceIn(134, 166),
                sniperScope = (98 + (hardwareDampening / 2) + (d / 2)).coerceIn(88, 110),
                freeLook = (132 + d / 2).coerceIn(116, 150),
                fireButtonSizePct = if (maxRefreshHz >= 90f) 44 else 46,
                recommendedPreset = if (feel == HeadshotFeel.STEADY) SensiPreset.BALANCED else SensiPreset.FAST_DRAG,
                recommendedBoostPct = ((if (totalRamMb >= 8_000L) 5 else 6) + widthBoostAdj + b).coerceIn(2, 12),
                quickTipEn = "1 setup for ALL BR guns • Never switch mid-match!",
                quickTipBn = "১ সেটিংয়েই সব গান • ম্যাচের মধ্যে বদলাতে হবে না!",
                dragTechniqueEn = "Free Fire separates each slider: General handles 1-Tap SG/DE hipfire, Red Dot handles SMG/AR drag, 2x/4x handle mid/long AR bursts, and Sniper Scope handles AWM flicks. Set these ONCE for BR Rank — use 1-TAP/SMG/AR/AWM tabs only for Clash Squad or Custom Rooms.",
                dragTechniqueBn = "ফ্রি ফায়ারে প্রতিটি স্কোপের স্লাইডার আলাদা: General = ১-ট্যাপ SG/DE, Red Dot = SMG/AR ড্র্যাগ, 2x/4x = মিড/লং AR, Sniper Scope = AWM। BR র‍্যাঙ্কের জন্য এই একটি সেটিংই যথেষ্ট—বারবার বদলানোর দরকার নেই!"
            )

            WeaponClass.ONE_TAP -> FreeFireHeadshotPlan(
                weaponClass = weaponClass,
                general = (194 + hardwareDampening + widthSliderAdj + d).coerceIn(174, 200),
                redDot = (184 + hardwareDampening + widthSliderAdj + d).coerceIn(164, 198),
                scope2x = (162 + hardwareDampening + widthSliderAdj + d).coerceIn(144, 178),
                scope4x = (150 + hardwareDampening + widthSliderAdj + d).coerceIn(134, 168),
                sniperScope = (98 + d / 2).coerceIn(88, 112),
                freeLook = (136 + d / 2).coerceIn(118, 154),
                fireButtonSizePct = if (maxRefreshHz >= 90f) 42 else 45,
                recommendedPreset = if (feel == HeadshotFeel.STEADY) SensiPreset.BALANCED else SensiPreset.FAST_DRAG,
                recommendedBoostPct = ((if (totalRamMb >= 8_000L) 6 else 7) + widthBoostAdj + b).coerceIn(2, 13),
                quickTipEn = "Set sliders in Free Fire • Short J-flick • ${feel.shortCode}",
                quickTipBn = "ফ্রি ফায়ার সেটিংসে বসান • হালকা J-ড্র্যাগ • ${feel.labelBn}",
                dragTechniqueEn = "Start reticle near upper chest/neck, then flick a tight J-curve from a low Fire Button (42–45%). High DPI alone causes overshoot — if aim flies OVER head, switch to STEADY; if stuck on CHEST, switch to SNAP.",
                dragTechniqueBn = "বুক/ঘাড়ে এইম রেখে নিচের Fire Button (৪২–৪৫%) থেকে ছোট J-ড্র্যাগ করুন। শুধু DPI বাড়ালেই হেড লাগে না—গুলি মাথার উপর গেলে STEADY, বুকে আটকালে SNAP দিন।"
            )

            WeaponClass.SMG_DRAG -> FreeFireHeadshotPlan(
                weaponClass = weaponClass,
                general = (186 + hardwareDampening + widthSliderAdj + d).coerceIn(168, 198),
                redDot = (176 + hardwareDampening + widthSliderAdj + d).coerceIn(158, 190),
                scope2x = (160 + hardwareDampening + widthSliderAdj + d).coerceIn(144, 174),
                scope4x = (148 + hardwareDampening + widthSliderAdj + d).coerceIn(134, 164),
                sniperScope = (96 + d / 2).coerceIn(86, 108),
                freeLook = (130 + d / 2).coerceIn(116, 148),
                fireButtonSizePct = 46,
                recommendedPreset = if (feel == HeadshotFeel.SNAP) SensiPreset.FAST_DRAG else SensiPreset.BALANCED,
                recommendedBoostPct = ((if (totalRamMb >= 8_000L) 4 else 5) + widthBoostAdj + b).coerceIn(2, 11),
                quickTipEn = "Set sliders in Free Fire • Smooth pull • ${feel.shortCode}",
                quickTipBn = "ফ্রি ফায়ার সেটিংসে বসান • স্মুথ ড্র্যাগ • ${feel.labelBn}",
                dragTechniqueEn = "Keep reticle at upper chest while strafing, then pull steadily straight up matching enemy speed. Moderate DPI keeps MP40/UMP sprays from shaking off the head.",
                dragTechniqueBn = "শত্রুর মুভমেন্টের সাথে মিলিয়ে বুক থেকে স্মুথভাবে সোজা উপরে ড্র্যাগ ধরে রাখুন। মাঝারি DPI দিলে MP40/UMP স্প্রে কাঁপে না।"
            )

            WeaponClass.AR_PRECISION -> FreeFireHeadshotPlan(
                weaponClass = weaponClass,
                general = (178 + hardwareDampening + widthSliderAdj + d).coerceIn(164, 192),
                redDot = (168 + hardwareDampening + widthSliderAdj + d).coerceIn(154, 184),
                scope2x = (158 + hardwareDampening + widthSliderAdj + d).coerceIn(144, 172),
                scope4x = (150 + hardwareDampening + widthSliderAdj + d).coerceIn(136, 164),
                sniperScope = (94 + d / 2).coerceIn(84, 106),
                freeLook = (122 + d / 2).coerceIn(110, 138),
                fireButtonSizePct = 48,
                recommendedPreset = SensiPreset.BALANCED,
                recommendedBoostPct = (3 + widthBoostAdj + b).coerceIn(1, 9),
                quickTipEn = "Set sliders in Free Fire • 2–3 burst • ${feel.shortCode}",
                quickTipBn = "ফ্রি ফায়ার সেটিংসে বসান • ২–৩ বার্স্ট • ${feel.labelBn}",
                dragTechniqueEn = "Fire controlled 2–3 round bursts with subtle upward pull on mid/long range targets. Balanced 2x/4x stops recoil bounce.",
                dragTechniqueBn = "মিড/লং রেঞ্জে ২–৩ গুলি বার্স্ট করে হালকা উপরে টানুন। ব্যালেন্সড 2x/4x স্কোপকে স্থির রাখে।"
            )

            WeaponClass.AWM_SNIPER -> FreeFireHeadshotPlan(
                weaponClass = weaponClass,
                general = (174 + hardwareDampening + widthSliderAdj + d).coerceIn(160, 188),
                redDot = (164 + hardwareDampening + widthSliderAdj + d).coerceIn(148, 178),
                scope2x = (148 + hardwareDampening + widthSliderAdj + d).coerceIn(134, 162),
                scope4x = (136 + hardwareDampening + widthSliderAdj + d).coerceIn(122, 150),
                sniperScope = (99 + (hardwareDampening / 2) + (d / 2)).coerceIn(88, 110),
                freeLook = (118 + d / 2).coerceIn(106, 134),
                fireButtonSizePct = 48,
                recommendedPreset = SensiPreset.BALANCED,
                recommendedBoostPct = (3 + widthBoostAdj + b).coerceIn(1, 8),
                quickTipEn = "Fire → Quick-Switch → Fire • Steady FPS",
                quickTipBn = "ফায়ার → কুইক সুইচ → ফায়ার • স্থির FPS",
                dragTechniqueEn = "Turn ON 'Quick Weapon Switch' & set AWM Sniping to 'Normal' inside Free Fire. Sequence: Fire A → Quick-Switch → Fire B. Steady FPS beats frame-dropping tricks.",
                dragTechniqueBn = "ফ্রি ফায়ার সেটিংসে 'Quick Weapon Switch' ON ও AWM Sniping 'Normal' রাখুন। ফায়ার A → কুইক সুইচ → ফায়ার B। স্থির হাই FPS রাখলে সুইচ সবচেয়ে দ্রুত হয়।"
            )
        }
    }

    /**
     * Dynamically balances Free Fire 0–200 sliders when the user manually raises/lowers
     * Shizuku DPI boost (+0% to +20%), preventing overshoot & head-shake at high DPI.
     */
    fun adjustForManualDpi(plan: FreeFireHeadshotPlan, manualDpiBoostPct: Int): FreeFireHeadshotPlan {
        val boost = manualDpiBoostPct.coerceIn(0, 20)
        val deltaFromRec = boost - plan.recommendedBoostPct
        if (kotlin.math.abs(deltaFromRec) <= 1) return plan
        // Raising phone DPI makes each mm of thumb drag travel further -> dial game sliders down gently
        val sliderOffset = (-deltaFromRec * 1.4f).toInt().coerceIn(-18, 12)
        val tipEn = when {
            boost >= 16 -> "High DPI (+$boost%): lowered sliders to stop overshoot"
            boost == 0 -> "Stock DPI (0%): slightly boosted sliders for crisp lift"
            else -> plan.quickTipEn
        }
        val tipBn = when {
            boost >= 16 -> "হাই DPI (+$boost%): মাথা ছাড়িয়ে যাওয়া ঠেকাতে মান কমানো হয়েছে"
            boost == 0 -> "নরমাল DPI (0%): সহজ হেডশটের জন্য মান সামান্য বাড়ানো হয়েছে"
            else -> plan.quickTipBn
        }
        return plan.copy(
            general = (plan.general + sliderOffset).coerceIn(148, 200),
            redDot = (plan.redDot + sliderOffset).coerceIn(138, 198),
            scope2x = (plan.scope2x + (sliderOffset * 0.85f).toInt()).coerceIn(124, 178),
            scope4x = (plan.scope4x + (sliderOffset * 0.75f).toInt()).coerceIn(114, 168),
            sniperScope = (plan.sniperScope + (sliderOffset * 0.4f).toInt()).coerceIn(76, 112),
            quickTipEn = tipEn,
            quickTipBn = tipBn
        )
    }

    /**
     * Clean copyable text block so users can easily enter values in Free Fire → Settings → Sensitivity.
     */
    fun formatForClipboard(
        plan: FreeFireHeadshotPlan,
        feel: HeadshotFeel,
        deviceLabel: String = "ULTRA FPS"
    ): String = buildString {
        appendLine("ULTRA FPS • Free Fire OB50 Sensitivity (0–200)")
        appendLine("Mode: ${plan.weaponClass.shortCode} | Feel: ${feel.shortCode} | Device: $deviceLabel")
        appendLine("--------------------------------")
        appendLine("General: ${plan.general}")
        appendLine("Red Dot: ${plan.redDot}")
        appendLine("2x Scope: ${plan.scope2x}")
        appendLine("4x Scope: ${plan.scope4x}")
        appendLine("Sniper Scope: ${plan.sniperScope}")
        appendLine("Free Look: ${plan.freeLook}")
        appendLine("Fire Button Size: ${plan.fireButtonSizePct}%")
        appendLine("Auto DPI Preset: ${plan.recommendedPreset.shortCode} (+${plan.recommendedBoostPct}%)")
        append("Note: Set the sliders above manually in Free Fire -> Settings -> Sensitivity.")
    }
}
