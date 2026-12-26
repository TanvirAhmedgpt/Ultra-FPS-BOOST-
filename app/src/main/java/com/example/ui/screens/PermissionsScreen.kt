package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.LanguageMode
import com.example.model.PermissionItem
import com.example.model.PermissionKey
import com.example.ui.components.HudPanel
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.localizedText
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun PermissionsScreen(
    languageMode: LanguageMode,
    permissions: List<PermissionItem>,
    onRefresh: () -> Unit,
    onOpenSettings: (PermissionKey) -> Unit,
    onOpenGuide: () -> Unit = {},
    onContinueToDashboard: () -> Unit,
    onBack: (() -> Unit)?,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Automatically re-check permission status whenever user returns from Android Settings!
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onRefresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onRefresh()
    }

    val requiredItems = permissions.filter { it.isRequired }
    val grantedRequired = requiredItems.count { it.isGranted }
    val progress = if (requiredItems.isEmpty()) 1f else grantedRequired.toFloat() / requiredItems.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        ScreenTopBar(
            title = localizedText(languageMode, "Permission Assistant", "পারমিশন অ্যাসিস্ট্যান্ট"),
            subtitle = localizedText(
                languageMode,
                "Transparent Setup • Auto-Detects on Return",
                "স্বচ্ছ সেটআপ • ফিরে এলেই অটো চেক হয়"
            ),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HudPanel(
                    borderColor = if (grantedRequired == requiredItems.size) EmeraldSafe else ElectricCyan,
                    accentGlow = if (grantedRequired == requiredItems.size) EmeraldSafe else ElectricCyan
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = if (grantedRequired == requiredItems.size) EmeraldSafe else ElectricCyan,
                            modifier = Modifier.size(32.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "Required Setup: $grantedRequired / ${requiredItems.size}",
                                    "প্রয়োজনীয় অনুমতি: $grantedRequired / ${requiredItems.size}"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "ULTRA FPS never bypasses Android dialogs or grants permissions secretly.",
                                    "কোনো অনুমতি গোপনে নেওয়া হয় না — সবকিছু Android Settings দিয়ে নিরাপদে চালু হয়।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        color = if (grantedRequired == requiredItems.size) EmeraldSafe else ElectricCyan,
                        trackColor = HudBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                    )
                }
            }

            items(permissions, key = { it.key.name }) { item ->
                val accent = when {
                    item.isGranted -> EmeraldSafe
                    item.isRequired -> AmberWarm
                    else -> HudBorder
                }
                HudPanel(borderColor = accent) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (item.isGranted) Icons.Rounded.CheckCircle else Icons.Rounded.LockOpen,
                            contentDescription = item.titleEn,
                            tint = if (item.isGranted) EmeraldSafe else if (item.isRequired) AmberWarm else ElectricCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = localizedText(languageMode, item.titleEn, item.titleBn),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusPill(
                                    text = when {
                                        item.isGranted -> "GRANTED"
                                        item.isRequired -> "REQUIRED"
                                        else -> "OPTIONAL"
                                    },
                                    color = if (item.isGranted) EmeraldSafe else if (item.isRequired) AmberWarm else TextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = localizedText(languageMode, item.descEn, item.descBn),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            if (!item.isGranted && item.isSupportedOnDevice) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        if (item.key == PermissionKey.NOTIFICATIONS &&
                                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                                        ) {
                                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            onOpenSettings(item.key)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (item.isRequired) ElectricCyan else HudBorder,
                                        contentColor = if (item.isRequired) VoidBlack else TextPrimary
                                    ),
                                    modifier = Modifier.testTag("grant_perm_${item.key.name.lowercase()}")
                                ) {
                                    Text(
                                        text = localizedText(languageMode, "ENABLE", "চালু করুন"),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                androidx.compose.material3.OutlinedButton(
                    onClick = onOpenGuide,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = localizedText(
                            languageMode,
                            "OPEN ANIMATED SETUP GUIDE (SHIZUKU + GAME SPACE)",
                            "ছবি-সহ অ্যানিমেটেড ইউজার গাইড দেখুন (সিজুকা + গেম স্পেস)"
                        ),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                Button(
                    onClick = onContinueToDashboard,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (grantedRequired == requiredItems.size) EmeraldSafe else ElectricCyan,
                        contentColor = VoidBlack
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("permissions_continue_button")
                ) {
                    Text(
                        text = localizedText(
                            languageMode,
                            if (grantedRequired == requiredItems.size) "ALL READY — OPEN DASHBOARD" else "CONTINUE TO DASHBOARD",
                            if (grantedRequired == requiredItems.size) "সব প্রস্তুত — ড্যাশবোর্ডে যান" else "ড্যাশবোর্ডে এগিয়ে যান"
                        ),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
