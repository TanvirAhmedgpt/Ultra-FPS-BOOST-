package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.theme.HudBorder
import com.example.ui.theme.HudCardElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlasmaPurple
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
    onSelectFeel: (HeadshotFeel) -> Unit = {}
) {
    val plan = remember(deviceProfile.totalRamMb, deviceProfile.maxSupportedRefreshRateHz, selectedWeapon, selectedFeel) {
        WeaponSensiEngine.calculate(deviceProfile, selectedWeapon, selectedFeel)
    }

    HudPanel(
        borderColor = ElectricCyan.copy(alpha = 0.78f),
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
                        text = localizedText(
                            languageMode,
                            "FREE FIRE HEADSHOT LAB",
                            "ফ্রি ফায়ার হেডশট প্রো ল্যাব"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = ElectricCyan
                    )
                    Text(
                        text = localizedText(
                            languageMode,
                            "Device-tuned sliders + Fire Button + Aim Lock",
                            "ফোন অনুযায়ী সেন্সি + ফায়ার বাটন + এইম লক"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
            StatusPill(text = "0–200 SCALE", color = EmeraldSafe)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 2x2 Weapon Class Picker (1-TAP, SMG, AR, AWM Sniper)
        val rows = WeaponClass.entries.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            rows.forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    pair.forEach { w ->
                        val active = selectedWeapon == w
                        val accent = when (w) {
                            WeaponClass.ONE_TAP -> ElectricCyan
                            WeaponClass.SMG_DRAG -> EmeraldSafe
                            WeaponClass.AR_PRECISION -> PlasmaPurple
                            WeaponClass.AWM_SNIPER -> AmberWarm
                        }
                        OutlinedButton(
                            onClick = { onSelectWeapon(w) },
                            border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) accent else HudBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (active) accent.copy(alpha = 0.24f) else VoidBlack.copy(alpha = 0.4f),
                                contentColor = if (active) accent else TextSecondary
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("headshot_weapon_${w.name.lowercase()}")
                        ) {
                            Text(
                                text = "${w.shortCode}  •  ${localizedText(languageMode, w.labelEn, w.labelBn)}",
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

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = localizedText(languageMode, selectedWeapon.subtitleEn, selectedWeapon.subtitleBn),
            style = MaterialTheme.typography.labelSmall,
            color = AmberWarm
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 3-Way Headshot Feel Tuner (Fix Over-Flick vs Chest-Lock in 1 tap)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = localizedText(languageMode, "HEADSHOT FEEL TUNER", "হেডশট টিউনার"),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = ElectricCyan
            )
            Text(
                text = localizedText(languageMode, selectedFeel.hintEn, selectedFeel.hintBn),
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
                OutlinedButton(
                    onClick = { onSelectFeel(feel) },
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) feelColor else HudBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSelected) feelColor.copy(alpha = 0.22f) else VoidBlack.copy(alpha = 0.4f),
                        contentColor = if (isSelected) feelColor else TextSecondary
                    ),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("headshot_feel_${feel.name.lowercase()}")
                ) {
                    Text(
                        text = localizedText(languageMode, feel.labelEn.uppercase(), feel.labelBn),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 2x3 Calibration Box (Free Fire OB46–OB50+ 0–200 Scale)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        listOf(VoidBlack.copy(alpha = 0.85f), HudCardElevated.copy(alpha = 0.82f))
                    )
                )
                .border(1.dp, HudBorder, RoundedCornerShape(14.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SliderBadge("GENERAL", "${plan.general}", ElectricCyan, Modifier.weight(1f))
                SliderBadge("RED DOT", "${plan.redDot}", EmeraldSafe, Modifier.weight(1f))
                SliderBadge("2X SCOPE", "${plan.scope2x}", PlasmaPurple, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SliderBadge("4X SCOPE", "${plan.scope4x}", ElectricCyan, Modifier.weight(1f))
                SliderBadge("SNIPER", "${plan.sniperScope}", AmberWarm, Modifier.weight(1f))
                SliderBadge("FIRE BTN", "${plan.fireButtonSizePct}%", EmeraldSafe, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SliderBadge("FREE LOOK", "${plan.freeLook}", TextPrimary, Modifier.weight(1f))
                SliderBadge("TOUCH+", "+${plan.recommendedBoostPct}%", EmeraldSafe, Modifier.weight(1f))
                SliderBadge("DPI PROFILE", plan.recommendedPreset.shortCode, AmberWarm, Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = localizedText(languageMode, plan.dragTechniqueEn, plan.dragTechniqueBn),
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = { onActivateHeadshotMode(selectedWeapon) },
            colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldSafe,
                contentColor = VoidBlack
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("activate_headshot_mode_button")
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = localizedText(
                    languageMode,
                    "ACTIVATE HEADSHOT MODE (${selectedWeapon.shortCode})",
                    "হেডশট মোড চালু করুন (${selectedWeapon.shortCode})"
                ),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                maxLines = 1
            )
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
            .background(VoidBlack.copy(alpha = 0.55f))
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(vertical = 6.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            maxLines = 1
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
