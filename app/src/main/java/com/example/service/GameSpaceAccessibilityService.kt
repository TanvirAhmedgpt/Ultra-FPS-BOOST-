package com.example.service

import android.accessibilityservice.AccessibilityService
import android.content.pm.ApplicationInfo
import android.os.Build
import android.view.accessibility.AccessibilityEvent
import com.example.UltraFpsApp
import com.example.engine.GameDetector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Lightweight, privacy-safe Accessibility window watcher.
 * Reads ONLY `TYPE_WINDOW_STATE_CHANGED` package names (`canRetrieveWindowContent = false`)
 * so opening Free Fire or any installed game directly from the phone home screen
 * launches ULTRA FPS Game Space HUD & auto-applies Sensi within ~0.1s — even after
 * swiping ULTRA FPS from Recents or rebooting the device.
 */
class GameSpaceAccessibilityService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var cachedGamePackages: Set<String> = GameDetector.getKnownGamePackages()
    private var lastReportedGamePkg: String? = null
    private var pendingExitJob: Job? = null

    private val ignoredTransientPackages = setOf(
        "com.android.systemui",
        "android",
        "com.google.android.gms",
        "com.google.android.gsf",
        "com.android.vending",
        "com.google.android.play.games",
        "com.miui.securitycenter",
        "com.samsung.android.game.gametools",
        "com.coloros.gamespace",
        "com.oplus.games",
        "com.google.android.inputmethod.latin",
        "com.samsung.android.honeyboard",
        "com.swiftkey.languageprovider",
        "com.touchtype.swiftkey"
    )

    override fun onServiceConnected() {
        super.onServiceConnected()
        refreshTrackedGamesCache()
    }

    private fun refreshTrackedGamesCache() {
        scope.launch {
            val container = (application as? UltraFpsApp)?.container ?: return@launch
            val dbGames = runCatching { container.database.dao().getAllGamesOnce() }.getOrDefault(emptyList())
            val scanned = GameDetector.scanInstalledGames(this@GameSpaceAccessibilityService, dbGames)
            cachedGamePackages = (GameDetector.getKnownGamePackages() + scanned.map { it.packageName }).toSet()
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString()?.takeIf { it.isNotBlank() } ?: return

        // Ignore transient notifications/keyboards/Play Games popups/own overlay
        if (pkg == packageName || ignoredTransientPackages.contains(pkg) || isLikelySubDialogPackage(pkg)) return

        if (isTrackedGame(pkg)) {
            pendingExitJob?.cancel()
            pendingExitJob = null
            if (lastReportedGamePkg != pkg) {
                lastReportedGamePkg = pkg
                FloatingAssistantService.onInstantGameWindowDetected(this, pkg)
            }
        } else if (lastReportedGamePkg != null) {
            // Wait ~4.5s before triggering game exit so brief overlays/calls don't reset DPI mid-match
            if (pendingExitJob?.isActive != true) {
                pendingExitJob = scope.launch {
                    delay(4_500L)
                    lastReportedGamePkg = null
                    FloatingAssistantService.onInstantGameWindowExited(this@GameSpaceAccessibilityService)
                }
            }
        }
    }

    private fun isTrackedGame(pkg: String): Boolean {
        if (cachedGamePackages.contains(pkg) || GameDetector.isFreeFirePackage(pkg)) return true
        return runCatching {
            val ai = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getApplicationInfo(pkg, android.content.pm.PackageManager.ApplicationInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getApplicationInfo(pkg, 0)
            }
            val isGame = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ai.category == ApplicationInfo.CATEGORY_GAME
            } else {
                @Suppress("DEPRECATION")
                (ai.flags and ApplicationInfo.FLAG_IS_GAME) != 0
            }
            if (isGame) {
                cachedGamePackages = cachedGamePackages + pkg
            }
            isGame
        }.getOrDefault(false)
    }

    private fun isLikelySubDialogPackage(pkg: String): Boolean {
        return pkg.contains("permissioncontroller", ignoreCase = true) ||
            pkg.contains("packageinstaller", ignoreCase = true) ||
            pkg.contains("inputmethod", ignoreCase = true) ||
            pkg.contains("incallui", ignoreCase = true)
    }

    override fun onInterrupt() {
        // No continuous streams held
    }

    override fun onDestroy() {
        pendingExitJob?.cancel()
        scope.cancel()
        super.onDestroy()
    }
}
