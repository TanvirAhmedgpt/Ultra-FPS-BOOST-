package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.UltraFpsApp
import com.example.engine.BoostController
import com.example.engine.DeviceTelemetryMonitor
import com.example.engine.GameDetector
import com.example.engine.PermissionHelper
import com.example.model.FloatingPanelMode
import com.example.model.ThermalLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

/**
 * Foreground overlay service providing the redesigned ULTRA FPS Floating Gaming HUD.
 *
 * KEY BEHAVIOR:
 * - X button closes ONLY the visible panel. Boost and this background service KEEP RUNNING.
 * - Minimize turns the panel into a draggable circular bubble with saved position.
 * - Tapping the bubble reopens the full Gaming HUD panel.
 * - Hide completely hides panel & bubble WITHOUT stopping Boost or background monitoring.
 * - Only ACTION_STOP_SERVICE explicitly shuts down the service.
 */
class FloatingAssistantService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var windowManager: WindowManager? = null
    private var telemetryMonitor: DeviceTelemetryMonitor? = null
    private var boostController: BoostController? = null

    private var panelRefs: HudPanelRefs? = null
    private var bubbleRefs: HudBubbleRefs? = null
    private var edgeBarRefs: HudEdgeBarRefs? = null
    private var welcomeBannerView: android.view.View? = null
    private var welcomeBannerHideJob: Job? = null
    private var crosshairView: FloatingCrosshairView? = null
    private var fireZoneGuideView: FloatingFireZoneGuideView? = null
    private var panelParams: WindowManager.LayoutParams? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var edgeBarParams: WindowManager.LayoutParams? = null

    private var monitorJob: Job? = null
    private var latestPingText: String = "-- ms"
    private var trackedPackages: Set<String> = emptySet()

    private var savedBubbleX: Int = -1
    private var savedBubbleY: Int = -1
    private var savedPanelX: Int = -1
    private var savedPanelY: Int = -1
    private var autoStartAssistant: Boolean = true
    private var showEdgeHandle: Boolean = true
    private var autoDetectFreeFire: Boolean = true
    private var requestMaxRefreshRate: Boolean = true
    private var autoDndOnBoost: Boolean = true
    private var crosshairEnabled: Boolean = false
    private var crosshairStyle: com.example.model.CrosshairStyle = com.example.model.CrosshairStyle.CROSS
    private var crosshairColor: com.example.model.CrosshairColor = com.example.model.CrosshairColor.CYAN
    private var dragGuideEnabled: Boolean = false
    private var dragGuideHeightDp: Int = 88
    private var headMarkerEnabled: Boolean = true
    private var fireButtonGuideEnabled: Boolean = false
    private var fireGuideX: Int = -1
    private var fireGuideY: Int = -1
    private var fireGuideLocked: Boolean = false
    private var fireGuideScalePct: Int = 44
    private var fireGuidePosLoaded: Boolean = false
    private var fireZoneGuideParams: WindowManager.LayoutParams? = null
    private var fireZoneGuideLastLocked: Boolean? = null
    private var weaponClass: com.example.model.WeaponClass = com.example.model.WeaponClass.ALL_ROUND
    private var headshotFeel: com.example.model.HeadshotFeel = com.example.model.HeadshotFeel.PRO
    private var crosshairScale: Int = 100
    private var crosshairAlpha: Int = 90
    private var crosshairOffsetYDp: Int = 0
    private var sensiPreset: com.example.model.SensiPreset = com.example.model.SensiPreset.BALANCED
    private var autoApplySensiOnGame: Boolean = true
    private var customSensiBoostPct: Int = 4
    private var gameProfiles: Map<String, com.example.model.GameAutoProfile> = emptyMap()
    private var lastCrosshairLayoutKey: String = ""
    private var watcherPollMs: Long = 1200L
    private var positionsLoaded: Boolean = false
    private var languageMode: com.example.model.LanguageMode = com.example.model.LanguageMode.MIXED

    // Game Space watcher tracking state
    private var lastAutoDetectedGamePkg: String? = null
    private var noGamePollCount: Int = 0
    private var autoActivatedByWatcher: Boolean = false
    private var edgeBarAutoShown: Boolean = false
    private var lastBannerShownPkg: String? = null
    private var lastBannerShownAtMs: Long = 0L

    // In-game match / zone stopwatch state
    private var matchTimerRunning: Boolean = false
    private var matchTimerBaseElapsedSec: Long = 0L
    private var matchTimerStartedAtMs: Long = 0L

    companion object {
        const val CHANNEL_ID = "ultra_fps_assistant_channel"
        const val NOTIFICATION_ID = 4102

        const val ACTION_START = "com.example.action.START_ASSISTANT"
        const val ACTION_EXPAND = "com.example.action.EXPAND_ASSISTANT"
        const val ACTION_MINIMIZE_BUBBLE = "com.example.action.MINIMIZE_ASSISTANT"
        const val ACTION_HIDE_PANEL = "com.example.action.HIDE_ASSISTANT"
        const val ACTION_RESTORE_PANEL = "com.example.action.RESTORE_ASSISTANT"
        const val ACTION_TOGGLE_BOOST = "com.example.action.TOGGLE_BOOST"
        const val ACTION_RESET_POSITION = "com.example.action.RESET_HUD_POSITION"
        const val ACTION_INSTANT_GAME_DETECTED = "com.example.action.INSTANT_GAME_DETECTED"
        const val ACTION_INSTANT_GAME_EXITED = "com.example.action.INSTANT_GAME_EXITED"
        const val ACTION_STOP_SERVICE = "com.example.action.STOP_ASSISTANT"

        const val EXTRA_GAME_NAME = "extra_game_name"
        const val EXTRA_GAME_PACKAGE = "extra_game_package"
        const val EXTRA_PANEL_MODE = "extra_panel_mode"
        const val EXTRA_ACTIVATE_BOOST = "extra_activate_boost"

        private const val FRAME_CONSUMER_ID = "floating_hud_service"

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        private val _isMinimized = MutableStateFlow(false)
        val isMinimized: StateFlow<Boolean> = _isMinimized.asStateFlow()

        private val _detectedActiveGame = MutableStateFlow<String?>(null)
        val detectedActiveGame: StateFlow<String?> = _detectedActiveGame.asStateFlow()

        fun start(
            context: Context,
            gameName: String? = null,
            gamePackage: String? = null,
            panelMode: FloatingPanelMode = FloatingPanelMode.EXPANDED,
            activateBoost: Boolean = false
        ) {
            val intent = Intent(context, FloatingAssistantService::class.java).apply {
                action = ACTION_START
                if (gameName != null) putExtra(EXTRA_GAME_NAME, gameName)
                if (gamePackage != null) putExtra(EXTRA_GAME_PACKAGE, gamePackage)
                putExtra(EXTRA_PANEL_MODE, panelMode.name)
                putExtra(EXTRA_ACTIVATE_BOOST, activateBoost)
            }
            dispatchServiceIntent(context, intent, startAsForeground = !_isRunning.value)
        }

        /**
         * Starts the silent background Game Space watcher so launching any game directly
         * from the phone home screen automatically triggers Boost + side edge bar.
         */
        fun startWatcher(context: Context) {
            if (_isRunning.value) return
            start(
                context = context,
                panelMode = FloatingPanelMode.HIDDEN,
                activateBoost = false
            )
        }

        fun onInstantGameWindowDetected(context: Context, packageName: String) {
            val intent = Intent(context, FloatingAssistantService::class.java).apply {
                action = ACTION_INSTANT_GAME_DETECTED
                putExtra(EXTRA_GAME_PACKAGE, packageName)
            }
            dispatchServiceIntent(context, intent, startAsForeground = !_isRunning.value)
        }

        fun onInstantGameWindowExited(context: Context) {
            if (!_isRunning.value) return
            val intent = Intent(context, FloatingAssistantService::class.java).apply {
                action = ACTION_INSTANT_GAME_EXITED
            }
            dispatchServiceIntent(context, intent, startAsForeground = false)
        }

        fun sendAction(context: Context, action: String) {
            if (!_isRunning.value && action != ACTION_START) {
                if (action == ACTION_EXPAND || action == ACTION_RESTORE_PANEL) {
                    start(context, panelMode = FloatingPanelMode.EXPANDED)
                } else if (action == ACTION_MINIMIZE_BUBBLE) {
                    start(context, panelMode = FloatingPanelMode.MINIMIZED_BUBBLE)
                }
                return
            }
            val intent = Intent(context, FloatingAssistantService::class.java).apply {
                this.action = action
            }
            dispatchServiceIntent(context, intent, startAsForeground = false)
        }

        fun stop(context: Context) {
            if (!_isRunning.value) return
            val intent = Intent(context, FloatingAssistantService::class.java).apply {
                action = ACTION_STOP_SERVICE
            }
            runCatching { context.startService(intent) }
        }

        private fun dispatchServiceIntent(context: Context, intent: Intent, startAsForeground: Boolean) {
            runCatching {
                if (startAsForeground && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val container = (application as UltraFpsApp).container
        telemetryMonitor = container.telemetryMonitor
        boostController = container.boostController
        trackedPackages = GameDetector.getKnownGamePackages()
        createNotificationChannel()

        scope.launch {
            val dbGames = runCatching { container.database.dao().getAllGamesOnce() }.getOrDefault(emptyList())
            val scanned = GameDetector.scanInstalledGames(this@FloatingAssistantService, dbGames)
            trackedPackages = (GameDetector.getKnownGamePackages() + scanned.map { it.packageName }).toSet()
        }

        // Compute adaptive polling interval once based on device RAM/CPU/Hz tier
        telemetryMonitor?.readDeviceProfile()?.let { prof ->
            watcherPollMs = com.example.engine.AdaptivePerformancePlanner.buildPlan(prof).watcherPollMs
        }

        scope.launch {
            container.preferences.settingsFlow.collect { s ->
                autoStartAssistant = s.autoStartAssistant
                showEdgeHandle = s.showEdgeHandle
                autoDetectFreeFire = s.autoDetectFreeFire
                requestMaxRefreshRate = s.requestMaxRefreshRate
                autoDndOnBoost = s.autoDndOnBoost
                crosshairEnabled = s.crosshairEnabled
                crosshairStyle = s.crosshairStyle
                crosshairColor = s.crosshairColor
                dragGuideEnabled = s.dragGuideEnabled
                dragGuideHeightDp = s.dragGuideHeightDp
                headMarkerEnabled = s.headMarkerEnabled
                fireButtonGuideEnabled = s.fireButtonGuideEnabled
                fireGuideLocked = s.fireGuideLocked
                fireGuideScalePct = s.fireGuideScalePct
                if (!fireGuidePosLoaded) {
                    fireGuideX = s.fireGuideX
                    fireGuideY = s.fireGuideY
                    fireGuidePosLoaded = true
                }
                weaponClass = s.weaponClass
                headshotFeel = s.headshotFeel
                crosshairScale = s.crosshairScale
                crosshairAlpha = s.crosshairAlpha
                crosshairOffsetYDp = s.crosshairOffsetYDp
                sensiPreset = s.sensiPreset
                autoApplySensiOnGame = s.autoApplySensiOnGame
                customSensiBoostPct = s.customSensiBoostPct
                gameProfiles = s.gameProfiles
                languageMode = s.languageMode
                if (!positionsLoaded) {
                    savedBubbleX = s.bubbleX
                    savedBubbleY = s.bubbleY
                    savedPanelX = s.panelX
                    savedPanelY = s.panelY
                    positionsLoaded = true
                }
                syncCrosshairVisibility(_detectedActiveGame.value)
                syncFireZoneGuideVisibility(_detectedActiveGame.value)
                refreshPanelUI()
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Always ensure foreground notification is up immediately to avoid ANR / crash
        startForeground(NOTIFICATION_ID, buildNotification())

        val appContainer = (application as UltraFpsApp).container
        val prefs = appContainer.preferences

        when (intent?.action) {
            ACTION_STOP_SERVICE -> {
                boostController?.setPanelMode(FloatingPanelMode.HIDDEN)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_MINIMIZE_BUBBLE -> {
                showBubble()
                updateNotification()
                return START_STICKY
            }
            ACTION_HIDE_PANEL -> {
                hideAllOverlayViewsKeepServiceAlive(showHintToast = false)
                updateNotification()
                return START_STICKY
            }
            ACTION_EXPAND, ACTION_RESTORE_PANEL -> {
                showExpandedPanel()
                updateNotification()
                return START_STICKY
            }
            ACTION_TOGGLE_BOOST -> {
                toggleBoostState()
                updateNotification()
                return START_STICKY
            }
            ACTION_INSTANT_GAME_DETECTED -> {
                _isRunning.value = true
                boostController?.setOverlayServiceActive(true)
                telemetryMonitor?.startFrameMonitoring(FRAME_CONSUMER_ID)
                val pkg = intent.getStringExtra(EXTRA_GAME_PACKAGE)
                if (pkg != null) {
                    trackedPackages = trackedPackages + pkg
                    scope.launch {
                        val s = prefs.settingsFlow.first()
                        autoStartAssistant = s.autoStartAssistant
                        showEdgeHandle = s.showEdgeHandle
                        autoDetectFreeFire = s.autoDetectFreeFire
                        requestMaxRefreshRate = s.requestMaxRefreshRate
                        autoDndOnBoost = s.autoDndOnBoost
                        sensiPreset = s.sensiPreset
                        autoApplySensiOnGame = s.autoApplySensiOnGame
                        customSensiBoostPct = s.customSensiBoostPct
                        gameProfiles = s.gameProfiles
                        if (autoStartAssistant) {
                            onGameEntered(pkg)
                        }
                    }
                }
                startTelemetryLoop()
                updateNotification()
                return START_STICKY
            }
            ACTION_INSTANT_GAME_EXITED -> {
                onGameExited()
                return START_STICKY
            }
            ACTION_RESET_POSITION -> {
                savedBubbleX = -1
                savedBubbleY = -1
                savedPanelX = -1
                savedPanelY = -1
                fireGuideX = -1
                fireGuideY = -1
                fireGuideLocked = false
                fireZoneGuideLastLocked = null
                scope.launch {
                    prefs.resetFloatingPositions()
                    prefs.saveFireGuidePosition(-1, -1)
                    prefs.setFireGuideLocked(false)
                }
                if (panelRefs != null) {
                    panelParams?.let { p ->
                        p.x = defaultPanelX()
                        p.y = defaultPanelY()
                        runCatching { windowManager?.updateViewLayout(panelRefs?.root, p) }
                    }
                }
                if (bubbleRefs != null) {
                    bubbleParams?.let { b ->
                        b.x = defaultBubbleX()
                        b.y = defaultBubbleY()
                        runCatching { windowManager?.updateViewLayout(bubbleRefs?.root, b) }
                    }
                }
                if (fireZoneGuideView != null) {
                    removeFireZoneGuideView()
                    syncFireZoneGuideVisibility(_detectedActiveGame.value)
                }
                Toast.makeText(this, "HUD & Calibrator position reset", Toast.LENGTH_SHORT).show()
                return START_STICKY
            }
        }

        val gameName = intent?.getStringExtra(EXTRA_GAME_NAME)
        val gamePkg = intent?.getStringExtra(EXTRA_GAME_PACKAGE)
        val activateBoost = intent?.getBooleanExtra(EXTRA_ACTIVATE_BOOST, false) ?: false
        val desiredMode = intent?.getStringExtra(EXTRA_PANEL_MODE)?.let {
            runCatching { FloatingPanelMode.valueOf(it) }.getOrNull()
        } ?: FloatingPanelMode.EXPANDED

        if (activateBoost || (gamePkg != null && GameDetector.isFreeFirePackage(gamePkg))) {
            boostController?.turnBoostOn(
                targetGamePackage = gamePkg,
                targetGameName = gameName,
                requestMaxRefreshRate = requestMaxRefreshRate,
                autoDndOnBoost = autoDndOnBoost,
                autoDetectFreeFire = autoDetectFreeFire,
                initialPanelMode = desiredMode
            )
        } else {
            boostController?.setPanelMode(desiredMode)
        }

        _isRunning.value = true
        boostController?.setOverlayServiceActive(true)
        telemetryMonitor?.startFrameMonitoring(FRAME_CONSUMER_ID)

        if (!PermissionHelper.canDrawOverlays(this)) {
            // Keep Boost & background monitoring running even if overlay isn't granted!
            boostController?.setPanelMode(FloatingPanelMode.HIDDEN)
            updateNotification()
            startTelemetryLoop()
            return START_STICKY
        }

        when (desiredMode) {
            FloatingPanelMode.EXPANDED -> showExpandedPanel()
            FloatingPanelMode.MINIMIZED_BUBBLE -> showBubble()
            FloatingPanelMode.HIDDEN -> hideAllOverlayViewsKeepServiceAlive(showHintToast = false)
        }

        updateNotification()
        startTelemetryLoop()
        return START_STICKY
    }

    private fun overlayType(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
    }

    private fun dp(value: Int): Int = FloatingHudViews.dp(this, value)

    private fun screenWidth(): Int = resources.displayMetrics.widthPixels.coerceAtLeast(320)
    private fun screenHeight(): Int = resources.displayMetrics.heightPixels.coerceAtLeast(480)

    private fun defaultPanelX(): Int = (screenWidth() - dp(244)).coerceAtLeast(dp(8))
    private fun defaultPanelY(): Int = dp(110)

    private fun defaultBubbleX(): Int = (screenWidth() - dp(68)).coerceAtLeast(dp(8))
    private fun defaultBubbleY(): Int = (screenHeight() / 3).coerceAtLeast(dp(80))

    private fun applyRefreshRatePreference(params: WindowManager.LayoutParams) {
        val isBoostOn = boostController?.state?.value?.isBoostActive == true
        val wantMax = isBoostOn && requestMaxRefreshRate
        if (wantMax) {
            val best = telemetryMonitor?.getHighestRefreshRateMode()
            if (best != null) {
                params.preferredDisplayModeId = best.modeId
                params.preferredRefreshRate = best.refreshRate
            } else {
                params.preferredRefreshRate = telemetryMonitor?.getSupportedRefreshRates()?.maxOrNull() ?: 60f
            }
        } else {
            params.preferredDisplayModeId = 0
            params.preferredRefreshRate = 0f
        }
        // Keep screen awake cleanly only while Boost is ON
        if (isBoostOn) {
            params.flags = params.flags or WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        } else {
            params.flags = params.flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON.inv()
        }
    }

    private fun showExpandedPanel() {
        if (!PermissionHelper.canDrawOverlays(this)) return

        removeBubbleView()
        removeEdgeBarView()
        edgeBarAutoShown = false
        _isMinimized.value = false
        boostController?.setPanelMode(FloatingPanelMode.EXPANDED)

        panelRefs?.let { existing ->
            refreshPanelUI()
            panelParams?.let { p ->
                applyRefreshRatePreference(p)
                runCatching { windowManager?.updateViewLayout(existing.root, p) }
            }
            return
        }

        val refs = FloatingHudViews.buildExpandedPanel(
            context = this,
            onMinimize = { showBubble() },
            onHide = {
                hideAllOverlayViewsKeepServiceAlive(showHintToast = true)
            },
            onClosePanelOnly = {
                // X closes ONLY the visible panel — Boost & background service KEEP RUNNING!
                hideAllOverlayViewsKeepServiceAlive(showHintToast = true)
            },
            onToggleTimer = {
                if (matchTimerRunning) {
                    matchTimerBaseElapsedSec += ((System.currentTimeMillis() - matchTimerStartedAtMs) / 1000L).coerceAtLeast(0L)
                    matchTimerRunning = false
                } else {
                    matchTimerStartedAtMs = System.currentTimeMillis()
                    matchTimerRunning = true
                }
                refreshPanelUI()
            },
            onResetTimer = {
                matchTimerRunning = false
                matchTimerBaseElapsedSec = 0L
                matchTimerStartedAtMs = 0L
                Toast.makeText(this, "Match timer reset", Toast.LENGTH_SHORT).show()
                refreshPanelUI()
            },
            onToggleBoost = { toggleBoostState() },
            onTrim = {
                System.gc()
                val snap = telemetryMonitor?.captureTelemetry()
                refsSafeUpdateProfile("Trim done • ${snap?.availableRamMb ?: "--"} MB free")
                refreshPanelUI()
            },
            onPing = {
                refsSafeUpdatePing("...")
                scope.launch {
                    val res = telemetryMonitor?.measureNetworkLatency(samples = 2)
                    latestPingText = res?.avgPingMs?.let { "${it}ms" } ?: "Offline"
                    refsSafeUpdatePing(latestPingText)
                }
            },
            onToggleDnd = {
                if (!PermissionHelper.hasDndPolicyAccess(this)) {
                    Toast.makeText(this, "Grant DND access in Permissions first", Toast.LENGTH_SHORT).show()
                } else {
                    val isNowOn = boostController?.toggleManualDnd() == true
                    val msg = if (isNowOn) {
                        "DND ON (Repeat/Starred calls allowed)"
                    } else {
                        "DND OFF • All calls ring normally"
                    }
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                    refreshPanelUI()
                }
            },
            onToggleAim = {
                val next = !crosshairEnabled
                crosshairEnabled = next
                scope.launch { (application as UltraFpsApp).container.preferences.setCrosshairEnabled(next) }
                syncCrosshairVisibility(_detectedActiveGame.value)
                Toast.makeText(this, if (next) "Headshot Aim ON (Free Fire)" else "Visual Aim OFF", Toast.LENGTH_SHORT).show()
                refreshPanelUI()
            },
            onToggleRail = {
                val nextRail = !dragGuideEnabled
                dragGuideEnabled = nextRail
                if (nextRail && !crosshairEnabled) {
                    crosshairEnabled = true
                    scope.launch { (application as UltraFpsApp).container.preferences.setCrosshairEnabled(true) }
                }
                scope.launch { (application as UltraFpsApp).container.preferences.setDragGuideEnabled(nextRail) }
                syncCrosshairVisibility(_detectedActiveGame.value)
                Toast.makeText(this, if (nextRail) "Drag-Head Rail ON" else "Drag Rail OFF", Toast.LENGTH_SHORT).show()
                refreshPanelUI()
            },
            onToggleFireCal = {
                val nextCal = !fireButtonGuideEnabled
                fireButtonGuideEnabled = nextCal
                if (nextCal && fireGuideLocked && fireGuideX < 0) {
                    fireGuideLocked = false
                }
                scope.launch {
                    val prefsRepo = (application as UltraFpsApp).container.preferences
                    prefsRepo.setFireButtonGuideEnabled(nextCal)
                    if (nextCal && fireGuideX < 0) {
                        prefsRepo.setFireGuideLocked(false)
                    }
                }
                syncFireZoneGuideVisibility(_detectedActiveGame.value)
                Toast.makeText(
                    this,
                    if (nextCal) {
                        if (fireGuideLocked) "Fire Guide ON (Locked)" else "Drag circle to Fire Button, then tap LOCK"
                    } else {
                        "Fire-Button Calibrator OFF"
                    },
                    Toast.LENGTH_SHORT
                ).show()
                refreshPanelUI()
            },
            onToggleFireCalLock = {
                val nextLocked = !fireGuideLocked
                fireGuideLocked = nextLocked
                scope.launch {
                    (application as UltraFpsApp).container.preferences.setFireGuideLocked(nextLocked)
                }
                syncFireZoneGuideVisibility(_detectedActiveGame.value)
                Toast.makeText(
                    this,
                    if (nextLocked) "Fire Guide LOCKED • Touches pass through" else "UNLOCKED • Drag ring onto Fire Button",
                    Toast.LENGTH_SHORT
                ).show()
                refreshPanelUI()
            },
            onAdjustFireCalSize = { delta ->
                val nextSize = (fireGuideScalePct + delta).coerceIn(35, 65)
                fireGuideScalePct = nextSize
                scope.launch {
                    (application as UltraFpsApp).container.preferences.setFireGuideScalePct(nextSize)
                }
                fireZoneGuideView?.updateState(nextSize, fireGuideLocked, weaponClass)
                refreshPanelUI()
            },
            onSelectWeapon = { selectedWeapon ->
                weaponClass = selectedWeapon
                val prof = telemetryMonitor?.readDeviceProfile()
                val swDp = resources.configuration.smallestScreenWidthDp
                val plan = if (prof != null) {
                    com.example.engine.WeaponSensiEngine.calculate(prof, selectedWeapon, headshotFeel, swDp)
                } else {
                    com.example.engine.WeaponSensiEngine.calculate(6_000L, 60f, selectedWeapon, headshotFeel, swDp)
                }
                sensiPreset = plan.recommendedPreset
                customSensiBoostPct = plan.recommendedBoostPct
                val updateGuideSize = !fireGuideLocked
                if (updateGuideSize) {
                    fireGuideScalePct = plan.fireButtonSizePct.coerceIn(35, 65)
                }
                val app = application as UltraFpsApp
                scope.launch {
                    app.container.preferences.setWeaponClass(selectedWeapon)
                    app.container.preferences.setSensiPreset(plan.recommendedPreset)
                    app.container.preferences.setCustomSensiBoostPct(plan.recommendedBoostPct)
                    if (updateGuideSize) {
                        app.container.preferences.setFireGuideScalePct(fireGuideScalePct)
                    }
                    app.container.sensiManager.applySensiPreset(
                        preset = plan.recommendedPreset,
                        customBoostPct = plan.recommendedBoostPct,
                        targetGamePackage = _detectedActiveGame.value,
                        maxHzValue = prof?.maxSupportedRefreshRateHz ?: 60f
                    )
                    Toast.makeText(
                        this@FloatingAssistantService,
                        "${selectedWeapon.shortCode}: Set GEN ${plan.general} • RED ${plan.redDot} in Free Fire",
                        Toast.LENGTH_SHORT
                    ).show()
                    crosshairView?.updateConfig(
                        crosshairStyle, crosshairColor, dragGuideEnabled, dragGuideHeightDp,
                        headMarkerEnabled, crosshairScale, crosshairAlpha, weaponClass
                    )
                    fireZoneGuideView?.updateState(fireGuideScalePct, fireGuideLocked, weaponClass)
                    refreshPanelUI()
                    refreshBubbleUI()
                }
            },
            onSelectFeel = { selectedFeel ->
                headshotFeel = selectedFeel
                val prof = telemetryMonitor?.readDeviceProfile()
                val swDp = resources.configuration.smallestScreenWidthDp
                val plan = if (prof != null) {
                    com.example.engine.WeaponSensiEngine.calculate(prof, weaponClass, selectedFeel, swDp)
                } else {
                    com.example.engine.WeaponSensiEngine.calculate(6_000L, 60f, weaponClass, selectedFeel, swDp)
                }
                sensiPreset = plan.recommendedPreset
                customSensiBoostPct = plan.recommendedBoostPct
                val app = application as UltraFpsApp
                scope.launch {
                    app.container.preferences.setHeadshotFeel(selectedFeel)
                    app.container.preferences.setSensiPreset(plan.recommendedPreset)
                    app.container.preferences.setCustomSensiBoostPct(plan.recommendedBoostPct)
                    app.container.sensiManager.applySensiPreset(
                        preset = plan.recommendedPreset,
                        customBoostPct = plan.recommendedBoostPct,
                        targetGamePackage = _detectedActiveGame.value,
                        maxHzValue = prof?.maxSupportedRefreshRateHz ?: 60f
                    )
                    val feelMsg = if (languageMode == com.example.model.LanguageMode.ENGLISH) {
                        "${selectedFeel.shortCode}: ${selectedFeel.hintEn} • GEN ${plan.general}"
                    } else {
                        "${selectedFeel.labelBn}: ${selectedFeel.hintBn} • জেনারেল ${plan.general}"
                    }
                    Toast.makeText(
                        this@FloatingAssistantService,
                        feelMsg,
                        Toast.LENGTH_SHORT
                    ).show()
                    refreshPanelUI()
                    refreshBubbleUI()
                }
            },
            onCopySensi = {
                val prof = telemetryMonitor?.readDeviceProfile()
                val swDp = resources.configuration.smallestScreenWidthDp
                val basePlan = if (prof != null) {
                    com.example.engine.WeaponSensiEngine.calculate(prof, weaponClass, headshotFeel, swDp)
                } else {
                    com.example.engine.WeaponSensiEngine.calculate(6_000L, 60f, weaponClass, headshotFeel, swDp)
                }
                val balanced = com.example.engine.WeaponSensiEngine.adjustForManualDpi(basePlan, customSensiBoostPct)
                val text = com.example.engine.WeaponSensiEngine.formatForClipboard(
                    balanced, headshotFeel, prof?.model ?: "Device"
                )
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                cm.setPrimaryClip(android.content.ClipData.newPlainText("ULTRA FPS Sensitivity", text))
                Toast.makeText(
                    this,
                    "Copied! Enter in Free Fire → Settings → Sensitivity",
                    Toast.LENGTH_LONG
                ).show()
            },
            onCycleSensi = {
                val nextPreset = sensiPreset.next()
                sensiPreset = nextPreset
                customSensiBoostPct = nextPreset.defaultBoostPct
                val app = application as UltraFpsApp
                scope.launch {
                    app.container.preferences.setSensiPreset(nextPreset)
                    if (nextPreset == com.example.model.SensiPreset.OFF) {
                        app.container.sensiManager.restoreOriginalSystemSensi()
                        Toast.makeText(this@FloatingAssistantService, "Sensi OFF • Original DPI restored", Toast.LENGTH_SHORT).show()
                    } else {
                        val applied = app.container.sensiManager.applySensiPreset(
                            preset = nextPreset,
                            customBoostPct = nextPreset.defaultBoostPct,
                            targetGamePackage = _detectedActiveGame.value
                        )
                        val msg = if (applied) {
                            "Sensi: ${nextPreset.labelEn} (+${nextPreset.defaultBoostPct}%)"
                        } else {
                            "Sensi: ${nextPreset.labelEn} saved • Tap DPI +/- anytime"
                        }
                        Toast.makeText(this@FloatingAssistantService, msg, Toast.LENGTH_SHORT).show()
                    }
                    refreshPanelUI()
                    refreshBubbleUI()
                }
            },
            onDpiMinus = { adjustDpiFromHud(-2) },
            onDpiPlus = { adjustDpiFromHud(2) },
            onDpiReset = { resetDpiFromHud() },
            onOpenApp = {
                val intent = Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                runCatching { startActivity(intent) }
                showBubble()
            }
        )

        val panelWidth = dp(248)
        val startX = if (savedPanelX >= 0) savedPanelX.coerceIn(0, (screenWidth() - panelWidth).coerceAtLeast(0)) else defaultPanelX()
        val startY = if (savedPanelY >= 0) savedPanelY.coerceIn(dp(24), (screenHeight() - dp(180)).coerceAtLeast(dp(24))) else defaultPanelY()

        val params = WindowManager.LayoutParams(
            panelWidth,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = startX
            y = startY
        }
        applyRefreshRatePreference(params)

        // Smooth full-screen drag anywhere + persist position
        var initX = 0
        var initY = 0
        var rawDownX = 0f
        var rawDownY = 0f
        var dragged = false
        refs.root.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initX = params.x
                    initY = params.y
                    rawDownX = event.rawX
                    rawDownY = event.rawY
                    dragged = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - rawDownX
                    val dy = event.rawY - rawDownY
                    if (abs(dx) > 6f || abs(dy) > 6f) dragged = true
                    params.x = (initX + dx).toInt().coerceIn(0, (screenWidth() - panelWidth).coerceAtLeast(0))
                    params.y = (initY + dy).toInt().coerceIn(dp(20), (screenHeight() - dp(120)).coerceAtLeast(dp(20)))
                    runCatching { windowManager?.updateViewLayout(refs.root, params) }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (dragged) {
                        savedPanelX = params.x
                        savedPanelY = params.y
                        scope.launch {
                            (application as UltraFpsApp).container.preferences.savePanelPosition(params.x, params.y)
                        }
                    }
                    true
                }
                else -> false
            }
        }

        // Smooth glass entrance animation
        refs.root.alpha = 0f
        refs.root.scaleX = 0.88f
        refs.root.scaleY = 0.88f

        panelRefs = refs
        panelParams = params
        runCatching {
            windowManager?.addView(refs.root, params)
            refs.root.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(220L)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }
        refreshPanelUI()
        syncFireZoneGuideVisibility(_detectedActiveGame.value)
        updateNotification()
    }

    private fun showBubble() {
        if (!PermissionHelper.canDrawOverlays(this)) return

        removePanelView()
        removeEdgeBarView()
        edgeBarAutoShown = false
        _isMinimized.value = true
        boostController?.setPanelMode(FloatingPanelMode.MINIMIZED_BUBBLE)

        bubbleRefs?.let { existing ->
            bubbleParams?.let { p ->
                applyRefreshRatePreference(p)
                runCatching { windowManager?.updateViewLayout(existing.root, p) }
            }
            refreshBubbleUI()
            return
        }

        val refs = FloatingHudViews.buildBubbleView(this)
        val bubbleSize = dp(58)
        val startX = if (savedBubbleX >= 0) savedBubbleX.coerceIn(0, (screenWidth() - bubbleSize).coerceAtLeast(0)) else defaultBubbleX()
        val startY = if (savedBubbleY >= 0) savedBubbleY.coerceIn(dp(24), (screenHeight() - bubbleSize - dp(24)).coerceAtLeast(dp(24))) else defaultBubbleY()

        val params = WindowManager.LayoutParams(
            bubbleSize,
            bubbleSize,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = startX
            y = startY
        }
        applyRefreshRatePreference(params)

        // Fully draggable ANYWHERE on screen + tap to expand + save last position!
        var initX = 0
        var initY = 0
        var rawDownX = 0f
        var rawDownY = 0f
        var moved = false
        refs.root.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initX = params.x
                    initY = params.y
                    rawDownX = event.rawX
                    rawDownY = event.rawY
                    moved = false
                    refs.root.animate().scaleX(0.94f).scaleY(0.94f).setDuration(80L).start()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - rawDownX
                    val dy = event.rawY - rawDownY
                    if (abs(dx) > 10f || abs(dy) > 10f) moved = true
                    params.x = (initX + dx).toInt().coerceIn(0, (screenWidth() - bubbleSize).coerceAtLeast(0))
                    params.y = (initY + dy).toInt().coerceIn(dp(24), (screenHeight() - bubbleSize - dp(24)).coerceAtLeast(dp(24)))
                    runCatching { windowManager?.updateViewLayout(refs.root, params) }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    refs.root.animate().scaleX(1f).scaleY(1f).setDuration(100L).start()
                    if (moved) {
                        savedBubbleX = params.x
                        savedBubbleY = params.y
                        scope.launch {
                            (application as UltraFpsApp).container.preferences.saveBubblePosition(params.x, params.y)
                        }
                    } else {
                        // Tapping the single Bubble opens the unified Pro HUD directly
                        showExpandedPanel()
                    }
                    true
                }
                else -> false
            }
        }

        refs.root.alpha = 0f
        refs.root.scaleX = 0.65f
        refs.root.scaleY = 0.65f

        bubbleRefs = refs
        bubbleParams = params
        runCatching {
            windowManager?.addView(refs.root, params)
            refs.root.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(200L)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }
        refreshBubbleUI()
        updateNotification()
    }

    /**
     * Hides ONLY visible overlay views (panel + bubble).
     * NEVER turns Boost OFF and NEVER stops this background service!
     */
    private fun hideAllOverlayViewsKeepServiceAlive(showHintToast: Boolean) {
        removePanelView()
        removeBubbleView()
        removeEdgeBarView()
        edgeBarAutoShown = false
        _isMinimized.value = false
        boostController?.setPanelMode(FloatingPanelMode.HIDDEN)
        updateNotification()
        if (showHintToast) {
            val isBoostOn = boostController?.state?.value?.isBoostActive == true
            val msg = if (isBoostOn) {
                "Panel hidden • Boost is still ON (Restore from app/notification)"
            } else {
                "Panel hidden • Restore anytime from ULTRA FPS app"
            }
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun toggleBoostState() {
        val bc = boostController ?: return
        if (bc.state.value.isBoostActive) {
            bc.turnBoostOff()
        } else {
            val activeGamePkg = _detectedActiveGame.value
            bc.turnBoostOn(
                targetGamePackage = activeGamePkg,
                targetGameName = activeGamePkg?.let { GameDetector.getGameDisplayName(it) },
                requestMaxRefreshRate = requestMaxRefreshRate,
                autoDndOnBoost = autoDndOnBoost,
                autoDetectFreeFire = autoDetectFreeFire,
                initialPanelMode = bc.state.value.panelMode
            )
        }
        panelParams?.let { p ->
            applyRefreshRatePreference(p)
            panelRefs?.root?.let { v -> runCatching { windowManager?.updateViewLayout(v, p) } }
        }
        bubbleParams?.let { p ->
            applyRefreshRatePreference(p)
            bubbleRefs?.root?.let { v -> runCatching { windowManager?.updateViewLayout(v, p) } }
        }
        refreshPanelUI()
        refreshBubbleUI()
        updateNotification()
    }

    private fun refsSafeUpdatePing(text: String) {
        panelRefs?.pingValue?.text = text
    }

    private fun refsSafeUpdateProfile(text: String) {
        panelRefs?.profileText?.text = text
    }

    private fun refreshPanelUI() {
        val refs = panelRefs ?: return
        val snap = telemetryMonitor?.captureTelemetry() ?: return
        val boost = boostController?.state?.value

        val boostActive = boost?.isBoostActive == true
        refs.profileText.text = boost?.activeProfileName ?: "Headshot Lock Ready"
        refs.fpsValue.text = if (snap.appUiFps > 0f) "${snap.appUiFps.toInt()}" else "--"
        refs.hzValue.text = "${snap.displayRefreshRateHz.toInt()}"
        refs.tempValue.text = "${snap.batteryTempCelsius.toInt()}°C"
        refs.pingValue.text = latestPingText

        // Update in-game match/zone stopwatch
        val totalElapsedSec = if (matchTimerRunning) {
            matchTimerBaseElapsedSec + ((System.currentTimeMillis() - matchTimerStartedAtMs) / 1000L).coerceAtLeast(0L)
        } else {
            matchTimerBaseElapsedSec
        }
        val mm = totalElapsedSec / 60L
        val ss = totalElapsedSec % 60L
        FloatingHudViews.styleTimerButton(
            refs.timerButton,
            this,
            String.format(Locale.US, "%02d:%02d", mm, ss),
            matchTimerRunning
        )

        // Update calibrated Free Fire 0-200 Weapon Sensi readout balanced to manual DPI %
        val prof = telemetryMonitor?.readDeviceProfile()
        val swDp = resources.configuration.smallestScreenWidthDp
        val basePlan = if (prof != null) {
            com.example.engine.WeaponSensiEngine.calculate(prof, weaponClass, headshotFeel, swDp)
        } else {
            com.example.engine.WeaponSensiEngine.calculate(6_000L, snap.maxRefreshRateHz, weaponClass, headshotFeel, swDp)
        }
        val activeDpiBoostForBalance = if (sensiPreset == com.example.model.SensiPreset.OFF) 0 else customSensiBoostPct
        val weaponPlan = com.example.engine.WeaponSensiEngine.adjustForManualDpi(basePlan, activeDpiBoostForBalance)
        FloatingHudViews.applyLanguage(refs, languageMode)
        FloatingHudViews.styleWeaponButtons(this, refs.weaponButtons, weaponClass)
        FloatingHudViews.styleFeelButtons(this, refs.feelButtons, headshotFeel)
        refs.weaponSensiRow1Text.text = "GEN ${weaponPlan.general} • RED ${weaponPlan.redDot} • 2X ${weaponPlan.scope2x}"
        refs.weaponSensiRow2Text.text = "4X ${weaponPlan.scope4x} • SNP ${weaponPlan.sniperScope} • FIRE ${weaponPlan.fireButtonSizePct}%"
        refs.weaponTipText.text = if (languageMode == com.example.model.LanguageMode.ENGLISH) {
            weaponPlan.quickTipEn
        } else {
            weaponPlan.quickTipBn
        }

        // Show Fire-Button Calibrator Drag/Lock + Size deck when CAL is active
        refs.calControlsRow.visibility = if (fireButtonGuideEnabled) android.view.View.VISIBLE else android.view.View.GONE
        FloatingHudViews.styleCalLockButton(refs.calLockButton, this, fireGuideLocked)
        refs.calSizeText.text = "${fireGuideScalePct}%"

        FloatingHudViews.styleBoostButton(refs.boostToggleButton, this, boostActive)
        val dndOn = boost?.autoDndApplied == true
        FloatingHudViews.styleQuickToggle(refs.aimQuickButton, this, "AIM", crosshairEnabled, FloatingHudViews.COLOR_CYAN)
        FloatingHudViews.styleQuickToggle(refs.railQuickButton, this, "RAIL", dragGuideEnabled, FloatingHudViews.COLOR_EMERALD)
        FloatingHudViews.styleQuickToggle(refs.calQuickButton, this, "CAL", fireButtonGuideEnabled, FloatingHudViews.COLOR_AMBER)
        val sensiActive = sensiPreset != com.example.model.SensiPreset.OFF
        FloatingHudViews.styleQuickToggle(
            button = refs.sensiQuickButton,
            context = this,
            label = if (sensiActive) sensiPreset.shortCode else "SEN",
            isActive = sensiActive,
            activeHex = FloatingHudViews.COLOR_PURPLE
        )
        FloatingHudViews.styleQuickToggle(refs.dndQuickButton, this, "DND", dndOn, FloatingHudViews.COLOR_AMBER)

        val app = application as UltraFpsApp
        val sState = app.container.sensiManager.state.value
        val activeDpi = com.example.engine.SensiMath.computeSafeGamingDensity(sState.baseDensityDpi, customSensiBoostPct)
        refs.dpiReadoutText.text = if (sensiPreset == com.example.model.SensiPreset.OFF || customSensiBoostPct == 0) {
            "OFF (${sState.baseDensityDpi})"
        } else {
            "+${customSensiBoostPct}% • $activeDpi"
        }

        val borderColor = when {
            snap.batteryTempCelsius >= 42f ||
                snap.thermalLevel == ThermalLevel.SEVERE ||
                snap.thermalLevel == ThermalLevel.CRITICAL -> Color.parseColor(FloatingHudViews.COLOR_CRIMSON)
            snap.batteryTempCelsius >= 39f ||
                snap.thermalLevel == ThermalLevel.MODERATE ||
                snap.isPowerSaveMode -> Color.parseColor(FloatingHudViews.COLOR_AMBER)
            boostActive -> Color.parseColor("#8800E676")
            else -> Color.parseColor(FloatingHudViews.COLOR_SPECULAR_RIM)
        }
        refs.background.setStroke(dp(1), borderColor)
        (refs.statusDot.background as? GradientDrawable)?.setColor(
            Color.parseColor(if (boostActive) FloatingHudViews.COLOR_EMERALD else FloatingHudViews.COLOR_TEXT_SECONDARY)
        )
    }

    private fun refreshBubbleUI() {
        val refs = bubbleRefs ?: return
        val snap = telemetryMonitor?.captureTelemetry()
        val boostActive = boostController?.state?.value?.isBoostActive == true
        refs.labelText.text = if (snap != null && snap.appUiFps > 0f) "${snap.appUiFps.toInt()}" else "PRO"
        refs.subText.text = if (customSensiBoostPct > 0 && sensiPreset != com.example.model.SensiPreset.OFF) {
            "+${customSensiBoostPct}%"
        } else {
            "${snap?.displayRefreshRateHz?.toInt() ?: 60}Hz"
        }
        val ringColor = when {
            (snap?.batteryTempCelsius ?: 0f) >= 42f || snap?.thermalLevel == ThermalLevel.CRITICAL -> FloatingHudViews.COLOR_CRIMSON
            snap?.isPowerSaveMode == true || snap?.thermalLevel == ThermalLevel.MODERATE -> FloatingHudViews.COLOR_AMBER
            boostActive -> FloatingHudViews.COLOR_EMERALD
            else -> FloatingHudViews.COLOR_CYAN
        }
        refs.background.setStroke(dp(2), Color.parseColor(ringColor))
        (refs.statusDot.background as? GradientDrawable)?.setColor(
            Color.parseColor(if (boostActive) FloatingHudViews.COLOR_EMERALD else FloatingHudViews.COLOR_TEXT_SECONDARY)
        )
    }

    private fun adjustDpiFromHud(deltaPct: Int) {
        val nextPct = (customSensiBoostPct + deltaPct).coerceIn(0, com.example.engine.SensiMath.MAX_BOOST_PERCENT)
        customSensiBoostPct = nextPct
        val nextPreset = when {
            nextPct == 0 -> com.example.model.SensiPreset.OFF
            nextPct <= 5 -> com.example.model.SensiPreset.BALANCED
            nextPct <= 10 -> com.example.model.SensiPreset.FAST_DRAG
            else -> com.example.model.SensiPreset.ULTRA_SENSI
        }
        sensiPreset = nextPreset
        val app = application as UltraFpsApp
        scope.launch {
            app.container.preferences.setSensiPreset(nextPreset)
            app.container.preferences.setCustomSensiBoostPct(nextPct)
            if (nextPct == 0) {
                app.container.sensiManager.restoreOriginalSystemSensi()
                Toast.makeText(this@FloatingAssistantService, "DPI Reset (0%)", Toast.LENGTH_SHORT).show()
            } else {
                val applied = app.container.sensiManager.applySensiPreset(
                    preset = nextPreset,
                    customBoostPct = nextPct,
                    targetGamePackage = _detectedActiveGame.value
                )
                val targetDpi = com.example.engine.SensiMath.computeSafeGamingDensity(
                    app.container.sensiManager.state.value.baseDensityDpi,
                    nextPct
                )
                val msg = if (applied) {
                    "DPI +${nextPct}% ($targetDpi)"
                } else {
                    "Saved +${nextPct}% • Connect Shizuku in Guide for system DPI"
                }
                Toast.makeText(this@FloatingAssistantService, msg, Toast.LENGTH_SHORT).show()
            }
            refreshPanelUI()
            refreshBubbleUI()
        }
    }

    private fun resetDpiFromHud() {
        customSensiBoostPct = 0
        sensiPreset = com.example.model.SensiPreset.OFF
        val app = application as UltraFpsApp
        scope.launch {
            app.container.preferences.setSensiPreset(com.example.model.SensiPreset.OFF)
            app.container.preferences.setCustomSensiBoostPct(0)
            app.container.sensiManager.restoreOriginalSystemSensi(forceResetDensity = true)
            Toast.makeText(this@FloatingAssistantService, "Original DPI & Speed Restored", Toast.LENGTH_SHORT).show()
            refreshPanelUI()
            refreshBubbleUI()
        }
    }

    private fun startTelemetryLoop() {
        if (monitorJob?.isActive == true) return
        monitorJob = scope.launch {
            while (isActive) {
                if (panelRefs != null) refreshPanelUI()
                if (bubbleRefs != null) refreshBubbleUI()

                // Foreground Game Space Watcher: safe state machine that NEVER drops during >60s matches
                when (val fg = GameDetector.detectForegroundStatus(this@FloatingAssistantService, trackedPackages)) {
                    is GameDetector.ForegroundResult.ActiveGame -> {
                        onGameEntered(fg.packageName)
                    }
                    is GameDetector.ForegroundResult.OtherApp -> {
                        noGamePollCount++
                        if (lastAutoDetectedGamePkg != null && noGamePollCount >= 5) {
                            onGameExited()
                        }
                    }
                    GameDetector.ForegroundResult.Indeterminate -> {
                        // Do NOT assume the player exited while inside a continuous match!
                    }
                }

                delay(watcherPollMs)
            }
        }
    }

    private fun onGameEntered(activePkg: String) {
        val app = application as UltraFpsApp
        noGamePollCount = 0
        val isNewGameEntry = lastAutoDetectedGamePkg != activePkg
        lastAutoDetectedGamePkg = activePkg
        app.container.soundEffects.setGameActive(true)
        _detectedActiveGame.value = activePkg

        if (isNewGameEntry && autoStartAssistant) {
            val savedProfile = gameProfiles[activePkg]?.takeIf { it.enabled }
            val maxHz = telemetryMonitor?.readDeviceProfile()?.maxSupportedRefreshRateHz ?: 60f
            val wantMaxHz = savedProfile?.lockMaxHz ?: requestMaxRefreshRate
            val wasBoostAlreadyOn = boostController?.state?.value?.isBoostActive == true
            boostController?.onForegroundGameDetected(
                packageName = activePkg,
                autoDetectFreeFire = autoDetectFreeFire,
                requestMaxRefreshRate = wantMaxHz,
                autoDndOnBoost = autoDndOnBoost,
                autoBoostAnyGame = true
            )
            if (!wasBoostAlreadyOn) {
                autoActivatedByWatcher = true
            }
            if (savedProfile != null) {
                weaponClass = savedProfile.weaponClass
                headshotFeel = savedProfile.headshotFeel
                sensiPreset = savedProfile.sensiPreset
                customSensiBoostPct = savedProfile.customBoostPct
                crosshairEnabled = savedProfile.crosshairEnabled
                scope.launch {
                    app.container.preferences.setWeaponClass(savedProfile.weaponClass)
                    app.container.preferences.setHeadshotFeel(savedProfile.headshotFeel)
                    app.container.preferences.setSensiPreset(savedProfile.sensiPreset)
                    app.container.preferences.setCustomSensiBoostPct(savedProfile.customBoostPct)
                    app.container.preferences.setCrosshairEnabled(savedProfile.crosshairEnabled)
                    app.container.sensiManager.applySensiPreset(
                        preset = savedProfile.sensiPreset,
                        customBoostPct = savedProfile.customBoostPct,
                        targetGamePackage = activePkg,
                        lockMaxHz = savedProfile.lockMaxHz,
                        maxHzValue = maxHz,
                        reduceAnimations = savedProfile.reduceAnimations,
                        forceGameMode = true
                    )
                }
            } else if (autoApplySensiOnGame && sensiPreset != com.example.model.SensiPreset.OFF) {
                val sensiState = app.container.sensiManager.state.value
                val expectedDpi = com.example.engine.SensiMath.computeSafeGamingDensity(
                    sensiState.baseDensityDpi,
                    customSensiBoostPct
                )
                // Only apply once per session or if not yet active (prevents mid-game freeze!)
                if (!sensiState.isAppliedToSystem || sensiState.activeDensityDpi != expectedDpi) {
                    scope.launch {
                        app.container.sensiManager.applySensiPreset(
                            preset = sensiPreset,
                            customBoostPct = customSensiBoostPct,
                            targetGamePackage = activePkg,
                            lockMaxHz = requestMaxRefreshRate && maxHz >= 89f,
                            maxHzValue = maxHz,
                            reduceAnimations = false,
                            forceGameMode = true
                        )
                    }
                }
            }
            val gameName = GameDetector.getGameDisplayName(activePkg)
            val now = System.currentTimeMillis()
            val shouldShowBanner = lastBannerShownPkg != activePkg || (now - lastBannerShownAtMs) > 120_000L
            if (PermissionHelper.canDrawOverlays(this@FloatingAssistantService)) {
                if (shouldShowBanner) {
                    lastBannerShownPkg = activePkg
                    lastBannerShownAtMs = now
                    showGameSpaceWelcomeBanner(gameName)
                }
                if (panelRefs == null && bubbleRefs == null) {
                    if (showEdgeHandle) {
                        showGameSpaceEdgeBar()
                        edgeBarAutoShown = true
                    } else {
                        showBubble()
                    }
                }
            }
            updateNotification()
        }
        syncCrosshairVisibility(activePkg)
        syncFireZoneGuideVisibility(activePkg)
    }

    private fun onGameExited() {
        val app = application as UltraFpsApp
        app.container.soundEffects.setGameActive(false)
        _detectedActiveGame.value = null
        syncCrosshairVisibility(null)
        syncFireZoneGuideVisibility(null)

        if (lastAutoDetectedGamePkg != null) {
            lastAutoDetectedGamePkg = null
            lastBannerShownPkg = null
            removeWelcomeBanner()
            if (edgeBarAutoShown) {
                removeEdgeBarView()
                edgeBarAutoShown = false
            }
            if (app.container.sensiManager.state.value.isAppliedToSystem) {
                scope.launch {
                    app.container.sensiManager.restoreOriginalSystemSensi()
                }
            }
            if (autoActivatedByWatcher && panelRefs == null) {
                autoActivatedByWatcher = false
                boostController?.turnBoostOff()
                updateNotification()
            }
        }
    }

    private fun showGameSpaceWelcomeBanner(gameName: String) {
        if (!PermissionHelper.canDrawOverlays(this)) return
        removeWelcomeBanner()
        val snap = telemetryMonitor?.captureTelemetry()
        val hzLabel = "${snap?.displayRefreshRateHz?.toInt() ?: 60}Hz"
        val activeProfile = _detectedActiveGame.value?.let { gameProfiles[it]?.takeIf { p -> p.enabled } }
        val sensiLabel = when {
            activeProfile != null -> activeProfile.badgeSummary(snap?.maxRefreshRateHz ?: 60f)
            sensiPreset != com.example.model.SensiPreset.OFF -> "${weaponClass.shortCode} • +${customSensiBoostPct}%"
            else -> "${weaponClass.shortCode} • Safe"
        }
        val banner = FloatingHudViews.buildGameSpaceWelcomeBanner(
            context = this,
            gameName = gameName,
            hzLabel = hzLabel,
            sensiLabel = sensiLabel
        )
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = dp(24)
        }
        banner.translationY = -dp(56).toFloat()
        banner.alpha = 0f
        welcomeBannerView = banner
        runCatching {
            windowManager?.addView(banner, params)
            banner.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(260L)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }
        welcomeBannerHideJob = scope.launch {
            delay(2_600L)
            removeWelcomeBanner()
        }
    }

    private fun removeWelcomeBanner() {
        welcomeBannerHideJob?.cancel()
        welcomeBannerHideJob = null
        welcomeBannerView?.let { runCatching { windowManager?.removeView(it) } }
        welcomeBannerView = null
    }

    private fun showGameSpaceEdgeBar() {
        if (!PermissionHelper.canDrawOverlays(this)) return
        if (edgeBarRefs != null) return

        val refs = FloatingHudViews.buildGameSpaceEdgeBar(this)
        val barWidth = dp(26)
        val barHeight = dp(94)
        val startY = if (savedBubbleY >= 0) {
            savedBubbleY.coerceIn(dp(40), (screenHeight() - barHeight - dp(40)).coerceAtLeast(dp(40)))
        } else {
            (screenHeight() / 3).coerceAtLeast(dp(80))
        }

        val params = WindowManager.LayoutParams(
            barWidth,
            barHeight,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 0
            y = startY
        }
        applyRefreshRatePreference(params)

        var downY = 0f
        var downX = 0f
        var initY = 0
        var draggedVert = false
        refs.root.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    initY = params.y
                    draggedVert = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - downX
                    val dy = event.rawY - downY
                    // Swipe left opens the single unified Pro Game Space HUD immediately
                    if (dx < -dp(24)) {
                        removeEdgeBarView()
                        edgeBarAutoShown = false
                        showExpandedPanel()
                        return@setOnTouchListener true
                    }
                    if (abs(dy) > 10f) {
                        draggedVert = true
                        params.y = (initY + dy).toInt().coerceIn(dp(30), (screenHeight() - barHeight - dp(30)).coerceAtLeast(dp(30)))
                        runCatching { windowManager?.updateViewLayout(refs.root, params) }
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (draggedVert) {
                        savedBubbleY = params.y
                    } else {
                        // Tap opens the single unified Pro Gaming HUD
                        removeEdgeBarView()
                        edgeBarAutoShown = false
                        showExpandedPanel()
                    }
                    true
                }
                else -> false
            }
        }

        refs.root.translationX = dp(24).toFloat()
        refs.root.alpha = 0f
        edgeBarRefs = refs
        edgeBarParams = params
        runCatching {
            windowManager?.addView(refs.root, params)
            refs.root.animate()
                .translationX(0f)
                .alpha(1f)
                .setDuration(240L)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }
    }

    private fun removeEdgeBarView() {
        edgeBarRefs?.root?.let { runCatching { windowManager?.removeView(it) } }
        edgeBarRefs = null
        edgeBarParams = null
    }

    private fun syncCrosshairVisibility(activePackage: String?) {
        val shouldShow = crosshairEnabled &&
            PermissionHelper.canDrawOverlays(this) &&
            GameDetector.isFreeFirePackage(activePackage)
        if (!shouldShow) {
            removeCrosshairView()
            return
        }
        val layoutKey = "$dragGuideEnabled:$dragGuideHeightDp:$headMarkerEnabled:$crosshairOffsetYDp:$weaponClass"
        val existing = crosshairView
        if (existing != null && lastCrosshairLayoutKey == layoutKey) {
            existing.updateConfig(
                newStyle = crosshairStyle,
                newColor = crosshairColor,
                newDragGuideEnabled = dragGuideEnabled,
                newDragGuideHeightDp = dragGuideHeightDp,
                newHeadMarkerEnabled = headMarkerEnabled,
                newScalePercent = crosshairScale,
                newAlphaPercent = crosshairAlpha,
                newWeaponClass = weaponClass
            )
            return
        }
        if (existing != null) {
            removeCrosshairView()
        }

        val view = FloatingCrosshairView(
            context = this,
            style = crosshairStyle,
            colorSpec = crosshairColor,
            dragGuideEnabled = dragGuideEnabled,
            dragGuideHeightDp = dragGuideHeightDp,
            headMarkerEnabled = headMarkerEnabled,
            scalePercent = crosshairScale,
            alphaPercent = crosshairAlpha,
            weaponClass = weaponClass
        )
        val widthPx = if (dragGuideEnabled) dp(84) else dp(52)
        val heightPx = if (dragGuideEnabled) dp(64 + dragGuideHeightDp) else dp(64)
        // Shift Y so the reticle dot stays aligned to exact screen center (cy = 28dp when drag guide is active)
        val anchorShiftPx = if (dragGuideEnabled) (heightPx / 2 - dp(28)) else 0
        val params = WindowManager.LayoutParams(
            widthPx,
            heightPx,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
            y = anchorShiftPx + dp(crosshairOffsetYDp)
        }
        crosshairView = view
        lastCrosshairLayoutKey = layoutKey
        runCatching { windowManager?.addView(view, params) }
    }

    private fun removeCrosshairView() {
        crosshairView?.let { runCatching { windowManager?.removeView(it) } }
        crosshairView = null
        lastCrosshairLayoutKey = ""
    }

    private fun syncFireZoneGuideVisibility(activePackage: String?) {
        val shouldShow = fireButtonGuideEnabled &&
            PermissionHelper.canDrawOverlays(this) &&
            (GameDetector.isFreeFirePackage(activePackage) || panelRefs != null)
        if (!shouldShow) {
            removeFireZoneGuideView()
            return
        }

        val guideW = dp(122)
        val guideH = dp(178)
        val flags = if (fireGuideLocked) {
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        } else {
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        }

        val existing = fireZoneGuideView
        val existingParams = fireZoneGuideParams
        if (existing != null && existingParams != null) {
            existing.updateState(fireGuideScalePct, fireGuideLocked, weaponClass)
            if (fireZoneGuideLastLocked != fireGuideLocked) {
                existingParams.flags = flags
                fireZoneGuideLastLocked = fireGuideLocked
                attachFireGuideTouchBehavior(existing, existingParams, guideW, guideH)
                runCatching { windowManager?.updateViewLayout(existing, existingParams) }
            }
            return
        }

        val startX = if (fireGuideX >= 0) {
            fireGuideX.coerceIn(0, (screenWidth() - guideW).coerceAtLeast(0))
        } else {
            (screenWidth() - guideW - dp(38)).coerceAtLeast(0)
        }
        val startY = if (fireGuideY >= 0) {
            fireGuideY.coerceIn(dp(20), (screenHeight() - guideH - dp(12)).coerceAtLeast(dp(20)))
        } else {
            (screenHeight() - guideH - dp(34)).coerceAtLeast(dp(20))
        }

        val view = FloatingFireZoneGuideView(
            context = this,
            fireScalePct = fireGuideScalePct,
            isLocked = fireGuideLocked,
            weaponClass = weaponClass
        )
        val params = WindowManager.LayoutParams(
            guideW,
            guideH,
            overlayType(),
            flags,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = startX
            y = startY
        }

        fireZoneGuideView = view
        fireZoneGuideParams = params
        fireZoneGuideLastLocked = fireGuideLocked
        attachFireGuideTouchBehavior(view, params, guideW, guideH)
        runCatching { windowManager?.addView(view, params) }
    }

    private fun attachFireGuideTouchBehavior(
        view: FloatingFireZoneGuideView,
        params: WindowManager.LayoutParams,
        guideW: Int,
        guideH: Int
    ) {
        if (fireGuideLocked) {
            view.setOnTouchListener(null)
            return
        }
        var initX = 0
        var initY = 0
        var rawDownX = 0f
        var rawDownY = 0f
        var moved = false
        view.setOnTouchListener { _, event ->
            if (fireGuideLocked) return@setOnTouchListener false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initX = params.x
                    initY = params.y
                    rawDownX = event.rawX
                    rawDownY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - rawDownX
                    val dy = event.rawY - rawDownY
                    if (abs(dx) > 4f || abs(dy) > 4f) moved = true
                    params.x = (initX + dx).toInt().coerceIn(0, (screenWidth() - guideW).coerceAtLeast(0))
                    params.y = (initY + dy).toInt().coerceIn(dp(20), (screenHeight() - guideH - dp(8)).coerceAtLeast(dp(20)))
                    runCatching { windowManager?.updateViewLayout(view, params) }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (moved) {
                        fireGuideX = params.x
                        fireGuideY = params.y
                        scope.launch {
                            (application as UltraFpsApp).container.preferences.saveFireGuidePosition(params.x, params.y)
                        }
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun removeFireZoneGuideView() {
        fireZoneGuideView?.let { runCatching { windowManager?.removeView(it) } }
        fireZoneGuideView = null
        fireZoneGuideParams = null
        fireZoneGuideLastLocked = null
    }

    private fun removePanelView() {
        panelRefs?.root?.let { runCatching { windowManager?.removeView(it) } }
        panelRefs = null
        panelParams = null
        syncFireZoneGuideVisibility(_detectedActiveGame.value)
    }

    private fun removeBubbleView() {
        bubbleRefs?.root?.let { runCatching { windowManager?.removeView(it) } }
        bubbleRefs = null
        bubbleParams = null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.fgs_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.fgs_channel_description)
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }
    }

    private fun updateNotification() {
        runCatching {
            val nm = getSystemService(NotificationManager::class.java)
            nm?.notify(NOTIFICATION_ID, buildNotification())
        }
    }

    private fun buildNotification(): Notification {
        val state = boostController?.state?.value
        val boostOn = state?.isBoostActive == true
        val mode = state?.panelMode ?: FloatingPanelMode.HIDDEN

        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val restoreIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, FloatingAssistantService::class.java).apply { action = ACTION_RESTORE_PANEL },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val bubbleIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, FloatingAssistantService::class.java).apply { action = ACTION_MINIMIZE_BUBBLE },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            3,
            Intent(this, FloatingAssistantService::class.java).apply { action = ACTION_STOP_SERVICE },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val statusTitle = if (boostOn) {
            "ULTRA FPS • Boost ON (${state.activeProfileName})"
        } else {
            "ULTRA FPS • Gaming HUD Ready"
        }
        val statusText = when (mode) {
            FloatingPanelMode.HIDDEN -> "Panel hidden • Tap Restore to reopen HUD"
            FloatingPanelMode.MINIMIZED_BUBBLE -> "Floating bubble active • Tap Restore for full HUD"
            FloatingPanelMode.EXPANDED -> "Live Gaming HUD active • Safe monitoring"
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(statusTitle)
            .setContentText(statusText)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openIntent)
            .addAction(0, "Restore HUD", restoreIntent)
            .addAction(0, "Bubble", bubbleIntent)
            .addAction(0, "Stop", stopIntent)
            .build()
    }

    override fun onDestroy() {
        monitorJob?.cancel()
        telemetryMonitor?.stopFrameMonitoring(FRAME_CONSUMER_ID)
        removeWelcomeBanner()
        removePanelView()
        removeBubbleView()
        removeEdgeBarView()
        removeCrosshairView()
        removeFireZoneGuideView()
        _isRunning.value = false
        _isMinimized.value = false
        _detectedActiveGame.value = null
        boostController?.setOverlayServiceActive(false)
        val app = application as? UltraFpsApp
        app?.container?.soundEffects?.setGameActive(false)
        if (app?.container?.sensiManager?.state?.value?.isAppliedToSystem == true) {
            CoroutineScope(Dispatchers.IO).launch {
                app.container.sensiManager.restoreOriginalSystemSensi()
            }
        }
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
