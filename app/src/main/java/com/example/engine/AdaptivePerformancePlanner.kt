package com.example.engine

import com.example.model.AdaptiveTuningPlan
import com.example.model.DeviceProfile
import com.example.model.DeviceTier

/**
 * Classifies any Android device into an adaptive performance tier (LOW / MID / HIGH / FLAGSHIP)
 * so ULTRA FPS keeps overhead ultra-light on low-RAM phones while unlocking tighter monitoring
 * and peak refresh-rate frame budgets on mid/high/flagship devices.
 */
object AdaptivePerformancePlanner {

    fun buildPlan(profile: DeviceProfile): AdaptiveTuningPlan {
        return buildPlan(
            totalRamMb = profile.totalRamMb,
            cpuCores = profile.cpuCores,
            maxRefreshRateHz = profile.maxSupportedRefreshRateHz
        )
    }

    fun buildPlan(
        totalRamMb: Long,
        cpuCores: Int,
        maxRefreshRateHz: Float
    ): AdaptiveTuningPlan {
        val tier = when {
            totalRamMb >= 10_000L && maxRefreshRateHz >= 90f -> DeviceTier.FLAGSHIP
            totalRamMb >= 7_000L -> DeviceTier.HIGH
            totalRamMb >= 4_500L && cpuCores >= 6 -> DeviceTier.MID
            else -> DeviceTier.LOW
        }

        val frameBudgetNs = when {
            maxRefreshRateHz >= 135f -> 6_944_444L   // ~144 Hz
            maxRefreshRateHz >= 115f -> 8_333_333L   // ~120 Hz
            maxRefreshRateHz >= 85f -> 11_111_111L   // ~90 Hz
            else -> 16_666_667L                      // ~60 Hz
        }

        return when (tier) {
            DeviceTier.LOW -> AdaptiveTuningPlan(
                tier = tier,
                watcherPollMs = 2400L,
                uiTelemetryPollMs = 2200L,
                lowOverheadMode = true,
                targetFrameBudgetNs = frameBudgetNs,
                recommendedGraphicsEn = "Smooth (Zero Lag)",
                recommendedGraphicsBn = "Smooth (ল্যাগ কমাতে)",
                recommendedFpsEn = "High (Stable) / Shadow OFF",
                recommendedFpsBn = "High (স্থির) / Shadow বন্ধ",
                recommendedSensitivity = "Gen 100 • Red Dot 96 • 2x 86 • 4x 78",
                recommendedFireButton = "42% – 46%",
                strategyNoteEn = "Ultra-light HUD polling active (2.4s) to save CPU & RAM strictly for your game.",
                strategyNoteBn = "গেমের জন্য বেশি CPU ও RAM বাঁচাতে আল্ট্রা-লাইট মোড (2.4s) চালু করা হয়েছে।"
            )

            DeviceTier.MID -> AdaptiveTuningPlan(
                tier = tier,
                watcherPollMs = 1500L,
                uiTelemetryPollMs = 1500L,
                lowOverheadMode = false,
                targetFrameBudgetNs = frameBudgetNs,
                recommendedGraphicsEn = "Standard (Balanced)",
                recommendedGraphicsBn = "Standard (ব্যালেন্সড)",
                recommendedFpsEn = "High FPS ON / Shadow OFF",
                recommendedFpsBn = "High FPS চালু / Shadow বন্ধ",
                recommendedSensitivity = "Gen 96–100 • Red Dot 92 • 2x 82 • 4x 72",
                recommendedFireButton = "45% – 50%",
                strategyNoteEn = "Balanced telemetry & frame-pacing hints tuned for consistent mid-range play.",
                strategyNoteBn = "মিড-রেঞ্জ ফোনে স্থির FPS ও কম হিটের জন্য ব্যালেন্সড প্রোফাইল চালু।"
            )

            DeviceTier.HIGH -> AdaptiveTuningPlan(
                tier = tier,
                watcherPollMs = 1200L,
                uiTelemetryPollMs = 1200L,
                lowOverheadMode = false,
                targetFrameBudgetNs = frameBudgetNs,
                recommendedGraphicsEn = "Ultra (High Clarity)",
                recommendedGraphicsBn = "Ultra (হাই ক্লিয়ারিটি)",
                recommendedFpsEn = "High FPS ON • ${maxRefreshRateHz.toInt()} Hz",
                recommendedFpsBn = "High FPS চালু • ${maxRefreshRateHz.toInt()} Hz",
                recommendedSensitivity = "Gen 92–97 • Red Dot 88 • 2x 78 • 4x 68",
                recommendedFireButton = "46% – 52%",
                strategyNoteEn = "Peak refresh mode requested with full Game Space HUD telemetry.",
                strategyNoteBn = "সর্বোচ্চ রিফ্রেশ রেট ও পূর্ণ গেম স্পেস মনিটরিং চালু।"
            )

            DeviceTier.FLAGSHIP -> AdaptiveTuningPlan(
                tier = tier,
                watcherPollMs = 1000L,
                uiTelemetryPollMs = 1000L,
                lowOverheadMode = false,
                targetFrameBudgetNs = frameBudgetNs,
                recommendedGraphicsEn = "Max / Ultra HD",
                recommendedGraphicsBn = "Max / Ultra HD",
                recommendedFpsEn = "Max / High • ${maxRefreshRateHz.toInt()} Hz",
                recommendedFpsBn = "Max / High • ${maxRefreshRateHz.toInt()} Hz",
                recommendedSensitivity = "Gen 88–94 • Red Dot 84 • 2x 74 • 4x 64",
                recommendedFireButton = "48% – 55%",
                strategyNoteEn = "Flagship 1-second telemetry & tight ${frameBudgetNs / 1_000_000L}ms PerformanceHint pacing.",
                strategyNoteBn = "ফ্ল্যাগশিপ ১-সেকেন্ড মনিটরিং ও ${frameBudgetNs / 1_000_000L}ms ফ্রেম-পেসিং চালু।"
            )
        }
    }
}
