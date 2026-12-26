package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_developer_avatar_1798286602608)
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        ScreenTopBar(
            title = localizedText(languageMode, "About Developer", "ডেভেলপার পরিচিতি"),
            subtitle = localizedText(languageMode, "Founder, Owner & Creator", "প্রতিষ্ঠাতা, মালিক ও ডেভেলপার"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HudPanel(borderColor = ElectricCyan.copy(alpha = 0.7f), accentGlow = PlasmaPurple) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AsyncImage(
                            model = R.drawable.img_developer_avatar_1798286602608,
                            contentDescription = DeveloperIdentity.NAME,
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(110.dp)
                                .clip(CircleShape)
                                .border(2.dp, ElectricCyan, CircleShape)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = DeveloperIdentity.NAME,
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Verified Owner",
                                tint = ElectricCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        StatusPill(text = DeveloperIdentity.ROLE.uppercase(), color = ElectricCyan)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = localizedText(
                                languageMode,
                                "Building honest, high-craft mobile gaming optimization tools focused on real Android APIs, stability, and smooth gameplay for serious gamers.",
                                "সিরিয়াস মোবাইল গেমারদের জন্য বাস্তব অ্যান্ড্রয়েড API ভিত্তিক নিরাপদ ও প্রিমিয়াম গেমিং অপ্টিমাইজেশন টুল তৈরিই আমাদের লক্ষ্য।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Direct Contact Buttons
            item {
                HudPanel(borderColor = HudBorder) {
                    Text(
                        text = localizedText(languageMode, "OFFICIAL CONTACT", "অফিসিয়াল যোগাযোগ"),
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricCyan
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(DeveloperIdentity.FACEBOOK_URL))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }.onFailure {
                                Toast.makeText(context, "Unable to open Facebook link", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonBlue, contentColor = TextPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("developer_facebook_button")
                    ) {
                        Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Facebook Profile", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(DeveloperIdentity.WHATSAPP_INTL_URL))
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }.onFailure {
                                    Toast.makeText(context, "WhatsApp: ${DeveloperIdentity.WHATSAPP_NUMBER}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            border = BorderStroke(1.dp, EmeraldSafe),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldSafe),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("developer_whatsapp_button")
                        ) {
                            Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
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
                    RoadmapRow("Phase 3", "GitHub Actions CI/CD Auto Signing & Owner Release Dashboard", "LIVE", ElectricCyan)
                    RoadmapRow("Phase 4", "Compatibility Matrix & Multi-device Free Fire / PUBG / CODM Testing", "ACTIVE", PlasmaPurple)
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
                        text = DeveloperIdentity.TAGLINE,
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
private fun RoadmapRow(phase: String, desc: String, status: String, color: androidx.compose.ui.graphics.Color) {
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
