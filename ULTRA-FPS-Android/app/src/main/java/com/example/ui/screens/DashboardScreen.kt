package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.platform.LocalContext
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
import com.example.model.DetectedGame
import com.example.model.DeveloperIdentity
import com.example.model.DeviceProfile
import com.example.model.LanguageMode
import com.example.model.LiveTelemetry
import com.example.model.PermissionItem
import com.example.model.ThermalLevel
import com.example.ui.components.HudPanel
import com.example.ui.components.MetricChipTile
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

@Composable
fun DashboardScreen(
    languageMode: LanguageMode,
    profile: DeviceProfile,
    telemetry: LiveTelemetry,
    games: List<DetectedGame>,
    permissions: List<PermissionItem>,
    isBoosting: Boolean,
    isBoosted: Boolean,
    assistantRunning: Boolean,
    latestReport: BoostReport?,
    stability: com.example.model.StabilityAssessment,
    onUltraBoostClick: () -> Unit,
    onLaunchGame: (DetectedGame) -> Unit,
    onNavigate: (String) -> Unit,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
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
        // Header bar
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
                        fontSize = 22.sp,
                        color = ElectricCyan,
                        letterSpacing = 2.sp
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
                    text = if (assistantRunning) "HUD ON" else "READY",
                    color = if (assistantRunning) EmeraldSafe else ElectricCyan
                )
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(
                    onClick = { onNavigate(AppRoutes.SETTINGS) },
                    modifier = Modifier.testTag("dashboard_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = TextPrimary
                    )
                }
            }
        }

        // Hero HUD banner with device auto-profile
        item {
            val shape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 7.5f)
                    .clip(shape)
                    .borderBanner()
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
                                    VoidBlack.copy(alpha = 0.92f),
                                    VoidBlack.copy(alpha = 0.52f),
                                    VoidBlack.copy(alpha = 0.28f)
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
                            text = localizedText(languageMode, profile.autoProfileName, profile.autoProfileNameBn),
                            color = ElectricCyan
                        )
                        StatusPill(
                            text = "${profile.maxSupportedRefreshRateHz.toInt()} Hz MAX",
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
                            color = ElectricCyan.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Real-telemetry Gaming Readiness Score
        item {
            val scoreColor = when {
                stability.score >= 82 -> EmeraldSafe
                stability.score >= 62 -> ElectricCyan
                else -> AmberWarm
            }
            HudPanel(borderColor = scoreColor.copy(alpha = 0.55f), accentGlow = scoreColor) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${stability.score}",
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            color = scoreColor
                        )
                        Text(
                            text = "SCORE",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = localizedText(languageMode, stability.labelEn, stability.labelBn),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = localizedText(languageMode, stability.tipEn, stability.tipBn),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Missing permission alert banner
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
                                    "$missingRequired required setup permission(s) pending",
                                    "$missingRequired টি প্রয়োজনীয় অনুমতি বাকি আছে"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "Tap to open Permission Assistant",
                                    "পারমিশন অ্যাসিস্ট্যান্ট চালু করতে ট্যাপ করুন"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberWarm
                            )
                        }
                    }
                }
            }
        }

        // Central One-Tap ULTRA BOOST Reactor
        item {
            HudPanel(
                borderColor = if (isBoosted) EmeraldSafe else ElectricCyan.copy(alpha = 0.6f),
                accentGlow = if (isBoosted) EmeraldSafe else NeonBlue
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = localizedText(
                            languageMode,
                            "AUTOMATIC OPTIMIZATION ENGINE",
                            "স্বয়ংক্রিয় অপ্টিমাইজেশন ইঞ্জিন"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    UltraBoostReactorButton(
                        isBoosting = isBoosting,
                        isBoosted = isBoosted,
                        statusLabel = when {
                            isBoosting -> "BOOSTING"
                            isBoosted -> "BOOSTED"
                            else -> "ULTRA BOOST"
                        },
                        subLabel = when {
                            isBoosting -> localizedText(languageMode, "Scanning...", "বিশ্লেষণ হচ্ছে...")
                            isBoosted -> localizedText(languageMode, "Ready to Play", "খেলার জন্য প্রস্তুত")
                            else -> localizedText(languageMode, "Tap • Zero Sliders", "ট্যাপ করুন")
                        },
                        onClick = onUltraBoostClick
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = latestReport?.let {
                            localizedText(languageMode, it.summaryEn, it.summaryBn)
                        } ?: localizedText(
                            languageMode,
                            "Safe Android API boost • No fake GPU overclock or FPS unlock claims",
                            "নিরাপদ অ্যান্ড্রয়েড API বুস্ট • কোনো ভুয়া ওভারক্লক দাবি নেই"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (latestReport != null) EmeraldSafe else TextSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }

        // Live 2x2 Telemetry grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricChipTile(
                        label = localizedText(languageMode, "RAM USED", "র‍্যাম ব্যবহার"),
                        value = "${telemetry.ramUsagePercent}%",
                        subValue = "${telemetry.availableRamMb} MB free",
                        accent = ElectricCyan,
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
                        label = localizedText(languageMode, "DISPLAY", "ডিসপ্লে"),
                        value = "${telemetry.displayRefreshRateHz.toInt()} Hz",
                        subValue = "App UI ${telemetry.appUiFps.toInt()} FPS",
                        accent = PlasmaPurple,
                        icon = Icons.Rounded.Speed,
                        modifier = Modifier.weight(1f)
                    )
                    MetricChipTile(
                        label = localizedText(languageMode, "NETWORK", "নেটওয়ার্ক"),
                        value = telemetry.networkPingMs?.let { "${it}ms" } ?: "--",
                        subValue = telemetry.networkType,
                        accent = NeonBlue,
                        icon = Icons.Rounded.NetworkCheck,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Priority game launcher card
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
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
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
                                    "Default Priority • Free Fire Ready",
                                    "ডিফল্ট প্রায়োরিটি • ফ্রি ফায়ার প্রস্তুত"
                                )
                                priorityGame != null -> localizedText(
                                    languageMode,
                                    "${games.size} game(s) auto-detected",
                                    "${games.size} টি গেম অটো-শনাক্ত হয়েছে"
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

        // Quick Module Tiles
        item {
            Text(
                text = localizedText(languageMode, "GAMING MODULES", "গেমিং মডিউল সমূহ"),
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    title = "Boost Engine",
                    subtitle = "অটো ইঞ্জিন",
                    icon = Icons.Rounded.Bolt,
                    accent = ElectricCyan,
                    onClick = { onNavigate(AppRoutes.BOOST) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    title = "Assistant HUD",
                    subtitle = "ফ্লোটিং প্যানেল",
                    icon = Icons.Rounded.Widgets,
                    accent = PlasmaPurple,
                    onClick = { onNavigate(AppRoutes.ASSISTANT) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    title = "Update Center",
                    subtitle = "Phase 2 APK",
                    icon = Icons.Rounded.SystemUpdate,
                    accent = NeonBlue,
                    onClick = { onNavigate(AppRoutes.UPDATES) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    title = "Developer",
                    subtitle = "Mohammad Tanvir",
                    icon = Icons.Rounded.DeveloperMode,
                    accent = EmeraldSafe,
                    onClick = { onNavigate(AppRoutes.DEVELOPER) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Footer credit
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Developed & Owned by ${DeveloperIdentity.NAME}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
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
private fun Modifier.borderBanner(): Modifier {
    return this.background(
        Brush.linearGradient(listOf(ElectricCyan.copy(alpha = 0.55f), PlasmaPurple.copy(alpha = 0.45f))),
        RoundedCornerShape(22.dp)
    ).padding(1.dp).clip(RoundedCornerShape(21.dp))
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
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = HudCard,
        border = BorderStroke(1.dp, HudBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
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
