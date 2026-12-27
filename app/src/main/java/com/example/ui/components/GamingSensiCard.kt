package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.PermissionHelper
import com.example.engine.SensiMath
import com.example.model.LanguageMode
import com.example.model.SensiPreset
import com.example.model.SensiRuntimeState
import com.example.model.ShizukuStatus
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

/**
 * Real Gaming Sensi & DPI Engine card.
 * Uses Android `wm density`, `pointer_speed`, and `long_press_timeout` via Shizuku
 * with auto-reset on game exit, plus one-tap Developer Options / Pointer Speed fallback
 * for users who prefer not to install Shizuku.
 */
@Composable
fun GamingSensiCard(
    languageMode: LanguageMode,
    selectedPreset: SensiPreset,
    autoApplyOnGame: Boolean,
    customBoostPct: Int,
    runtimeState: SensiRuntimeState,
    onSelectPreset: (SensiPreset) -> Unit,
    onChangeBoostPct: (Int) -> Unit,
    onToggleAutoApply: (Boolean) -> Unit,
    onApplyNow: () -> Unit,
    onResetDpi: () -> Unit,
    onConnectShizuku: () -> Unit,
    onOpenGuide: () -> Unit
) {
    val context = LocalContext.current
    val dm = context.resources.displayMetrics
    val previewBaseDpi = runtimeState.baseDensityDpi
    val targetDpi = SensiMath.computeSafeGamingDensity(previewBaseDpi, customBoostPct)
    val baseSwDp = SensiMath.estimateSmallestWidthDp(dm.widthPixels, dm.heightPixels, previewBaseDpi)
    val targetSwDp = SensiMath.estimateSmallestWidthDp(dm.widthPixels, dm.heightPixels, targetDpi)

    val statusColor = when (runtimeState.shizukuStatus) {
        ShizukuStatus.READY -> EmeraldSafe
        ShizukuStatus.NEEDS_PERMISSION, ShizukuStatus.INSTALLED_NOT_RUNNING -> AmberWarm
        ShizukuStatus.NOT_INSTALLED -> ElectricCyan
    }

    HudPanel(
        borderColor = if (runtimeState.isAppliedToSystem) EmeraldSafe else PlasmaPurple.copy(alpha = 0.7f),
        accentGlow = if (runtimeState.isAppliedToSystem) EmeraldSafe else PlasmaPurple
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = localizedText(
                        languageMode,
                        "Anti-Shake Headshot Sensi",
                        "অ্যান্টি-শেক হেডশট সেন্সি ও DPI"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = ElectricCyan
                )
                Text(
                    text = localizedText(
                        languageMode,
                        "Uses gentle 4%–13% anti-shake steps so drag shots lift smoothly to the head without screen jitter. Zero-Shizuku shortcuts work immediately; Shizuku is strictly optional for system DPI.",
                        "হালকা ৪%–১৩% অ্যান্টি-শেক স্কেলিং ব্যবহার করে যাতে স্ক্রিন না কেঁপে ড্র্যাগে হেডশট লাগে। সিজুকা ছাড়াই অ্যাপের সব গেম-বার ও এইম ফিচার চলে; সিজুকা সম্পূর্ণ ঐচ্ছিক।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusPill(
                text = localizedText(
                    languageMode,
                    runtimeState.shizukuStatus.labelEn,
                    runtimeState.shizukuStatus.labelBn
                ),
                color = statusColor
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Preset buttons: OFF / BALANCED / FAST DRAG / ULTRA SENSI
        Text(
            text = localizedText(languageMode, "Select Sensi Preset", "সেন্সি প্রিসেট বেছে নিন"),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SensiPreset.entries.forEach { preset ->
                val active = selectedPreset == preset
                val pillAccent = when (preset) {
                    SensiPreset.OFF -> TextSecondary
                    SensiPreset.BALANCED -> ElectricCyan
                    SensiPreset.FAST_DRAG -> PlasmaPurple
                    SensiPreset.ULTRA_SENSI -> EmeraldSafe
                }
                OutlinedButton(
                    onClick = { onSelectPreset(preset) },
                    border = BorderStroke(1.dp, if (active) pillAccent else HudBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (active) pillAccent.copy(alpha = 0.2f) else VoidBlack.copy(alpha = 0.35f),
                        contentColor = if (active) pillAccent else TextSecondary
                    ),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sensi_preset_${preset.name.lowercase()}")
                ) {
                    Text(
                        text = localizedText(languageMode, preset.labelEn, preset.labelBn),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }

        if (selectedPreset != SensiPreset.OFF) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = localizedText(
                        languageMode,
                        "Swipe Boost: +$customBoostPct%",
                        "ড্র্যাগ স্পিড বুস্ট: +$customBoostPct%"
                    ),
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
                Text(
                    text = "DPI $previewBaseDpi → $targetDpi (${baseSwDp}dp → ${targetSwDp}dp)",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    color = TextPrimary
                )
            }
            Slider(
                value = customBoostPct.coerceIn(2, 20).toFloat(),
                onValueChange = { onChangeBoostPct(it.toInt()) },
                valueRange = 2f..20f,
                colors = SliderDefaults.colors(
                    thumbColor = ElectricCyan,
                    activeTrackColor = ElectricCyan,
                    inactiveTrackColor = HudBorder
                ),
                modifier = Modifier.height(34.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = localizedText(
                        languageMode,
                        "Auto-Apply on Free Fire / Game Launch",
                        "গেম ঢুকলেই অটো সেন্সি চালু (বের হলেই রিসেট)"
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.5.sp),
                    color = TextPrimary
                )
                Text(
                    text = localizedText(
                        languageMode,
                        runtimeState.lastActionMessageEn,
                        runtimeState.lastActionMessageBn
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (runtimeState.isAppliedToSystem) EmeraldSafe else TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = autoApplyOnGame,
                onCheckedChange = onToggleAutoApply,
                colors = SwitchDefaults.colors(checkedThumbColor = VoidBlack, checkedTrackColor = ElectricCyan),
                modifier = Modifier.testTag("sensi_auto_apply_switch")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Primary Shizuku Action + Test / Reset
        if (runtimeState.shizukuStatus == ShizukuStatus.READY) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onApplyNow,
                    enabled = !runtimeState.isApplying,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = VoidBlack),
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("sensi_apply_now_button")
                ) {
                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = localizedText(languageMode, "TEST / APPLY NOW", "এখনই টেস্ট করুন"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = onResetDpi,
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.75f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("sensi_emergency_reset_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = localizedText(languageMode, "RESET DPI", "DPI রিসেট"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onConnectShizuku,
                    colors = ButtonDefaults.buttonColors(containerColor = statusColor, contentColor = VoidBlack),
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("sensi_connect_shizuku_button")
                ) {
                    Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = when (runtimeState.shizukuStatus) {
                            ShizukuStatus.NOT_INSTALLED -> localizedText(languageMode, "GET SHIZUKU", "সিজুকা নামান")
                            ShizukuStatus.INSTALLED_NOT_RUNNING -> localizedText(languageMode, "OPEN SHIZUKU", "সিজুকা চালু করুন")
                            ShizukuStatus.NEEDS_PERMISSION -> localizedText(languageMode, "ALLOW SHIZUKU", "অনুমতি দিন")
                            ShizukuStatus.READY -> "READY"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = onOpenGuide,
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.8f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sensi_open_guide_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = localizedText(languageMode, "VISUAL GUIDE", "ছবি-সহ গাইড"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Non-Shizuku Instant Shortcuts (works on EVERY phone without Shizuku!)
        Text(
            text = localizedText(
                languageMode,
                "Without Shizuku? Instant System Shortcuts:",
                "সিজুকা ছাড়া? সরাসরি ফোনের সেটিংস থেকে বাড়ান:"
            ),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { PermissionHelper.openPointerSpeedSettings(context) },
                border = BorderStroke(1.dp, HudBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("sensi_shortcut_pointer_speed")
            ) {
                Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.size(14.dp), tint = ElectricCyan)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = localizedText(languageMode, "Pointer Speed", "পয়েন্টার স্পিড"),
                    fontSize = 10.sp,
                    maxLines = 1
                )
            }
            OutlinedButton(
                onClick = { PermissionHelper.openDeveloperOptions(context) },
                border = BorderStroke(1.dp, HudBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("sensi_shortcut_dev_options")
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(14.dp), tint = PlasmaPurple)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = localizedText(languageMode, "Developer DPI", "ডেভেলপার DPI"),
                    fontSize = 10.sp,
                    maxLines = 1
                )
            }
        }

        if (runtimeState.shizukuStatus == ShizukuStatus.READY) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onOpenGuide,
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = localizedText(languageMode, "Open Animated Setup Guide", "অ্যানিমেটেড ইউজার গাইড দেখুন"),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
