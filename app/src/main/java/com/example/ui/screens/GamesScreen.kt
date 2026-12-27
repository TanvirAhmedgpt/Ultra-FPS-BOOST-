package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.engine.GameDetector
import com.example.model.DetectedGame
import com.example.model.GameAutoProfile
import com.example.model.HeadshotFeel
import com.example.model.LanguageMode
import com.example.model.SensiPreset
import com.example.model.WeaponClass
import com.example.ui.components.HudPanel
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.localizedText
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.HudCardElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.SpecularRim
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun GamesScreen(
    languageMode: LanguageMode,
    games: List<DetectedGame>,
    isScanning: Boolean,
    gameProfiles: Map<String, GameAutoProfile> = emptyMap(),
    maxRefreshHz: Float = 60f,
    onRescan: () -> Unit,
    onLaunchGame: (DetectedGame) -> Boolean,
    onSaveGameProfile: (GameAutoProfile) -> Unit = {},
    onDeleteGameProfile: (String) -> Unit = {},
    onOpenDeveloper: () -> Unit = {},
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    var editingGame by remember { mutableStateOf<DetectedGame?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        ScreenTopBar(
            title = localizedText(languageMode, "Game Library", "গেম লাইব্রেরি"),
            subtitle = localizedText(
                languageMode,
                "Per-Game Auto Profiles • Smart Launch",
                "প্রতি গেমের আলাদা প্রোফাইল • অটো বুস্ট"
            ),
            trailing = {
                IconButton(
                    onClick = onRescan,
                    enabled = !isScanning,
                    modifier = Modifier.testTag("rescan_games_button")
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(
                            color = ElectricCyan,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Rescan installed games",
                            tint = ElectricCyan
                        )
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (games.isNotEmpty()) {
                val activeProfileCount = games.count { gameProfiles[it.packageName]?.enabled == true }
                item {
                    HudPanel(
                        borderColor = if (activeProfileCount > 0) EmeraldSafe.copy(alpha = 0.5f) else SpecularRim,
                        accentGlow = if (activeProfileCount > 0) EmeraldSafe else ElectricCyan
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ElectricCyan.copy(alpha = 0.14f))
                                    .border(1.dp, ElectricCyan.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = localizedText(
                                        languageMode,
                                        "Auto Game Profiles",
                                        "অটো গেম প্রোফাইল"
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = localizedText(
                                        languageMode,
                                        "Tap Profile to set unique weapon, feel, Hz lock & 0.5x animations per game.",
                                        "প্রতিটি গেমের জন্য আলাদা অস্ত্র, ফিল, Hz লক ও 0.5x অ্যানিমেশন সেট করুন।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            StatusPill(
                                text = "$activeProfileCount/${games.size}",
                                color = if (activeProfileCount > 0) EmeraldSafe else ElectricCyan
                            )
                        }
                    }
                }
            }

            if (games.isEmpty()) {
                item {
                    HudPanel(borderColor = HudBorder, accentGlow = PlasmaPurple) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SportsEsports,
                                contentDescription = "No games detected",
                                tint = ElectricCyan,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "No Compatible Games Found",
                                    "কোনো সমর্থিত গেম পাওয়া যায়নি"
                                ),
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = localizedText(
                                    languageMode,
                                    "ULTRA FPS automatically detects Free Fire, Free Fire MAX, PUBG Mobile, COD Mobile, Mobile Legends, and Android CATEGORY_GAME apps. Install a game and tap refresh.",
                                    "ফ্রি ফায়ার, PUBG, COD Mobile, Mobile Legends এবং অন্যান্য গেম ইনস্টল করলেই অটোমেটিক যুক্ত হবে।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onRescan,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricCyan,
                                    contentColor = VoidBlack
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("empty_scan_games_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(localizedText(languageMode, "Scan Device Again", "আবার স্ক্যান করুন"))
                            }
                        }
                    }
                }
            } else {
                items(games, key = { it.packageName }) { game ->
                    GameLibraryCard(
                        game = game,
                        languageMode = languageMode,
                        profile = gameProfiles[game.packageName],
                        maxRefreshHz = maxRefreshHz,
                        onOpenProfile = { editingGame = game },
                        onLaunch = {
                            val ok = onLaunchGame(game)
                            if (!ok) {
                                Toast.makeText(
                                    context,
                                    "Unable to launch ${game.appName}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )
                }
            }

            item {
                HudPanel(borderColor = HudBorder) {
                    Text(
                        text = localizedText(
                            languageMode,
                            "Supported Priority Catalog",
                            "সমর্থিত জনপ্রিয় গেম তালিকা"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = ElectricCyan
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Free Fire (Priority) • Free Fire MAX • PUBG Mobile / BGMI • Call of Duty: Mobile • Mobile Legends • Genshin Impact • Blood Strike • Honor of Kings • eFootball • Asphalt Legends • Clash Royale • Brawl Stars • Roblox • Minecraft + all Android CATEGORY_GAME apps.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            item {
                com.example.ui.components.DeveloperCompactTouchStrip(
                    languageMode = languageMode,
                    sourceTag = "Game Library",
                    onOpenProfile = onOpenDeveloper
                )
            }
        }
    }

    val currentGame = editingGame
    if (currentGame != null) {
        val existing = gameProfiles[currentGame.packageName]
        GameProfileEditorDialog(
            game = currentGame,
            languageMode = languageMode,
            existingProfile = existing,
            maxRefreshHz = maxRefreshHz,
            onDismiss = { editingGame = null },
            onSave = { updated ->
                onSaveGameProfile(updated)
                editingGame = null
                Toast.makeText(
                    context,
                    localizedText(
                        languageMode,
                        "Auto profile saved for ${currentGame.appName}",
                        "${currentGame.appName}-এর প্রোফাইল সেভ হয়েছে"
                    ),
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDelete = {
                onDeleteGameProfile(currentGame.packageName)
                editingGame = null
                Toast.makeText(
                    context,
                    localizedText(
                        languageMode,
                        "Reset ${currentGame.appName} to default",
                        "${currentGame.appName} ডিফল্টে ফিরে এসেছে"
                    ),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }
}

@Composable
private fun GameLibraryCard(
    game: DetectedGame,
    languageMode: LanguageMode,
    profile: GameAutoProfile?,
    maxRefreshHz: Float,
    onOpenProfile: () -> Unit,
    onLaunch: () -> Unit
) {
    val context = LocalContext.current
    val iconBitmap = remember(game.packageName) {
        runCatching {
            val drawable = GameDetector.loadAppIcon(context, game.packageName) ?: return@runCatching null
            val bmp = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bmp.asImageBitmap()
        }.getOrNull()
    }

    val hasActiveProfile = profile?.enabled == true
    val cardBorder = when {
        hasActiveProfile -> EmeraldSafe.copy(alpha = 0.72f)
        game.isPriority -> ElectricCyan.copy(alpha = 0.72f)
        else -> HudBorder
    }

    HudPanel(
        borderColor = cardBorder,
        accentGlow = when {
            hasActiveProfile -> EmeraldSafe
            game.isPriority -> ElectricCyan
            else -> null
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(HudCardElevated)
                        .border(1.dp, SpecularRim, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (iconBitmap != null) {
                        Image(
                            bitmap = iconBitmap,
                            contentDescription = game.appName,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = game.appName,
                            tint = ElectricCyan,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = game.appName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (game.isPriority) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Priority Game",
                                tint = ElectricCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = game.packageName,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = if (game.isPriority) "PRIORITY" else game.categoryLabel.uppercase(),
                            color = if (game.isPriority) ElectricCyan else PlasmaPurple
                        )
                        if (game.launchCount > 0) {
                            StatusPill(
                                text = "${game.launchCount}x",
                                color = EmeraldSafe
                            )
                        }
                    }
                }
            }

            if (hasActiveProfile) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldSafe.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = EmeraldSafe,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "AUTO: ${profile.badgeSummary(maxRefreshHz)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSafe,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenProfile,
                    border = BorderStroke(
                        1.dp,
                        if (hasActiveProfile) EmeraldSafe.copy(alpha = 0.7f) else SpecularRim
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (hasActiveProfile) EmeraldSafe else TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("profile_game_${game.packageName}")
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = localizedText(
                            languageMode,
                            if (hasActiveProfile) "EDIT PROFILE" else "AUTO PROFILE",
                            if (hasActiveProfile) "প্রোফাইল এডিট" else "প্রোফাইল"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onLaunch,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = VoidBlack
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .heightIn(min = 48.dp)
                        .testTag("launch_game_${game.packageName}")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = localizedText(languageMode, "PLAY", "খেলুন"),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun GameProfileEditorDialog(
    game: DetectedGame,
    languageMode: LanguageMode,
    existingProfile: GameAutoProfile?,
    maxRefreshHz: Float,
    onDismiss: () -> Unit,
    onSave: (GameAutoProfile) -> Unit,
    onDelete: () -> Unit
) {
    val highHzSupported = maxRefreshHz >= 89f
    var enabled by remember { mutableStateOf(existingProfile?.enabled ?: true) }
    var weapon by remember { mutableStateOf(existingProfile?.weaponClass ?: WeaponClass.ALL_ROUND) }
    var feel by remember { mutableStateOf(existingProfile?.headshotFeel ?: HeadshotFeel.PRO) }
    var preset by remember { mutableStateOf(existingProfile?.sensiPreset ?: SensiPreset.FAST_DRAG) }
    var boostPct by remember { mutableIntStateOf(existingProfile?.customBoostPct ?: SensiPreset.FAST_DRAG.defaultBoostPct) }
    var crosshair by remember { mutableStateOf(existingProfile?.crosshairEnabled ?: true) }
    var lockHz by remember { mutableStateOf(existingProfile?.lockMaxHz ?: highHzSupported) }
    var reduceAnim by remember { mutableStateOf(existingProfile?.reduceAnimations ?: true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(22.dp),
            color = ObsidianSurface,
            border = BorderStroke(1.dp, SpecularRim)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = localizedText(
                                languageMode,
                                "Game Auto Profile",
                                "গেম অটো প্রোফাইল"
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            color = ElectricCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = game.appName,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = { enabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = VoidBlack,
                            checkedTrackColor = EmeraldSafe
                        ),
                        modifier = Modifier.testTag("game_profile_enable_switch")
                    )
                }

                HorizontalDivider(color = SpecularRim)

                // Weapon class
                Text(
                    text = localizedText(languageMode, "Weapon Class", "অস্ত্রের ধরন (Weapon Mode)"),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                ProfileSelectChip(
                    label = localizedText(languageMode, "★ BR ALL-ROUND (1 Setup for All)", "★ BR অল-রাউন্ড (সব গান একসাথে)"),
                    selected = weapon == WeaponClass.ALL_ROUND,
                    accent = EmeraldSafe,
                    onClick = { weapon = WeaponClass.ALL_ROUND },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WeaponClass.entries.filter { it != WeaponClass.ALL_ROUND }.forEach { w ->
                        val chipLabel = localizedText(
                            languageMode,
                            w.shortCode,
                            when (w) {
                                WeaponClass.ONE_TAP -> "১-ট্যাপ"
                                WeaponClass.SMG_DRAG -> "SMG"
                                WeaponClass.AR_PRECISION -> "AR"
                                WeaponClass.AWM_SNIPER -> "AWM"
                                WeaponClass.ALL_ROUND -> "সব গান"
                            }
                        )
                        ProfileSelectChip(
                            label = chipLabel,
                            selected = weapon == w,
                            accent = ElectricCyan,
                            onClick = { weapon = w },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Headshot Feel
                Text(
                    text = localizedText(languageMode, "Headshot Feel (Aim Fix)", "হেডশট ফিল (কোন সমস্যা ঠিক করবেন?)"),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HeadshotFeel.entries.forEach { f ->
                        val feelChipLabel = localizedText(
                            languageMode,
                            f.labelEn,
                            when (f) {
                                HeadshotFeel.STEADY -> "স্থির Steady"
                                HeadshotFeel.PRO -> "প্রো Pro"
                                HeadshotFeel.SNAP -> "দ্রুত Snap"
                            }
                        )
                        ProfileSelectChip(
                            label = feelChipLabel,
                            selected = feel == f,
                            accent = EmeraldSafe,
                            onClick = { feel = f },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text(
                    text = localizedText(languageMode, feel.explainEn, feel.explainBn),
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldSafe.copy(alpha = 0.92f)
                )

                // Sensi preset
                Text(
                    text = localizedText(languageMode, "Shizuku DPI Preset", "সিজুকা DPI প্রিসেট"),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SensiPreset.entries.forEach { p ->
                        val presetChipLabel = localizedText(
                            languageMode,
                            p.shortCode,
                            when (p) {
                                SensiPreset.OFF -> "বন্ধ"
                                SensiPreset.BALANCED -> "স্মুথ"
                                SensiPreset.FAST_DRAG -> "ড্র্যাগ"
                                SensiPreset.ULTRA_SENSI -> "প্রো+"
                            }
                        )
                        ProfileSelectChip(
                            label = presetChipLabel,
                            selected = preset == p,
                            accent = PlasmaPurple,
                            onClick = {
                                preset = p
                                boostPct = p.defaultBoostPct
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (preset != SensiPreset.OFF) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = localizedText(languageMode, "DPI Boost Strength", "DPI বুস্ট মাত্রা"),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = "+$boostPct%",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Slider(
                            value = boostPct.toFloat(),
                            onValueChange = { boostPct = it.toInt() },
                            valueRange = 0f..20f,
                            colors = SliderDefaults.colors(
                                thumbColor = ElectricCyan,
                                activeTrackColor = ElectricCyan
                            )
                        )
                    }
                }

                HorizontalDivider(color = SpecularRim)

                ProfileToggleRow(
                    title = localizedText(languageMode, "Crosshair Overlay", "ক্রসহেয়ার ওভারলে"),
                    subtitle = localizedText(
                        languageMode,
                        "Auto-show reticle for this game",
                        "এই গেম চালু হলে রেটিকল দেখাবে"
                    ),
                    checked = crosshair,
                    onCheckedChange = { crosshair = it }
                )

                ProfileToggleRow(
                    title = localizedText(
                        languageMode,
                        if (highHzSupported) "Lock ${maxRefreshHz.toInt()}Hz (Shizuku)" else "Max Refresh Lock (60Hz screen)",
                        if (highHzSupported) "${maxRefreshHz.toInt()}Hz লক (সিজুকা)" else "ম্যাক্স Hz লক (60Hz স্ক্রিন)"
                    ),
                    subtitle = localizedText(
                        languageMode,
                        if (highHzSupported) "Prevents auto-drop to 60Hz mid-match" else "Hardware capped at 60Hz",
                        if (highHzSupported) "ম্যাচ চলাকালীন ৬০Hz ড্রপ বন্ধ রাখে" else "ডিভাইসটি সর্বোচ্চ ৬০Hz"
                    ),
                    checked = lockHz && highHzSupported,
                    enabled = highHzSupported,
                    accent = AmberWarm,
                    onCheckedChange = { lockHz = it }
                )

                ProfileToggleRow(
                    title = localizedText(languageMode, "0.5x Snappy Animations", "0.5x দ্রুত অ্যানিমেশন"),
                    subtitle = localizedText(
                        languageMode,
                        "Faster transitions via Shizuku (restores on exit)",
                        "সিজুকায় দ্রুত রেসপন্স (গেম শেষে আগের মতো)"
                    ),
                    checked = reduceAnim,
                    accent = EmeraldSafe,
                    onCheckedChange = { reduceAnim = it }
                )

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (existingProfile != null) {
                        TextButton(
                            onClick = onDelete,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("game_profile_delete_button")
                        ) {
                            Text(
                                text = localizedText(languageMode, "Reset", "রিসেট"),
                                color = AmberWarm
                            )
                        }
                    } else {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = localizedText(languageMode, "Cancel", "বাতিল"),
                                color = TextSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = {
                            onSave(
                                GameAutoProfile(
                                    packageName = game.packageName,
                                    enabled = enabled,
                                    weaponClass = weapon,
                                    headshotFeel = feel,
                                    sensiPreset = preset,
                                    customBoostPct = boostPct.coerceIn(0, 20),
                                    crosshairEnabled = crosshair,
                                    lockMaxHz = lockHz && highHzSupported,
                                    reduceAnimations = reduceAnim
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = VoidBlack
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("game_profile_save_button")
                    ) {
                        Text(
                            text = localizedText(languageMode, "Save Profile", "সেভ করুন"),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileSelectChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else HudCardElevated)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent else SpecularRim,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) accent else TextSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun ProfileToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    accent: Color = ElectricCyan,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (enabled) TextPrimary else TextSecondary,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = VoidBlack,
                checkedTrackColor = accent
            )
        )
    }
}
