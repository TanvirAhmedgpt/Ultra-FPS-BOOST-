package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.preferences.UserSettings
import com.example.model.AppRoutes
import com.example.model.DeveloperIdentity
import com.example.model.LanguageMode
import com.example.ui.components.HudPanel
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.localizedText
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HudBorder
import com.example.ui.theme.HudCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import com.example.engine.DeviceNetworkInfo
import com.example.model.DeviceProfile
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlasmaPurple

@Composable
fun SettingsScreen(
    settings: UserSettings,
    signedInEmail: String,
    isVerifiedOwner: Boolean,
    onSignOut: () -> Unit,
    onSetLanguage: (LanguageMode) -> Unit,
    onSetUiSounds: (Boolean) -> Unit,
    onSetBgMusic: (Boolean) -> Unit,
    onSetAutoAssistant: (Boolean) -> Unit,
    onSetEdgeHandle: (Boolean) -> Unit,
    onSetThermalGuard: (Boolean) -> Unit,
    onSetRequestMaxRefreshRate: (Boolean) -> Unit,
    onSetAutoDetectFreeFire: (Boolean) -> Unit,
    onRestoreFloatingHud: () -> Unit,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues,
    deviceProfile: DeviceProfile? = null,
    deviceNetworkInfo: DeviceNetworkInfo = DeviceNetworkInfo(),
    onRefreshDeviceNetwork: () -> Unit = {}
) {
    val mode = settings.languageMode

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        ScreenTopBar(
            title = localizedText(mode, "Settings", "সেটিংস"),
            subtitle = localizedText(mode, "Audio, Language & Safety Controls", "অডিও, ভাষা ও সেফটি নিয়ন্ত্রণ"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Language Mode Selector
            item {
                HudPanel(borderColor = HudBorder) {
                    Text(
                        text = localizedText(mode, "INTERFACE LANGUAGE", "ভাষা নির্বাচন করুন"),
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricCyan
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LanguageMode.entries.forEach { lang ->
                            val selected = settings.languageMode == lang
                            Surface(
                                color = if (selected) ElectricCyan else HudCardElevated,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (selected) ElectricCyan else HudBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onSetLanguage(lang) }
                                    .testTag("lang_chip_${lang.name.lowercase()}")
                            ) {
                                Text(
                                    text = lang.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) VoidBlack else TextPrimary,
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // Audio Controls (with mute & game-active suppression)
            item {
                HudPanel(borderColor = HudBorder) {
                    Text(
                        text = localizedText(mode, "AUDIO & SOUND FX", "সাউন্ড ও মিউজিক"),
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricCyan
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingsSwitchRow(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        title = localizedText(mode, "UI Interaction Sounds", "বাটন ক্লিক ও বুস্ট সাউন্ড"),
                        subtitle = localizedText(mode, "Automatically silenced during active games", "গেম চলাকালীন অটোমেটিক মিউট থাকে"),
                        checked = settings.uiSoundsEnabled,
                        onCheckedChange = onSetUiSounds,
                        testTag = "toggle_ui_sounds"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingsSwitchRow(
                        icon = Icons.Rounded.MusicNote,
                        title = localizedText(mode, "Ambient Background Music", "ব্যাকগ্রাউন্ড অ্যাম্বিয়েন্ট মিউজিক"),
                        subtitle = localizedText(mode, "Subtle synth pad • Auto-pauses when game starts or minimized", "গেম চালু বা অ্যাপ মিনিমাইজ করলে অটো বন্ধ হয়"),
                        checked = settings.bgMusicEnabled,
                        onCheckedChange = onSetBgMusic,
                        testTag = "toggle_bg_music"
                    )
                }
            }

            // Gaming & Thermal Safety
            item {
                HudPanel(borderColor = HudBorder) {
                    Text(
                        text = localizedText(mode, "GAMING & SAFETY", "গেমিং ও সুরক্ষা"),
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricCyan
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Thermostat,
                        title = localizedText(mode, "Thermal Safety Guard", "থার্মাল সেফটি গার্ড"),
                        subtitle = localizedText(mode, "Prevents unsafe sustained boost hints when device heats up", "অতিরিক্ত গরম হলে নিরাপদ মোড সক্রিয় রাখে"),
                        checked = settings.thermalSafetyGuard,
                        onCheckedChange = onSetThermalGuard,
                        testTag = "toggle_thermal_guard"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Security,
                        title = localizedText(mode, "Auto Game Space Mode", "অটো গেম স্পেস মোড"),
                        subtitle = localizedText(mode, "Auto Boost + side bar whenever you open any game directly (even without opening ULTRA FPS)", "অ্যাপ না খুলেই যেকোনো গেমে ঢুকলে অটো বুস্ট ও সাইড বার আসে (চাইলে অফ করতে পারবেন)"),
                        checked = settings.autoStartAssistant,
                        onCheckedChange = onSetAutoAssistant,
                        testTag = "toggle_auto_assistant"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Security,
                        title = localizedText(mode, "Show Edge Restore Handle", "মিনিমাইজ এজ হ্যান্ডেল"),
                        subtitle = localizedText(mode, "Show draggable bubble when panel is minimized", "মিনিমাইজ করলে ড্র্যাগেবল বাবল দেখাবে"),
                        checked = settings.showEdgeHandle,
                        onCheckedChange = onSetEdgeHandle,
                        testTag = "toggle_edge_handle"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Security,
                        title = localizedText(mode, "Request Max Refresh Rate", "সর্বোচ্চ রিফ্রেশ রেট (120/140Hz)"),
                        subtitle = localizedText(mode, "Requests highest supported display Hz while Boost is ON", "বুস্ট চালু থাকলে সর্বোচ্চ সমর্থিত Hz অনুরোধ করে"),
                        checked = settings.requestMaxRefreshRate,
                        onCheckedChange = onSetRequestMaxRefreshRate,
                        testTag = "toggle_max_refresh_rate"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Security,
                        title = localizedText(mode, "Auto Free Fire Profile", "অটো ফ্রি ফায়ার প্রোফাইল"),
                        subtitle = localizedText(mode, "Automatically activates compatible profile when Free Fire opens", "ফ্রি ফায়ার চালু হলে অটো কম্প্যাটিবল প্রোফাইল অন হবে"),
                        checked = settings.autoDetectFreeFire,
                        onCheckedChange = onSetAutoDetectFreeFire,
                        testTag = "toggle_auto_freefire"
                    )
                }
            }

            // Google Account Session
            item {
                HudPanel(borderColor = if (isVerifiedOwner) EmeraldSafe.copy(alpha = 0.7f) else HudBorder) {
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
                            Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = ElectricCyan)
                            Column {
                                Text(
                                    text = localizedText(mode, "GOOGLE ACCOUNT", "গুগল অ্যাকাউন্ট"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ElectricCyan
                                )
                                Text(
                                    text = signedInEmail.ifBlank { "Signed in" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                        if (isVerifiedOwner) {
                            StatusPill(text = "OWNER", color = EmeraldSafe)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onSignOut,
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(localizedText(mode, "Sign Out / Switch Account", "সাইন আউট / অ্যাকাউন্ট পরিবর্তন"))
                    }
                }
            }

            // My Device & Network Info Card (transparent view of user's own session info)
            item {
                HudPanel(borderColor = ElectricCyan.copy(alpha = 0.55f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = localizedText(mode, "MY DEVICE & NETWORK", "আমার ডিভাইস ও নেটওয়ার্ক"),
                            style = MaterialTheme.typography.labelLarge,
                            color = ElectricCyan
                        )
                        IconButton(
                            onClick = onRefreshDeviceNetwork,
                            modifier = Modifier.testTag("settings_refresh_network_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh IP and location",
                                tint = ElectricCyan
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        DeviceInfoRow(
                            icon = Icons.Rounded.AccountCircle,
                            label = localizedText(mode, "Gmail", "জিমেইল"),
                            value = signedInEmail.ifBlank { "Not signed in" },
                            tint = PlasmaPurple
                        )
                        DeviceInfoRow(
                            icon = Icons.Rounded.PhoneAndroid,
                            label = localizedText(mode, "Device", "ডিভাইস"),
                            value = buildString {
                                if (deviceProfile != null) {
                                    append("${deviceProfile.manufacturer} ${deviceProfile.model}".trim())
                                    append(" • ${deviceNetworkInfo.androidVersionLabel}")
                                } else {
                                    append(deviceNetworkInfo.androidVersionLabel)
                                }
                            },
                            tint = ElectricCyan
                        )
                        DeviceInfoRow(
                            icon = Icons.Rounded.Public,
                            label = localizedText(mode, "Public IP", "পাবলিক IP"),
                            value = deviceNetworkInfo.deviceIp.ifBlank { "Offline" },
                            tint = EmeraldSafe,
                            mono = true
                        )
                        DeviceInfoRow(
                            icon = Icons.Rounded.LocationOn,
                            label = localizedText(mode, "Approx. Location & ISP", "অবস্থান (IP) ও ISP"),
                            value = buildString {
                                append(deviceNetworkInfo.locationLabel.ifBlank { "Unknown" })
                                if (deviceNetworkInfo.ispName.isNotBlank()) {
                                    append(" • ${deviceNetworkInfo.ispName}")
                                }
                            },
                            tint = AmberWarm
                        )
                        DeviceInfoRow(
                            icon = Icons.Rounded.Security,
                            label = localizedText(mode, "AI App Check Provider", "AI ভেরিফিকেশন মোড"),
                            value = com.example.engine.AppCheckDiagnostics.activeProviderName,
                            tint = ElectricCyan
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = localizedText(
                            mode,
                            "Approximate city/country via IP only (no GPS permission used). Visible only to you and the app owner.",
                            "GPS ছাড়াই শুধু IP থেকে আনুমানিক শহর/দেশ দেখায়। এটি শুধু আপনি ও অ্যাপ ওনার দেখতে পারেন।"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }

            // Quick navigation links (Owner Hub intentionally hidden from standard UI)
            item {
                HudPanel(borderColor = HudBorder) {
                    SettingsNavRow(Icons.Rounded.Security, localizedText(mode, "Restore Floating Gaming HUD", "ফ্লোটিং HUD ফিরিয়ে আনুন")) {
                        onRestoreFloatingHud()
                    }
                    SettingsNavRow(Icons.Rounded.Security, localizedText(mode, "Permission Assistant", "পারমিশন অ্যাসিস্ট্যান্ট")) {
                        onNavigate(AppRoutes.PERMISSIONS)
                    }
                    SettingsNavRow(Icons.Rounded.DeveloperMode, localizedText(mode, "Animated Shizuku & Sensi Guide", "সিজুকা ও গেম স্পেস গাইড (ছবি-সহ)")) {
                        onNavigate(AppRoutes.GUIDE)
                    }
                    SettingsNavRow(Icons.Rounded.SystemUpdate, localizedText(mode, "Update Center (GitHub Releases)", "আপডেট সেন্টার")) {
                        onNavigate(AppRoutes.UPDATES)
                    }
                    SettingsNavRow(Icons.Rounded.Policy, localizedText(mode, "Privacy Policy", "প্রাইভেসি পলিসি")) {
                        onNavigate(AppRoutes.PRIVACY)
                    }
                    SettingsNavRow(Icons.Rounded.DeveloperMode, localizedText(mode, "About Developer", "ডেভেলপার পরিচিতি")) {
                        onNavigate(AppRoutes.DEVELOPER)
                    }
                }
            }

            item {
                com.example.ui.components.DeveloperSpotlightCard(
                    languageMode = mode,
                    sourceTag = "Settings",
                    onOpenProfile = { onNavigate(AppRoutes.DEVELOPER) }
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${DeveloperIdentity.APP_NAME} • Crafted by ${DeveloperIdentity.NAME}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = DeveloperIdentity.COPYRIGHT,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = ElectricCyan)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = VoidBlack, checkedTrackColor = ElectricCyan),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun DeviceInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    tint: androidx.compose.ui.graphics.Color,
    mono: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = if (mono) JetBrainsMonoFamily else null,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = ElectricCyan)
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = TextSecondary)
    }
}
