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
}
