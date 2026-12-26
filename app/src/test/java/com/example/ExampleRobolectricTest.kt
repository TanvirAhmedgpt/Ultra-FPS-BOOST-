package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.engine.DeviceTelemetryMonitor
import com.example.engine.GameDetector
import com.example.engine.PerformanceEngine
import com.example.engine.UpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.security.MessageDigest

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `branding strings match ULTRA FPS identity`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("ULTRA FPS", context.getString(R.string.app_name))
        assertEquals("Mohammad Tanvir Ahmed", context.getString(R.string.developer_name))
        assertEquals("01690150770", context.getString(R.string.developer_whatsapp))
    }

    @Test
    fun `game detector prioritizes Free Fire packages`() {
        val known = GameDetector.getKnownGamePackages()
        assertTrue(known.contains("com.dts.freefireth"))
        assertTrue(known.contains("com.dts.freefiremax"))
        assertTrue(known.contains("com.tencent.ig"))
        assertTrue(known.contains("com.activision.callofduty.shooter"))
    }

    @Test
    fun `device telemetry and performance engine initialize cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val monitor = DeviceTelemetryMonitor(context)
        val profile = monitor.readDeviceProfile()
        val steps = PerformanceEngine.initialSteps(profile)
        assertTrue(steps.size >= 6)
        assertTrue(steps.any { it.id == "gpu_disclosure" && !it.isSupported })
    }

    @Test
    fun `update checker SHA-256 verifier validates matching and rejects mismatched checksum`() {
        val temp = File.createTempFile("ultra_fps_test", ".apk")
        temp.writeText("ultra-fps-sample-payload")
        val expected = MessageDigest.getInstance("SHA-256")
            .digest(temp.readBytes())
            .joinToString("") { "%02x".format(it) }

        assertTrue(UpdateChecker.verifySha256(temp, expected))
        assertFalse(UpdateChecker.verifySha256(temp, "0000000000000000"))
        assertTrue(UpdateChecker.isValidSha256Format(expected))
        assertFalse(UpdateChecker.isValidSha256Format("not-a-sha256"))
        temp.delete()
    }

    @Test
    fun `release config points to owner GitHub Releases manifest over HTTPS`() {
        assertEquals(
            "https://github.com/TanvirAhmedgpt/Ultra-FPS-BOOST-/releases/latest/download/update-manifest.json",
            com.example.model.ReleaseConfig.DEFAULT_MANIFEST_URL
        )
        assertTrue(com.example.model.ReleaseConfig.DEFAULT_MANIFEST_URL.startsWith("https://"))
    }

    @Test
    fun `stability score accurately reflects optimal vs hot device telemetry`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val profile = DeviceTelemetryMonitor(context).readDeviceProfile()
        val coolSnap = com.example.model.LiveTelemetry(
            ramUsagePercent = 40,
            batteryTempCelsius = 33f,
            displayRefreshRateHz = 120f,
            thermalLevel = com.example.model.ThermalLevel.NORMAL,
            networkPingMs = 28
        )
        val hotSnap = com.example.model.LiveTelemetry(
            ramUsagePercent = 92,
            batteryTempCelsius = 45f,
            displayRefreshRateHz = 60f,
            thermalLevel = com.example.model.ThermalLevel.CRITICAL,
            networkPingMs = 190
        )
        val coolScore = com.example.engine.StabilityScoreEngine.evaluate(coolSnap, profile).score
        val hotScore = com.example.engine.StabilityScoreEngine.evaluate(hotSnap, profile).score
        assertTrue("Expected cool score ($coolScore) > 85", coolScore >= 85)
        assertTrue("Expected hot score ($hotScore) < 40", hotScore < 40)
    }

    @Test
    fun `github releases parser extracts tag, downloads, and apk size`() {
        val sample = """
            [
              {
                "tag_name": "v1.1.0",
                "name": "ULTRA FPS v1.1.0",
                "published_at": "2026-12-26T12:00:00Z",
                "prerelease": false,
                "html_url": "https://github.com/TanvirAhmedgpt/Ultra-FPS-BOOST-/releases/tag/v1.1.0",
                "assets": [
                  { "name": "ultra-fps.apk", "download_count": 42, "size": 28311552 },
                  { "name": "update-manifest.json", "download_count": 100, "size": 512 }
                ]
              }
            ]
        """.trimIndent()
        val parsed = com.example.engine.GitHubReleasesApiClient.parseReleasesJson(sample)
        assertEquals(1, parsed.size)
        assertEquals("v1.1.0", parsed[0].tagName)
        assertEquals(142L, parsed[0].totalDownloads)
        assertTrue(parsed[0].apkSizeMb > 25.0)
    }

    @Test
    fun `closing minimizing or hiding floating panel never turns Boost OFF`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val controller = com.example.engine.BoostController(context)

        // Turn Boost ON with Free Fire
        val onState = controller.turnBoostOn(
            targetGamePackage = "com.dts.freefireth",
            targetGameName = "Free Fire",
            requestMaxRefreshRate = true,
            autoDetectFreeFire = true,
            initialPanelMode = com.example.model.FloatingPanelMode.EXPANDED
        )
        assertTrue(onState.isBoostActive)
        assertTrue(onState.isFreeFireProfileActive)
        assertEquals(com.example.model.FloatingPanelMode.EXPANDED, onState.panelMode)

        // Minimize to bubble -> Boost MUST stay ON
        controller.setPanelMode(com.example.model.FloatingPanelMode.MINIMIZED_BUBBLE)
        assertTrue(controller.state.value.isBoostActive)
        assertEquals(com.example.model.FloatingPanelMode.MINIMIZED_BUBBLE, controller.state.value.panelMode)

        // Close (X) / Hide panel -> Boost MUST stay ON
        controller.setPanelMode(com.example.model.FloatingPanelMode.HIDDEN)
        assertTrue(controller.state.value.isBoostActive)
        assertEquals(com.example.model.FloatingPanelMode.HIDDEN, controller.state.value.panelMode)

        // Restore / Expand -> Boost stays ON and panel reopens
        controller.setPanelMode(com.example.model.FloatingPanelMode.EXPANDED)
        assertTrue(controller.state.value.isBoostActive)
        assertEquals(com.example.model.FloatingPanelMode.EXPANDED, controller.state.value.panelMode)

        // Explicit Boost OFF -> restores temporary settings
        val offState = controller.turnBoostOff()
        assertFalse(offState.isBoostActive)
        assertFalse(offState.isFreeFireProfileActive)
        assertFalse(offState.requestedMaxRefreshRate)
    }

    @Test
    fun `free fire foreground detection activates compatible profile automatically`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val controller = com.example.engine.BoostController(context)
        assertTrue(GameDetector.isFreeFirePackage("com.dts.freefireth"))
        assertTrue(GameDetector.isFreeFirePackage("com.dts.freefiremax"))
        assertFalse(GameDetector.isFreeFirePackage("com.tencent.ig"))

        controller.onForegroundGameDetected(
            packageName = "com.dts.freefiremax",
            autoDetectFreeFire = true,
            requestMaxRefreshRate = true
        )
        assertTrue(controller.state.value.isBoostActive)
        assertTrue(controller.state.value.isFreeFireProfileActive)
        assertEquals("com.dts.freefiremax", controller.state.value.activeGamePackage)
    }

    @Test
    fun `refresh rate diagnostic detects power save mode and 60Hz on 120Hz panel`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val monitor = DeviceTelemetryMonitor(context)

        val powerSaveDiag = monitor.diagnoseRefreshRate(
            currentHz = 60f,
            supportedRates = listOf(60f, 120f, 144f),
            powerSave = true,
            thermalLevel = com.example.model.ThermalLevel.NORMAL
        )
        assertTrue(powerSaveDiag.isPowerSaveMode)
        assertTrue(powerSaveDiag.headlineEn.contains("Battery Saver"))

        val cappedDiag = monitor.diagnoseRefreshRate(
            currentHz = 60f,
            supportedRates = listOf(60f, 120f),
            powerSave = false,
            thermalLevel = com.example.model.ThermalLevel.NORMAL
        )
        assertFalse(cappedDiag.isHighRefreshActive)
        assertTrue(cappedDiag.headlineEn.contains("60 Hz"))

        val thermalDiag = monitor.diagnoseRefreshRate(
            currentHz = 60f,
            supportedRates = listOf(60f, 120f),
            powerSave = false,
            thermalLevel = com.example.model.ThermalLevel.SEVERE
        )
        assertTrue(thermalDiag.isThermalThrottled)
    }
}
