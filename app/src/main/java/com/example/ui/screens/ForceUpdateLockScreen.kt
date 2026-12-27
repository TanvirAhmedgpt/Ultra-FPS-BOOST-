package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.engine.PermissionHelper
import com.example.model.PermissionKey
import com.example.model.ReleaseConfig
import com.example.model.UpdateCheckState
import com.example.model.UpdateManifest
import com.example.ui.components.CyberBackground
import com.example.ui.components.HudPanel
import com.example.ui.components.StatusPill
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import java.util.Locale

/**
 * Full-screen, non-dismissible force-update blocker.
 * Intercepts Back button and swallows background taps so old versions cannot be used
 * until the verified update is downloaded and installed.
 */
@Composable
fun ForceUpdateLockScreen(
    updateState: UpdateCheckState,
    lockedManifest: UpdateManifest,
    onDownloadUpdate: (UpdateManifest) -> Unit,
    onInstallUpdate: (String) -> Boolean,
    onRetryCheck: () -> Unit
) {
    val context = LocalContext.current
    // Completely block Android back navigation while update is required
    BackHandler(enabled = true) {}

    val pulseTransition = rememberInfiniteTransition(label = "force_update_pulse")
    val iconScale by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "icon_scale"
    )

    CyberBackground(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                // Consume all touch events so nothing behind can be tapped
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                    }
                }
            }
            .testTag("force_update_lock_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .scale(iconScale)
                    .clip(CircleShape)
                    .background(CrimsonAlert.copy(alpha = 0.14f))
                    .border(2.dp, CrimsonAlert, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = "Mandatory Update",
                    tint = CrimsonAlert,
                    modifier = Modifier.size(46.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            StatusPill(text = "MANDATORY UPDATE • বাধ্যতামূলক আপডেট", color = CrimsonAlert)

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "PLEASE UPDATE!",
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = ElectricCyan,
                textAlign = TextAlign.Center
            )
            Text(
                text = "আপডেট করুন প্লিজ! নতুন ভার্সন ছাড়া পুরোনো অ্যাপ আর চলবে না।",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            HudPanel(borderColor = ElectricCyan.copy(alpha = 0.65f), accentGlow = ElectricCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Current", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                            fontFamily = JetBrainsMonoFamily,
                            color = CrimsonAlert,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text("→", color = ElectricCyan, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Column(horizontalAlignment = Alignment.End) {
                        Text("New Version", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = "v${lockedManifest.versionName} (${lockedManifest.versionCode})",
                            fontFamily = JetBrainsMonoFamily,
                            color = EmeraldSafe,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (lockedManifest.releaseNotes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = lockedManifest.releaseNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }

                if (lockedManifest.sha256.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "SHA-256: ${lockedManifest.sha256.take(24)}...",
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldSafe
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            when (updateState) {
                is UpdateCheckState.Downloading -> {
                    val sizeMb = String.format(Locale.US, "%.1f", updateState.downloadedBytes / (1024f * 1024f))
                    val totalMb = if (updateState.totalBytes > 0) {
                        " / ${String.format(Locale.US, "%.1f", updateState.totalBytes / (1024f * 1024f))} MB"
                    } else ""
                    HudPanel(borderColor = ElectricCyan) {
                        Text(
                            text = "Downloading... ${updateState.progressPercent}% ($sizeMb MB$totalMb)",
                            style = MaterialTheme.typography.titleMedium,
                            color = ElectricCyan
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { updateState.progressPercent / 100f },
                            color = ElectricCyan,
                            trackColor = HudBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(99.dp))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Verifying SHA-256 checksum & packageName automatically...",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                is UpdateCheckState.ReadyToInstall -> {
                    HudPanel(borderColor = EmeraldSafe, accentGlow = EmeraldSafe) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmeraldSafe)
                            Text(
                                text = "Verified! Ready to install v${updateState.manifest.versionName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldSafe
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                if (!PermissionHelper.canRequestPackageInstalls(context)) {
                                    Toast.makeText(
                                        context,
                                        "Allow 'Install unknown apps' to finish updating",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    PermissionHelper.openPermissionSettings(context, PermissionKey.INSTALL_PACKAGES)
                                } else {
                                    val ok = onInstallUpdate(updateState.apkFilePath)
                                    if (!ok) {
                                        Toast.makeText(context, "Unable to launch installer", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSafe, contentColor = VoidBlack),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("force_update_install_button")
                        ) {
                            Icon(Icons.Rounded.InstallMobile, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("INSTALL UPDATE • ইনস্টল করুন", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                is UpdateCheckState.Error -> {
                    Text(
                        text = "${updateState.messageEn}\n${updateState.messageBn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CrimsonAlert,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onDownloadUpdate(lockedManifest) },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = VoidBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("force_update_retry_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("RETRY UPDATE • আবার চেষ্টা করুন", fontWeight = FontWeight.Bold)
                    }
                }

                else -> {
                    Button(
                        onClick = { onDownloadUpdate(lockedManifest) },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = VoidBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("force_update_download_button")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("UPDATE NOW • এখনই আপডেট করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    val url = lockedManifest.apkUrl.takeIf { it.startsWith("https://") }
                        ?: ReleaseConfig.GITHUB_RELEASES_URL
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }.onFailure {
                        Toast.makeText(context, "Unable to open browser", Toast.LENGTH_SHORT).show()
                    }
                },
                border = BorderStroke(1.dp, HudBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("force_update_browser_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Download Directly from GitHub Releases")
            }

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedButton(
                onClick = onRetryCheck,
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Re-check Update Status")
            }
        }
    }
}
