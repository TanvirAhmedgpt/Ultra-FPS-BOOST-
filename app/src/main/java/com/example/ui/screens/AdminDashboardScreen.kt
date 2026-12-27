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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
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

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.heightIn
import com.example.data.remote.AppUserRecord
import com.example.model.HeadshotFeel
import com.example.model.WeaponClass
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SpecularRim
import kotlin.math.roundToInt

@Composable
fun AdminDashboardScreen(
    languageMode: LanguageMode,
    state: AdminDashboardState,
    isVerifiedOwnerEmail: Boolean,
    signedInEmail: String,
    analyticsState: AnalyticsUiState<OwnerAnalyticsSummary>,
    ownerActionMessage: String? = null,
    developerAiSuggestState: com.example.ui.ai.DeveloperAiSuggestState = com.example.ui.ai.DeveloperAiSuggestState.Idle,
    onAiSuggestForCustomer: (AppUserRecord) -> Unit = {},
    onLocalDraftForCustomer: (AppUserRecord) -> Unit = {},
    onResetDeveloperAiSuggest: () -> Unit = {},
    onClearOwnerActionMessage: () -> Unit = {},
    onSetUserBlocked: (targetUid: String, blocked: Boolean, reason: String) -> Unit = { _, _, _ -> },
    onPushRemotePreset: (targetUid: String, WeaponClass, HeadshotFeel, dpiPct: Int, firePct: Int, note: String) -> Unit = { _, _, _, _, _, _ -> },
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
    var blockTargetUser by remember { mutableStateOf<AppUserRecord?>(null) }
    var presetTargetUser by remember { mutableStateOf<AppUserRecord?>(null) }

    LaunchedEffect(ownerActionMessage) {
        if (!ownerActionMessage.isNullOrBlank()) {
            Toast.makeText(context, ownerActionMessage, Toast.LENGTH_LONG).show()
            onClearOwnerActionMessage()
        }
    }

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
                                    StatMini("Users", "${summary.totalUsers}")
                                    StatMini("Online", "${summary.activeNowUsers}")
                                    StatMini("Blocked", "${summary.blockedUsers}")
                                    StatMini("Boosts", "${summary.totalBoosts}")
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

                                                if (rec.isBlocked) {
                                                    StatusPill(
                                                        text = "BLOCKED${if (rec.blockReason.isNotBlank()) " • ${rec.blockReason.take(28)}" else ""}",
                                                        color = CrimsonAlert
                                                    )
                                                }
                                                if (rec.remoteWeapon.isNotBlank()) {
                                                    Text(
                                                        text = "Pushed preset: ${rec.remoteWeapon} • ${rec.remoteFeel} • DPI +${rec.remoteDpiPct}% • Fire ${rec.remoteFirePct}%",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = ElectricCyan,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }

                                                val isOwnerRow = rec.userEmail.equals(OWNER_EMAIL, ignoreCase = true)
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(top = 4.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    OutlinedButton(
                                                        onClick = { presetTargetUser = rec },
                                                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f)),
                                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                                                        shape = RoundedCornerShape(10.dp),
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .heightIn(min = 48.dp)
                                                            .testTag("admin_send_preset_${rec.userId}")
                                                    ) {
                                                        Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(15.dp))
                                                        Spacer(modifier = Modifier.width(5.dp))
                                                        Text("Send Preset", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }

                                                    if (!isOwnerRow) {
                                                        OutlinedButton(
                                                            onClick = {
                                                                if (rec.isBlocked) {
                                                                    onSetUserBlocked(rec.userId, false, "")
                                                                } else {
                                                                    blockTargetUser = rec
                                                                }
                                                            },
                                                            border = BorderStroke(
                                                                1.dp,
                                                                if (rec.isBlocked) EmeraldSafe.copy(alpha = 0.7f) else CrimsonAlert.copy(alpha = 0.7f)
                                                            ),
                                                            colors = ButtonDefaults.outlinedButtonColors(
                                                                contentColor = if (rec.isBlocked) EmeraldSafe else CrimsonAlert
                                                            ),
                                                            shape = RoundedCornerShape(10.dp),
                                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .heightIn(min = 48.dp)
                                                                .testTag("admin_block_toggle_${rec.userId}")
                                                        ) {
                                                            Icon(
                                                                if (rec.isBlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(15.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(5.dp))
                                                            Text(
                                                                text = if (rec.isBlocked) "Unblock" else "Block User",
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.Bold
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
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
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

    val targetToBlock = blockTargetUser
    if (targetToBlock != null) {
        BlockUserDialog(
            user = targetToBlock,
            languageMode = languageMode,
            onDismiss = { blockTargetUser = null },
            onConfirmBlock = { reason ->
                onSetUserBlocked(targetToBlock.userId, true, reason)
                blockTargetUser = null
            }
        )
    }

    val targetForPreset = presetTargetUser
    if (targetForPreset != null) {
        SendRemotePresetDialog(
            user = targetForPreset,
            languageMode = languageMode,
            aiSuggestState = developerAiSuggestState,
            onRequestAiSuggest = { onAiSuggestForCustomer(targetForPreset) },
            onRequestLocalDraft = { onLocalDraftForCustomer(targetForPreset) },
            onDismiss = {
                onResetDeveloperAiSuggest()
                presetTargetUser = null
            },
            onSend = { weapon, feel, dpiPct, firePct, note ->
                onPushRemotePreset(targetForPreset.userId, weapon, feel, dpiPct, firePct, note)
                onResetDeveloperAiSuggest()
                presetTargetUser = null
            }
        )
    }
}

@Composable
private fun BlockUserDialog(
    user: AppUserRecord,
    languageMode: LanguageMode,
    onDismiss: () -> Unit,
    onConfirmBlock: (String) -> Unit
) {
    var reason by remember { mutableStateOf("") }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(22.dp),
            color = ObsidianSurface,
            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = localizedText(languageMode, "Block User Access", "ইউজার ব্লক করুন"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CrimsonAlert
                )
                Text(
                    text = "${user.userEmail.ifBlank { user.deviceModel }} • ${user.manufacturer} ${user.deviceModel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it.take(160) },
                    label = { Text("Reason (optional)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonAlert,
                        unfocusedBorderColor = SpecularRim,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, SpecularRim),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Button(
                        onClick = { onConfirmBlock(reason) },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = TextPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Block Now", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SendRemotePresetDialog(
    user: AppUserRecord,
    languageMode: LanguageMode,
    aiSuggestState: com.example.ui.ai.DeveloperAiSuggestState = com.example.ui.ai.DeveloperAiSuggestState.Idle,
    onRequestAiSuggest: () -> Unit = {},
    onRequestLocalDraft: () -> Unit = {},
    onDismiss: () -> Unit,
    onSend: (WeaponClass, HeadshotFeel, Int, Int, String) -> Unit
) {
    var weapon by remember { mutableStateOf(WeaponClass.ALL_ROUND) }
    var feel by remember { mutableStateOf(HeadshotFeel.PRO) }
    var dpiPct by remember { mutableIntStateOf(6) }
    var firePct by remember { mutableIntStateOf(44) }
    var note by remember { mutableStateOf("Best tuned setup for your phone!") }

    LaunchedEffect(aiSuggestState) {
        if (aiSuggestState is com.example.ui.ai.DeveloperAiSuggestState.Success) {
            val s = aiSuggestState.suggestion
            weapon = s.weaponClass
            feel = s.headshotFeel
            dpiPct = s.dpiBoostPct.coerceIn(0, 20)
            firePct = s.fireButtonPct.coerceIn(35, 65)
            if (s.messageForUser.isNotBlank()) {
                note = s.messageForUser.take(1500)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(22.dp),
            color = ObsidianSurface,
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier
                    .heightIn(max = 660.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = localizedText(languageMode, "Push Recommended Preset", "ইউজারকে রেকমেন্ডেড সেটিং পাঠান"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ElectricCyan
                )
                Text(
                    text = "${user.manufacturer} ${user.deviceModel} • ${user.deviceTier} • ${user.ramMb / 1024}GB • ${user.maxHz}Hz • ${user.userEmail.ifBlank { user.deviceModel }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Button(
                    onClick = onRequestAiSuggest,
                    enabled = aiSuggestState !is com.example.ui.ai.DeveloperAiSuggestState.Loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PlasmaPurple,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("admin_ai_suggest_button")
                ) {
                    if (aiSuggestState is com.example.ui.ai.DeveloperAiSuggestState.Loading) {
                        CircularProgressIndicator(
                            color = TextPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI ফোন বিশ্লেষণ করছে...", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = localizedText(
                                languageMode,
                                "AI Suggest Best Setup For This Phone",
                                "AI দিয়ে এই ফোনের সেরা সেটিং ও মেসেজ তৈরি করুন"
                            ),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                when (aiSuggestState) {
                    is com.example.ui.ai.DeveloperAiSuggestState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(CrimsonAlert.copy(alpha = 0.14f))
                                .border(1.dp, CrimsonAlert.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(16.dp))
                                Text(aiSuggestState.message, style = MaterialTheme.typography.labelSmall, color = CrimsonAlert)
                            }
                            OutlinedButton(
                                onClick = onRequestLocalDraft,
                                border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldSafe),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_local_draft_button")
                            ) {
                                Text(
                                    text = localizedText(
                                        languageMode,
                                        "Generate Hardware Setup Message (Offline)",
                                        "অফলাইন হার্ডওয়্যার টিউনারে মেসেজ তৈরি করুন"
                                    ),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    is com.example.ui.ai.DeveloperAiSuggestState.Success -> {
                        val s = aiSuggestState.suggestion
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(PlasmaPurple.copy(alpha = 0.14f))
                                .border(1.dp, PlasmaPurple.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "ডেভেলপার AI সাজেশন (আপনার জন্য)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ElectricCyan
                            )
                            Text(
                                text = s.developerBriefBn.ifBlank { "এই ফোনের স্পেক অনুযায়ী নিচের সেটিং ও নির্দেশনা তৈরি করা হয়েছে। রিভিউ করে ১-ট্যাপে পাঠিয়ে দিন।" },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "GEN ${s.general} • RED ${s.redDot} • 2X ${s.scope2x} • 4X ${s.scope4x} • AWM ${s.sniperScope} • ${s.graphicsPreset}",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                color = EmeraldSafe
                            )
                        }
                    }
                    else -> Unit
                }

                HorizontalDivider(color = SpecularRim)

                Text(
                    text = localizedText(languageMode, "Weapon Mode", "গান মোড (Weapon Mode)"),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                OutlinedButton(
                    onClick = { weapon = WeaponClass.ALL_ROUND },
                    border = BorderStroke(1.dp, if (weapon == WeaponClass.ALL_ROUND) EmeraldSafe else SpecularRim),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (weapon == WeaponClass.ALL_ROUND) EmeraldSafe.copy(alpha = 0.2f) else VoidBlack.copy(alpha = 0.4f),
                        contentColor = if (weapon == WeaponClass.ALL_ROUND) EmeraldSafe else TextSecondary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text(
                        localizedText(languageMode, "★ BR ALL-ROUND (1 Setup)", "★ BR অল-রাউন্ড (সব গান একসাথে)"),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WeaponClass.entries.filter { it != WeaponClass.ALL_ROUND }.forEach { w ->
                        val sel = weapon == w
                        OutlinedButton(
                            onClick = { weapon = w },
                            border = BorderStroke(1.dp, if (sel) ElectricCyan else SpecularRim),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (sel) ElectricCyan.copy(alpha = 0.2f) else VoidBlack.copy(alpha = 0.4f),
                                contentColor = if (sel) ElectricCyan else TextSecondary
                            ),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text(w.shortCode, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Text(
                    text = localizedText(languageMode, "Headshot Feel (Aim Fixer)", "হেডশট ফিল (গুলি কোথায় যায়?)"),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HeadshotFeel.entries.forEach { f ->
                        val sel = feel == f
                        val label = when {
                            languageMode == LanguageMode.ENGLISH -> f.labelEn
                            f == HeadshotFeel.STEADY -> "স্থির\nSTEADY"
                            f == HeadshotFeel.PRO -> "প্রো\nPRO"
                            else -> "দ্রুত\nSNAP"
                        }
                        OutlinedButton(
                            onClick = { feel = f },
                            border = BorderStroke(1.dp, if (sel) EmeraldSafe else SpecularRim),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (sel) EmeraldSafe.copy(alpha = 0.2f) else VoidBlack.copy(alpha = 0.4f),
                                contentColor = if (sel) EmeraldSafe else TextSecondary
                            ),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 9.5.sp,
                                lineHeight = 11.5.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Text(
                    text = localizedText(languageMode, "Shizuku DPI Boost: +$dpiPct%", "Shizuku DPI বুস্ট: +$dpiPct%"),
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberWarm
                )
                Slider(
                    value = dpiPct.toFloat(),
                    onValueChange = { dpiPct = it.roundToInt().coerceIn(0, 20) },
                    valueRange = 0f..20f,
                    colors = SliderDefaults.colors(thumbColor = AmberWarm, activeTrackColor = AmberWarm)
                )

                Text(
                    text = localizedText(languageMode, "Fire Button Size: $firePct%", "ফায়ার বাটন সাইজ: $firePct%"),
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
                Slider(
                    value = firePct.toFloat(),
                    onValueChange = { firePct = it.roundToInt().coerceIn(35, 65) },
                    valueRange = 35f..65f,
                    colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricCyan)
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(1500) },
                    label = {
                        Text(
                            localizedText(
                                languageMode,
                                "Setup Message for User (${note.length}/1500)",
                                "ইউজারের জন্য পূর্ণাঙ্গ বাংলা নির্দেশনা (${note.length}/1500)"
                            )
                        )
                    },
                    minLines = 4,
                    maxLines = 9,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = SpecularRim,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, SpecularRim),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(localizedText(languageMode, "Cancel", "বাতিল"), color = TextSecondary)
                    }
                    Button(
                        onClick = { onSend(weapon, feel, dpiPct, firePct, note) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSafe, contentColor = VoidBlack),
                        modifier = Modifier
                            .weight(1.2f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(localizedText(languageMode, "Send Preset", "পাঠিয়ে দিন"), fontWeight = FontWeight.Bold)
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

