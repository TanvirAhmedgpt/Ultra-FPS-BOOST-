package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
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
import com.example.model.LanguageMode
import com.example.ui.theme.ElectricCyan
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
            .background(VoidBlack)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle atmospheric ambient glow orbs
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonBlue.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.1f, size.height * 0.08f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.1f, size.height * 0.08f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PlasmaPurple.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.42f),
                    radius = size.width * 0.58f
                ),
                radius = size.width * 0.58f,
                center = Offset(size.width * 0.92f, size.height * 0.42f)
            )
            // Subtle HUD grid lines
            val step = 52.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = ElectricCyan.copy(alpha = 0.025f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = ElectricCyan.copy(alpha = 0.025f),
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
    val shape = RoundedCornerShape(18.dp)
    val bgBrush = if (accentGlow != null) {
        Brush.linearGradient(
            colors = listOf(accentGlow.copy(alpha = 0.13f), HudCard.copy(alpha = 0.94f))
        )
    } else {
        Brush.linearGradient(
            colors = listOf(HudCardElevated.copy(alpha = 0.85f), HudCard.copy(alpha = 0.95f))
        )
    }
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgBrush)
            .border(BorderStroke(1.dp, borderColor.copy(alpha = 0.72f)), shape)
            .then(clickModifier)
            .padding(16.dp),
        content = content
    )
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
                    .background(HudCardElevated.copy(alpha = 0.85f))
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
                    color = ElectricCyan.copy(alpha = 0.88f),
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
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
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
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(HudCard.copy(alpha = 0.92f))
            .border(1.dp, accent.copy(alpha = 0.35f), shape)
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
                color = accent.copy(alpha = 0.9f),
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
        // Guide lines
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
                colors = listOf(color.copy(alpha = 0.28f), Color.Transparent)
            )
        )
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 3.2f, cap = StrokeCap.Round)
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
            animation = tween(durationMillis = if (isBoosting) 1100 else 5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rotation"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isBoosting) 420 else 1800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core_pulse"
    )

    val ringPrimary = if (isBoosted) Color(0xFF10B981) else ElectricCyan
    val ringSecondary = if (isBoosted) ElectricCyan else PlasmaPurple

    Box(
        modifier = modifier
            .size(196.dp)
            .clip(CircleShape)
            .clickable(enabled = !isBoosting, onClick = onClick)
            .testTag("ultra_boost_button"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = size.minDimension / 2f

            // Ambient radial halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ringPrimary.copy(alpha = 0.25f * pulse), Color.Transparent),
                    center = center,
                    radius = outerR
                ),
                radius = outerR,
                center = center
            )

            // Outer rotating dashed energy arc
            drawArc(
                color = ringPrimary.copy(alpha = 0.85f),
                startAngle = angle,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(10f, 10f),
                size = androidx.compose.ui.geometry.Size(size.width - 20f, size.height - 20f),
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringSecondary.copy(alpha = 0.78f),
                startAngle = angle + 180f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(10f, 10f),
                size = androidx.compose.ui.geometry.Size(size.width - 20f, size.height - 20f),
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )

            // Counter rotating inner ring
            drawArc(
                color = NeonBlue.copy(alpha = 0.65f),
                startAngle = -angle * 1.4f,
                sweepAngle = 220f,
                useCenter = false,
                topLeft = Offset(28f, 28f),
                size = androidx.compose.ui.geometry.Size(size.width - 56f, size.height - 56f),
                style = Stroke(width = 3f, cap = StrokeCap.Round)
            )

            // Solid obsidian core circle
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
                color = ringPrimary.copy(alpha = 0.45f),
                radius = outerR - 30f,
                center = center,
                style = Stroke(width = 2.5f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text(
                text = statusLabel,
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = if (isBoosted) Color(0xFF34D399) else ElectricCyan,
                letterSpacing = 1.4.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 2
            )
        }
    }
}
