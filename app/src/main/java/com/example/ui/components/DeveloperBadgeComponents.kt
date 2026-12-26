package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.DeveloperIdentity
import com.example.model.LanguageMode
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.HudCardElevated
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

fun openDeveloperWhatsAppSuggestion(context: Context, sourceTag: String = "App") {
    val msg = Uri.encode(
        "Hello ${DeveloperIdentity.NAME}! Great work on ULTRA FPS ($sourceTag). My suggestion/feedback: "
    )
    val uri = Uri.parse("${DeveloperIdentity.WHATSAPP_INTL_URL}?text=$msg")
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }.onFailure {
        Toast.makeText(
            context,
            "WhatsApp: ${DeveloperIdentity.WHATSAPP_NUMBER}",
            Toast.LENGTH_SHORT
        ).show()
    }
}

fun openDeveloperFacebook(context: Context) {
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(DeveloperIdentity.FACEBOOK_URL))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }.onFailure {
        Toast.makeText(context, "Unable to open Facebook profile", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun DeveloperHeaderAvatarButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.developer_tanvir_avatar)
    } else null

    IconButton(
        onClick = onClick,
        modifier = modifier.testTag("developer_header_avatar_button")
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            AsyncImage(
                model = R.drawable.developer_tanvir_avatar,
                contentDescription = "Developer ${DeveloperIdentity.NAME}",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.8.dp,
                        brush = Brush.linearGradient(listOf(ElectricCyan, EmeraldSafe)),
                        shape = CircleShape
                    )
            )
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(VoidBlack)
                    .padding(1.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
    }
}

@Composable
fun DeveloperSpotlightCard(
    languageMode: LanguageMode,
    sourceTag: String,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.developer_tanvir_avatar)
    } else null

    HudPanel(
        borderColor = ElectricCyan.copy(alpha = 0.65f),
        accentGlow = PlasmaPurple,
        modifier = modifier.testTag("developer_spotlight_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                AsyncImage(
                    model = R.drawable.developer_tanvir_avatar,
                    contentDescription = DeveloperIdentity.NAME,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(listOf(ElectricCyan, AmberWarm, EmeraldSafe)),
                            shape = CircleShape
                        )
                )
                Surface(
                    color = ElectricCyan,
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = VoidBlack,
                        modifier = Modifier
                            .padding(3.dp)
                            .size(11.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                StatusPill(
                    text = localizedText(
                        languageMode,
                        "CRAFTED BY PRO ANDROID DEV",
                        "নির্মাতা ও প্রধান ডেভেলপার"
                    ),
                    color = AmberWarm
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = DeveloperIdentity.NAME,
                        fontFamily = OrbitronFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "Verified Creator",
                        tint = ElectricCyan,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = localizedText(
                        languageMode,
                        "Founder & Mobile Gaming Systems Engineer",
                        "প্রতিষ্ঠাতা ও মোবাইল গেমিং সিস্টেমস ইঞ্জিনিয়ার"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = localizedText(
                languageMode,
                "Built with dedication and precision by ${DeveloperIdentity.NAME} — empowering gamers on every phone with honest real-API boosts, Auto Game Space HUD, and thoughtful care.",
                "গেমারদের প্রতি ভালোবাসা ও নিখুঁত কোডিংয়ে ${DeveloperIdentity.NAME} তৈরি করেছেন ULTRA FPS — লো থেকে ফ্ল্যাগশিপ সব ফোনে সেরা, নিরাপদ ও স্মুথ গেমিং অভিজ্ঞতার প্রতিশ্রুতি।"
            ),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { openDeveloperWhatsAppSuggestion(context, sourceTag) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldSafe,
                    contentColor = VoidBlack
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1.15f)
                    .testTag("dev_spotlight_suggest_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = localizedText(languageMode, "Suggest / Praise", "সাজেশন দিন"),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
            OutlinedButton(
                onClick = onOpenProfile,
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(0.85f)
                    .testTag("dev_spotlight_profile_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = localizedText(languageMode, "Profile", "পরিচিতি"),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun DeveloperCompactTouchStrip(
    languageMode: LanguageMode,
    sourceTag: String,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.developer_tanvir_avatar)
    } else null

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenProfile),
        shape = RoundedCornerShape(16.dp),
        color = HudCardElevated.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, HudBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AsyncImage(
                model = R.drawable.developer_tanvir_avatar,
                contentDescription = DeveloperIdentity.NAME,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, ElectricCyan, CircleShape)
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = DeveloperIdentity.NAME,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = localizedText(
                        languageMode,
                        "Dev Craft & Support • Tap to view or suggest",
                        "ডেভেলপার পরিচিতি ও সাজেশন • ট্যাপ করুন"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = { openDeveloperWhatsAppSuggestion(context, sourceTag) },
                border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldSafe),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = localizedText(languageMode, "Suggest", "মতামত"),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
