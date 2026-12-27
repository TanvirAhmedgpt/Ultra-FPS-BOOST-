package com.example.model

enum class LanguageMode(val label: String) {
    MIXED("বাংলা + EN"),
    ENGLISH("English"),
    BANGLA("বাংলা")
}

enum class ThermalLevel(val labelEn: String, val labelBn: String) {
    NORMAL("Optimal", "স্বাভাবিক"),
    LIGHT("Warm", "সামান্য গরম"),
    MODERATE("Moderate", "মাঝারি তাপ"),
    SEVERE("High Heat", "উচ্চ তাপ"),
    CRITICAL("Critical", "অতিরিক্ত তাপ"),
    UNSUPPORTED("N/A", "অসমর্থিত")
}

data class DeviceProfile(
    val manufacturer: String,
    val model: String,
    val deviceName: String,
    val androidVersion: String,
    val sdkInt: Int,
    val socInfo: String,
    val abi: String,
    val cpuCores: Int,
    val totalRamMb: Long,
    val currentRefreshRateHz: Float,
    val maxSupportedRefreshRateHz: Float,
    val supportedRefreshRates: List<Float>,
    val gameManagerSupported: Boolean,
    val gameModeLabel: String,
    val thermalApiSupported: Boolean,
    val isHighEndPreset: Boolean,
    val autoProfileName: String,
    val autoProfileNameBn: String
)

enum class FloatingPanelMode {
    EXPANDED,
    MINIMIZED_BUBBLE,
    HIDDEN
}

data class RefreshRateDiagnostic(
    val currentHz: Float,
    val maxSupportedHz: Float,
    val supportedRates: List<Float>,
    val isPowerSaveMode: Boolean,
    val isThermalThrottled: Boolean,
    val isHighRefreshActive: Boolean,
    val headlineEn: String,
    val headlineBn: String,
    val reasonEn: String,
    val reasonBn: String
)

enum class DeviceTier(val labelEn: String, val labelBn: String) {
    LOW("Low-End Lite", "লো-ডিভাইস লাইট"),
    MID("Mid-Range Balanced", "মিড-রেঞ্জ ব্যালেন্সড"),
    HIGH("High-End Pro", "হাই-এন্ড প্রো"),
    FLAGSHIP("Flagship Max", "ফ্ল্যাগশিপ ম্যাক্স")
}

data class AdaptiveTuningPlan(
    val tier: DeviceTier,
    val watcherPollMs: Long,
    val uiTelemetryPollMs: Long,
    val lowOverheadMode: Boolean,
    val targetFrameBudgetNs: Long,
    val recommendedGraphicsEn: String,
    val recommendedGraphicsBn: String,
    val recommendedFpsEn: String,
    val recommendedFpsBn: String,
    val recommendedSensitivity: String,
    val recommendedFireButton: String,
    val strategyNoteEn: String,
    val strategyNoteBn: String
)

enum class CrosshairStyle(val label: String) {
    DOT("Dot"),
    CROSS("Cross"),
    RING("Ring"),
    PRECISION("T-Aim")
}

enum class CrosshairColor(val label: String, val argb: Long) {
    CYAN("Cyan", 0xFF00E5FF),
    EMERALD("Green", 0xFF00E676),
    RED("Red", 0xFFFF3D5A),
    AMBER("Gold", 0xFFFFC107)
}

data class BoostSessionState(
    val isBoostActive: Boolean = false,
    val activeGamePackage: String? = null,
    val activeGameName: String? = null,
    val activeProfileName: String = "Standby",
    val activeProfileNameBn: String = "স্ট্যান্ডবাই",
    val isFreeFireProfileActive: Boolean = false,
    val panelMode: FloatingPanelMode = FloatingPanelMode.HIDDEN,
    val startedAtMs: Long = 0L,
    val requestedMaxRefreshRate: Boolean = false,
    val systemRefreshApplied: Boolean = false,
    val autoDndApplied: Boolean = false,
    val sustainedPerformanceRequested: Boolean = false,
    val performanceHintActive: Boolean = false,
    val statusMessageEn: String = "Boost OFF • Settings safe",
    val statusMessageBn: String = "বুস্ট বন্ধ • সেটিংস স্বাভাবিক"
)

data class LiveTelemetry(
    val timestampMs: Long = System.currentTimeMillis(),
    val appUiFps: Float = 0f,
    val frameTimeMs: Float = 0f,
    val droppedFrames: Int = 0,
    val totalRamMb: Long = 0L,
    val availableRamMb: Long = 0L,
    val usedRamMb: Long = 0L,
    val ramUsagePercent: Int = 0,
    val cpuUsagePercent: Int? = null,
    val cpuAccessNote: String = "OS Restricted (Android 8+)",
    val gpuUsageNote: String = "Hardware Restricted (No Public API)",
    val batteryLevel: Int = 0,
    val batteryTempCelsius: Float = 0f,
    val batteryVoltageMv: Int = 0,
    val isCharging: Boolean = false,
    val isPowerSaveMode: Boolean = false,
    val displayRefreshRateHz: Float = 60f,
    val maxRefreshRateHz: Float = 60f,
    val thermalLevel: ThermalLevel = ThermalLevel.UNSUPPORTED,
    val thermalHeadroom: Float? = null,
    val networkType: String = "Checking...",
    val networkPingMs: Int? = null,
    val networkJitterMs: Int? = null,
    val networkStatus: String = "Not tested"
)

enum class OptimizationStepStatus {
    PENDING,
    RUNNING,
    DONE,
    LIMITED
}

data class OptimizationStep(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val detailEn: String,
    val detailBn: String,
    val status: OptimizationStepStatus = OptimizationStepStatus.PENDING,
    val isSupported: Boolean = true
)

data class BoostReport(
    val id: Long = 0L,
    val timestampMs: Long,
    val targetGameName: String,
    val profileApplied: String,
    val beforeAvailRamMb: Long,
    val afterAvailRamMb: Long,
    val beforeTempC: Float,
    val afterTempC: Float,
    val beforePingMs: Int?,
    val afterPingMs: Int?,
    val beforeThermal: String,
    val refreshRateHz: Float,
    val summaryEn: String,
    val summaryBn: String
)

data class DetectedGame(
    val packageName: String,
    val appName: String,
    val isPriority: Boolean,
    val categoryLabel: String,
    val isKnownEsports: Boolean,
    val versionName: String,
    val launchCount: Int = 0,
    val lastLaunchedMs: Long = 0L
)

enum class SensiPreset(
    val labelEn: String,
    val labelBn: String,
    val shortCode: String,
    val defaultBoostPct: Int,
    val pointerSpeed: Int,
    val touchDelayMs: Int
) {
    OFF("OFF", "বন্ধ", "OFF", 0, 0, 400),
    BALANCED("Smooth Head", "স্মুথ হেড", "SMH", 4, 1, 280),
    FAST_DRAG("Drag Control", "ড্র্যাগ কন্ট্রোল", "DRG", 8, 2, 230),
    ULTRA_SENSI("Pro Lift", "প্রো লিফট", "PRO", 13, 3, 180);

    fun next(): SensiPreset = when (this) {
        OFF -> BALANCED
        BALANCED -> FAST_DRAG
        FAST_DRAG -> ULTRA_SENSI
        ULTRA_SENSI -> OFF
    }
}

enum class WeaponClass(
    val labelEn: String,
    val labelBn: String,
    val shortCode: String,
    val subtitleEn: String,
    val subtitleBn: String
) {
    ALL_ROUND(
        labelEn = "BR All-Round (Recommended)",
        labelBn = "BR অল-রাউন্ড (সব গান একসাথে)",
        shortCode = "ALL",
        subtitleEn = "1 setup for 1-Tap SG • SMG • AR • AWM — no mid-match switching!",
        subtitleBn = "১ সেটিংয়েই SG • SMG • AR • AWM — ম্যাচের মধ্যে বদলাতে হবে না!"
    ),
    ONE_TAP(
        labelEn = "1-Tap SG",
        labelBn = "১-ট্যাপ SG",
        shortCode = "1-TAP",
        subtitleEn = "M1887 • Desert Eagle • Woodpecker",
        subtitleBn = "M1887 • ডেজার্ট ঈগল • উডপেকার"
    ),
    SMG_DRAG(
        labelEn = "SMG Drag",
        labelBn = "SMG ড্র্যাগ",
        shortCode = "SMG",
        subtitleEn = "MP40 • UMP • Thompson • MAC10",
        subtitleBn = "MP40 • UMP • থম্পসন"
    ),
    AR_PRECISION(
        labelEn = "AR Scope",
        labelBn = "AR স্কোপ",
        shortCode = "AR",
        subtitleEn = "SCAR • AK47 • XM8 • Groza",
        subtitleBn = "SCAR • AK47 • XM8 • গ্রোজা"
    ),
    AWM_SNIPER(
        labelEn = "AWM Sniper",
        labelBn = "AWM স্নাইপার",
        shortCode = "AWM",
        subtitleEn = "Double AWM • M82B • Kar98k • Quick-Switch",
        subtitleBn = "ডাবল AWM • M82B • ফাস্ট সুইচ রিলোড"
    );

    fun next(): WeaponClass = when (this) {
        ALL_ROUND -> ONE_TAP
        ONE_TAP -> SMG_DRAG
        SMG_DRAG -> AR_PRECISION
        AR_PRECISION -> AWM_SNIPER
        AWM_SNIPER -> ALL_ROUND
    }
}

enum class HeadshotFeel(
    val shortCode: String,
    val labelEn: String,
    val labelBn: String,
    val sliderDelta: Int,
    val boostDeltaPct: Int,
    val hintEn: String,
    val hintBn: String,
    val explainEn: String,
    val explainBn: String
) {
    STEADY(
        shortCode = "STEADY",
        labelEn = "Steady",
        labelBn = "স্থির (Steady)",
        sliderDelta = -5,
        boostDeltaPct = -1,
        hintEn = "Use if aim flies OVER head",
        hintBn = "গুলি মাথার উপর দিয়ে গেলে",
        explainEn = "WHY & HOW: If your shots miss ABOVE the enemy's head or shake on 1-Taps, your speed is too high. STEADY dials General/Red Dot down (-5) and DPI down (-1%) so your drag locks cleanly ON the head instead of overshooting.",
        explainBn = "কেন ও কীভাবে কাজ করে: যদি ড্র্যাগ করলে গুলি এনিমির মাথার উপর দিয়ে চলে যায় বা হাত কাঁপে, তাহলে স্পিড বেশি হয়ে গেছে। Steady (স্থির) দিলে General ও Red Dot (-৫) ও DPI (-১%) একটু কমে ক্রসহেয়ার সোজা মাথায় লক হবে!"
    ),
    PRO(
        shortCode = "PRO",
        labelEn = "Pro Lock",
        labelBn = "প্রো লক (Pro)",
        sliderDelta = 0,
        boostDeltaPct = 0,
        hintEn = "Balanced crisp headshot tune",
        hintBn = "সেরা ব্যালেন্সড হেডশট",
        explainEn = "WHY & HOW: Best all-round balance calibrated from your phone's RAM, screen Hz & real DPI. Gives smooth chest-to-head drag lift for SG, SMG & AR in both close and mid-range fights.",
        explainBn = "কেন ও কীভাবে কাজ করে: আপনার ফোনের RAM, স্ক্রিন Hz ও আসল DPI হিসাব করে তৈরি সেরা ব্যালেন্সড সেটিং। কাছের শর্টগান ফাইট আর দূরের SMG/AR—দুটোতেই সহজ ও স্মুথ রেড-নাম্বার হেডশট দেয়।"
    ),
    SNAP(
        shortCode = "SNAP",
        labelEn = "Fast Snap",
        labelBn = "ফাস্ট স্ন্যাপ (Snap)",
        sliderDelta = 5,
        boostDeltaPct = 2,
        hintEn = "Use if aim sticks on CHEST",
        hintBn = "গুলি বুকে আটকে গেলে",
        explainEn = "WHY & HOW: If bullets stick to the enemy's white chest/body even when you drag up, your phone needs extra lift. SNAP boosts General/Red Dot (+5) and DPI (+2%) so a short thumb flick jumps smoothly to the head.",
        explainBn = "কেন ও কীভাবে কাজ করে: যদি ড্র্যাগ করার পরও গুলি এনিমির বুকে/শরীরে (White Damage) আটকে থাকে, তবে একটু বাড়তি স্পিড দরকার। Fast Snap দিলে General/Red Dot (+৫) ও DPI (+২%) বেড়ে বুকে থেকে দ্রুত মাথায় উঠে যাবে!"
    )
}

data class FreeFireHeadshotPlan(
    val weaponClass: WeaponClass,
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val sniperScope: Int,
    val freeLook: Int,
    val fireButtonSizePct: Int,
    val recommendedPreset: SensiPreset,
    val recommendedBoostPct: Int,
    val quickTipEn: String,
    val quickTipBn: String,
    val dragTechniqueEn: String,
    val dragTechniqueBn: String
)


enum class ShizukuStatus(val labelEn: String, val labelBn: String) {
    NOT_INSTALLED("Not Installed", "ইনস্টল নেই"),
    INSTALLED_NOT_RUNNING("Stopped (Needs Start)", "বন্ধ আছে (চালু করুন)"),
    NEEDS_PERMISSION("Needs Permission", "অনুমতি দিন"),
    READY("Shizuku Connected", "সিজুকা কানেক্টেড")
}

data class SensiRuntimeState(
    val shizukuStatus: ShizukuStatus = ShizukuStatus.NOT_INSTALLED,
    val activePreset: SensiPreset = SensiPreset.OFF,
    val isAppliedToSystem: Boolean = false,
    val baseDensityDpi: Int = 420,
    val activeDensityDpi: Int = 420,
    val currentSmallestWidthDp: Int = 411,
    val isApplying: Boolean = false,
    val lastActionMessageEn: String = "Standby • DPI untouched",
    val lastActionMessageBn: String = "স্ট্যান্ডবাই • DPI স্বাভাবিক",
    val activeTweaksSummaryEn: String = "",
    val activeTweaksSummaryBn: String = ""
)

/**
 * Per-game auto-apply profile (ROG Scenario Profiles style).
 * Automatically applied when the user launches a game or when the Game Space watcher detects it.
 */
data class GameAutoProfile(
    val packageName: String,
    val enabled: Boolean = true,
    val weaponClass: WeaponClass = WeaponClass.ONE_TAP,
    val headshotFeel: HeadshotFeel = HeadshotFeel.PRO,
    val sensiPreset: SensiPreset = SensiPreset.FAST_DRAG,
    val customBoostPct: Int = 8,
    val crosshairEnabled: Boolean = true,
    val lockMaxHz: Boolean = true,
    val reduceAnimations: Boolean = true
) {
    fun badgeSummary(maxRefreshHz: Float): String = buildString {
        append(weaponClass.shortCode)
        append(" • ")
        append(headshotFeel.shortCode)
        if (lockMaxHz && maxRefreshHz >= 89f) {
            append(" • ${maxRefreshHz.toInt()}Hz")
        }
        if (reduceAnimations) {
            append(" • 0.5x")
        }
    }
}

object GameProfileCodec {
    private const val RECORD_SEP = "\n"
    private const val FIELD_SEP = "|"

    fun encode(profiles: Map<String, GameAutoProfile>): String {
        return profiles.values
            .sortedBy { it.packageName }
            .joinToString(RECORD_SEP) { p ->
                val cleanPkg = p.packageName.replace(FIELD_SEP, "").replace("\n", "").trim()
                listOf(
                    cleanPkg,
                    if (p.enabled) "1" else "0",
                    p.weaponClass.name,
                    p.headshotFeel.name,
                    p.sensiPreset.name,
                    p.customBoostPct.coerceIn(0, 20).toString(),
                    if (p.crosshairEnabled) "1" else "0",
                    if (p.lockMaxHz) "1" else "0",
                    if (p.reduceAnimations) "1" else "0"
                ).joinToString(FIELD_SEP)
            }
    }

    fun decode(raw: String?): Map<String, GameAutoProfile> {
        if (raw.isNullOrBlank()) return emptyMap()
        val result = LinkedHashMap<String, GameAutoProfile>()
        raw.lineSequence().forEach { line ->
            val parts = line.trim().split(FIELD_SEP)
            if (parts.size < 9) return@forEach
            val pkg = parts[0].trim()
            if (pkg.isEmpty() || !pkg.matches(Regex("^[a-zA-Z0-9._]+$"))) return@forEach
            val weapon = runCatching { WeaponClass.valueOf(parts[2]) }.getOrDefault(WeaponClass.ONE_TAP)
            val feel = runCatching { HeadshotFeel.valueOf(parts[3]) }.getOrDefault(HeadshotFeel.PRO)
            val preset = runCatching { SensiPreset.valueOf(parts[4]) }.getOrDefault(SensiPreset.FAST_DRAG)
            val boost = parts[5].toIntOrNull()?.coerceIn(0, 20) ?: preset.defaultBoostPct
            result[pkg] = GameAutoProfile(
                packageName = pkg,
                enabled = parts[1] == "1",
                weaponClass = weapon,
                headshotFeel = feel,
                sensiPreset = preset,
                customBoostPct = boost,
                crosshairEnabled = parts[6] == "1",
                lockMaxHz = parts[7] == "1",
                reduceAnimations = parts[8] == "1"
            )
        }
        return result.toMap()
    }
}

enum class PermissionKey {
    OVERLAY,
    USAGE_ACCESS,
    ACCESSIBILITY,
    NOTIFICATIONS,
    BATTERY_OPTIMIZATION,
    DND_ACCESS,
    WRITE_SETTINGS,
    INSTALL_PACKAGES
}

data class PermissionItem(
    val key: PermissionKey,
    val titleEn: String,
    val titleBn: String,
    val descEn: String,
    val descBn: String,
    val isGranted: Boolean,
    val isRequired: Boolean,
    val isSupportedOnDevice: Boolean = true
)

data class UpdateManifest(
    val packageName: String = "",
    val versionCode: Int = 0,
    val versionName: String = "",
    val apkUrl: String = "",
    val sha256: String = "",
    val releaseNotes: String = "",
    val mandatory: Boolean = false,
    val minSupportedVersion: Int = 1,
    val releaseDate: String = ""
)

sealed interface UpdateCheckState {
    data object Idle : UpdateCheckState
    data object Checking : UpdateCheckState
    data object NotConfigured : UpdateCheckState
    data class NoReleasePublished(val repoReleasesUrl: String) : UpdateCheckState
    data class UpToDate(val checkedAtMs: Long, val sourceUrl: String) : UpdateCheckState
    data class UpdateAvailable(val manifest: UpdateManifest) : UpdateCheckState
    data class Downloading(
        val manifest: UpdateManifest,
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdateCheckState
    data class ReadyToInstall(
        val manifest: UpdateManifest,
        val apkFilePath: String,
        val verifiedSha256: String
    ) : UpdateCheckState
    data class Error(val messageEn: String, val messageBn: String) : UpdateCheckState
}

enum class UpdateReminderCadence(
    val shortCode: String,
    val labelEn: String,
    val labelBn: String
) {
    ESCALATING("SMART", "Smart (5m→5h)", "স্মার্ট (৫মি→৫ঘঃ)"),
    EVERY_5M("5M", "Every 5 min", "প্রতি ৫ মিনিটে"),
    EVERY_10M("10M", "Every 10 min", "প্রতি ১০ মিনিটে"),
    EVERY_30M("30M", "Every 30 min", "প্রতি ৩০ মিনিটে"),
    EVERY_1H("1H", "Every 1 hour", "প্রতি ১ ঘণ্টায়"),
    EVERY_5H("5H", "Every 5 hours", "প্রতি ৫ ঘণ্টায়");

    fun nextDelayMinutes(step: Int): Long = when (this) {
        ESCALATING -> when (step) {
            0 -> 5L
            1 -> 10L
            2 -> 30L
            3 -> 60L
            else -> 300L
        }
        EVERY_5M -> 5L
        EVERY_10M -> 10L
        EVERY_30M -> 30L
        EVERY_1H -> 60L
        EVERY_5H -> 300L
    }
}

object ReleaseConfig {
    const val GITHUB_OWNER = "TanvirAhmedgpt"
    const val GITHUB_REPO_NAME = "Ultra-FPS-BOOST-"
    const val GITHUB_REPO_URL = "https://github.com/$GITHUB_OWNER/$GITHUB_REPO_NAME"
    const val GITHUB_RELEASES_URL = "$GITHUB_REPO_URL/releases"
    const val GITHUB_API_BASE = "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO_NAME"
    const val DEFAULT_MANIFEST_URL = "$GITHUB_REPO_URL/releases/latest/download/update-manifest.json"
    const val UPDATE_CHECK_INTERVAL_MS = 60L * 1000L
}

data class GitHubReleaseItem(
    val tagName: String,
    val name: String,
    val publishedAt: String,
    val isPrerelease: Boolean,
    val totalDownloads: Long,
    val apkSizeMb: Double,
    val htmlUrl: String
)

data class GitHubWorkflowRun(
    val name: String,
    val status: String,
    val conclusion: String,
    val branch: String,
    val updatedAt: String,
    val htmlUrl: String
)

data class AdminDashboardState(
    val isLoading: Boolean = false,
    val serverReachable: Boolean? = null,
    val releases: List<GitHubReleaseItem> = emptyList(),
    val latestWorkflowRun: GitHubWorkflowRun? = null,
    val totalAllTimeDownloads: Long = 0L,
    val errorMessage: String? = null,
    val isOwnerVerified: Boolean = false,
    val verifiedLogin: String? = null,
    val dispatchMessage: String? = null,
    val isDispatching: Boolean = false
)

data class CompatibilityItem(
    val featureEn: String,
    val featureBn: String,
    val detail: String,
    val supported: Boolean
)

data class StabilityAssessment(
    val score: Int,
    val labelEn: String,
    val labelBn: String,
    val tipEn: String,
    val tipBn: String
)

object AppRoutes {
    const val SPLASH = "splash"
    const val DASHBOARD = "dashboard"
    const val BOOST = "boost"
    const val GAMES = "games"
    const val MONITOR = "monitor"
    const val ASSISTANT = "assistant"
    const val PERMISSIONS = "permissions"
    const val GUIDE = "setup_guide"
    const val UPDATES = "updates"
    const val ADMIN = "admin"
    const val DEVELOPER = "developer"
    const val SETTINGS = "settings"
    const val PRIVACY = "privacy"
}

object DeveloperIdentity {
    const val APP_NAME = "ULTRA FPS"
    const val TAGLINE = "ULTIMATE GAMING PERFORMANCE"
    const val NAME = "Mohammad Tanvir Ahmed"
    const val ROLE = "Founder, Owner & Developer"
    const val FACEBOOK_URL = "https://www.facebook.com/share/1EwwJv793R/"
    const val WHATSAPP_NUMBER = "01690150770"
    const val WHATSAPP_INTL_URL = "https://wa.me/8801690150770"
    const val COPYRIGHT = "© 2026 ULTRA FPS. All Rights Reserved."
}
