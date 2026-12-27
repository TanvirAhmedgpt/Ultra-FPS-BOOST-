package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BoostSessionState
import com.example.model.FloatingPanelMode
import com.example.model.LanguageMode
import com.example.model.RefreshRateDiagnostic
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.HudCard
import com.example.ui.theme.HudCardElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.SpecularRim
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun localizedText(mode: LanguageMode, en: String, bn: String): String = when (mode) {
    LanguageMode.ENGLISH -> en
    LanguageMode.BANGLA -> bn
    LanguageMode.MIXED -> "$en • $bn"
}

/**
 * Renders natural Bangla + English Mixed copy (technical terms in English, explanation in simple Bengali)
 * when LanguageMode.MIXED or BANGLA is active, avoiding long duplicate English+Bangla text blocks.
 */
fun friendlyText(mode: LanguageMode, en: String, mixedBn: String): String = when (mode) {
    LanguageMode.ENGLISH -> en
    LanguageMode.BANGLA, LanguageMode.MIXED -> mixedBn
}

/**
 * Clean flagship matte carbon-obsidian backdrop with subtle studio ambient lighting.
 * Removes noisy wireframe gridlines for a refined, distraction-free gaming console look.
 */
@Composable
fun CyberBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A0F1A), VoidBlack, Color(0xFF04060A))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ElectricCyan.copy(alpha = 0.085f), Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.04f),
                    radius = size.width * 0.72f
                ),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.15f, size.height * 0.04f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonBlue.copy(alpha = 0.075f), Color.Transparent),
                    center = Offset(size.width * 0.90f, size.height * 0.28f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.90f, size.height * 0.28f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PlasmaPurple.copy(alpha = 0.055f), Color.Transparent),
                    center = Offset(size.width * 0.50f, size.height * 0.95f),
                    radius = size.width * 0.68f
                ),
                radius = size.width * 0.68f,
                center = Offset(size.width * 0.50f, size.height * 0.95f)
            )
        }
        content()
    }
}

/**
 * Refined carbon-glass surface container with 1px specular top-rim lighting
 * instead of noisy rainbow borders.
 */
@Composable
fun HudPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = HudBorder,
    accentGlow: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val animatedBorder by animateColorAsState(
        targetValue = if (borderColor == HudBorder) borderColor else borderColor.copy(alpha = 0.55f),
        animationSpec = spring(),
        label = "hud_panel_border"
    )
    val bgBrush = if (accentGlow != null) {
        Brush.verticalGradient(
            colors = listOf(
                accentGlow.copy(alpha = 0.09f),
                HudCard.copy(alpha = 0.96f),
                ObsidianSurface.copy(alpha = 0.98f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                HudCardElevated.copy(alpha = 0.72f),
                HudCard.copy(alpha = 0.94f)
            )
        )
    }
    val rimBrush = Brush.verticalGradient(
        colors = listOf(
            if (accentGlow != null) accentGlow.copy(alpha = 0.45f) else SpecularRim,
            animatedBorder.copy(alpha = 0.55f),
            animatedBorder.copy(alpha = 0.25f)
        )
    )
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgBrush)
            .border(BorderStroke(1.dp, rimBrush), shape)
            .then(clickModifier)
            .padding(16.dp),
        content = content
    )
}

@Composable
fun BoostMasterToggleCard(
    languageMode: LanguageMode,
    boostState: BoostSessionState,
    onToggleBoost: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val isActive = boostState.isBoostActive
    val accent by animateColorAsState(
        targetValue = if (isActive) EmeraldSafe else ElectricCyan,
        animationSpec = spring(),
        label = "boost_toggle_accent"
    )
    val pulse = rememberInfiniteTransition(label = "boost_dot_pulse")
    val dotAlpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "dot_alpha"
    )

    HudPanel(
        modifier = modifier.testTag("boost_master_toggle_card"),
        borderColor = accent,
        accentGlow = accent
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(accent.copy(alpha = 0.22f), accent.copy(alpha = 0.08f))
                        )
                    )
                    .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = "Boost power",
                    tint = accent,
                    modifier = Modifier.size(25.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (isActive) EmeraldSafe.copy(alpha = dotAlpha) else TextSecondary.copy(alpha = 0.4f))
                    )
                    Text(
                        text = if (isActive) {
                            localizedText(languageMode, "TURBO ON", "বুস্ট চালু")
                        } else {
                            localizedText(languageMode, "TURBO READY", "বুস্ট বন্ধ")
                        },
                        fontFamily = OrbitronFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 0.8.sp,
                        color = accent
                    )
                    if (boostState.isFreeFireProfileActive) {
                        StatusPill("FF LOCK", EmeraldSafe)
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = localizedText(languageMode, boostState.statusMessageEn, boostState.statusMessageBn),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Switch(
                checked = isActive,
                onCheckedChange = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggleBoost()
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = VoidBlack,
                    checkedTrackColor = EmeraldSafe,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = HudCardElevated
                ),
                modifier = Modifier.testTag("boost_on_off_switch")
            )
        }
    }
}

@Composable
fun RestoreHudBanner(
    languageMode: LanguageMode,
    boostState: BoostSessionState,
    serviceRunning: Boolean,
    onRestoreHud: () -> Unit,
    onOpenBubble: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHidden = boostState.panelMode == FloatingPanelMode.HIDDEN
    if (!isHidden && serviceRunning) return

    HudPanel(
        modifier = modifier.testTag("restore_hud_banner"),
        borderColor = if (boostState.isBoostActive) ElectricCyan else HudBorder,
        accentGlow = if (boostState.isBoostActive) NeonBlue else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.OpenInFull,
                contentDescription = "Restore floating HUD",
                tint = ElectricCyan,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (boostState.isBoostActive && isHidden) {
                        localizedText(languageMode, "HUD Hidden • Boost Still ON", "প্যানেল লুকানো • বুস্ট চালু আছে")
                    } else {
                        localizedText(languageMode, "Floating Gaming HUD", "ফ্লোটিং গেমিং প্যানেল")
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = localizedText(
                        languageMode,
                        "Restore full Gaming HUD or floating bubble anytime.",
                        "যেকোনো সময় প্যানেল বা বাবল ফিরিয়ে আনুন।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onRestoreHud,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = VoidBlack),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("restore_hud_button")
            ) {
                Text(localizedText(languageMode, "RESTORE HUD", "প্যানেল খুলুন"), fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onOpenBubble,
                border = BorderStroke(1.dp, HudBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("restore_bubble_button")
            ) {
                Text(localizedText(languageMode, "BUBBLE", "বাবল"), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RefreshRateDiagnosticCard(
    languageMode: LanguageMode,
    diag: RefreshRateDiagnostic,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val accent = when {
        diag.isPowerSaveMode || diag.isThermalThrottled -> AmberWarm
        diag.isHighRefreshActive -> EmeraldSafe
        else -> ElectricCyan
    }
    HudPanel(
        modifier = modifier.testTag("refresh_rate_diagnostic_card"),
        borderColor = accent,
        accentGlow = accent
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (diag.isPowerSaveMode || diag.isThermalThrottled) {
                    Icons.Rounded.WarningAmber
                } else {
                    Icons.Rounded.Speed
                },
                contentDescription = "Refresh rate status",
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = localizedText(languageMode, diag.headlineEn, diag.headlineBn),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = localizedText(languageMode, diag.reasonEn, diag.reasonBn),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            StatusPill(
                text = "${diag.currentHz.toInt()}/${diag.maxSupportedHz.toInt()} Hz",
                color = accent
            )
        }
        if (diag.supportedRates.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Display Modes: ${diag.supportedRates.joinToString(" • ") { "${it.toInt()}Hz" }}",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { com.example.engine.PermissionHelper.openDisplaySettings(context) },
                border = BorderStroke(1.dp, HudBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("open_display_hz_settings_button")
            ) {
                Text(
                    text = localizedText(languageMode, "Display Hz", "ডিসপ্লে Hz"),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1
                )
            }
            OutlinedButton(
                onClick = { com.example.engine.PermissionHelper.openBatterySaverSettings(context) },
                border = BorderStroke(1.dp, if (diag.isPowerSaveMode) AmberWarm.copy(alpha = 0.7f) else HudBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (diag.isPowerSaveMode) AmberWarm else TextPrimary
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("open_battery_saver_settings_button")
            ) {
                Text(
                    text = localizedText(languageMode, "Battery Saver", "ব্যাটারি সেভার"),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun ScreenTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(HudCardElevated.copy(alpha = 0.9f))
                    .border(1.dp, SpecularRim, CircleShape)
                    .testTag("top_bar_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(99.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.40f))
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MetricChipTile(
    label: String,
    value: String,
    subValue: String? = null,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(HudCardElevated.copy(alpha = 0.85f), HudCard.copy(alpha = 0.96f))
                )
            )
            .border(
                BorderStroke(
                    1.dp,
                    Brush.verticalGradient(listOf(accent.copy(alpha = 0.35f), HudBorder.copy(alpha = 0.6f)))
                ),
                shape
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            fontFamily = OrbitronFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            color = TextPrimary,
            maxLines = 1
        )
        if (!subValue.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subValue,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun NeonSparklineChart(
    values: List<Float>,
    color: Color,
    maxValue: Float,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
    ) {
        val safeMax = maxValue.coerceAtLeast(1f)
        for (i in 0..2) {
            val y = size.height * (i / 2f)
            drawLine(
                color = HudBorder.copy(alpha = 0.35f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f
            )
        }
        if (values.size < 2) return@Canvas

        val path = Path()
        val fillPath = Path()
        val stepX = size.width / (values.size - 1).coerceAtLeast(1)

        values.forEachIndexed { idx, v ->
            val x = idx * stepX
            val normalized = (v / safeMax).coerceIn(0f, 1f)
            val y = size.height - (normalized * (size.height - 10f)) - 5f
            if (idx == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(size.width, size.height)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(color.copy(alpha = 0.24f), Color.Transparent)
            )
        )
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
        )
    }
}

/**
 * Precision tachometer-inspired Ultra Boost Reactor dial with calibrated tick marks,
 * smooth spring press feedback, and crisp haptic response.
 */
@Composable
fun UltraBoostReactorButton(
    isBoosting: Boolean,
    isBoosted: Boolean,
    statusLabel: String,
    subLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "reactor_press_scale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "reactor_pulse")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isBoosting) 900 else 6800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rotation"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isBoosting) 360 else 1900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core_pulse"
    )

    val ringPrimary by animateColorAsState(
        targetValue = if (isBoosted) EmeraldSafe else ElectricCyan,
        animationSpec = spring(),
        label = "ring_primary"
    )

    Box(
        modifier = modifier
            .size(196.dp)
            .scale(scale)
            .clip(CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = !isBoosting,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                }
            )
            .testTag("ultra_boost_button"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = size.minDimension / 2f

            // Soft studio halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ringPrimary.copy(alpha = 0.18f * pulse), Color.Transparent),
                    center = center,
                    radius = outerR
                ),
                radius = outerR,
                center = center
            )

            // 36 calibrated tachometer tick marks
            val tickRadiusOuter = outerR - 4f
            for (i in 0 until 36) {
                val rad = (i * 10.0) * PI / 180.0
                val isMajor = i % 3 == 0
                val innerR = tickRadiusOuter - if (isMajor) 9f else 5f
                drawLine(
                    color = if (isMajor) ringPrimary.copy(alpha = 0.50f) else HudBorder.copy(alpha = 0.55f),
                    start = Offset(
                        center.x + (cos(rad) * innerR).toFloat(),
                        center.y + (sin(rad) * innerR).toFloat()
                    ),
                    end = Offset(
                        center.x + (cos(rad) * tickRadiusOuter).toFloat(),
                        center.y + (sin(rad) * tickRadiusOuter).toFloat()
                    ),
                    strokeWidth = if (isMajor) 2.5f else 1.5f,
                    cap = StrokeCap.Round
                )
            }

            // Sweeping precision arcs
            drawArc(
                color = ringPrimary.copy(alpha = 0.90f),
                startAngle = angle,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(18f, 18f),
                size = Size(size.width - 36f, size.height - 36f),
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringPrimary.copy(alpha = 0.35f),
                startAngle = angle + 180f,
                sweepAngle = 95f,
                useCenter = false,
                topLeft = Offset(18f, 18f),
                size = Size(size.width - 36f, size.height - 36f),
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )

            // Matte brushed carbon core
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1A2538), VoidBlack),
                    center = Offset(center.x, center.y - outerR * 0.2f),
                    radius = outerR - 30f
                ),
                radius = outerR - 30f,
                center = center
            )
            drawCircle(
                color = if (isBoosted) EmeraldSafe.copy(alpha = 0.55f) else SpecularRim,
                radius = outerR - 30f,
                center = center,
                style = Stroke(width = 1.5f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = ringPrimary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = statusLabel,
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TextPrimary,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = ringPrimary,
                maxLines = 2
            )
        }
    }
}
