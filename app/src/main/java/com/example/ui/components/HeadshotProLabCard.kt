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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.WeaponSensiEngine
import com.example.model.DeviceProfile
import com.example.model.HeadshotFeel
import com.example.model.LanguageMode
import com.example.model.WeaponClass
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudCardElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.SpecularRim
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun HeadshotProLabCard(
    languageMode: LanguageMode,
    deviceProfile: DeviceProfile,
    selectedWeapon: WeaponClass,
    onSelectWeapon: (WeaponClass) -> Unit,
    onActivateHeadshotMode: (WeaponClass) -> Unit,
    modifier: Modifier = Modifier,
    selectedFeel: HeadshotFeel = HeadshotFeel.PRO,
    onSelectFeel: (HeadshotFeel) -> Unit = {},
    manualDpiBoostPct: Int? = null
) {
    val context = LocalContext.current
    val swDp = remember(context) { context.resources.configuration.smallestScreenWidthDp }
    val plan = remember(
        deviceProfile.totalRamMb,
        deviceProfile.maxSupportedRefreshRateHz,
        selectedWeapon,
        selectedFeel,
        swDp,
        manualDpiBoostPct
    ) {
        val base = WeaponSensiEngine.calculate(deviceProfile, selectedWeapon, selectedFeel, swDp)
        if (manualDpiBoostPct != null) {
            WeaponSensiEngine.adjustForManualDpi(base, manualDpiBoostPct)
        } else {
            base
        }
    }

    HudPanel(
        borderColor = SpecularRim,
        accentGlow = EmeraldSafe,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Rounded.GpsFixed,
                    contentDescription = null,
                    tint = EmeraldSafe,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = friendlyText(
                            languageMode,
                            "FREE FIRE HEADSHOT LAB",
                            "Free Fire হেডশট প্রো ল্যাব"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = ElectricCyan
                    )
                    Text(
                        text = friendlyText(
                            languageMode,
                            "Smart Sensitivity + Aim Miss-Fixer + Drag Guide",
                            "সহজ সেন্সি + Headshot Feel ফিক্সার + ড্র্যাগ গাইড"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
            StatusPill(text = "OB50 0–200", color = EmeraldSafe)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Crystal-clear AUTO vs MANUAL explanation banner (simple friendly Bangla + English Mixed)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = AmberWarm.copy(alpha = 0.09f),
            border = BorderStroke(1.dp, AmberWarm.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = AmberWarm,
                    modifier = Modifier
                        .size(16.dp)
                        .padding(top = 1.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = friendlyText(
                            languageMode,
                            "HOW TO APPLY (MANUAL vs AUTO)",
                            "কীভাবে ব্যবহার করবেন? (খুব সহজ)"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberWarm,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = friendlyText(
                            languageMode,
                            "• MANUAL: Enter GEN / RED / 2X / 4X / AWM / FIRE % inside Free Fire → Settings → Sensitivity.\n• AUTO (Phone): Shizuku DPI (+${plan.recommendedBoostPct}%), Touch Speed, Hz Lock & Reticle apply automatically.",
                            "১) Free Fire গেমে বসান (Manual): নিচের General, Red Dot, 2x, 4x, AWM ও Fire Button % মানগুলো ফ্রি ফায়ার Settings → Sensitivity-তে দিন।\n২) ফোনে অটো কাজ (Auto): নিচের 'অটো চালু' চাপলে Shizuku DPI (+${plan.recommendedBoostPct}%), Touch Speed, Max Hz লক ও Aim Reticle অটো চালু হবে!"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary.copy(alpha = 0.90f),
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Featured full-width BR ALL-ROUND button (solves mid-match gun switching!)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val allActive = selectedWeapon == WeaponClass.ALL_ROUND
            OutlinedButton(
                onClick = { onSelectWeapon(WeaponClass.ALL_ROUND) },
                border = BorderStroke(if (allActive) 1.6.dp else 1.dp, if (allActive) EmeraldSafe else SpecularRim),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (allActive) EmeraldSafe.copy(alpha = 0.22f) else VoidBlack.copy(alpha = 0.5f),
                    contentColor = if (allActive) EmeraldSafe else TextPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("headshot_weapon_all_round")
            ) {
                Text(
                    text = friendlyText(
                        languageMode,
                        "★ ALL-ROUND (BR) • 1 Setup for SG + SMG + AR + AWM",
                        "★ BR অল-রাউন্ড (সব গান) • ১ সেটিংয়েই SG + SMG + AR + AWM"
                    ),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Optional specialty 2x2 grid (for Clash Squad / Custom Rooms)
            val specialtyRows = WeaponClass.entries.filter { it != WeaponClass.ALL_ROUND }.chunked(2)
            specialtyRows.forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    pair.forEach { w ->
                        val active = selectedWeapon == w
                        val accent = when (w) {
                            WeaponClass.ALL_ROUND -> EmeraldSafe
                            WeaponClass.ONE_TAP -> ElectricCyan
                            WeaponClass.SMG_DRAG -> EmeraldSafe
                            WeaponClass.AR_PRECISION -> PlasmaPurple
                            WeaponClass.AWM_SNIPER -> AmberWarm
                        }
                        OutlinedButton(
                            onClick = { onSelectWeapon(w) },
                            border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) accent else SpecularRim),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (active) accent.copy(alpha = 0.20f) else VoidBlack.copy(alpha = 0.45f),
                                contentColor = if (active) accent else TextSecondary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("headshot_weapon_${w.name.lowercase()}")
                        ) {
                            Text(
                                text = friendlyText(languageMode, "${w.shortCode} • ${w.labelEn}", w.labelBn),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = friendlyText(languageMode, selectedWeapon.subtitleEn, selectedWeapon.subtitleBn),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Headshot Feel / Aim Miss-Fixer (Bangla + English Mixed + WHY & HOW!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = friendlyText(
                    languageMode,
                    "HEADSHOT FEEL (AIM FIXER)",
                    "Headshot Feel (গুলি কোথায় যাচ্ছে?)"
                ),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = ElectricCyan
            )
            Text(
                text = friendlyText(languageMode, selectedFeel.hintEn, selectedFeel.hintBn),
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldSafe,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HeadshotFeel.entries.forEach { feel ->
                val isSelected = selectedFeel == feel
                val feelColor = when (feel) {
                    HeadshotFeel.STEADY -> AmberWarm
                    HeadshotFeel.PRO -> EmeraldSafe
                    HeadshotFeel.SNAP -> ElectricCyan
                }
                val btnLabel = when (feel) {
                    HeadshotFeel.STEADY -> friendlyText(
                        languageMode,
                        "STEADY\nOver Head",
                        "Steady (স্থির)\nমাথার উপর গেলে"
                    )
                    HeadshotFeel.PRO -> friendlyText(
                        languageMode,
                        "PRO LOCK\nBalanced",
                        "Pro Lock (প্রো)\nসেরা ব্যালেন্স"
                    )
                    HeadshotFeel.SNAP -> friendlyText(
                        languageMode,
                        "FAST SNAP\nOn Chest",
                        "Fast Snap (দ্রুত)\nবুকে আটকালে"
                    )
                }
                OutlinedButton(
                    onClick = { onSelectFeel(feel) },
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) feelColor else SpecularRim),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSelected) feelColor.copy(alpha = 0.20f) else VoidBlack.copy(alpha = 0.45f),
                        contentColor = if (isSelected) feelColor else TextSecondary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("headshot_feel_${feel.name.lowercase()}")
                ) {
                    Text(
                        text = btnLabel,
                        fontSize = 9.5.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            }
        }

        // Beginner-friendly "কেন ও কীভাবে কাজ করে?" live explanation card for selected Headshot Feel!
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = EmeraldSafe.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.32f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("headshot_feel_why_how_box")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Rounded.Psychology,
                    contentDescription = null,
                    tint = EmeraldSafe,
                    modifier = Modifier
                        .size(16.dp)
                        .padding(top = 2.dp)
                )
                Text(
                    text = friendlyText(languageMode, selectedFeel.explainEn, selectedFeel.explainBn),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary.copy(alpha = 0.92f),
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Calibration Box with crisp Bangla+English Mixed badges
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        listOf(VoidBlack.copy(alpha = 0.88f), HudCardElevated.copy(alpha = 0.9f))
                    )
                )
                .border(1.dp, SpecularRim, RoundedCornerShape(14.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = friendlyText(
                        languageMode,
                        "MANUAL → FREE FIRE SETTINGS",
                        "Free Fire গেমে বসান (ম্যানুয়াল)"
                    ),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = AmberWarm
                )
                Text(
                    text = "Screen DPI: sw${swDp}dp",
                    fontSize = 9.sp,
                    fontFamily = JetBrainsMonoFamily,
                    color = TextSecondary
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SliderBadge(
                    label = friendlyText(languageMode, "GENERAL", "General (জেনারেল)"),
                    value = "${plan.general}",
                    accent = ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
                SliderBadge(
                    label = friendlyText(languageMode, "RED DOT", "Red Dot (রেড ডট)"),
                    value = "${plan.redDot}",
                    accent = EmeraldSafe,
                    modifier = Modifier.weight(1f)
                )
                SliderBadge(
                    label = friendlyText(languageMode, "2X SCOPE", "2x স্কোপ"),
                    value = "${plan.scope2x}",
                    accent = PlasmaPurple,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SliderBadge(
                    label = friendlyText(languageMode, "4X SCOPE", "4x স্কোপ"),
                    value = "${plan.scope4x}",
                    accent = ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
                SliderBadge(
                    label = friendlyText(languageMode, "SNIPER", "Sniper (AWM)"),
                    value = "${plan.sniperScope}",
                    accent = AmberWarm,
                    modifier = Modifier.weight(1f)
                )
                SliderBadge(
                    label = friendlyText(languageMode, "FREE LOOK", "Free Look (ফ্রি লুক)"),
                    value = "${plan.freeLook}",
                    accent = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SliderBadge(
                    label = friendlyText(languageMode, "FIRE BTN SIZE", "Fire Button (ফায়ার বাটন)"),
                    value = "${plan.fireButtonSizePct}%",
                    accent = EmeraldSafe,
                    modifier = Modifier.weight(1f)
                )
                SliderBadge(
                    label = friendlyText(languageMode, "DRAG STYLE", "খেলার ধরন (Mode)"),
                    value = selectedWeapon.shortCode,
                    accent = PlasmaPurple,
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                text = friendlyText(
                    languageMode,
                    "AUTO ON PHONE VIA SHIZUKU",
                    "ফোনে অটো চালু হবে (Shizuku সিস্টেম বুস্ট)"
                ),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldSafe,
                modifier = Modifier.padding(top = 2.dp)
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SliderBadge(
                    label = friendlyText(languageMode, "DPI BOOST", "DPI বুস্ট"),
                    value = "+${plan.recommendedBoostPct}%",
                    accent = EmeraldSafe,
                    modifier = Modifier.weight(1f)
                )
                SliderBadge(
                    label = friendlyText(languageMode, "PRESET", "প্রিসেট (Preset)"),
                    value = plan.recommendedPreset.shortCode,
                    accent = ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
                SliderBadge(
                    label = friendlyText(languageMode, "FEEL", "ফিল (Feel)"),
                    value = friendlyText(languageMode, selectedFeel.shortCode, selectedFeel.labelBn.substringBefore(" ")),
                    accent = AmberWarm,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = friendlyText(languageMode, plan.dragTechniqueEn, plan.dragTechniqueBn),
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary.copy(alpha = 0.9f),
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    val text = WeaponSensiEngine.formatForClipboard(plan, selectedFeel, deviceProfile.model)
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("ULTRA FPS Free Fire Sensitivity", text))
                    Toast.makeText(
                        context,
                        friendlyText(
                            languageMode,
                            "Copied! Enter these values in Free Fire → Sensitivity",
                            "কপি হয়েছে! এবার Free Fire → Settings → Sensitivity-তে বসান"
                        ),
                        Toast.LENGTH_LONG
                    ).show()
                },
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("copy_headshot_sensi_button")
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy sensitivity", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = friendlyText(languageMode, "COPY", "কপি COPY"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }

            Button(
                onClick = { onActivateHeadshotMode(selectedWeapon) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldSafe,
                    contentColor = VoidBlack
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("activate_headshot_mode_button")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = friendlyText(
                        languageMode,
                        "APPLY AUTO (${selectedWeapon.shortCode})",
                        "অটো চালু করুন (${selectedWeapon.shortCode})"
                    ),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SliderBadge(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(VoidBlack.copy(alpha = 0.58f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(vertical = 6.dp, horizontal = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1
        )
    }
}
