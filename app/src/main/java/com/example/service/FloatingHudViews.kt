package com.example.service

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.R
import com.example.model.HeadshotFeel
import com.example.model.LanguageMode
import com.example.model.WeaponClass

internal data class HudPanelRefs(
    val root: LinearLayout,
    val background: GradientDrawable,
    val statusDot: View,
    val profileText: TextView,
    val timerButton: TextView,
    val fpsValue: TextView,
    val hzValue: TextView,
    val tempValue: TextView,
    val pingValue: TextView,
    val weaponButtons: Map<WeaponClass, TextView>,
    val feelButtons: Map<HeadshotFeel, TextView>,
    val weaponLabel: TextView,
    val copySensiButton: TextView,
    val weaponSensiRow1Text: TextView,
    val weaponSensiRow2Text: TextView,
    val weaponTipText: TextView,
    val dpiLabel: TextView,
    val dpiMinusButton: TextView,
    val dpiReadoutText: TextView,
    val dpiPlusButton: TextView,
    val dpiResetButton: TextView,
    val calControlsRow: LinearLayout,
    val calLockButton: TextView,
    val calMinusButton: TextView,
    val calSizeText: TextView,
    val calPlusButton: TextView,
    val aimQuickButton: TextView,
    val railQuickButton: TextView,
    val calQuickButton: TextView,
    val sensiQuickButton: TextView,
    val dndQuickButton: TextView,
    val boostToggleButton: TextView,
    val trimButton: TextView,
    val pingButton: TextView,
    val appQuickButton: TextView,
    val minimizeButton: ImageView,
    val hideButton: ImageView,
    val closeButton: ImageView
)

internal data class HudBubbleRefs(
    val root: FrameLayout,
    val background: GradientDrawable,
    val labelText: TextView,
    val subText: TextView,
    val statusDot: View
)

internal data class HudEdgeBarRefs(
    val root: LinearLayout,
    val background: GradientDrawable,
    val glowBar: View,
    val tagText: TextView
)

internal object FloatingHudViews {

    // Flagship Matte Carbon-Obsidian Palette (matches v2.4.0+ app shell)
    const val COLOR_GLASS_TOP = "#F50D1117"
    const val COLOR_GLASS_MID = "#F7121822"
    const val COLOR_GLASS_BOTTOM = "#F9090C11"
    const val COLOR_TILE_BG = "#E6171E2A"
    const val COLOR_TILE_BORDER = "#2BFFFFFF"
    const val COLOR_SPECULAR_RIM = "#38FFFFFF"
    const val COLOR_CYAN = "#00E5FF"
    const val COLOR_BLUE = "#3D8BFF"
    const val COLOR_PURPLE = "#A88BFF"
    const val COLOR_EMERALD = "#00E676"
    const val COLOR_AMBER = "#FFB300"
    const val COLOR_CRIMSON = "#FF4B6E"
    const val COLOR_TEXT_PRIMARY = "#F4F7FC"
    const val COLOR_TEXT_SECONDARY = "#8D9DB5"
    const val COLOR_VOID = "#0A0D12"

    fun dp(context: Context, value: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        context.resources.displayMetrics
    ).toInt()

    /**
     * Single unified Flagship Carbon-Obsidian Floating HUD Dock (v2.6.0).
     * - In-game match/zone stopwatch (tap Start/Pause, long-press Reset).
     * - 4 distinct Weapon Tabs (1-TAP | SMG | AR | AWM) + 3-way Aim Miss-Fixer (STEADY | PRO | SNAP).
     * - Clear "SET IN FREE FIRE" label + 1-tap COPY button so players know what is manual vs auto.
     * - Live Shizuku DPI -/+ tuner + Draggable/Lockable Fire-Button Calibrator deck.
     */
    fun buildExpandedPanel(
        context: Context,
        onMinimize: () -> Unit,
        onHide: () -> Unit,
        onClosePanelOnly: () -> Unit,
        onToggleTimer: () -> Unit,
        onResetTimer: () -> Unit,
        onToggleBoost: () -> Unit,
        onTrim: () -> Unit,
        onPing: () -> Unit,
        onToggleDnd: () -> Unit,
        onToggleAim: () -> Unit,
        onToggleRail: () -> Unit,
        onToggleFireCal: () -> Unit,
        onToggleFireCalLock: () -> Unit,
        onAdjustFireCalSize: (Int) -> Unit,
        onSelectWeapon: (WeaponClass) -> Unit,
        onSelectFeel: (HeadshotFeel) -> Unit,
        onCopySensi: () -> Unit,
        onCycleSensi: () -> Unit,
        onDpiMinus: () -> Unit,
        onDpiPlus: () -> Unit,
        onDpiReset: () -> Unit,
        onOpenApp: () -> Unit
    ): HudPanelRefs {
        val bg = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                Color.parseColor(COLOR_GLASS_TOP),
                Color.parseColor(COLOR_GLASS_MID),
                Color.parseColor(COLOR_GLASS_BOTTOM)
            )
        ).apply {
            cornerRadius = dp(context, 18).toFloat()
            setStroke(dp(context, 1), Color.parseColor(COLOR_SPECULAR_RIM))
        }

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = bg
            setPadding(dp(context, 11), dp(context, 9), dp(context, 11), dp(context, 8))
            elevation = dp(context, 18).toFloat()
        }

        // Top Header Strip with brand + stopwatch + window controls
        val headerRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val statusDot = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(dp(context, 8), dp(context, 8)).apply {
                marginEnd = dp(context, 6)
            }
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor(COLOR_EMERALD))
            }
        }

        val titleCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val brandText = TextView(context).apply {
            text = "ULTRA FPS"
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            textSize = 11.5f
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            letterSpacing = 0.08f
        }

        val profileText = TextView(context).apply {
            text = "Game Space • Ready"
            setTextColor(Color.parseColor(COLOR_TEXT_SECONDARY))
            textSize = 8.6f
            maxLines = 1
        }
        titleCol.addView(brandText)
        titleCol.addView(profileText)

        // Match / Zone Stopwatch pill (tap Start/Pause, long-press Reset)
        val timerBtn = TextView(context).apply {
            text = "00:00"
            setTextColor(Color.parseColor(COLOR_CYAN))
            textSize = 9.2f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
            setPadding(dp(context, 7), dp(context, 4), dp(context, 7), dp(context, 4))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { marginEnd = dp(context, 4) }
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 99).toFloat()
                setColor(Color.parseColor("#1A00E5FF"))
                setStroke(dp(context, 1), Color.parseColor("#5500E5FF"))
            }
            contentDescription = "Match timer: tap to start/pause, hold to reset"
            setOnClickListener { onToggleTimer() }
            setOnLongClickListener {
                onResetTimer()
                true
            }
        }

        val minBtn = iconAction(context, R.drawable.ic_hud_minimize, COLOR_CYAN, "Minimize to Bubble") { onMinimize() }
        val hideBtn = iconAction(context, R.drawable.ic_hud_hide, COLOR_PURPLE, "Hide") { onHide() }
        val closeBtn = iconAction(context, R.drawable.ic_hud_close, COLOR_CRIMSON, "Close Panel") { onClosePanelOnly() }

        headerRow.addView(statusDot)
        headerRow.addView(titleCol)
        headerRow.addView(timerBtn)
        headerRow.addView(minBtn)
        headerRow.addView(hideBtn)
        headerRow.addView(closeBtn)
        root.addView(headerRow)

        // Thin Specular Divider
        root.addView(View(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(context, 1)
            ).apply {
                topMargin = dp(context, 6)
                bottomMargin = dp(context, 6)
            }
            setBackgroundColor(Color.parseColor("#24FFFFFF"))
        })

        // 1x4 Telemetry Strip (FPS | HZ | TEMP | PING)
        val telemetryStrip = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(context, 6) }
        }
        val (fpsTile, fpsVal) = compactTelemetryChip(context, "FPS", "--", COLOR_CYAN)
        val (hzTile, hzVal) = compactTelemetryChip(context, "HZ", "--", COLOR_PURPLE)
        val (tempTile, tempVal) = compactTelemetryChip(context, "TEMP", "--°C", COLOR_AMBER)
        val (pingTile, pingVal) = compactTelemetryChip(context, "PING", "--", COLOR_EMERALD)

        telemetryStrip.addView(fpsTile, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(context, 3) })
        telemetryStrip.addView(hzTile, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(context, 3) })
        telemetryStrip.addView(tempTile, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(context, 3) })
        telemetryStrip.addView(pingTile, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        root.addView(telemetryStrip)

        // WEAPON & FREE FIRE SENSITIVITY CARD (Clear MANUAL label + COPY button + Feel Tuner)
        val weaponBox = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 8), dp(context, 6), dp(context, 8), dp(context, 6))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(context, 6) }
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 12).toFloat()
                setColor(Color.parseColor(COLOR_TILE_BG))
                setStroke(dp(context, 1), Color.parseColor(COLOR_TILE_BORDER))
            }
        }

        val weaponHeader = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(context, 4) }
        }
        val weaponLabel = TextView(context).apply {
            text = "SET IN FREE FIRE (0–200)"
            setTextColor(Color.parseColor(COLOR_AMBER))
            textSize = 7.9f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            letterSpacing = 0.04f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val copyBtn = TextView(context).apply {
            text = "COPY"
            setTextColor(Color.parseColor(COLOR_CYAN))
            textSize = 7.8f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setPadding(dp(context, 7), dp(context, 3), dp(context, 7), dp(context, 3))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 6).toFloat()
                setColor(Color.parseColor("#1A00E5FF"))
                setStroke(dp(context, 1), Color.parseColor("#5500E5FF"))
            }
            setOnClickListener { onCopySensi() }
        }
        weaponHeader.addView(weaponLabel)
        weaponHeader.addView(copyBtn)
        weaponBox.addView(weaponHeader)

        // Featured full-width BR ALL-ROUND button + 4 specialty weapon tabs below
        val weaponButtons = linkedMapOf<WeaponClass, TextView>()
        val allRoundBtn = TextView(context).apply {
            text = "★  ALL-ROUND (BR)  •  1 SETUP FOR ALL GUNS"
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor(COLOR_EMERALD))
            textSize = 8.4f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setPadding(dp(context, 4), dp(context, 5), dp(context, 4), dp(context, 5))
            maxLines = 1
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(context, 4) }
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 8).toFloat()
                setColor(Color.parseColor("#1A2230"))
                setStroke(dp(context, 1), Color.parseColor(COLOR_TILE_BORDER))
            }
            setOnClickListener { onSelectWeapon(WeaponClass.ALL_ROUND) }
        }
        weaponButtons[WeaponClass.ALL_ROUND] = allRoundBtn
        weaponBox.addView(allRoundBtn)

        val weaponBtnRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(context, 4) }
        }
        WeaponClass.entries.filter { it != WeaponClass.ALL_ROUND }.forEachIndexed { idx, wc ->
            val btn = actionPill(context, wc.shortCode, "#1A2230", COLOR_TEXT_SECONDARY, 1f, COLOR_TILE_BORDER).apply {
                if (idx > 0) {
                    layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 3) }
                }
                setPadding(dp(context, 2), dp(context, 5), dp(context, 2), dp(context, 5))
                textSize = 8.6f
                setOnClickListener { onSelectWeapon(wc) }
            }
            weaponButtons[wc] = btn
            weaponBtnRow.addView(btn)
        }
        weaponBox.addView(weaponBtnRow)

        // 3-Way Aim Miss-Fixer Row directly inside HUD: STEADY | PRO | SNAP
        val feelBtnRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(context, 5) }
        }
        val feelButtons = linkedMapOf<HeadshotFeel, TextView>()
        HeadshotFeel.entries.forEachIndexed { idx, feel ->
            val label = when (feel) {
                HeadshotFeel.STEADY -> "STEADY"
                HeadshotFeel.PRO -> "PRO LOCK"
                HeadshotFeel.SNAP -> "SNAP UP"
            }
            val btn = actionPill(context, label, "#151C28", COLOR_TEXT_SECONDARY, 1f, COLOR_TILE_BORDER).apply {
                if (idx > 0) {
                    layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 3) }
                }
                setPadding(dp(context, 2), dp(context, 4), dp(context, 2), dp(context, 4))
                textSize = 7.8f
                setOnClickListener { onSelectFeel(feel) }
            }
            feelButtons[feel] = btn
            feelBtnRow.addView(btn)
        }
        weaponBox.addView(feelBtnRow)

        val weaponSensiRow1 = TextView(context).apply {
            text = "GEN 190 • RED 180 • 2X 158"
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            textSize = 9.0f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
            maxLines = 1
        }
        val weaponSensiRow2 = TextView(context).apply {
            text = "4X 146 • SNP 98 • FIRE 42%"
            setTextColor(Color.parseColor(COLOR_CYAN))
            textSize = 9.0f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
            maxLines = 1
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(context, 2) }
        }
        val weaponTipText = TextView(context).apply {
            text = "Over head? STEADY • On chest? SNAP"
            setTextColor(Color.parseColor(COLOR_EMERALD))
            textSize = 8.0f
            gravity = Gravity.CENTER
            maxLines = 1
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(context, 3) }
        }
        weaponBox.addView(weaponSensiRow1)
        weaponBox.addView(weaponSensiRow2)
        weaponBox.addView(weaponTipText)
        root.addView(weaponBox)

        // Live Auto System DPI Tuner Deck
        val dpiLabel = TextView(context).apply {
            text = "AUTO ON PHONE (SHIZUKU DPI)"
            setTextColor(Color.parseColor(COLOR_TEXT_SECONDARY))
            textSize = 7.4f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            letterSpacing = 0.05f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(context, 3) }
        }
        root.addView(dpiLabel)

        val dpiContainer = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(context, 6), dp(context, 5), dp(context, 6), dp(context, 5))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(context, 5) }
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 10).toFloat()
                setColor(Color.parseColor(COLOR_TILE_BG))
                setStroke(dp(context, 1), Color.parseColor(COLOR_TILE_BORDER))
            }
        }
        val dpiMinusBtn = stepperPill(context, "DPI -", COLOR_CYAN).apply { setOnClickListener { onDpiMinus() } }
        val dpiReadout = TextView(context).apply {
            text = "+4% • 403"
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            textSize = 9.0f
            typeface = Typeface.MONOSPACE
            maxLines = 1
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.3f)
        }
        val dpiPlusBtn = stepperPill(context, "DPI +", COLOR_PURPLE).apply { setOnClickListener { onDpiPlus() } }
        val dpiResetBtn = stepperPill(context, "RST", COLOR_AMBER).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 4) }
            setOnClickListener { onDpiReset() }
        }
        dpiContainer.addView(dpiMinusBtn)
        dpiContainer.addView(dpiReadout)
        dpiContainer.addView(dpiPlusBtn)
        dpiContainer.addView(dpiResetBtn)
        root.addView(dpiContainer)

        // Fire-Button Calibrator Drag/Lock & Size Control Row (visible when CAL is active)
        val calControlsRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            visibility = View.GONE
            setPadding(dp(context, 6), dp(context, 5), dp(context, 6), dp(context, 5))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(context, 5) }
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 10).toFloat()
                setColor(Color.parseColor("#26FFB300"))
                setStroke(dp(context, 1), Color.parseColor("#88FFB300"))
            }
        }
        val calLockBtn = stepperPill(context, "LOCK", COLOR_AMBER).apply {
            setOnClickListener { onToggleFireCalLock() }
        }
        val calMinusBtn = stepperPill(context, "BTN-", COLOR_CYAN).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 5) }
            setOnClickListener { onAdjustFireCalSize(-2) }
        }
        val calSizeText = TextView(context).apply {
            text = "44%"
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            textSize = 9.0f
            typeface = Typeface.MONOSPACE
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val calPlusBtn = stepperPill(context, "BTN+", COLOR_EMERALD).apply {
            setOnClickListener { onAdjustFireCalSize(2) }
        }
        calControlsRow.addView(calLockBtn)
        calControlsRow.addView(calMinusBtn)
        calControlsRow.addView(calSizeText)
        calControlsRow.addView(calPlusBtn)
        root.addView(calControlsRow)

        // Quick-Toggle Row (AIM / RAIL / CAL / SEN / DND)
        val quickRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(context, 6) }
        }
        val aimQuickBtn = actionPill(context, "AIM", COLOR_TILE_BG, COLOR_TEXT_SECONDARY, 1f, COLOR_TILE_BORDER).apply {
            setOnClickListener { onToggleAim() }
        }
        val railQuickBtn = actionPill(context, "RAIL", COLOR_TILE_BG, COLOR_TEXT_SECONDARY, 1f, COLOR_TILE_BORDER).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 3) }
            setOnClickListener { onToggleRail() }
        }
        val calQuickBtn = actionPill(context, "CAL", COLOR_TILE_BG, COLOR_TEXT_SECONDARY, 0.9f, COLOR_TILE_BORDER).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 3) }
            setOnClickListener { onToggleFireCal() }
        }
        val sensiQuickBtn = actionPill(context, "SMH", COLOR_TILE_BG, COLOR_TEXT_SECONDARY, 1.05f, COLOR_TILE_BORDER).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 3) }
            setOnClickListener { onCycleSensi() }
        }
        val dndQuickBtn = actionPill(context, "DND", COLOR_TILE_BG, COLOR_TEXT_SECONDARY, 0.9f, COLOR_TILE_BORDER).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 3) }
            setOnClickListener { onToggleDnd() }
        }
        quickRow.addView(aimQuickBtn)
        quickRow.addView(railQuickBtn)
        quickRow.addView(calQuickBtn)
        quickRow.addView(sensiQuickBtn)
        quickRow.addView(dndQuickBtn)
        root.addView(quickRow)

        // Primary Power Footer
        val actionRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val boostToggleBtn = actionPill(context, "BOOST ON", COLOR_CYAN, COLOR_VOID, 1.45f).apply {
            setOnClickListener { onToggleBoost() }
        }
        val trimBtn = actionPill(context, "TRIM", COLOR_TILE_BG, COLOR_CYAN, 0.85f, "#5500E5FF").apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 4) }
            setOnClickListener { onTrim() }
        }
        val pingBtn = actionPill(context, "PING", COLOR_TILE_BG, COLOR_PURPLE, 0.85f, "#55A88BFF").apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 4) }
            setOnClickListener { onPing() }
        }
        val appQuickBtn = actionPill(context, "APP", COLOR_TILE_BG, COLOR_EMERALD, 0.78f, "#5500E676").apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 4) }
            setOnClickListener { onOpenApp() }
        }
        actionRow.addView(boostToggleBtn)
        actionRow.addView(trimBtn)
        actionRow.addView(pingBtn)
        actionRow.addView(appQuickBtn)
        root.addView(actionRow)

        val devCredit = TextView(context).apply {
            text = "ULTRA FPS v2.9 • BY MOHAMMAD TANVIR AHMED"
            setTextColor(Color.parseColor("#668D9DB5"))
            textSize = 7.0f
            letterSpacing = 0.04f
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(context, 5) }
        }
        root.addView(devCredit)

        return HudPanelRefs(
            root = root,
            background = bg,
            statusDot = statusDot,
            profileText = profileText,
            timerButton = timerBtn,
            fpsValue = fpsVal,
            hzValue = hzVal,
            tempValue = tempVal,
            pingValue = pingVal,
            weaponButtons = weaponButtons,
            feelButtons = feelButtons,
            weaponLabel = weaponLabel,
            copySensiButton = copyBtn,
            weaponSensiRow1Text = weaponSensiRow1,
            weaponSensiRow2Text = weaponSensiRow2,
            weaponTipText = weaponTipText,
            dpiLabel = dpiLabel,
            dpiMinusButton = dpiMinusBtn,
            dpiReadoutText = dpiReadout,
            dpiPlusButton = dpiPlusBtn,
            dpiResetButton = dpiResetBtn,
            calControlsRow = calControlsRow,
            calLockButton = calLockBtn,
            calMinusButton = calMinusBtn,
            calSizeText = calSizeText,
            calPlusButton = calPlusBtn,
            aimQuickButton = aimQuickBtn,
            railQuickButton = railQuickBtn,
            calQuickButton = calQuickBtn,
            sensiQuickButton = sensiQuickBtn,
            dndQuickButton = dndQuickBtn,
            boostToggleButton = boostToggleBtn,
            trimButton = trimBtn,
            pingButton = pingBtn,
            appQuickButton = appQuickBtn,
            minimizeButton = minBtn,
            hideButton = hideBtn,
            closeButton = closeBtn
        )
    }

    fun applyLanguage(refs: HudPanelRefs, languageMode: LanguageMode) {
        val isEn = languageMode == LanguageMode.ENGLISH
        refs.weaponLabel.text = if (isEn) "SET IN FREE FIRE (0–200)" else "ফ্রি ফায়ারে বসান (0–200)"
        refs.copySensiButton.text = if (isEn) "COPY" else "কপি COPY"
        refs.dpiLabel.text = if (isEn) "AUTO ON PHONE (SHIZUKU DPI)" else "অটো ফোন DPI (SHIZUKU)"
        refs.weaponButtons[WeaponClass.ALL_ROUND]?.text = if (isEn) {
            "★  ALL-ROUND (BR)  •  1 SETUP FOR ALL GUNS"
        } else {
            "★  ALL-ROUND (BR) • ১ সেটিংয়ে সব গান"
        }
        refs.feelButtons.forEach { (feel, tv) ->
            tv.text = when (feel) {
                HeadshotFeel.STEADY -> if (isEn) "STEADY" else "স্থির STEADY"
                HeadshotFeel.PRO -> if (isEn) "PRO LOCK" else "প্রো PRO"
                HeadshotFeel.SNAP -> if (isEn) "SNAP UP" else "দ্রুত SNAP"
            }
        }
    }

    fun styleWeaponButtons(
        context: Context,
        buttons: Map<WeaponClass, TextView>,
        selected: WeaponClass
    ) {
        buttons.forEach { (wc, tv) ->
            val isActive = wc == selected
            val accent = when (wc) {
                WeaponClass.ALL_ROUND -> COLOR_EMERALD
                WeaponClass.ONE_TAP -> COLOR_CYAN
                WeaponClass.SMG_DRAG -> COLOR_EMERALD
                WeaponClass.AR_PRECISION -> COLOR_PURPLE
                WeaponClass.AWM_SNIPER -> COLOR_AMBER
            }
            tv.setTextColor(Color.parseColor(if (isActive) COLOR_VOID else COLOR_TEXT_SECONDARY))
            tv.background = GradientDrawable().apply {
                cornerRadius = dp(context, 8).toFloat()
                setColor(Color.parseColor(if (isActive) accent else "#1A2230"))
                setStroke(dp(context, 1), Color.parseColor(if (isActive) accent else COLOR_TILE_BORDER))
            }
        }
    }

    fun styleFeelButtons(
        context: Context,
        buttons: Map<HeadshotFeel, TextView>,
        selected: HeadshotFeel
    ) {
        buttons.forEach { (feel, tv) ->
            val isActive = feel == selected
            val accent = when (feel) {
                HeadshotFeel.STEADY -> COLOR_AMBER
                HeadshotFeel.PRO -> COLOR_EMERALD
                HeadshotFeel.SNAP -> COLOR_CYAN
            }
            tv.setTextColor(Color.parseColor(if (isActive) accent else COLOR_TEXT_SECONDARY))
            tv.background = GradientDrawable().apply {
                cornerRadius = dp(context, 7).toFloat()
                setColor(Color.parseColor(if (isActive) "#262E3D" else "#141A24"))
                setStroke(dp(context, 1), Color.parseColor(if (isActive) accent else COLOR_TILE_BORDER))
            }
        }
    }

    fun styleTimerButton(button: TextView, context: Context, formatted: String, isRunning: Boolean) {
        button.text = if (isRunning) "● $formatted" else formatted
        val accent = if (isRunning) COLOR_EMERALD else COLOR_CYAN
        button.setTextColor(Color.parseColor(accent))
        button.background = GradientDrawable().apply {
            cornerRadius = dp(context, 99).toFloat()
            setColor(Color.parseColor(if (isRunning) "#2200E676" else "#1A00E5FF"))
            setStroke(dp(context, 1), Color.parseColor(if (isRunning) "#7700E676" else "#5500E5FF"))
        }
    }

    fun styleCalLockButton(button: TextView, context: Context, isLocked: Boolean) {
        button.text = if (isLocked) "UNLOCK" else "LOCK"
        val accent = if (isLocked) COLOR_EMERALD else COLOR_AMBER
        button.setTextColor(Color.parseColor(COLOR_VOID))
        button.background = GradientDrawable().apply {
            cornerRadius = dp(context, 8).toFloat()
            setColor(Color.parseColor(accent))
        }
    }

    fun buildBubbleView(context: Context): HudBubbleRefs {
        val bg = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.parseColor("#F5141A24"), Color.parseColor("#F80A0D12"))
        ).apply {
            shape = GradientDrawable.OVAL
            setStroke(dp(context, 1), Color.parseColor(COLOR_CYAN))
        }

        val root = FrameLayout(context).apply {
            background = bg
            elevation = dp(context, 16).toFloat()
        }

        val innerRing = View(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ).apply {
                val m = dp(context, 4)
                setMargins(m, m, m, m)
            }
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.TRANSPARENT)
                setStroke(dp(context, 1), Color.parseColor("#2AFFFFFF"))
            }
        }
        root.addView(innerRing)

        val centerCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        val label = TextView(context).apply {
            text = "PRO"
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            textSize = 11.5f
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        val sub = TextView(context).apply {
            text = "HUD"
            setTextColor(Color.parseColor(COLOR_CYAN))
            textSize = 7.8f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
        }
        centerCol.addView(label)
        centerCol.addView(sub)
        root.addView(centerCol)

        val dot = View(context).apply {
            layoutParams = FrameLayout.LayoutParams(dp(context, 10), dp(context, 10)).apply {
                gravity = Gravity.TOP or Gravity.END
                topMargin = dp(context, 4)
                marginEnd = dp(context, 4)
            }
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor(COLOR_EMERALD))
                setStroke(dp(context, 1), Color.parseColor(COLOR_VOID))
            }
        }
        root.addView(dot)

        return HudBubbleRefs(root, bg, label, sub, dot)
    }

    fun buildGameSpaceEdgeBar(context: Context): HudEdgeBarRefs {
        val bg = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.parseColor("#F2121822"),
                Color.parseColor("#F50C1016")
            )
        ).apply {
            val r = dp(context, 14).toFloat()
            cornerRadii = floatArrayOf(r, r, 0f, 0f, 0f, 0f, r, r)
            setStroke(dp(context, 1), Color.parseColor(COLOR_SPECULAR_RIM))
        }

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = bg
            elevation = dp(context, 16).toFloat()
            setPadding(dp(context, 5), dp(context, 8), dp(context, 4), dp(context, 8))
            contentDescription = "Open ULTRA FPS Pro Game Space"
        }

        val glowBar = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(dp(context, 3), dp(context, 46)).apply {
                bottomMargin = dp(context, 4)
            }
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(
                    Color.parseColor(COLOR_EMERALD),
                    Color.parseColor(COLOR_CYAN)
                )
            ).apply { cornerRadius = dp(context, 99).toFloat() }
        }
        val tag = TextView(context).apply {
            text = "◀"
            setTextColor(Color.parseColor(COLOR_CYAN))
            textSize = 9.0f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(glowBar)
        root.addView(tag)
        return HudEdgeBarRefs(root, bg, glowBar, tag)
    }

    fun buildGameSpaceWelcomeBanner(
        context: Context,
        gameName: String,
        hzLabel: String,
        sensiLabel: String
    ): LinearLayout {
        val bg = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(
                Color.parseColor("#F60D1117"),
                Color.parseColor("#F6141C28"),
                Color.parseColor("#F60D1117")
            )
        ).apply {
            cornerRadius = dp(context, 99).toFloat()
            setStroke(dp(context, 1), Color.parseColor(COLOR_SPECULAR_RIM))
        }

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = bg
            elevation = dp(context, 16).toFloat()
            setPadding(dp(context, 16), dp(context, 9), dp(context, 16), dp(context, 9))
        }

        val accentBar = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(dp(context, 3), dp(context, 24)).apply {
                marginEnd = dp(context, 10)
            }
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.parseColor(COLOR_EMERALD), Color.parseColor(COLOR_CYAN))
            ).apply { cornerRadius = dp(context, 99).toFloat() }
        }

        val col = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val title = TextView(context).apply {
            text = "GAME SPACE ACTIVE • BOOST ON"
            setTextColor(Color.parseColor(COLOR_EMERALD))
            textSize = 10.0f
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val sub = TextView(context).apply {
            text = "$gameName  •  $hzLabel  •  $sensiLabel"
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            textSize = 9.2f
            typeface = Typeface.MONOSPACE
            maxLines = 1
        }
        col.addView(title)
        col.addView(sub)

        root.addView(accentBar)
        root.addView(col)
        return root
    }

    fun styleBoostButton(button: TextView, context: Context, isActive: Boolean) {
        button.text = if (isActive) "BOOST OFF" else "BOOST ON"
        button.setTextColor(Color.parseColor(if (isActive) COLOR_CRIMSON else COLOR_VOID))
        button.background = GradientDrawable().apply {
            cornerRadius = dp(context, 10).toFloat()
            setColor(Color.parseColor(if (isActive) "#26121A" else COLOR_CYAN))
            if (isActive) setStroke(dp(context, 1), Color.parseColor("#88FF4B6E"))
        }
    }

    fun styleQuickToggle(
        button: TextView,
        context: Context,
        label: String,
        isActive: Boolean,
        activeHex: String
    ) {
        button.text = label
        button.setTextColor(Color.parseColor(if (isActive) activeHex else COLOR_TEXT_SECONDARY))
        button.background = GradientDrawable().apply {
            cornerRadius = dp(context, 8).toFloat()
            setColor(Color.parseColor(if (isActive) "#222B3B" else COLOR_TILE_BG))
            setStroke(dp(context, 1), Color.parseColor(if (isActive) activeHex else COLOR_TILE_BORDER))
        }
    }

    private fun stepperPill(context: Context, label: String, accentHex: String): TextView = TextView(context).apply {
        text = label
        gravity = Gravity.CENTER
        setTextColor(Color.parseColor(accentHex))
        textSize = 8.8f
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
        setPadding(dp(context, 8), dp(context, 5), dp(context, 8), dp(context, 5))
        background = GradientDrawable().apply {
            cornerRadius = dp(context, 8).toFloat()
            setColor(Color.parseColor("#202938"))
            setStroke(dp(context, 1), Color.parseColor(accentHex))
        }
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
    }

    private fun iconAction(
        context: Context,
        drawableRes: Int,
        tintHex: String,
        desc: String,
        onClick: () -> Unit
    ): ImageView = ImageView(context).apply {
        val size = dp(context, 26)
        layoutParams = LinearLayout.LayoutParams(size, size).apply { marginStart = dp(context, 3) }
        setPadding(dp(context, 5), dp(context, 5), dp(context, 5), dp(context, 5))
        setImageDrawable(ContextCompat.getDrawable(context, drawableRes))
        setColorFilter(Color.parseColor(tintHex))
        contentDescription = desc
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor("#AA1C2432"))
            setStroke(dp(context, 1), Color.parseColor(COLOR_TILE_BORDER))
        }
        setOnClickListener { onClick() }
    }

    private fun compactTelemetryChip(
        context: Context,
        label: String,
        initial: String,
        accentHex: String
    ): Pair<LinearLayout, TextView> {
        val box = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(context, 4), dp(context, 4), dp(context, 4), dp(context, 4))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 9).toFloat()
                setColor(Color.parseColor(COLOR_TILE_BG))
                setStroke(dp(context, 1), Color.parseColor(COLOR_TILE_BORDER))
            }
        }
        val labelView = TextView(context).apply {
            text = label
            setTextColor(Color.parseColor(accentHex))
            textSize = 7.2f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            letterSpacing = 0.05f
        }
        val valueView = TextView(context).apply {
            text = initial
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            textSize = 10.2f
            typeface = Typeface.MONOSPACE
            maxLines = 1
        }
        box.addView(labelView)
        box.addView(valueView)
        return box to valueView
    }

    private fun actionPill(
        context: Context,
        label: String,
        bgHex: String,
        textHex: String,
        weight: Float,
        strokeHex: String? = null
    ): TextView = TextView(context).apply {
        text = label
        gravity = Gravity.CENTER
        setTextColor(Color.parseColor(textHex))
        textSize = 9.0f
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
        setPadding(dp(context, 4), dp(context, 7), dp(context, 4), dp(context, 7))
        maxLines = 1
        background = GradientDrawable().apply {
            cornerRadius = dp(context, 9).toFloat()
            setColor(Color.parseColor(bgHex))
            if (strokeHex != null) setStroke(dp(context, 1), Color.parseColor(strokeHex))
        }
        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight)
    }
}
