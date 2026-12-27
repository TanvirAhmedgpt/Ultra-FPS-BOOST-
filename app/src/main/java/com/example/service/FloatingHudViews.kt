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

internal data class HudPanelRefs(
    val root: LinearLayout,
    val background: GradientDrawable,
    val statusDot: View,
    val profileText: TextView,
    val fpsValue: TextView,
    val frameTimeValue: TextView,
    val hzValue: TextView,
    val ramValue: TextView,
    val batteryValue: TextView,
    val tempValue: TextView,
    val pingValue: TextView,
    val boostStatusValue: TextView,
    val dpiMinusButton: TextView,
    val dpiReadoutText: TextView,
    val dpiPlusButton: TextView,
    val dpiResetButton: TextView,
    val boostToggleButton: TextView,
    val trimButton: TextView,
    val pingButton: TextView,
    val dndQuickButton: TextView,
    val aimQuickButton: TextView,
    val sensiQuickButton: TextView,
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

internal data class HudBubbleQuickBarRefs(
    val root: LinearLayout,
    val minusButton: TextView,
    val valueText: TextView,
    val plusButton: TextView,
    val resetButton: TextView,
    val fullHudButton: TextView
)

internal data class HudEdgeBarRefs(
    val root: LinearLayout,
    val background: GradientDrawable,
    val glowBar: View
)

internal object FloatingHudViews {

    // ROG / Game Turbo Dark Cyber Glass Palette
    const val COLOR_GLASS_TOP = "#F2091224"
    const val COLOR_GLASS_BOTTOM = "#F5040812"
    const val COLOR_TILE_BG = "#AA101B32"
    const val COLOR_TILE_BORDER = "#662C4E82"
    const val COLOR_CYAN = "#00E5FF"
    const val COLOR_BLUE = "#2979FF"
    const val COLOR_PURPLE = "#9D6BFF"
    const val COLOR_EMERALD = "#10B981"
    const val COLOR_AMBER = "#F59E0B"
    const val COLOR_CRIMSON = "#FF4757"
    const val COLOR_TEXT_PRIMARY = "#F4F8FF"
    const val COLOR_TEXT_SECONDARY = "#9EB3D1"
    const val COLOR_VOID = "#03060C"

    fun dp(context: Context, value: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        context.resources.displayMetrics
    ).toInt()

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
                Color.parseColor("#F40B162C"),
                Color.parseColor(COLOR_GLASS_BOTTOM)
            )
        ).apply {
            val r = dp(context, 18).toFloat()
            cornerRadii = floatArrayOf(r, r, dp(context, 6).toFloat(), dp(context, 6).toFloat(), r, r, dp(context, 6).toFloat(), dp(context, 6).toFloat())
            setStroke(dp(context, 2), Color.parseColor(COLOR_CYAN))
        }

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = bg
            setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10))
            elevation = dp(context, 14).toFloat()
        }

        // Top Neon Header Strip: Live Dot + GAME TURBO Badge + Controls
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
            text = "ULTRA FPS • TURBO"
            setTextColor(Color.parseColor(COLOR_CYAN))
            textSize = 11.5f
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            letterSpacing = 0.09f
        }

        val profileText = TextView(context).apply {
            text = "Game Space Standby"
            setTextColor(Color.parseColor(COLOR_TEXT_SECONDARY))
            textSize = 9.5f
            maxLines = 1
        }
        titleCol.addView(brandText)
        titleCol.addView(profileText)

        val minBtn = iconAction(context, R.drawable.ic_hud_minimize, COLOR_CYAN, "Minimize to Bubble") {
            onMinimize()
        }
        val hideBtn = iconAction(context, R.drawable.ic_hud_hide, COLOR_PURPLE, "Hide") {
            onHide()
        }
        val closeBtn = iconAction(context, R.drawable.ic_hud_close, COLOR_CRIMSON, "Close Panel") {
            onClosePanelOnly()
        }

        headerRow.addView(statusDot)
        headerRow.addView(titleCol)
        headerRow.addView(minBtn)
        headerRow.addView(hideBtn)
        headerRow.addView(closeBtn)
        root.addView(headerRow)

        // Glowing Cyber Divider
        root.addView(View(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(context, 2)
            ).apply {
                topMargin = dp(context, 6)
                bottomMargin = dp(context, 7)
            }
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(
                    Color.parseColor(COLOR_CYAN),
                    Color.parseColor(COLOR_BLUE),
                    Color.parseColor(COLOR_PURPLE),
                    Color.parseColor("#229D6BFF")
                )
            ).apply {
                cornerRadius = dp(context, 99).toFloat()
            }
        })

        // 2x4 Tactical Telemetry Cards with left neon accent bar
        val (fpsCell, fpsVal) = tacticalMetricTile(context, "HUD FPS", "--", COLOR_CYAN)
        val (ftCell, ftVal) = tacticalMetricTile(context, "FRAME", "-- ms", COLOR_BLUE)
        val (hzCell, hzVal) = tacticalMetricTile(context, "DISPLAY", "-- Hz", COLOR_PURPLE)
        val (ramCell, ramVal) = tacticalMetricTile(context, "RAM", "--%", COLOR_CYAN)
        val (batCell, batVal) = tacticalMetricTile(context, "BATTERY", "--%", COLOR_EMERALD)
        val (tempCell, tempVal) = tacticalMetricTile(context, "TEMP", "--°C", COLOR_AMBER)
        val (pingCell, pingVal) = tacticalMetricTile(context, "PING", "-- ms", COLOR_BLUE)
        val (boostCell, boostVal) = tacticalMetricTile(context, "TURBO", "OFF", COLOR_TEXT_SECONDARY)

        root.addView(metricRow(context, fpsCell, ftCell))
        root.addView(metricRow(context, hzCell, ramCell))
        root.addView(metricRow(context, batCell, tempCell))
        root.addView(metricRow(context, pingCell, boostCell))

        // Live Headshot Sensi / DPI Fine-Tuner Deck right inside the HUD!
        val dpiContainer = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(context, 6), dp(context, 5), dp(context, 6), dp(context, 5))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(context, 3)
                bottomMargin = dp(context, 6)
            }
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 10).toFloat()
                setColor(Color.parseColor("#B5131E38"))
                setStroke(dp(context, 1), Color.parseColor("#779D6BFF"))
            }
        }

        val dpiMinusBtn = stepperPill(context, "DPI -", COLOR_CYAN).apply {
            setOnClickListener { onDpiMinus() }
        }
        val dpiReadout = TextView(context).apply {
            text = "SEN +4%"
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            textSize = 9.5f
            typeface = Typeface.MONOSPACE
            maxLines = 1
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.3f)
        }
        val dpiPlusBtn = stepperPill(context, "DPI +", COLOR_PURPLE).apply {
            setOnClickListener { onDpiPlus() }
        }
        val dpiResetBtn = stepperPill(context, "RST", COLOR_AMBER).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 4) }
            setOnClickListener { onDpiReset() }
        }
        dpiContainer.addView(dpiMinusBtn)
        dpiContainer.addView(dpiReadout)
        dpiContainer.addView(dpiPlusBtn)
        dpiContainer.addView(dpiResetBtn)
        root.addView(dpiContainer)

        // Tactical Quick-Toggle Row (DND / AIM / SENSI / APP)
        val quickRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(context, 6)
            }
        }
        val dndQuickBtn = actionPill(context, "DND", "#142038", COLOR_TEXT_SECONDARY, 1f, COLOR_TILE_BORDER).apply {
            setOnClickListener { onToggleDnd() }
        }
        val aimQuickBtn = actionPill(context, "AIM", "#142038", COLOR_TEXT_SECONDARY, 1f, COLOR_TILE_BORDER).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 4) }
            setOnClickListener { onToggleAim() }
        }
        val sensiQuickBtn = actionPill(context, "SMH", "#142038", COLOR_TEXT_SECONDARY, 1.15f, COLOR_TILE_BORDER).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 4) }
            setOnClickListener { onCycleSensi() }
        }
        val appQuickBtn = actionPill(context, "APP", "#182948", COLOR_CYAN, 0.9f, COLOR_CYAN).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 4) }
            setOnClickListener { onOpenApp() }
        }
        quickRow.addView(dndQuickBtn)
        quickRow.addView(aimQuickBtn)
        quickRow.addView(sensiQuickBtn)
        quickRow.addView(appQuickBtn)
        root.addView(quickRow)

        // Primary Power Row: BOOST ON/OFF + TRIM + PING
        val actionRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val boostToggleBtn = actionPill(context, "BOOST ON", COLOR_CYAN, COLOR_VOID, 1.45f).apply {
            setOnClickListener { onToggleBoost() }
        }
        val trimBtn = actionPill(context, "TRIM", "#182948", COLOR_CYAN, 0.9f, COLOR_CYAN).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 5) }
            setOnClickListener { onTrim() }
        }
        val pingBtn = actionPill(context, "PING", "#1F173C", COLOR_PURPLE, 0.9f, COLOR_PURPLE).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 5) }
            setOnClickListener { onPing() }
        }

        actionRow.addView(boostToggleBtn)
        actionRow.addView(trimBtn)
        actionRow.addView(pingBtn)
        root.addView(actionRow)

        val devCredit = TextView(context).apply {
            text = "PRO ARCHITECTURE BY MOHAMMAD TANVIR AHMED"
            setTextColor(Color.parseColor("#88A9C4E4"))
            textSize = 7.5f
            letterSpacing = 0.04f
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(context, 5)
            }
        }
        root.addView(devCredit)

        return HudPanelRefs(
            root = root,
            background = bg,
            statusDot = statusDot,
            profileText = profileText,
            fpsValue = fpsVal,
            frameTimeValue = ftVal,
            hzValue = hzVal,
            ramValue = ramVal,
            batteryValue = batVal,
            tempValue = tempVal,
            pingValue = pingVal,
            boostStatusValue = boostVal,
            dpiMinusButton = dpiMinusBtn,
            dpiReadoutText = dpiReadout,
            dpiPlusButton = dpiPlusBtn,
            dpiResetButton = dpiResetBtn,
            boostToggleButton = boostToggleBtn,
            trimButton = trimBtn,
            pingButton = pingBtn,
            dndQuickButton = dndQuickBtn,
            aimQuickButton = aimQuickBtn,
            sensiQuickButton = sensiQuickBtn,
            appQuickButton = appQuickBtn,
            minimizeButton = minBtn,
            hideButton = hideBtn,
            closeButton = closeBtn
        )
    }

    fun buildBubbleView(context: Context): HudBubbleRefs {
        val bg = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.parseColor("#EE0B1932"), Color.parseColor("#F2040812"))
        ).apply {
            shape = GradientDrawable.OVAL
            setStroke(dp(context, 2), Color.parseColor(COLOR_CYAN))
        }

        val root = FrameLayout(context).apply {
            background = bg
            elevation = dp(context, 12).toFloat()
        }

        // Inner neon accent ring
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
                setStroke(dp(context, 1), Color.parseColor("#559D6BFF"))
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
            text = "60"
            setTextColor(Color.parseColor(COLOR_CYAN))
            textSize = 12f
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        val sub = TextView(context).apply {
            text = "DPI+"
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

    /**
     * Compact Floating Bubble Quick-DPI Pill:
     * Opens right beside the Bubble so players can tap [DPI -] / [DPI +] / [Reset] / [HUD]
     * inside Free Fire Training Ground without leaving their match.
     */
    fun buildBubbleQuickBar(
        context: Context,
        onDpiMinus: () -> Unit,
        onDpiPlus: () -> Unit,
        onResetDpi: () -> Unit,
        onOpenFullHud: () -> Unit
    ): HudBubbleQuickBarRefs {
        val bg = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(
                Color.parseColor("#F4081226"),
                Color.parseColor("#F40E1A36")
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
            setPadding(dp(context, 8), dp(context, 6), dp(context, 8), dp(context, 6))
        }

        val minusBtn = stepperPill(context, "DPI -", COLOR_CYAN).apply {
            setOnClickListener { onDpiMinus() }
        }
        val valueText = TextView(context).apply {
            text = "+4%"
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            textSize = 10f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
            setPadding(dp(context, 8), 0, dp(context, 8), 0)
        }
        val plusBtn = stepperPill(context, "DPI +", COLOR_PURPLE).apply {
            setOnClickListener { onDpiPlus() }
        }
        val resetBtn = stepperPill(context, "↺", COLOR_AMBER).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 5) }
            setOnClickListener { onResetDpi() }
        }
        val fullHudBtn = stepperPill(context, "HUD", COLOR_EMERALD).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 5) }
            setOnClickListener { onOpenFullHud() }
        }

        root.addView(minusBtn)
        root.addView(valueText)
        root.addView(plusBtn)
        root.addView(resetBtn)
        root.addView(fullHudBtn)

        return HudBubbleQuickBarRefs(root, minusBtn, valueText, plusBtn, resetBtn, fullHudBtn)
    }

    /**
     * Pro ROG / Game Turbo glowing screen-edge trigger handle.
     * Clearly visible yet compact; tap or swipe left to expand the full Gaming Dock.
     */
    fun buildGameSpaceEdgeBar(context: Context): HudEdgeBarRefs {
        val bg = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.parseColor("#E80B1933"),
                Color.parseColor("#F0060B18")
            )
        ).apply {
            val r = dp(context, 14).toFloat()
            cornerRadii = floatArrayOf(r, r, 0f, 0f, 0f, 0f, r, r)
            setStroke(dp(context, 2), Color.parseColor(COLOR_CYAN))
        }

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = bg
            elevation = dp(context, 12).toFloat()
            setPadding(dp(context, 5), dp(context, 10), dp(context, 4), dp(context, 10))
            contentDescription = "Open ULTRA FPS Game Turbo"
        }

        val glowBar = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(dp(context, 4), dp(context, 40)).apply {
                bottomMargin = dp(context, 4)
            }
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(
                    Color.parseColor(COLOR_CYAN),
                    Color.parseColor(COLOR_BLUE),
                    Color.parseColor(COLOR_PURPLE)
                )
            ).apply {
                cornerRadius = dp(context, 99).toFloat()
            }
        }
        val tag = TextView(context).apply {
            text = "◀"
            setTextColor(Color.parseColor(COLOR_CYAN))
            textSize = 9f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(glowBar)
        root.addView(tag)
        return HudEdgeBarRefs(root, bg, glowBar)
    }

    /**
     * Sleek top ROG / Game Turbo welcome strip shown ONCE when a game starts.
     */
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
                Color.parseColor("#F5111E3D"),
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
            ).apply {
                cornerRadius = dp(context, 99).toFloat()
            }
        }

        val col = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }
        val title = TextView(context).apply {
            text = "GAME TURBO ACTIVATED • BOOST ON"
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
        button.text = if (isActive) "$label ON" else label
        button.setTextColor(Color.parseColor(if (isActive) activeHex else COLOR_TEXT_SECONDARY))
        button.background = GradientDrawable().apply {
            cornerRadius = dp(context, 10).toFloat()
            setColor(Color.parseColor(if (isActive) "#192A48" else "#131F36"))
            setStroke(dp(context, 1), Color.parseColor(if (isActive) activeHex else COLOR_TILE_BORDER))
        }
    }

    private fun stepperPill(context: Context, label: String, accentHex: String): TextView = TextView(context).apply {
        text = label
        gravity = Gravity.CENTER
        setTextColor(Color.parseColor(accentHex))
        textSize = 9.5f
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
        setPadding(dp(context, 9), dp(context, 5), dp(context, 9), dp(context, 5))
        background = GradientDrawable().apply {
            cornerRadius = dp(context, 8).toFloat()
            setColor(Color.parseColor("#182846"))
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
        layoutParams = LinearLayout.LayoutParams(size, size).apply {
            marginStart = dp(context, 4)
        }
        setPadding(dp(context, 5), dp(context, 5), dp(context, 5), dp(context, 5))
        setImageDrawable(ContextCompat.getDrawable(context, drawableRes))
        setColorFilter(Color.parseColor(tintHex))
        contentDescription = desc
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor("#77192744"))
            setStroke(dp(context, 1), Color.parseColor("#669EB0CC"))
        }
        setOnClickListener { onClick() }
    }

    private fun metricRow(context: Context, left: LinearLayout, right: LinearLayout): LinearLayout {
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(context, 4)
            }
            addView(left, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = dp(context, 3)
            })
            addView(right, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(context, 3)
            })
        }
    }

    private fun tacticalMetricTile(
        context: Context,
        label: String,
        initial: String,
        accentHex: String
    ): Pair<LinearLayout, TextView> {
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(context, 6), dp(context, 5), dp(context, 7), dp(context, 5))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 9).toFloat()
                setColor(Color.parseColor(COLOR_TILE_BG))
                setStroke(dp(context, 1), Color.parseColor(COLOR_TILE_BORDER))
            }
        }
        val accentStripe = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(dp(context, 3), dp(context, 22)).apply {
                marginEnd = dp(context, 6)
            }
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 99).toFloat()
                setColor(Color.parseColor(accentHex))
            }
        }
        val col = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val labelView = TextView(context).apply {
            text = label
            setTextColor(Color.parseColor(accentHex))
            textSize = 7.5f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            letterSpacing = 0.06f
        }
        val valueView = TextView(context).apply {
            text = initial
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            textSize = 11f
            typeface = Typeface.MONOSPACE
            maxLines = 1
        }
        col.addView(labelView)
        col.addView(valueView)
        container.addView(accentStripe)
        container.addView(col)
        return container to valueView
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
        textSize = 9.5f
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
        setPadding(dp(context, 6), dp(context, 7), dp(context, 6), dp(context, 7))
        background = GradientDrawable().apply {
            cornerRadius = dp(context, 10).toFloat()
            setColor(Color.parseColor(bgHex))
            if (strokeHex != null) setStroke(dp(context, 1), Color.parseColor(strokeHex))
        }
        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight)
    }
}
