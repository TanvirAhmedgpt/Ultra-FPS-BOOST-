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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BoostSessionEntity
import com.example.model.DeviceProfile
import com.example.model.LanguageMode
import com.example.model.LiveTelemetry
import com.example.model.ThermalLevel
import com.example.ui.components.HudPanel
import com.example.ui.components.NeonSparklineChart
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.localizedText
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MonitorScreen(
    languageMode: LanguageMode,
    profile: DeviceProfile,
    telemetry: LiveTelemetry,
    refreshDiagnostic: com.example.model.RefreshRateDiagnostic,
    fpsHistory: List<Float>,
    ramHistory: List<Float>,
    tempHistory: List<Float>,
    isProbingPing: Boolean,
    boostHistory: List<BoostSessionEntity>,
    compatibilityMatrix: List<com.example.model.CompatibilityItem>,
    onProbePing: () -> Unit,
    onClearHistory: () -> Unit,
    onOpenDeveloper: () -> Unit = {},
    contentPadding: PaddingValues
) {
    val thermalColor = when (telemetry.thermalLevel) {
        ThermalLevel.NORMAL -> EmeraldSafe
        ThermalLevel.LIGHT -> ElectricCyan
        ThermalLevel.MODERATE -> AmberWarm
        ThermalLevel.SEVERE, ThermalLevel.CRITICAL -> CrimsonAlert
        ThermalLevel.UNSUPPORTED -> TextSecondary
    }
    val formatter = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        ScreenTopBar(
            title = localizedText(languageMode, "Performance Monitor", "পারফরম্যান্স মনিটর"),
            subtitle = localizedText(
                languageMode,
                "Real Android Metrics • Zero Simulated FPS",
                "বাস্তব অ্যান্ড্রয়েড মেট্রিক্স • কোনো ভুয়া FPS নেই"
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                com.example.ui.components.RefreshRateDiagnosticCard(
                    languageMode = languageMode,
                    diag = refreshDiagnostic
                )
            }

            // Choreographer App UI Frame Rate & Pacing
            item {
                HudPanel(borderColor = ElectricCyan.copy(alpha = 0.6f), accentGlow = ElectricCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Speed, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                            Text("FRAME PACING (APP UI)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        StatusPill(text = "${telemetry.displayRefreshRateHz.toInt()} Hz", color = ElectricCyan)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "${telemetry.appUiFps.toInt()} FPS",
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            color = ElectricCyan
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Frame Time: ${String.format(Locale.US, "%.1f", telemetry.frameTimeMs)} ms",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Dropped/Window: ${telemetry.droppedFrames}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (telemetry.droppedFrames > 3) AmberWarm else EmeraldSafe
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    NeonSparklineChart(
                        values = fpsHistory,
                        color = ElectricCyan,
                        maxValue = profile.maxSupportedRefreshRateHz.coerceAtLeast(60f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = localizedText(
                            languageMode,
                            "Measured via Android Choreographer for ULTRA FPS UI. Cross-app game FPS requires OS/Shizuku privileges on non-root Android.",
                            "এটি ULTRA FPS অ্যাপের বাস্তব UI ফ্রেম রেট। অন্য গেমের সরাসরি FPS পড়তে নন-রুট অ্যান্ড্রয়েডে সিস্টেম সীমাবদ্ধতা রয়েছে।"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            // RAM usage graph
            item {
                HudPanel(borderColor = PlasmaPurple.copy(alpha = 0.6f), accentGlow = PlasmaPurple) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Memory, contentDescription = null, tint = PlasmaPurple, modifier = Modifier.size(18.dp))
                            Text(localizedText(languageMode, "MEMORY USAGE", "মেমরি ব্যবহার"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Text(
                            text = "${telemetry.ramUsagePercent}%",
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = PlasmaPurple
                        )
                    }
                    Text(
                        text = "Used: ${telemetry.usedRamMb} MB • Free: ${telemetry.availableRamMb} MB / ${telemetry.totalRamMb} MB",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    NeonSparklineChart(values = ramHistory, color = PlasmaPurple, maxValue = 100f)
                }
            }

            // Thermal & Battery Health
            item {
                HudPanel(borderColor = thermalColor.copy(alpha = 0.7f), accentGlow = thermalColor) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Thermostat, contentDescription = null, tint = thermalColor, modifier = Modifier.size(18.dp))
                            Text(localizedText(languageMode, "THERMAL & BATTERY GUARD", "তাপমাত্রা ও ব্যাটারি গার্ড"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        StatusPill(
                            text = localizedText(languageMode, telemetry.thermalLevel.labelEn, telemetry.thermalLevel.labelBn),
                            color = thermalColor
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricMini("Temp", "${telemetry.batteryTempCelsius}°C")
                        MetricMini("Battery", "${telemetry.batteryLevel}%${if (telemetry.isCharging) " ⚡" else ""}")
                        MetricMini("Voltage", "${telemetry.batteryVoltageMv} mV")
                        MetricMini("Headroom", telemetry.thermalHeadroom?.let { String.format(Locale.US, "%.2f", it) } ?: "N/A")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    NeonSparklineChart(values = tempHistory, color = thermalColor, maxValue = 60f)
                }
            }

            // Network Latency Probe
            item {
                HudPanel(borderColor = NeonBlue.copy(alpha = 0.65f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.NetworkCheck, contentDescription = null, tint = NeonBlue, modifier = Modifier.size(18.dp))
                                Text(localizedText(languageMode, "NETWORK LATENCY", "নেটওয়ার্ক পিং"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${telemetry.networkType} • ${telemetry.networkPingMs?.let { "$it ms" } ?: "Not probed"} • Jitter: ${telemetry.networkJitterMs?.let { "$it ms" } ?: "--"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan
                            )
                            Text(
                                text = "Status: ${telemetry.networkStatus}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Button(
                            onClick = onProbePing,
                            enabled = !isProbingPing,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonBlue, contentColor = VoidBlack),
                            modifier = Modifier.testTag("probe_ping_button")
                        ) {
                            if (isProbingPing) {
                                CircularProgressIndicator(color = VoidBlack, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                            } else {
                                Text("PING", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Transparent OS Restrictions Card (CPU/GPU)
            item {
                HudPanel(borderColor = HudBorder) {
                    Text(
                        text = localizedText(languageMode, "CPU & GPU TELEMETRY STATUS", "CPU ও GPU অ্যাক্সেস তথ্য"),
                        style = MaterialTheme.typography.titleMedium,
                        color = ElectricCyan
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "CPU (${profile.cpuCores} cores, ${profile.socInfo}): ${telemetry.cpuUsagePercent?.let { "$it%" } ?: "Restricted"} — ${telemetry.cpuAccessNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "GPU Utilization: Unavailable — ${telemetry.gpuUsageNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Phase 4 Device Compatibility Matrix
            item {
                HudPanel(borderColor = ElectricCyan.copy(alpha = 0.45f)) {
                    Text(
                        text = localizedText(languageMode, "DEVICE COMPATIBILITY MATRIX", "ডিভাইস সাপোর্ট তালিকা"),
                        style = MaterialTheme.typography.titleMedium,
                        color = ElectricCyan
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    compatibilityMatrix.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = localizedText(languageMode, item.featureEn, item.featureBn),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = item.detail,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            StatusPill(
                                text = if (item.supported) "SUPPORTED" else "OS LIMIT",
                                color = if (item.supported) EmeraldSafe else AmberWarm
                            )
                        }
                    }
                }
            }

            // Boost History from Room
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = localizedText(languageMode, "BOOST HISTORY (BEFORE/AFTER)", "বুস্ট হিস্টোরি"),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    if (boostHistory.isNotEmpty()) {
                        IconButton(
                            onClick = onClearHistory,
                            modifier = Modifier.testTag("clear_boost_history_button")
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear history", tint = CrimsonAlert)
                        }
                    }
                }
            }

            if (boostHistory.isEmpty()) {
                item {
                    HudPanel(borderColor = HudBorder) {
                        Text(
                            text = localizedText(
                                languageMode,
                                "Run ULTRA BOOST to record real before/after snapshots on this device.",
                                "আগে ও পরের বাস্তব তুলনা দেখতে ULTRA BOOST চালু করুন।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                items(boostHistory, key = { it.id }) { session ->
                    val ramDelta = session.afterAvailRamMb - session.beforeAvailRamMb
                    HudPanel(borderColor = HudBorder) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = session.targetGameName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = formatter.format(Date(session.timestampMs)),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "RAM: ${session.beforeAvailRamMb}→${session.afterAvailRamMb} MB (${if (ramDelta >= 0) "+$ramDelta" else "$ramDelta"}) • Temp: ${session.afterTempC}°C • Ping: ${session.afterPingMs?.let { "${it}ms" } ?: "N/A"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                    }
                }
            }

            item {
                com.example.ui.components.DeveloperCompactTouchStrip(
                    languageMode = languageMode,
                    sourceTag = "Monitor",
                    onOpenProfile = onOpenDeveloper
                )
            }
        }
    }
}

@Composable
private fun MetricMini(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.labelMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
    }
}
