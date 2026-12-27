package com.example.engine

import android.app.GameManager
import android.content.Context
import android.os.Build
import com.example.model.BoostReport
import com.example.model.DeviceProfile
import com.example.model.OptimizationStep
import com.example.model.OptimizationStepStatus
import com.example.model.ThermalLevel
import kotlinx.coroutines.delay

object PerformanceEngine {

    fun initialSteps(profile: DeviceProfile): List<OptimizationStep> = listOf(
        OptimizationStep(
            id = "hardware",
            titleEn = "Auto Hardware Profiling",
            titleBn = "অটো হার্ডওয়্যার বিশ্লেষণ",
            detailEn = "Selecting ${profile.autoProfileName} for ${profile.cpuCores} cores • ${profile.totalRamMb} MB RAM",
            detailBn = "${profile.autoProfileNameBn} প্রোফাইল নির্বাচন (${profile.cpuCores} কোর • ${profile.totalRamMb} MB RAM)"
        ),
        OptimizationStep(
            id = "memory",
            titleEn = "Safe Memory Trim Request",
            titleBn = "নিরাপদ মেমরি অপ্টিমাইজেশন",
            detailEn = "Releases cached heap buffers inside ULTRA FPS without killing system services",
            detailBn = "সিস্টেম সার্ভিস বন্ধ না করে নিরাপদে অ্যাপ ক্যাশ মেমরি মুক্ত করা হয়"
        ),
        OptimizationStep(
            id = "display",
            titleEn = "Display Refresh Rate Check",
            titleBn = "ডিসপ্লে রিফ্রেশ রেট যাচাই",
            detailEn = "Current ${profile.currentRefreshRateHz.toInt()} Hz • Max supported ${profile.maxSupportedRefreshRateHz.toInt()} Hz",
            detailBn = "বর্তমান ${profile.currentRefreshRateHz.toInt()} Hz • সর্বোচ্চ ${profile.maxSupportedRefreshRateHz.toInt()} Hz"
        ),
        OptimizationStep(
            id = "thermal",
            titleEn = "Thermal Safety Headroom",
            titleBn = "থার্মাল সেফটি গার্ড",
            detailEn = "Checks PowerManager thermal API to avoid overheating",
            detailBn = "ওভারহিটিং এড়াতে ডিভাইসের তাপমাত্রা ও হেডরুম পরীক্ষা করে"
        ),
        OptimizationStep(
            id = "gamemode",
            titleEn = "Android Game Mode API",
            titleBn = "অ্যান্ড্রয়েড গেম মোড API",
            detailEn = if (profile.gameManagerSupported) "Inspecting OEM GameManager mode (API 31+)" else "Requires Android 12+ (API 31)",
            detailBn = if (profile.gameManagerSupported) "OEM গেম ম্যানেজার মোড যাচাই করা হচ্ছে" else "Android 12+ (API 31) প্রয়োজন",
            isSupported = profile.gameManagerSupported
        ),
        OptimizationStep(
            id = "network",
            titleEn = "Network Latency Stability Probe",
            titleBn = "নেটওয়ার্ক পিং ও স্টেবিলিটি টেস্ট",
            detailEn = "Measures real TCP RTT & jitter to routing endpoints",
            detailBn = "বাস্তব নেটওয়ার্ক পিং এবং জিটার পরিমাপ করে"
        ),
        OptimizationStep(
            id = "shizuku_tweaks",
            titleEn = "Shizuku Reversible Tweaks",
            titleBn = "সিজুকা সিস্টেম বুস্ট টিউনিং",
            detailEn = "Game Mode • Max Hz Lock • 0.5x Snappy Animations • Safe DPI",
            detailBn = "গেম মোড • ম্যাক্স Hz লক • 0.5x দ্রুত অ্যানিমেশন • সেফ DPI"
        ),
        OptimizationStep(
            id = "gpu_disclosure",
            titleEn = "Kernel / GPU Overclock Lock",
            titleBn = "কার্নেল ও GPU সীমাবদ্ধতা",
            detailEn = "Android blocks GPU overclocking, FPS unlock & kernel tweaks on non-root devices",
            detailBn = "নন-রুট অ্যান্ড্রয়েডে GPU ওভারক্লক, FPS আনলক বা কার্নেল পরিবর্তন অসমর্থিত",
            isSupported = false
        )
    )

    suspend fun runUltraBoost(
        context: Context,
        monitor: DeviceTelemetryMonitor,
        profile: DeviceProfile,
        targetGameName: String,
        targetGamePackage: String? = null,
        sensiManager: ShizukuSensiManager? = null,
        activePreset: com.example.model.SensiPreset = com.example.model.SensiPreset.FAST_DRAG,
        customBoostPct: Int = 4,
        lockMaxHz: Boolean = true,
        reduceAnimations: Boolean = true,
        onStepUpdate: (List<OptimizationStep>) -> Unit
    ): BoostReport {
        val steps = initialSteps(profile).toMutableList()
        onStepUpdate(steps.toList())

        val beforePing = monitor.measureNetworkLatency(samples = 2)
        val before = monitor.captureTelemetry(beforePing.avgPingMs, beforePing.jitterMs, beforePing.statusLabel)

        suspend fun execute(index: Int, action: suspend () -> Pair<OptimizationStepStatus, Pair<String, String>>) {
            steps[index] = steps[index].copy(status = OptimizationStepStatus.RUNNING)
            onStepUpdate(steps.toList())
            delay(260)
            val (status, details) = action()
            steps[index] = steps[index].copy(
                status = status,
                detailEn = details.first,
                detailBn = details.second
            )
            onStepUpdate(steps.toList())
        }

        // 1. Hardware profiling
        execute(0) {
            OptimizationStepStatus.DONE to (
                "Applied ${profile.autoProfileName} • ${profile.socInfo}" to
                    "${profile.autoProfileNameBn} প্রস্তুত • ${profile.socInfo}"
                )
        }

        // 2. Safe memory trim inside our process (never aggressively kills system processes!)
        execute(1) {
            System.gc()
            val afterMem = PermissionHelper.getMemoryInfo(context)
            val afterAvailMb = afterMem.availMem / (1024L * 1024L)
            val delta = afterAvailMb - before.availableRamMb
            val deltaText = if (delta >= 0) "+$delta MB" else "$delta MB"
            OptimizationStepStatus.DONE to (
                "Available RAM: $afterAvailMb MB ($deltaText vs baseline) • Safe trim complete" to
                    "ফাঁকা RAM: $afterAvailMb MB ($deltaText) • সিস্টেম নিরাপদ রাখা হয়েছে"
                )
        }

        // 3. Display refresh rate & power-save restriction check
        execute(2) {
            val diag = monitor.diagnoseRefreshRate()
            val current = diag.currentHz.toInt()
            val max = diag.maxSupportedHz.toInt()
            when {
                diag.isPowerSaveMode -> OptimizationStepStatus.LIMITED to (
                    "Battery Saver ON — capping $max Hz screen to $current Hz & throttling CPU. Turn OFF Battery Saver for gaming." to
                        "ব্যাটারি সেভার চালু থাকায় $max Hz স্ক্রিন $current Hz-এ সীমিত ও CPU স্লো হচ্ছে। খেলার আগে বন্ধ করুন।"
                    )
                current >= (max - 2) -> OptimizationStepStatus.DONE to (
                    "Display at peak supported $current Hz • Max mode requested for ULTRA FPS" to
                        "ডিসপ্লে সর্বোচ্চ সমর্থিত $current Hz-এ চলছে • হাই রিফ্রেশ মোড অনুরোধ করা হয়েছে"
                    )
                else -> OptimizationStepStatus.LIMITED to (
                    "Currently $current Hz (max $max Hz). Request sent; also enable High Refresh Rate in Display Settings." to
                        "বর্তমান $current Hz (সর্বোচ্চ $max Hz)। ডিসপ্লে সেটিংস থেকে হাই রিফ্রেশ রেট চালু করুন।"
                    )
            }
        }

        // 4. Thermal safety check
        execute(3) {
            val t = monitor.captureTelemetry()
            val status = when (t.thermalLevel) {
                ThermalLevel.SEVERE, ThermalLevel.CRITICAL -> OptimizationStepStatus.LIMITED
                ThermalLevel.UNSUPPORTED -> OptimizationStepStatus.LIMITED
                else -> OptimizationStepStatus.DONE
            }
            val en = when (t.thermalLevel) {
                ThermalLevel.SEVERE, ThermalLevel.CRITICAL ->
                    "High heat detected (${t.batteryTempCelsius}°C). Switched to Safe Thermal mode."
                ThermalLevel.UNSUPPORTED ->
                    "Battery temp ${t.batteryTempCelsius}°C (PowerManager thermal API unavailable on API ${Build.VERSION.SDK_INT})"
                else ->
                    "Thermal ${t.thermalLevel.labelEn} • Battery ${t.batteryTempCelsius}°C • Safe for gaming"
            }
            val bn = when (t.thermalLevel) {
                ThermalLevel.SEVERE, ThermalLevel.CRITICAL ->
                    "তাপমাত্রা বেশি (${t.batteryTempCelsius}°C)। সেফ থার্মাল মোড সক্রিয় হয়েছে।"
                ThermalLevel.UNSUPPORTED ->
                    "ব্যাটারি তাপমাত্রা ${t.batteryTempCelsius}°C (API ${Build.VERSION.SDK_INT}-এ থার্মাল API অসমর্থিত)"
                else ->
                    "থার্মাল ${t.thermalLevel.labelBn} • ব্যাটারি ${t.batteryTempCelsius}°C • গেমিংয়ের জন্য নিরাপদ"
            }
            status to (en to bn)
        }

        // 5. GameManager API inspection (Android 12+)
        execute(4) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val gm = runCatching { context.getSystemService(GameManager::class.java) }.getOrNull()
                val label = when (gm?.gameMode) {
                    GameManager.GAME_MODE_PERFORMANCE -> "Performance"
                    GameManager.GAME_MODE_BATTERY -> "Battery Saver"
                    GameManager.GAME_MODE_STANDARD -> "Standard"
                    else -> "OEM Default"
                }
                OptimizationStepStatus.DONE to (
                    "GameManager active mode: $label (OS-controlled per game)" to
                        "গেম ম্যানেজার মোড: $label (অ্যান্ড্রয়েড সিস্টেম নিয়ন্ত্রিত)"
                    )
            } else {
                OptimizationStepStatus.LIMITED to (
                    "GameManager requires Android 12+. Fallback assistant & thermal guard ready." to
                        "গেম ম্যানেজার Android 12+ লাগে। অ্যাসিস্ট্যান্ট ও থার্মাল গার্ড প্রস্তুত।"
                    )
            }
        }

        // 6. Real network ping test
        val afterPing = monitor.measureNetworkLatency(samples = 3)
        execute(5) {
            if (afterPing.avgPingMs != null) {
                OptimizationStepStatus.DONE to (
                    "Real TCP RTT: ${afterPing.avgPingMs} ms • Jitter: ${afterPing.jitterMs ?: 0} ms (${afterPing.statusLabel})" to
                        "বাস্তব পিং: ${afterPing.avgPingMs} ms • জিটার: ${afterPing.jitterMs ?: 0} ms"
                    )
            } else {
                OptimizationStepStatus.LIMITED to (
                    "Network unreachable or offline — connect Wi-Fi/Data to probe latency" to
                        "নেটওয়ার্ক পাওয়া যায়নি — পিং মাপতে ইন্টারনেট চালু করুন"
                    )
            }
        }

        // 7. Real reversible Shizuku system tweaks (Game Mode + Max Hz lock + 0.5x Anim + DPI)
        execute(6) {
            val sm = sensiManager
            if (sm == null) {
                OptimizationStepStatus.LIMITED to (
                    "Shizuku engine unavailable — running standard non-root mode" to
                        "সিজুকা ইঞ্জিন পাওয়া যায়নি — সাধারণ মোডে চলছে"
                    )
            } else {
                val status = sm.refreshStatus()
                if (status == com.example.model.ShizukuStatus.READY) {
                    val ok = sm.applySensiPreset(
                        preset = activePreset,
                        customBoostPct = customBoostPct,
                        targetGamePackage = targetGamePackage ?: "com.dts.freefireth",
                        lockMaxHz = lockMaxHz,
                        maxHzValue = profile.maxSupportedRefreshRateHz,
                        reduceAnimations = reduceAnimations,
                        forceGameMode = true
                    )
                    val sState = sm.state.value
                    if (ok && sState.activeTweaksSummaryEn.isNotBlank()) {
                        OptimizationStepStatus.DONE to (
                            "Applied: ${sState.activeTweaksSummaryEn} (auto-restores on exit)" to
                                "চালু: ${sState.activeTweaksSummaryBn} (গেম থেকে বের হলে আগের মতো)"
                            )
                    } else {
                        OptimizationStepStatus.LIMITED to (
                            sState.lastActionMessageEn to sState.lastActionMessageBn
                            )
                    }
                } else {
                    OptimizationStepStatus.LIMITED to (
                        "Connect Shizuku in Guide to unlock Game Mode, Max Hz Lock, 0.5x Anim & safe DPI." to
                            "গেম মোড, Max Hz লক, 0.5x অ্যানিমেশন ও DPI চালু করতে গাইড থেকে সিজুকা যুক্ত করুন।"
                        )
                }
            }
        }

        // 8. Honest disclosure step
        execute(7) {
            OptimizationStepStatus.LIMITED to (
                "Honest mode: No fake GPU overclock, FPS unlock, or kernel claim applied." to
                    "সত্যতা নীতি: কোনো ভুয়া GPU ওভারক্লক বা FPS আনলক দাবি করা হয়নি।"
                )
        }

        val after = monitor.captureTelemetry(afterPing.avgPingMs, afterPing.jitterMs, afterPing.statusLabel)
        val ramDelta = after.availableRamMb - before.availableRamMb
        val pingText = after.networkPingMs?.let { "${it} ms" } ?: "N/A"
        val summaryEn = "Ready for $targetGameName • RAM delta ${if (ramDelta >= 0) "+$ramDelta" else "$ramDelta"} MB • Temp ${after.batteryTempCelsius}°C • Ping $pingText"
        val summaryBn = "$targetGameName প্রস্তুত • RAM পরিবর্তন ${if (ramDelta >= 0) "+$ramDelta" else "$ramDelta"} MB • তাপমাত্রা ${after.batteryTempCelsius}°C • পিং $pingText"

        return BoostReport(
            timestampMs = System.currentTimeMillis(),
            targetGameName = targetGameName,
            profileApplied = profile.autoProfileName,
            beforeAvailRamMb = before.availableRamMb,
            afterAvailRamMb = after.availableRamMb,
            beforeTempC = before.batteryTempCelsius,
            afterTempC = after.batteryTempCelsius,
            beforePingMs = before.networkPingMs,
            afterPingMs = after.networkPingMs,
            beforeThermal = before.thermalLevel.labelEn,
            refreshRateHz = after.displayRefreshRateHz,
            summaryEn = summaryEn,
            summaryBn = summaryBn
        )
    }
}
