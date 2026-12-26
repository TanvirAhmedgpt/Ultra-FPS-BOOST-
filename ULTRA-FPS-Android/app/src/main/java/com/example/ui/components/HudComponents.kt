package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.HudCard
import com.example.ui.theme.HudCardElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

fun localizedText(mode: LanguageMode, en: String, bn: String): String = when (mode) {
    LanguageMode.ENGLISH -> en
    LanguageMode.BANGLA -> bn
    LanguageMode.MIXED -> "$en • $bn"
}

@Composable
fun CyberBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF060B15), VoidBlack, Color(0xFF050812))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonBlue.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.06f),
                    radius = size.width * 0.68f
                ),
                radius = size.width * 0.68f,
                center = Offset(size.width * 0.12f, size.height * 0.06f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PlasmaPurple.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.94f, size.height * 0.38f),
                    radius = size.width * 0.62f
                ),
                radius = size.width * 0.62f,
                center = Offset(size.width * 0.94f, size.height * 0.38f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ElectricCyan.copy(alpha = 0.09f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.92f),
                    radius = size.width * 0.55f
                ),
                radius = size.width * 0.55f,
                center = Offset(size.width * 0.5f, size.height * 0.92f)
            )
            // Subtle perspective cyber grid
            val step = 48.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = ElectricCyan.copy(alpha = 0.028f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = ElectricCyan.copy(alpha = 0.028f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += step
            }
        }
        content()
    }
}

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
        targetValue = borderColor.copy(alpha = 0.72f),
        animationSpec = spring(),
        label = "hud_panel_border"
    )
    val bgBrush = if (accentGlow != null) {
        Brush.linearGradient(
            colors = listOf(
                accentGlow.copy(alpha = 0.14f),
                HudCardElevated.copy(alpha = 0.80f),
                HudCard.copy(alpha = 0.92f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                HudCardElevated.copy(alpha = 0.78f),
                HudCard.copy(alpha = 0.92f)
            )
        )
    }
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgBrush)
            .border(
                BorderStroke(
                    1.dp,
                    Brush.linearGradient(
                        listOf(
                            animatedBorder,
                            animatedBorder.copy(alpha = 0.35f),
                            PlasmaPurple.copy(alpha = 0.3f)
                        )
                    )
                ),
                shape
            )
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
    val isActive = boostState.isBoostActive
    val accent by animateColorAsState(
        targetValue = if (isActive) EmeraldSafe else ElectricCyan,
        animationSpec = spring(),
        label = "boost_toggle_accent"
    )
    val pulse = rememberInfiniteTransition(label = "boost_dot_pulse")
    val dotAlpha by pulse.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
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
                    .background(accent.copy(alpha = 0.16f))
                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = "Boost power",
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isActive) EmeraldSafe.copy(alpha = dotAlpha) else TextSecondary.copy(alpha = 0.5f))
                    )
                    Text(
                        text = if (isActive) {
                            localizedText(languageMode, "BOOST ON", "বুস্ট চালু")
                        } else {
                            localizedText(languageMode, "BOOST OFF", "বুস্ট বন্ধ")
                        },
                        fontFamily = OrbitronFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = accent
                    )
                    if (boostState.isFreeFireProfileActive) {
                        StatusPill("FREE FIRE", PlasmaPurple)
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
                onCheckedChange = { onToggleBoost() },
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
        borderColor = if (boostState.isBoostActive) ElectricCyan else PlasmaPurple,
        accentGlow = if (boostState.isBoostActive) NeonBlue else PlasmaPurple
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
                border = BorderStroke(1.dp, PlasmaPurple),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PlasmaPurple),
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
        borderColor = accent.copy(alpha = 0.7f),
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
                    color = accent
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
                text = "Supported modes: ${diag.supportedRates.joinToString(" / ") { "${it.toInt()}Hz" }}",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan.copy(alpha = 0.85f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { com.example.engine.PermissionHelper.openDisplaySettings(context) },
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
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
                border = BorderStroke(1.dp, (if (diag.isPowerSaveMode) AmberWarm else PlasmaPurple).copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (diag.isPowerSaveMode) AmberWarm else PlasmaPurple
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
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
                    .background(HudCardElevated.copy(alpha = 0.88f))
                    .border(1.dp, HudBorder, CircleShape)
                    .testTag("top_bar_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = ElectricCyan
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
                    color = ElectricCyan.copy(alpha = 0.9f),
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
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(99.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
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
                Brush.linearGradient(
                    listOf(accent.copy(alpha = 0.1f), HudCard.copy(alpha = 0.92f))
                )
            )
            .border(1.dp, accent.copy(alpha = 0.4f), shape)
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            fontFamily = OrbitronFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = TextPrimary,
            maxLines = 1
        )
        if (!subValue.isNullOrBlank()) {
            Text(
                text = subValue,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                color = accent.copy(alpha = 0.92f),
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
                color = HudBorder.copy(alpha = 0.45f),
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
                colors = listOf(color.copy(alpha = 0.30f), Color.Transparent)
            )
        )
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun UltraBoostReactorButton(
    isBoosting: Boolean,
    isBoosted: Boolean,
    statusLabel: String,
    subLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "reactor_pulse")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isBoosting) 950 else 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rotation"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isBoosting) 380 else 1700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core_pulse"
    )

    val ringPrimary by animateColorAsState(
        targetValue = if (isBoosted) EmeraldSafe else ElectricCyan,
        animationSpec = spring(),
        label = "ring_primary"
    )
    val ringSecondary by animateColorAsState(
        targetValue = if (isBoosted) ElectricCyan else PlasmaPurple,
        animationSpec = spring(),
        label = "ring_secondary"
    )

    Box(
        modifier = modifier
            .size(198.dp)
            .clip(CircleShape)
            .clickable(enabled = !isBoosting, onClick = onClick)
            .testTag("ultra_boost_button"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = size.minDimension / 2f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ringPrimary.copy(alpha = 0.28f * pulse), Color.Transparent),
                    center = center,
                    radius = outerR
                ),
                radius = outerR,
                center = center
            )

            drawArc(
                color = ringPrimary.copy(alpha = 0.92f),
                startAngle = angle,
                sweepAngle = 115f,
                useCenter = false,
                topLeft = Offset(10f, 10f),
                size = Size(size.width - 20f, size.height - 20f),
                style = Stroke(width = 7f, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringSecondary.copy(alpha = 0.85f),
                startAngle = angle + 180f,
                sweepAngle = 105f,
                useCenter = false,
                topLeft = Offset(10f, 10f),
                size = Size(size.width - 20f, size.height - 20f),
                style = Stroke(width = 7f, cap = StrokeCap.Round)
            )

            drawArc(
                color = NeonBlue.copy(alpha = 0.72f),
                startAngle = -angle * 1.45f,
                sweepAngle = 230f,
                useCenter = false,
                topLeft = Offset(28f, 28f),
                size = Size(size.width - 56f, size.height - 56f),
                style = Stroke(width = 3.5f, cap = StrokeCap.Round)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(HudCardElevated, VoidBlack),
                    center = center,
                    radius = outerR - 30f
                ),
                radius = outerR - 30f,
                center = center
            )
            drawCircle(
                color = ringPrimary.copy(alpha = 0.55f),
                radius = outerR - 30f,
                center = center,
                style = Stroke(width = 2.5f)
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
                fontSize = 17.sp,
                color = if (isBoosted) Color(0xFF34D399) else ElectricCyan,
                letterSpacing = 1.4.sp
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 2
            )
        }
    }
}
