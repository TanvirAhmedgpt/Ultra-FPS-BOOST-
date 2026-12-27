package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.engine.PermissionHelper
import com.example.engine.WeaponSensiEngine
import com.example.model.LanguageMode
import com.example.model.PermissionKey
import com.example.model.SensiRuntimeState
import com.example.model.ShizukuStatus
import com.example.model.WeaponClass
import com.example.ui.components.HudPanel
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.localizedText
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.HudCardElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun SetupGuideScreen(
    languageMode: LanguageMode,
    sensiState: SensiRuntimeState,
    onRefreshAll: () -> Unit,
    onConnectOrAllowShizuku: () -> Unit,
    onOpenShizukuPlayStore: () -> Unit,
    onOpenShizukuGitHub: () -> Unit,
    onOpenPermission: (PermissionKey) -> Unit,
    onTestSensi: () -> Unit,
    onResetDpi: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val hasOverlay = PermissionHelper.canDrawOverlays(context)
    val hasUsage = PermissionHelper.hasUsageStatsAccess(context)
    val hasAccessibility = PermissionHelper.hasAccessibilityServiceEnabled(context)

    val step1Done = sensiState.shizukuStatus != ShizukuStatus.NOT_INSTALLED
    val step3Done = sensiState.shizukuStatus == ShizukuStatus.READY
    val step4Done = hasOverlay && (hasUsage || hasAccessibility)

    val statusColor = when (sensiState.shizukuStatus) {
        ShizukuStatus.READY -> EmeraldSafe
        ShizukuStatus.NEEDS_PERMISSION -> ElectricCyan
        ShizukuStatus.INSTALLED_NOT_RUNNING -> AmberWarm
        ShizukuStatus.NOT_INSTALLED -> CrimsonAlert
    }

    val openDeveloperOptions: () -> Unit = {
        val opened = runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.isSuccess
        if (!opened) {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                )
            }
        }
    }

    val shizukuImgPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_guide_shizuku_setup_1798306406925)
    } else null
    val gameSpaceImgPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_guide_gamespace_auto_1798306407633)
    } else null
    val sensiImgPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_guide_sensi_dpi_1798306407672)
    } else null

    // Precompute sample 0-200 cheat sheet using a balanced 6GB/90Hz reference
    val cheatPlans = remember {
        WeaponClass.entries.map { wc -> WeaponSensiEngine.calculate(6_000L, 90f, wc) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        ScreenTopBar(
            title = localizedText(languageMode, "Easy Visual Setup Guide", "সহজ ছবিসহ সেটআপ গাইড"),
            subtitle = localizedText(
                languageMode,
                "5 Steps • Shizuku • Double AWM • Calibrator",
                "৫ ধাপ • সিজুকা • ডাবল AWM • ক্যালিব্রেটর"
            ),
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = onRefreshAll,
                    modifier = Modifier.testTag("guide_refresh_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh status", tint = ElectricCyan)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // HERO: Live Shizuku Connection Card
            item {
                val doneCount = listOf(step1Done, step3Done, step4Done).count { it }
                HudPanel(borderColor = statusColor, accentGlow = statusColor) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(statusColor.copy(alpha = 0.16f))
                                .border(2.5.dp, statusColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (step3Done) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            StatusPill(
                                text = localizedText(
                                    languageMode,
                                    sensiState.shizukuStatus.labelEn.uppercase(),
                                    sensiState.shizukuStatus.labelBn
                                ),
                                color = statusColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "Progress: $doneCount/3 Core Checks Ready",
                                    "অগ্রগতি: $doneCount/3 মূল সেটআপ সম্পন্ন"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "DPI: ${sensiState.activeDensityDpi} • SW: ${sensiState.currentSmallestWidthDp}dp",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.5.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    when (sensiState.shizukuStatus) {
                        ShizukuStatus.NOT_INSTALLED -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onOpenShizukuPlayStore,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSafe, contentColor = VoidBlack),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("guide_hero_playstore_button")
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Play Store", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = onOpenShizukuGitHub,
                                    border = BorderStroke(1.dp, PlasmaPurple),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PlasmaPurple),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("guide_hero_github_button")
                                ) {
                                    Text("GitHub APK", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                        ShizukuStatus.INSTALLED_NOT_RUNNING, ShizukuStatus.NEEDS_PERMISSION -> {
                            Button(
                                onClick = onConnectOrAllowShizuku,
                                colors = ButtonDefaults.buttonColors(containerColor = statusColor, contentColor = VoidBlack),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("guide_hero_connect_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (sensiState.shizukuStatus == ShizukuStatus.NEEDS_PERMISSION) {
                                        localizedText(languageMode, "ALLOW ULTRA FPS IN SHIZUKU", "SHIZUKU তে অনুমতি দিন")
                                    } else {
                                        localizedText(languageMode, "OPEN & START SHIZUKU", "SHIZUKU ওপেন ও চালু করুন")
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        ShizukuStatus.READY -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onTestSensi,
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = VoidBlack),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(localizedText(languageMode, "Test Sensi", "সেন্সি টেস্ট"), fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = onResetDpi,
                                    border = BorderStroke(1.dp, AmberWarm),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberWarm),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(localizedText(languageMode, "Reset DPI", "রিসেট"), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // STEP 1: Install Shizuku
            item {
                VisualStepCard(
                    stepNumber = 1,
                    title = localizedText(languageMode, "Install Shizuku (Mandatory)", "Shizuku অ্যাপ ইনস্টল করুন (আবশ্যক)"),
                    badgeText = if (step1Done) "DONE" else "REQUIRED",
                    accent = if (step1Done) EmeraldSafe else CrimsonAlert,
                    isDone = step1Done
                ) {
                    AsyncImage(
                        model = R.drawable.img_guide_shizuku_setup_1798306406925,
                        contentDescription = "Shizuku installation guide",
                        placeholder = shizukuImgPainter,
                        error = shizukuImgPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, HudBorder, RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    StepBullet(
                        "1",
                        localizedText(
                            languageMode,
                            "Download official Shizuku from Play Store or GitHub (free, no root).",
                            "Play Store অথবা GitHub থেকে আসল Shizuku ডাউনলোড করুন (ফ্রি, রুট লাগে না)।"
                        )
                    )
                    StepBullet(
                        "2",
                        localizedText(
                            languageMode,
                            "It acts as the safe bridge that lets ULTRA FPS adjust DPI & Pointer Speed smoothly.",
                            "এটি ছাড়া ফোন আসল DPI বা Pointer Speed পরিবর্তন করতে দেয় না।"
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onOpenShizukuPlayStore,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = VoidBlack),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("guide_step1_playstore")
                        ) {
                            Text("Play Store", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onOpenShizukuGitHub,
                            border = BorderStroke(1.dp, PlasmaPurple),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PlasmaPurple),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("guide_step1_github")
                        ) {
                            Text("GitHub APK", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // STEP 2: Wireless Debugging Pairing
            item {
                VisualStepCard(
                    stepNumber = 2,
                    title = localizedText(languageMode, "Developer Options & Pairing", "ডেভেলপার অপশন ও Wireless Pairing"),
                    badgeText = "ANDROID 11+",
                    accent = ElectricCyan,
                    isDone = step3Done
                ) {
                    StepBullet(
                        "A",
                        localizedText(
                            languageMode,
                            "Connect to Wi-Fi → Open Settings → About Phone → Tap 'Build Number' 7 times.",
                            "Wi-Fi চালু করুন → Settings → About Phone → 'Build Number' এ ৭ বার ট্যাপ করুন।"
                        )
                    )
                    StepBullet(
                        "B",
                        localizedText(
                            languageMode,
                            "Open Developer Options → Enable 'USB Debugging' & 'Wireless Debugging'.",
                            "Developer Options খুলে 'USB Debugging' এবং 'Wireless Debugging' চালু করুন।"
                        )
                    )
                    StepBullet(
                        "C",
                        localizedText(
                            languageMode,
                            "In Shizuku tap 'Pairing' → Tap 'Pair device with pairing code' → Type the 6-digit code in notification.",
                            "Shizuku তে 'Pairing' এ গিয়ে 'Pair device with pairing code' চাপুন → নোটিফিকেশনে ৬ সংখ্যার কোড বসান।"
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = openDeveloperOptions,
                        border = BorderStroke(1.dp, ElectricCyan),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guide_step2_dev_options")
                    ) {
                        Icon(Icons.Rounded.DeveloperMode, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            localizedText(languageMode, "OPEN DEVELOPER OPTIONS", "DEVELOPER OPTIONS খুলুন"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // STEP 3: Start & Allow
            item {
                VisualStepCard(
                    stepNumber = 3,
                    title = localizedText(languageMode, "Start Shizuku & Allow App", "Shizuku স্টার্ট করুন ও Allow দিন"),
                    badgeText = if (step3Done) "CONNECTED" else "ACTION",
                    accent = if (step3Done) EmeraldSafe else AmberWarm,
                    isDone = step3Done
                ) {
                    StepBullet(
                        "A",
                        localizedText(
                            languageMode,
                            "Return to Shizuku → Tap 'Start' under Wireless Debugging until it says Running.",
                            "Shizuku অ্যাপে ফিরে এসে 'Start' বাটনে চাপ দিন — 'Running' লেখা না আসা পর্যন্ত অপেক্ষা করুন।"
                        )
                    )
                    StepBullet(
                        "B",
                        localizedText(
                            languageMode,
                            "Come back to ULTRA FPS and tap 'ALLOW' below so DPI & Sensi connect automatically.",
                            "এরপর ULTRA FPS এ ফিরে নিচের বাটনে চাপ দিয়ে Allow দিন।"
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onConnectOrAllowShizuku,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (step3Done) EmeraldSafe else AmberWarm,
                            contentColor = VoidBlack
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guide_step3_allow")
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (step3Done) {
                                localizedText(languageMode, "SHIZUKU CONNECTED ✓", "সিজুকা কানেক্টেড ✓")
                            } else {
                                localizedText(languageMode, "CONNECT / ALLOW SHIZUKU", "SHIZUKU কানেক্ট / ALLOW করুন")
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // STEP 4: Auto Game Space Watcher & Overlay
            item {
                VisualStepCard(
                    stepNumber = 4,
                    title = localizedText(languageMode, "Auto Game Space & Floating HUD", "অটো গেম স্পেস ও ফ্লোটিং HUD"),
                    badgeText = if (step4Done) "READY" else "2 TAPS",
                    accent = if (step4Done) EmeraldSafe else PlasmaPurple,
                    isDone = step4Done
                ) {
                    AsyncImage(
                        model = R.drawable.img_guide_gamespace_auto_1798306407633,
                        contentDescription = "Auto Game Space floating HUD illustration",
                        placeholder = gameSpaceImgPainter,
                        error = gameSpaceImgPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, HudBorder, RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = localizedText(
                            languageMode,
                            "Enable Overlay + Usage Access (or Accessibility) so the Pro HUD slides in automatically when Free Fire opens.",
                            "Overlay এবং Usage Access (বা Accessibility) চালু রাখলে ফ্রি ফায়ার খুললেই অটোমেটিক HUD চলে আসবে।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PermissionQuickButton(
                            label = localizedText(languageMode, "Display Over Other Apps", "Overlay অনুমতি"),
                            granted = hasOverlay,
                            onClick = { onOpenPermission(PermissionKey.OVERLAY) }
                        )
                        PermissionQuickButton(
                            label = localizedText(languageMode, "Usage Access (Auto Detect)", "Usage Access (অটো গেম)"),
                            granted = hasUsage,
                            onClick = { onOpenPermission(PermissionKey.USAGE_ACCESS) }
                        )
                        PermissionQuickButton(
                            label = localizedText(languageMode, "Accessibility Instant Watcher", "Accessibility ফাস্ট ডিটেক্ট"),
                            granted = hasAccessibility,
                            onClick = { onOpenPermission(PermissionKey.ACCESSIBILITY) }
                        )
                    }
                }
            }

            // STEP 5: Drag & Lock Fire-Button Calibrator + Double AWM Trick
            item {
                VisualStepCard(
                    stepNumber = 5,
                    title = localizedText(
                        languageMode,
                        "Fire-Button Lock & Double AWM Guide",
                        "ফায়ার বাটন লক ও ডাবল AWM গাইড"
                    ),
                    badgeText = "PRO TIPS",
                    accent = AmberWarm,
                    isDone = false
                ) {
                    AsyncImage(
                        model = R.drawable.img_guide_sensi_dpi_1798306407672,
                        contentDescription = "Sensitivity and Fire-Button calibration guide",
                        placeholder = sensiImgPainter,
                        error = sensiImgPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, HudBorder, RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.GpsFixed, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = localizedText(languageMode, "Fire-Button Calibrator (Drag & Lock):", "ফায়ার বাটন ক্যালিব্রেটর (ড্র্যাগ ও লক):"),
                            style = MaterialTheme.typography.labelLarge,
                            color = ElectricCyan
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    StepBullet(
                        "1",
                        localizedText(
                            languageMode,
                            "Open Free Fire Custom HUD → Turn ON 'CAL' inside the Floating HUD.",
                            "ফ্রি ফায়ারের Custom HUD খুলে ফ্লোটিং HUD থেকে 'CAL' চালু করুন।"
                        )
                    )
                    StepBullet(
                        "2",
                        localizedText(
                            languageMode,
                            "Drag the cyan dashed circle directly onto your Fire Button. Use BTN-/BTN+ to match size (42–50%).",
                            "গোল সার্কেলটি টেনে আপনার আসল ফায়ার বাটনের ওপর বসান এবং BTN-/BTN+ দিয়ে সাইজ মেলান।"
                        )
                    )
                    StepBullet(
                        "3",
                        localizedText(
                            languageMode,
                            "Tap LOCK — touches pass 100% through to Free Fire without blocking or moving!",
                            "এরপর LOCK চাপুন — এতে কোনো টাচ আটকাবে না এবং সার্কেল নড়বেও না!"
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AmberWarm.copy(alpha = 0.12f))
                            .border(1.dp, AmberWarm.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = localizedText(languageMode, "⚡ DOUBLE AWM QUICK-SWITCH TRICK", "⚡ ডাবল AWM ফাস্ট সুইচ রিলোড ট্রিক"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = AmberWarm
                        )
                        Text(
                            text = localizedText(
                                languageMode,
                                "• Free Fire Settings → Controls: Quick Weapon Switch = ON, AWM Sniping = Normal (Hold Fire to Scope).\n" +
                                    "• Combo Rhythm: Scope/Fire Gun A → Tap Quick-Switch → Fire Gun B (cancels bolt animation cleanly).\n" +
                                    "• Honest FPS Tip: Steady HIGH FPS (60/90/120Hz) reduces input lag and makes timing smoother. Lowering FPS does NOT speed up reload!",
                                "• সেটিংস → Controls: Quick Weapon Switch = ON এবং AWM Sniping = Normal রাখুন।\n" +
                                    "• কম্বো: ফায়ার A → ফাস্ট সুইচ ট্যাপ → ফায়ার B (রিলোড অ্যানিমেশন স্কিপ হয়)।\n" +
                                    "• টিপ: স্থির হাই FPS (60/90/120Hz) রাখলে টাচ ল্যাগ কমে ও সুইচ স্মুথ হয়। FPS কমালে রিলোড দ্রুত হয় না!"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            }

            // WEAPON 0-200 CHEAT SHEET
            item {
                HudPanel(borderColor = ElectricCyan.copy(alpha = 0.6f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Layers, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = localizedText(
                                languageMode,
                                "FREE FIRE WEAPON CHEAT SHEET (0–200 SCALE)",
                                "ফ্রি ফায়ার সেন্সি চিট শিট (0–200 স্কেল)"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = ElectricCyan
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = localizedText(
                            languageMode,
                            "Baseline for 6GB / 90Hz devices. Tap 1-TAP, SMG, AR, or AWM inside the HUD for exact tuning for YOUR phone.",
                            "6GB / 90Hz ফোনের রেফারেন্স মান। আপনার ফোনের আসল মান দেখতে HUD থেকে 1-TAP / SMG / AR / AWM সিলেক্ট করুন।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val allPlan = cheatPlans.firstOrNull { it.weaponClass == WeaponClass.ALL_ROUND }
                        if (allPlan != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(VoidBlack.copy(alpha = 0.72f))
                                    .border(1.5.dp, EmeraldSafe.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = "★ ALL-ROUND (BR RANK) — 1 SETUP FOR ALL GUNS",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = EmeraldSafe
                                )
                                Text(
                                    text = "GEN ${allPlan.general} | RED ${allPlan.redDot} | 2X ${allPlan.scope2x} | 4X ${allPlan.scope4x} | SNP ${allPlan.sniperScope} | BTN ${allPlan.fireButtonSizePct}%",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 9.5.sp,
                                    color = TextPrimary
                                )
                            }
                        }
                        cheatPlans.filter { it.weaponClass != WeaponClass.ALL_ROUND }.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { p ->
                                    val accent = when (p.weaponClass) {
                                        WeaponClass.ALL_ROUND -> EmeraldSafe
                                        WeaponClass.ONE_TAP -> ElectricCyan
                                        WeaponClass.SMG_DRAG -> EmeraldSafe
                                        WeaponClass.AR_PRECISION -> PlasmaPurple
                                        WeaponClass.AWM_SNIPER -> AmberWarm
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(VoidBlack.copy(alpha = 0.7f))
                                            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                            .padding(9.dp)
                                    ) {
                                        Text(
                                            text = p.weaponClass.shortCode,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            color = accent
                                        )
                                        Text(
                                            text = "GEN ${p.general} | RED ${p.redDot}",
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 9.5.sp,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "2X ${p.scope2x} | 4X ${p.scope4x}",
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 9.5.sp,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = "SNP ${p.sniperScope} | BTN ${p.fireButtonSizePct}%",
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 9.5.sp,
                                            color = accent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // TROUBLESHOOTING FAQ
            item {
                HudPanel(borderColor = HudBorder) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, tint = PlasmaPurple, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = localizedText(languageMode, "TROUBLESHOOTING FAQ", "সমস্যা ও সমাধান (FAQ)"),
                            style = MaterialTheme.typography.labelLarge,
                            color = PlasmaPurple
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    FaqAccordionItem(
                        question = localizedText(
                            languageMode,
                            "Why did Shizuku stop after restarting my phone?",
                            "ফোন রিস্টার্ট দিলে Shizuku বন্ধ হয়ে যায় কেন?"
                        ),
                        answer = localizedText(
                            languageMode,
                            "Android disables Wireless Debugging on every reboot for security. Turn Wi-Fi ON, enable Wireless Debugging, and tap 'Start' in Shizuku (you do NOT need to re-pair).",
                            "নিরাপত্তার জন্য Android রিস্টার্টে Wireless Debugging বন্ধ করে দেয়। শুধু Wi-Fi অন করে Wireless Debugging চালু করুন এবং Shizuku তে Start চাপুন (আবার Pair করতে হবে না)।"
                        )
                    )
                    FaqAccordionItem(
                        question = localizedText(
                            languageMode,
                            "Xiaomi / Realme / Vivo / Oppo error when changing DPI?",
                            "Xiaomi / Realme / Vivo / Oppo ফোনে DPI পরিবর্তন হচ্ছে না?"
                        ),
                        answer = localizedText(
                            languageMode,
                            "Go to Developer Options → Enable 'USB Debugging (Security settings)' (Xiaomi) or 'Disable permission monitoring' (Realme/Oppo/OnePlus), then retry.",
                            "Developer Options এ গিয়ে 'USB Debugging (Security settings)' (Xiaomi) অথবা 'Disable permission monitoring' (Realme/Oppo/OnePlus) চালু করুন।"
                        )
                    )
                    FaqAccordionItem(
                        question = localizedText(
                            languageMode,
                            "Why does Wireless Debugging need Wi-Fi?",
                            "Wireless Debugging এ Wi-Fi লাগে কেন?"
                        ),
                        answer = localizedText(
                            languageMode,
                            "Android requires a Wi-Fi connection or hotspot to start Shizuku wirelessly. After Shizuku says Running, you can switch back to Mobile Data freely!",
                            "Shizuku স্টার্ট করার সময় Wi-Fi বা হটস্পট লাগে। একবার 'Running' হয়ে গেলে পরে Mobile Data দিয়েই খেলতে পারবেন!"
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun VisualStepCard(
    stepNumber: Int,
    title: String,
    badgeText: String,
    accent: Color,
    isDone: Boolean,
    content: @Composable () -> Unit
) {
    HudPanel(borderColor = accent.copy(alpha = 0.72f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isDone) EmeraldSafe else accent.copy(alpha = 0.22f))
                    .border(1.5.dp, if (isDone) EmeraldSafe else accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isDone) {
                    Icon(Icons.Rounded.Check, contentDescription = "Done", tint = VoidBlack, modifier = Modifier.size(19.dp))
                } else {
                    Text(
                        text = "$stepNumber",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = accent
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            StatusPill(text = badgeText, color = if (isDone) EmeraldSafe else accent)
        }
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun StepBullet(tag: String, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 1.dp)
                .size(20.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(ElectricCyan.copy(alpha = 0.16f))
                .border(1.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = tag,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = ElectricCyan
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PermissionQuickButton(
    label: String,
    granted: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(1.dp, if (granted) EmeraldSafe else HudBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (granted) EmeraldSafe.copy(alpha = 0.12f) else VoidBlack.copy(alpha = 0.35f),
            contentColor = if (granted) EmeraldSafe else TextPrimary
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(
                text = if (granted) "ENABLED ✓" else "ENABLE →",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (granted) EmeraldSafe else AmberWarm
            )
        }
    }
}

@Composable
private fun FaqAccordionItem(question: String, answer: String) {
    var expanded by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(
                    listOf(ObsidianSurface.copy(alpha = 0.9f), VoidBlack.copy(alpha = 0.75f))
                )
            )
            .border(1.dp, if (expanded) ElectricCyan.copy(alpha = 0.5f) else HudBorder, RoundedCornerShape(12.dp))
            .clickable { expanded = !expanded }
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = question,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = ElectricCyan
            )
        }
        AnimatedVisibility(visible = expanded) {
            Text(
                text = answer,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
