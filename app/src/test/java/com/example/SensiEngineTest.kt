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
}
