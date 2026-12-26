package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.GameDetector
import com.example.model.DetectedGame
import com.example.model.LanguageMode
import com.example.ui.components.HudPanel
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.localizedText
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.HudBorder
import com.example.ui.theme.HudCardElevated
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun GamesScreen(
    languageMode: LanguageMode,
    games: List<DetectedGame>,
    isScanning: Boolean,
    onRescan: () -> Unit,
    onLaunchGame: (DetectedGame) -> Boolean,
    onOpenDeveloper: () -> Unit = {},
    contentPadding: PaddingValues
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        ScreenTopBar(
            title = localizedText(languageMode, "Game Library", "গেম লাইব্রেরি"),
            subtitle = localizedText(
                languageMode,
                "Auto-Detected • Free Fire Default Priority",
                "অটো-শনাক্তকরণ • ফ্রি ফায়ার ডিফল্ট প্রায়োরিটি"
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
                                modifier = Modifier.testTag("empty_scan_games_button")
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
}

@Composable
private fun GameLibraryCard(
    game: DetectedGame,
    languageMode: LanguageMode,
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

    HudPanel(
        borderColor = if (game.isPriority) ElectricCyan else HudBorder,
        accentGlow = if (game.isPriority) ElectricCyan else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(HudCardElevated),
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
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(
                        text = if (game.isPriority) "FREE FIRE PROFILE" else game.categoryLabel.uppercase(),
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
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onLaunch,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricCyan,
                    contentColor = VoidBlack
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier.testTag("launch_game_${game.packageName}")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(
                    text = localizedText(languageMode, "PLAY", "খেলুন"),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
