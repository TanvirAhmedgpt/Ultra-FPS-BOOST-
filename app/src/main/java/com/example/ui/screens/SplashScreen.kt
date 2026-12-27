package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.UltraFpsApp
import com.example.model.DeveloperIdentity
import com.example.ui.components.CyberBackground
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import kotlinx.coroutines.delay

/**
 * High-energy ROG / Game Turbo style animated launch sequence:
 * Laser scanline sweep, dual counter-rotating HUD reactor rings, telemetry boot phases,
 * cyber chime sound pulse, and Mohammad Tanvir Ahmed developer showcase.
 */
@Composable
fun SplashScreen(onFinish: () -> Unit) {
    val context = LocalContext.current
    var progress by remember { mutableFloatStateOf(0f) }
    var phaseIndex by remember { mutableIntStateOf(0) }

    val bootPhases = remember {
        listOf(
            "CALIBRATING GAME TURBO ENGINE...",
            "SYNCING ANTI-SHAKE SENSI CURVE...",
            "ENGAGING 120HZ DISPLAY TELEMETRY...",
            "ULTRA FPS v2.0 • SYSTEM ARMED"
        )
    }

    LaunchedEffect(Unit) {
        val sound = (context.applicationContext as? UltraFpsApp)?.container?.soundEffects
        sound?.playConfirm()
        val steps = 28
        for (i in 1..steps) {
            progress = i.toFloat() / steps
            phaseIndex = ((i * bootPhases.size) / (steps + 1)).coerceIn(0, bootPhases.lastIndex)
            delay(68L)
        }
        delay(180L)
        onFinish()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "rog_intro")
    val spinOuter by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_spin"
    )
    val spinInner by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "inner_spin"
    )
    val laserSweep by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "laser_sweep"
    )

    val emblemScale by animateFloatAsState(
        targetValue = if (progress > 0.15f) 1f else 0.78f,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "emblem_scale"
    )
    val titleAlpha by animateFloatAsState(
        targetValue = if (progress > 0.25f) 1f else 0f,
        animationSpec = tween(480),
        label = "title_alpha"
    )

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_app_icon_fg_1798286596585)
    } else null

    CyberBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            // Full-screen laser scan sweep & tactical HUD corner reticles
            Canvas(modifier = Modifier.fillMaxSize()) {
                val sweepY = size.height * laserSweep
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            ElectricCyan.copy(alpha = 0.24f),
                            PlasmaPurple.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        startY = (sweepY - 120f).coerceAtLeast(0f),
                        endY = sweepY + 120f
                    )
                )

                // Cyber tactical corner brackets
                val bracketLen = 44f
                val stroke = 4f
                val pad = 36f
                // Top-left
                drawLine(ElectricCyan, Offset(pad, pad), Offset(pad + bracketLen, pad), stroke)
                drawLine(ElectricCyan, Offset(pad, pad), Offset(pad, pad + bracketLen), stroke)
                // Top-right
                drawLine(PlasmaPurple, Offset(size.width - pad - bracketLen, pad), Offset(size.width - pad, pad), stroke)
                drawLine(PlasmaPurple, Offset(size.width - pad, pad), Offset(size.width - pad, pad + bracketLen), stroke)
                // Bottom-left
                drawLine(PlasmaPurple, Offset(pad, size.height - pad - bracketLen), Offset(pad, size.height - pad), stroke)
                drawLine(PlasmaPurple, Offset(pad, size.height - pad), Offset(pad + bracketLen, size.height - pad), stroke)
                // Bottom-right
                drawLine(ElectricCyan, Offset(size.width - pad - bracketLen, size.height - pad), Offset(size.width - pad, size.height - pad), stroke)
                drawLine(ElectricCyan, Offset(size.width - pad, size.height - pad - bracketLen), Offset(size.width - pad, size.height - pad), stroke)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top HUD strip with Skip button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SYS // GAME TURBO v2.0",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = ElectricCyan.copy(alpha = 0.85f)
                    )
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = VoidBlack.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .clickable(onClick = onFinish)
                    ) {
                        Text(
                            text = "SKIP ▶",
                            fontFamily = OrbitronFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Dual Counter-Rotating Plasma Reactor Emblem
                Box(
                    modifier = Modifier
                        .size(188.dp)
                        .scale(emblemScale),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = ElectricCyan,
                            startAngle = spinOuter,
                            sweepAngle = 110f,
                            useCenter = false,
                            topLeft = Offset(6f, 6f),
                            size = Size(size.width - 12f, size.height - 12f),
                            style = Stroke(width = 6f, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = PlasmaPurple,
                            startAngle = spinOuter + 180f,
                            sweepAngle = 110f,
                            useCenter = false,
                            topLeft = Offset(6f, 6f),
                            size = Size(size.width - 12f, size.height - 12f),
                            style = Stroke(width = 6f, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = EmeraldSafe.copy(alpha = 0.85f),
                            startAngle = spinInner,
                            sweepAngle = 75f,
                            useCenter = false,
                            topLeft = Offset(24f, 24f),
                            size = Size(size.width - 48f, size.height - 48f),
                            style = Stroke(width = 4f, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = NeonBlue.copy(alpha = 0.85f),
                            startAngle = spinInner + 180f,
                            sweepAngle = 75f,
                            useCenter = false,
                            topLeft = Offset(24f, 24f),
                            size = Size(size.width - 48f, size.height - 48f),
                            style = Stroke(width = 4f, cap = StrokeCap.Round)
                        )
                    }

                    AsyncImage(
                        model = R.drawable.img_app_icon_fg_1798286596585,
                        contentDescription = "ULTRA FPS Reactor Emblem",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(126.dp)
                            .clip(CircleShape)
                            .border(2.dp, ElectricCyan.copy(alpha = 0.65f), CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.alpha(titleAlpha)
                ) {
                    Text(
                        text = DeveloperIdentity.APP_NAME,
                        fontFamily = OrbitronFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        color = ElectricCyan,
                        letterSpacing = 4.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "GAME TURBO • ANTI-SHAKE HEADSHOT SUITE",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = PlasmaPurple,
                        letterSpacing = 1.6.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    color = ElectricCyan,
                    trackColor = HudBorder,
                    modifier = Modifier
                        .size(width = 240.dp, height = 5.dp)
                        .clip(CircleShape)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = bootPhases[phaseIndex],
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldSafe,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.weight(1f))

                // Developer Credit Badge
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = VoidBlack.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        AsyncImage(
                            model = R.drawable.developer_tanvir_avatar,
                            contentDescription = DeveloperIdentity.NAME,
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, ElectricCyan, CircleShape)
                        )
                        Column {
                            Text(
                                text = "Crafted by ${DeveloperIdentity.NAME}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = ElectricCyan
                            )
                            Text(
                                text = "Pro Gaming Engine Architect • ${DeveloperIdentity.COPYRIGHT}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
