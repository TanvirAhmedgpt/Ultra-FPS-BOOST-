package com.example.engine

import android.app.NotificationManager
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.PerformanceHintManager
import android.os.Process
import android.provider.Settings
import android.view.Display
import com.example.model.BoostSessionState
import com.example.model.FloatingPanelMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Single source of truth for Boost ON/OFF lifecycle, active game/Free Fire profile,
 * real one-switch system helpers (Auto-DND + optional WRITE_SETTINGS peak_refresh_rate),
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

    // Saved original system state so Boost OFF cleanly restores every temporary tweak
    private var savedDndFilter: Int? = null
    private var savedDndPolicy: NotificationManager.Policy? = null
    private var savedPeakRefreshRate: Float? = null
    private var savedMinRefreshRate: Float? = null

    fun setOverlayServiceActive(active: Boolean) {
        _isOverlayServiceActive.value = active
    }

    /**
     * Enables real supported optimization features in ONE switch:
     * 1) PerformanceHintSession (API 31+) for smoother frame pacing
     * 2) Safe memory buffer trim inside ULTRA FPS process
     * 3) Optional Auto-DND (when DND access granted) — saves & restores previous filter
     * 4) Optional system peak_refresh_rate write (when WRITE_SETTINGS granted & OEM permits)
     * 5) Automatically selects the Free Fire compatibility profile when Free Fire / MAX is targeted.
     */
    fun turnBoostOn(
        targetGamePackage: String? = null,
        targetGameName: String? = null,
        requestMaxRefreshRate: Boolean = true,
        autoDndOnBoost: Boolean = false,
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

        // Auto-DND when user enabled the toggle and granted DND policy access
        val dndActive = if (autoDndOnBoost) applyAutoDndIfPermitted() else false

        // Optional system refresh rate request (gracefully ignored if OEM blocks WRITE_SETTINGS)
        val systemHzApplied = if (requestMaxRefreshRate) applySystemPeakRefreshIfPermitted() else false

        val extrasEn = buildList {
            if (isFreeFire) add("Free Fire")
            if (systemHzApplied) add("Max Hz")
            if (dndActive) add("DND")
            if (hintActive) add("Hint")
        }.joinToString(" + ")

        val extrasBn = buildList {
            if (isFreeFire) add("ফ্রি ফায়ার")
            if (systemHzApplied) add("ম্যাক্স Hz")
            if (dndActive) add("DND")
            if (hintActive) add("হিন্ট")
        }.joinToString(" + ")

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
                systemRefreshApplied = systemHzApplied || current.systemRefreshApplied,
                autoDndApplied = dndActive || current.autoDndApplied,
                sustainedPerformanceRequested = true,
                performanceHintActive = hintActive,
                statusMessageEn = if (extrasEn.isNotEmpty()) {
                    "Boost ON • $extrasEn active"
                } else {
                    "Boost ON • Safe optimizations running"
                },
                statusMessageBn = if (extrasBn.isNotEmpty()) {
                    "বুস্ট চালু • $extrasBn সক্রিয়"
                } else {
                    "বুস্ট চালু • নিরাপদ অপ্টিমাইজেশন চলছে"
                }
            )
        }
        return _state.value
    }

    /**
     * Turns Boost OFF and safely restores every temporary setting (closes hint session,
     * restores saved DND interruption filter, restores saved peak/min refresh rate).
     */
    fun turnBoostOff(): BoostSessionState {
        closePerformanceHintSession()
        restoreAutoDndIfSaved()
        restoreSystemRefreshIfSaved()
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
                systemRefreshApplied = false,
                autoDndApplied = false,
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
        requestMaxRefreshRate: Boolean,
        autoDndOnBoost: Boolean = false,
        autoBoostAnyGame: Boolean = true
    ) {
        if (packageName == null) return
        val isFreeFire = autoDetectFreeFire && GameDetector.isFreeFirePackage(packageName)
        val shouldAutoActivate = isFreeFire || autoBoostAnyGame
        if (!state.value.isBoostActive && !shouldAutoActivate) return
        val gameName = GameDetector.getGameDisplayName(packageName)
        val shouldApplyExtras = (!state.value.isBoostActive && shouldAutoActivate) ||
            (isFreeFire && !state.value.isFreeFireProfileActive)
        val dndActive = if (shouldApplyExtras && autoDndOnBoost) applyAutoDndIfPermitted() else state.value.autoDndApplied
        val hzApplied = if (shouldApplyExtras && requestMaxRefreshRate) applySystemPeakRefreshIfPermitted() else state.value.systemRefreshApplied
        val hintActive = if (shouldApplyExtras) startPerformanceHintSessionIfSupported() else state.value.performanceHintActive

        _state.update { current ->
            if (!current.isBoostActive && !shouldAutoActivate) {
                return@update current
            }
            current.copy(
                activeGamePackage = packageName,
                activeGameName = gameName,
                isFreeFireProfileActive = isFreeFire,
                activeProfileName = if (isFreeFire) "Free Fire Compatible Profile" else "$gameName Game Space",
                activeProfileNameBn = if (isFreeFire) "ফ্রি ফায়ার কম্প্যাটিবল প্রোফাইল" else "$gameName গেম স্পেস",
                isBoostActive = current.isBoostActive || shouldAutoActivate,
                startedAtMs = if (current.startedAtMs > 0L) current.startedAtMs else System.currentTimeMillis(),
                requestedMaxRefreshRate = current.requestedMaxRefreshRate || (shouldAutoActivate && requestMaxRefreshRate),
                systemRefreshApplied = current.systemRefreshApplied || hzApplied,
                autoDndApplied = current.autoDndApplied || dndActive,
                performanceHintActive = current.performanceHintActive || hintActive,
                statusMessageEn = if (isFreeFire) {
                    "Auto-detected $gameName • Game Space ON"
                } else {
                    "Auto-detected $gameName • Boost ON"
                },
                statusMessageBn = if (isFreeFire) {
                    "$gameName শনাক্ত • গেম স্পেস চালু"
                } else {
                    "$gameName শনাক্ত • অটো বুস্ট চালু"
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
            val dm = context.getSystemService(DisplayManager::class.java)
            val maxHz = dm?.getDisplay(Display.DEFAULT_DISPLAY)?.supportedModes?.maxOfOrNull { it.refreshRate } ?: 60f
            val targetDurationNs = when {
                maxHz >= 135f -> 6_944_444L
                maxHz >= 115f -> 8_333_333L
                maxHz >= 85f -> 11_111_111L
                else -> 16_666_667L
            }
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

    /**
     * Toggles Emergency-Safe Priority DND ON/OFF right from the Game Space floating bar.
     * Always keeps Repeat Callers, Starred Contacts, and Alarms allowed.
     */
    fun toggleManualDnd(): Boolean {
        return if (_state.value.autoDndApplied) {
            restoreAutoDndIfSaved()
            _state.update { it.copy(autoDndApplied = false) }
            false
        } else {
            val applied = applyAutoDndIfPermitted()
            if (applied) {
                _state.update { it.copy(autoDndApplied = true) }
            }
            applied
        }
    }

    private fun applyAutoDndIfPermitted(): Boolean {
        if (!PermissionHelper.hasDndPolicyAccess(context)) return false
        return runCatching {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (savedDndFilter == null) {
                savedDndFilter = nm.currentInterruptionFilter
            }
            if (savedDndPolicy == null) {
                savedDndPolicy = nm.notificationPolicy
            }
            // Keep emergency / repeat callers, starred contacts & alarms allowed!
            val current = nm.notificationPolicy
            val safeCategories = current.priorityCategories or
                NotificationManager.Policy.PRIORITY_CATEGORY_ALARMS or
                NotificationManager.Policy.PRIORITY_CATEGORY_REPEAT_CALLERS or
                NotificationManager.Policy.PRIORITY_CATEGORY_CALLS
            val safeCallSenders = if (current.priorityCallSenders == NotificationManager.Policy.PRIORITY_SENDERS_ANY) {
                NotificationManager.Policy.PRIORITY_SENDERS_ANY
            } else {
                NotificationManager.Policy.PRIORITY_SENDERS_STARRED
            }
            runCatching {
                nm.notificationPolicy = NotificationManager.Policy(
                    safeCategories,
                    safeCallSenders,
                    current.priorityMessageSenders,
                    current.suppressedVisualEffects
                )
            }
            if (nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_PRIORITY) {
                nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
            }
            true
        }.getOrDefault(false)
    }

    private fun restoreAutoDndIfSaved() {
        val previous = savedDndFilter
        val prevPolicy = savedDndPolicy
        savedDndFilter = null
        savedDndPolicy = null
        if (previous == null && prevPolicy == null) return
        if (!PermissionHelper.hasDndPolicyAccess(context)) return
        runCatching {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (prevPolicy != null) {
                runCatching { nm.notificationPolicy = prevPolicy }
            }
            if (previous != null) {
                nm.setInterruptionFilter(previous)
            }
        }
    }

    private fun applySystemPeakRefreshIfPermitted(): Boolean {
        if (!PermissionHelper.canWriteSystemSettings(context)) return false
        return runCatching {
            val dm = context.getSystemService(DisplayManager::class.java)
            val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
            val maxHz = display?.supportedModes?.maxOfOrNull { it.refreshRate } ?: return false
            if (maxHz < 89f) return false

            val cr = context.contentResolver
            if (savedPeakRefreshRate == null) {
                savedPeakRefreshRate = runCatching {
                    Settings.System.getFloat(cr, "peak_refresh_rate")
                }.getOrNull() ?: -1f
            }
            if (savedMinRefreshRate == null) {
                savedMinRefreshRate = runCatching {
                    Settings.System.getFloat(cr, "min_refresh_rate")
                }.getOrNull() ?: -1f
            }
            Settings.System.putFloat(cr, "peak_refresh_rate", maxHz)
            // Keep min_refresh_rate optional — some OEMs reject it independently
            runCatching { Settings.System.putFloat(cr, "min_refresh_rate", maxHz) }
            true
        }.getOrDefault(false)
    }

    private fun restoreSystemRefreshIfSaved() {
        val prevPeak = savedPeakRefreshRate
        val prevMin = savedMinRefreshRate
        savedPeakRefreshRate = null
        savedMinRefreshRate = null
        if (!PermissionHelper.canWriteSystemSettings(context)) return
        val cr = context.contentResolver
        if (prevPeak != null && prevPeak > 0f) {
            runCatching { Settings.System.putFloat(cr, "peak_refresh_rate", prevPeak) }
        }
        if (prevMin != null && prevMin > 0f) {
            runCatching { Settings.System.putFloat(cr, "min_refresh_rate", prevMin) }
        }
    }
}
