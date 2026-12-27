package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HeadshotFeel
import com.example.model.LanguageMode
import com.example.model.WeaponClass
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
import kotlin.math.roundToInt

private enum class DragVerdict { READY, PERFECT, OVERSHOOT, TOO_SHORT, OFF_AXIS }

@Composable
fun DragPracticeCard(
    languageMode: LanguageMode,
    selectedWeapon: WeaponClass,
    selectedFeel: HeadshotFeel,
    fireButtonSizePct: Int,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val trailPoints = remember { mutableStateListOf<Offset>() }
    var dragStartNs by remember { mutableStateOf(0L) }
    var lastScore by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(0) }
    var lastSpeedDpPerSec by remember { mutableFloatStateOf(0f) }
    var lastDistanceDp by remember { mutableFloatStateOf(0f) }
    var verdict by remember { mutableStateOf(DragVerdict.READY) }

    val targetDistMinDp = when (selectedWeapon) {
        WeaponClass.ONE_TAP -> 48f
        WeaponClass.AWM_SNIPER -> 38f
        else -> 54f
    }
    val targetDistMaxDp = when (selectedWeapon) {
        WeaponClass.ONE_TAP -> 132f
        WeaponClass.AWM_SNIPER -> 115f
        else -> 148f
    }

    val accent = when (verdict) {
        DragVerdict.READY -> ElectricCyan
        DragVerdict.PERFECT -> EmeraldSafe
        DragVerdict.OVERSHOOT -> CrimsonAlert
        DragVerdict.TOO_SHORT -> AmberWarm
        DragVerdict.OFF_AXIS -> PlasmaPurple
    }

    val feedbackMessage = when (verdict) {
        DragVerdict.READY -> friendlyText(
            languageMode,
            "Swipe UP from the round Fire Button to the cyan Head Circle to test your drag rhythm!",
            "নিচের গোল Fire Button থেকে উপরের নীল Head Circle পর্যন্ত আঙুল টানুন—আপনার ড্র্যাগ স্পিড ঠিক আছে কিনা দেখাবে!"
        )
        DragVerdict.PERFECT -> friendlyText(
            languageMode,
            "PERFECT DRAG ($lastScore% lock)! Keep this exact thumb speed in Free Fire matches.",
            "দারুণ হেডশট ড্র্যাগ ($lastScore% লক)! ম্যাচে ঠিক এই গতিতেই আঙুল টানলে রেড-নাম্বার হেডশট বাড়বে!"
        )
        DragVerdict.OVERSHOOT -> friendlyText(
            languageMode,
            "Too fast / long! Shots will fly OVER head. Switch Headshot Feel to STEADY or pull shorter.",
            "বেশি জোরে টেনেছেন! গুলি মাথার উপর দিয়ে যাবে — Headshot Feel-এ 'স্থির (Steady)' দিন অথবা একটু আস্তে টানুন।"
        )
        DragVerdict.TOO_SHORT -> friendlyText(
            languageMode,
            "Too short or slow! Shots stick to chest. Try FAST SNAP feel or swipe slightly faster.",
            "ড্র্যাগ ছোট বা ধীরে হয়েছে! গুলি বুকে আটকে যাবে — 'ফাস্ট স্ন্যাপ (Snap)' দিন অথবা আরেকটু দ্রুত উপরে টানুন।"
        )
        DragVerdict.OFF_AXIS -> friendlyText(
            languageMode,
            "Pulled too sideways! Keep an upward straight or gentle J-curve drag toward the head ring.",
            "আঙুল বেশি ডানে-বামে সরে গেছে! বুক থেকে সোজা বা হালকা J-শেপে উপরে টানুন।"
        )
    }

    HudPanel(
        borderColor = accent.copy(alpha = 0.65f),
        accentGlow = accent,
        modifier = modifier.testTag("drag_practice_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                StatusPill(
                    text = friendlyText(languageMode, "SAFE IN-APP TRAINER • ZERO MACROS", "ফ্রি ফায়ার ড্র্যাগ প্র্যাকটিস প্যাড"),
                    color = ElectricCyan
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = friendlyText(
                        languageMode,
                        "Headshot Drag Muscle-Memory Pad",
                        "হাতের ড্র্যাগ-স্পিড টেস্ট করুন (গেমে ঢোকার আগে)"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
            if (bestScore > 0) {
                StatusPill(text = "BEST $bestScore%", color = EmeraldSafe)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Drag Canvas (Chest/Fire zone -> Neck/Head zone)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0A1220), VoidBlack, Color(0xFF101522))
                    )
                )
                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .testTag("drag_practice_canvas")
                .pointerInput(selectedWeapon, selectedFeel, fireButtonSizePct) {
                    detectDragGestures(
                        onDragStart = { start ->
                            trailPoints.clear()
                            trailPoints.add(start)
                            dragStartNs = System.nanoTime()
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            trailPoints.add(change.position)
                        },
                        onDragEnd = {
                            if (trailPoints.size >= 2) {
                                val first = trailPoints.first()
                                val last = trailPoints.last()
                                val dyPx = first.y - last.y // positive = upward drag
                                val dxPx = abs(last.x - first.x)
                                val dyDp = with(density) { dyPx.toDp().value }
                                val dxDp = with(density) { dxPx.toDp().value }
                                val elapsedSec = ((System.nanoTime() - dragStartNs) / 1_000_000_000f).coerceAtLeast(0.05f)
                                val speed = (dyDp / elapsedSec).coerceAtLeast(0f)

                                lastDistanceDp = dyDp.coerceAtLeast(0f)
                                lastSpeedDpPerSec = speed

                                val feelAdj = selectedFeel.sliderDelta * 1.2f
                                val minDist = (targetDistMinDp - feelAdj).coerceIn(28f, 80f)
                                val maxDist = (targetDistMaxDp - feelAdj).coerceIn(95f, 175f)

                                val nextVerdict = when {
                                    dyDp < minDist || speed < 260f -> DragVerdict.TOO_SHORT
                                    dxDp > dyDp * 0.68f -> DragVerdict.OFF_AXIS
                                    dyDp > maxDist || speed > 1650f -> DragVerdict.OVERSHOOT
                                    else -> DragVerdict.PERFECT
                                }
                                verdict = nextVerdict

                                val idealDist = (minDist + maxDist) / 2f
                                val distAccuracy = (1f - abs(dyDp - idealDist) / idealDist).coerceIn(0f, 1f)
                                val straightness = (1f - (dxDp / dyDp.coerceAtLeast(1f)) * 0.7f).coerceIn(0f, 1f)
                                val computed = when (nextVerdict) {
                                    DragVerdict.PERFECT -> (76f + distAccuracy * 14f + straightness * 10f).roundToInt().coerceIn(75, 99)
                                    DragVerdict.OFF_AXIS -> (45f + straightness * 25f).roundToInt().coerceIn(30, 69)
                                    DragVerdict.TOO_SHORT -> (35f + distAccuracy * 30f).roundToInt().coerceIn(20, 68)
                                    DragVerdict.OVERSHOOT -> (40f + distAccuracy * 28f).roundToInt().coerceIn(25, 72)
                                    DragVerdict.READY -> 0
                                }
                                lastScore = computed
                                if (computed > bestScore) bestScore = computed
                            }
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val headY = size.height * 0.22f
                val fireY = size.height * 0.78f
                val fireRadius = (20.dp.toPx() * (fireButtonSizePct / 44f)).coerceIn(16.dp.toPx(), 30.dp.toPx())

                // Vertical J-drag alignment guide
                drawLine(
                    color = ElectricCyan.copy(alpha = 0.25f),
                    start = Offset(cx, fireY),
                    end = Offset(cx, headY + 18.dp.toPx()),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                )

                // Enemy Head Target Ring
                drawCircle(
                    color = EmeraldSafe.copy(alpha = 0.16f),
                    radius = 22.dp.toPx(),
                    center = Offset(cx, headY)
                )
                drawCircle(
                    color = EmeraldSafe,
                    radius = 18.dp.toPx(),
                    center = Offset(cx, headY),
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = CrimsonAlert,
                    radius = 4.dp.toPx(),
                    center = Offset(cx, headY)
                )

                // Virtual Fire Button Ring
                drawCircle(
                    color = AmberWarm.copy(alpha = 0.16f),
                    radius = fireRadius,
                    center = Offset(cx, fireY)
                )
                drawCircle(
                    color = AmberWarm,
                    radius = fireRadius,
                    center = Offset(cx, fireY),
                    style = Stroke(width = 2.dp.toPx())
                )

                // Player Swipe Trail
                if (trailPoints.size >= 2) {
                    val path = Path().apply {
                        moveTo(trailPoints.first().x, trailPoints.first().y)
                        for (i in 1 until trailPoints.size) {
                            lineTo(trailPoints[i].x, trailPoints[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = accent,
                        style = Stroke(
                            width = 4.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 5.dp.toPx(),
                        center = trailPoints.last()
                    )
                }
            }

            Text(
                text = "HEAD TARGET",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldSafe,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
            )
            Text(
                text = "FIRE ($fireButtonSizePct%)",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = AmberWarm,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PracticeStatPill(
                label = friendlyText(languageMode, "DISTANCE", "দূরত্ব"),
                value = if (lastDistanceDp > 0f) "${lastDistanceDp.roundToInt()} dp" else "--",
                accent = ElectricCyan,
                modifier = Modifier.weight(1f)
            )
            PracticeStatPill(
                label = friendlyText(languageMode, "SPEED", "ড্র্যাগ গতি"),
                value = if (lastSpeedDpPerSec > 0f) "${lastSpeedDpPerSec.roundToInt()} dp/s" else "--",
                accent = PlasmaPurple,
                modifier = Modifier.weight(1f)
            )
            PracticeStatPill(
                label = friendlyText(languageMode, "LOCK %", "হিট লক"),
                value = if (lastScore > 0) "$lastScore%" else "--",
                accent = accent,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.1f))
                .border(BorderStroke(1.dp, accent.copy(alpha = 0.45f)), RoundedCornerShape(10.dp))
                .padding(10.dp)
        ) {
            Text(
                text = feedbackMessage,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun PracticeStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(VoidBlack.copy(alpha = 0.45f))
            .border(1.dp, HudBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 9.sp,
            color = TextSecondary,
            maxLines = 1
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = accent,
            maxLines = 1
        )
    }
}
