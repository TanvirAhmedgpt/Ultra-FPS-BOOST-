package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.LanguageMode
import com.example.model.PermissionItem
import com.example.model.PermissionKey
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.HudCard
import com.example.ui.theme.HudCardElevated
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

/**
 * Automatic 1-tap launch permission wizard so users never have to dig into deep submenus
 * for Overlay, Usage Access, Notifications, or Battery Unrestricted.
 */
@Composable
fun AutoPermissionWizardDialog(
    languageMode: LanguageMode,
    permissions: List<PermissionItem>,
    onOpenPermission: (PermissionKey) -> Unit,
    onRefreshPermissions: () -> Unit,
    onOpenGuide: () -> Unit,
    onDismiss: () -> Unit
) {
    var requestedNotificationOnce by rememberSaveable { mutableStateOf(false) }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onRefreshPermissions()
    }

    val coreKeys = listOf(
        PermissionKey.NOTIFICATIONS,
        PermissionKey.OVERLAY,
        PermissionKey.USAGE_ACCESS,
        PermissionKey.BATTERY_OPTIMIZATION
    )
    val wizardItems = coreKeys.mapNotNull { key ->
        permissions.firstOrNull { it.key == key && it.isSupportedOnDevice }
    }
    val nextMissing = wizardItems.firstOrNull { !it.isGranted }

    LaunchedEffect(Unit) {
        if (!requestedNotificationOnce && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val notifItem = wizardItems.firstOrNull { it.key == PermissionKey.NOTIFICATIONS }
            if (notifItem != null && !notifItem.isGranted) {
                requestedNotificationOnce = true
                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = HudCard,
            border = BorderStroke(1.5.dp, ElectricCyan.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ElectricCyan.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = "Auto Permissions",
                            tint = ElectricCyan
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = localizedText(
                                languageMode,
                                "QUICK AUTO SETUP",
                                "অটো পারমিশন সেটআপ"
                            ),
                            fontFamily = OrbitronFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = ElectricCyan
                        )
                        Text(
                            text = localizedText(
                                languageMode,
                                "Grant once so Auto Game Bar & Update Alerts work automatically",
                                "একবার অনুমতি দিন, গেমে ঢুকলেই বার ও অটো আপডেট আসবে"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                wizardItems.forEach { item ->
                    val accent = if (item.isGranted) EmeraldSafe else AmberWarm
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = HudCardElevated.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, if (item.isGranted) EmeraldSafe.copy(alpha = 0.45f) else HudBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !item.isGranted) {
                                if (item.key == PermissionKey.NOTIFICATIONS && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onOpenPermission(item.key)
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (item.isGranted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = item.titleEn,
                                tint = accent,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = localizedText(languageMode, item.titleEn, item.titleBn),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (item.isGranted) {
                                        localizedText(languageMode, "Granted", "চালু আছে")
                                    } else {
                                        localizedText(languageMode, "Tap to allow", "অনুমতি দিতে ট্যাপ করুন")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                            }
                        }
                    }
                }

                if (nextMissing != null) {
                    Button(
                        onClick = {
                            if (nextMissing.key == PermissionKey.NOTIFICATIONS && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onOpenPermission(nextMissing.key)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = VoidBlack),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auto_permission_next_button")
                    ) {
                        Text(
                            text = localizedText(
                                languageMode,
                                "ALLOW NEXT: ${nextMissing.titleEn.uppercase()}",
                                "পরবর্তী অনুমতি দিন: ${nextMissing.titleBn}"
                            ),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5f.sp
                        )
                    }
                } else {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSafe, contentColor = VoidBlack),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = localizedText(languageMode, "ALL READY! CONTINUE", "সব প্রস্তুত! শুরু করুন"),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenGuide()
                        },
                        border = BorderStroke(1.dp, PlasmaPurple.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PlasmaPurple),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = localizedText(languageMode, "Visual Guide", "ছবি-সহ গাইড"),
                            fontSize = 11.sp
                        )
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("auto_permission_skip_button")
                    ) {
                        Text(
                            text = localizedText(languageMode, "Later", "পরে দেবো"),
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
