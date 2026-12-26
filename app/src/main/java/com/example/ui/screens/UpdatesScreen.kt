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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.model.LanguageMode
import com.example.model.UpdateCheckState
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

@Composable
fun UpdatesScreen(
    languageMode: LanguageMode,
    savedManifestUrl: String,
    updateState: UpdateCheckState,
    onSaveAndCheck: (String) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    var urlInput by remember(savedManifestUrl) { mutableStateOf(savedManifestUrl) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        ScreenTopBar(
            title = localizedText(languageMode, "Update Center", "আপডেট সেন্টার"),
            subtitle = localizedText(
                languageMode,
                "Phase 2 Ready • GitHub Releases Manifest",
                "Phase 2 প্রস্তুত • GitHub Releases সিস্টেম"
            ),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HudPanel(borderColor = ElectricCyan.copy(alpha = 0.65f), accentGlow = ElectricCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Installed Build",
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
                        StatusPill(text = "PHASE 1 CORE", color = ElectricCyan)
                    }
                }
            }

            // Phase 2 GitHub Releases Manifest URL checker
            item {
                HudPanel(borderColor = PlasmaPurple.copy(alpha = 0.6f)) {
                    Text(
                        text = localizedText(
                            languageMode,
                            "GitHub Releases Manifest URL (Phase 2)",
                            "GitHub Releases ম্যানিফেস্ট লিংক (Phase 2)"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = localizedText(
                            languageMode,
                            "Enter the HTTPS link to your release manifest JSON (e.g. GitHub Releases raw asset). Note: GitHub Releases APK links are public to anyone with the URL.",
                            "আপনার HTTPS ম্যানিফেস্ট JSON লিংক দিন। নোট: GitHub Releases-এর APK লিংক পেলে যে কেউ ডাউনলোড করতে পারবে।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("https://.../update-manifest.json") },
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
                        enabled = updateState !is UpdateCheckState.Checking,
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

            // Honest Update Check Status Card
            item {
                when (updateState) {
                    UpdateCheckState.Idle -> {
                        HudPanel(borderColor = HudBorder) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Rounded.Info, contentDescription = null, tint = TextSecondary)
                                Text(
                                    text = localizedText(
                                        languageMode,
                                        "No update check run yet. Phase 2 connects this screen to GitHub Releases.",
                                        "এখনো আপডেট যাচাই করা হয়নি। Phase 2-এ এটি GitHub Releases-এর সাথে যুক্ত হবে।"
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
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Rounded.Info, contentDescription = null, tint = AmberWarm)
                                Text(
                                    text = localizedText(
                                        languageMode,
                                        "Release endpoint not configured yet. Configure your GitHub Releases manifest URL in Phase 2.",
                                        "রিলিজ সার্ভার লিংক এখনো সেট করা হয়নি। Phase 2-এ GitHub Releases URL যোগ করুন।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AmberWarm
                                )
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
                                        "আপনি সর্বশেষ ভার্সন (v${BuildConfig.VERSION_NAME}) ব্যবহার করছেন।"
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
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = ElectricCyan)
                                Text("Update Available: v${m.versionName}", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Release Date: ${m.releaseDate}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text("Notes: ${m.releaseNotes}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            Text("SHA-256: ${m.sha256.take(24)}...", fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.labelSmall, color = EmeraldSafe)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Secure APK download & SHA-256 verified install flow completes in Phase 2.",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberWarm
                            )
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
                        Text("Update Manifest Security Schema", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = """
{
  "packageName": "${BuildConfig.APPLICATION_ID}",
  "versionCode": 2,
  "versionName": "1.1.0",
  "apkUrl": "https://github.com/<owner>/<repo>/releases/...",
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
