package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.model.AdminDashboardState
import com.example.model.LanguageMode
import com.example.model.ReleaseConfig
import com.example.ui.components.HudPanel
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.localizedText
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import java.util.Locale

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Public
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import com.example.data.remote.AnalyticsUiState
import com.example.data.remote.OWNER_EMAIL
import com.example.data.remote.OwnerAnalyticsSummary
import com.example.model.DeviceTier

@Composable
fun AdminDashboardScreen(
    languageMode: LanguageMode,
    state: AdminDashboardState,
    isVerifiedOwnerEmail: Boolean,
    signedInEmail: String,
    analyticsState: AnalyticsUiState<OwnerAnalyticsSummary>,
    onSignOut: () -> Unit,
    onRefreshStatus: () -> Unit,
    onVerifyOwnerToken: (String) -> Unit,
    onLockOwnerSession: () -> Unit,
    onDispatchReleaseBuild: (releaseNotes: String, mandatory: Boolean) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    var tokenInput by remember { mutableStateOf("") }
    var notesInput by remember { mutableStateOf("ULTRA FPS v${BuildConfig.VERSION_NAME} verified release.") }
    var mandatoryToggle by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (state.serverReachable == null && !state.isLoading) {
            onRefreshStatus()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        ScreenTopBar(
            title = localizedText(languageMode, "Owner Analytics & Hub", "ওনার অ্যানালিটিক্স ও হাব"),
            subtitle = "Owner Cloud • @${ReleaseConfig.GITHUB_OWNER}",
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = onRefreshStatus,
                    enabled = !state.isLoading,
                    modifier = Modifier.testTag("admin_refresh_button")
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(color = ElectricCyan, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh status", tint = ElectricCyan)
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // LIVE OWNER USER DATABASE (Strictly readable ONLY by verified owner email)
            item {
                if (!isVerifiedOwnerEmail) {
                    HudPanel(borderColor = CrimsonAlert.copy(alpha = 0.7f), accentGlow = CrimsonAlert) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = CrimsonAlert)
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "Owner Database Locked",
                                    "ওনার ডাটাবেস লক করা আছে"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = localizedText(
                                languageMode,
                                "Live user counts & active device stats are restricted strictly to owner Google account ($OWNER_EMAIL). Signed in as: ${signedInEmail.ifBlank { "Unknown" }}",
                                "মোট ইউজার ও অ্যাক্টিভ ডিভাইস ডাটা শুধুমাত্র ওনার গুগল অ্যাকাউন্টের ($OWNER_EMAIL) জন্য। বর্তমান অ্যাকাউন্ট: ${signedInEmail.ifBlank { "Unknown" }}"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onSignOut,
                            border = BorderStroke(1.dp, ElectricCyan),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Switch Google Account")
                        }
                    }
                } else {
                    HudPanel(borderColor = EmeraldSafe.copy(alpha = 0.75f), accentGlow = EmeraldSafe) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Group, contentDescription = null, tint = EmeraldSafe)
                                Text(
                                    text = localizedText(
                                        languageMode,
                                        "Live User Database",
                                        "লাইভ ইউজার ডাটাবেস"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            StatusPill(text = "VERIFIED OWNER", color = EmeraldSafe)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Account: $signedInEmail",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        when (analyticsState) {
                            is AnalyticsUiState.Loading -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = ElectricCyan,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Syncing live users from Firestore...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            is AnalyticsUiState.Error -> {
                                Text(
                                    text = analyticsState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrimsonAlert
                                )
                            }
                            is AnalyticsUiState.Success -> {
                                val summary = analyticsState.data
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    StatMini("Total Users", "${summary.totalUsers}")
                                    StatMini("Online (15m)", "${summary.activeNowUsers}")
                                    StatMini("Today (24h)", "${summary.activeTodayUsers}")
                                    StatMini("Total Boosts", "${summary.totalBoosts}")
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "DEVICE TIER BREAKDOWN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    DeviceTier.entries.forEach { tier ->
                                        StatMini(tier.name, "${summary.tierCounts[tier] ?: 0}")
                                    }
                                }

                                if (summary.recentUsers.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "RECENT ACTIVE DEVICES (${summary.recentUsers.size})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        summary.recentUsers.take(25).forEach { rec ->
                                            val emailText = rec.userEmail.ifBlank { "Email not synced yet" }
                                            val androidText = rec.androidVersion.ifBlank { "Android" }
                                            val ipText = rec.deviceIp.ifBlank { "Offline / pending" }
                                            val locText = buildString {
                                                append(rec.locationLabel.ifBlank { "Unknown" })
                                                if (rec.ispName.isNotBlank()) {
                                                    append(" • ")
                                                    append(rec.ispName)
                                                }
                                            }
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(VoidBlack.copy(alpha = 0.45f))
                                                    .border(1.dp, HudBorder.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                                                    .padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Icon(
                                                            Icons.Rounded.PhoneAndroid,
                                                            contentDescription = null,
                                                            tint = ElectricCyan,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Text(
                                                            text = "${rec.manufacturer} ${rec.deviceModel}".trim(),
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = TextPrimary,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Text(
                                                        text = "${rec.boostCount} boosts • ${formatRelativeTime(rec.lastActiveEpochMs())}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = EmeraldSafe,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.Email,
                                                        contentDescription = null,
                                                        tint = PlasmaPurple,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = emailText,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = TextPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Text(
                                                    text = "${rec.deviceTier} • $androidText • ${rec.ramMb / 1024}GB • ${rec.maxHz}Hz • v${rec.appVersion} • ${rec.lastGameName.ifBlank { "ULTRA FPS" }}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary
                                                )
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.Public,
                                                        contentDescription = null,
                                                        tint = ElectricCyan,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = "IP: $ipText",
                                                        fontFamily = JetBrainsMonoFamily,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = ElectricCyan,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.LocationOn,
                                                        contentDescription = null,
                                                        tint = AmberWarm,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = locText,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = AmberWarm,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Live Server & Version Summary
            item {
                val serverColor = when (state.serverReachable) {
                    true -> EmeraldSafe
                    false -> CrimsonAlert
                    null -> TextSecondary
                }
                HudPanel(borderColor = serverColor.copy(alpha = 0.7f), accentGlow = ElectricCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.CloudQueue, contentDescription = null, tint = serverColor)
                            Text("Release Server Status", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        StatusPill(
                            text = when (state.serverReachable) {
                                true -> "ONLINE"
                                false -> "UNREACHABLE"
                                null -> "CHECKING"
                            },
                            color = serverColor
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatMini("Installed", "v${BuildConfig.VERSION_NAME}")
                        StatMini("Latest", state.releases.firstOrNull()?.tagName ?: "None")
                        StatMini("Downloads", "${state.totalAllTimeDownloads}")
                    }
                    if (!state.errorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = state.errorMessage, style = MaterialTheme.typography.labelSmall, color = CrimsonAlert)
                    }
                }
            }

            // Latest CI/CD Build Status
            item {
                val run = state.latestWorkflowRun
                val runColor = when (run?.conclusion?.lowercase()) {
                    "success" -> EmeraldSafe
                    "failure", "cancelled" -> CrimsonAlert
                    else -> AmberWarm
                }
                HudPanel(borderColor = HudBorder) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("GitHub Actions Build", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        StatusPill(text = (run?.conclusion ?: "NO RUNS").uppercase(), color = if (run != null) runColor else TextSecondary)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    if (run != null) {
                        Text("${run.name} • branch: ${run.branch}", style = MaterialTheme.typography.bodySmall, color = ElectricCyan)
                        Text("Status: ${run.status} • Updated: ${run.updatedAt}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    } else {
                        Text(
                            text = localizedText(
                                languageMode,
                                "No workflow runs found yet. Sync to GitHub & push to 'release' branch.",
                                "এখনো কোনো বিল্ড রান পাওয়া যায়নি। GitHub-এ সিংক করে 'release' ব্রাঞ্চে পুশ করুন।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Owner Authentication Gate (Strictly in-memory token, never saved!)
            item {
                HudPanel(
                    borderColor = if (state.isOwnerVerified) EmeraldSafe else PlasmaPurple,
                    accentGlow = if (state.isOwnerVerified) EmeraldSafe else PlasmaPurple
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = if (state.isOwnerVerified) Icons.Rounded.VerifiedUser else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (state.isOwnerVerified) EmeraldSafe else PlasmaPurple
                        )
                        Text(
                            text = if (state.isOwnerVerified) {
                                "Verified Owner: @${state.verifiedLogin}"
                            } else {
                                localizedText(languageMode, "Owner-Only Release Controls", "শুধু মালিকের রিলিজ নিয়ন্ত্রণ")
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    if (!state.isOwnerVerified) {
                        Text(
                            text = localizedText(
                                languageMode,
                                "Release publishing controls are locked. Enter your personal GitHub token (actions:write) for this session only — never stored or embedded in the APK.",
                                "রিলিজ কন্ট্রোল লক করা আছে। শুধু এই সেশনের জন্য আপনার GitHub টোকেন দিন (অ্যাপে সংরক্ষিত হয় না)।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = tokenInput,
                            onValueChange = { tokenInput = it },
                            label = { Text("GitHub PAT (in-memory only)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PlasmaPurple,
                                unfocusedBorderColor = HudBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("owner_token_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                onVerifyOwnerToken(tokenInput)
                                tokenInput = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PlasmaPurple, contentColor = TextPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("verify_owner_button")
                        ) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("VERIFY OWNER (@${ReleaseConfig.GITHUB_OWNER})", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        OutlinedTextField(
                            value = notesInput,
                            onValueChange = { notesInput = it },
                            label = { Text("Release Notes") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricCyan,
                                unfocusedBorderColor = HudBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Mark as Mandatory Update", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            Switch(
                                checked = mandatoryToggle,
                                onCheckedChange = { mandatoryToggle = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = VoidBlack, checkedTrackColor = CrimsonAlert)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onDispatchReleaseBuild(notesInput, mandatoryToggle) },
                                enabled = !state.isDispatching,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSafe, contentColor = VoidBlack),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dispatch_release_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (state.isDispatching) "DISPATCHING..." else "BUILD & RELEASE", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onLockOwnerSession,
                                border = BorderStroke(1.dp, CrimsonAlert),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert)
                            ) {
                                Text("LOCK")
                            }
                        }
                    }

                    if (!state.dispatchMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.dispatchMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                    }
                }
            }

            // Release History & Real Download Stats
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("RELEASE HISTORY & STATS", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(ReleaseConfig.GITHUB_RELEASES_URL))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }.onFailure {
                                Toast.makeText(context, "Unable to open browser", Toast.LENGTH_SHORT).show()
                            }
                        },
                        border = BorderStroke(1.dp, HudBorder)
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("GitHub")
                    }
                }
            }

            if (state.releases.isEmpty()) {
                item {
                    HudPanel(borderColor = HudBorder) {
                        Text(
                            text = localizedText(
                                languageMode,
                                "No published releases on GitHub yet. Once your first CI/CD release completes, tags and live download counts will appear here.",
                                "GitHub-এ এখনো কোনো রিলিজ নেই। প্রথম রিলিজ পাবলিশ হলে এখানে ভার্সন ও ডাউনলোড সংখ্যা দেখাবে।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                items(state.releases, key = { it.tagName }) { rel ->
                    HudPanel(borderColor = if (rel.isPrerelease) AmberWarm else ElectricCyan.copy(alpha = 0.5f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rel.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    text = "${rel.tagName} • ${rel.publishedAt} • ${String.format(Locale.US, "%.1f", rel.apkSizeMb)} MB",
                                    fontFamily = JetBrainsMonoFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.Download, contentDescription = null, tint = EmeraldSafe, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${rel.totalDownloads}",
                                    fontFamily = OrbitronFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldSafe
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMini(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text(
            text = value,
            fontFamily = OrbitronFamily,
            fontWeight = FontWeight.Bold,
            color = ElectricCyan
        )
    }
}

private fun formatRelativeTime(epochMs: Long): String {
    if (epochMs <= 0L) return "just now"
    val diffSec = ((System.currentTimeMillis() - epochMs).coerceAtLeast(0L)) / 1000L
    return when {
        diffSec < 60L -> "just now"
        diffSec < 3600L -> "${diffSec / 60L}m ago"
        diffSec < 86400L -> "${diffSec / 3600L}h ago"
        else -> "${diffSec / 86400L}d ago"
    }
}

