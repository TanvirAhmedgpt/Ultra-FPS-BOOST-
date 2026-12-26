package com.example.engine

import android.content.Context
import android.os.Build
import com.example.model.CompatibilityItem
import com.example.model.DeviceProfile
import com.example.model.LiveTelemetry
import com.example.model.StabilityAssessment
import com.example.model.ThermalLevel

object StabilityScoreEngine {

    /**
     * Computes an honest 0..100 gaming readiness score purely from real device telemetry:
     * RAM headroom, thermal/battery heat, display refresh rate, and optional probed network ping.
     * Does NOT claim fabricated FPS.
     */
    fun evaluate(telemetry: LiveTelemetry, profile: DeviceProfile): StabilityAssessment {
        var score = 0

        // 1. RAM headroom (up to 35 pts)
        val ramFreePct = (100 - telemetry.ramUsagePercent).coerceIn(0, 100)
        score += when {
            ramFreePct >= 45 -> 35
            ramFreePct >= 30 -> 28
            ramFreePct >= 18 -> 20
            else -> 10
        }

        // 2. Thermal & battery temperature safety (up to 35 pts)
        val tempScore = when (telemetry.thermalLevel) {
            ThermalLevel.NORMAL -> if (telemetry.batteryTempCelsius <= 37f) 35 else 30
            ThermalLevel.LIGHT -> 26
            ThermalLevel.MODERATE -> 17
            ThermalLevel.SEVERE -> 8
            ThermalLevel.CRITICAL -> 2
            ThermalLevel.UNSUPPORTED -> when {
                telemetry.batteryTempCelsius <= 36f -> 30
                telemetry.batteryTempCelsius <= 40f -> 22
                telemetry.batteryTempCelsius <= 43f -> 14
                else -> 6
            }
        }
        score += tempScore

        // 3. Display refresh rate capability (up to 15 pts)
        score += when {
            telemetry.displayRefreshRateHz >= 119f -> 15
            telemetry.displayRefreshRateHz >= 89f -> 12
            else -> 8
        }

        // 4. Network stability (up to 15 pts; neutral 10 if not probed yet)
        score += when (val ping = telemetry.networkPingMs) {
            null -> 10
            in 0..45 -> 15
            in 46..85 -> 12
            in 86..135 -> 8
            else -> 4
        }

        val finalScore = score.coerceIn(0, 100)
        val (labelEn, labelBn, tipEn, tipBn) = when {
            finalScore >= 82 -> Quad(
                "Tournament Ready",
                "টুর্নামেন্ট রেডি",
                "Optimal RAM headroom and safe temperature for smooth sessions.",
                "মসৃণ গেমপ্লের জন্য পর্যাপ্ত RAM ও নিরাপদ তাপমাত্রা আছে।"
            )
            finalScore >= 62 -> Quad(
                "Good Stability",
                "ভালো স্টেবিলিটি",
                "Close heavy background apps or tap Ping Probe to verify network stability.",
                "ভারী ব্যাকগ্রাউন্ড অ্যাপ বন্ধ করুন এবং নেটওয়ার্ক পিং যাচাই করুন।"
            )
            else -> Quad(
                "Thermal / RAM Alert",
                "তাপমাত্রা / RAM সতর্কতা",
                "Let the device cool briefly and unplug fast charging before ranked play.",
                "র‍্যাংকড ম্যাচের আগে ফোনটি একটু ঠান্ডা করুন ও চার্জার খুলে খেলুন।"
            )
        }

        return StabilityAssessment(finalScore, labelEn, labelBn, tipEn, tipBn)
    }

    fun buildCompatibilityMatrix(context: Context, profile: DeviceProfile): List<CompatibilityItem> {
        return listOf(
            CompatibilityItem(
                featureEn = "Android GameManager Mode",
                featureBn = "গেম ম্যানেজার API",
                detail = if (profile.gameManagerSupported) "Supported (API ${Build.VERSION.SDK_INT})" else "Requires Android 12+ (API 31)",
                supported = profile.gameManagerSupported
            ),
            CompatibilityItem(
                featureEn = "PowerManager Thermal API",
                featureBn = "থার্মাল স্ট্যাটাস API",
                detail = if (profile.thermalApiSupported) "Supported (API 29+)" else "Requires Android 10+ (API 29)",
                supported = profile.thermalApiSupported
            ),
            CompatibilityItem(
                featureEn = "Thermal Headroom Forecast",
                featureBn = "থার্মাল হেডরুম API",
                detail = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) "Supported (API 30+)" else "Requires Android 11+ (API 30)",
                supported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
            ),
            CompatibilityItem(
                featureEn = "High Refresh Display (90Hz+)",
                featureBn = "হাই রিফ্রেশ ডিসপ্লে",
                detail = "Detected max ${profile.maxSupportedRefreshRateHz.toInt()} Hz",
                supported = profile.maxSupportedRefreshRateHz >= 89f
            ),
            CompatibilityItem(
                featureEn = "Floating Overlay HUD",
                featureBn = "ফ্লোটিং ওভারলে পারমিশন",
                detail = if (PermissionHelper.canDrawOverlays(context)) "Granted & Active" else "Needs Overlay permission",
                supported = PermissionHelper.canDrawOverlays(context)
            ),
            CompatibilityItem(
                featureEn = "Auto Game-Launch Watcher",
                featureBn = "গেম ডিটেকশন ওয়াচার",
                detail = if (PermissionHelper.hasUsageStatsAccess(context)) "Granted" else "Needs Usage Access",
                supported = PermissionHelper.hasUsageStatsAccess(context)
            ),
            CompatibilityItem(
                featureEn = "Direct CPU / GPU Overclock",
                featureBn = "GPU ওভারক্লক / কার্নেল",
                detail = "Blocked by Android OS on non-root devices",
                supported = false
            ),
            CompatibilityItem(
                featureEn = "Cross-App Game FPS Counter",
                featureBn = "অন্য গেমের সরাসরি FPS",
                detail = "Restricted on stock Android without Shizuku/OS API",
                supported = false
            )
        )
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
