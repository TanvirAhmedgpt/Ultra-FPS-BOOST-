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
import com.example.model.WeaponClass

internal data class HudPanelRefs(
    val root: LinearLayout,
    val background: GradientDrawable,
    val statusDot: View,
    val profileText: TextView,
    val fpsValue: TextView,
    val hzValue: TextView,
    val tempValue: TextView,
    val pingValue: TextView,
    val weaponButtons: Map<WeaponClass, TextView>,
    val weaponSensiRow1Text: TextView,
    val weaponSensiRow2Text: TextView,
    val weaponTipText: TextView,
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

    // Flagship ROG / RedMagic Cyber-Dark Palette
    const val COLOR_GLASS_TOP = "#F6081122"
    const val COLOR_GLASS_MID = "#F80C172E"
    const val COLOR_GLASS_BOTTOM = "#F9040710"
    const val COLOR_TILE_BG = "#BA0E1930"
    const val COLOR_TILE_BORDER = "#702C4E86"
    const val COLOR_CYAN = "#00E5FF"
    const val COLOR_BLUE = "#2979FF"
    const val COLOR_PURPLE = "#B36BFF"
    const val COLOR_EMERALD = "#00E676"
    const val COLOR_AMBER = "#FFB300"
    const val COLOR_CRIMSON = "#FF3D5A"
    const val COLOR_TEXT_PRIMARY = "#F6FAFF"
    const val COLOR_TEXT_SECONDARY = "#9BB2D4"
    const val COLOR_VOID = "#02050B"

    fun dp(context: Context, value: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        context.resources.displayMetrics
    ).toInt()

    /**
     * Single unified Flagship Gaming HUD Dock.
     * - 4 distinct, clearly-labeled Weapon Tabs (1-TAP | SMG | AR | AWM) — zero hidden cycling!
     * - Complete Free Fire OB46–OB50+ 0–200 scale readout + technique tip.
     * - Live DPI -/+ tuner + Draggable/Lockable Fire-Button Calibrator deck.
     */
    fun buildExpandedPanel(
        context: Context,
        onMinimize: () -> Unit,
        onHide: () -> Unit,
        onClosePanelOnly: () -> Unit,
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
            val r = dp(context, 18).toFloat()
            val cut = dp(context, 6).toFloat()
            cornerRadii = floatArrayOf(r, r, cut, cut, r, r, cut, cut)
            setStroke(dp(context, 2), Color.parseColor(COLOR_CYAN))
        }

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = bg
            setPadding(dp(context, 11), dp(context, 9), dp(context, 11), dp(context, 9))
            elevation = dp(context, 16).toFloat()
        }

        // Top Neon Header Strip
        val headerRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val statusDot = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(dp(context, 9), dp(context, 9)).apply {
                marginEnd = dp(context, 7)
            }
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor(COLOR_EMERALD))
                setStroke(dp(context, 1), Color.parseColor(COLOR_CYAN))
            }
        }

        val titleCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val brandText = TextView(context).apply {
            text = "ULTRA FPS • PRO TURBO"
            setTextColor(Color.parseColor(COLOR_CYAN))
            textSize = 11.5f
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            letterSpacing = 0.09f
        }

        val profileText = TextView(context).apply {
            text = "Headshot Lab • 0–200 Scale"
            setTextColor(Color.parseColor(COLOR_TEXT_SECONDARY))
            textSize = 9.2f
            maxLines = 1
        }
        titleCol.addView(brandText)
        titleCol.addView(profileText)

        val minBtn = iconAction(context, R.drawable.ic_hud_minimize, COLOR_CYAN, "Minimize to Bubble") { onMinimize() }
        val hideBtn = iconAction(context, R.drawable.ic_hud_hide, COLOR_PURPLE, "Hide") { onHide() }
        val closeBtn = iconAction(context, R.drawable.ic_hud_close, COLOR_CRIMSON, "Close Panel") { onClosePanelOnly() }

        headerRow.addView(statusDot)
        headerRow.addView(titleCol)
        headerRow.addView(minBtn)
        headerRow.addView(hideBtn)
        headerRow.addView(closeBtn)
        root.addView(headerRow)

        // Glowing Accent Divider
        root.addView(View(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(context, 2)
            ).apply {
                topMargin = dp(context, 5)
                bottomMargin = dp(context, 6)
            }
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(
                    Color.parseColor(COLOR_CYAN),
                    Color.parseColor(COLOR_BLUE),
                    Color.parseColor(COLOR_PURPLE),
                    Color.parseColor("#22B36BFF")
                )
            ).apply { cornerRadius = dp(context, 99).toFloat() }
        })

        // Compact 1x4 Telemetry Strip (FPS | HZ | TEMP | PING)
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

        // WEAPON SELECTOR CARD: 4 DISTINCT BUTTONS (1-TAP | SMG | AR | AWM)
        val weaponBox = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 8), dp(context, 6), dp(context, 8), dp(context, 6))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(context, 6) }
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.parseColor("#CC111D38"), Color.parseColor("#CC1B1536"))
            ).apply {
                cornerRadius = dp(context, 12).toFloat()
                setStroke(dp(context, 1), Color.parseColor("#8800E5FF"))
            }
        }
        val weaponLabel = TextView(context).apply {
            text = "SELECT WEAPON MODE (0–200 SCALE)"
            setTextColor(Color.parseColor(COLOR_EMERALD))
            textSize = 8f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            letterSpacing = 0.06f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(context, 4) }
        }
        weaponBox.addView(weaponLabel)

        val weaponBtnRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(context, 5) }
        }
        val weaponButtons = linkedMapOf<WeaponClass, TextView>()
        WeaponClass.entries.forEachIndexed { idx, wc ->
            val btn = actionPill(context, wc.shortCode, "#13203A", COLOR_TEXT_SECONDARY, 1f, COLOR_TILE_BORDER).apply {
                if (idx > 0) {
                    layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 3) }
                }
                setPadding(dp(context, 3), dp(context, 5), dp(context, 3), dp(context, 5))
                textSize = 8.8f
                setOnClickListener { onSelectWeapon(wc) }
            }
            weaponButtons[wc] = btn
            weaponBtnRow.addView(btn)
        }
        weaponBox.addView(weaponBtnRow)

        val weaponSensiRow1 = TextView(context).apply {
            text = "GEN 190 • RED 180 • 2X 156"
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            textSize = 9.2f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
            maxLines = 1
        }
        val weaponSensiRow2 = TextView(context).apply {
            text = "4X 144 • SNP 96 • FIRE 42%"
            setTextColor(Color.parseColor(COLOR_CYAN))
            textSize = 9.2f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
            maxLines = 1
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(context, 2) }
        }
        val weaponTipText = TextView(context).apply {
            text = "Chest start • Short J-drag up"
            setTextColor(Color.parseColor(COLOR_AMBER))
            textSize = 8.5f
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

        // Live DPI & Touch Fine-Tuner Deck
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
                setColor(Color.parseColor("#BD121E38"))
                setStroke(dp(context, 1), Color.parseColor("#77B36BFF"))
            }
        }
        val dpiMinusBtn = stepperPill(context, "DPI -", COLOR_CYAN).apply { setOnClickListener { onDpiMinus() } }
        val dpiReadout = TextView(context).apply {
            text = "+4% • 403"
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            textSize = 9.2f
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
                setColor(Color.parseColor("#CC1B1908"))
                setStroke(dp(context, 1), Color.parseColor(COLOR_AMBER))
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
            textSize = 9.2f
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
        val aimQuickBtn = actionPill(context, "AIM", "#142038", COLOR_TEXT_SECONDARY, 1f, COLOR_TILE_BORDER).apply {
            setOnClickListener { onToggleAim() }
        }
        val railQuickBtn = actionPill(context, "RAIL", "#142038", COLOR_TEXT_SECONDARY, 1f, COLOR_TILE_BORDER).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 3) }
            setOnClickListener { onToggleRail() }
        }
        val calQuickBtn = actionPill(context, "CAL", "#142038", COLOR_TEXT_SECONDARY, 0.9f, COLOR_TILE_BORDER).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 3) }
            setOnClickListener { onToggleFireCal() }
        }
        val sensiQuickBtn = actionPill(context, "SMH", "#142038", COLOR_TEXT_SECONDARY, 1.05f, COLOR_TILE_BORDER).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 3) }
            setOnClickListener { onCycleSensi() }
        }
        val dndQuickBtn = actionPill(context, "DND", "#142038", COLOR_TEXT_SECONDARY, 0.9f, COLOR_TILE_BORDER).apply {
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
        val trimBtn = actionPill(context, "TRIM", "#182948", COLOR_CYAN, 0.85f, COLOR_CYAN).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 4) }
            setOnClickListener { onTrim() }
        }
        val pingBtn = actionPill(context, "PING", "#1F173C", COLOR_PURPLE, 0.85f, COLOR_PURPLE).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 4) }
            setOnClickListener { onPing() }
        }
        val appQuickBtn = actionPill(context, "APP", "#142038", COLOR_EMERALD, 0.78f, COLOR_EMERALD).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 4) }
            setOnClickListener { onOpenApp() }
        }
        actionRow.addView(boostToggleBtn)
        actionRow.addView(trimBtn)
        actionRow.addView(pingBtn)
        actionRow.addView(appQuickBtn)
        root.addView(actionRow)

        val devCredit = TextView(context).apply {
            text = "ULTRA FPS PRO v2.2 • BY MOHAMMAD TANVIR AHMED"
            setTextColor(Color.parseColor("#88A9C4E4"))
            textSize = 7.3f
            letterSpacing = 0.05f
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
            fpsValue = fpsVal,
            hzValue = hzVal,
            tempValue = tempVal,
            pingValue = pingVal,
            weaponButtons = weaponButtons,
            weaponSensiRow1Text = weaponSensiRow1,
            weaponSensiRow2Text = weaponSensiRow2,
            weaponTipText = weaponTipText,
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

    fun styleWeaponButtons(
        context: Context,
        buttons: Map<WeaponClass, TextView>,
        selected: WeaponClass
    ) {
        buttons.forEach { (wc, tv) ->
            val isActive = wc == selected
            val accent = when (wc) {
                WeaponClass.ONE_TAP -> COLOR_CYAN
                WeaponClass.SMG_DRAG -> COLOR_EMERALD
                WeaponClass.AR_PRECISION -> COLOR_PURPLE
                WeaponClass.AWM_SNIPER -> COLOR_AMBER
            }
            tv.setTextColor(Color.parseColor(if (isActive) COLOR_VOID else COLOR_TEXT_SECONDARY))
            tv.background = GradientDrawable().apply {
                cornerRadius = dp(context, 8).toFloat()
                setColor(Color.parseColor(if (isActive) accent else "#13203A"))
                setStroke(dp(context, 1), Color.parseColor(if (isActive) accent else COLOR_TILE_BORDER))
            }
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
            intArrayOf(Color.parseColor("#F20B1936"), Color.parseColor("#F6040812"))
        ).apply {
            shape = GradientDrawable.OVAL
            setStroke(dp(context, 2), Color.parseColor(COLOR_CYAN))
        }

        val root = FrameLayout(context).apply {
            background = bg
            elevation = dp(context, 14).toFloat()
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
                setStroke(dp(context, 1), Color.parseColor("#66B36BFF"))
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
            setTextColor(Color.parseColor(COLOR_CYAN))
            textSize = 11.5f
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        val sub = TextView(context).apply {
            text = "HUD"
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            textSize = 8f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
        }
        centerCol.addView(label)
        centerCol.addView(sub)
        root.addView(centerCol)

        val dot = View(context).apply {
            layoutParams = FrameLayout.LayoutParams(dp(context, 11), dp(context, 11)).apply {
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
                Color.parseColor("#F0091630"),
                Color.parseColor("#F5111B3B"),
                Color.parseColor("#F0050A16")
            )
        ).apply {
            val r = dp(context, 15).toFloat()
            cornerRadii = floatArrayOf(r, r, 0f, 0f, 0f, 0f, r, r)
            setStroke(dp(context, 2), Color.parseColor(COLOR_CYAN))
        }

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = bg
            elevation = dp(context, 14).toFloat()
            setPadding(dp(context, 5), dp(context, 8), dp(context, 4), dp(context, 8))
            contentDescription = "Open ULTRA FPS Pro Game Turbo"
        }

        val glowBar = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(dp(context, 4), dp(context, 46)).apply {
                bottomMargin = dp(context, 4)
            }
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(
                    Color.parseColor(COLOR_EMERALD),
                    Color.parseColor(COLOR_CYAN),
                    Color.parseColor(COLOR_PURPLE)
                )
            ).apply { cornerRadius = dp(context, 99).toFloat() }
        }
        val tag = TextView(context).apply {
            text = "◀"
            setTextColor(Color.parseColor(COLOR_CYAN))
            textSize = 9.5f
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
                Color.parseColor("#F5071226"),
                Color.parseColor("#F5141E42"),
                Color.parseColor("#F5071226")
            )
        ).apply {
            cornerRadius = dp(context, 99).toFloat()
            setStroke(dp(context, 2), Color.parseColor(COLOR_CYAN))
        }

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = bg
            elevation = dp(context, 14).toFloat()
            setPadding(dp(context, 16), dp(context, 9), dp(context, 16), dp(context, 9))
        }

        val accentBar = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(dp(context, 4), dp(context, 24)).apply {
                marginEnd = dp(context, 10)
            }
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.parseColor(COLOR_EMERALD), Color.parseColor(COLOR_CYAN))
            ).apply { cornerRadius = dp(context, 99).toFloat() }
        }

        val col = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val title = TextView(context).apply {
            text = "HEADSHOT TURBO READY • BOOST ON"
            setTextColor(Color.parseColor(COLOR_CYAN))
            textSize = 10.5f
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val sub = TextView(context).apply {
            text = "$gameName  •  $hzLabel  •  $sensiLabel"
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            textSize = 9.5f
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
            setColor(Color.parseColor(if (isActive) "#2D101B" else COLOR_CYAN))
            if (isActive) setStroke(dp(context, 1), Color.parseColor(COLOR_CRIMSON))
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
            cornerRadius = dp(context, 9).toFloat()
            setColor(Color.parseColor(if (isActive) "#1C2E52" else "#121D34"))
            setStroke(dp(context, 1), Color.parseColor(if (isActive) activeHex else COLOR_TILE_BORDER))
        }
    }

    private fun stepperPill(context: Context, label: String, accentHex: String): TextView = TextView(context).apply {
        text = label
        gravity = Gravity.CENTER
        setTextColor(Color.parseColor(accentHex))
        textSize = 9.2f
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
        setPadding(dp(context, 8), dp(context, 5), dp(context, 8), dp(context, 5))
        background = GradientDrawable().apply {
            cornerRadius = dp(context, 8).toFloat()
            setColor(Color.parseColor("#182848"))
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
        val size = dp(context, 28)
        layoutParams = LinearLayout.LayoutParams(size, size).apply { marginStart = dp(context, 4) }
        setPadding(dp(context, 5), dp(context, 5), dp(context, 5), dp(context, 5))
        setImageDrawable(ContextCompat.getDrawable(context, drawableRes))
        setColorFilter(Color.parseColor(tintHex))
        contentDescription = desc
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor("#88172644"))
            setStroke(dp(context, 1), Color.parseColor("#779EB0CC"))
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
                setStroke(dp(context, 1), Color.parseColor("#552C4E86"))
            }
        }
        val labelView = TextView(context).apply {
            text = label
            setTextColor(Color.parseColor(accentHex))
            textSize = 7.5f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            letterSpacing = 0.05f
        }
        val valueView = TextView(context).apply {
            text = initial
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            textSize = 10.5f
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
        textSize = 9.2f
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
