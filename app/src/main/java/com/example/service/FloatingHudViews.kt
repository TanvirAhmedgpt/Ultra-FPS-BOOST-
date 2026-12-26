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

internal data class HudEdgeBarRefs(
    val root: LinearLayout,
    val background: GradientDrawable,
    val glowBar: View
)

internal object FloatingHudViews {

    // Palette matching ULTRA FPS dark glassmorphism theme
    const val COLOR_GLASS_TOP = "#EA0C1526"
    const val COLOR_GLASS_BOTTOM = "#EB060A14"
    const val COLOR_TILE_BG = "#99121D33"
    const val COLOR_TILE_BORDER = "#552D4B7A"
    const val COLOR_CYAN = "#00E5FF"
    const val COLOR_BLUE = "#2979FF"
    const val COLOR_PURPLE = "#8B5CF6"
    const val COLOR_EMERALD = "#10B981"
    const val COLOR_AMBER = "#F59E0B"
    const val COLOR_CRIMSON = "#EF4444"
    const val COLOR_TEXT_PRIMARY = "#F1F6FF"
    const val COLOR_TEXT_SECONDARY = "#9EB0CC"
    const val COLOR_VOID = "#04070D"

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
        onOpenApp: () -> Unit
    ): HudPanelRefs {
        val bg = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                Color.parseColor(COLOR_GLASS_TOP),
                Color.parseColor(COLOR_GLASS_BOTTOM)
            )
        ).apply {
            cornerRadius = dp(context, 20).toFloat()
            setStroke(dp(context, 1), Color.parseColor(COLOR_CYAN))
        }

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = bg
            setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10))
            elevation = dp(context, 10).toFloat()
        }

        // Header Row: status dot + ULTRA FPS + profile subtitle + Minimize / Hide / Close (X)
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
                setColor(Color.parseColor(COLOR_CYAN))
            }
        }

        val titleCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val brandText = TextView(context).apply {
            text = "ULTRA FPS"
            setTextColor(Color.parseColor(COLOR_CYAN))
            textSize = 11.5f
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            letterSpacing = 0.08f
        }

        val profileText = TextView(context).apply {
            text = "Standby"
            setTextColor(Color.parseColor(COLOR_TEXT_SECONDARY))
            textSize = 9.5f
            maxLines = 1
        }
        titleCol.addView(brandText)
        titleCol.addView(profileText)

        // Control icon buttons (Minimum touch target friendly inside compact HUD)
        val minBtn = iconAction(context, android.R.drawable.ic_menu_close_clear_cancel, COLOR_CYAN, "Minimize") {
            onMinimize()
        }.apply {
            setImageResource(R.drawable.ic_hud_minimize)
            setOnClickListener { onMinimize() }
        }
        val hideBtn = iconAction(context, R.drawable.ic_hud_hide, COLOR_PURPLE, "Hide") {
            onHide()
        }
        val closeBtn = iconAction(context, R.drawable.ic_hud_close, COLOR_CRIMSON, "Close panel") {
            onClosePanelOnly()
        }

        headerRow.addView(statusDot)
        headerRow.addView(titleCol)
        headerRow.addView(minBtn)
        headerRow.addView(hideBtn)
        headerRow.addView(closeBtn)
        root.addView(headerRow)

        // Thin neon divider
        root.addView(View(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(context, 1)
            ).apply {
                topMargin = dp(context, 6)
                bottomMargin = dp(context, 6)
            }
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(
                    Color.parseColor("#AA00E5FF"),
                    Color.parseColor("#882979FF"),
                    Color.parseColor("#558B5CF6")
                )
            )
        })

        // 2-column × 4-row genuine metric grid
        val (fpsCell, fpsVal) = metricTile(context, "HUD FPS", "--", COLOR_CYAN)
        val (ftCell, ftVal) = metricTile(context, "FRAME", "-- ms", COLOR_BLUE)
        val (hzCell, hzVal) = metricTile(context, "DISPLAY", "-- Hz", COLOR_PURPLE)
        val (ramCell, ramVal) = metricTile(context, "RAM", "--%", COLOR_CYAN)
        val (batCell, batVal) = metricTile(context, "BATTERY", "--%", COLOR_EMERALD)
        val (tempCell, tempVal) = metricTile(context, "TEMP", "--°C", COLOR_AMBER)
        val (pingCell, pingVal) = metricTile(context, "PING", "-- ms", COLOR_BLUE)
        val (boostCell, boostVal) = metricTile(context, "BOOST", "OFF", COLOR_TEXT_SECONDARY)

        root.addView(metricRow(context, fpsCell, ftCell))
        root.addView(metricRow(context, hzCell, ramCell))
        root.addView(metricRow(context, batCell, tempCell))
        root.addView(metricRow(context, pingCell, boostCell))

        // Honest measurement label
        root.addView(TextView(context).apply {
            text = "HUD FPS = overlay frame pacing • Drag header to move"
            setTextColor(Color.parseColor("#809EB0CC"))
            textSize = 8f
            gravity = Gravity.CENTER
            setPadding(0, dp(context, 4), 0, dp(context, 5))
        })

        // Real Game Space Quick-Toggle Deck (DND emergency-safe / Aim / Drag Guide / App)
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
        val dndQuickBtn = actionPill(context, "DND", "#132036", COLOR_TEXT_SECONDARY, 1f, COLOR_TILE_BORDER).apply {
            setOnClickListener { onToggleDnd() }
        }
        val aimQuickBtn = actionPill(context, "AIM", "#132036", COLOR_TEXT_SECONDARY, 1f, COLOR_TILE_BORDER).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 4) }
            setOnClickListener { onToggleAim() }
        }
        val sensiQuickBtn = actionPill(context, "SEN OFF", "#132036", COLOR_TEXT_SECONDARY, 1.15f, COLOR_TILE_BORDER).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 4) }
            setOnClickListener { onCycleSensi() }
        }
        val appQuickBtn = actionPill(context, "APP", "#182742", COLOR_CYAN, 0.9f, COLOR_CYAN).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 4) }
            setOnClickListener { onOpenApp() }
        }
        quickRow.addView(dndQuickBtn)
        quickRow.addView(aimQuickBtn)
        quickRow.addView(sensiQuickBtn)
        quickRow.addView(appQuickBtn)
        root.addView(quickRow)

        // Bottom controls row: Boost ON/OFF + TRIM + PING
        val actionRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val boostToggleBtn = actionPill(context, "BOOST ON", COLOR_CYAN, COLOR_VOID, 1.4f).apply {
            setOnClickListener { onToggleBoost() }
        }
        val trimBtn = actionPill(context, "TRIM", "#182742", COLOR_CYAN, 0.9f, COLOR_CYAN).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 5) }
            setOnClickListener { onTrim() }
        }
        val pingBtn = actionPill(context, "PING", "#1D1638", COLOR_PURPLE, 0.9f, COLOR_PURPLE).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = dp(context, 5) }
            setOnClickListener { onPing() }
        }

        actionRow.addView(boostToggleBtn)
        actionRow.addView(trimBtn)
        actionRow.addView(pingBtn)
        root.addView(actionRow)

        val devCredit = TextView(context).apply {
            text = "Crafted by Mohammad Tanvir Ahmed"
            setTextColor(Color.parseColor("#88A9C4E4"))
            textSize = 8f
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
            intArrayOf(Color.parseColor("#E60D1A30"), Color.parseColor("#EB060B16"))
        ).apply {
            shape = GradientDrawable.OVAL
            setStroke(dp(context, 2), Color.parseColor(COLOR_CYAN))
        }

        val root = FrameLayout(context).apply {
            background = bg
            elevation = dp(context, 10).toFloat()
        }

        val centerCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        val label = TextView(context).apply {
            text = "FPS"
            setTextColor(Color.parseColor(COLOR_CYAN))
            textSize = 11f
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        val sub = TextView(context).apply {
            text = "60Hz"
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            textSize = 8.5f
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
     * Sleek Game Space-style vertical side edge handle tucked against the screen edge.
     * Tap or swipe left to expand the full Gaming HUD.
     */
    fun buildGameSpaceEdgeBar(context: Context): HudEdgeBarRefs {
        val bg = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.parseColor("#DD0C1A33"),
                Color.parseColor("#DD070C1A")
            )
        ).apply {
            val r = dp(context, 12).toFloat()
            cornerRadii = floatArrayOf(r, r, 0f, 0f, 0f, 0f, r, r)
            setStroke(dp(context, 1), Color.parseColor(COLOR_CYAN))
        }

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = bg
            elevation = dp(context, 10).toFloat()
            setPadding(dp(context, 4), dp(context, 12), dp(context, 3), dp(context, 12))
            contentDescription = "Open Game Space HUD"
        }

        val glowBar = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(dp(context, 4), dp(context, 46))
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
        root.addView(glowBar)
        return HudEdgeBarRefs(root, bg, glowBar)
    }

    /**
     * Sleek top Game Space welcome pill that slides down automatically when a game opens.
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
                Color.parseColor("#F2091428"),
                Color.parseColor("#F2111D38"),
                Color.parseColor("#F2091428")
            )
        ).apply {
            cornerRadius = dp(context, 99).toFloat()
            setStroke(dp(context, 1), Color.parseColor(COLOR_CYAN))
        }

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = bg
            elevation = dp(context, 12).toFloat()
            setPadding(dp(context, 14), dp(context, 8), dp(context, 14), dp(context, 8))
        }

        val dot = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(dp(context, 8), dp(context, 8)).apply {
                marginEnd = dp(context, 8)
            }
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor(COLOR_EMERALD))
            }
        }

        val col = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }
        val title = TextView(context).apply {
            text = "ULTRA FPS GAME SPACE • BOOST ON"
            setTextColor(Color.parseColor(COLOR_CYAN))
            textSize = 10.5f
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            letterSpacing = 0.06f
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

        root.addView(dot)
        root.addView(col)
        return root
    }

    fun styleBoostButton(button: TextView, context: Context, isActive: Boolean) {
        button.text = if (isActive) "BOOST OFF" else "BOOST ON"
        button.setTextColor(Color.parseColor(if (isActive) COLOR_CRIMSON else COLOR_VOID))
        button.background = GradientDrawable().apply {
            cornerRadius = dp(context, 10).toFloat()
            setColor(Color.parseColor(if (isActive) "#2B1018" else COLOR_CYAN))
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
            setColor(Color.parseColor(if (isActive) "#1B2942" else "#132036"))
            setStroke(dp(context, 1), Color.parseColor(if (isActive) activeHex else COLOR_TILE_BORDER))
        }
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
            setColor(Color.parseColor("#66192740"))
            setStroke(dp(context, 1), Color.parseColor("#449EB0CC"))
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

    private fun metricTile(
        context: Context,
        label: String,
        initial: String,
        accentHex: String
    ): Pair<LinearLayout, TextView> {
        val tile = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 8), dp(context, 5), dp(context, 8), dp(context, 5))
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 10).toFloat()
                setColor(Color.parseColor(COLOR_TILE_BG))
                setStroke(dp(context, 1), Color.parseColor(COLOR_TILE_BORDER))
            }
        }
        val labelView = TextView(context).apply {
            text = label
            setTextColor(Color.parseColor(accentHex))
            textSize = 8f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            letterSpacing = 0.05f
        }
        val valueView = TextView(context).apply {
            text = initial
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            textSize = 11f
            typeface = Typeface.MONOSPACE
            maxLines = 1
        }
        tile.addView(labelView)
        tile.addView(valueView)
        return tile to valueView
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
