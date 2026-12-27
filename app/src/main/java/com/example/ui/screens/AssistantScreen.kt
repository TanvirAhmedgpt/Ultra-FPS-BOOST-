package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.data.preferences.UserSettings
import com.example.engine.PermissionHelper
import com.example.model.BoostSessionState
import com.example.model.FloatingPanelMode
import com.example.model.LanguageMode
import com.example.model.LiveTelemetry
import com.example.ui.components.BoostMasterToggleCard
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
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import java.util.Locale

@Composable
fun AssistantScreen(
    languageMode: LanguageMode,
    settings: UserSettings,
    telemetry: LiveTelemetry,
    boostState: BoostSessionState,
    sensiState: com.example.model.SensiRuntimeState,
    assistantRunning: Boolean,
    assistantMinimized: Boolean,
    onToggleBoost: () -> Unit,
    onExpandHud: () -> Unit,
    onMinimizeBubble: () -> Unit,
    onHidePanel: () -> Unit,
    onRestoreHud: () -> Unit,
    onResetPosition: () -> Unit,
    onStopOverlay: () -> Unit,
    onToggleAutoStart: (Boolean) -> Unit,
    onToggleAutoFreeFire: (Boolean) -> Unit,
    onToggleMaxRefresh: (Boolean) -> Unit,
    onToggleAutoDnd: (Boolean) -> Unit,
    onSelectSensiPreset: (com.example.model.SensiPreset) -> Unit,
    onChangeSensiBoostPct: (Int) -> Unit,
    onToggleAutoApplySensi: (Boolean) -> Unit,
    onApplySensiNow: () -> Unit,
    onResetSensiDpi: () -> Unit,
    onConnectShizuku: () -> Unit,
    onToggleCrosshair: (Boolean) -> Unit,
    onToggleHeadMarker: (Boolean) -> Unit = {},
    onToggleDragGuide: (Boolean) -> Unit = {},
    onChangeDragGuideHeight: (Int) -> Unit = {},
    onToggleFireButtonGuide: (Boolean) -> Unit = {},
    onToggleFireGuideLocked: (Boolean) -> Unit = {},
    onChangeFireGuideScale: (Int) -> Unit = {},
    onResetFireGuidePosition: () -> Unit = {},
    onSelectCrosshairStyle: (com.example.model.CrosshairStyle) -> Unit,
    onSelectCrosshairColor: (com.example.model.CrosshairColor) -> Unit,
    onChangeCrosshairScale: (Int) -> Unit,
    onChangeCrosshairAlpha: (Int) -> Unit,
    onChangeCrosshairOffsetY: (Int) -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenSetupGuide: () -> Unit,
    onOpenDeveloper: () -> Unit = {},
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val hasOverlay = PermissionHelper.canDrawOverlays(context)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_assistant_badge_1798286601793)
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        ScreenTopBar(
            title = localizedText(languageMode, "Floating Gaming HUD", "ফ্লোটিং গেমিং HUD"),
            subtitle = localizedText(
                languageMode,
                "Glass HUD • Draggable Bubble • Hide & Restore",
                "গ্লাস HUD • ড্র্যাগেবল বাবল • হাইড ও রিস্টোর"
            ),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Boost Master Switch (Decoupled from panel visibility!)
            item {
                BoostMasterToggleCard(
                    languageMode = languageMode,
                    boostState = boostState,
                    onToggleBoost = onToggleBoost
                )
            }

            // Status Banner
            item {
                val statusLabel = when {
                    assistantRunning && boostState.panelMode == FloatingPanelMode.EXPANDED -> "HUD EXPANDED"
                    assistantRunning && (assistantMinimized || boostState.panelMode == FloatingPanelMode.MINIMIZED_BUBBLE) -> "MINIMIZED BUBBLE"
                    assistantRunning && boostState.panelMode == FloatingPanelMode.HIDDEN -> "HIDDEN (BOOST ALIVE)"
                    else -> "STANDBY"
                }
                val statusColor = when {
                    assistantRunning && boostState.panelMode == FloatingPanelMode.HIDDEN -> AmberWarm
                    assistantRunning -> EmeraldSafe
                    else -> TextSecondary
                }
                HudPanel(borderColor = statusColor, accentGlow = if (assistantRunning) ElectricCyan else PlasmaPurple) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_assistant_badge_1798286601793,
                            contentDescription = "Floating HUD Core",
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, ElectricCyan.copy(alpha = 0.75f), CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            StatusPill(text = statusLabel, color = statusColor)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "Safe Background Continuity",
                                    "ব্যাকগ্রাউন্ড সার্ভিস নিরাপদ থাকে"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "X closes only the visible panel. Minimize makes a draggable bubble. Hide clears everything without stopping Boost.",
                                    "X শুধু প্যানেল বন্ধ করে। Minimize বাবল বানায়। Hide সব লুকায় কিন্তু বুস্ট বন্ধ হয় না।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            if (!hasOverlay) {
                item {
                    HudPanel(borderColor = AmberWarm, accentGlow = AmberWarm) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = AmberWarm)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = localizedText(languageMode, "Overlay Permission Required", "ওভারলে অনুমতি প্রয়োজন"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = localizedText(
                                        languageMode,
                                        "Enable Display Over Other Apps to show the floating HUD & bubble.",
                                        "ফ্লোটিং HUD ও বাবল দেখাতে Display Over Other Apps চালু করুন।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Button(
                                onClick = onOpenPermissions,
                                colors = ButtonDefaults.buttonColors(containerColor = AmberWarm, contentColor = VoidBlack),
                                modifier = Modifier.testTag("assistant_grant_overlay_button")
                            ) {
                                Text("SETUP", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Full HUD Control Deck: Expand / Restore / Minimize Bubble / Hide / Reset / Stop
            item {
                HudPanel(borderColor = ElectricCyan.copy(alpha = 0.55f)) {
                    Text(
                        text = localizedText(languageMode, "HUD PANEL CONTROLS", "প্যানেল কন্ট্রোল"),
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricCyan
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (!hasOverlay) {
                                    Toast.makeText(context, "Grant Overlay permission first", Toast.LENGTH_SHORT).show()
                                    onOpenPermissions()
                                } else {
                                    if (assistantRunning) onRestoreHud() else onExpandHud()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = VoidBlack),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("start_assistant_button")
                        ) {
                            Icon(Icons.Rounded.OpenInFull, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                localizedText(
                                    languageMode,
                                    if (boostState.panelMode == FloatingPanelMode.HIDDEN && assistantRunning) "RESTORE" else "EXPAND HUD",
                                    if (boostState.panelMode == FloatingPanelMode.HIDDEN && assistantRunning) "রিস্টোর" else "খুলুন"
                                ),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                if (!hasOverlay) {
                                    onOpenPermissions()
                                } else {
                                    onMinimizeBubble()
                                }
                            },
                            border = BorderStroke(1.dp, PlasmaPurple),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PlasmaPurple),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("start_minimized_handle_button")
                        ) {
                            Icon(Icons.Rounded.BubbleChart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(localizedText(languageMode, "BUBBLE", "বাবল"), fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onHidePanel,
                            border = BorderStroke(1.dp, AmberWarm),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberWarm),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hide_assistant_button")
                        ) {
                            Icon(Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(localizedText(languageMode, "HIDE ONLY", "হাইড করুন"), fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onResetPosition,
                            border = BorderStroke(1.dp, NeonBlue),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonBlue),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reset_hud_position_button")
                        ) {
                            Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(localizedText(languageMode, "RESET POS", "পজিশন"), fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onStopOverlay,
                        border = BorderStroke(1.dp, CrimsonAlert),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stop_assistant_button")
                    ) {
                        Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(localizedText(languageMode, "STOP OVERLAY SERVICE", "ওভারলে সার্ভিস বন্ধ করুন"), fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Live Unified Glassmorphism Preview
            item {
                HudPanel(borderColor = HudBorder) {
                    Text(
                        text = localizedText(languageMode, "UNIFIED PRO HUD PREVIEW", "একক প্রো HUD প্রিভিউ"),
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricCyan
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(VoidBlack.copy(alpha = 0.96f), HudCardElevated.copy(alpha = 0.88f))
                                    )
                                )
                                .border(1.5.dp, ElectricCyan, RoundedCornerShape(18.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("ULTRA FPS • PRO TURBO", fontSize = 10.5.sp, color = ElectricCyan, fontWeight = FontWeight.Bold)
                                Text("—  👁  ✕", fontSize = 10.5.sp, color = TextSecondary)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            PreviewRow(
                                "FPS", if (telemetry.appUiFps > 0f) "${telemetry.appUiFps.toInt()}" else "--",
                                "HZ", "${telemetry.displayRefreshRateHz.toInt()}Hz"
                            )
                            PreviewRow(
                                "TEMP", "${telemetry.batteryTempCelsius.toInt()}°C",
                                "PING", telemetry.networkPingMs?.let { "${it}ms" } ?: "--"
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                val allSel = settings.weaponClass == com.example.model.WeaponClass.ALL_ROUND
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if (allSel) EmeraldSafe else HudCardElevated)
                                        .padding(vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "★ ALL-ROUND (BR)",
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (allSel) VoidBlack else TextSecondary
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    com.example.model.WeaponClass.entries
                                        .filter { it != com.example.model.WeaponClass.ALL_ROUND }
                                        .forEach { wc ->
                                            val selected = wc == settings.weaponClass
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(5.dp))
                                                    .background(if (selected) ElectricCyan else HudCardElevated)
                                                    .padding(vertical = 2.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = wc.shortCode,
                                                    fontSize = 7.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (selected) VoidBlack else TextSecondary
                                                )
                                            }
                                        }
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            PreviewRow("0–200 SCALE", "GEN/SNP", "DPI", "+${settings.customSensiBoostPct}%")
                            PreviewRow("AIM • RAIL • CAL", "LOCK", "BOOST", if (boostState.isBoostActive) "ON" else "OFF")
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .background(VoidBlack.copy(alpha = 0.94f))
                                    .border(2.dp, if (boostState.isBoostActive) EmeraldSafe else ElectricCyan, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = if (telemetry.appUiFps > 0f) "${telemetry.appUiFps.toInt()}" else "PRO",
                                        fontSize = 11.sp,
                                        color = ElectricCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (settings.customSensiBoostPct > 0) "+${settings.customSensiBoostPct}%" else "HUD",
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 8.sp,
                                        color = TextPrimary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = localizedText(languageMode, "Tap Bubble\nOpens HUD", "বাবল ট্যাপে\nএকই HUD"),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Smart Automation Switches
            item {
                HudPanel(borderColor = HudBorder) {
                    ToggleRow(
                        title = localizedText(languageMode, "Auto Game Space Mode", "অটো গেম স্পেস মোড"),
                        subtitle = localizedText(languageMode, "Works even WITHOUT opening ULTRA FPS! Auto-turns Boost ON & slides side edge bar when any game opens (needs Usage Access + Overlay).", "অ্যাপ না খুলেই ফ্রি ফায়ার বা যেকোনো গেমে ঢুকলে অটোমেটিক বুস্ট ও গেম স্পেস বার চলে আসবে (Usage Access + Overlay লাগবে)।"),
                        checked = settings.autoStartAssistant,
                        onCheckedChange = onToggleAutoStart,
                        tag = "assistant_auto_start_switch"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ToggleRow(
                        title = localizedText(languageMode, "Auto Free Fire Profile", "অটো ফ্রি ফায়ার প্রোফাইল"),
                        subtitle = localizedText(languageMode, "Detects Free Fire & MAX and switches to compatible profile.", "ফ্রি ফায়ার শনাক্ত হলেই কম্প্যাটিবল প্রোফাইল চালু হয়।"),
                        checked = settings.autoDetectFreeFire,
                        onCheckedChange = onToggleAutoFreeFire,
                        tag = "assistant_freefire_switch"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ToggleRow(
                        title = localizedText(languageMode, "Request Max Refresh Rate", "সর্বোচ্চ রিফ্রেশ রেট অনুরোধ"),
                        subtitle = localizedText(languageMode, "Requests 120/140Hz mode safely via Android API while Boost is ON.", "বুস্ট চালু থাকলে সর্বোচ্চ সমর্থিত Hz অনুরোধ করে।"),
                        checked = settings.requestMaxRefreshRate,
                        onCheckedChange = onToggleMaxRefresh,
                        tag = "assistant_max_hz_switch"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ToggleRow(
                        title = localizedText(languageMode, "Auto DND (Emergency-Safe)", "অটো DND (ইমারজেন্সি-সেফ)"),
                        subtitle = localizedText(
                            languageMode,
                            "OFF by default so you NEVER miss emergency calls. Even when ON, repeat callers & starred contacts still ring. Toggle anytime from the Game Space bar.",
                            "জরুরি কল মিস না হওয়ার জন্য এটি ডিফল্টভাবে OFF থাকে। ON করলেও বারবার কল ও স্টার্ড কন্টাক্ট রিং হবে। গেম স্পেস বার থেকেও অন/অফ করা যাবে।"
                        ),
                        checked = settings.autoDndOnBoost,
                        onCheckedChange = onToggleAutoDnd,
                        tag = "assistant_auto_dnd_switch"
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = onOpenSetupGuide,
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.8f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("assistant_open_setup_guide_button")
                    ) {
                        Text(
                            text = localizedText(
                                languageMode,
                                "Open Illustrated Setup Guide (Instant Auto Game Space + Shizuku)",
                                "ছবি ও অ্যানিমেটেড সেটআপ গাইড (অটো গেম স্পেস + সিজুকা)"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                val intent = android.content.Intent("android.settings.ZEN_MODE_PRIORITY_SETTINGS").apply {
                                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            }.onFailure {
                                onOpenPermissions()
                            }
                        },
                        border = BorderStroke(1.dp, AmberWarm.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberWarm),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("assistant_dnd_emergency_settings_button")
                    ) {
                        Text(
                            text = localizedText(
                                languageMode,
                                "Configure Emergency Call Exceptions",
                                "জরুরি কলের অনুমতি সেটিংস দেখুন"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Real Gaming Sensi & DPI Control inside HUD tab too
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

            // Free Fire-Only Visual Crosshair Reticle (100% visual, zero touch/aim injection)
            item {
                HudPanel(borderColor = PlasmaPurple.copy(alpha = 0.65f), accentGlow = PlasmaPurple) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "Free Fire Visual Aim Reticle",
                                    "ফ্রি ফায়ার ভিজ্যুয়াল এইম রেটিকেল"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = ElectricCyan
                            )
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "Purely visual center reticle shown ONLY in Free Fire. Zero auto-aim or touch hack — 100% safe.",
                                    "শুধুমাত্র ফ্রি ফায়ারে স্ক্রিনের মাঝে ভিজ্যুয়াল রেটিকেল দেখায়। কোনো অটো-এইম/হ্যাক নেই।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = settings.crosshairEnabled,
                            onCheckedChange = onToggleCrosshair,
                            colors = SwitchDefaults.colors(checkedThumbColor = VoidBlack, checkedTrackColor = ElectricCyan),
                            modifier = Modifier.testTag("assistant_crosshair_switch")
                        )
                    }
                    if (settings.crosshairEnabled) {
                        Spacer(modifier = Modifier.height(10.dp))

                        // Live visual preview box
                        val previewTint = androidx.compose.ui.graphics.Color(settings.crosshairColor.argb)
                            .copy(alpha = settings.crosshairAlpha / 100f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(74.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(VoidBlack.copy(alpha = 0.9f))
                                .border(1.dp, HudBorder, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val s = settings.crosshairScale / 100f
                                val gap = 4.dp.toPx() * s
                                val arm = 9.dp.toPx() * s

                                when (settings.crosshairStyle) {
                                    com.example.model.CrosshairStyle.DOT -> {
                                        drawCircle(previewTint, radius = 2.8.dp.toPx() * s, center = androidx.compose.ui.geometry.Offset(cx, cy))
                                    }
                                    com.example.model.CrosshairStyle.RING -> {
                                        drawCircle(previewTint, radius = 8.dp.toPx() * s, center = androidx.compose.ui.geometry.Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
                                        drawCircle(previewTint, radius = 2.dp.toPx() * s, center = androidx.compose.ui.geometry.Offset(cx, cy))
                                    }
                                    com.example.model.CrosshairStyle.PRECISION -> {
                                        drawLine(previewTint, androidx.compose.ui.geometry.Offset(cx - gap - arm, cy), androidx.compose.ui.geometry.Offset(cx - gap, cy), strokeWidth = 2.dp.toPx())
                                        drawLine(previewTint, androidx.compose.ui.geometry.Offset(cx + gap, cy), androidx.compose.ui.geometry.Offset(cx + gap + arm, cy), strokeWidth = 2.dp.toPx())
                                        drawLine(previewTint, androidx.compose.ui.geometry.Offset(cx, cy + gap), androidx.compose.ui.geometry.Offset(cx, cy + gap + arm), strokeWidth = 2.dp.toPx())
                                        drawCircle(previewTint, radius = 2.dp.toPx() * s, center = androidx.compose.ui.geometry.Offset(cx, cy))
                                    }
                                    com.example.model.CrosshairStyle.CROSS -> {
                                        drawLine(previewTint, androidx.compose.ui.geometry.Offset(cx - gap - arm, cy), androidx.compose.ui.geometry.Offset(cx - gap, cy), strokeWidth = 2.dp.toPx())
                                        drawLine(previewTint, androidx.compose.ui.geometry.Offset(cx + gap, cy), androidx.compose.ui.geometry.Offset(cx + gap + arm, cy), strokeWidth = 2.dp.toPx())
                                        drawLine(previewTint, androidx.compose.ui.geometry.Offset(cx, cy - gap - arm), androidx.compose.ui.geometry.Offset(cx, cy - gap), strokeWidth = 2.dp.toPx())
                                        drawLine(previewTint, androidx.compose.ui.geometry.Offset(cx, cy + gap), androidx.compose.ui.geometry.Offset(cx, cy + gap + arm), strokeWidth = 2.dp.toPx())
                                        drawCircle(previewTint, radius = 1.6.dp.toPx() * s, center = androidx.compose.ui.geometry.Offset(cx, cy))
                                    }
                                }
                            }
                            Text(
                                text = localizedText(languageMode, "LIVE PREVIEW", "প্রিভিউ"),
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 8.sp,
                                color = TextSecondary,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = localizedText(languageMode, "Reticle Style", "স্টাইল"),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            com.example.model.CrosshairStyle.entries.forEach { st ->
                                val selected = settings.crosshairStyle == st
                                OutlinedButton(
                                    onClick = { onSelectCrosshairStyle(st) },
                                    border = BorderStroke(1.dp, if (selected) ElectricCyan else HudBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (selected) ElectricCyan.copy(alpha = 0.2f) else VoidBlack.copy(alpha = 0.3f),
                                        contentColor = if (selected) ElectricCyan else TextSecondary
                                    ),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(st.label, fontSize = 10.sp, maxLines = 1, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = localizedText(languageMode, "Reticle Color", "রং"),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            com.example.model.CrosshairColor.entries.forEach { col ->
                                val selected = settings.crosshairColor == col
                                val tint = androidx.compose.ui.graphics.Color(col.argb)
                                OutlinedButton(
                                    onClick = { onSelectCrosshairColor(col) },
                                    border = BorderStroke(1.dp, if (selected) tint else HudBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (selected) tint.copy(alpha = 0.2f) else VoidBlack.copy(alpha = 0.3f),
                                        contentColor = tint
                                    ),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(col.label, fontSize = 10.sp, maxLines = 1, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        ReticleSliderRow(
                            label = localizedText(languageMode, "Size: ${settings.crosshairScale}%", "সাইজ: ${settings.crosshairScale}%"),
                            value = settings.crosshairScale.toFloat(),
                            range = 70f..150f,
                            onChange = { onChangeCrosshairScale(it.toInt()) }
                        )
                        ReticleSliderRow(
                            label = localizedText(languageMode, "Opacity: ${settings.crosshairAlpha}%", "স্বচ্ছতা: ${settings.crosshairAlpha}%"),
                            value = settings.crosshairAlpha.toFloat(),
                            range = 35f..100f,
                            onChange = { onChangeCrosshairAlpha(it.toInt()) }
                        )
                        ReticleSliderRow(
                            label = localizedText(languageMode, "Vertical Offset (Y): ${settings.crosshairOffsetYDp}dp", "উপরে-নিচে (Y): ${settings.crosshairOffsetYDp}dp"),
                            value = settings.crosshairOffsetYDp.toFloat(),
                            range = -30f..30f,
                            onChange = { onChangeCrosshairOffsetY(it.toInt()) }
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        ToggleRow(
                            title = localizedText(languageMode, "Head-Level Lock Target Ring", "হেড-লেভেল লক টার্গেট রিং"),
                            subtitle = localizedText(
                                languageMode,
                                "Shows a subtle green head ring just above center so you keep resting aim at upper chest/neck before dragging.",
                                "মেইন এইমের একটু উপরে সবুজ হেড-টার্গেট রিং দেখায়—বুক বরাবর রাখলে হালকা ড্র্যাগেই হেডে লাগে।"
                            ),
                            checked = settings.headMarkerEnabled,
                            onCheckedChange = onToggleHeadMarker,
                            tag = "assistant_head_marker_switch"
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        ToggleRow(
                            title = localizedText(languageMode, "Vertical Drag-Head Guide Rail", "ভার্টিক্যাল ড্র্যাগ-হেড গাইড লাইন"),
                            subtitle = localizedText(
                                languageMode,
                                "Adds upward chevron alignment rail below the crosshair for straight chest-to-head drag muscle memory.",
                                "সোজা উপরে ড্র্যাগ করার অভ্যাস গড়তে নিচে হালকা তীর চিহ্ন গাইড দেখায়।"
                            ),
                            checked = settings.dragGuideEnabled,
                            onCheckedChange = onToggleDragGuide,
                            tag = "assistant_drag_rail_switch"
                        )
                        if (settings.dragGuideEnabled) {
                            ReticleSliderRow(
                                label = localizedText(languageMode, "Drag Rail Length: ${settings.dragGuideHeightDp}dp", "ড্র্যাগ লাইন দৈর্ঘ্য: ${settings.dragGuideHeightDp}dp"),
                                value = settings.dragGuideHeightDp.toFloat(),
                                range = 48f..140f,
                                onChange = { onChangeDragGuideHeight(it.toInt()) }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        ToggleRow(
                            title = localizedText(languageMode, "Fire-Button Sweet-Spot Calibrator", "ফায়ার বাটন পজিশন ক্যালিব্রেটর"),
                            subtitle = localizedText(
                                languageMode,
                                "Drag circle onto your Fire Button in Custom HUD, resize it, then tap LOCK so touches pass 100% through!",
                                "গোল সার্কেলটি ফায়ার বাটনের ওপর টেনে বসান, সাইজ মেলান, তারপর LOCK করুন — কোনো টাচ আটকাবে না!"
                            ),
                            checked = settings.fireButtonGuideEnabled,
                            onCheckedChange = onToggleFireButtonGuide,
                            tag = "assistant_fire_calibrator_switch"
                        )
                        if (settings.fireButtonGuideEnabled) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(VoidBlack.copy(alpha = 0.55f))
                                    .border(
                                        1.dp,
                                        if (settings.fireGuideLocked) EmeraldSafe.copy(alpha = 0.65f) else AmberWarm.copy(alpha = 0.65f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = { onToggleFireGuideLocked(!settings.fireGuideLocked) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (settings.fireGuideLocked) EmeraldSafe else AmberWarm,
                                            contentColor = VoidBlack
                                        ),
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .testTag("assistant_fire_cal_lock_button")
                                    ) {
                                        Text(
                                            text = if (settings.fireGuideLocked) {
                                                localizedText(languageMode, "LOCKED (UNLOCK)", "লকড (আনলক)")
                                            } else {
                                                localizedText(languageMode, "LOCK POSITION", "পজিশন লক করুন")
                                            },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            maxLines = 1
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = onResetFireGuidePosition,
                                        border = BorderStroke(1.dp, ElectricCyan),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                                        modifier = Modifier
                                            .weight(0.8f)
                                            .testTag("assistant_fire_cal_reset_button")
                                    ) {
                                        Text(
                                            localizedText(languageMode, "RESET", "রিসেট"),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                                ReticleSliderRow(
                                    label = localizedText(
                                        languageMode,
                                        "Fire Circle Size: ${settings.fireGuideScalePct}%",
                                        "ফায়ার সার্কেল সাইজ: ${settings.fireGuideScalePct}%"
                                    ),
                                    value = settings.fireGuideScalePct.toFloat(),
                                    range = 35f..65f,
                                    onChange = { onChangeFireGuideScale(it.toInt()) }
                                )
                            }
                        }
                    }
                }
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
                com.example.ui.components.DeveloperCompactTouchStrip(
                    languageMode = languageMode,
                    sourceTag = "Floating HUD",
                    onOpenProfile = onOpenDeveloper
                )
            }
        }
    }
}

@Composable
private fun ReticleSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        androidx.compose.material3.Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = androidx.compose.material3.SliderDefaults.colors(
                thumbColor = ElectricCyan,
                activeTrackColor = ElectricCyan,
                inactiveTrackColor = HudBorder
            ),
            modifier = Modifier.height(34.dp)
        )
    }
}

@Composable
private fun PreviewRow(l1: String, v1: String, l2: String, v2: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("$l1: $v1", fontFamily = JetBrainsMonoFamily, fontSize = 9.sp, color = TextPrimary)
        Text("$l2: $v2", fontFamily = JetBrainsMonoFamily, fontSize = 9.sp, color = ElectricCyan)
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = VoidBlack, checkedTrackColor = ElectricCyan),
            modifier = Modifier.testTag(tag)
        )
    }
}
