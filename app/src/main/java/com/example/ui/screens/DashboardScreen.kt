package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppRoutes
import com.example.model.BoostReport
import com.example.model.BoostSessionState
import com.example.model.DetectedGame
import com.example.model.DeveloperIdentity
import com.example.model.DeviceProfile
import com.example.model.LanguageMode
import com.example.model.LiveTelemetry
import com.example.model.PermissionItem
import com.example.model.RefreshRateDiagnostic
import com.example.model.StabilityAssessment
import com.example.model.ThermalLevel
import com.example.ui.components.BoostMasterToggleCard
import com.example.ui.components.HudPanel
import com.example.ui.components.MetricChipTile
import com.example.ui.components.RefreshRateDiagnosticCard
import com.example.ui.components.RestoreHudBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.UltraBoostReactorButton
import com.example.ui.components.localizedText
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.HudCard
import com.example.ui.theme.HudCardElevated
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import java.util.Locale

@Composable
fun DashboardScreen(
    languageMode: LanguageMode,
    profile: DeviceProfile,
    telemetry: LiveTelemetry,
    boostState: BoostSessionState,
    refreshDiagnostic: RefreshRateDiagnostic,
    games: List<DetectedGame>,
    permissions: List<PermissionItem>,
    isBoosting: Boolean,
    isBoosted: Boolean,
    assistantRunning: Boolean,
    latestReport: BoostReport?,
    stability: StabilityAssessment,
    onToggleBoost: () -> Unit,
    onUltraBoostClick: () -> Unit,
    onRestoreHud: () -> Unit,
    onOpenBubble: () -> Unit,
    onLaunchGame: (DetectedGame) -> Unit,
    selectedWeapon: com.example.model.WeaponClass = com.example.model.WeaponClass.ALL_ROUND,
    selectedFeel: com.example.model.HeadshotFeel = com.example.model.HeadshotFeel.PRO,
    manualDpiBoostPct: Int = 0,
    onSelectWeapon: (com.example.model.WeaponClass) -> Unit = {},
    onSelectFeel: (com.example.model.HeadshotFeel) -> Unit = {},
    onActivateHeadshotMode: (com.example.model.WeaponClass) -> Unit = {},
    onNavigate: (String) -> Unit,
    contentPadding: PaddingValues
) {
    val missingRequired = permissions.count { it.isRequired && !it.isGranted }
    val priorityGame = games.firstOrNull()
    val thermalColor = when (telemetry.thermalLevel) {
        ThermalLevel.NORMAL -> EmeraldSafe
        ThermalLevel.LIGHT -> ElectricCyan
        ThermalLevel.MODERATE -> AmberWarm
        ThermalLevel.SEVERE, ThermalLevel.CRITICAL -> CrimsonAlert
        ThermalLevel.UNSUPPORTED -> TextSecondary
    }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_hud_1798286601901)
    } else null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Glass Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = DeveloperIdentity.APP_NAME,
                        fontFamily = OrbitronFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        color = ElectricCyan,
                        letterSpacing = 2.2.sp
                    )
                    Text(
                        text = localizedText(
                            languageMode,
                            "ULTIMATE GAMING PERFORMANCE",
                            "আল্টিমেট গেমিং পারফরম্যান্স"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusPill(
                    text = when {
                        boostState.isBoostActive && assistantRunning -> "BOOST + HUD"
                        boostState.isBoostActive -> "BOOST ON"
                        assistantRunning -> "HUD ON"
                        else -> "READY"
                    },
                    color = if (boostState.isBoostActive) EmeraldSafe else ElectricCyan
                )
                Spacer(modifier = Modifier.width(6.dp))
                com.example.ui.components.DeveloperHeaderAvatarButton(
                    onClick = { onNavigate(AppRoutes.DEVELOPER) }
                )
                IconButton(
                    onClick = { onNavigate(AppRoutes.SETTINGS) },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(HudCardElevated.copy(alpha = 0.78f))
                        .border(1.dp, HudBorder, CircleShape)
                        .testTag("dashboard_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = ElectricCyan
                    )
                }
            }
        }

        // Hero Cockpit Banner
        item {
            val shape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 7.2f)
                    .clip(shape)
                    .border(
                        BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(com.example.ui.theme.SpecularRim, ElectricCyan.copy(alpha = 0.25f), HudBorder)
                            )
                        ),
                        shape
                    )
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_hud_1798286601901,
                    contentDescription = "ULTRA FPS Gaming Cockpit",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    VoidBlack.copy(alpha = 0.94f),
                                    VoidBlack.copy(alpha = 0.55f),
                                    VoidBlack.copy(alpha = 0.25f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = localizedText(languageMode, boostState.activeProfileName, boostState.activeProfileNameBn),
                            color = if (boostState.isBoostActive) EmeraldSafe else ElectricCyan
                        )
                        StatusPill(
                            text = "${profile.maxSupportedRefreshRateHz.toInt()} Hz PANEL",
                            color = PlasmaPurple
                        )
                    }
                    Column {
                        Text(
                            text = "${profile.manufacturer} ${profile.model}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${profile.socInfo} • ${profile.cpuCores} Cores • ${profile.totalRamMb / 1024}GB RAM • API ${profile.sdkInt}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Prominent Functional Boost ON/OFF Card
        item {
            BoostMasterToggleCard(
                languageMode = languageMode,
                boostState = boostState,
                onToggleBoost = onToggleBoost
            )
        }

        // 1-Glance Pre-Match 4-Point Readiness Strip
        item {
            PreMatchReadinessStrip(
                languageMode = languageMode,
                boostActive = boostState.isBoostActive,
                refreshHz = telemetry.displayRefreshRateHz.toInt(),
                tempC = telemetry.batteryTempCelsius,
                hudRunning = assistantRunning,
                missingPermissions = missingRequired,
                onBoostTap = onToggleBoost,
                onMonitorTap = { onNavigate(AppRoutes.MONITOR) },
                onHudTap = { onNavigate(AppRoutes.ASSISTANT) },
                onPermTap = {
                    onNavigate(if (missingRequired > 0) AppRoutes.PERMISSIONS else AppRoutes.GUIDE)
                }
            )
        }

        // Restore Floating HUD / Bubble Banner (always accessible if hidden)
        item {
            RestoreHudBanner(
                languageMode = languageMode,
                boostState = boostState,
                serviceRunning = assistantRunning,
                onRestoreHud = onRestoreHud,
                onOpenBubble = onOpenBubble
            )
        }

        // AI Auto-Tuning Quick Access Card
        item {
            HudPanel(
                borderColor = ElectricCyan.copy(alpha = 0.7f),
                accentGlow = PlasmaPurple,
                onClick = { onNavigate(AppRoutes.BOOST) },
                modifier = Modifier.testTag("dashboard_ai_optimizer_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = "AI Auto-Tune",
                        tint = ElectricCyan,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElectricCyan.copy(alpha = 0.14f))
                            .padding(8.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(
                            text = localizedText(languageMode, "NEW • LIVE AI OPTIMIZER", "নতুন • লাইভ AI অপ্টিমাইজার"),
                            color = PlasmaPurple
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = localizedText(
                                languageMode,
                                "Auto-Tune DPI & Sensi For Your Phone",
                                "আপনার ফোন দেখে AI নিজেই DPI ও সেন্সি সাজাবে"
                            ),
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                            color = TextPrimary
                        )
                        Text(
                            text = localizedText(
                                languageMode,
                                "Low • Mid • High • Flagship auto-analysis + AI Coach",
                                "লো • মিড • হাই • ফ্ল্যাগশিপ অটো-অ্যানালাইসিস ও AI কোচ"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Front-and-center Free Fire Headshot Pro Lab (1-Tap Gun Sensi + Aim + DPI Lock)
        item {
            com.example.ui.components.HeadshotProLabCard(
                languageMode = languageMode,
                deviceProfile = profile,
                selectedWeapon = selectedWeapon,
                selectedFeel = selectedFeel,
                manualDpiBoostPct = manualDpiBoostPct,
                onSelectWeapon = onSelectWeapon,
                onSelectFeel = onSelectFeel,
                onActivateHeadshotMode = onActivateHeadshotMode
            )
        }

        // Front-and-center Visual Quick Start Guide (No searching needed!)
        item {
            HudPanel(
                borderColor = PlasmaPurple.copy(alpha = 0.75f),
                accentGlow = PlasmaPurple,
                onClick = { onNavigate(AppRoutes.GUIDE) },
                modifier = Modifier.testTag("dashboard_featured_guide_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = R.drawable.img_guide_gamespace_auto_1798306407633,
                        contentDescription = "Visual User Guide",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, ElectricCyan.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(
                            text = localizedText(languageMode, "ILLUSTRATED GUIDE • 1 MIN", "ছবি ও অ্যানিমেশন গাইড"),
                            color = ElectricCyan
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = localizedText(
                                languageMode,
                                "Pro Setup: Shizuku, 4 Guns & Headshot Lock",
                                "প্রো সেটআপ: সিজুকা, ৪ গান ও হেডশট লক"
                            ),
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                            color = TextPrimary
                        )
                        Text(
                            text = localizedText(
                                languageMode,
                                "5-Step Shizuku • 4 Weapons (incl. AWM) • Drag & Lock Calibrator",
                                "৫ ধাপে সিজুকা • ৪ গান (AWM সহ) • ড্র্যাগ ও লক ক্যালিব্রেটর"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // 120/140Hz Refresh Rate & Throttling Diagnosis
        item {
            RefreshRateDiagnosticCard(
                languageMode = languageMode,
                diag = refreshDiagnostic
            )
        }

        // Missing permission warning
        if (missingRequired > 0) {
            item {
                HudPanel(
                    borderColor = AmberWarm,
                    accentGlow = AmberWarm,
                    onClick = { onNavigate(AppRoutes.PERMISSIONS) },
                    modifier = Modifier.testTag("missing_permission_banner")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = "Permissions needed",
                            tint = AmberWarm,
                            modifier = Modifier.size(26.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "$missingRequired required permission(s) pending",
                                    "$missingRequired টি প্রয়োজনীয় অনুমতি বাকি আছে"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "Tap to open Permission Assistant",
                                    "পারমিশন অ্যাসিস্ট্যান্ট খুলতে ট্যাপ করুন"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberWarm
                            )
                        }
                    }
                }
            }
        }

        // Gaming Readiness Score + Reactor Quick Launch
        item {
            val scoreColor = when {
                stability.score >= 82 -> EmeraldSafe
                stability.score >= 62 -> ElectricCyan
                else -> AmberWarm
            }
            HudPanel(
                borderColor = if (isBoosted) EmeraldSafe else ElectricCyan.copy(alpha = 0.6f),
                accentGlow = if (isBoosted) EmeraldSafe else NeonBlue
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = localizedText(languageMode, stability.labelEn, stability.labelBn),
                            style = MaterialTheme.typography.titleMedium,
                            color = scoreColor
                        )
                        Text(
                            text = localizedText(languageMode, stability.tipEn, stability.tipBn),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${stability.score}",
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = scoreColor
                        )
                        Text("SCORE", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    UltraBoostReactorButton(
                        isBoosting = isBoosting,
                        isBoosted = isBoosted,
                        statusLabel = when {
                            isBoosting -> "SCANNING"
                            isBoosted -> "BOOSTED"
                            else -> "ULTRA BOOST"
                        },
                        subLabel = when {
                            isBoosting -> localizedText(languageMode, "Optimizing...", "বিশ্লেষণ হচ্ছে...")
                            isBoosted -> localizedText(languageMode, "Active • Tap to re-check", "সক্রিয় • রিস্ক্যান করুন")
                            else -> localizedText(languageMode, "One-Tap Engine", "এক ট্যাপ বুস্ট")
                        },
                        onClick = onUltraBoostClick
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = latestReport?.let {
                        localizedText(languageMode, it.summaryEn, it.summaryBn)
                    } ?: localizedText(
                        languageMode,
                        "Safe Android API boost • Honest telemetry, zero fake FPS claims",
                        "নিরাপদ অ্যান্ড্রয়েড API বুস্ট • কোনো ভুয়া FPS দাবি নেই"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (latestReport != null) EmeraldSafe else TextSecondary,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }

        // Live 3x2 Telemetry Matrix
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricChipTile(
                        label = localizedText(languageMode, "APP UI FPS", "অ্যাপ UI FPS"),
                        value = if (telemetry.appUiFps > 0f) "${telemetry.appUiFps.toInt()}" else "--",
                        subValue = if (telemetry.frameTimeMs > 0f) String.format(Locale.US, "%.1f ms frame", telemetry.frameTimeMs) else "Measuring",
                        accent = ElectricCyan,
                        icon = Icons.Rounded.Speed,
                        modifier = Modifier.weight(1f)
                    )
                    MetricChipTile(
                        label = localizedText(languageMode, "REFRESH", "রিফ্রেশ"),
                        value = "${telemetry.displayRefreshRateHz.toInt()} Hz",
                        subValue = "Max ${telemetry.maxRefreshRateHz.toInt()} Hz",
                        accent = PlasmaPurple,
                        icon = Icons.Rounded.Bolt,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricChipTile(
                        label = localizedText(languageMode, "RAM USED", "র‍্যাম"),
                        value = "${telemetry.ramUsagePercent}%",
                        subValue = "${telemetry.availableRamMb} MB free",
                        accent = NeonBlue,
                        icon = Icons.Rounded.Memory,
                        modifier = Modifier.weight(1f)
                    )
                    MetricChipTile(
                        label = localizedText(languageMode, "TEMP", "তাপমাত্রা"),
                        value = "${telemetry.batteryTempCelsius}°C",
                        subValue = localizedText(languageMode, telemetry.thermalLevel.labelEn, telemetry.thermalLevel.labelBn),
                        accent = thermalColor,
                        icon = Icons.Rounded.Thermostat,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricChipTile(
                        label = localizedText(languageMode, "BATTERY", "ব্যাটারি"),
                        value = "${telemetry.batteryLevel}%",
                        subValue = if (telemetry.isPowerSaveMode) "Power Save ON" else if (telemetry.isCharging) "Charging" else "Normal",
                        accent = if (telemetry.isPowerSaveMode) AmberWarm else EmeraldSafe,
                        icon = Icons.Rounded.BatteryChargingFull,
                        modifier = Modifier.weight(1f)
                    )
                    MetricChipTile(
                        label = localizedText(languageMode, "PING", "পিং"),
                        value = telemetry.networkPingMs?.let { "${it}ms" } ?: "--",
                        subValue = telemetry.networkType,
                        accent = ElectricCyan,
                        icon = Icons.Rounded.NetworkCheck,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Priority Free Fire Launcher
        item {
            HudPanel(
                borderColor = if (priorityGame?.isPriority == true) ElectricCyan else HudBorder,
                accentGlow = if (priorityGame?.isPriority == true) PlasmaPurple else null
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(HudCardElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = "Priority Game",
                            tint = ElectricCyan,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = priorityGame?.appName ?: localizedText(
                                languageMode,
                                "No Game Detected Yet",
                                "কোনো গেম এখনো পাওয়া যায়নি"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                priorityGame?.isPriority == true -> localizedText(
                                    languageMode,
                                    "Auto Free Fire Profile • HUD Ready",
                                    "ফ্রি ফায়ার অটো প্রোফাইল • HUD প্রস্তুত"
                                )
                                priorityGame != null -> localizedText(
                                    languageMode,
                                    "${games.size} game(s) detected",
                                    "${games.size} টি গেম শনাক্ত হয়েছে"
                                )
                                else -> localizedText(
                                    languageMode,
                                    "Install Free Fire, PUBG, or CODM",
                                    "ফ্রি ফায়ার, পাবজি বা CODM ইনস্টল করুন"
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    if (priorityGame != null) {
                        Button(
                            onClick = { onLaunchGame(priorityGame) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = VoidBlack
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("launch_priority_game_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PLAY", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = { onNavigate(AppRoutes.GAMES) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HudCardElevated,
                                contentColor = ElectricCyan
                            ),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                            modifier = Modifier.testTag("open_games_library_button")
                        ) {
                            Text("SCAN")
                        }
                    }
                }
            }
        }

        // Module Shortcuts
        item {
            Text(
                text = localizedText(languageMode, "GAMING MODULES", "গেমিং মডিউল"),
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile("Boost Engine", "ON/OFF ও ডায়াগনোসিস", Icons.Rounded.Bolt, ElectricCyan, { onNavigate(AppRoutes.BOOST) }, Modifier.weight(1f))
                QuickActionTile("Floating HUD", "বাবল ও কন্ট্রোল", Icons.Rounded.Widgets, PlasmaPurple, { onNavigate(AppRoutes.ASSISTANT) }, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile("Update Center", "GitHub Releases", Icons.Rounded.SystemUpdate, NeonBlue, { onNavigate(AppRoutes.UPDATES) }, Modifier.weight(1f))
                QuickActionTile("Developer", "Tanvir Ahmed • পরিচিতি", Icons.Rounded.DeveloperMode, EmeraldSafe, { onNavigate(AppRoutes.DEVELOPER) }, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            QuickActionTile(
                title = localizedText(languageMode, "Sensi & Shizuku Visual Guide", "সিজুকা সেন্সি ও গেম স্পেস গাইড"),
                subtitle = localizedText(languageMode, "Step-by-step animated tutorial + Play Store & GitHub links", "ছবি-সহ অ্যানিমেটেড নির্দেশিকা ও ডাউনলোড লিংক"),
                icon = Icons.Rounded.Security,
                accent = PlasmaPurple,
                onClick = { onNavigate(AppRoutes.GUIDE) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Featured Developer Spotlight & Feedback Card
        item {
            com.example.ui.components.DeveloperSpotlightCard(
                languageMode = languageMode,
                sourceTag = "Home Dashboard",
                onOpenProfile = { onNavigate(AppRoutes.DEVELOPER) }
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = DeveloperIdentity.COPYRIGHT,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = HudCard.copy(alpha = 0.94f),
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(listOf(com.example.ui.theme.SpecularRim, HudBorder.copy(alpha = 0.65f)))
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PreMatchReadinessStrip(
    languageMode: LanguageMode,
    boostActive: Boolean,
    refreshHz: Int,
    tempC: Float,
    hudRunning: Boolean,
    missingPermissions: Int,
    onBoostTap: () -> Unit,
    onMonitorTap: () -> Unit,
    onHudTap: () -> Unit,
    onPermTap: () -> Unit
) {
    val isCool = tempC < 40f
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pre_match_readiness_strip"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = localizedText(
                languageMode,
                "PRE-MATCH READINESS (1-GLANCE)",
                "ম্যাচ প্রস্তুতি চেক (ট্যাপ করে ঠিক করুন)"
            ),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ReadinessPill(
                label = "BOOST",
                value = if (boostActive) "ON" else "OFF",
                ok = boostActive,
                accentOk = EmeraldSafe,
                accentWarn = AmberWarm,
                onClick = onBoostTap,
                tag = "readiness_boost_pill",
                modifier = Modifier.weight(1f)
            )
            ReadinessPill(
                label = "${refreshHz}Hz",
                value = "${tempC.toInt()}°C",
                ok = isCool,
                accentOk = ElectricCyan,
                accentWarn = CrimsonAlert,
                onClick = onMonitorTap,
                tag = "readiness_thermal_pill",
                modifier = Modifier.weight(1f)
            )
            ReadinessPill(
                label = "HUD",
                value = if (hudRunning) "ACTIVE" else "READY",
                ok = hudRunning,
                accentOk = PlasmaPurple,
                accentWarn = ElectricCyan,
                onClick = onHudTap,
                tag = "readiness_hud_pill",
                modifier = Modifier.weight(1f)
            )
            ReadinessPill(
                label = localizedText(languageMode, "SETUP", "সেটআপ"),
                value = if (missingPermissions == 0) "OK ✓" else "$missingPermissions FIX",
                ok = missingPermissions == 0,
                accentOk = EmeraldSafe,
                accentWarn = AmberWarm,
                onClick = onPermTap,
                tag = "readiness_setup_pill",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ReadinessPill(
    label: String,
    value: String,
    ok: Boolean,
    accentOk: Color,
    accentWarn: Color,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val accent = if (ok) accentOk else accentWarn
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                fontSize = 9.sp,
                color = TextSecondary,
                maxLines = 1
            )
            Text(
                text = value,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
        }
    }
}
