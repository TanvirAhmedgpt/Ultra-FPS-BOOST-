package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.DeveloperIdentity
import com.example.model.LanguageMode
import com.example.ui.components.HudPanel
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.localizedText
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HudBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PrivacyScreen(
    languageMode: LanguageMode,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        ScreenTopBar(
            title = localizedText(languageMode, "Privacy Policy", "প্রাইভেসি পলিসি"),
            subtitle = "Transparent Data & Permission Policy",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PolicySection(
                    title = "1. No Unnecessary Personal Data • ব্যক্তিগত তথ্য সংগ্রহ নেই",
                    body = "ULTRA FPS Phase 1 runs entirely locally on your device. We do not collect contacts, photos, messages, microphone audio, location, or personal identity data."
                )
            }
            item {
                PolicySection(
                    title = "2. Why Permissions Are Requested • অনুমতির কারণ",
                    body = "• Overlay (SYSTEM_ALERT_WINDOW): Shows the compact optional Floating Gaming Assistant side panel during games.\n• Usage Access (PACKAGE_USAGE_STATS): Detects when a supported game opens/closes so the assistant activates and mutes app audio automatically.\n• Notifications (POST_NOTIFICATIONS): Displays the required foreground service notification while the assistant runs.\n• Package Visibility (<queries>): Finds installed games automatically with Free Fire prioritized.\n• Network (INTERNET): Used only for live ping latency probes and optional Phase 2 HTTPS update manifest checks."
                )
            }
            item {
                PolicySection(
                    title = "3. Honest Telemetry & Limitations • বাস্তব তথ্যের নীতি",
                    body = "ULTRA FPS never fabricates FPS numbers, GPU clocks, or kernel modifications. When Android restricts a metric (e.g., cross-app game FPS, GPU %, or CPU /proc/stat on Android 8+), the app clearly displays OS Restricted instead of showing fake values."
                )
            }
            item {
                PolicySection(
                    title = "4. Private Updates (Phase 2) • আপডেট নিরাপত্তা",
                    body = "In Phase 2, update checks connect only to HTTPS release manifests configured for GitHub Releases. Every downloaded APK is validated against packageName and SHA-256 checksum before invoking Android's official user-confirmed installer."
                )
            }
            item {
                PolicySection(
                    title = "5. Contact & Ownership • যোগাযোগ",
                    body = "Owner & Developer: ${DeveloperIdentity.NAME}\nWhatsApp: ${DeveloperIdentity.WHATSAPP_NUMBER}\nFacebook: ${DeveloperIdentity.FACEBOOK_URL}\n${DeveloperIdentity.COPYRIGHT}"
                )
            }
        }
    }
}

@Composable
private fun PolicySection(title: String, body: String) {
    HudPanel(borderColor = HudBorder) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = body, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
    }
}
