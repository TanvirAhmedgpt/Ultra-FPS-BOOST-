package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.DeveloperIdentity
import com.example.ui.components.CyberBackground
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HudBorder
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinish: () -> Unit) {
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val steps = 20
        for (i in 1..steps) {
            progress = i.toFloat() / steps
            delay(75L)
        }
        delay(200L)
        onFinish()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_arc")
    val spin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "arc_spin"
    )

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_app_icon_fg_1798286596585)
    } else {
        null
    }

    CyberBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Box(
                modifier = Modifier.size(164.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = ElectricCyan,
                        startAngle = spin,
                        sweepAngle = 120f,
                        useCenter = false,
                        topLeft = Offset(6f, 6f),
                        size = Size(size.width - 12f, size.height - 12f),
                        style = Stroke(width = 5f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = PlasmaPurple,
                        startAngle = spin + 180f,
                        sweepAngle = 100f,
                        useCenter = false,
                        topLeft = Offset(6f, 6f),
                        size = Size(size.width - 12f, size.height - 12f),
                        style = Stroke(width = 5f, cap = StrokeCap.Round)
                    )
                }

                AsyncImage(
                    model = R.drawable.img_app_icon_fg_1798286596585,
                    contentDescription = "ULTRA FPS Emblem",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(126.dp)
                        .clip(CircleShape)
                        .border(2.dp, ElectricCyan.copy(alpha = 0.4f), CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = DeveloperIdentity.APP_NAME,
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                color = ElectricCyan,
                letterSpacing = 3.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = DeveloperIdentity.TAGLINE,
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(34.dp))

            LinearProgressIndicator(
                progress = { progress },
                color = ElectricCyan,
                trackColor = HudBorder,
                modifier = Modifier
                    .size(width = 210.dp, height = 4.dp)
                    .clip(CircleShape)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "INITIALIZING TELEMETRY ENGINE • ইঞ্জিন প্রস্তুত হচ্ছে",
                style = MaterialTheme.typography.labelSmall,
                color = NeonBlue,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.weight(1f))

            androidx.compose.foundation.layout.Row(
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
                Column {
                    Text(
                        text = "Crafted by ${DeveloperIdentity.NAME}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = ElectricCyan
                    )
                    Text(
                        text = "Trusted Pro Gaming Architect • ${DeveloperIdentity.COPYRIGHT}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}
