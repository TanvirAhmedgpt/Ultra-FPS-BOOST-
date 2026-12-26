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
import com.example.model.LanguageMode
import com.example.model.OptimizationStep
import com.example.model.OptimizationStepStatus
import com.example.ui.components.HudPanel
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
    isBoosting: Boolean,
    isBoosted: Boolean,
    steps: List<OptimizationStep>,
    latestReport: BoostReport?,
    onRunBoost: () -> Unit,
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
                "Fully Automatic • Zero Manual Sliders",
                "সম্পূর্ণ স্বয়ংক্রিয় • ম্যানুয়াল স্লাইডার নেই"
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
                            statusLabel = if (isBoosting) "RUNNING" else if (isBoosted) "BOOSTED" else "ULTRA BOOST",
                            subLabel = localizedText(
                                languageMode,
                                "Safe Auto Optimization",
                                "নিরাপদ অটো বুস্ট"
                            ),
                            onClick = onRunBoost
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = localizedText(
                                languageMode,
                                "Runs only real Android-supported checks & safe optimization hints.",
                                "শুধুমাত্র অ্যান্ড্রয়েড-সমর্থিত বাস্তব অপ্টিমাইজেশন ও চেক চালানো হয়।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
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
                        ComparisonRow(
                            label = "Available RAM",
                            before = "${latestReport.beforeAvailRamMb} MB",
                            after = "${latestReport.afterAvailRamMb} MB"
                        )
                        ComparisonRow(
                            label = "Battery Temp",
                            before = "${latestReport.beforeTempC}°C",
                            after = "${latestReport.afterTempC}°C"
                        )
                        ComparisonRow(
                            label = "Network Ping",
                            before = latestReport.beforePingMs?.let { "${it} ms" } ?: "N/A",
                            after = latestReport.afterPingMs?.let { "${it} ms" } ?: "N/A"
                        )
                        ComparisonRow(
                            label = "Display Refresh",
                            before = "${latestReport.refreshRateHz.toInt()} Hz",
                            after = "${latestReport.refreshRateHz.toInt()} Hz"
                        )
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
                            OptimizationStepStatus.DONE -> Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = "Done",
                                tint = EmeraldSafe,
                                modifier = Modifier.size(22.dp)
                            )
                            OptimizationStepStatus.LIMITED -> Icon(
                                Icons.Rounded.Info,
                                contentDescription = "Device Limited",
                                tint = AmberWarm,
                                modifier = Modifier.size(22.dp)
                            )
                            OptimizationStepStatus.PENDING -> Icon(
                                Icons.Rounded.Schedule,
                                contentDescription = "Pending",
                                tint = TextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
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
