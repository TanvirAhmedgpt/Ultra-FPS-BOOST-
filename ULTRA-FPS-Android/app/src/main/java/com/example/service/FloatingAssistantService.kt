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
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.UltraFpsApp
import com.example.engine.DeviceTelemetryMonitor
import com.example.engine.GameDetector
import com.example.engine.PermissionHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class FloatingAssistantService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var windowManager: WindowManager? = null
    private var telemetryMonitor: DeviceTelemetryMonitor? = null

    private var panelView: View? = null
    private var edgeHandleView: View? = null
    private var panelParams: WindowManager.LayoutParams? = null
    private var handleParams: WindowManager.LayoutParams? = null

    private var statusTextView: TextView? = null
    private var ramTextView: TextView? = null
    private var tempTextView: TextView? = null
    private var hzTextView: TextView? = null
    private var thermalTextView: TextView? = null
    private var pingTextView: TextView? = null
    private var panelBackground: GradientDrawable? = null
    private var latestPingText: String = "--"

    private var monitorJob: Job? = null
    private var showEdgeHandleWhenMinimized: Boolean = true
    private var activeGameName: String = "Standby"
    private var trackedPackages: Set<String> = emptySet()

    companion object {
        const val CHANNEL_ID = "ultra_fps_assistant_channel"
        const val NOTIFICATION_ID = 4102

        const val ACTION_START = "com.example.action.START_ASSISTANT"
        const val ACTION_STOP = "com.example.action.STOP_ASSISTANT"
        const val ACTION_MINIMIZE = "com.example.action.MINIMIZE_ASSISTANT"
        const val ACTION_RESTORE = "com.example.action.RESTORE_ASSISTANT"
        const val EXTRA_GAME_NAME = "extra_game_name"
        const val EXTRA_SHOW_EDGE_HANDLE = "extra_show_edge_handle"
        const val EXTRA_START_EXPANDED = "extra_start_expanded"

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        private val _isMinimized = MutableStateFlow(false)
        val isMinimized: StateFlow<Boolean> = _isMinimized.asStateFlow()

        private val _detectedActiveGame = MutableStateFlow<String?>(null)
        val detectedActiveGame: StateFlow<String?> = _detectedActiveGame.asStateFlow()

        fun start(
            context: Context,
            gameName: String = "ULTRA FPS Ready",
            showEdgeHandle: Boolean = true,
            startExpanded: Boolean = true
        ) {
            val intent = Intent(context, FloatingAssistantService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_GAME_NAME, gameName)
                putExtra(EXTRA_SHOW_EDGE_HANDLE, showEdgeHandle)
                putExtra(EXTRA_START_EXPANDED, startExpanded)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.startService(
                Intent(context, FloatingAssistantService::class.java).apply {
                    action = ACTION_STOP
                }
            )
        }
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        telemetryMonitor = (application as UltraFpsApp).container.telemetryMonitor
        trackedPackages = GameDetector.getKnownGamePackages()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_MINIMIZE -> {
                minimizePanel()
                return START_STICKY
            }
            ACTION_RESTORE -> {
                restorePanel()
                return START_STICKY
            }
        }

        activeGameName = intent?.getStringExtra(EXTRA_GAME_NAME) ?: activeGameName
        showEdgeHandleWhenMinimized = intent?.getBooleanExtra(EXTRA_SHOW_EDGE_HANDLE, true) ?: true
        val startExpanded = intent?.getBooleanExtra(EXTRA_START_EXPANDED, true) ?: true

        startForeground(NOTIFICATION_ID, buildNotification())

        if (!PermissionHelper.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        _isRunning.value = true
        if (startExpanded) {
            showExpandedPanel()
        } else {
            minimizePanel()
        }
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

    private fun dp(value: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        resources.displayMetrics
    ).toInt()

    private fun showExpandedPanel() {
        removeViewSafe(edgeHandleView)
        edgeHandleView = null
        _isMinimized.value = false

        if (panelView != null) {
            statusTextView?.text = activeGameName
            return
        }

        val bg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(16).toFloat()
            setColor(Color.parseColor("#E6070C16"))
            setStroke(dp(1), Color.parseColor("#FF00E5FF"))
        }
        panelBackground = bg

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = bg
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val brand = TextView(this).apply {
            text = "ULTRA FPS"
            setTextColor(Color.parseColor("#00E5FF"))
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val minBtn = TextView(this).apply {
            text = "  —  "
            setTextColor(Color.parseColor("#E2E8F0"))
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(6), dp(2), dp(6), dp(2))
            setOnClickListener { minimizePanel() }
        }

        val closeBtn = TextView(this).apply {
            text = "  ✕ "
            setTextColor(Color.parseColor("#F87171"))
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(6), dp(2), dp(4), dp(2))
            setOnClickListener { stopSelf() }
        }

        header.addView(brand)
        header.addView(minBtn)
        header.addView(closeBtn)
        container.addView(header)

        statusTextView = TextView(this).apply {
            text = activeGameName
            setTextColor(Color.parseColor("#A78BFA"))
            textSize = 10f
            setPadding(0, dp(2), 0, dp(6))
        }
        container.addView(statusTextView)

        ramTextView = metricLine("RAM: --%")
        tempTextView = metricLine("TEMP: --°C")
        hzTextView = metricLine("DISPLAY: -- Hz")
        thermalTextView = metricLine("THERMAL: --")
        pingTextView = metricLine("PING: $latestPingText")

        container.addView(ramTextView)
        container.addView(tempTextView)
        container.addView(hzTextView)
        container.addView(thermalTextView)
        container.addView(pingTextView)

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(6), 0, 0)
        }
        val boostPill = TextView(this).apply {
            text = "BOOST"
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#04070D"))
            textSize = 10f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(8), dp(5), dp(8), dp(5))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(8).toFloat()
                setColor(Color.parseColor("#00E5FF"))
            }
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = dp(4)
            }
            setOnClickListener {
                System.gc()
                statusTextView?.text = "Safe Trim Done ✓"
                val snap = telemetryMonitor?.captureTelemetry()
                if (snap != null) {
                    ramTextView?.text = "RAM: ${snap.ramUsagePercent}% (${snap.availableRamMb}M)"
                }
            }
        }
        val pingPill = TextView(this).apply {
            text = "PING"
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#00E5FF"))
            textSize = 10f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(8), dp(5), dp(8), dp(5))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(8).toFloat()
                setColor(Color.parseColor("#162238"))
                setStroke(dp(1), Color.parseColor("#00E5FF"))
            }
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(4)
            }
            setOnClickListener {
                pingTextView?.text = "PING: ..."
                scope.launch {
                    val res = telemetryMonitor?.measureNetworkLatency(samples = 2)
                    latestPingText = res?.avgPingMs?.let { "${it}ms" } ?: "Offline"
                    pingTextView?.text = "PING: $latestPingText"
                }
            }
        }
        actionRow.addView(boostPill)
        actionRow.addView(pingPill)
        container.addView(actionRow)

        val params = WindowManager.LayoutParams(
            dp(178),
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dp(10)
            y = dp(140)
        }

        // Drag panel vertically/horizontally smoothly
        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        container.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = (startX - (event.rawX - touchX)).toInt().coerceAtLeast(0)
                    params.y = (startY + (event.rawY - touchY)).toInt().coerceAtLeast(dp(24))
                    runCatching { windowManager?.updateViewLayout(container, params) }
                    true
                }
                else -> false
            }
        }

        panelView = container
        panelParams = params
        runCatching { windowManager?.addView(container, params) }
    }

    private fun metricLine(initial: String): TextView = TextView(this).apply {
        text = initial
        setTextColor(Color.parseColor("#F1F6FF"))
        textSize = 11f
        typeface = Typeface.MONOSPACE
        setPadding(0, dp(2), 0, dp(2))
    }

    private fun minimizePanel() {
        removeViewSafe(panelView)
        panelView = null
        _isMinimized.value = true

        if (!showEdgeHandleWhenMinimized) return
        if (edgeHandleView != null) return

        // Discreet compact edge pill — stays out of gameplay controls
        val pill = TextView(this).apply {
            text = "‹"
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#00E5FF"))
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadii = floatArrayOf(
                    dp(14).toFloat(), dp(14).toFloat(),
                    0f, 0f,
                    0f, 0f,
                    dp(14).toFloat(), dp(14).toFloat()
                )
                setColor(Color.parseColor("#990A101B"))
                setStroke(dp(1), Color.parseColor("#AA00E5FF"))
            }
        }

        val params = WindowManager.LayoutParams(
            dp(22),
            dp(54),
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 0
            y = dp(180)
        }

        var startY = 0
        var touchY = 0f
        var moved = false
        pill.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startY = params.y
                    touchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dy = event.rawY - touchY
                    if (kotlin.math.abs(dy) > 10f) moved = true
                    params.y = (startY + dy).toInt().coerceAtLeast(dp(40))
                    runCatching { windowManager?.updateViewLayout(pill, params) }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) restorePanel()
                    true
                }
                else -> false
            }
        }

        edgeHandleView = pill
        handleParams = params
        runCatching { windowManager?.addView(pill, params) }
    }

    private fun restorePanel() {
        showExpandedPanel()
    }

    private fun startTelemetryLoop() {
        monitorJob?.cancel()
        monitorJob = scope.launch {
            while (isActive) {
                val snap = telemetryMonitor?.captureTelemetry()
                if (snap != null && panelView != null) {
                    ramTextView?.text = "RAM: ${snap.ramUsagePercent}% (${snap.availableRamMb}M)"
                    tempTextView?.text = "TEMP: ${snap.batteryTempCelsius}°C"
                    hzTextView?.text = "DISPLAY: ${snap.displayRefreshRateHz.toInt()} Hz"
                    thermalTextView?.text = "THERMAL: ${snap.thermalLevel.labelEn}"
                    val borderHex = when {
                        snap.batteryTempCelsius >= 42f ||
                            snap.thermalLevel == com.example.model.ThermalLevel.SEVERE ||
                            snap.thermalLevel == com.example.model.ThermalLevel.CRITICAL -> "#FFEF4444"
                        snap.batteryTempCelsius >= 39f ||
                            snap.thermalLevel == com.example.model.ThermalLevel.MODERATE -> "#FFF59E0B"
                        else -> "#FF00E5FF"
                    }
                    panelBackground?.setStroke(dp(1), Color.parseColor(borderHex))
                }

                // Check foreground game status when Usage Access is granted
                val activePkg = GameDetector.detectForegroundGamePackage(
                    this@FloatingAssistantService,
                    trackedPackages
                )
                val app = application as UltraFpsApp
                if (activePkg != null) {
                    app.container.soundEffects.setGameActive(true)
                    _detectedActiveGame.value = activePkg
                } else {
                    app.container.soundEffects.setGameActive(false)
                    _detectedActiveGame.value = null
                }

                delay(2000L)
            }
        }
    }

    private fun removeViewSafe(view: View?) {
        if (view != null) {
            runCatching { windowManager?.removeView(view) }
        }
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
            val nm = getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, FloatingAssistantService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val toggleIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, FloatingAssistantService::class.java).apply {
                action = if (_isMinimized.value) ACTION_RESTORE else ACTION_MINIMIZE
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.fgs_notification_title))
            .setContentText(getString(R.string.fgs_notification_text))
            .setOngoing(true)
            .setContentIntent(openIntent)
            .addAction(0, "Restore/Min", toggleIntent)
            .addAction(0, "Stop", stopIntent)
            .build()
    }

    override fun onDestroy() {
        monitorJob?.cancel()
        removeViewSafe(panelView)
        removeViewSafe(edgeHandleView)
        panelView = null
        edgeHandleView = null
        _isRunning.value = false
        _isMinimized.value = false
        _detectedActiveGame.value = null
        (application as? UltraFpsApp)?.container?.soundEffects?.setGameActive(false)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
