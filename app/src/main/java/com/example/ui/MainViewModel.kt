package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.UltraFpsApp
import com.example.data.local.BoostSessionEntity
import com.example.data.local.DetectedGameEntity
import com.example.data.preferences.UserSettings
import com.example.engine.GameDetector
import com.example.engine.GitHubReleasesApiClient
import com.example.engine.PerformanceEngine
import com.example.engine.PermissionHelper
import com.example.engine.StabilityScoreEngine
import com.example.engine.UpdateChecker
import com.example.model.AdminDashboardState
import com.example.model.BoostReport
import com.example.model.BoostSessionState
import com.example.model.CompatibilityItem
import com.example.model.DetectedGame
import com.example.model.DeviceProfile
import com.example.model.FloatingPanelMode
import com.example.model.LanguageMode
import com.example.model.LiveTelemetry
import com.example.model.OptimizationStep
import com.example.model.PermissionItem
import com.example.model.PermissionKey
import com.example.model.RefreshRateDiagnostic
import com.example.model.ReleaseConfig
import com.example.model.StabilityAssessment
import com.example.model.UpdateCheckState
import com.example.model.UpdateManifest
import com.example.service.FloatingAssistantService
import java.io.File
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as UltraFpsApp
    private val container = app.container
    private val dao = container.database.dao()
    private val prefs = container.preferences
    private val monitor = container.telemetryMonitor
    private val boostController = container.boostController
    private val sensiManager = container.sensiManager
    val sound = container.soundEffects

    val boostState: StateFlow<BoostSessionState> = boostController.state
    val sensiState: StateFlow<com.example.model.SensiRuntimeState> = sensiManager.state

    val settings: StateFlow<UserSettings> = prefs.settingsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        UserSettings()
    )

    val boostHistory: StateFlow<List<BoostSessionEntity>> = dao.observeBoostSessions().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    private val _deviceProfile = MutableStateFlow(monitor.readDeviceProfile())
    val deviceProfile: StateFlow<DeviceProfile> = _deviceProfile.asStateFlow()

    private val _adaptivePlan = MutableStateFlow(
        com.example.engine.AdaptivePerformancePlanner.buildPlan(_deviceProfile.value)
    )
    val adaptivePlan: StateFlow<com.example.model.AdaptiveTuningPlan> = _adaptivePlan.asStateFlow()

    private val _telemetry = MutableStateFlow(monitor.captureTelemetry())
    val telemetry: StateFlow<LiveTelemetry> = _telemetry.asStateFlow()

    private val _refreshDiagnostic = MutableStateFlow(monitor.diagnoseRefreshRate())
    val refreshDiagnostic: StateFlow<RefreshRateDiagnostic> = _refreshDiagnostic.asStateFlow()

    private val _fpsHistory = MutableStateFlow<List<Float>>(emptyList())
    val fpsHistory: StateFlow<List<Float>> = _fpsHistory.asStateFlow()

    private val _ramHistory = MutableStateFlow<List<Float>>(emptyList())
    val ramHistory: StateFlow<List<Float>> = _ramHistory.asStateFlow()

    private val _tempHistory = MutableStateFlow<List<Float>>(emptyList())
    val tempHistory: StateFlow<List<Float>> = _tempHistory.asStateFlow()

    private val _games = MutableStateFlow<List<DetectedGame>>(emptyList())
    val games: StateFlow<List<DetectedGame>> = _games.asStateFlow()

    private val _isScanningGames = MutableStateFlow(false)
    val isScanningGames: StateFlow<Boolean> = _isScanningGames.asStateFlow()

    private val _permissions = MutableStateFlow(PermissionHelper.getAllPermissionItems(application))
    val permissions: StateFlow<List<PermissionItem>> = _permissions.asStateFlow()

    private val _isBoosting = MutableStateFlow(false)
    val isBoosting: StateFlow<Boolean> = _isBoosting.asStateFlow()

    private val _isBoosted = MutableStateFlow(false)
    val isBoosted: StateFlow<Boolean> = _isBoosted.asStateFlow()

    private val _boostSteps = MutableStateFlow(PerformanceEngine.initialSteps(_deviceProfile.value))
    val boostSteps: StateFlow<List<OptimizationStep>> = _boostSteps.asStateFlow()

    private val _latestReport = MutableStateFlow<BoostReport?>(null)
    val latestReport: StateFlow<BoostReport?> = _latestReport.asStateFlow()

    private val _updateState = MutableStateFlow<UpdateCheckState>(UpdateCheckState.Idle)
    val updateState: StateFlow<UpdateCheckState> = _updateState.asStateFlow()

    private val _showUpdateDialog = MutableStateFlow(false)
    val showUpdateDialog: StateFlow<Boolean> = _showUpdateDialog.asStateFlow()

    // Non-null whenever a newer release is confirmed — blocks entire old app UI until updated
    private val _lockedUpdateManifest = MutableStateFlow<UpdateManifest?>(null)
    val lockedUpdateManifest: StateFlow<UpdateManifest?> = _lockedUpdateManifest.asStateFlow()

    private var didAutoCheckThisSession = false
    private var lastAutoCheckAttemptMs = 0L

    private val _isProbingPing = MutableStateFlow(false)
    val isProbingPing: StateFlow<Boolean> = _isProbingPing.asStateFlow()

    private val _stability = MutableStateFlow(
        StabilityScoreEngine.evaluate(_telemetry.value, _deviceProfile.value)
    )
    val stability: StateFlow<StabilityAssessment> = _stability.asStateFlow()

    private val _compatibilityMatrix = MutableStateFlow(
        StabilityScoreEngine.buildCompatibilityMatrix(application, _deviceProfile.value)
    )
    val compatibilityMatrix: StateFlow<List<CompatibilityItem>> = _compatibilityMatrix.asStateFlow()

    private val _adminState = MutableStateFlow(AdminDashboardState())
    val adminState: StateFlow<AdminDashboardState> = _adminState.asStateFlow()

    // Strictly in-memory owner PAT — never written to disk or SharedPreferences/DataStore!
    private var sessionOwnerToken: String? = null

    private var lastPingMs: Int? = null
    private var lastJitterMs: Int? = null
    private var lastNetworkStatus: String = "Tap probe"

    val assistantRunning: StateFlow<Boolean> = FloatingAssistantService.isRunning
    val assistantMinimized: StateFlow<Boolean> = FloatingAssistantService.isMinimized

    init {
        viewModelScope.launch {
            settings.collect { s ->
                sound.updateSettings(s.uiSoundsEnabled, s.bgMusicEnabled)
                syncGameSpaceWatcher(s.autoStartAssistant)
                if (!didAutoCheckThisSession && s.updateManifestUrl.startsWith("https://")) {
                    didAutoCheckThisSession = true
                    checkForUpdatesInternal(s.updateManifestUrl, showDialogOnNew = true)
                }
            }
        }
        viewModelScope.launch {
            boostState.collect { st ->
                _isBoosted.value = st.isBoostActive
            }
        }
        monitor.startFrameMonitoring("main_app")
        startTelemetryPolling()
        scanGames()
        viewModelScope.launch {
            com.example.engine.UpdateReminderScheduler.rescheduleIfPending(app)
        }
    }

    private fun startTelemetryPolling() {
        viewModelScope.launch {
            while (isActive) {
                val snap = monitor.captureTelemetry(lastPingMs, lastJitterMs, lastNetworkStatus)
                _telemetry.value = snap
                _refreshDiagnostic.value = monitor.diagnoseRefreshRate(
                    currentHz = snap.displayRefreshRateHz,
                    supportedRates = _deviceProfile.value.supportedRefreshRates,
                    powerSave = snap.isPowerSaveMode,
                    thermalLevel = snap.thermalLevel
                )
                _stability.value = StabilityScoreEngine.evaluate(snap, _deviceProfile.value)
                _fpsHistory.value = (_fpsHistory.value + snap.appUiFps).takeLast(24)
                _ramHistory.value = (_ramHistory.value + snap.ramUsagePercent.toFloat()).takeLast(24)
                _tempHistory.value = (_tempHistory.value + snap.batteryTempCelsius).takeLast(24)
                delay(_adaptivePlan.value.uiTelemetryPollMs)
            }
        }
    }

    fun refreshPermissions(context: Context = app) {
        _permissions.value = PermissionHelper.getAllPermissionItems(context)
        _compatibilityMatrix.value = StabilityScoreEngine.buildCompatibilityMatrix(context, _deviceProfile.value)
        sensiManager.refreshStatus()
        syncGameSpaceWatcher(settings.value.autoStartAssistant)
    }

    /**
     * Ensures the silent foreground Game Space watcher is running whenever Auto Game Space
     * is enabled and Usage Access (or Accessibility) is granted — so launching any game directly
     * from the home screen automatically triggers Boost + side edge bar.
     */
    private fun syncGameSpaceWatcher(autoStartEnabled: Boolean) {
        val hasWatcherPerm = PermissionHelper.hasUsageStatsAccess(app) ||
            PermissionHelper.hasAccessibilityServiceEnabled(app)
        if (autoStartEnabled && hasWatcherPerm) {
            FloatingAssistantService.startWatcher(app)
        } else if (!autoStartEnabled &&
            FloatingAssistantService.isRunning.value &&
            boostState.value.panelMode == FloatingPanelMode.HIDDEN &&
            !boostState.value.isBoostActive
        ) {
            FloatingAssistantService.stop(app)
        }
    }

    fun openPermission(context: Context, key: PermissionKey) {
        sound.playClick()
        PermissionHelper.openPermissionSettings(context, key)
    }

    fun markOnboardingDone() {
        viewModelScope.launch {
            prefs.setOnboardingCompleted(true)
        }
    }

    fun scanGames() {
        if (_isScanningGames.value) return
        viewModelScope.launch {
            _isScanningGames.value = true
            val existing = dao.getAllGamesOnce()
            val discovered = GameDetector.scanInstalledGames(app, existing)
            _games.value = discovered
            if (discovered.isNotEmpty()) {
                dao.upsertGames(
                    discovered.map {
                        DetectedGameEntity(
                            packageName = it.packageName,
                            appName = it.appName,
                            isPriority = it.isPriority,
                            categoryLabel = it.categoryLabel,
                            isKnownEsports = it.isKnownEsports,
                            versionName = it.versionName,
                            launchCount = it.launchCount,
                            lastLaunchedMs = it.lastLaunchedMs
                        )
                    }
                )
                dao.pruneUninstalledGames(discovered.map { it.packageName })
            }
            _isScanningGames.value = false
        }
    }

    fun launchGame(context: Context, game: DetectedGame): Boolean {
        sound.playConfirm()
        val s = settings.value
        val savedProfile = s.gameProfiles[game.packageName]?.takeIf { it.enabled }
        val isFreeFire = GameDetector.isFreeFirePackage(game.packageName)
        val shouldAutoBoost = (isFreeFire && s.autoDetectFreeFire) || savedProfile != null
        val wantMaxHz = savedProfile?.lockMaxHz ?: s.requestMaxRefreshRate
        if (shouldAutoBoost) {
            boostController.turnBoostOn(
                targetGamePackage = game.packageName,
                targetGameName = game.appName,
                requestMaxRefreshRate = wantMaxHz,
                autoDndOnBoost = s.autoDndOnBoost,
                autoDetectFreeFire = true,
                initialPanelMode = if (s.autoStartAssistant) FloatingPanelMode.EXPANDED else null
            )
        }
        if (s.autoStartAssistant && PermissionHelper.canDrawOverlays(context)) {
            FloatingAssistantService.start(
                context = context,
                gameName = game.appName,
                gamePackage = game.packageName,
                panelMode = FloatingPanelMode.EXPANDED,
                activateBoost = shouldAutoBoost || boostState.value.isBoostActive
            )
        }
        val launched = GameDetector.launchGame(context, game.packageName)
        if (launched) {
            sound.setGameActive(true)
            val maxHz = _deviceProfile.value.maxSupportedRefreshRateHz
            if (savedProfile != null) {
                viewModelScope.launch {
                    prefs.setWeaponClass(savedProfile.weaponClass)
                    prefs.setHeadshotFeel(savedProfile.headshotFeel)
                    prefs.setSensiPreset(savedProfile.sensiPreset)
                    prefs.setCustomSensiBoostPct(savedProfile.customBoostPct)
                    prefs.setCrosshairEnabled(savedProfile.crosshairEnabled)
                    sensiManager.applySensiPreset(
                        preset = savedProfile.sensiPreset,
                        customBoostPct = savedProfile.customBoostPct,
                        targetGamePackage = game.packageName,
                        lockMaxHz = savedProfile.lockMaxHz,
                        maxHzValue = maxHz,
                        reduceAnimations = savedProfile.reduceAnimations,
                        forceGameMode = true
                    )
                }
            } else if (s.autoApplySensiOnGame && s.sensiPreset != com.example.model.SensiPreset.OFF) {
                viewModelScope.launch {
                    sensiManager.applySensiPreset(
                        preset = s.sensiPreset,
                        customBoostPct = s.customSensiBoostPct,
                        targetGamePackage = game.packageName,
                        lockMaxHz = s.requestMaxRefreshRate && maxHz >= 89f,
                        maxHzValue = maxHz,
                        reduceAnimations = false,
                        forceGameMode = true
                    )
                }
            }
            viewModelScope.launch {
                dao.recordGameLaunch(game.packageName, System.currentTimeMillis())
                scanGames()
            }
        }
        return launched
    }

    fun saveGameProfile(profile: com.example.model.GameAutoProfile) {
        sound.playConfirm()
        viewModelScope.launch {
            prefs.saveGameProfile(profile)
        }
    }

    fun deleteGameProfile(packageName: String) {
        sound.playClick()
        viewModelScope.launch {
            prefs.deleteGameProfile(packageName)
        }
    }

    fun toggleBoost(context: Context = app) {
        if (boostState.value.isBoostActive) {
            turnBoostOff(context)
        } else {
            turnBoostOn(context)
        }
    }

    fun turnBoostOn(context: Context = app) {
        sound.playBoostSweep()
        val s = settings.value
        val priorityGame = _games.value.firstOrNull()
        boostController.turnBoostOn(
            targetGamePackage = priorityGame?.packageName,
            targetGameName = priorityGame?.appName,
            requestMaxRefreshRate = s.requestMaxRefreshRate,
            autoDndOnBoost = s.autoDndOnBoost,
            autoDetectFreeFire = s.autoDetectFreeFire
        )
        if (s.autoStartAssistant && PermissionHelper.canDrawOverlays(context)) {
            val mode = if (boostState.value.panelMode == FloatingPanelMode.HIDDEN) {
                FloatingPanelMode.MINIMIZED_BUBBLE
            } else {
                boostState.value.panelMode
            }
            FloatingAssistantService.start(
                context = context,
                gameName = priorityGame?.appName ?: "ULTRA FPS",
                gamePackage = priorityGame?.packageName,
                panelMode = mode,
                activateBoost = true
            )
        }
    }

    fun turnBoostOff(context: Context = app) {
        sound.playClick()
        boostController.turnBoostOff()
        if (sensiManager.state.value.isAppliedToSystem) {
            viewModelScope.launch {
                sensiManager.restoreOriginalSystemSensi()
            }
        }
        // Keep panel visible if user has it open; only refresh notification state
        if (FloatingAssistantService.isRunning.value) {
            FloatingAssistantService.sendAction(context, FloatingAssistantService.ACTION_STOP_SERVICE)
        }
    }

    fun runUltraBoost() {
        if (_isBoosting.value) return
        sound.playBoostSweep()
        viewModelScope.launch {
            _isBoosting.value = true
            val priorityGame = _games.value.firstOrNull()
            val targetName = priorityGame?.appName ?: "Gaming Mode"
            val s = settings.value
            val activeGameProfile = priorityGame?.let { s.gameProfiles[it.packageName]?.takeIf { p -> p.enabled } }
            val report = PerformanceEngine.runUltraBoost(
                context = app,
                monitor = monitor,
                profile = _deviceProfile.value,
                targetGameName = targetName,
                targetGamePackage = priorityGame?.packageName,
                sensiManager = sensiManager,
                activePreset = activeGameProfile?.sensiPreset ?: s.sensiPreset,
                customBoostPct = activeGameProfile?.customBoostPct ?: s.customSensiBoostPct,
                lockMaxHz = activeGameProfile?.lockMaxHz ?: s.requestMaxRefreshRate,
                reduceAnimations = activeGameProfile?.reduceAnimations ?: true,
                onStepUpdate = { steps -> _boostSteps.value = steps }
            )
            lastPingMs = report.afterPingMs
            _latestReport.value = report
            boostController.turnBoostOn(
                targetGamePackage = priorityGame?.packageName,
                targetGameName = targetName,
                requestMaxRefreshRate = activeGameProfile?.lockMaxHz ?: s.requestMaxRefreshRate,
                autoDndOnBoost = s.autoDndOnBoost,
                autoDetectFreeFire = s.autoDetectFreeFire
            )
            _isBoosted.value = true
            _isBoosting.value = false

            dao.insertBoostSession(
                BoostSessionEntity(
                    timestampMs = report.timestampMs,
                    targetGameName = report.targetGameName,
                    profileApplied = report.profileApplied,
                    beforeAvailRamMb = report.beforeAvailRamMb,
                    afterAvailRamMb = report.afterAvailRamMb,
                    beforeTempC = report.beforeTempC,
                    afterTempC = report.afterTempC,
                    beforePingMs = report.beforePingMs,
                    afterPingMs = report.afterPingMs,
                    beforeThermal = report.beforeThermal,
                    refreshRateHz = report.refreshRateHz,
                    summaryEn = report.summaryEn,
                    summaryBn = report.summaryBn
                )
            )
        }
    }

    fun probeNetworkPing() {
        if (_isProbingPing.value) return
        sound.playClick()
        viewModelScope.launch {
            _isProbingPing.value = true
            val result = monitor.measureNetworkLatency(samples = 3)
            lastPingMs = result.avgPingMs
            lastJitterMs = result.jitterMs
            lastNetworkStatus = result.statusLabel
            _telemetry.value = monitor.captureTelemetry(lastPingMs, lastJitterMs, lastNetworkStatus)
            _isProbingPing.value = false
        }
    }

    fun startAssistantOverlay(context: Context, mode: FloatingPanelMode = FloatingPanelMode.EXPANDED) {
        sound.playConfirm()
        val priorityGame = _games.value.firstOrNull()
        FloatingAssistantService.start(
            context = context,
            gameName = priorityGame?.appName ?: "ULTRA FPS HUD",
            gamePackage = priorityGame?.packageName,
            panelMode = mode,
            activateBoost = boostState.value.isBoostActive
        )
    }

    fun expandFloatingHud(context: Context) {
        sound.playConfirm()
        FloatingAssistantService.sendAction(context, FloatingAssistantService.ACTION_EXPAND)
    }

    fun minimizeFloatingHud(context: Context) {
        sound.playClick()
        FloatingAssistantService.sendAction(context, FloatingAssistantService.ACTION_MINIMIZE_BUBBLE)
    }

    fun hideFloatingHud(context: Context) {
        sound.playClick()
        boostController.setPanelMode(FloatingPanelMode.HIDDEN)
        if (FloatingAssistantService.isRunning.value) {
            FloatingAssistantService.sendAction(context, FloatingAssistantService.ACTION_HIDE_PANEL)
        }
    }

    fun restoreFloatingHud(context: Context) {
        sound.playConfirm()
        if (FloatingAssistantService.isRunning.value) {
            FloatingAssistantService.sendAction(context, FloatingAssistantService.ACTION_RESTORE_PANEL)
        } else {
            startAssistantOverlay(context, FloatingPanelMode.EXPANDED)
        }
    }

    fun resetHudPosition(context: Context) {
        sound.playClick()
        viewModelScope.launch { prefs.resetFloatingPositions() }
        if (FloatingAssistantService.isRunning.value) {
            FloatingAssistantService.sendAction(context, FloatingAssistantService.ACTION_RESET_POSITION)
        }
    }

    fun stopAssistantOverlay(context: Context) {
        sound.playClick()
        FloatingAssistantService.stop(context)
    }

    fun setLanguageMode(mode: LanguageMode) {
        sound.playClick()
        viewModelScope.launch { prefs.setLanguageMode(mode) }
    }

    fun setUiSounds(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setUiSoundsEnabled(enabled)
            if (enabled) sound.playClick()
        }
    }

    fun setBgMusic(enabled: Boolean) {
        sound.playClick()
        viewModelScope.launch { prefs.setBgMusicEnabled(enabled) }
    }

    fun setAutoStartAssistant(enabled: Boolean) {
        sound.playClick()
        viewModelScope.launch {
            prefs.setAutoStartAssistant(enabled)
            syncGameSpaceWatcher(enabled)
        }
    }

    fun setShowEdgeHandle(enabled: Boolean) {
        sound.playClick()
        viewModelScope.launch { prefs.setShowEdgeHandle(enabled) }
    }

    fun setThermalGuard(enabled: Boolean) {
        sound.playClick()
        viewModelScope.launch { prefs.setThermalSafetyGuard(enabled) }
    }

    fun setRequestMaxRefreshRate(enabled: Boolean) {
        sound.playClick()
        viewModelScope.launch { prefs.setRequestMaxRefreshRate(enabled) }
    }

    fun setAutoDndOnBoost(enabled: Boolean) {
        sound.playClick()
        viewModelScope.launch { prefs.setAutoDndOnBoost(enabled) }
    }

    fun setAutoDetectFreeFire(enabled: Boolean) {
        sound.playClick()
        viewModelScope.launch { prefs.setAutoDetectFreeFire(enabled) }
    }

    fun setCrosshairEnabled(enabled: Boolean) {
        sound.playClick()
        viewModelScope.launch { prefs.setCrosshairEnabled(enabled) }
    }

    fun setCrosshairStyle(style: com.example.model.CrosshairStyle) {
        sound.playClick()
        viewModelScope.launch { prefs.setCrosshairStyle(style) }
    }

    fun setCrosshairColor(color: com.example.model.CrosshairColor) {
        sound.playClick()
        viewModelScope.launch { prefs.setCrosshairColor(color) }
    }

    fun setDragGuideEnabled(enabled: Boolean) {
        sound.playClick()
        viewModelScope.launch { prefs.setDragGuideEnabled(enabled) }
    }

    fun setDragGuideHeightDp(heightDp: Int) {
        viewModelScope.launch { prefs.setDragGuideHeightDp(heightDp) }
    }

    fun setCrosshairScale(scalePercent: Int) {
        viewModelScope.launch { prefs.setCrosshairScale(scalePercent) }
    }

    fun setCrosshairAlpha(alphaPercent: Int) {
        viewModelScope.launch { prefs.setCrosshairAlpha(alphaPercent) }
    }

    fun setCrosshairOffsetYDp(offsetDp: Int) {
        viewModelScope.launch { prefs.setCrosshairOffsetYDp(offsetDp) }
    }

    fun setWeaponClass(weaponClass: com.example.model.WeaponClass) {
        sound.playClick()
        viewModelScope.launch { prefs.setWeaponClass(weaponClass) }
    }

    fun setHeadshotFeel(feel: com.example.model.HeadshotFeel) {
        sound.playClick()
        viewModelScope.launch { prefs.setHeadshotFeel(feel) }
    }

    fun setHeadMarkerEnabled(enabled: Boolean) {
        sound.playClick()
        viewModelScope.launch { prefs.setHeadMarkerEnabled(enabled) }
    }

    fun setFireButtonGuideEnabled(enabled: Boolean) {
        sound.playClick()
        viewModelScope.launch { prefs.setFireButtonGuideEnabled(enabled) }
    }

    fun setFireGuideLocked(locked: Boolean) {
        sound.playClick()
        viewModelScope.launch { prefs.setFireGuideLocked(locked) }
    }

    fun setFireGuideScalePct(scalePct: Int) {
        viewModelScope.launch { prefs.setFireGuideScalePct(scalePct) }
    }

    fun resetFireGuidePosition() {
        sound.playClick()
        viewModelScope.launch {
            prefs.saveFireGuidePosition(-1, -1)
            prefs.setFireGuideLocked(false)
        }
    }

    fun activateHeadshotProMode(context: Context, weaponClass: com.example.model.WeaponClass) {
        sound.playConfirm()
        val s = settings.value
        val plan = com.example.engine.WeaponSensiEngine.calculate(_deviceProfile.value, weaponClass, s.headshotFeel)
        val priorityGame = _games.value.firstOrNull { GameDetector.isFreeFirePackage(it.packageName) }
            ?: _games.value.firstOrNull()
        viewModelScope.launch {
            prefs.setWeaponClass(weaponClass)
            prefs.setCrosshairEnabled(true)
            prefs.setHeadMarkerEnabled(true)
            prefs.setDragGuideEnabled(true)
            prefs.setSensiPreset(plan.recommendedPreset)
            prefs.setCustomSensiBoostPct(plan.recommendedBoostPct)
            if (!s.fireGuideLocked) {
                prefs.setFireGuideScalePct(plan.fireButtonSizePct.coerceIn(35, 65))
            }
            sensiManager.applySensiPreset(
                preset = plan.recommendedPreset,
                customBoostPct = plan.recommendedBoostPct,
                targetGamePackage = priorityGame?.packageName ?: "com.dts.freefireth",
                lockMaxHz = s.requestMaxRefreshRate && _deviceProfile.value.maxSupportedRefreshRateHz >= 89f,
                maxHzValue = _deviceProfile.value.maxSupportedRefreshRateHz,
                reduceAnimations = true,
                forceGameMode = true
            )
            boostController.turnBoostOn(
                targetGamePackage = priorityGame?.packageName,
                targetGameName = priorityGame?.appName ?: "Free Fire",
                requestMaxRefreshRate = s.requestMaxRefreshRate,
                autoDndOnBoost = s.autoDndOnBoost,
                autoDetectFreeFire = true,
                initialPanelMode = FloatingPanelMode.EXPANDED
            )
            if (PermissionHelper.canDrawOverlays(context)) {
                FloatingAssistantService.start(
                    context = context,
                    gameName = priorityGame?.appName ?: "Free Fire",
                    gamePackage = priorityGame?.packageName,
                    panelMode = FloatingPanelMode.EXPANDED,
                    activateBoost = true
                )
            }
        }
    }

    fun applyRemotePreset(
        context: Context,
        preset: com.example.data.remote.RemotePresetRecommendation
    ) {
        sound.playConfirm()
        val s = settings.value
        val targetGame = _games.value.firstOrNull { GameDetector.isFreeFirePackage(it.packageName) }
            ?: _games.value.firstOrNull()
        val sensiPreset = when {
            preset.dpiBoostPct <= 0 -> com.example.model.SensiPreset.OFF
            preset.dpiBoostPct <= 5 -> com.example.model.SensiPreset.BALANCED
            preset.dpiBoostPct <= 10 -> com.example.model.SensiPreset.FAST_DRAG
            else -> com.example.model.SensiPreset.ULTRA_SENSI
        }
        viewModelScope.launch {
            prefs.setLastHandledRemotePresetId(preset.presetId)
            prefs.setWeaponClass(preset.weaponClass)
            prefs.setHeadshotFeel(preset.headshotFeel)
            prefs.setSensiPreset(sensiPreset)
            prefs.setCustomSensiBoostPct(preset.dpiBoostPct)
            if (!s.fireGuideLocked) {
                prefs.setFireGuideScalePct(preset.fireButtonPct.coerceIn(35, 65))
            }
            if (sensiPreset != com.example.model.SensiPreset.OFF && sensiManager.state.value.shizukuStatus == com.example.model.ShizukuStatus.READY) {
                sensiManager.applySensiPreset(
                    preset = sensiPreset,
                    customBoostPct = preset.dpiBoostPct,
                    targetGamePackage = targetGame?.packageName ?: "com.dts.freefireth",
                    lockMaxHz = s.requestMaxRefreshRate && _deviceProfile.value.maxSupportedRefreshRateHz >= 89f,
                    maxHzValue = _deviceProfile.value.maxSupportedRefreshRateHz,
                    reduceAnimations = true,
                    forceGameMode = true
                )
            }
        }
    }

    fun dismissRemotePreset(presetId: String) {
        sound.playClick()
        viewModelScope.launch {
            prefs.setLastHandledRemotePresetId(presetId)
        }
    }

    fun applyAiRecommendation(
        context: Context,
        rec: com.example.ui.ai.AiDeviceRecommendation
    ) {
        sound.playConfirm()
        val s = settings.value
        val targetGame = _games.value.firstOrNull { GameDetector.isFreeFirePackage(it.packageName) }
            ?: _games.value.firstOrNull()
        val sensiPreset = when {
            rec.recommendedDpiBoostPct <= 0 -> com.example.model.SensiPreset.OFF
            rec.recommendedDpiBoostPct <= 5 -> com.example.model.SensiPreset.BALANCED
            rec.recommendedDpiBoostPct <= 10 -> com.example.model.SensiPreset.FAST_DRAG
            else -> com.example.model.SensiPreset.ULTRA_SENSI
        }
        viewModelScope.launch {
            prefs.setWeaponClass(rec.recommendedWeapon)
            prefs.setHeadshotFeel(rec.recommendedFeel)
            prefs.setSensiPreset(sensiPreset)
            prefs.setCustomSensiBoostPct(rec.recommendedDpiBoostPct)
            if (!s.fireGuideLocked) {
                prefs.setFireGuideScalePct(rec.recommendedFireBtnPct.coerceIn(35, 65))
            }
            if (sensiPreset != com.example.model.SensiPreset.OFF &&
                sensiManager.state.value.shizukuStatus == com.example.model.ShizukuStatus.READY
            ) {
                sensiManager.applySensiPreset(
                    preset = sensiPreset,
                    customBoostPct = rec.recommendedDpiBoostPct,
                    targetGamePackage = targetGame?.packageName ?: "com.dts.freefireth",
                    lockMaxHz = s.requestMaxRefreshRate && _deviceProfile.value.maxSupportedRefreshRateHz >= 89f,
                    maxHzValue = _deviceProfile.value.maxSupportedRefreshRateHz,
                    reduceAnimations = true,
                    forceGameMode = true
                )
            }
            boostController.turnBoostOn(
                targetGamePackage = targetGame?.packageName,
                targetGameName = targetGame?.appName ?: "Free Fire",
                requestMaxRefreshRate = s.requestMaxRefreshRate,
                autoDndOnBoost = s.autoDndOnBoost,
                autoDetectFreeFire = true
            )
            if (s.autoStartAssistant && PermissionHelper.canDrawOverlays(context)) {
                FloatingAssistantService.start(
                    context = context,
                    gameName = targetGame?.appName ?: "Free Fire",
                    gamePackage = targetGame?.packageName,
                    panelMode = FloatingPanelMode.EXPANDED,
                    activateBoost = true
                )
            }
        }
    }

    fun selectSensiPreset(preset: com.example.model.SensiPreset, applyNow: Boolean = false) {
        sound.playClick()
        viewModelScope.launch {
            prefs.setSensiPreset(preset)
            if (preset == com.example.model.SensiPreset.OFF) {
                sensiManager.restoreOriginalSystemSensi()
            } else if (applyNow) {
                sensiManager.applySensiPreset(preset, preset.defaultBoostPct, boostState.value.activeGamePackage)
            }
        }
    }

    fun setCustomSensiBoostPct(boostPct: Int) {
        viewModelScope.launch {
            prefs.setCustomSensiBoostPct(boostPct)
        }
    }

    fun setAutoApplySensiOnGame(enabled: Boolean) {
        sound.playClick()
        viewModelScope.launch {
            prefs.setAutoApplySensiOnGame(enabled)
        }
    }

    fun applyCurrentSensiNow() {
        sound.playConfirm()
        val s = settings.value
        val targetPreset = if (s.sensiPreset == com.example.model.SensiPreset.OFF) {
            com.example.model.SensiPreset.FAST_DRAG
        } else s.sensiPreset
        viewModelScope.launch {
            if (s.sensiPreset == com.example.model.SensiPreset.OFF) {
                prefs.setSensiPreset(targetPreset)
            }
            sensiManager.applySensiPreset(
                preset = targetPreset,
                customBoostPct = s.customSensiBoostPct.coerceAtLeast(targetPreset.defaultBoostPct),
                targetGamePackage = boostState.value.activeGamePackage ?: "com.dts.freefireth",
                lockMaxHz = s.requestMaxRefreshRate && _deviceProfile.value.maxSupportedRefreshRateHz >= 89f,
                maxHzValue = _deviceProfile.value.maxSupportedRefreshRateHz,
                reduceAnimations = false,
                forceGameMode = true
            )
        }
    }

    fun emergencyResetSystemDpi() {
        sound.playClick()
        viewModelScope.launch {
            sensiManager.restoreOriginalSystemSensi(forceResetDensity = true)
            prefs.setSensiPreset(com.example.model.SensiPreset.OFF)
        }
    }

    fun requestOrConnectShizuku() {
        sound.playClick()
        sensiManager.requestShizukuPermissionOrOpen()
    }

    fun refreshShizukuStatus() {
        sensiManager.refreshStatus()
    }

    fun openShizukuPlayStore() {
        sound.playClick()
        sensiManager.openShizukuPlayStore()
    }

    fun openShizukuGitHub() {
        sound.playClick()
        sensiManager.openShizukuGitHubReleases()
    }

    fun saveAndCheckUpdates(manifestUrl: String) {
        sound.playClick()
        val normalized = manifestUrl.trim().ifBlank { ReleaseConfig.DEFAULT_MANIFEST_URL }
        viewModelScope.launch {
            prefs.setUpdateManifestUrl(normalized)
            checkForUpdatesInternal(normalized, showDialogOnNew = false)
        }
    }

    fun checkForUpdates() {
        sound.playClick()
        viewModelScope.launch {
            checkForUpdatesInternal(settings.value.updateManifestUrl, showDialogOnNew = false)
        }
    }

    fun checkForUpdatesOnResume() {
        val url = settings.value.updateManifestUrl
        if (!url.startsWith("https://")) return
        if (_updateState.value is UpdateCheckState.Downloading ||
            _updateState.value is UpdateCheckState.ReadyToInstall
        ) return
        val now = System.currentTimeMillis()
        if (now - lastAutoCheckAttemptMs < ReleaseConfig.UPDATE_CHECK_INTERVAL_MS) return
        lastAutoCheckAttemptMs = now
        viewModelScope.launch {
            checkForUpdatesInternal(url, showDialogOnNew = true)
        }
    }

    private suspend fun checkForUpdatesInternal(url: String, showDialogOnNew: Boolean) {
        _updateState.value = UpdateCheckState.Checking
        val result = UpdateChecker.checkForUpdates(url)
        _updateState.value = result
        lastAutoCheckAttemptMs = System.currentTimeMillis()
        prefs.setLastUpdateCheckMs(lastAutoCheckAttemptMs)
        when (result) {
            is UpdateCheckState.UpdateAvailable -> {
                // Force-lock old app version whenever a newer release exists
                _lockedUpdateManifest.value = result.manifest
                if (showDialogOnNew) _showUpdateDialog.value = true
                val gameActive = FloatingAssistantService.detectedActiveGame.value != null
                com.example.engine.UpdateReminderScheduler.onUpdateDetected(
                    context = app,
                    manifest = result.manifest,
                    isGameActive = gameActive
                )
            }
            is UpdateCheckState.UpToDate -> {
                _lockedUpdateManifest.value = null
                com.example.engine.UpdateReminderScheduler.clearAndCancel(app)
            }
            else -> {
                // Keep existing mandatory lock intact if an update was already confirmed
            }
        }
    }

    fun setUpdateReminderCadence(cadence: com.example.model.UpdateReminderCadence) {
        sound.playClick()
        viewModelScope.launch {
            prefs.setUpdateReminderCadence(cadence)
            com.example.engine.UpdateReminderScheduler.rescheduleIfPending(app)
        }
    }

    fun setUpdateReminderGameQuiet(enabled: Boolean) {
        sound.playClick()
        viewModelScope.launch {
            prefs.setUpdateReminderGameQuiet(enabled)
        }
    }

    fun sendTestUpdateReminder() {
        sound.playConfirm()
        val nextMin = settings.value.updateReminderCadence.nextDelayMinutes(0)
        com.example.engine.UpdateReminderScheduler.sendTestReminder(app, nextMin)
    }

    fun downloadUpdate(manifest: UpdateManifest) {
        sound.playConfirm()
        viewModelScope.launch {
            _updateState.value = UpdateCheckState.Downloading(manifest, 0, 0L, -1L)
            val result = UpdateChecker.downloadAndVerifyApk(
                context = app,
                manifest = manifest,
                onProgress = { pct, downloaded, total ->
                    _updateState.value = UpdateCheckState.Downloading(manifest, pct, downloaded, total)
                }
            )
            _updateState.value = result
        }
    }

    fun installDownloadedUpdate(context: Context, apkFilePath: String): Boolean {
        val file = File(apkFilePath)
        if (!file.exists()) return false
        return runCatching {
            context.startActivity(UpdateChecker.buildInstallIntent(context, file))
            true
        }.getOrDefault(false)
    }

    fun dismissUpdateDialog() {
        _showUpdateDialog.value = false
    }

    fun clearBoostHistory() {
        sound.playClick()
        viewModelScope.launch { dao.clearBoostSessions() }
    }

    fun refreshAdminStatus() {
        sound.playClick()
        viewModelScope.launch {
            _adminState.value = _adminState.value.copy(isLoading = true, errorMessage = null)
            val payload = GitHubReleasesApiClient.fetchPublicStatus()
            val totalDownloads = payload.releases.sumOf { it.totalDownloads }
            _adminState.value = _adminState.value.copy(
                isLoading = false,
                serverReachable = payload.serverReachable,
                releases = payload.releases,
                latestWorkflowRun = payload.latestRun,
                totalAllTimeDownloads = totalDownloads,
                errorMessage = payload.errorMessage
            )
        }
    }

    fun verifyOwnerToken(token: String) {
        sound.playClick()
        viewModelScope.launch {
            _adminState.value = _adminState.value.copy(dispatchMessage = "Verifying owner identity...")
            val result = GitHubReleasesApiClient.verifyOwnerToken(token)
            result.onSuccess { login ->
                sessionOwnerToken = token.trim()
                _adminState.value = _adminState.value.copy(
                    isOwnerVerified = true,
                    verifiedLogin = login,
                    dispatchMessage = "Owner verified for this session."
                )
            }.onFailure { err ->
                sessionOwnerToken = null
                _adminState.value = _adminState.value.copy(
                    isOwnerVerified = false,
                    verifiedLogin = null,
                    dispatchMessage = err.message ?: "Verification failed."
                )
            }
        }
    }

    fun lockOwnerSession() {
        sound.playClick()
        sessionOwnerToken = null
        _adminState.value = _adminState.value.copy(
            isOwnerVerified = false,
            verifiedLogin = null,
            dispatchMessage = "Owner session locked & token cleared."
        )
    }

    fun dispatchReleaseBuild(releaseNotes: String, mandatory: Boolean) {
        val token = sessionOwnerToken
        if (token.isNullOrBlank()) {
            _adminState.value = _adminState.value.copy(dispatchMessage = "Verify owner session first.")
            return
        }
        sound.playConfirm()
        viewModelScope.launch {
            _adminState.value = _adminState.value.copy(isDispatching = true, dispatchMessage = "Triggering GitHub Actions...")
            val res = GitHubReleasesApiClient.triggerReleaseWorkflow(
                token = token,
                branch = "release",
                releaseNotes = releaseNotes,
                mandatory = mandatory
            )
            res.onSuccess { msg ->
                _adminState.value = _adminState.value.copy(isDispatching = false, dispatchMessage = msg)
                refreshAdminStatus()
            }.onFailure { err ->
                _adminState.value = _adminState.value.copy(
                    isDispatching = false,
                    dispatchMessage = err.message ?: "Dispatch failed."
                )
            }
        }
    }

    override fun onCleared() {
        sessionOwnerToken = null
        monitor.stopFrameMonitoring("main_app")
        sound.release()
        super.onCleared()
    }
}
