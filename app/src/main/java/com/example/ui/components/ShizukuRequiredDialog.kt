package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.LanguageMode
import com.example.model.ShizukuStatus
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.HudCardElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

/**
 * Mandatory startup prompt shown on launch whenever Shizuku isn't ready yet.
 * Clearly instructs players why Shizuku is required for real DPI, Pointer Speed,
 * and Pro Headshot calibration, with one-tap download, connect, and visual guide actions.
 */
@Composable
fun ShizukuRequiredDialog(
    languageMode: LanguageMode,
    shizukuStatus: ShizukuStatus,
    onRefresh: () -> Unit,
    onOpenPlayStore: () -> Unit,
    onOpenGitHub: () -> Unit,
    onConnectOrAllow: () -> Unit,
    onOpenGuide: () -> Unit,
    onContinueLimited: () -> Unit
) {
    val accent = when (shizukuStatus) {
        ShizukuStatus.NOT_INSTALLED -> CrimsonAlert
        ShizukuStatus.INSTALLED_NOT_RUNNING -> AmberWarm
        ShizukuStatus.NEEDS_PERMISSION -> ElectricCyan
        ShizukuStatus.READY -> EmeraldSafe
    }
    val statusBadge = when (shizukuStatus) {
        ShizukuStatus.NOT_INSTALLED -> localizedText(languageMode, "NOT INSTALLED", "ইনস্টল নেই")
        ShizukuStatus.INSTALLED_NOT_RUNNING -> localizedText(languageMode, "SHIZUKU STOPPED", "সিজুকা বন্ধ আছে")
        ShizukuStatus.NEEDS_PERMISSION -> localizedText(languageMode, "NEEDS ALLOW", "অনুমতি দিন")
        ShizukuStatus.READY -> localizedText(languageMode, "CONNECTED", "কানেক্টেড")
    }

    Dialog(
        onDismissRequest = { /* Keep deliberate so user clearly sees Shizuku requirement */ },
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(HudCardElevated, ObsidianSurface, VoidBlack)
                    )
                )
                .border(1.8.dp, accent.copy(alpha = 0.9f), RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(text = statusBadge, color = accent)
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("shizuku_popup_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh Shizuku status",
                            tint = ElectricCyan
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f))
                        .border(2.dp, accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (shizukuStatus == ShizukuStatus.READY) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.WarningAmber
                        },
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = localizedText(
                        languageMode,
                        "SHIZUKU REQUIRED FOR PRO MODE",
                        "প্রো মোডের জন্য Shizuku আবশ্যক!"
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = when (shizukuStatus) {
                        ShizukuStatus.NOT_INSTALLED -> localizedText(
                            languageMode,
                            "To unlock real DPI tuning, Pointer Speed & smooth Game Mode optimization in Free Fire, you must download and start Shizuku first. Safe, no root required.",
                            "ফ্রি ফায়ারে আসল DPI, Pointer Speed ও স্মুথ হেডশট অপ্টিমাইজেশন কাজ করার জন্য আগে Shizuku অ্যাপটি ডাউনলোড ও চালু করতে হবে। এটি ১০০% নিরাপদ ও রুট লাগে না।"
                        )
                        ShizukuStatus.INSTALLED_NOT_RUNNING -> localizedText(
                            languageMode,
                            "Shizuku is installed on your phone, but currently stopped. Open Shizuku → Wireless Debugging Pairing → Start Service.",
                            "আপনার ফোনে Shizuku ইনস্টল আছে, কিন্তু এখন বন্ধ আছে। Shizuku ওপেন করে Wireless Debugging দিয়ে Start করুন।"
                        )
                        ShizukuStatus.NEEDS_PERMISSION -> localizedText(
                            languageMode,
                            "Shizuku is running! Tap Allow below so ULTRA FPS can safely tune DPI & sensitivity.",
                            "Shizuku চালু আছে! নিচের Allow বাটনে ট্যাপ করে ULTRA FPS কে নিরাপদে কাজ করার অনুমতি দিন।"
                        )
                        ShizukuStatus.READY -> localizedText(
                            languageMode,
                            "Shizuku is connected and ready for real DPI & Headshot optimization.",
                            "Shizuku সফলভাবে কানেক্টেড এবং কাজ করার জন্য প্রস্তুত!"
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Feature checklist box explaining exactly what Shizuku unlocks
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(VoidBlack.copy(alpha = 0.65f))
                        .border(1.dp, HudBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ShizukuBenefitRow(
                        localizedText(languageMode, "Real Safe DPI Scaling (+4% to +13%)", "রিয়েল ও নিরাপদ DPI কন্ট্রোল (শেকি হয় না)")
                    )
                    ShizukuBenefitRow(
                        localizedText(languageMode, "Touch Pointer Speed & Drag Tuning", "টাচ পয়েন্টার স্পিড ও স্মুথ ড্র্যাগ টিউনিং")
                    )
                    ShizukuBenefitRow(
                        localizedText(languageMode, "Auto Restore Original DPI After Game", "গেম শেষে অটোমেটিক আগের DPI রিস্টোর")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Primary CTA based on status
                when (shizukuStatus) {
                    ShizukuStatus.NOT_INSTALLED -> {
                        Button(
                            onClick = onOpenPlayStore,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldSafe,
                                contentColor = VoidBlack
                            ),
                            contentPadding = PaddingValues(vertical = 13.dp, horizontal = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shizuku_popup_play_store_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = localizedText(languageMode, "DOWNLOAD SHIZUKU (PLAY STORE)", "SHIZUKU ডাউনলোড (Play Store)"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onOpenGitHub,
                            border = BorderStroke(1.dp, PlasmaPurple),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PlasmaPurple),
                            contentPadding = PaddingValues(vertical = 11.dp, horizontal = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shizuku_popup_github_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = localizedText(languageMode, "Direct GitHub APK Download", "সরাসরি GitHub APK ডাউনলোড"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                    ShizukuStatus.INSTALLED_NOT_RUNNING -> {
                        Button(
                            onClick = onConnectOrAllow,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberWarm,
                                contentColor = VoidBlack
                            ),
                            contentPadding = PaddingValues(vertical = 13.dp, horizontal = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shizuku_popup_open_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = localizedText(languageMode, "OPEN & START SHIZUKU", "SHIZUKU ওপেন ও চালু করুন"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                    ShizukuStatus.NEEDS_PERMISSION -> {
                        Button(
                            onClick = onConnectOrAllow,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = VoidBlack
                            ),
                            contentPadding = PaddingValues(vertical = 13.dp, horizontal = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shizuku_popup_allow_button")
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = localizedText(languageMode, "ALLOW SHIZUKU PERMISSION", "SHIZUKU অনুমতি দিন"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                    ShizukuStatus.READY -> {
                        Button(
                            onClick = onContinueLimited,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldSafe,
                                contentColor = VoidBlack
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("DONE", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onOpenGuide,
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.85f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                    contentPadding = PaddingValues(vertical = 11.dp, horizontal = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shizuku_popup_guide_button")
                ) {
                    Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = localizedText(
                            languageMode,
                            "Step-by-Step Visual Guide (How to Setup)",
                            "সহজ ছবিসহ সেটআপ গাইড দেখুন"
                        ),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                TextButton(
                    onClick = onContinueLimited,
                    modifier = Modifier.testTag("shizuku_popup_limited_button")
                ) {
                    Text(
                        text = localizedText(
                            languageMode,
                            "Continue Limited Mode (Without DPI)",
                            "লিমিটেড মোডে যান (DPI ছাড়াই)"
                        ),
                        color = TextSecondary,
                        fontSize = 11.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ShizukuBenefitRow(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = EmeraldSafe,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary
        )
    }
}
