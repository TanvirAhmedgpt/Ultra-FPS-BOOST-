package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DeviceProfile
import com.example.model.DeviceTier
import com.example.model.LanguageMode
import com.example.ui.ai.AiAdvisorUiState
import com.example.ui.ai.AiCoachChatState
import com.example.ui.ai.AiDeviceRecommendation
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.SpecularRim
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun AiDeviceAdvisorCard(
    languageMode: LanguageMode,
    deviceProfile: DeviceProfile,
    deviceTier: DeviceTier,
    advisorState: AiAdvisorUiState,
    coachState: AiCoachChatState,
    onAnalyzeClick: () -> Unit,
    onApplyRecommendation: (AiDeviceRecommendation) -> Unit,
    onAskCoach: (String) -> Unit,
    onRunLocalCalibrator: () -> Unit = {}
) {
    val context = LocalContext.current
    var coachQuestion by remember { mutableStateOf("") }
    var appliedFlag by remember(advisorState) { mutableStateOf(false) }

    HudPanel(
        borderColor = ElectricCyan.copy(alpha = 0.72f),
        accentGlow = PlasmaPurple
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "AI Device Optimizer",
                    tint = ElectricCyan,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = localizedText(
                            languageMode,
                            "AI Auto-Tuning Assistant",
                            "AI অটো-টিউনিং অ্যাসিস্ট্যান্ট"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${deviceProfile.manufacturer} ${deviceProfile.model} • ${deviceTier.name} • ${deviceProfile.totalRamMb / 1024}GB • ${deviceProfile.maxSupportedRefreshRateHz.toInt()}Hz",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
            StatusPill(text = "LIVE AI", color = PlasmaPurple)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = localizedText(
                languageMode,
                "Reads your phone's RAM, Hz, CPU, DPI, heat & ping to auto-select the best DPI boost, weapon mode, fire button & Free Fire sliders.",
                "আপনার ফোনের RAM, Hz, CPU, DPI, তাপ ও পিং বিশ্লেষণ করে নিজেই সেরা DPI, গান মোড, ফায়ার বাটন ও ফ্রি ফায়ার সেটিং সাজেস্ট করে।"
            ),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = onAnalyzeClick,
            enabled = advisorState !is AiAdvisorUiState.Loading,
            colors = ButtonDefaults.buttonColors(
                containerColor = ElectricCyan,
                contentColor = VoidBlack
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("ai_analyze_device_button")
        ) {
            if (advisorState is AiAdvisorUiState.Loading) {
                CircularProgressIndicator(
                    color = VoidBlack,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = advisorState.statusLabel,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            } else {
                Icon(Icons.Rounded.Psychology, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = localizedText(
                        languageMode,
                        if (advisorState is AiAdvisorUiState.Success) "Re-Scan With AI" else "Auto-Tune My Phone With AI",
                        if (advisorState is AiAdvisorUiState.Success) "AI দিয়ে আবার যাচাই করুন" else "AI দিয়ে আমার ফোন অটো-টিউন করুন"
                    ),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        when (advisorState) {
            is AiAdvisorUiState.Error -> {
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CrimsonAlert.copy(alpha = 0.14f))
                        .border(1.dp, CrimsonAlert.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                        Text(
                            text = advisorState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonAlert
                        )
                    }
                    OutlinedButton(
                        onClick = onRunLocalCalibrator,
                        border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldSafe),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("local_hardware_calibrator_fallback_button")
                    ) {
                        Text(
                            text = localizedText(
                                languageMode,
                                "Run Instant On-Device Calibrator (Offline)",
                                "অফলাইন স্মার্ট ডিভাইস টিউনার চালু করুন (তাৎক্ষণিক)"
                            ),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            is AiAdvisorUiState.Success -> {
                val rec = advisorState.recommendation
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(VoidBlack.copy(alpha = 0.58f))
                        .border(1.dp, EmeraldSafe.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (rec.isLocalFallback) {
                                localizedText(languageMode, "LOCAL DEVICE ENGINE", "লোকাল ডিভাইস টিউনার")
                            } else {
                                localizedText(languageMode, "AI RECOMMENDED SETUP", "AI সেরা সেটিং")
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldSafe
                        )
                        StatusPill(text = rec.graphicsPreset.take(20), color = ElectricCyan)
                    }

                    Text(
                        text = localizedText(languageMode, rec.summaryEn, rec.summaryBn),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        lineHeight = 18.sp
                    )
                    if (rec.deviceTierReason.isNotBlank()) {
                        Text(
                            text = rec.deviceTierReason,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AiMetricBadge(if (languageMode == LanguageMode.ENGLISH) "MODE" else "মোড MODE", rec.recommendedWeapon.shortCode, EmeraldSafe)
                        AiMetricBadge(if (languageMode == LanguageMode.ENGLISH) "FEEL" else "ফিল FEEL", rec.recommendedFeel.shortCode, ElectricCyan)
                        AiMetricBadge(if (languageMode == LanguageMode.ENGLISH) "DPI" else "DPI বুস্ট", "+${rec.recommendedDpiBoostPct}%", AmberWarm)
                        AiMetricBadge(if (languageMode == LanguageMode.ENGLISH) "FIRE" else "ফায়ার বাটন", "${rec.recommendedFireBtnPct}%", PlasmaPurple)
                    }

                    HorizontalDivider(color = SpecularRim)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AiMetricBadge(if (languageMode == LanguageMode.ENGLISH) "GEN" else "জেনারেল GEN", "${rec.general}", TextPrimary)
                        AiMetricBadge(if (languageMode == LanguageMode.ENGLISH) "RED" else "রেড ডট", "${rec.redDot}", TextPrimary)
                        AiMetricBadge("2X", "${rec.scope2x}", TextPrimary)
                        AiMetricBadge("4X", "${rec.scope4x}", TextPrimary)
                        AiMetricBadge("AWM", "${rec.sniperScope}", TextPrimary)
                    }

                    if (rec.tips.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            rec.tips.forEach { tip ->
                                Text(
                                    text = "• $tip",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary.copy(alpha = 0.88f)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onApplyRecommendation(rec)
                                appliedFlag = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldSafe,
                                contentColor = VoidBlack
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .heightIn(min = 48.dp)
                                .testTag("ai_apply_tuning_button")
                        ) {
                            Icon(
                                imageVector = if (appliedFlag) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = localizedText(
                                    languageMode,
                                    if (appliedFlag) "Applied!" else "Apply AI Tuning",
                                    if (appliedFlag) "চালু হয়েছে!" else "১-ট্যাপে চালু করুন"
                                ),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("ULTRA FPS AI Setup", rec.formatFreeFireSliders()))
                                Toast.makeText(
                                    context,
                                    localizedText(languageMode, "Free Fire sliders copied", "ফ্রি ফায়ার সেটিং কপি হয়েছে"),
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(0.85f)
                                .heightIn(min = 48.dp)
                                .testTag("ai_copy_sliders_button")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = localizedText(languageMode, "Copy", "কপি"),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            else -> Unit
        }

        // Compact AI Coach Q&A
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = SpecularRim)
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = localizedText(languageMode, "ASK AI COACH", "AI কোচকে প্রশ্ন করুন"),
            style = MaterialTheme.typography.labelSmall,
            color = ElectricCyan
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = coachQuestion,
                onValueChange = { coachQuestion = it.take(240) },
                placeholder = {
                    Text(
                        text = localizedText(
                            languageMode,
                            "e.g. Aim goes over head on M1887...",
                            "যেমন: গুলি মাথার উপর দিয়ে যায়..."
                        ),
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = SpecularRim,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_coach_question_input")
            )
            IconButton(
                onClick = {
                    val q = coachQuestion.trim()
                    if (q.isNotEmpty() && coachState !is AiCoachChatState.Loading) {
                        onAskCoach(q)
                        coachQuestion = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PlasmaPurple.copy(alpha = 0.25f))
                    .border(1.dp, PlasmaPurple.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                    .testTag("ai_coach_send_button")
            ) {
                if (coachState is AiCoachChatState.Loading) {
                    CircularProgressIndicator(
                        color = ElectricCyan,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send question to AI coach",
                        tint = ElectricCyan
                    )
                }
            }
        }

        when (coachState) {
            is AiCoachChatState.Streaming -> {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = coachState.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary,
                    lineHeight = 18.sp
                )
            }
            is AiCoachChatState.Success -> {
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(PlasmaPurple.copy(alpha = 0.12f))
                        .border(1.dp, PlasmaPurple.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = coachState.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        lineHeight = 18.sp
                    )
                }
            }
            is AiCoachChatState.Error -> {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = coachState.message,
                    style = MaterialTheme.typography.labelSmall,
                    color = CrimsonAlert
                )
            }
            else -> Unit
        }
    }
}

@Composable
private fun AiMetricBadge(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}
