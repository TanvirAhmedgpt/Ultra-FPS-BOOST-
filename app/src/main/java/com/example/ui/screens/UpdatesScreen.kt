package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.BuildConfig
import com.example.engine.PermissionHelper
import com.example.model.LanguageMode
import com.example.model.PermissionKey
import com.example.model.ReleaseConfig
import com.example.model.UpdateCheckState
import com.example.model.UpdateManifest
import com.example.ui.components.HudPanel
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.localizedText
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
import java.util.Locale

import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import com.example.model.UpdateReminderCadence

@Composable
fun UpdatesScreen(
    languageMode: LanguageMode,
    savedManifestUrl: String,
    updateState: UpdateCheckState,
    onSaveAndCheck: (String) -> Unit,
    onDownloadUpdate: (UpdateManifest) -> Unit,
    onInstallUpdate: (String) -> Boolean,
    onBack: () -> Unit,
    contentPadding: PaddingValues,
    reminderCadence: UpdateReminderCadence = UpdateReminderCadence.ESCALATING,
    gameQuietEnabled: Boolean = true,
    pendingVersionName: String = "",
    pendingReminderCount: Int = 0,
    onSelectReminderCadence: (UpdateReminderCadence) -> Unit = {},
    onToggleGameQuiet: (Boolean) -> Unit = {},
    onSendTestReminder: () -> Unit = {}
) {
    val context = LocalContext.current
    var urlInput by remember(savedManifestUrl) {
        mutableStateOf(savedManifestUrl.ifBlank { ReleaseConfig.DEFAULT_MANIFEST_URL })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        ScreenTopBar(
            title = localizedText(languageMode, "Update Center", "আপডেট সেন্টার"),
            subtitle = localizedText(
                languageMode,
                "GitHub Releases • Verified APK Updates",
                "GitHub Releases • ভেরিফাইড APK আপডেট"
            ),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Installed version card
            item {
                HudPanel(borderColor = ElectricCyan.copy(alpha = 0.65f), accentGlow = ElectricCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = localizedText(languageMode, "Installed Version", "ইনস্টলকৃত ভার্সন"),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "v${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE})",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = BuildConfig.APPLICATION_ID,
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan
                            )
                        }
                        StatusPill(text = "PHASE 2 LIVE", color = EmeraldSafe)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(ReleaseConfig.GITHUB_RELEASES_URL))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }.onFailure {
                                Toast.makeText(context, "Unable to open GitHub Releases", Toast.LENGTH_SHORT).show()
                            }
                        },
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_github_releases_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open GitHub Releases Page")
                    }
                }
            }

            // Persistent Escalating Reminder Scheduler Card
            item {
                HudPanel(borderColor = ElectricCyan, accentGlow = ElectricCyan) {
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
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                            Text(
                                text = localizedText(languageMode, "Persistent Update Reminders", "লাগাতার আপডেট রিমাইন্ডার"),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        StatusPill(
                            text = if (pendingVersionName.isNotBlank()) "ACTIVE • #$pendingReminderCount" else reminderCadence.shortCode,
                            color = if (pendingVersionName.isNotBlank()) AmberWarm else EmeraldSafe
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = localizedText(
                            languageMode,
                            "Sends an instant alert when a new version drops and repeats automatically (5m → 10m → 30m → 1h → 5h) until you install the update. Stops automatically once updated.",
                            "নতুন আপডেট এলেই সাথে সাথে নোটিফিকেশন দিবে এবং আপডেট না দেওয়া পর্যন্ত ৫ মিনিট → ১০ মিনিট → ৩০ মিনিট → ১ ঘণ্টা → ৫ ঘণ্টা পর পর মনে করিয়ে দিবে।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    if (pendingVersionName.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = localizedText(
                                languageMode,
                                "Pending: v$pendingVersionName • Reminder #$pendingReminderCount scheduled",
                                "বাকি আপডেট: v$pendingVersionName • রিমাইন্ডার #$pendingReminderCount চালু আছে"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberWarm
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val rows = UpdateReminderCadence.entries.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        rows.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                pair.forEach { cadence ->
                                    val selected = reminderCadence == cadence
                                    OutlinedButton(
                                        onClick = { onSelectReminderCadence(cadence) },
                                        border = BorderStroke(
                                            if (selected) 1.5.dp else 1.dp,
                                            if (selected) ElectricCyan else HudBorder
                                        ),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (selected) ElectricCyan.copy(alpha = 0.16f) else VoidBlack.copy(alpha = 0.3f),
                                            contentColor = if (selected) ElectricCyan else TextSecondary
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("reminder_cadence_${cadence.name.lowercase()}")
                                    ) {
                                        Text(
                                            text = localizedText(languageMode, cadence.labelEn, cadence.labelBn),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = localizedText(languageMode, "In-Game Quiet Guard", "গেম চলাকালীন সাইলেন্ট"),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "Delivers silently in shade during matches so your game never stutters",
                                    "গেম খেলার সময় পপআপ ছাড়াই সাইলেন্ট থাকে যাতে গেম ল্যাগ না করে"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = gameQuietEnabled,
                            onCheckedChange = onToggleGameQuiet,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = VoidBlack,
                                checkedTrackColor = EmeraldSafe
                            ),
                            modifier = Modifier.testTag("toggle_update_game_quiet")
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onSendTestReminder,
                        border = BorderStroke(1.dp, HudBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_update_reminder_button")
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(localizedText(languageMode, "Send Test Reminder Notification", "টেস্ট নোটিফিকেশন পাঠান"))
                    }
                }
            }

            // Live manifest endpoint checker
            item {
                HudPanel(borderColor = PlasmaPurple.copy(alpha = 0.6f)) {
                    Text(
                        text = localizedText(
                            languageMode,
                            "Connected GitHub Release Manifest",
                            "সংযুক্ত GitHub রিলিজ ম্যানিফেস্ট"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = localizedText(
                            languageMode,
                            "Note: APKs published on public GitHub Releases can be downloaded by anyone with the link. Checksums protect integrity before installing.",
                            "নোট: পাবলিক GitHub Releases-এর APK লিংক পেলে যে কেউ ডাউনলোড করতে পারবে। ইনস্টলের আগে SHA-256 ও packageName যাচাই করা হয়।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("HTTPS update-manifest.json URL") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = HudBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = ElectricCyan,
                            unfocusedLabelColor = TextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("manifest_url_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onSaveAndCheck(urlInput) },
                        enabled = updateState !is UpdateCheckState.Checking && updateState !is UpdateCheckState.Downloading,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = VoidBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("check_updates_button")
                    ) {
                        if (updateState is UpdateCheckState.Checking) {
                            CircularProgressIndicator(color = VoidBlack, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("CHECKING...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(localizedText(languageMode, "CHECK FOR UPDATES", "আপডেট যাচাই করুন"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Dynamic state card
            item {
                when (updateState) {
                    UpdateCheckState.Idle -> {
                        HudPanel(borderColor = HudBorder) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Rounded.Info, contentDescription = null, tint = ElectricCyan)
                                Text(
                                    text = localizedText(
                                        languageMode,
                                        "Ready to check TanvirAhmedgpt/Ultra-FPS-BOOST- for new verified APK releases.",
                                        "নতুন ভেরিফাইড APK রিলিজ দেখতে আপডেট যাচাই করুন।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                    UpdateCheckState.Checking -> {}
                    UpdateCheckState.NotConfigured -> {
                        HudPanel(borderColor = AmberWarm, accentGlow = AmberWarm) {
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "Manifest URL is empty. Enter your GitHub Releases HTTPS URL.",
                                    "ম্যানিফেস্ট লিংক খালি। আপনার GitHub Releases HTTPS লিংক দিন।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberWarm
                            )
                        }
                    }
                    is UpdateCheckState.NoReleasePublished -> {
                        HudPanel(borderColor = AmberWarm, accentGlow = AmberWarm) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Rounded.Info, contentDescription = null, tint = AmberWarm)
                                Column {
                                    Text(
                                        text = localizedText(
                                            languageMode,
                                            "No GitHub Release Published Yet (HTTP 404)",
                                            "এখনো কোনো GitHub Release পাবলিশ করা হয়নি (404)"
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = localizedText(
                                            languageMode,
                                            "GitHub returned 404 for update-manifest.json. Ensure the file in Attach binaries is named EXACTLY 'update-manifest.json' (not update-manifest.1.json).",
                                            "GitHub-এ update-manifest.json পাওয়া যায়নি (404)। Attach binaries বক্সে ফাইলের নাম ঠিক 'update-manifest.json' আছে কিনা (update-manifest.1.json নয়) চেক করুন।"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                    is UpdateCheckState.UpToDate -> {
                        HudPanel(borderColor = EmeraldSafe, accentGlow = EmeraldSafe) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSafe)
                                Text(
                                    text = localizedText(
                                        languageMode,
                                        "You are on the latest verified version (v${BuildConfig.VERSION_NAME}).",
                                        "আপনি সর্বশেষ ভেরিফাইড ভার্সন (v${BuildConfig.VERSION_NAME}) ব্যবহার করছেন।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldSafe
                                )
                            }
                        }
                    }
                    is UpdateCheckState.UpdateAvailable -> {
                        val m = updateState.manifest
                        HudPanel(borderColor = ElectricCyan, accentGlow = ElectricCyan) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = ElectricCyan)
                                    Text("Update Available: v${m.versionName}", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
                                }
                                if (m.mandatory) {
                                    StatusPill("REQUIRED", CrimsonAlert)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Release Date: ${m.releaseDate.ifBlank { "Latest" }}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            if (m.releaseNotes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(m.releaseNotes, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "SHA-256: ${m.sha256.take(24)}...",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSafe
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { onDownloadUpdate(m) },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = VoidBlack),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("download_update_apk_button")
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(localizedText(languageMode, "DOWNLOAD & VERIFY APK", "APK ডাউনলোড ও যাচাই করুন"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    is UpdateCheckState.Downloading -> {
                        val sizeMb = String.format(Locale.US, "%.1f", updateState.downloadedBytes / (1024f * 1024f))
                        val totalText = if (updateState.totalBytes > 0) {
                            " / ${String.format(Locale.US, "%.1f", updateState.totalBytes / (1024f * 1024f))} MB"
                        } else ""
                        HudPanel(borderColor = ElectricCyan, accentGlow = PlasmaPurple) {
                            Text(
                                text = "Downloading v${updateState.manifest.versionName} • ${updateState.progressPercent}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = ElectricCyan
                            )
                            Text(
                                text = "$sizeMb MB$totalText",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { updateState.progressPercent / 100f },
                                color = ElectricCyan,
                                trackColor = HudBorder,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "SHA-256 and package identity will be verified before installation.",
                                    "ইনস্টলের আগে SHA-256 ও packageName যাচাই করা হবে।"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                    is UpdateCheckState.ReadyToInstall -> {
                        HudPanel(borderColor = EmeraldSafe, accentGlow = EmeraldSafe) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmeraldSafe)
                                Text(
                                    text = "Verified & Ready: v${updateState.manifest.versionName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EmeraldSafe
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "SHA-256 MATCHED: ${updateState.verifiedSha256.take(28)}...",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "Uses Android's official installer and preserves all existing app data.",
                                    "অ্যান্ড্রয়েডের অফিসিয়াল ইনস্টলার ব্যবহার করবে — আগের কোনো ডেটা মুছবে না।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    if (!PermissionHelper.canRequestPackageInstalls(context)) {
                                        Toast.makeText(
                                            context,
                                            "Allow 'Install unknown apps' for ULTRA FPS first",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        PermissionHelper.openPermissionSettings(context, PermissionKey.INSTALL_PACKAGES)
                                    } else {
                                        val ok = onInstallUpdate(updateState.apkFilePath)
                                        if (!ok) {
                                            Toast.makeText(context, "Unable to open Android installer", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSafe, contentColor = VoidBlack),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("install_verified_apk_button")
                            ) {
                                Icon(Icons.Rounded.InstallMobile, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(localizedText(languageMode, "INSTALL UPDATE NOW", "এখনই আপডেট ইনস্টল করুন"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    is UpdateCheckState.Error -> {
                        HudPanel(borderColor = CrimsonAlert) {
                            Text(
                                text = localizedText(languageMode, updateState.messageEn, updateState.messageBn),
                                style = MaterialTheme.typography.bodySmall,
                                color = CrimsonAlert
                            )
                        }
                    }
                }
            }

            // Security Contract Manifest Preview
            item {
                HudPanel(borderColor = HudBorder) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmeraldSafe, modifier = Modifier.size(20.dp))
                        Text("GitHub Release Manifest Schema", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = """
{
  "packageName": "${BuildConfig.APPLICATION_ID}",
  "versionCode": 2,
  "versionName": "1.1.0",
  "apkUrl": "${ReleaseConfig.GITHUB_RELEASES_URL}/download/v1.1.0/ultra-fps.apk",
  "sha256": "<64-char-hex-checksum>",
  "releaseNotes": "...",
  "mandatory": false,
  "minSupportedVersion": 1,
  "releaseDate": "2026-12-26"
}
                        """.trimIndent(),
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan.copy(alpha = 0.88f)
                    )
                }
            }
        }
    }
}
