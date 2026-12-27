package com.example.engine

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import com.example.BuildConfig
import com.example.model.SensiPreset
import com.example.model.SensiRuntimeState
import com.example.model.ShizukuStatus
import com.example.shizuku.IShizukuShellService
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku
import kotlin.math.roundToInt

/**
 * Pure sensitivity/DPI math helpers separated for unit testing and UI previewing.
 */
object SensiMath {
    const val MIN_SAFE_DENSITY_DPI = 220
    const val MAX_SAFE_DENSITY_DPI = 640
    const val MAX_BOOST_PERCENT = 20

    fun computeSafeGamingDensity(baseDensityDpi: Int, boostPct: Int): Int {
        val safeBase = baseDensityDpi.coerceIn(MIN_SAFE_DENSITY_DPI, MAX_SAFE_DENSITY_DPI)
        val clampedPct = boostPct.coerceIn(0, MAX_BOOST_PERCENT)
        if (clampedPct <= 0) return safeBase
        val multiplier = 1f - (clampedPct / 100f)
        return (safeBase * multiplier).roundToInt().coerceIn(MIN_SAFE_DENSITY_DPI, safeBase)
    }

    fun estimateSmallestWidthDp(widthPx: Int, heightPx: Int, densityDpi: Int): Int {
        val minDimPx = minOf(widthPx, heightPx).coerceAtLeast(320)
        val safeDpi = densityDpi.coerceAtLeast(160)
        return ((minDimPx * 160f) / safeDpi).roundToInt()
    }

    fun parseWmDensityOutput(output: String, fallbackDpi: Int): Pair<Int, Int?> {
        var physical: Int? = null
        var overrideDpi: Int? = null
        output.lineSequence().forEach { line ->
            val trimmed = line.trim()
            val num = Regex("""(\d+)""").find(trimmed)?.groupValues?.getOrNull(1)?.toIntOrNull()
            if (num != null) {
                when {
                    trimmed.contains("Physical density", ignoreCase = true) -> physical = num
                    trimmed.contains("Override density", ignoreCase = true) -> overrideDpi = num
                }
            }
        }
        return (physical ?: fallbackDpi) to overrideDpi
    }

    fun sanitizePackageName(pkg: String?): String? {
        if (pkg.isNullOrBlank()) return null
        return if (pkg.matches(Regex("^[a-zA-Z0-9._]+$"))) pkg else null
    }

    /**
     * Validates a numeric string returned by `settings get` before storing or re-applying.
     * Returns null when Android outputs "null", blank, or non-numeric garbage.
     */
    fun sanitizeSettingFloat(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty() || trimmed.equals("null", ignoreCase = true)) return null
        val parsed = trimmed.toFloatOrNull() ?: return null
        return if (parsed.isFinite() && parsed >= 0f && parsed <= 240f) trimmed else null
    }
}

/**
 * Real Gaming Sensi & DPI Engine powered by Shizuku (`dev.rikka.shizuku:api:13.1.5`),
 * with automatic restore on game exit and clean non-Shizuku fallbacks.
 */
class ShizukuSensiManager(private val context: Context) {

    companion object {
        const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
        const val SHIZUKU_PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=$SHIZUKU_PACKAGE"
        const val SHIZUKU_GITHUB_RELEASES_URL = "https://github.com/RikkaApps/Shizuku/releases"
        private const val REQUEST_CODE_SHIZUKU = 9104

        private const val BACKUP_PREFS = "ultra_fps_sensi_backup"
        private const val KEY_BACKUP_ACTIVE = "backup_active"
        private const val KEY_BACKUP_OVERRIDE_DPI = "backup_override_dpi"
        private const val KEY_BACKUP_POINTER = "backup_pointer_speed"
        private const val KEY_BACKUP_TOUCH_DELAY = "backup_touch_delay"
        private const val KEY_BACKUP_HZ_SAVED = "backup_hz_saved"
        private const val KEY_BACKUP_PEAK_HZ = "backup_peak_hz"
        private const val KEY_BACKUP_MIN_HZ = "backup_min_hz"
        private const val KEY_BACKUP_ANIM_SAVED = "backup_anim_saved"
        private const val KEY_BACKUP_ANIM_WINDOW = "backup_anim_window"
        private const val KEY_BACKUP_ANIM_TRANSITION = "backup_anim_transition"
        private const val KEY_BACKUP_ANIM_DURATION = "backup_anim_duration"
        private const val KEY_APPLIED_GAME_MODE_PKG = "applied_game_mode_pkg"
    }

    private val dm = context.resources.displayMetrics
    private val initialDensity = dm.densityDpi.coerceIn(SensiMath.MIN_SAFE_DENSITY_DPI, SensiMath.MAX_SAFE_DENSITY_DPI)
    private val initialSw = SensiMath.estimateSmallestWidthDp(dm.widthPixels, dm.heightPixels, initialDensity)

    private val _state = MutableStateFlow(
        SensiRuntimeState(
            shizukuStatus = ShizukuStatus.NOT_INSTALLED,
            activePreset = SensiPreset.OFF,
            isAppliedToSystem = false,
            baseDensityDpi = initialDensity,
            activeDensityDpi = initialDensity,
            currentSmallestWidthDp = initialSw
        )
    )
    val state: StateFlow<SensiRuntimeState> = _state.asStateFlow()

    private val commandMutex = Mutex()
    private var shellService: IShizukuShellService? = null
    private var pendingBindDeferred: CompletableDeferred<IShizukuShellService?>? = null
    private var listenersRegistered = false

    private val userServiceArgs by lazy {
        Shizuku.UserServiceArgs(
            ComponentName(context.packageName, ShizukuShellUserService::class.java.name)
        )
            .daemon(false)
            .processNameSuffix("sensi_service")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)
    }

    private val userServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val stub = IShizukuShellService.Stub.asInterface(service)
            shellService = stub
            pendingBindDeferred?.complete(stub)
            pendingBindDeferred = null
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            shellService = null
        }
    }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        refreshStatus()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        shellService = null
        refreshStatus()
    }

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == REQUEST_CODE_SHIZUKU) {
            val granted = grantResult == PackageManager.PERMISSION_GRANTED
            refreshStatus()
            _state.update {
                it.copy(
                    lastActionMessageEn = if (granted) "Shizuku permission granted!" else "Shizuku permission denied.",
                    lastActionMessageBn = if (granted) "সিজুকা অনুমতি চালু হয়েছে!" else "সিজুকা অনুমতি বাতিল হয়েছে।"
                )
            }
        }
    }

    fun startObserving() {
        if (listenersRegistered) {
            refreshStatus()
            return
        }
        runCatching {
            Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
            Shizuku.addBinderDeadListener(binderDeadListener)
            Shizuku.addRequestPermissionResultListener(permissionListener)
            listenersRegistered = true
        }
        refreshStatus()
    }

    fun refreshStatus(): ShizukuStatus {
        val status = computeStatus()
        _state.update { it.copy(shizukuStatus = status) }
        return status
    }

    private fun computeStatus(): ShizukuStatus {
        val binderAlive = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
        if (binderAlive) {
            val granted = runCatching {
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
            }.getOrDefault(false)
            return if (granted) ShizukuStatus.READY else ShizukuStatus.NEEDS_PERMISSION
        }
        return if (isShizukuInstalled()) {
            ShizukuStatus.INSTALLED_NOT_RUNNING
        } else {
            ShizukuStatus.NOT_INSTALLED
        }
    }

    fun isShizukuInstalled(): Boolean {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(SHIZUKU_PACKAGE, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(SHIZUKU_PACKAGE, 0)
            }
            true
        }.getOrDefault(false)
    }

    fun requestShizukuPermissionOrOpen() {
        val status = refreshStatus()
        when (status) {
            ShizukuStatus.NEEDS_PERMISSION -> {
                runCatching {
                    if (!Shizuku.isPreV11()) {
                        Shizuku.requestPermission(REQUEST_CODE_SHIZUKU)
                    }
                }
            }
            ShizukuStatus.INSTALLED_NOT_RUNNING -> openShizukuAppOrStore()
            ShizukuStatus.NOT_INSTALLED -> openShizukuAppOrStore()
            ShizukuStatus.READY -> {
                _state.update {
                    it.copy(
                        lastActionMessageEn = "Shizuku already connected & ready",
                        lastActionMessageBn = "সিজুকা ইতিমধ্যেই কানেক্টেড আছে"
                    )
                }
            }
        }
    }

    suspend fun applySensiPreset(
        preset: SensiPreset,
        customBoostPct: Int? = null,
        targetGamePackage: String? = null,
        lockMaxHz: Boolean = false,
        maxHzValue: Float = 60f,
        reduceAnimations: Boolean = false,
        forceGameMode: Boolean = false
    ): Boolean = withContext(Dispatchers.IO) {
        if (preset == SensiPreset.OFF && !lockMaxHz && !reduceAnimations && !forceGameMode) {
            return@withContext restoreOriginalSystemSensi()
        }

        val status = refreshStatus()
        if (status != ShizukuStatus.READY) {
            _state.update {
                it.copy(
                    activePreset = preset,
                    isAppliedToSystem = false,
                    activeTweaksSummaryEn = "",
                    activeTweaksSummaryBn = "",
                    lastActionMessageEn = "Preset ${preset.labelEn} saved • Connect Shizuku to apply system boost",
                    lastActionMessageBn = "${preset.labelBn} প্রিসেট সেভ • সিস্টেম বুস্ট চালাতে সিজুকা চালু করুন"
                )
            }
            return@withContext false
        }

        commandMutex.withLock {
            _state.update { it.copy(isApplying = true) }
            val service = getOrBindServiceLocked()
            if (service == null) {
                _state.update {
                    it.copy(
                        isApplying = false,
                        isAppliedToSystem = false,
                        lastActionMessageEn = "Could not bind Shizuku shell service — restart Shizuku",
                        lastActionMessageBn = "সিজুকা সার্ভিস যুক্ত হয়নি — সিজুকা রিস্টার্ট করুন"
                    )
                }
                return@withContext false
            }

            return@withLock runCatching {
                val backupPrefs = context.getSharedPreferences(BACKUP_PREFS, Context.MODE_PRIVATE)
                val currentDm = context.resources.displayMetrics
                val wmOut = service.runCommand("wm density")
                val (physicalDpi, overrideDpi) = SensiMath.parseWmDensityOutput(
                    wmOut,
                    currentDm.densityDpi.coerceIn(SensiMath.MIN_SAFE_DENSITY_DPI, SensiMath.MAX_SAFE_DENSITY_DPI)
                )

                // Capture isFirstApplication BEFORE persisting backup flag!
                val isFirstApplication = !backupPrefs.getBoolean(KEY_BACKUP_ACTIVE, false)
                if (isFirstApplication) {
                    val prevPointer = service.runCommand("settings get system pointer_speed").trim().toIntOrNull() ?: 0
                    val prevTouch = service.runCommand("settings get secure long_press_timeout").trim().toIntOrNull() ?: 400
                    backupPrefs.edit()
                        .putBoolean(KEY_BACKUP_ACTIVE, true)
                        .putInt(KEY_BACKUP_OVERRIDE_DPI, overrideDpi ?: -1)
                        .putInt(KEY_BACKUP_POINTER, prevPointer.coerceIn(-7, 7))
                        .putInt(KEY_BACKUP_TOUCH_DELAY, prevTouch.coerceIn(150, 1500))
                        .commit()
                }

                val boostPct = if (preset == SensiPreset.OFF) {
                    0
                } else {
                    (customBoostPct ?: preset.defaultBoostPct).coerceIn(0, SensiMath.MAX_BOOST_PERCENT)
                }
                val savedOverrideBeforeBoost = backupPrefs.getInt(KEY_BACKUP_OVERRIDE_DPI, -1)
                val baseForCalc = when {
                    isFirstApplication -> overrideDpi ?: physicalDpi
                    savedOverrideBeforeBoost > 0 -> savedOverrideBeforeBoost
                    else -> physicalDpi
                }
                val targetDensity = if (boostPct > 0) {
                    SensiMath.computeSafeGamingDensity(baseForCalc, boostPct)
                } else {
                    baseForCalc
                }

                val tweaksEn = mutableListOf<String>()
                val tweaksBn = mutableListOf<String>()

                // Apply DPI / touch only when boost > 0 (avoids unnecessary SurfaceFlinger resize)
                if (boostPct > 0) {
                    if (overrideDpi != targetDensity) {
                        service.runCommand("wm density $targetDensity")
                    }
                    service.runCommand("settings put system pointer_speed ${preset.pointerSpeed.coerceIn(-7, 7)}")
                    service.runCommand("settings put secure long_press_timeout ${preset.touchDelayMs.coerceIn(150, 600)}")
                    tweaksEn.add("DPI $targetDensity")
                    tweaksBn.add("DPI $targetDensity")
                }

                // Reversible High Refresh Rate lock (90Hz / 120Hz / 144Hz)
                val shouldLockHz = lockMaxHz && maxHzValue >= 89f
                if (shouldLockHz) {
                    if (!backupPrefs.getBoolean(KEY_BACKUP_HZ_SAVED, false)) {
                        val prevPeak = SensiMath.sanitizeSettingFloat(service.runCommand("settings get system peak_refresh_rate")) ?: ""
                        val prevMin = SensiMath.sanitizeSettingFloat(service.runCommand("settings get system min_refresh_rate")) ?: ""
                        backupPrefs.edit()
                            .putBoolean(KEY_BACKUP_HZ_SAVED, true)
                            .putString(KEY_BACKUP_PEAK_HZ, prevPeak)
                            .putString(KEY_BACKUP_MIN_HZ, prevMin)
                            .commit()
                    }
                    val hzTarget = "${maxHzValue.roundToInt()}.0"
                    service.runCommand("settings put system peak_refresh_rate $hzTarget")
                    service.runCommand("settings put system min_refresh_rate $hzTarget")
                    tweaksEn.add("${maxHzValue.roundToInt()}Hz Lock")
                    tweaksBn.add("${maxHzValue.roundToInt()}Hz লক")
                } else if (backupPrefs.getBoolean(KEY_BACKUP_HZ_SAVED, false)) {
                    restoreRefreshRateLocked(service, backupPrefs)
                }

                // Reversible 0.5x snappy animation scale (reduces UI transition latency)
                if (reduceAnimations) {
                    if (!backupPrefs.getBoolean(KEY_BACKUP_ANIM_SAVED, false)) {
                        val prevWin = SensiMath.sanitizeSettingFloat(service.runCommand("settings get global window_animation_scale")) ?: "1.0"
                        val prevTrans = SensiMath.sanitizeSettingFloat(service.runCommand("settings get global transition_animation_scale")) ?: "1.0"
                        val prevDur = SensiMath.sanitizeSettingFloat(service.runCommand("settings get global animator_duration_scale")) ?: "1.0"
                        backupPrefs.edit()
                            .putBoolean(KEY_BACKUP_ANIM_SAVED, true)
                            .putString(KEY_BACKUP_ANIM_WINDOW, prevWin)
                            .putString(KEY_BACKUP_ANIM_TRANSITION, prevTrans)
                            .putString(KEY_BACKUP_ANIM_DURATION, prevDur)
                            .commit()
                    }
                    service.runCommand("settings put global window_animation_scale 0.5")
                    service.runCommand("settings put global transition_animation_scale 0.5")
                    service.runCommand("settings put global animator_duration_scale 0.5")
                    tweaksEn.add("0.5x Anim")
                    tweaksBn.add("0.5x অ্যানিম")
                } else if (backupPrefs.getBoolean(KEY_BACKUP_ANIM_SAVED, false)) {
                    restoreAnimationScalesLocked(service, backupPrefs)
                }

                // Android 12+ Game Mode performance boost
                val sanitizedPkg = SensiMath.sanitizePackageName(targetGamePackage)
                val lastGameModePkg = backupPrefs.getString(KEY_APPLIED_GAME_MODE_PKG, null)
                if (sanitizedPkg != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (isFirstApplication || forceGameMode || lastGameModePkg != sanitizedPkg) {
                        service.runCommand("cmd game mode performance $sanitizedPkg")
                        backupPrefs.edit().putString(KEY_APPLIED_GAME_MODE_PKG, sanitizedPkg).commit()
                    }
                    tweaksEn.add("Game Mode")
                    tweaksBn.add("গেম মোড")
                }

                val newSw = SensiMath.estimateSmallestWidthDp(
                    currentDm.widthPixels,
                    currentDm.heightPixels,
                    targetDensity
                )
                val summaryEn = tweaksEn.joinToString(" • ")
                val summaryBn = tweaksBn.joinToString(" • ")
                _state.update {
                    it.copy(
                        shizukuStatus = ShizukuStatus.READY,
                        activePreset = preset,
                        isAppliedToSystem = true,
                        baseDensityDpi = physicalDpi,
                        activeDensityDpi = targetDensity,
                        currentSmallestWidthDp = newSw,
                        isApplying = false,
                        activeTweaksSummaryEn = summaryEn,
                        activeTweaksSummaryBn = summaryBn,
                        lastActionMessageEn = if (boostPct > 0) {
                            "${preset.labelEn} (+$boostPct%) • $summaryEn"
                        } else {
                            "Boost active • $summaryEn"
                        },
                        lastActionMessageBn = if (boostPct > 0) {
                            "${preset.labelBn} (+$boostPct%) • $summaryBn"
                        } else {
                            "বুস্ট চালু • $summaryBn"
                        }
                    )
                }
                true
            }.getOrElse { err ->
                _state.update {
                    it.copy(
                        isApplying = false,
                        lastActionMessageEn = "Sensi failed: ${err.message ?: "error"}",
                        lastActionMessageBn = "সেন্সি প্রয়োগ ব্যর্থ: ${err.message ?: "ত্রুটি"}"
                    )
                }
                false
            }
        }
    }

    private fun restoreRefreshRateLocked(
        service: IShizukuShellService,
        backupPrefs: android.content.SharedPreferences
    ) {
        val prevPeak = backupPrefs.getString(KEY_BACKUP_PEAK_HZ, "").orEmpty()
        val prevMin = backupPrefs.getString(KEY_BACKUP_MIN_HZ, "").orEmpty()
        if (prevPeak.isNotEmpty()) {
            service.runCommand("settings put system peak_refresh_rate $prevPeak")
        } else {
            service.runCommand("settings delete system peak_refresh_rate")
        }
        if (prevMin.isNotEmpty()) {
            service.runCommand("settings put system min_refresh_rate $prevMin")
        } else {
            service.runCommand("settings delete system min_refresh_rate")
        }
        backupPrefs.edit()
            .putBoolean(KEY_BACKUP_HZ_SAVED, false)
            .remove(KEY_BACKUP_PEAK_HZ)
            .remove(KEY_BACKUP_MIN_HZ)
            .apply()
    }

    private fun restoreAnimationScalesLocked(
        service: IShizukuShellService,
        backupPrefs: android.content.SharedPreferences
    ) {
        val prevWin = backupPrefs.getString(KEY_BACKUP_ANIM_WINDOW, "1.0").orEmpty().ifBlank { "1.0" }
        val prevTrans = backupPrefs.getString(KEY_BACKUP_ANIM_TRANSITION, "1.0").orEmpty().ifBlank { "1.0" }
        val prevDur = backupPrefs.getString(KEY_BACKUP_ANIM_DURATION, "1.0").orEmpty().ifBlank { "1.0" }
        service.runCommand("settings put global window_animation_scale $prevWin")
        service.runCommand("settings put global transition_animation_scale $prevTrans")
        service.runCommand("settings put global animator_duration_scale $prevDur")
        backupPrefs.edit()
            .putBoolean(KEY_BACKUP_ANIM_SAVED, false)
            .remove(KEY_BACKUP_ANIM_WINDOW)
            .remove(KEY_BACKUP_ANIM_TRANSITION)
            .remove(KEY_BACKUP_ANIM_DURATION)
            .apply()
    }

    suspend fun restoreOriginalSystemSensi(forceResetDensity: Boolean = false): Boolean = withContext(Dispatchers.IO) {
        val status = refreshStatus()
        if (status != ShizukuStatus.READY) {
            _state.update {
                it.copy(
                    isAppliedToSystem = false,
                    activePreset = SensiPreset.OFF,
                    lastActionMessageEn = "Standby (Shizuku not connected)",
                    lastActionMessageBn = "স্ট্যান্ডবাই (সিজুকা চালু নেই)"
                )
            }
            return@withContext false
        }

        commandMutex.withLock {
            _state.update { it.copy(isApplying = true) }
            val service = getOrBindServiceLocked()
            if (service == null) {
                _state.update { it.copy(isApplying = false) }
                return@withContext false
            }

            return@withLock runCatching {
                val backupPrefs = context.getSharedPreferences(BACKUP_PREFS, Context.MODE_PRIVATE)
                val hadBackup = backupPrefs.getBoolean(KEY_BACKUP_ACTIVE, false)
                val prevOverride = backupPrefs.getInt(KEY_BACKUP_OVERRIDE_DPI, -1)
                val prevPointer = backupPrefs.getInt(KEY_BACKUP_POINTER, 0).coerceIn(-7, 7)
                val prevTouch = backupPrefs.getInt(KEY_BACKUP_TOUCH_DELAY, 400).coerceIn(150, 1500)

                if (forceResetDensity || prevOverride <= 0) {
                    service.runCommand("wm density reset")
                } else {
                    service.runCommand("wm density $prevOverride")
                }

                if (hadBackup || forceResetDensity) {
                    service.runCommand("settings put system pointer_speed $prevPointer")
                    service.runCommand("settings put secure long_press_timeout $prevTouch")
                }

                if (backupPrefs.getBoolean(KEY_BACKUP_HZ_SAVED, false)) {
                    restoreRefreshRateLocked(service, backupPrefs)
                } else if (forceResetDensity) {
                    service.runCommand("settings delete system peak_refresh_rate")
                    service.runCommand("settings delete system min_refresh_rate")
                }

                if (backupPrefs.getBoolean(KEY_BACKUP_ANIM_SAVED, false)) {
                    restoreAnimationScalesLocked(service, backupPrefs)
                } else if (forceResetDensity) {
                    service.runCommand("settings put global window_animation_scale 1.0")
                    service.runCommand("settings put global transition_animation_scale 1.0")
                    service.runCommand("settings put global animator_duration_scale 1.0")
                }

                backupPrefs.edit().clear().apply()

                val wmOut = service.runCommand("wm density")
                val currentDm = context.resources.displayMetrics
                val (physicalDpi, _) = SensiMath.parseWmDensityOutput(wmOut, initialDensity)
                val restoredSw = SensiMath.estimateSmallestWidthDp(
                    currentDm.widthPixels,
                    currentDm.heightPixels,
                    physicalDpi
                )

                _state.update {
                    it.copy(
                        shizukuStatus = ShizukuStatus.READY,
                        activePreset = SensiPreset.OFF,
                        isAppliedToSystem = false,
                        baseDensityDpi = physicalDpi,
                        activeDensityDpi = physicalDpi,
                        currentSmallestWidthDp = restoredSw,
                        isApplying = false,
                        activeTweaksSummaryEn = "",
                        activeTweaksSummaryBn = "",
                        lastActionMessageEn = "Original DPI ($physicalDpi), Hz & animations restored",
                        lastActionMessageBn = "আসল DPI ($physicalDpi), Hz ও অ্যানিমেশন ফিরে এসেছে"
                    )
                }
                true
            }.getOrElse {
                _state.update { it.copy(isApplying = false) }
                false
            }
        }
    }

    private suspend fun getOrBindServiceLocked(): IShizukuShellService? {
        val current = shellService
        if (current != null && current.asBinder().pingBinder()) {
            return current
        }
        val deferred = CompletableDeferred<IShizukuShellService?>()
        pendingBindDeferred = deferred
        val boundOk = runCatching {
            Shizuku.bindUserService(userServiceArgs, userServiceConnection)
            true
        }.getOrDefault(false)
        if (!boundOk) {
            pendingBindDeferred = null
            return null
        }
        return withTimeoutOrNull(3_800L) {
            deferred.await()
        }
    }

    fun openShizukuAppOrStore() {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(SHIZUKU_PACKAGE)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (launchIntent != null) {
            val started = runCatching { context.startActivity(launchIntent); true }.getOrDefault(false)
            if (started) return
        }
        openUrl(SHIZUKU_PLAY_STORE_URL)
    }

    fun openShizukuPlayStore() = openUrl(SHIZUKU_PLAY_STORE_URL)

    fun openShizukuGitHubReleases() = openUrl(SHIZUKU_GITHUB_RELEASES_URL)

    private fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}
