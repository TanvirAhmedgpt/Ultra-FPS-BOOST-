package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LanguageMode
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Interactive IN-APP Drag-Headshot Visual Practice Pad.
 * Runs 100% inside ULTRA FPS (zero overlay touch hijacking, zero Free Fire injection).
 * Measures real swipe straightness, drag length, speed, and whether the drag landed in the Head Zone.
 */
@Composable
fun DragAimTrainerCard(languageMode: LanguageMode) {
    val trail = remember { mutableStateListOf<Offset>() }
    var dragStartMs by remember { mutableStateOf(0L) }
    var bestStraightness by remember { mutableIntStateOf(0) }
    var hitCount by remember { mutableIntStateOf(0) }
    var attempts by remember { mutableIntStateOf(0) }
    var lastVerdictEn by remember { mutableStateOf("Drag UP straight from the ring to the HEAD zone") }
    var lastVerdictBn by remember { mutableStateOf("নিচের রিং থেকে সোজা উপরে HEAD জোনে ড্র্যাগ করুন") }
    var lastAngleDeg by remember { mutableFloatStateOf(0f) }
    var lastSpeedPx by remember { mutableIntStateOf(0) }
    var lastHit by remember { mutableStateOf<Boolean?>(null) }

    HudPanel(borderColor = PlasmaPurple.copy(alpha = 0.7f), accentGlow = PlasmaPurple) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = localizedText(
                        languageMode,
                        "Drag-Head Practice Pad (In-App)",
                        "ড্র্যাগ-হেড প্র্যাকটিস প্যাড (অ্যাপের ভেতর)"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = ElectricCyan
                )
                Text(
                    text = localizedText(
                        languageMode,
                        "Trains straight vertical upward drag for consistent headshots — 100% safe, no cheat/macro.",
                        "সোজা উপরে ড্র্যাগ করার হাত সেট করুন — কোনো হ্যাক/ম্যাক্রো নেই, সম্পূর্ণ নিরাপদ।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            StatusPill(
                text = if (attempts > 0) "$hitCount/$attempts HIT" else "READY",
                color = if (lastHit == true) EmeraldSafe else ElectricCyan
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(VoidBlack.copy(alpha = 0.95f), PlasmaPurple.copy(alpha = 0.14f), VoidBlack.copy(alpha = 0.95f))
                    )
                )
                .border(
                    width = 1.dp,
                    color = when (lastHit) {
                        true -> EmeraldSafe
                        false -> AmberWarm
                        null -> HudBorder
                    },
                    shape = RoundedCornerShape(16.dp)
                )
                .testTag("drag_aim_trainer_pad")
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { start ->
                            trail.clear()
                            trail.add(start)
                            dragStartMs = System.currentTimeMillis()
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            trail.add(change.position)
                        },
                        onDragEnd = {
                            if (trail.size < 2) return@detectDragGestures
                            val first = trail.first()
                            val last = trail.last()
                            val dx = last.x - first.x
                            val dy = first.y - last.y // positive when dragging UP
                            val dist = hypot(dx, dy)
                            val elapsedSec = ((System.currentTimeMillis() - dragStartMs).coerceAtLeast(30L)) / 1000f
                            val speed = (dist / elapsedSec).roundToInt()
                            // Angle deviation from pure vertical UP (0 deg = straight up)
                            val angleFromUp = abs(Math.toDegrees(atan2(dx.toDouble(), dy.coerceAtLeast(1f).toDouble()))).toFloat()
                            val straightness = (100f - (angleFromUp * 2.5f)).roundToInt().coerceIn(0, 100)
                            val minHeadDrag = size.height * 0.42f
                            val hitHead = dy >= minHeadDrag && angleFromUp <= 13f

                            attempts++
                            if (hitHead) hitCount++
                            if (straightness > bestStraightness) bestStraightness = straightness
                            lastAngleDeg = angleFromUp
                            lastSpeedPx = speed
                            lastHit = hitHead

                            when {
                                dy < minHeadDrag -> {
                                    lastVerdictEn = "Too short! Drag faster & higher to reach HEAD"
                                    lastVerdictBn = "ছোট ড্র্যাগ! আরেকটু জোরে ও উপরে টানুন"
                                }
                                angleFromUp > 13f -> {
                                    val dir = if (dx > 0) "right" else "left"
                                    val dirBn = if (dx > 0) "ডানে" else "বামে"
                                    lastVerdictEn = "Drifted ${angleFromUp.toInt()}° $dir — keep thumb straight UP"
                                    lastVerdictBn = "${angleFromUp.toInt()}° $dirBn সরে গেছে — সোজা উপরে টানুন"
                                }
                                else -> {
                                    lastVerdictEn = "HEAD ZONE HIT! Straightness $straightness%"
                                    lastVerdictBn = "HEAD জোন হিট! সোজা ড্র্যাগ $straightness%"
                                }
                            }
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val headY = size.height * 0.22f
                val chestY = size.height * 0.46f
                val startY = size.height * 0.80f

                // Dashed vertical guide line
                drawLine(
                    color = ElectricCyan.copy(alpha = 0.28f),
                    start = Offset(cx, headY),
                    end = Offset(cx, startY),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )

                // Target silhouette: chest + glowing head zone
                drawCircle(
                    color = TextSecondary.copy(alpha = 0.25f),
                    radius = 28.dp.toPx(),
                    center = Offset(cx, chestY),
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = if (lastHit == true) EmeraldSafe.copy(alpha = 0.28f) else CrimsonAlert.copy(alpha = 0.22f),
                    radius = 21.dp.toPx(),
                    center = Offset(cx, headY)
                )
                drawCircle(
                    color = if (lastHit == true) EmeraldSafe else CrimsonAlert,
                    radius = 21.dp.toPx(),
                    center = Offset(cx, headY),
                    style = Stroke(width = 2.dp.toPx())
                )

                // Fire start ring at bottom
                drawCircle(
                    color = ElectricCyan.copy(alpha = 0.7f),
                    radius = 18.dp.toPx(),
                    center = Offset(cx, startY),
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = ElectricCyan.copy(alpha = 0.22f),
                    radius = 18.dp.toPx(),
                    center = Offset(cx, startY)
                )

                // Draw player drag trail
                if (trail.size >= 2) {
                    val path = Path().apply {
                        moveTo(trail.first().x, trail.first().y)
                        for (i in 1 until trail.size) {
                            lineTo(trail[i].x, trail[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = if (lastHit == true) EmeraldSafe else ElectricCyan,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            Text(
                text = "HEAD",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = if (lastHit == true) EmeraldSafe else CrimsonAlert,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
            )
            Text(
                text = "DRAG UP ↑",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 9.sp,
                color = ElectricCyan,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = localizedText(languageMode, lastVerdictEn, lastVerdictBn),
            style = MaterialTheme.typography.bodySmall,
            color = when (lastHit) {
                true -> EmeraldSafe
                false -> AmberWarm
                null -> TextPrimary
            },
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Angle: ${lastAngleDeg.roundToInt()}°",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = "Speed: $lastSpeedPx px/s",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan
            )
            Text(
                text = "Best: $bestStraightness%",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldSafe
            )
        }
    }
}
