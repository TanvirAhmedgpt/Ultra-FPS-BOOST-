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
import com.example.engine.PerformanceEngine
import com.example.engine.PermissionHelper
import com.example.engine.UpdateChecker
import com.example.model.BoostReport
import com.example.model.DetectedGame
import com.example.model.DeviceProfile
import com.example.model.LanguageMode
import com.example.model.LiveTelemetry
import com.example.model.OptimizationStep
import com.example.model.PermissionItem
import com.example.model.PermissionKey
import com.example.model.UpdateCheckState
import com.example.service.FloatingAssistantService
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
    val sound = container.soundEffects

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

    private val _telemetry = MutableStateFlow(monitor.captureTelemetry())
    val telemetry: StateFlow<LiveTelemetry> = _telemetry.asStateFlow()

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

    private val _isProbingPing = MutableStateFlow(false)
    val isProbingPing: StateFlow<Boolean> = _isProbingPing.asStateFlow()

    private var lastPingMs: Int? = null
    private var lastJitterMs: Int? = null
    private var lastNetworkStatus: String = "Tap probe"

    val assistantRunning: StateFlow<Boolean> = FloatingAssistantService.isRunning
    val assistantMinimized: StateFlow<Boolean> = FloatingAssistantService.isMinimized

    init {
        viewModelScope.launch {
            settings.collect { s ->
                sound.updateSettings(s.uiSoundsEnabled, s.bgMusicEnabled)
            }
        }
        monitor.startFrameMonitoring()
        startTelemetryPolling()
        scanGames()
    }

    private fun startTelemetryPolling() {
        viewModelScope.launch {
            while (isActive) {
                val snap = monitor.captureTelemetry(lastPingMs, lastJitterMs, lastNetworkStatus)
                _telemetry.value = snap
                _fpsHistory.value = (_fpsHistory.value + snap.appUiFps).takeLast(24)
                _ramHistory.value = (_ramHistory.value + snap.ramUsagePercent.toFloat()).takeLast(24)
                _tempHistory.value = (_tempHistory.value + snap.batteryTempCelsius).takeLast(24)
                delay(1500L)
            }
        }
    }

    fun refreshPermissions(context: Context = app) {
        _permissions.value = PermissionHelper.getAllPermissionItems(context)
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
        if (settings.value.autoStartAssistant && PermissionHelper.canDrawOverlays(context)) {
            FloatingAssistantService.start(
                context = context,
                gameName = game.appName,
                showEdgeHandle = settings.value.showEdgeHandle,
                startExpanded = true
            )
        }
        val launched = GameDetector.launchGame(context, game.packageName)
        if (launched) {
            sound.setGameActive(true)
            viewModelScope.launch {
                dao.recordGameLaunch(game.packageName, System.currentTimeMillis())
                scanGames()
            }
        }
        return launched
    }

    fun runUltraBoost() {
        if (_isBoosting.value) return
        sound.playBoostSweep()
        viewModelScope.launch {
            _isBoosting.value = true
            val targetName = _games.value.firstOrNull()?.appName ?: "Gaming Mode"
            val report = PerformanceEngine.runUltraBoost(
                context = app,
                monitor = monitor,
                profile = _deviceProfile.value,
                targetGameName = targetName,
                onStepUpdate = { steps -> _boostSteps.value = steps }
            )
            lastPingMs = report.afterPingMs
            _latestReport.value = report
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

    fun startAssistantOverlay(context: Context, startExpanded: Boolean = true) {
        sound.playConfirm()
        val targetGame = _games.value.firstOrNull()?.appName ?: "ULTRA FPS HUD"
        FloatingAssistantService.start(
            context = context,
            gameName = targetGame,
            showEdgeHandle = settings.value.showEdgeHandle,
            startExpanded = startExpanded
        )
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
        viewModelScope.launch { prefs.setAutoStartAssistant(enabled) }
    }

    fun setShowEdgeHandle(enabled: Boolean) {
        sound.playClick()
        viewModelScope.launch { prefs.setShowEdgeHandle(enabled) }
    }

    fun setThermalGuard(enabled: Boolean) {
        sound.playClick()
        viewModelScope.launch { prefs.setThermalSafetyGuard(enabled) }
    }

    fun saveAndCheckUpdates(manifestUrl: String) {
        sound.playClick()
        viewModelScope.launch {
            prefs.setUpdateManifestUrl(manifestUrl)
            _updateState.value = UpdateCheckState.Checking
            _updateState.value = UpdateChecker.checkForUpdates(manifestUrl)
        }
    }

    fun checkForUpdates() {
        sound.playClick()
        viewModelScope.launch {
            _updateState.value = UpdateCheckState.Checking
            _updateState.value = UpdateChecker.checkForUpdates(settings.value.updateManifestUrl)
        }
    }

    fun clearBoostHistory() {
        sound.playClick()
        viewModelScope.launch { dao.clearBoostSessions() }
    }

    override fun onCleared() {
        monitor.stopFrameMonitoring()
        sound.release()
        super.onCleared()
    }
}
