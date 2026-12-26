package com.example.engine

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import com.example.data.local.DetectedGameEntity
import com.example.model.DetectedGame
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object GameDetector {

    private data class KnownGameSpec(
        val packageName: String,
        val fallbackName: String,
        val isPriority: Boolean = false
    )

    private val knownGames = listOf(
        KnownGameSpec("com.dts.freefireth", "Free Fire", isPriority = true),
        KnownGameSpec("com.dts.freefiremax", "Free Fire MAX", isPriority = true),
        KnownGameSpec("com.tencent.ig", "PUBG Mobile"),
        KnownGameSpec("com.pubg.imobile", "BGMI"),
        KnownGameSpec("com.pubg.krmobile", "PUBG Mobile KR"),
        KnownGameSpec("com.activision.callofduty.shooter", "Call of Duty: Mobile"),
        KnownGameSpec("com.garena.game.codm", "COD Mobile (Garena)"),
        KnownGameSpec("com.mobile.legends", "Mobile Legends: Bang Bang"),
        KnownGameSpec("com.miHoYo.GenshinImpact", "Genshin Impact"),
        KnownGameSpec("com.HoYoverse.hkrpgoversea", "Honkai: Star Rail"),
        KnownGameSpec("com.supercell.clashroyale", "Clash Royale"),
        KnownGameSpec("com.supercell.brawlstars", "Brawl Stars"),
        KnownGameSpec("com.supercell.clashofclans", "Clash of Clans"),
        KnownGameSpec("com.gameloft.android.ANMP.GloftA9HM", "Asphalt Legends"),
        KnownGameSpec("jp.konami.pesam", "eFootball"),
        KnownGameSpec("com.ea.gp.fifamobile", "EA SPORTS FC Mobile"),
        KnownGameSpec("com.roblox.client", "Roblox"),
        KnownGameSpec("com.mojang.minecraftpe", "Minecraft"),
        KnownGameSpec("com.levelinfinite.sgameGlobal", "Honor of Kings"),
        KnownGameSpec("com.netease.newspike", "Blood Strike")
    )

    private val knownMap = knownGames.associateBy { it.packageName }

    fun getKnownGamePackages(): Set<String> = knownMap.keys

    suspend fun scanInstalledGames(
        context: Context,
        existingRecords: List<DetectedGameEntity>
    ): List<DetectedGame> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val existingMap = existingRecords.associateBy { it.packageName }
        val found = LinkedHashMap<String, DetectedGame>()

        // 1. Check launchable apps visible via <queries>
        val mainIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveList = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, 0)
        }

        for (info in resolveList) {
            val appInfo = info.activityInfo?.applicationInfo ?: continue
            val pkg = appInfo.packageName
            if (pkg == context.packageName) continue

            val knownSpec = knownMap[pkg]
            val isCategoryGame = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                appInfo.category == ApplicationInfo.CATEGORY_GAME
            } else {
                @Suppress("DEPRECATION")
                (appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0
            }

            if (knownSpec != null || isCategoryGame) {
                val appLabel = runCatching { pm.getApplicationLabel(appInfo).toString() }
                    .getOrElse { knownSpec?.fallbackName ?: pkg }
                val versionName = runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0)).versionName
                    } else {
                        @Suppress("DEPRECATION")
                        pm.getPackageInfo(pkg, 0).versionName
                    }
                }.getOrNull().orEmpty()
                val prev = existingMap[pkg]
                found[pkg] = DetectedGame(
                    packageName = pkg,
                    appName = appLabel,
                    isPriority = knownSpec?.isPriority == true,
                    categoryLabel = if (knownSpec?.isPriority == true) "Priority Esports" else if (knownSpec != null) "Supported Game" else "Detected Game",
                    isKnownEsports = knownSpec != null,
                    versionName = versionName,
                    launchCount = prev?.launchCount ?: 0,
                    lastLaunchedMs = prev?.lastLaunchedMs ?: 0L
                )
            }
        }

        // 2. Directly verify explicitly listed popular game packages
        for (spec in knownGames) {
            if (found.containsKey(spec.packageName)) continue
            val pkgInfo = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(spec.packageName, PackageManager.PackageInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(spec.packageName, 0)
                }
            }.getOrNull() ?: continue
            val label = pkgInfo.applicationInfo?.let {
                runCatching { pm.getApplicationLabel(it).toString() }.getOrNull()
            } ?: spec.fallbackName
            val prev = existingMap[spec.packageName]
            found[spec.packageName] = DetectedGame(
                packageName = spec.packageName,
                appName = label,
                isPriority = spec.isPriority,
                categoryLabel = if (spec.isPriority) "Priority Esports" else "Supported Game",
                isKnownEsports = true,
                versionName = pkgInfo.versionName.orEmpty(),
                launchCount = prev?.launchCount ?: 0,
                lastLaunchedMs = prev?.lastLaunchedMs ?: 0L
            )
        }

        found.values.sortedWith(
            compareByDescending<DetectedGame> { it.isPriority }
                .thenByDescending { it.isKnownEsports }
                .thenBy { it.appName.lowercase() }
        )
    }

    fun loadAppIcon(context: Context, packageName: String): Drawable? {
        return runCatching { context.packageManager.getApplicationIcon(packageName) }.getOrNull()
    }

    fun launchGame(context: Context, packageName: String): Boolean {
        return runCatching {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun detectForegroundGamePackage(
        context: Context,
        trackedGamePackages: Set<String>
    ): String? {
        if (!PermissionHelper.hasUsageStatsAccess(context)) return null
        return try {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val now = System.currentTimeMillis()
            val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, now - 15_000L, now)
                ?.filter { it.lastTimeUsed > 0L }
                ?.maxByOrNull { it.lastTimeUsed }
            val topPkg = stats?.packageName ?: return null
            if (trackedGamePackages.contains(topPkg) || knownMap.containsKey(topPkg)) {
                topPkg
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }
}
