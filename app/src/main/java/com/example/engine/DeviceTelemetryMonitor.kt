package com.example.engine

import android.app.ActivityManager
import android.app.GameManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.view.Choreographer
import android.view.Display
import android.view.Window
import android.view.WindowManager
import com.example.model.DeviceProfile
import com.example.model.LiveTelemetry
import com.example.model.RefreshRateDiagnostic
import com.example.model.ThermalLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.RandomAccessFile
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.math.abs
import kotlin.math.roundToInt

class DeviceTelemetryMonitor(private val context: Context) {

    private var lastCpuTotal: Long = 0L
    private var lastCpuIdle: Long = 0L

    // Real Choreographer frame tracking (measures ULTRA FPS app UI / HUD overlay frames transparently)
    private var lastFrameTimeNs: Long = 0L
    private var frameCountWindow: Int = 0
    private var droppedFramesWindow: Int = 0
    private var windowStartNs: Long = 0L
    @Volatile var latestAppFps: Float = 0f
        private set
    @Volatile var latestFrameTimeMs: Float = 0f
        private set
    @Volatile var latestDroppedFrames: Int = 0
        private set
    @Volatile private var isChoreographerActive: Boolean = false
    private val activeFrameConsumers = mutableSetOf<String>()

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!isChoreographerActive) return
            if (windowStartNs == 0L) windowStartNs = frameTimeNanos
            if (lastFrameTimeNs != 0L) {
                val deltaNs = frameTimeNanos - lastFrameTimeNs
                val deltaMs = deltaNs / 1_000_000f
                if (deltaMs > 0f && deltaMs < 1000f) {
                    latestFrameTimeMs = deltaMs
                    val targetBudgetMs = (1000f / getCurrentRefreshRateHz().coerceAtLeast(30f)) * 1.45f
                    if (deltaMs > targetBudgetMs) {
                        droppedFramesWindow++
                    }
                }
            }
            lastFrameTimeNs = frameTimeNanos
            frameCountWindow++

            val elapsedSec = (frameTimeNanos - windowStartNs) / 1_000_000_000f
            if (elapsedSec >= 0.75f) {
                latestAppFps = (frameCountWindow / elapsedSec).coerceIn(0f, 240f)
                latestDroppedFrames = droppedFramesWindow
                frameCountWindow = 0
                droppedFramesWindow = 0
                windowStartNs = frameTimeNanos
            }
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    fun startFrameMonitoring(consumerId: String = "main_app") {
        synchronized(activeFrameConsumers) {
            activeFrameConsumers.add(consumerId)
        }
        if (isChoreographerActive) return
        isChoreographerActive = true
        windowStartNs = 0L
        lastFrameTimeNs = 0L
        frameCountWindow = 0
        droppedFramesWindow = 0
        try {
            Choreographer.getInstance().postFrameCallback(frameCallback)
        } catch (_: Exception) {
            isChoreographerActive = false
        }
    }

    fun stopFrameMonitoring(consumerId: String = "main_app") {
        val shouldStop = synchronized(activeFrameConsumers) {
            activeFrameConsumers.remove(consumerId)
            activeFrameConsumers.isEmpty()
        }
        if (!shouldStop) return
        isChoreographerActive = false
        try {
            Choreographer.getInstance().removeFrameCallback(frameCallback)
        } catch (_: Exception) {
        }
    }

    fun getCurrentRefreshRateHz(): Float {
        return try {
            val dm = context.getSystemService(DisplayManager::class.java)
            dm?.getDisplay(Display.DEFAULT_DISPLAY)?.refreshRate ?: 60f
        } catch (_: Exception) {
            60f
        }
    }

    fun getSupportedRefreshRates(): List<Float> {
        return try {
            val dm = context.getSystemService(DisplayManager::class.java)
            val display = dm?.getDisplay(Display.DEFAULT_DISPLAY) ?: return listOf(60f)
            display.supportedModes
                .map { (it.refreshRate * 10f).roundToInt() / 10f }
                .distinct()
                .sorted()
                .ifEmpty { listOf(display.refreshRate) }
        } catch (_: Exception) {
            listOf(60f)
        }
    }

    /**
     * Picks the highest supported refresh rate matching the display's native resolution
     * so we never accidentally downgrade screen resolution while requesting 120Hz/144Hz.
     */
    fun getHighestRefreshRateMode(): Display.Mode? {
        return try {
            val dm = context.getSystemService(DisplayManager::class.java)
            val display = dm?.getDisplay(Display.DEFAULT_DISPLAY) ?: return null
            val active = display.mode ?: return null
            val sameResModes = display.supportedModes.filter {
                it.physicalWidth == active.physicalWidth && it.physicalHeight == active.physicalHeight
            }
            sameResModes.maxByOrNull { it.refreshRate }
                ?: display.supportedModes.maxByOrNull { it.refreshRate }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Requests highest supported refresh rate on the given Activity Window using official Android API.
     * Note: Android OS/OEM Power Save Mode or thermal throttling may override this request.
     */
    fun applyWindowRefreshRate(window: Window?, requestMax: Boolean): Float {
        if (window == null) return getCurrentRefreshRateHz()
        return try {
            val attrs = window.attributes
            if (requestMax) {
                val best = getHighestRefreshRateMode()
                if (best != null) {
                    attrs.preferredDisplayModeId = best.modeId
                    attrs.preferredRefreshRate = best.refreshRate
                } else {
                    val maxHz = getSupportedRefreshRates().maxOrNull() ?: 60f
                    attrs.preferredRefreshRate = maxHz
                }
            } else {
                attrs.preferredDisplayModeId = 0
                attrs.preferredRefreshRate = 0f
            }
            window.attributes = attrs
            if (requestMax) {
                getHighestRefreshRateMode()?.refreshRate ?: getCurrentRefreshRateHz()
            } else {
                getCurrentRefreshRateHz()
            }
        } catch (_: Exception) {
            getCurrentRefreshRateHz()
        }
    }

    fun restoreWindowRefreshRate(window: Window?) {
        applyWindowRefreshRate(window, requestMax = false)
    }

    fun isPowerSaveMode(): Boolean {
        return try {
            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            pm.isPowerSaveMode
        } catch (_: Exception) {
            false
        }
    }

    fun diagnoseRefreshRate(
        currentHz: Float = getCurrentRefreshRateHz(),
        supportedRates: List<Float> = getSupportedRefreshRates(),
        powerSave: Boolean = isPowerSaveMode(),
        thermalLevel: ThermalLevel = readThermalInfo().first
    ): RefreshRateDiagnostic {
        val maxHz = supportedRates.maxOrNull() ?: currentHz
        val isThermalThrottled = thermalLevel == ThermalLevel.MODERATE ||
            thermalLevel == ThermalLevel.SEVERE ||
            thermalLevel == ThermalLevel.CRITICAL
        val isHighActive = currentHz >= (maxHz - 2f) && maxHz >= 89f

        val (headEn, headBn, reasonEn, reasonBn) = when {
            powerSave -> listOf(
                "Battery Saver Limiting FPS",
                "ব্যাটারি সেভার FPS কমাচ্ছে",
                "Power Save Mode is ON — Android commonly locks 120/140Hz displays down to 60Hz and throttles CPU.",
                "ব্যাটারি সেভার চালু থাকায় অ্যান্ড্রয়েড 120/140Hz স্ক্রিনকে 60Hz-এ নামিয়ে ও CPU স্লো করে রাখে।"
            )
            isThermalThrottled -> listOf(
                "Thermal Throttling Detected",
                "তাপমাত্রায় স্পিড কমছে",
                "Device heat (${thermalLevel.labelEn}) is causing OEM firmware to drop refresh rate and clock speeds.",
                "তাপমাত্রা বেশি (${thermalLevel.labelBn}) হওয়ায় সিস্টেম রিফ্রেশ রেট ও ক্লক স্পিড কমিয়ে দিচ্ছে।"
            )
            maxHz >= 89f && currentHz < (maxHz - 2f) -> listOf(
                "Running ${currentHz.toInt()} Hz on ${maxHz.toInt()} Hz Screen",
                "${maxHz.toInt()} Hz স্ক্রিনে চলছে ${currentHz.toInt()} Hz",
                "Your panel supports ${maxHz.toInt()} Hz. Enable High Refresh Rate in Display Settings or per-game settings; games can also cap FPS internally.",
                "আপনার ডিসপ্লে ${maxHz.toInt()} Hz সমর্থিত। ডিসপ্লে সেটিংসে হাই রিফ্রেশ রেট চালু করুন; কিছু গেম নিজেও FPS সীমিত রাখে।"
            )
            maxHz >= 89f -> listOf(
                "High Refresh Active (${currentHz.toInt()} Hz)",
                "হাই রিফ্রেশ সক্রিয় (${currentHz.toInt()} Hz)",
                "Display is at peak ${currentHz.toInt()} Hz. If a game feels slow, check in-game Graphics/FPS cap or heavy background apps.",
                "ডিসপ্লে সর্বোচ্চ ${currentHz.toInt()} Hz-এ চলছে। তবুও ল্যাগ হলে গেমের ভেতরের FPS সেটিংস ও ব্যাকগ্রাউন্ড অ্যাপ চেক করুন।"
            )
            else -> listOf(
                "Standard ${currentHz.toInt()} Hz Panel",
                "স্ট্যান্ডার্ড ${currentHz.toInt()} Hz ডিসপ্লে",
                "Hardware supports up to ${maxHz.toInt()} Hz. Keep device cool and RAM clear for consistent frame pacing.",
                "ডিসপ্লে সর্বোচ্চ ${maxHz.toInt()} Hz সমর্থিত। স্থির ফ্রেম পেতে ফোন ঠান্ডা ও RAM ফাঁকা রাখুন।"
            )
        }

        return RefreshRateDiagnostic(
            currentHz = currentHz,
            maxSupportedHz = maxHz,
            supportedRates = supportedRates,
            isPowerSaveMode = powerSave,
            isThermalThrottled = isThermalThrottled,
            isHighRefreshActive = isHighActive,
            headlineEn = headEn,
            headlineBn = headBn,
            reasonEn = reasonEn,
            reasonBn = reasonBn
        )
    }

    fun readDeviceProfile(): DeviceProfile {
        val memInfo = ActivityManager.MemoryInfo()
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        am.getMemoryInfo(memInfo)
        val totalRamMb = memInfo.totalMem / (1024L * 1024L)
        val supportedRates = getSupportedRefreshRates()
        val maxRate = supportedRates.maxOrNull() ?: getCurrentRefreshRateHz()
        val soc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Build.SOC_MODEL.takeIf { it.isNotBlank() && it != Build.UNKNOWN } ?: Build.HARDWARE
        } else {
            Build.HARDWARE
        }
        val gameManagerSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        val gameModeLabel = if (gameManagerSupported) {
            readGameModeLabel()
        } else {
            "API 31+ required"
        }

        val isHighEnd = totalRamMb >= 7000L && maxRate >= 90f
        val profileEn = when {
            isHighEnd -> "Esports Max Safe"
            totalRamMb >= 4500L -> "Balanced Arena"
            else -> "Low-RAM Stability"
        }
        val profileBn = when {
            isHighEnd -> "ইস্পোর্টস ম্যাক্স সেফ"
            totalRamMb >= 4500L -> "ব্যালেন্সড অ্যারেনা"
            else -> "লো-র‍্যাম স্টেবিলিটি"
        }

        return DeviceProfile(
            manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() },
            model = Build.MODEL,
            deviceName = Build.DEVICE,
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            sdkInt = Build.VERSION.SDK_INT,
            socInfo = soc,
            abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "Unknown",
            cpuCores = Runtime.getRuntime().availableProcessors(),
            totalRamMb = totalRamMb,
            currentRefreshRateHz = getCurrentRefreshRateHz(),
            maxSupportedRefreshRateHz = maxRate,
            supportedRefreshRates = supportedRates,
            gameManagerSupported = gameManagerSupported,
            gameModeLabel = gameModeLabel,
            thermalApiSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q,
            isHighEndPreset = isHighEnd,
            autoProfileName = profileEn,
            autoProfileNameBn = profileBn
        )
    }

    private fun readGameModeLabel(): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return "Unsupported"
        return try {
            val gm = context.getSystemService(GameManager::class.java)
            when (gm?.gameMode) {
                GameManager.GAME_MODE_PERFORMANCE -> "Performance"
                GameManager.GAME_MODE_BATTERY -> "Battery Saver"
                GameManager.GAME_MODE_STANDARD -> "Standard"
                else -> "System Default"
            }
        } catch (_: Exception) {
            "OEM Managed"
        }
    }

    fun captureTelemetry(
        lastPingMs: Int? = null,
        lastJitterMs: Int? = null,
        lastNetworkStatus: String = "Tap probe to test"
    ): LiveTelemetry {
        val memInfo = ActivityManager.MemoryInfo()
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        am.getMemoryInfo(memInfo)

        val totalMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
        val availMb = memInfo.availMem / (1024L * 1024L)
        val usedMb = (totalMb - availMb).coerceAtLeast(0L)
        val ramPct = ((usedMb * 100f) / totalMb).roundToInt().coerceIn(0, 100)

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val rawTemp = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val tempC = rawTemp / 10f
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) ?: 0
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100)?.coerceAtLeast(1) ?: 100
        val batteryPct = (level * 100) / scale
        val voltage = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val (thermalLevel, headroom) = readThermalInfo()
        val cpuPct = readCpuUsageBestEffort()
        val netType = readNetworkType()
        val currentHz = getCurrentRefreshRateHz()
        val maxHz = getSupportedRefreshRates().maxOrNull() ?: currentHz
        val powerSave = isPowerSaveMode()

        return LiveTelemetry(
            timestampMs = System.currentTimeMillis(),
            appUiFps = latestAppFps,
            frameTimeMs = latestFrameTimeMs,
            droppedFrames = latestDroppedFrames,
            totalRamMb = totalMb,
            availableRamMb = availMb,
            usedRamMb = usedMb,
            ramUsagePercent = ramPct,
            cpuUsagePercent = cpuPct,
            cpuAccessNote = if (cpuPct != null) "Kernel /proc/stat" else "OS Restricted (Android 8+ SELinux)",
            gpuUsageNote = "Vendor Restricted (No public Android API)",
            batteryLevel = batteryPct,
            batteryTempCelsius = tempC,
            batteryVoltageMv = voltage,
            isCharging = isCharging,
            isPowerSaveMode = powerSave,
            displayRefreshRateHz = currentHz,
            maxRefreshRateHz = maxHz,
            thermalLevel = thermalLevel,
            thermalHeadroom = headroom,
            networkType = netType,
            networkPingMs = lastPingMs,
            networkJitterMs = lastJitterMs,
            networkStatus = lastNetworkStatus
        )
    }

    private fun readThermalInfo(): Pair<ThermalLevel, Float?> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return ThermalLevel.UNSUPPORTED to null
        }
        return try {
            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            val level = when (pm.currentThermalStatus) {
                PowerManager.THERMAL_STATUS_NONE -> ThermalLevel.NORMAL
                PowerManager.THERMAL_STATUS_LIGHT -> ThermalLevel.LIGHT
                PowerManager.THERMAL_STATUS_MODERATE -> ThermalLevel.MODERATE
                PowerManager.THERMAL_STATUS_SEVERE -> ThermalLevel.SEVERE
                PowerManager.THERMAL_STATUS_CRITICAL,
                PowerManager.THERMAL_STATUS_EMERGENCY,
                PowerManager.THERMAL_STATUS_SHUTDOWN -> ThermalLevel.CRITICAL
                else -> ThermalLevel.NORMAL
            }
            val headroom = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val raw = pm.getThermalHeadroom(10)
                if (raw.isNaN() || raw < 0f) null else raw
            } else {
                null
            }
            level to headroom
        } catch (_: Exception) {
            ThermalLevel.UNSUPPORTED to null
        }
    }

    private fun readCpuUsageBestEffort(): Int? {
        return try {
            RandomAccessFile("/proc/stat", "r").use { reader ->
                val line = reader.readLine() ?: return null
                val tokens = line.trim().split(Regex("\\s+"))
                if (tokens.size < 5) return null
                val user = tokens[1].toLong()
                val nice = tokens[2].toLong()
                val system = tokens[3].toLong()
                val idle = tokens[4].toLong()
                val iowait = tokens.getOrNull(5)?.toLongOrNull() ?: 0L
                val irq = tokens.getOrNull(6)?.toLongOrNull() ?: 0L
                val softirq = tokens.getOrNull(7)?.toLongOrNull() ?: 0L
                val total = user + nice + system + idle + iowait + irq + softirq
                val totalIdle = idle + iowait

                if (lastCpuTotal == 0L) {
                    lastCpuTotal = total
                    lastCpuIdle = totalIdle
                    return null
                }
                val diffTotal = total - lastCpuTotal
                val diffIdle = totalIdle - lastCpuIdle
                lastCpuTotal = total
                lastCpuIdle = totalIdle
                if (diffTotal <= 0L) return null
                (((diffTotal - diffIdle) * 100f) / diffTotal).roundToInt().coerceIn(0, 100)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun readNetworkType(): String {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork ?: return "Offline"
            val caps = cm.getNetworkCapabilities(network) ?: return "Offline"
            when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Data"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
                else -> "Connected"
            }
        } catch (_: Exception) {
            "Unknown"
        }
    }

    data class PingResult(
        val avgPingMs: Int?,
        val jitterMs: Int?,
        val statusLabel: String
    )

    suspend fun measureNetworkLatency(samples: Int = 3): PingResult = withContext(Dispatchers.IO) {
        val targets = listOf("1.1.1.1" to 443, "8.8.8.8" to 443)
        val times = mutableListOf<Int>()
        for (i in 0 until samples) {
            val target = targets[i % targets.size]
            val elapsed = runCatching {
                val start = System.nanoTime()
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(target.first, target.second), 1800)
                }
                ((System.nanoTime() - start) / 1_000_000L).toInt()
            }.getOrNull()
            if (elapsed != null) times.add(elapsed)
        }
        if (times.isEmpty()) {
            return@withContext PingResult(null, null, "Offline / Blocked")
        }
        val avg = times.average().roundToInt()
        val jitter = if (times.size > 1) {
            times.zipWithNext { a, b -> abs(a - b) }.average().roundToInt()
        } else {
            0
        }
        val quality = when {
            avg <= 45 -> "Ultra Low"
            avg <= 85 -> "Stable"
            avg <= 140 -> "Moderate"
            else -> "High Ping"
        }
        PingResult(avg, jitter, quality)
    }
}
