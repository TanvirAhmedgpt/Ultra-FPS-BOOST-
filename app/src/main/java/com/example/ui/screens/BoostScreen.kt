package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.BoostReport
import com.example.model.BoostSessionState
import com.example.model.LanguageMode
import com.example.model.OptimizationStep
import com.example.model.OptimizationStepStatus
import com.example.model.RefreshRateDiagnostic
import com.example.ui.components.BoostMasterToggleCard
import com.example.ui.components.HudPanel
import com.example.ui.components.RefreshRateDiagnosticCard
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.UltraBoostReactorButton
import com.example.ui.components.localizedText
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BoostScreen(
    languageMode: LanguageMode,
    deviceProfile: com.example.model.DeviceProfile,
    adaptivePlan: com.example.model.AdaptiveTuningPlan,
    boostState: BoostSessionState,
    refreshDiagnostic: RefreshRateDiagnostic,
    isBoosting: Boolean,
    isBoosted: Boolean,
    steps: List<OptimizationStep>,
    latestReport: BoostReport?,
    settings: com.example.data.preferences.UserSettings,
    sensiState: com.example.model.SensiRuntimeState,
    onToggleBoost: () -> Unit,
    onRunBoost: () -> Unit,
    onSelectSensiPreset: (com.example.model.SensiPreset) -> Unit,
    onChangeSensiBoostPct: (Int) -> Unit,
    onToggleAutoApplySensi: (Boolean) -> Unit,
    onApplySensiNow: () -> Unit,
    onResetSensiDpi: () -> Unit,
    onConnectShizuku: () -> Unit,
    onSelectWeapon: (com.example.model.WeaponClass) -> Unit = {},
    onSelectFeel: (com.example.model.HeadshotFeel) -> Unit = {},
    onActivateHeadshotMode: (com.example.model.WeaponClass) -> Unit = {},
    aiAdvisorState: com.example.ui.ai.AiAdvisorUiState = com.example.ui.ai.AiAdvisorUiState.Idle,
    aiCoachState: com.example.ui.ai.AiCoachChatState = com.example.ui.ai.AiCoachChatState.Idle,
    onAnalyzeWithAi: () -> Unit = {},
    onRunLocalCalibrator: () -> Unit = {},
    onApplyAiRecommendation: (com.example.ui.ai.AiDeviceRecommendation) -> Unit = {},
    onAskAiCoach: (String) -> Unit = {},
    onOpenSetupGuide: () -> Unit,
    onOpenDeveloper: () -> Unit = {},
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        ScreenTopBar(
            title = "ULTRA BOOST",
            subtitle = localizedText(
                languageMode,
                "Boost ON/OFF • Auto Refresh & Thermal Guard",
                "বুস্ট ON/OFF • অটো রিফ্রেশ ও থার্মাল গার্ড"
            ),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BoostMasterToggleCard(
                    languageMode = languageMode,
                    boostState = boostState,
                    onToggleBoost = onToggleBoost
                )
            }

            item {
                com.example.ui.components.AiDeviceAdvisorCard(
                    languageMode = languageMode,
                    deviceProfile = deviceProfile,
                    deviceTier = adaptivePlan.tier,
                    advisorState = aiAdvisorState,
                    coachState = aiCoachState,
                    onAnalyzeClick = onAnalyzeWithAi,
                    onRunLocalCalibrator = onRunLocalCalibrator,
                    onApplyRecommendation = onApplyAiRecommendation,
                    onAskCoach = onAskAiCoach
                )
            }

            if (sensiState.activeTweaksSummaryEn.isNotBlank()) {
                item {
                    HudPanel(borderColor = EmeraldSafe.copy(alpha = 0.6f), accentGlow = EmeraldSafe) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = localizedText(
                                        languageMode,
                                        "Active Shizuku Tweaks",
                                        "চালু থাকা সিজুকা টিউনিং"
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldSafe
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = localizedText(
                                        languageMode,
                                        sensiState.activeTweaksSummaryEn,
                                        sensiState.activeTweaksSummaryBn
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                            StatusPill(text = "LIVE", color = EmeraldSafe)
                        }
                    }
                }
            }

            item {
                RefreshRateDiagnosticCard(
                    languageMode = languageMode,
                    diag = refreshDiagnostic
                )
            }

            item {
                AdaptiveTierCard(
                    languageMode = languageMode,
                    deviceProfile = deviceProfile,
                    plan = adaptivePlan
                )
            }

            item {
                com.example.ui.components.GamingSensiCard(
                    languageMode = languageMode,
                    selectedPreset = settings.sensiPreset,
                    autoApplyOnGame = settings.autoApplySensiOnGame,
                    customBoostPct = settings.customSensiBoostPct,
                    runtimeState = sensiState,
                    onSelectPreset = onSelectSensiPreset,
                    onChangeBoostPct = onChangeSensiBoostPct,
                    onToggleAutoApply = onToggleAutoApplySensi,
                    onApplyNow = onApplySensiNow,
                    onResetDpi = onResetSensiDpi,
                    onConnectShizuku = onConnectShizuku,
                    onOpenGuide = onOpenSetupGuide
                )
            }

            item {
                FreeFireNonRootGuideCard(
                    languageMode = languageMode,
                    maxHz = refreshDiagnostic.maxSupportedHz.toInt().coerceAtLeast(60)
                )
            }

            item {
                com.example.ui.components.HeadshotProLabCard(
                    languageMode = languageMode,
                    deviceProfile = deviceProfile,
                    selectedWeapon = settings.weaponClass,
                    selectedFeel = settings.headshotFeel,
                    onSelectWeapon = onSelectWeapon,
                    onSelectFeel = onSelectFeel,
                    onActivateHeadshotMode = onActivateHeadshotMode,
                    manualDpiBoostPct = if (settings.sensiPreset == com.example.model.SensiPreset.OFF) 0 else settings.customSensiBoostPct
                )
            }

            item {
                com.example.ui.components.DragPracticeCard(
                    languageMode = languageMode,
                    selectedWeapon = settings.weaponClass,
                    selectedFeel = settings.headshotFeel,
                    fireButtonSizePct = settings.fireGuideScalePct
                )
            }

            item {
                HudPanel(
                    borderColor = if (isBoosted) EmeraldSafe else ElectricCyan.copy(alpha = 0.65f),
                    accentGlow = if (isBoosted) EmeraldSafe else PlasmaPurple
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        UltraBoostReactorButton(
                            isBoosting = isBoosting,
                            isBoosted = isBoosted,
                            statusLabel = if (isBoosting) "RUNNING" else if (isBoosted) "ACTIVE" else "RUN BOOST",
                            subLabel = localizedText(
                                languageMode,
                                "Full System Diagnosis & Safe Boost",
                                "সম্পূর্ণ ডায়াগনোসিস ও নিরাপদ বুস্ট"
                            ),
                            onClick = onRunBoost
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = localizedText(
                                languageMode,
                                "Closing, minimizing, or hiding the floating panel NEVER turns Boost OFF.",
                                "ফ্লোটিং প্যানেল ক্লোজ, মিনিমাইজ বা হাইড করলে বুস্ট কখনো বন্ধ হবে না।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = ElectricCyan.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            if (latestReport != null) {
                item {
                    HudPanel(borderColor = EmeraldSafe, accentGlow = EmeraldSafe) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = localizedText(languageMode, "BEFORE vs AFTER", "আগে ও পরে তুলনা"),
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldSafe
                            )
                            StatusPill(text = latestReport.profileApplied, color = ElectricCyan)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        ComparisonRow("Available RAM", "${latestReport.beforeAvailRamMb} MB", "${latestReport.afterAvailRamMb} MB")
                        ComparisonRow("Battery Temp", "${latestReport.beforeTempC}°C", "${latestReport.afterTempC}°C")
                        ComparisonRow("Network Ping", latestReport.beforePingMs?.let { "${it} ms" } ?: "N/A", latestReport.afterPingMs?.let { "${it} ms" } ?: "N/A")
                        ComparisonRow("Display Refresh", "${latestReport.refreshRateHz.toInt()} Hz", "${refreshDiagnostic.currentHz.toInt()} Hz")
                    }
                }
            }

            item {
                Text(
                    text = localizedText(languageMode, "OPTIMIZATION PIPELINE", "অপ্টিমাইজেশন ধাপসমূহ"),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
            }

            items(steps, key = { it.id }) { step ->
                val accent = when (step.status) {
                    OptimizationStepStatus.DONE -> EmeraldSafe
                    OptimizationStepStatus.RUNNING -> ElectricCyan
                    OptimizationStepStatus.LIMITED -> AmberWarm
                    OptimizationStepStatus.PENDING -> HudBorder
                }
                HudPanel(borderColor = accent) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        when (step.status) {
                            OptimizationStepStatus.RUNNING -> CircularProgressIndicator(
                                color = ElectricCyan,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(22.dp)
                            )
                            OptimizationStepStatus.DONE -> Icon(Icons.Rounded.CheckCircle, "Done", tint = EmeraldSafe, modifier = Modifier.size(22.dp))
                            OptimizationStepStatus.LIMITED -> Icon(Icons.Rounded.Info, "Device Limited", tint = AmberWarm, modifier = Modifier.size(22.dp))
                            OptimizationStepStatus.PENDING -> Icon(Icons.Rounded.Schedule, "Pending", tint = TextSecondary, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = localizedText(languageMode, step.titleEn, step.titleBn),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusPill(
                                    text = when (step.status) {
                                        OptimizationStepStatus.DONE -> "DONE"
                                        OptimizationStepStatus.RUNNING -> "ACTIVE"
                                        OptimizationStepStatus.LIMITED -> "OS LIMIT"
                                        OptimizationStepStatus.PENDING -> "READY"
                                    },
                                    color = accent
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = localizedText(languageMode, step.detailEn, step.detailBn),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            item {
                com.example.ui.components.DeveloperCompactTouchStrip(
                    languageMode = languageMode,
                    sourceTag = "Boost Engine",
                    onOpenProfile = onOpenDeveloper
                )
            }
        }
    }
}

@Composable
private fun ComparisonRow(label: String, before: String, after: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(
            text = "$before  →  $after",
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary
        )
    }
}

@Composable
private fun FreeFireNonRootGuideCard(
    languageMode: LanguageMode,
    maxHz: Int
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val commands = buildString {
        appendLine("adb shell cmd game mode performance com.dts.freefireth")
        appendLine("adb shell cmd game mode performance com.dts.freefiremax")
        if (maxHz >= 90) {
            appendLine("adb shell settings put system peak_refresh_rate $maxHz.0")
        }
    }.trim()

    HudPanel(
        borderColor = PlasmaPurple.copy(alpha = 0.65f),
        accentGlow = PlasmaPurple
    ) {
        Text(
            text = localizedText(
                languageMode,
                "Why Free Fire Stays at 60 FPS (Non-Root)",
                "ফ্রি ফায়ার ৬০ FPS-এ আটকে থাকলে করণীয়"
            ),
            style = MaterialTheme.typography.titleMedium,
            color = PlasmaPurple
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = localizedText(
                languageMode,
                "Android forbids normal apps from modifying Free Fire's internal FPS cap or GPU clocks. Real ways to unlock smoother play without root:\n1) Inside Free Fire → Display → High FPS (ON/High)\n2) Phone Display → High Refresh Rate (${maxHz}Hz) & Battery Saver OFF\n3) Free Fire App Info → Battery → Unrestricted\n4) Optional Android 12+ Game Mode via ADB / Shizuku:",
                "নন-রুট অ্যান্ড্রয়েডে সাধারণ অ্যাপ ফ্রি ফায়ারের ভেতরের ৬০ FPS লক বা GPU ক্লক বদলাতে পারে না। আসল উপায়:\n১) ফ্রি ফায়ার → Display → High FPS চালু করুন\n২) ফোন Display → ${maxHz}Hz চালু ও ব্যাটারি সেভার বন্ধ করুন\n৩) Free Fire App Info → Battery → Unrestricted দিন\n৪) ঐচ্ছিক Android 12+ Game Mode (ADB / Shizuku কমান্ড):"
            ),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = commands,
            fontFamily = com.example.ui.theme.JetBrainsMonoFamily,
            style = MaterialTheme.typography.labelSmall,
            color = ElectricCyan
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            androidx.compose.material3.OutlinedButton(
                onClick = {
                    val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    cm.setPrimaryClip(android.content.ClipData.newPlainText("ULTRA FPS ADB Commands", commands))
                    android.widget.Toast.makeText(context, "Copied official Game Mode commands", android.widget.Toast.LENGTH_SHORT).show()
                },
                border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.7f)),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = localizedText(languageMode, "Copy Commands", "কমান্ড কপি"),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
            }
            androidx.compose.material3.OutlinedButton(
                onClick = {
                    com.example.engine.PermissionHelper.openAppDetailsSettings(context, "com.dts.freefireth")
                },
                border = androidx.compose.foundation.BorderStroke(1.dp, PlasmaPurple.copy(alpha = 0.7f)),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = PlasmaPurple),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = localizedText(languageMode, "Free Fire Info", "ফ্রি ফায়ার সেটিংস"),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
            }
        }
    }
}


@Composable
private fun AdaptiveTierCard(
    languageMode: LanguageMode,
    deviceProfile: com.example.model.DeviceProfile,
    plan: com.example.model.AdaptiveTuningPlan
) {
    val tierColor = when (plan.tier) {
        com.example.model.DeviceTier.LOW -> AmberWarm
        com.example.model.DeviceTier.MID -> ElectricCyan
        com.example.model.DeviceTier.HIGH -> EmeraldSafe
        com.example.model.DeviceTier.FLAGSHIP -> PlasmaPurple
    }
    HudPanel(borderColor = tierColor.copy(alpha = 0.7f), accentGlow = tierColor) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = localizedText(
                        languageMode,
                        "Auto Device Tier Engine",
                        "অটো ডিভাইস পারফরম্যান্স টিয়ার"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "${deviceProfile.totalRamMb / 1024} GB RAM • ${deviceProfile.cpuCores} Cores • ${deviceProfile.maxSupportedRefreshRateHz.toInt()} Hz",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            StatusPill(
                text = localizedText(languageMode, plan.tier.labelEn, plan.tier.labelBn),
                color = tierColor
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = localizedText(languageMode, plan.strategyNoteEn, plan.strategyNoteBn),
            style = MaterialTheme.typography.bodySmall,
            color = tierColor
        )
        Spacer(modifier = Modifier.height(6.dp))
        ComparisonRow(
            localizedText(languageMode, "Free Fire Graphics", "ফ্রি ফায়ার গ্রাফিক্স"),
            localizedText(languageMode, plan.recommendedGraphicsEn, plan.recommendedGraphicsBn),
            localizedText(languageMode, plan.recommendedFpsEn, plan.recommendedFpsBn)
        )
        ComparisonRow(
            localizedText(languageMode, "HUD Overhead", "অ্যাপ ওভারহেড"),
            if (plan.lowOverheadMode) "Ultra-Light (${plan.watcherPollMs}ms)" else "Active (${plan.watcherPollMs}ms)",
            "Fire: ${plan.recommendedFireButton}"
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = plan.recommendedSensitivity,
            fontFamily = com.example.ui.theme.JetBrainsMonoFamily,
            style = MaterialTheme.typography.labelSmall,
            color = ElectricCyan
        )
    }
}
