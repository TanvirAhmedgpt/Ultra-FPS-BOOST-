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
    onOpenPermissions: () -> Unit,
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

            // Live Glassmorphism Preview
            item {
                HudPanel(borderColor = HudBorder) {
                    Text(
                        text = localizedText(languageMode, "LIVE GLASS HUD PREVIEW", "ফ্লোটিং HUD প্রিভিউ"),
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
                                        listOf(VoidBlack.copy(alpha = 0.94f), HudCardElevated.copy(alpha = 0.85f))
                                    )
                                )
                                .border(1.dp, ElectricCyan, RoundedCornerShape(18.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("ULTRA FPS", fontSize = 11.sp, color = ElectricCyan, fontWeight = FontWeight.Bold)
                                Text("—  👁  ✕", fontSize = 11.sp, color = TextSecondary)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            PreviewRow("HUD FPS", if (telemetry.appUiFps > 0f) "${telemetry.appUiFps.toInt()}" else "--", "FRAME", String.format(Locale.US, "%.1fms", telemetry.frameTimeMs))
                            PreviewRow("HZ", "${telemetry.displayRefreshRateHz.toInt()}/${telemetry.maxRefreshRateHz.toInt()}", "RAM", "${telemetry.ramUsagePercent}%")
                            PreviewRow("BAT", "${telemetry.batteryLevel}%", "TEMP", "${telemetry.batteryTempCelsius}°C")
                            PreviewRow("PING", telemetry.networkPingMs?.let { "${it}ms" } ?: "--", "BOOST", if (boostState.isBoostActive) "ON" else "OFF")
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
                                        text = if (telemetry.appUiFps > 0f) "${telemetry.appUiFps.toInt()}" else "HUD",
                                        fontSize = 11.sp,
                                        color = ElectricCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${telemetry.displayRefreshRateHz.toInt()}Hz",
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 8.sp,
                                        color = TextPrimary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = localizedText(languageMode, "Draggable\nBubble", "ড্র্যাগেবল\nবাবল"),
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
                        title = localizedText(languageMode, "Auto-Start on Game Launch", "গেম চালু হলে অটো স্টার্ট"),
                        subtitle = localizedText(languageMode, "Opens HUD automatically when launching from library.", "গেম লাইব্রেরি থেকে চালু করলে অটো ওপেন হয়।"),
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
                }
            }
        }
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
