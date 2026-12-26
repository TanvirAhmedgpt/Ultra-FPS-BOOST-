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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.preferences.UserSettings
import com.example.engine.PermissionHelper
import com.example.model.LanguageMode
import com.example.model.LiveTelemetry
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
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun AssistantScreen(
    languageMode: LanguageMode,
    settings: UserSettings,
    telemetry: LiveTelemetry,
    assistantRunning: Boolean,
    assistantMinimized: Boolean,
    onStartOverlay: (Boolean) -> Unit,
    onStopOverlay: () -> Unit,
    onToggleAutoStart: (Boolean) -> Unit,
    onToggleEdgeHandle: (Boolean) -> Unit,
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
            title = localizedText(languageMode, "Floating Assistant", "ফ্লোটিং অ্যাসিস্ট্যান্ট"),
            subtitle = localizedText(
                languageMode,
                "Compact Side HUD • Minimize / Edge Handle",
                "কমপ্যাক্ট সাইড HUD • মিনিমাইজ ও এজ হ্যান্ডেল"
            ),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HudPanel(
                    borderColor = if (assistantRunning) EmeraldSafe else PlasmaPurple,
                    accentGlow = if (assistantRunning) EmeraldSafe else ElectricCyan
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_assistant_badge_1798286601793,
                            contentDescription = "Floating Assistant Core",
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, ElectricCyan.copy(alpha = 0.7f), CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            StatusPill(
                                text = when {
                                    assistantRunning && assistantMinimized -> "MINIMIZED TO EDGE"
                                    assistantRunning -> "ACTIVE OVERLAY"
                                    else -> "STANDBY"
                                },
                                color = if (assistantRunning) EmeraldSafe else TextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "In-Game Side Panel HUD",
                                    "ইন-গেম সাইড প্যানেল HUD"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "Minimizing hides the full panel so gameplay controls stay 100% clear.",
                                    "মিনিমাইজ করলে পুরো প্যানেল লুকিয়ে যাবে, গেমের কন্ট্রোলে কোনো বাধা হবে না।"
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
                                        "Enable Display Over Other Apps to launch the real floating panel.",
                                        "ফ্লোটিং প্যানেল দেখাতে Display Over Other Apps চালু করুন।"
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

            // Control Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (!hasOverlay) {
                                Toast.makeText(context, "Grant Overlay permission first", Toast.LENGTH_SHORT).show()
                                onOpenPermissions()
                            } else {
                                onStartOverlay(true)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = VoidBlack),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("start_assistant_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(localizedText(languageMode, "START HUD", "চালু করুন"), fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onStopOverlay,
                        border = BorderStroke(1.dp, CrimsonAlert),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stop_assistant_button")
                    ) {
                        Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(localizedText(languageMode, "HIDE / STOP", "বন্ধ করুন"), fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        if (!hasOverlay) {
                            onOpenPermissions()
                        } else {
                            onStartOverlay(false)
                        }
                    },
                    border = BorderStroke(1.dp, PlasmaPurple.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PlasmaPurple),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_minimized_handle_button")
                ) {
                    Icon(Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(localizedText(languageMode, "Launch Minimized (Edge Handle Only)", "শুধু এজ হ্যান্ডেল মোডে চালু করুন"))
                }
            }

            // Live Visual Preview of Compact Side Panel
            item {
                HudPanel(borderColor = HudBorder) {
                    Text(
                        text = localizedText(languageMode, "HUD PANEL PREVIEW", "প্যানেল প্রিভিউ"),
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
                                .width(190.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(VoidBlack.copy(alpha = 0.92f))
                                .border(1.dp, ElectricCyan, RoundedCornerShape(16.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("ULTRA FPS", style = MaterialTheme.typography.labelSmall, color = ElectricCyan, fontWeight = FontWeight.Bold)
                                Text("—  ✕", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("RAM: ${telemetry.ramUsagePercent}% (${telemetry.availableRamMb}M)", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                            Text("TEMP: ${telemetry.batteryTempCelsius}°C", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                            Text("DISPLAY: ${telemetry.displayRefreshRateHz.toInt()} Hz", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                            Text("THERMAL: ${telemetry.thermalLevel.labelEn}", style = MaterialTheme.typography.labelSmall, color = EmeraldSafe)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = localizedText(languageMode, "Minimized\nEdge Handle", "মিনিমাইজ\nহ্যান্ডেল"),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(width = 24.dp, height = 56.dp)
                                    .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                                    .background(HudCardElevated)
                                    .border(1.dp, ElectricCyan.copy(alpha = 0.8f), RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("‹", color = ElectricCyan, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Options
            item {
                HudPanel(borderColor = HudBorder) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(localizedText(languageMode, "Auto-Start on Game Launch", "গেম চালু হলে অটো স্টার্ট"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(localizedText(languageMode, "Activates assistant automatically when launching from library.", "গেম লাইব্রেরি থেকে চালু করলেই অটো অন হবে।"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Switch(
                            checked = settings.autoStartAssistant,
                            onCheckedChange = onToggleAutoStart,
                            colors = SwitchDefaults.colors(checkedThumbColor = VoidBlack, checkedTrackColor = ElectricCyan)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(localizedText(languageMode, "Discreet Edge Handle", "সাইড এজ হ্যান্ডেল"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(localizedText(languageMode, "Show tiny draggable tab when minimized so you can restore anytime.", "মিনিমাইজ করলে ছোট ট্যাব দেখাবে, ট্যাপ করলে আবার খুলবে।"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Switch(
                            checked = settings.showEdgeHandle,
                            onCheckedChange = onToggleEdgeHandle,
                            colors = SwitchDefaults.colors(checkedThumbColor = VoidBlack, checkedTrackColor = ElectricCyan)
                        )
                    }
                }
            }
        }
    }
}
