package com.example.ui.screens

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.R
import com.example.engine.PermissionHelper
import com.example.model.LanguageMode
import com.example.model.PermissionKey
import com.example.model.SensiRuntimeState
import com.example.model.ShizukuStatus
import com.example.ui.components.HudPanel
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.localizedText
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.HudCardElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

/**
 * Illustrated & animated step-by-step interactive user guide for:
 * 1) Installing & starting Shizuku via Wireless Debugging
 * 2) Enabling 1-switch Instant Accessibility Game Space + Overlay
 * 3) Auto-Applying Gaming Sensi (DPI + Pointer Speed) & Built-in No-Shizuku fallback
 */
@Composable
fun SetupGuideScreen(
    languageMode: LanguageMode,
    sensiState: SensiRuntimeState,
    onRefreshAll: () -> Unit,
    onConnectOrAllowShizuku: () -> Unit,
    onOpenShizukuPlayStore: () -> Unit,
    onOpenShizukuGitHub: () -> Unit,
    onOpenPermission: (PermissionKey) -> Unit,
    onTestSensi: () -> Unit,
    onResetDpi: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onRefreshAll()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val hasOverlay = PermissionHelper.canDrawOverlays(context)
    val hasAccessibility = PermissionHelper.hasAccessibilityServiceEnabled(context)
    val hasUsageStats = PermissionHelper.hasUsageStatsAccess(context)

    val infiniteTransition = rememberInfiniteTransition(label = "guide_animations")
    val animProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "guide_pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        ScreenTopBar(
            title = localizedText(languageMode, "Animated Setup Guide", "ছবি ও অ্যানিমেটেড ইউজার গাইড"),
            subtitle = localizedText(
                languageMode,
                "Shizuku Sensi • Auto Game Space • Easy Walkthrough",
                "সিজুকা সেন্সি • অটো গেম স্পেস • সহজ নির্দেশিকা"
            ),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Readiness Checklist
            item {
                val readyCount = listOf(
                    sensiState.shizukuStatus == ShizukuStatus.READY,
                    hasAccessibility || hasUsageStats,
                    hasOverlay
                ).count { it }
                HudPanel(
                    borderColor = if (readyCount == 3) EmeraldSafe else ElectricCyan,
                    accentGlow = if (readyCount == 3) EmeraldSafe else ElectricCyan
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "Live Setup Status ($readyCount / 3 Ready)",
                                    "লাইভ সেটআপ অবস্থা ($readyCount / ৩টি প্রস্তুত)"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "Every toggle updates live as soon as you grant it.",
                                    "প্রতিটি অপশন চালু করার সাথে সাথেই এখানে সবুজ হয়ে যাবে।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        OutlinedButton(
                            onClick = onRefreshAll,
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LiveCheckChip(
                            label = "Overlay",
                            ok = hasOverlay,
                            modifier = Modifier.weight(1f)
                        )
                        LiveCheckChip(
                            label = "Game Watch",
                            ok = hasAccessibility || hasUsageStats,
                            modifier = Modifier.weight(1f)
                        )
                        LiveCheckChip(
                            label = "Shizuku",
                            ok = sensiState.shizukuStatus == ShizukuStatus.READY,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // STEP 1: Shizuku Install + Wireless Debugging Animated Guide
            item {
                val preview1 = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_guide_shizuku_setup_1798306406925)
                } else null
                val shizukuColor = when (sensiState.shizukuStatus) {
                    ShizukuStatus.READY -> EmeraldSafe
                    ShizukuStatus.NOT_INSTALLED -> ElectricCyan
                    else -> AmberWarm
                }
                HudPanel(borderColor = shizukuColor, accentGlow = shizukuColor) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(text = "STEP 1 • SHIZUKU", color = shizukuColor)
                        StatusPill(
                            text = localizedText(
                                languageMode,
                                sensiState.shizukuStatus.labelEn,
                                sensiState.shizukuStatus.labelBn
                            ),
                            color = shizukuColor
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    AsyncImage(
                        model = R.drawable.img_guide_shizuku_setup_1798306406925,
                        contentDescription = "Shizuku Wireless Debugging Setup Illustration",
                        placeholder = preview1,
                        error = preview1,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, shizukuColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Live Animated Signal Bridge Diagram
                    AnimatedBridgeVisual(progress = animProgress, connected = sensiState.shizukuStatus == ShizukuStatus.READY)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = localizedText(
                            languageMode,
                            "How to Start Shizuku in 60 Seconds (No PC / No Root)",
                            "মাত্র ১ মিনিটে Shizuku চালু করার সহজ নিয়ম (কম্পিউটার বা রুট ছাড়াই)"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = localizedText(
                            languageMode,
                            "1. Download official Shizuku from Play Store or GitHub below.\n2. Open Phone Settings → About Phone → tap 'Build Number' 7 times to unlock Developer Options.\n3. Open Shizuku → tap 'Pairing' → open Developer Options → turn ON 'Wireless Debugging' → tap 'Pair device with pairing code' and type the 6-digit code in Shizuku's notification.\n4. Return to Shizuku → tap 'Start' → then tap 'Allow' when ULTRA FPS asks!",
                            "১. নিচের বাটন থেকে অফিশিয়াল Shizuku নামান (Play Store বা GitHub)।\n২. ফোনের Settings → About Phone → Build Number-এ ৭ বার ট্যাপ করে Developer Options চালু করুন।\n৩. Shizuku অ্যাপ খুলে Pairing-এ চাপুন → Developer Options থেকে Wireless Debugging অন করে ৬-সংখ্যার Pairing Code বসিয়ে Pair করুন।\n৪. Shizuku-তে 'Start' চাপুন → তারপর এখানে 'Allow Shizuku'-তে চাপ দিয়ে অনুমতি দিন।"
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
                            onClick = onOpenShizukuPlayStore,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = VoidBlack),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("guide_shizuku_playstore_button")
                        ) {
                            Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PLAY STORE", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenShizukuGitHub,
                            border = BorderStroke(1.dp, PlasmaPurple),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PlasmaPurple),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("guide_shizuku_github_button")
                        ) {
                            Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("GITHUB APK", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { PermissionHelper.openDeveloperOptions(context) },
                            border = BorderStroke(1.dp, HudBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(15.dp), tint = ElectricCyan)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                localizedText(languageMode, "Dev Options", "ডেভেলপার অপশন"),
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                        Button(
                            onClick = onConnectOrAllowShizuku,
                            colors = ButtonDefaults.buttonColors(containerColor = shizukuColor, contentColor = VoidBlack),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("guide_shizuku_connect_button")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                when (sensiState.shizukuStatus) {
                                    ShizukuStatus.READY -> localizedText(languageMode, "CONNECTED", "কানেক্টেড")
                                    ShizukuStatus.NEEDS_PERMISSION -> localizedText(languageMode, "ALLOW NOW", "অনুমতি দিন")
                                    ShizukuStatus.INSTALLED_NOT_RUNNING -> localizedText(languageMode, "START SHIZUKU", "চালু করুন")
                                    ShizukuStatus.NOT_INSTALLED -> localizedText(languageMode, "INSTALL FIRST", "ইনস্টল করুন")
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // STEP 2: Auto Game Space Without Opening ULTRA FPS
            item {
                val preview2 = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_guide_gamespace_auto_1798306407633)
                } else null
                val watcherReady = hasOverlay && (hasAccessibility || hasUsageStats)
                HudPanel(
                    borderColor = if (watcherReady) EmeraldSafe else PlasmaPurple,
                    accentGlow = PlasmaPurple
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(text = "STEP 2 • AUTO GAME SPACE", color = PlasmaPurple)
                        StatusPill(
                            text = if (hasAccessibility) "INSTANT (~0.1s)" else if (hasUsageStats) "AUTO READY" else "ENABLE WATCHER",
                            color = if (watcherReady) EmeraldSafe else AmberWarm
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    AsyncImage(
                        model = R.drawable.img_guide_gamespace_auto_1798306407633,
                        contentDescription = "Auto Game Space Welcome Banner & Side Edge Handle Illustration",
                        placeholder = preview2,
                        error = preview2,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, PlasmaPurple.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Animated Game Space Top Banner + Side Bar Preview
                    AnimatedGameSpaceDemo(progress = animProgress)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = localizedText(
                            languageMode,
                            "Auto-Launch Game Space Directly From Home Screen",
                            "অ্যাপ না খুলেই ফ্রি ফায়ারে ঢুকলেই গেম স্পেস আসার নিয়ম"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = localizedText(
                            languageMode,
                            "Turn ON two one-time permissions below:\n1. Display Over Other Apps (shows the floating banner & side edge slider)\n2. Instant Game Space Watcher (Accessibility) — detects Free Fire in ~0.1s even if you closed ULTRA FPS or restarted your phone! It NEVER reads screen text or passwords.",
                            "মাত্র একবার নিচের ২টি অনুমতি অন রাখুন:\n১. Display Over Other Apps (উপরে ওয়েলকাম ব্যানার ও ডান পাশে গেম স্পেস বার দেখাতে)\n২. Instant Game Space Watcher (Accessibility) — এটি চালু করলে আপনি ULTRA FPS অ্যাপ বন্ধ করে দিলেও বা ফোন রিস্টার্ট করলেও হোম স্ক্রিন থেকে ফ্রি ফায়ারে ঢোকার সাথে সাথে অটো বুস্ট ও গেম স্পেস বার চলে আসবে!"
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
                            onClick = { onOpenPermission(PermissionKey.ACCESSIBILITY) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (hasAccessibility) EmeraldSafe else ElectricCyan,
                                contentColor = VoidBlack
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("guide_enable_accessibility_button")
                        ) {
                            Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (hasAccessibility) localizedText(languageMode, "WATCHER ON", "ওয়াচার চালু")
                                else localizedText(languageMode, "ENABLE WATCHER", "ওয়াচার অন করুন"),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = { onOpenPermission(PermissionKey.OVERLAY) },
                            border = BorderStroke(1.dp, if (hasOverlay) EmeraldSafe else AmberWarm),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = if (hasOverlay) EmeraldSafe else AmberWarm),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Layers, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (hasOverlay) localizedText(languageMode, "OVERLAY ON", "ওভারলে চালু")
                                else localizedText(languageMode, "ENABLE OVERLAY", "ওভারলে দিন"),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // STEP 3: Real Gaming Sensi + Live Test + Non-Shizuku Info
            item {
                val preview3 = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_guide_sensi_dpi_1798306407672)
                } else null
                HudPanel(borderColor = ElectricCyan.copy(alpha = 0.7f), accentGlow = ElectricCyan) {
                    StatusPill(text = "STEP 3 • SENSI & DPI AUTO-RESET", color = ElectricCyan)
                    Spacer(modifier = Modifier.height(10.dp))
                    AsyncImage(
                        model = R.drawable.img_guide_sensi_dpi_1798306407672,
                        contentDescription = "Gaming Sensitivity & Display DPI Calibration Illustration",
                        placeholder = preview3,
                        error = preview3,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = localizedText(
                            languageMode,
                            "How Gaming Sensi Helps Drag Shots & Auto-Restores",
                            "সেন্সি যেভাবে ড্র্যাগ দ্রুত করে ও গেম শেষে রিসেট হয়"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = localizedText(
                            languageMode,
                            "• When Free Fire opens, ULTRA FPS automatically applies your chosen Sensi preset (display DPI boost + higher pointer speed + faster touch response) + Android Game Performance Mode.\n• When you exit the game, your original phone DPI returns automatically — zero stuck tiny icons!\n• Want to stay completely Shizuku-free? You can still open Developer Options (Smallest Width) & Pointer Speed directly from Boost Engine with 1 tap.",
                            "• ফ্রি ফায়ার খুললেই আপনার পছন্দের সেন্সি (DPI বুস্ট + পয়েন্টার স্পিড + ফাস্ট টাচ) ও অ্যান্ড্রয়েড গেম পারফরম্যান্স মোড অটো চালু হবে।\n• গেম থেকে বের হলেই ফোনের আসল DPI অটোমেটিক ফিরে আসবে।\n• কেউ Shizuku নামাতে না চাইলে 'No-Shizuku' বাটন দিয়ে ১ ক্লিকেই ফোনের Developer DPI ও Pointer Speed সেটিংস ব্যবহার করতে পারবেন — আর Auto Game Space ও High Hz Shizuku ছাড়াই কাজ করে!"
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
                            onClick = onTestSensi,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = VoidBlack),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                localizedText(languageMode, "TEST SENSI", "সেন্সি টেস্ট"),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = onResetDpi,
                            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.8f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                localizedText(languageMode, "RESET DPI", "রিসেট DPI"),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Honest Safety & Why Shizuku Note
            item {
                HudPanel(borderColor = HudBorder) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = EmeraldSafe)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "Why Shizuku Bridge Instead of Built-In ADB?",
                                    "অ্যাপের ভেতরে শিজুকা-র বদলে শিজুকা ব্রিজ কেন বেশি নিরাপদ?"
                                ),
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                color = EmeraldSafe
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "Google Play Protect flags apps that ship private ADB key daemons inside APK files. Connecting through official open-source Shizuku keeps ULTRA FPS clean, fast, and 100% safe for your Google & Free Fire accounts.",
                                    "অ্যাপের ভেতর লুকানো ADB সার্ভার দিলে Google Play Protect ঝুঁকি দেখায়। অফিশিয়াল Shizuku ব্রিজ ব্যবহার করলে আপনার ফোন ও গেম অ্যাকাউন্ট ১০০% নিরাপদ থাকে, আর Shizuku ছাড়াও Auto Game Space ও Pointer/DPI শর্টকাট কাজ করে।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveCheckChip(label: String, ok: Boolean, modifier: Modifier = Modifier) {
    val c = if (ok) EmeraldSafe else AmberWarm
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(c.copy(alpha = 0.14f))
            .border(1.dp, c.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (ok) "✓ $label" else "• $label",
            fontFamily = JetBrainsMonoFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = c,
            maxLines = 1
        )
    }
}

@Composable
private fun AnimatedBridgeVisual(progress: Float, connected: Boolean) {
    val activeColor = if (connected) EmeraldSafe else ElectricCyan
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(VoidBlack.copy(alpha = 0.78f))
            .border(1.dp, HudBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val y = size.height / 2f
            val leftX = 46.dp.toPx()
            val rightX = size.width - 46.dp.toPx()
            drawLine(
                color = activeColor.copy(alpha = 0.3f),
                start = Offset(leftX, y),
                end = Offset(rightX, y),
                strokeWidth = 3.dp.toPx()
            )
            // Moving energy packet across bridge
            val packetX = leftX + (rightX - leftX) * progress
            drawCircle(
                color = activeColor,
                radius = 5.dp.toPx(),
                center = Offset(packetX, y)
            )
            drawCircle(
                color = PlasmaPurple.copy(alpha = 0.55f),
                radius = 9.dp.toPx(),
                center = Offset(packetX, y),
                style = Stroke(width = 1.5.dp.toPx())
            )
        }
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ADB / Shizuku", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = activeColor, fontWeight = FontWeight.Bold)
            Text("ULTRA FPS DPI", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = PlasmaPurple, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AnimatedGameSpaceDemo(progress: Float) {
    val slideOffset = if (progress < 0.25f) progress * 4f else if (progress > 0.85f) (1f - progress) / 0.15f else 1f
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    listOf(VoidBlack, HudCardElevated.copy(alpha = 0.9f))
                )
            )
            .border(1.dp, HudBorder, RoundedCornerShape(14.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Top sliding welcome banner
            val bannerW = size.width * 0.62f
            val bannerH = 22.dp.toPx()
            val bannerX = (size.width - bannerW) / 2f
            val bannerY = (-bannerH + (bannerH + 10.dp.toPx()) * slideOffset)
            drawRoundRect(
                color = ElectricCyan.copy(alpha = 0.24f),
                topLeft = Offset(bannerX, bannerY),
                size = Size(bannerW, bannerH),
                cornerRadius = CornerRadius(99f, 99f)
            )
            drawRoundRect(
                color = ElectricCyan,
                topLeft = Offset(bannerX, bannerY),
                size = Size(bannerW, bannerH),
                cornerRadius = CornerRadius(99f, 99f),
                style = Stroke(width = 1.4.dp.toPx())
            )

            // Right sliding Game Space handle
            val edgeW = 10.dp.toPx()
            val edgeH = 44.dp.toPx()
            val edgeX = size.width - (edgeW * slideOffset)
            val edgeY = (size.height - edgeH) / 2f
            drawRoundRect(
                color = PlasmaPurple,
                topLeft = Offset(edgeX, edgeY),
                size = Size(edgeW, edgeH),
                cornerRadius = CornerRadius(12f, 12f)
            )

            // Subtle Free Fire drag wave preview inside mini phone
            val path = Path().apply {
                moveTo(size.width * 0.14f, size.height * 0.78f)
                quadraticTo(
                    size.width * 0.35f,
                    size.height * 0.45f,
                    size.width * 0.52f,
                    size.height * 0.44f
                )
            }
            drawPath(path, color = EmeraldSafe.copy(alpha = 0.55f), style = Stroke(2.dp.toPx()))
        }
        Text(
            text = "GAME SPACE ACTIVE • SENSI ON",
            fontFamily = JetBrainsMonoFamily,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = ElectricCyan,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 13.dp)
        )
        Text(
            text = "Free Fire Screen • Swipe edge bar left anytime",
            fontFamily = JetBrainsMonoFamily,
            fontSize = 9.sp,
            color = TextSecondary,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 10.dp)
        )
    }
}
