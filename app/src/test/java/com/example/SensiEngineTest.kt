package com.example

import com.example.engine.SensiMath
import com.example.model.SensiPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SensiEngineTest {

    @Test
    fun computeSafeGamingDensity_clampsAndScalesSafely() {
        assertEquals(420, SensiMath.computeSafeGamingDensity(420, 0))
        assertEquals(403, SensiMath.computeSafeGamingDensity(420, 4))
        assertEquals(386, SensiMath.computeSafeGamingDensity(420, 8))
        assertEquals(365, SensiMath.computeSafeGamingDensity(420, 13))

        // Clamp lower bound to avoid unreadable tiny UI
        assertEquals(220, SensiMath.computeSafeGamingDensity(240, 20))
        // Clamp boostPct max to 20% anti-shake ceiling
        assertEquals(336, SensiMath.computeSafeGamingDensity(420, 99))
    }

    @Test
    fun estimateSmallestWidthDp_increasesWhenDensityDrops() {
        val baseSw = SensiMath.estimateSmallestWidthDp(1080, 2400, 420)
        val fastSw = SensiMath.estimateSmallestWidthDp(1080, 2400, 344)
        assertEquals(411, baseSw)
        assertTrue("Expected higher dp width after DPI reduction", fastSw > baseSw)
    }

    @Test
    fun parseWmDensityOutput_readsPhysicalAndOverride() {
        val output = """
            Physical density: 420
            Override density: 350
        """.trimIndent()
        val (physical, overrideDpi) = SensiMath.parseWmDensityOutput(output, 400)
        assertEquals(420, physical)
        assertEquals(350, overrideDpi)

        val physicalOnly = "Physical density: 440"
        val (p2, o2) = SensiMath.parseWmDensityOutput(physicalOnly, 400)
        assertEquals(440, p2)
        assertNull(o2)
    }

    @Test
    fun sanitizePackageName_rejectsShellInjection() {
        assertEquals("com.dts.freefireth", SensiMath.sanitizePackageName("com.dts.freefireth"))
        assertNull(SensiMath.sanitizePackageName("com.dts.freefireth; rm -rf /"))
        assertNull(SensiMath.sanitizePackageName(" "))
        assertNull(SensiMath.sanitizePackageName(null))
    }

    @Test
    fun sensiPreset_cyclesThroughAllModes() {
        var cur = SensiPreset.OFF
        cur = cur.next()
        assertEquals(SensiPreset.BALANCED, cur)
        cur = cur.next()
        assertEquals(SensiPreset.FAST_DRAG, cur)
        cur = cur.next()
        assertEquals(SensiPreset.ULTRA_SENSI, cur)
        cur = cur.next()
        assertEquals(SensiPreset.OFF, cur)
    }

    @Test
    fun weaponSensiEngine_calibratesPerHardwareAndWeapon() {
        val lowEndOneTap = com.example.engine.WeaponSensiEngine.calculate(3_000L, 60f, com.example.model.WeaponClass.ONE_TAP)
        val flagshipOneTap = com.example.engine.WeaponSensiEngine.calculate(12_000L, 120f, com.example.model.WeaponClass.ONE_TAP)
        val awmPlan = com.example.engine.WeaponSensiEngine.calculate(6_000L, 90f, com.example.model.WeaponClass.AWM_SNIPER)
        val allRound = com.example.engine.WeaponSensiEngine.calculate(6_000L, 90f, com.example.model.WeaponClass.ALL_ROUND)

        assertTrue("Expected higher General sensi on low-end 60Hz than flagship 120Hz", lowEndOneTap.general >= flagshipOneTap.general)
        assertTrue("0-200 scale General should stay within 165..200", lowEndOneTap.general in 165..200 && flagshipOneTap.general in 165..200)
        assertTrue("ALL_ROUND General should sit comfortably between AR and 1-Tap", allRound.general in 175..198)
        assertTrue("ALL_ROUND Red Dot should be strong for SMG/AR drag", allRound.redDot in 165..194)
        assertTrue("ALL_ROUND Sniper Scope should support AWM flicks", allRound.sniperScope in 88..110)
        assertTrue("AWM Sniper Scope should be lower for flick precision", awmPlan.sniperScope in 80..110)
        assertTrue("Fire button should remain in 40..52 sweet spot", flagshipOneTap.fireButtonSizePct in 40..52)
        assertEquals(com.example.model.SensiPreset.FAST_DRAG, flagshipOneTap.recommendedPreset)

        var w = com.example.model.WeaponClass.ALL_ROUND
        w = w.next()
        assertEquals(com.example.model.WeaponClass.ONE_TAP, w)
        w = w.next()
        assertEquals(com.example.model.WeaponClass.SMG_DRAG, w)
        w = w.next()
        assertEquals(com.example.model.WeaponClass.AR_PRECISION, w)
        w = w.next()
        assertEquals(com.example.model.WeaponClass.AWM_SNIPER, w)
        w = w.next()
        assertEquals(com.example.model.WeaponClass.ALL_ROUND, w)
    }

    @Test
    fun headshotFeel_scalesSensitivityInOrder() {
        val steady = com.example.engine.WeaponSensiEngine.calculate(
            6_000L, 90f, com.example.model.WeaponClass.ONE_TAP, com.example.model.HeadshotFeel.STEADY
        )
        val pro = com.example.engine.WeaponSensiEngine.calculate(
            6_000L, 90f, com.example.model.WeaponClass.ONE_TAP, com.example.model.HeadshotFeel.PRO
        )
        val snap = com.example.engine.WeaponSensiEngine.calculate(
            6_000L, 90f, com.example.model.WeaponClass.ONE_TAP, com.example.model.HeadshotFeel.SNAP
        )

        assertTrue("Expected SNAP general (${snap.general}) > PRO (${pro.general})", snap.general > pro.general)
        assertTrue("Expected PRO general (${pro.general}) > STEADY (${steady.general})", pro.general > steady.general)
        assertTrue("Expected SNAP redDot (${snap.redDot}) > PRO (${pro.redDot})", snap.redDot > pro.redDot)
        assertTrue("Expected PRO redDot (${pro.redDot}) > STEADY (${steady.redDot})", pro.redDot > steady.redDot)
        assertTrue("Expected all boosts within safe bounds", steady.recommendedBoostPct <= pro.recommendedBoostPct && pro.recommendedBoostPct <= snap.recommendedBoostPct)
    }

    @Test
    fun updateReminderCadence_escalatesCorrectly() {
        val esc = com.example.model.UpdateReminderCadence.ESCALATING
        assertEquals(5L, esc.nextDelayMinutes(0))
        assertEquals(10L, esc.nextDelayMinutes(1))
        assertEquals(30L, esc.nextDelayMinutes(2))
        assertEquals(60L, esc.nextDelayMinutes(3))
        assertEquals(300L, esc.nextDelayMinutes(4))
        assertEquals(300L, esc.nextDelayMinutes(9))

        assertEquals(5L, com.example.model.UpdateReminderCadence.EVERY_5M.nextDelayMinutes(3))
        assertEquals(10L, com.example.model.UpdateReminderCadence.EVERY_10M.nextDelayMinutes(3))
        assertEquals(30L, com.example.model.UpdateReminderCadence.EVERY_30M.nextDelayMinutes(3))
        assertEquals(60L, com.example.model.UpdateReminderCadence.EVERY_1H.nextDelayMinutes(3))
        assertEquals(300L, com.example.model.UpdateReminderCadence.EVERY_5H.nextDelayMinutes(3))
    }

    @Test
    fun sanitizeSettingFloat_rejectsNullAndOutOfBounds() {
        assertEquals("120.0", SensiMath.sanitizeSettingFloat("120.0\n"))
        assertEquals("0.5", SensiMath.sanitizeSettingFloat(" 0.5 "))
        assertNull(SensiMath.sanitizeSettingFloat("null"))
        assertNull(SensiMath.sanitizeSettingFloat(""))
        assertNull(SensiMath.sanitizeSettingFloat("abc"))
        assertNull(SensiMath.sanitizeSettingFloat("999.0"))
        assertNull(SensiMath.sanitizeSettingFloat("-1.0"))
    }

    @Test
    fun gameProfileCodec_roundTripsAndHandlesCorruption() {
        val original = mapOf(
            "com.dts.freefireth" to com.example.model.GameAutoProfile(
                packageName = "com.dts.freefireth",
                enabled = true,
                weaponClass = com.example.model.WeaponClass.ONE_TAP,
                headshotFeel = com.example.model.HeadshotFeel.SNAP,
                sensiPreset = com.example.model.SensiPreset.ULTRA_SENSI,
                customBoostPct = 15,
                crosshairEnabled = true,
                lockMaxHz = true,
                reduceAnimations = true
            ),
            "com.tencent.ig" to com.example.model.GameAutoProfile(
                packageName = "com.tencent.ig",
                enabled = false,
                weaponClass = com.example.model.WeaponClass.AR_PRECISION,
                headshotFeel = com.example.model.HeadshotFeel.STEADY,
                sensiPreset = com.example.model.SensiPreset.BALANCED,
                customBoostPct = 35, // should clamp to 20
                crosshairEnabled = false,
                lockMaxHz = true,
                reduceAnimations = false
            )
        )

        val encoded = com.example.model.GameProfileCodec.encode(original)
        val decoded = com.example.model.GameProfileCodec.decode(encoded)

        assertEquals(2, decoded.size)
        val ff = decoded["com.dts.freefireth"]!!
        assertEquals(com.example.model.WeaponClass.ONE_TAP, ff.weaponClass)
        assertEquals(com.example.model.HeadshotFeel.SNAP, ff.headshotFeel)
        assertEquals(15, ff.customBoostPct)
        assertTrue(ff.lockMaxHz && ff.reduceAnimations && ff.crosshairEnabled)
        assertEquals("1-TAP • SNAP • 120Hz • 0.5x", ff.badgeSummary(120f))
        assertEquals("1-TAP • SNAP • 0.5x", ff.badgeSummary(60f))

        val pubg = decoded["com.tencent.ig"]!!
        assertEquals(20, pubg.customBoostPct)
        assertEquals(com.example.model.HeadshotFeel.STEADY, pubg.headshotFeel)

        assertTrue(com.example.model.GameProfileCodec.decode("not json").isEmpty())
        assertTrue(com.example.model.GameProfileCodec.decode(null).isEmpty())
    }

    @Test
    fun adjustForManualDpi_balancesSlidersAtHighAndZeroDpi() {
        val base = com.example.engine.WeaponSensiEngine.calculate(
            totalRamMb = 6_000L,
            maxRefreshHz = 90f,
            weaponClass = com.example.model.WeaponClass.ONE_TAP,
            feel = com.example.model.HeadshotFeel.PRO,
            smallestWidthDp = 411
        )
        val highDpi = com.example.engine.WeaponSensiEngine.adjustForManualDpi(base, 20)
        val stockDpi = com.example.engine.WeaponSensiEngine.adjustForManualDpi(base, 0)

        assertTrue("High +20% DPI should lower General to avoid overshoot (${highDpi.general} < ${base.general})", highDpi.general < base.general)
        assertTrue("High +20% DPI should lower Red Dot (${highDpi.redDot} < ${base.redDot})", highDpi.redDot < base.redDot)
        assertTrue("Stock 0% DPI should keep General >= base (${stockDpi.general} >= ${base.general})", stockDpi.general >= base.general)

        val clip = com.example.engine.WeaponSensiEngine.formatForClipboard(highDpi, com.example.model.HeadshotFeel.PRO, "TestPhone")
        assertTrue(clip.contains("General: ${highDpi.general}"))
        assertTrue(clip.contains("Red Dot: ${highDpi.redDot}"))
        assertTrue(clip.contains("manually in Free Fire"))
    }

    @Test
    fun headshotFeel_explanationsAndAppCheckDiagnosticsArePresent() {
        val explainsBn = com.example.model.HeadshotFeel.entries.map { it.explainBn }.toSet()
        val explainsEn = com.example.model.HeadshotFeel.entries.map { it.explainEn }.toSet()
        assertEquals(3, explainsBn.size)
        assertEquals(3, explainsEn.size)
        com.example.model.HeadshotFeel.entries.forEach { feel ->
            assertTrue("Missing Bangla label for $feel", feel.labelBn.isNotBlank())
            assertTrue("Missing Bangla explain for $feel", feel.explainBn.isNotBlank())
            assertTrue("Missing English explain for $feel", feel.explainEn.isNotBlank())
        }
        assertTrue(com.example.engine.AppCheckDiagnostics.activeProviderName.isNotBlank())
    }
}
