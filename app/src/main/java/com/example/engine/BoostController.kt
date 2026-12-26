package com.example.engine

import android.content.Context
import android.os.Build
import android.os.PerformanceHintManager
import android.os.Process
import com.example.model.BoostSessionState
import com.example.model.FloatingPanelMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Single source of truth for Boost ON/OFF lifecycle, active game/Free Fire profile,
 * and floating HUD panel visibility.
 *
 * CRITICAL GUARANTEE:
 * Closing (X), minimizing to bubble, or hiding the panel ONLY updates [BoostSessionState.panelMode]
 * and NEVER turns [BoostSessionState.isBoostActive] OFF.
 */
class BoostController(private val context: Context) {

    private val _state = MutableStateFlow(BoostSessionState())
    val state: StateFlow<BoostSessionState> = _state.asStateFlow()

    private val _isOverlayServiceActive = MutableStateFlow(false)
    val isOverlayServiceActive: StateFlow<Boolean> = _isOverlayServiceActive.asStateFlow()

    private var hintSession: PerformanceHintManager.Session? = null

    fun setOverlayServiceActive(active: Boolean) {
        _isOverlayServiceActive.value = active
    }

    /**
     * Enables real supported optimization features cleanly and idempotently.
     * Automatically selects the Free Fire compatibility profile when Free Fire / MAX is targeted.
     */
    fun turnBoostOn(
        targetGamePackage: String? = null,
        targetGameName: String? = null,
        requestMaxRefreshRate: Boolean = true,
        autoDetectFreeFire: Boolean = true,
        initialPanelMode: FloatingPanelMode? = null
    ): BoostSessionState {
        val isFreeFire = autoDetectFreeFire && GameDetector.isFreeFirePackage(targetGamePackage)
        val resolvedName = targetGameName ?: targetGamePackage?.let { GameDetector.getGameDisplayName(it) }
        val profileEn = when {
            isFreeFire -> "Free Fire Compatible Profile"
            resolvedName != null -> "$resolvedName Profile"
            else -> "Esports Safe Active"
        }
        val profileBn = when {
            isFreeFire -> "ফ্রি ফায়ার কম্প্যাটিবল প্রোফাইল"
            resolvedName != null -> "$resolvedName প্রোফাইল"
            else -> "ইস্পোর্টস সেফ সক্রিয়"
        }

        // Safe memory buffer release inside ULTRA FPS process only (never kills system processes)
        System.gc()

        // Request Android 12+ PerformanceHintSession for smoother frame pacing in our process
        val hintActive = startPerformanceHintSessionIfSupported()

        _state.update { current ->
            val nextMode = initialPanelMode ?: current.panelMode
            current.copy(
                isBoostActive = true,
                activeGamePackage = targetGamePackage ?: current.activeGamePackage,
                activeGameName = resolvedName ?: current.activeGameName,
                activeProfileName = profileEn,
                activeProfileNameBn = profileBn,
                isFreeFireProfileActive = isFreeFire,
                panelMode = nextMode,
                startedAtMs = if (current.isBoostActive && current.startedAtMs > 0L) {
                    current.startedAtMs
                } else {
                    System.currentTimeMillis()
                },
                requestedMaxRefreshRate = requestMaxRefreshRate,
                sustainedPerformanceRequested = true,
                performanceHintActive = hintActive,
                statusMessageEn = if (isFreeFire) {
                    "Boost ON • Free Fire profile active"
                } else {
                    "Boost ON • Safe optimizations running"
                },
                statusMessageBn = if (isFreeFire) {
                    "বুস্ট চালু • ফ্রি ফায়ার প্রোফাইল সক্রিয়"
                } else {
                    "বুস্ট চালু • নিরাপদ অপ্টিমাইজেশন চলছে"
                }
            )
        }
        return _state.value
    }

    /**
     * Turns Boost OFF and safely restores temporary settings (closes hint session,
     * clears refresh rate override request, resets active profile).
     */
    fun turnBoostOff(): BoostSessionState {
        closePerformanceHintSession()
        _state.update { current ->
            current.copy(
                isBoostActive = false,
                activeGamePackage = null,
                activeGameName = null,
                activeProfileName = "Standby",
                activeProfileNameBn = "স্ট্যান্ডবাই",
                isFreeFireProfileActive = false,
                startedAtMs = 0L,
                requestedMaxRefreshRate = false,
                sustainedPerformanceRequested = false,
                performanceHintActive = false,
                statusMessageEn = "Boost OFF • Temporary settings restored",
                statusMessageBn = "বুস্ট বন্ধ • সাময়িক সেটিংস স্বাভাবিক হয়েছে"
            )
        }
        return _state.value
    }

    /**
     * Updates the visible overlay mode (EXPANDED / MINIMIZED_BUBBLE / HIDDEN).
     * Intentionally NEVER modifies [BoostSessionState.isBoostActive].
     */
    fun setPanelMode(mode: FloatingPanelMode) {
        _state.update { current ->
            val noteEn = when {
                current.isBoostActive && mode == FloatingPanelMode.HIDDEN ->
                    "Panel hidden • Boost STILL running in background"
                current.isBoostActive && mode == FloatingPanelMode.MINIMIZED_BUBBLE ->
                    "Minimized to bubble • Boost ON"
                else -> current.statusMessageEn
            }
            val noteBn = when {
                current.isBoostActive && mode == FloatingPanelMode.HIDDEN ->
                    "প্যানেল লুকানো • বুস্ট ব্যাকগ্রাউন্ডে চালু আছে"
                current.isBoostActive && mode == FloatingPanelMode.MINIMIZED_BUBBLE ->
                    "বাবলে মিনিমাইজ • বুস্ট চালু"
                else -> current.statusMessageBn
            }
            current.copy(
                panelMode = mode,
                statusMessageEn = noteEn,
                statusMessageBn = noteBn
            )
        }
    }

    /**
     * Called when foreground game watcher detects a supported game (e.g., Free Fire).
     * Automatically activates the game's compatible optimization profile without stopping Boost.
     */
    fun onForegroundGameDetected(
        packageName: String?,
        autoDetectFreeFire: Boolean,
        requestMaxRefreshRate: Boolean
    ) {
        if (packageName == null) return
        val isFreeFire = autoDetectFreeFire && GameDetector.isFreeFirePackage(packageName)
        val gameName = GameDetector.getGameDisplayName(packageName)
        _state.update { current ->
            if (!current.isBoostActive && !isFreeFire) {
                return@update current
            }
            current.copy(
                activeGamePackage = packageName,
                activeGameName = gameName,
                isFreeFireProfileActive = isFreeFire,
                activeProfileName = if (isFreeFire) "Free Fire Compatible Profile" else "$gameName Profile",
                activeProfileNameBn = if (isFreeFire) "ফ্রি ফায়ার কম্প্যাটিবল প্রোফাইল" else "$gameName প্রোফাইল",
                isBoostActive = current.isBoostActive || isFreeFire,
                startedAtMs = if (current.startedAtMs > 0L) current.startedAtMs else System.currentTimeMillis(),
                requestedMaxRefreshRate = current.requestedMaxRefreshRate || (isFreeFire && requestMaxRefreshRate),
                statusMessageEn = if (isFreeFire) {
                    "Auto-detected $gameName • Compatible profile ON"
                } else {
                    "Active game: $gameName • Boost ON"
                },
                statusMessageBn = if (isFreeFire) {
                    "$gameName শনাক্ত হয়েছে • কম্প্যাটিবল প্রোফাইল চালু"
                } else {
                    "চলমান গেম: $gameName • বুস্ট চালু"
                }
            )
        }
    }

    fun updateStatusMessage(en: String, bn: String) {
        _state.update { it.copy(statusMessageEn = en, statusMessageBn = bn) }
    }

    private fun startPerformanceHintSessionIfSupported(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
        return try {
            closePerformanceHintSession()
            val phm = context.getSystemService(PerformanceHintManager::class.java) ?: return false
            val targetDurationNs = 8_333_333L // ~120 Hz pacing target hint
            hintSession = phm.createHintSession(intArrayOf(Process.myTid()), targetDurationNs)
            hintSession != null
        } catch (_: Exception) {
            false
        }
    }

    private fun closePerformanceHintSession() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching { hintSession?.close() }
        }
        hintSession = null
    }
}
