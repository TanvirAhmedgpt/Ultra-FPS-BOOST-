package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.DeveloperIdentity
import com.example.model.LanguageMode
import com.example.ui.components.HudPanel
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.localizedText
import com.example.ui.components.openDeveloperFacebook
import com.example.ui.components.openDeveloperWhatsAppSuggestion
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun DeveloperScreen(
    languageMode: LanguageMode,
    onOpenOwnerConsole: () -> Unit = {},
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    var ownerTapCount by remember { mutableIntStateOf(0) }
    val previewPortrait = if (LocalInspectionMode.current) {
        painterResource(R.drawable.developer_tanvir_portrait)
    } else null
    val previewAvatar = if (LocalInspectionMode.current) {
        painterResource(R.drawable.developer_tanvir_avatar)
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        ScreenTopBar(
            title = localizedText(languageMode, "Meet the Developer", "ডেভেলপার পরিচিতি"),
            subtitle = "${DeveloperIdentity.NAME} • Founder & Creator",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Full Portrait + Overlapping Avatar Identity Showcase (preserves 5-tap secret owner trigger)
            item {
                HudPanel(borderColor = ElectricCyan.copy(alpha = 0.75f), accentGlow = PlasmaPurple) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 36.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 11f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(1.5.dp, ElectricCyan.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                            ) {
                                AsyncImage(
                                    model = R.drawable.developer_tanvir_portrait,
                                    contentDescription = "${DeveloperIdentity.NAME} Portrait",
                                    placeholder = previewPortrait,
                                    error = previewPortrait,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    VoidBlack.copy(alpha = 0.25f),
                                                    VoidBlack.copy(alpha = 0.88f)
                                                )
                                            )
                                        )
                                )
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StatusPill(text = "VISIONARY CREATOR", color = AmberWarm)
                                    StatusPill(text = "BD PRO DEV", color = EmeraldSafe)
                                }
                            }

                            AsyncImage(
                                model = R.drawable.developer_tanvir_avatar,
                                contentDescription = DeveloperIdentity.NAME,
                                placeholder = previewAvatar,
                                error = previewAvatar,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .offset(y = 36.dp)
                                    .size(96.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = 3.dp,
                                        brush = Brush.linearGradient(listOf(ElectricCyan, AmberWarm, EmeraldSafe)),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        ownerTapCount++
                                        if (ownerTapCount >= 5) {
                                            ownerTapCount = 0
                                            onOpenOwnerConsole()
                                        }
                                    }
                                    .testTag("developer_avatar_secret")
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = DeveloperIdentity.NAME,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Verified Owner",
                                tint = ElectricCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        StatusPill(text = DeveloperIdentity.ROLE.uppercase(), color = ElectricCyan)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = localizedText(
                                languageMode,
                                "An independent, passionate Android architect dedicated to giving mobile gamers real performance, honest hardware telemetry, and buttery-smooth Free Fire optimization — crafted without shortcuts or fake claims.",
                                "একজন নিবেদিতপ্রাণ স্বাধীন অ্যান্ড্রয়েড ডেভেলপার — যার লক্ষ্য প্রতিটি গেমারের হাতে ভুয়া দাবি নয় বরং বাস্তব অ্যান্ড্রয়েড অপ্টিমাইজেশন, স্মুথ গেম স্পেস এবং বিশ্বস্ত পারফরম্যান্স পৌঁছে দেওয়া।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Praise & Engineering Signature Highlights
            item {
                HudPanel(borderColor = AmberWarm.copy(alpha = 0.65f), accentGlow = AmberWarm) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AmberWarm)
                        Text(
                            text = localizedText(
                                languageMode,
                                "SIGNATURE ENGINEERING BY TANVIR",
                                "ডেভেলপারের বিশেষ অবদান ও প্রশংসা"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberWarm
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    CraftHighlightRow(
                        title = localizedText(languageMode, "Pure Honest Performance", "শতভাগ বাস্তব পারফরম্যান্স"),
                        desc = localizedText(
                            languageMode,
                            "Every FPS metric, refresh-rate check, and thermal guard uses official Android APIs — engineered cleanly with zero fake numbers.",
                            "কোনো ভুয়া সংখ্যা নয়—সর্বোচ্চ রিফ্রেশ রেট, থার্মাল গার্ড এবং Game Space সবকিছু অফিশিয়াল অ্যান্ড্রয়েড প্রযুক্তিতে তৈরি।"
                        )
                    )
                    CraftHighlightRow(
                        title = localizedText(languageMode, "Built for Low to Flagship Phones", "সব ফোনের জন্য নিখুঁত টিউনিং"),
                        desc = localizedText(
                            languageMode,
                            "Smart tier detection automatically adapts HUD weight and timing for 2GB/4GB budget phones as well as 120/144Hz flagships.",
                            "কম র‍্যাম ফোন হোক বা হাই-এন্ড ফ্ল্যাগশিপ—তানভিরের স্মার্ট টিয়ার ইঞ্জিন নিজে থেকেই সেরা সেটআপ দেয়।"
                        )
                    )
                    CraftHighlightRow(
                        title = localizedText(languageMode, "Always Listening to Gamers", "গেমারদের প্রতিটি মতামতে গুরুত্ব"),
                        desc = localizedText(
                            languageMode,
                            "Have an idea, feature suggestion, or device request? Message Mohammad Tanvir Ahmed directly below!",
                            "নতুন কোনো ফিচার বা উন্নতির সাজেশন থাকলে সরাসরি ডেভেলপার মোহাম্মাদ তানভির আহমেদকে জানান।"
                        )
                    )
                }
            }

            // Direct Contact & Suggestion Box
            item {
                HudPanel(borderColor = EmeraldSafe.copy(alpha = 0.65f)) {
                    Text(
                        text = localizedText(
                            languageMode,
                            "SEND SUGGESTION OR CONNECT DIRECTLY",
                            "সাজেশন পাঠান ও সরাসরি যোগাযোগ করুন"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricCyan
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { openDeveloperWhatsAppSuggestion(context, "Developer Profile") },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSafe, contentColor = VoidBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("developer_suggestion_whatsapp_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = localizedText(
                                languageMode,
                                "Send Suggestion / Appreciation (WhatsApp)",
                                "ডেভেলপারকে সাজেশন / প্রশংসা পাঠান"
                            ),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { openDeveloperFacebook(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonBlue, contentColor = TextPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("developer_facebook_button")
                    ) {
                        Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Follow on Facebook", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { openDeveloperWhatsAppSuggestion(context, "Direct Chat") },
                            border = BorderStroke(1.dp, EmeraldSafe),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldSafe),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("developer_whatsapp_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("WhatsApp: ${DeveloperIdentity.WHATSAPP_NUMBER}", fontWeight = FontWeight.Bold)
                        }
                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("WhatsApp", DeveloperIdentity.WHATSAPP_NUMBER))
                                Toast.makeText(context, "Copied ${DeveloperIdentity.WHATSAPP_NUMBER}", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("copy_whatsapp_button")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy WhatsApp number", tint = ElectricCyan)
                        }
                    }
                }
            }

            // Execution Roadmap
            item {
                HudPanel(borderColor = HudBorder) {
                    Text(
                        text = localizedText(languageMode, "DEVELOPMENT ROADMAP", "ডেভেলপমেন্ট রোডম্যাপ"),
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricCyan
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    RoadmapRow("Phase 1", "Core Android UI, Auto Game Detection, Overlay HUD, Real Telemetry & Boost", "DONE", EmeraldSafe)
                    RoadmapRow("Phase 2", "GitHub Releases Manifest, APK Download, SHA-256 Verifier & Installer", "LIVE", EmeraldSafe)
                    RoadmapRow("Phase 3", "GitHub Actions CI/CD Auto Signing & Private Owner Analytics", "LIVE", ElectricCyan)
                    RoadmapRow("Phase 4", "Multi-device Free Fire Drag Lab & Cloud Device Telemetry", "ACTIVE", PlasmaPurple)
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = DeveloperIdentity.APP_NAME,
                        fontFamily = OrbitronFamily,
                        fontWeight = FontWeight.Bold,
                        color = ElectricCyan
                    )
                    Text(
                        text = "Crafted with Pride by ${DeveloperIdentity.NAME}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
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
private fun CraftHighlightRow(title: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = AmberWarm,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
            Text(text = desc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

@Composable
private fun RoadmapRow(phase: String, desc: String, status: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatusPill(text = phase, color = color)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = desc, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
        }
        Text(text = status, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
    }
}
