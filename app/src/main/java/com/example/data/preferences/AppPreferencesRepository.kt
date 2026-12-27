package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CrosshairColor
import com.example.model.CrosshairStyle
import com.example.model.GameAutoProfile
import com.example.model.GameProfileCodec
import com.example.model.HeadshotFeel
import com.example.model.LanguageMode
import com.example.model.ReleaseConfig
import com.example.model.SensiPreset
import com.example.model.UpdateReminderCadence
import com.example.model.WeaponClass
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ultraFpsDataStore: DataStore<Preferences> by preferencesDataStore(name = "ultra_fps_prefs")

data class UserSettings(
    val languageMode: LanguageMode = LanguageMode.MIXED,
    val uiSoundsEnabled: Boolean = true,
    val bgMusicEnabled: Boolean = false,
    val autoStartAssistant: Boolean = true,
    val showEdgeHandle: Boolean = true,
    val thermalSafetyGuard: Boolean = true,
    val requestMaxRefreshRate: Boolean = true,
    val autoDndOnBoost: Boolean = false,
    val autoDetectFreeFire: Boolean = true,
    val crosshairEnabled: Boolean = false,
    val crosshairStyle: CrosshairStyle = CrosshairStyle.CROSS,
    val crosshairColor: CrosshairColor = CrosshairColor.CYAN,
    val dragGuideEnabled: Boolean = false,
    val dragGuideHeightDp: Int = 88,
    val crosshairScale: Int = 100,
    val crosshairAlpha: Int = 90,
    val crosshairOffsetYDp: Int = 0,
    val bubbleX: Int = -1,
    val bubbleY: Int = -1,
    val panelX: Int = -1,
    val panelY: Int = -1,
    val onboardingCompleted: Boolean = false,
    val sensiPreset: SensiPreset = SensiPreset.BALANCED,
    val autoApplySensiOnGame: Boolean = true,
    val customSensiBoostPct: Int = 4,
    val updateManifestUrl: String = ReleaseConfig.DEFAULT_MANIFEST_URL,
    val lastUpdateCheckMs: Long = 0L,
    val lastNotifiedUpdateVersion: Int = 0,
    val weaponClass: WeaponClass = WeaponClass.ALL_ROUND,
    val headMarkerEnabled: Boolean = true,
    val fireButtonGuideEnabled: Boolean = false,
    val fireGuideX: Int = -1,
    val fireGuideY: Int = -1,
    val fireGuideLocked: Boolean = false,
    val fireGuideScalePct: Int = 44,
    val headshotFeel: HeadshotFeel = HeadshotFeel.PRO,
    val updateReminderCadence: UpdateReminderCadence = UpdateReminderCadence.ESCALATING,
    val updateReminderGameQuiet: Boolean = true,
    val pendingUpdateVersionCode: Int = 0,
    val pendingUpdateVersionName: String = "",
    val pendingUpdateNotes: String = "",
    val pendingUpdateReminderStep: Int = 0,
    val pendingUpdateNextFireMs: Long = 0L,
    val gameProfiles: Map<String, GameAutoProfile> = emptyMap(),
    val lastHandledRemotePresetId: String = ""
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE_MODE = stringPreferencesKey("language_mode")
        val UI_SOUNDS = booleanPreferencesKey("ui_sounds_enabled")
        val BG_MUSIC = booleanPreferencesKey("bg_music_enabled")
        val AUTO_ASSISTANT = booleanPreferencesKey("auto_start_assistant")
        val EDGE_HANDLE = booleanPreferencesKey("show_edge_handle")
        val THERMAL_GUARD = booleanPreferencesKey("thermal_safety_guard")
        val REQUEST_MAX_HZ = booleanPreferencesKey("request_max_refresh_rate")
        val AUTO_DND = booleanPreferencesKey("auto_dnd_on_boost")
        val AUTO_FREE_FIRE = booleanPreferencesKey("auto_detect_free_fire")
        val CROSSHAIR_ENABLED = booleanPreferencesKey("crosshair_enabled")
        val CROSSHAIR_STYLE = stringPreferencesKey("crosshair_style")
        val CROSSHAIR_COLOR = stringPreferencesKey("crosshair_color")
        val DRAG_GUIDE_ENABLED = booleanPreferencesKey("drag_guide_enabled")
        val DRAG_GUIDE_HEIGHT_DP = intPreferencesKey("drag_guide_height_dp")
        val CROSSHAIR_SCALE = intPreferencesKey("crosshair_scale")
        val CROSSHAIR_ALPHA = intPreferencesKey("crosshair_alpha")
        val CROSSHAIR_OFFSET_Y_DP = intPreferencesKey("crosshair_offset_y_dp")
        val BUBBLE_X = intPreferencesKey("bubble_pos_x")
        val BUBBLE_Y = intPreferencesKey("bubble_pos_y")
        val PANEL_X = intPreferencesKey("panel_pos_x")
        val PANEL_Y = intPreferencesKey("panel_pos_y")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_completed")
        val SENSI_PRESET = stringPreferencesKey("sensi_preset")
        val AUTO_APPLY_SENSI = booleanPreferencesKey("auto_apply_sensi_on_game")
        val CUSTOM_SENSI_BOOST_PCT = intPreferencesKey("custom_sensi_boost_pct")
        val UPDATE_MANIFEST_URL = stringPreferencesKey("update_manifest_url")
        val LAST_UPDATE_CHECK_MS = longPreferencesKey("last_update_check_ms")
        val LAST_NOTIFIED_UPDATE_VER = intPreferencesKey("last_notified_update_ver")
        val WEAPON_CLASS = stringPreferencesKey("weapon_class")
        val HEAD_MARKER_ENABLED = booleanPreferencesKey("head_marker_enabled")
        val FIRE_BUTTON_GUIDE_ENABLED = booleanPreferencesKey("fire_button_guide_enabled")
        val FIRE_GUIDE_X = intPreferencesKey("fire_guide_x")
        val FIRE_GUIDE_Y = intPreferencesKey("fire_guide_y")
        val FIRE_GUIDE_LOCKED = booleanPreferencesKey("fire_guide_locked")
        val FIRE_GUIDE_SCALE_PCT = intPreferencesKey("fire_guide_scale_pct")
        val HEADSHOT_FEEL = stringPreferencesKey("headshot_feel")
        val UPDATE_REMINDER_CADENCE = stringPreferencesKey("update_reminder_cadence")
        val UPDATE_REMINDER_GAME_QUIET = booleanPreferencesKey("update_reminder_game_quiet")
        val PENDING_UPDATE_VER_CODE = intPreferencesKey("pending_update_ver_code")
        val PENDING_UPDATE_VER_NAME = stringPreferencesKey("pending_update_ver_name")
        val PENDING_UPDATE_NOTES = stringPreferencesKey("pending_update_notes")
        val PENDING_UPDATE_STEP = intPreferencesKey("pending_update_step")
        val PENDING_UPDATE_NEXT_FIRE_MS = longPreferencesKey("pending_update_next_fire_ms")
        val GAME_PROFILES_JSON = stringPreferencesKey("game_profiles_json")
        val LAST_HANDLED_REMOTE_PRESET_ID = stringPreferencesKey("last_handled_remote_preset_id")
    }

    val settingsFlow: Flow<UserSettings> = context.ultraFpsDataStore.data.map { prefs ->
        val langName = prefs[Keys.LANGUAGE_MODE] ?: LanguageMode.MIXED.name
        val lang = runCatching { LanguageMode.valueOf(langName) }.getOrDefault(LanguageMode.MIXED)
        val styleName = prefs[Keys.CROSSHAIR_STYLE] ?: CrosshairStyle.CROSS.name
        val style = runCatching { CrosshairStyle.valueOf(styleName) }.getOrDefault(CrosshairStyle.CROSS)
        val colorName = prefs[Keys.CROSSHAIR_COLOR] ?: CrosshairColor.CYAN.name
        val color = runCatching { CrosshairColor.valueOf(colorName) }.getOrDefault(CrosshairColor.CYAN)
        val savedUrl = prefs[Keys.UPDATE_MANIFEST_URL].orEmpty().ifBlank { ReleaseConfig.DEFAULT_MANIFEST_URL }
        val sensiName = prefs[Keys.SENSI_PRESET] ?: SensiPreset.BALANCED.name
        val sensiPreset = runCatching { SensiPreset.valueOf(sensiName) }.getOrDefault(SensiPreset.BALANCED)
        val weaponName = prefs[Keys.WEAPON_CLASS] ?: WeaponClass.ALL_ROUND.name
        val weaponClass = runCatching { WeaponClass.valueOf(weaponName) }.getOrDefault(WeaponClass.ALL_ROUND)
        val feelName = prefs[Keys.HEADSHOT_FEEL] ?: HeadshotFeel.PRO.name
        val headshotFeel = runCatching { HeadshotFeel.valueOf(feelName) }.getOrDefault(HeadshotFeel.PRO)
        val cadenceName = prefs[Keys.UPDATE_REMINDER_CADENCE] ?: UpdateReminderCadence.ESCALATING.name
        val reminderCadence = runCatching { UpdateReminderCadence.valueOf(cadenceName) }.getOrDefault(UpdateReminderCadence.ESCALATING)
        UserSettings(
            languageMode = lang,
            uiSoundsEnabled = prefs[Keys.UI_SOUNDS] ?: true,
            bgMusicEnabled = prefs[Keys.BG_MUSIC] ?: false,
            autoStartAssistant = prefs[Keys.AUTO_ASSISTANT] ?: true,
            showEdgeHandle = prefs[Keys.EDGE_HANDLE] ?: true,
            thermalSafetyGuard = prefs[Keys.THERMAL_GUARD] ?: true,
            requestMaxRefreshRate = prefs[Keys.REQUEST_MAX_HZ] ?: true,
            autoDndOnBoost = prefs[Keys.AUTO_DND] ?: false,
            autoDetectFreeFire = prefs[Keys.AUTO_FREE_FIRE] ?: true,
            crosshairEnabled = prefs[Keys.CROSSHAIR_ENABLED] ?: false,
            crosshairStyle = style,
            crosshairColor = color,
            dragGuideEnabled = prefs[Keys.DRAG_GUIDE_ENABLED] ?: false,
            dragGuideHeightDp = (prefs[Keys.DRAG_GUIDE_HEIGHT_DP] ?: 88).coerceIn(48, 140),
            crosshairScale = (prefs[Keys.CROSSHAIR_SCALE] ?: 100).coerceIn(70, 150),
            crosshairAlpha = (prefs[Keys.CROSSHAIR_ALPHA] ?: 90).coerceIn(35, 100),
            crosshairOffsetYDp = (prefs[Keys.CROSSHAIR_OFFSET_Y_DP] ?: 0).coerceIn(-30, 30),
            bubbleX = prefs[Keys.BUBBLE_X] ?: -1,
            bubbleY = prefs[Keys.BUBBLE_Y] ?: -1,
            panelX = prefs[Keys.PANEL_X] ?: -1,
            panelY = prefs[Keys.PANEL_Y] ?: -1,
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            sensiPreset = sensiPreset,
            autoApplySensiOnGame = prefs[Keys.AUTO_APPLY_SENSI] ?: true,
            customSensiBoostPct = (prefs[Keys.CUSTOM_SENSI_BOOST_PCT] ?: sensiPreset.defaultBoostPct).coerceIn(0, 20),
            updateManifestUrl = savedUrl,
            lastUpdateCheckMs = prefs[Keys.LAST_UPDATE_CHECK_MS] ?: 0L,
            lastNotifiedUpdateVersion = prefs[Keys.LAST_NOTIFIED_UPDATE_VER] ?: 0,
            weaponClass = weaponClass,
            headMarkerEnabled = prefs[Keys.HEAD_MARKER_ENABLED] ?: true,
            fireButtonGuideEnabled = prefs[Keys.FIRE_BUTTON_GUIDE_ENABLED] ?: false,
            fireGuideX = prefs[Keys.FIRE_GUIDE_X] ?: -1,
            fireGuideY = prefs[Keys.FIRE_GUIDE_Y] ?: -1,
            fireGuideLocked = prefs[Keys.FIRE_GUIDE_LOCKED] ?: false,
            fireGuideScalePct = (prefs[Keys.FIRE_GUIDE_SCALE_PCT] ?: 44).coerceIn(35, 65),
            headshotFeel = headshotFeel,
            updateReminderCadence = reminderCadence,
            updateReminderGameQuiet = prefs[Keys.UPDATE_REMINDER_GAME_QUIET] ?: true,
            pendingUpdateVersionCode = prefs[Keys.PENDING_UPDATE_VER_CODE] ?: 0,
            pendingUpdateVersionName = prefs[Keys.PENDING_UPDATE_VER_NAME].orEmpty(),
            pendingUpdateNotes = prefs[Keys.PENDING_UPDATE_NOTES].orEmpty(),
            pendingUpdateReminderStep = (prefs[Keys.PENDING_UPDATE_STEP] ?: 0).coerceAtLeast(0),
            pendingUpdateNextFireMs = prefs[Keys.PENDING_UPDATE_NEXT_FIRE_MS] ?: 0L,
            gameProfiles = GameProfileCodec.decode(prefs[Keys.GAME_PROFILES_JSON]),
            lastHandledRemotePresetId = prefs[Keys.LAST_HANDLED_REMOTE_PRESET_ID].orEmpty()
        )
    }

    suspend fun setLanguageMode(mode: LanguageMode) {
        context.ultraFpsDataStore.edit { it[Keys.LANGUAGE_MODE] = mode.name }
    }

    suspend fun setUiSoundsEnabled(enabled: Boolean) {
        context.ultraFpsDataStore.edit { it[Keys.UI_SOUNDS] = enabled }
    }

    suspend fun setBgMusicEnabled(enabled: Boolean) {
        context.ultraFpsDataStore.edit { it[Keys.BG_MUSIC] = enabled }
    }

    suspend fun setAutoStartAssistant(enabled: Boolean) {
        context.ultraFpsDataStore.edit { it[Keys.AUTO_ASSISTANT] = enabled }
    }

    suspend fun setShowEdgeHandle(enabled: Boolean) {
        context.ultraFpsDataStore.edit { it[Keys.EDGE_HANDLE] = enabled }
    }

    suspend fun setThermalSafetyGuard(enabled: Boolean) {
        context.ultraFpsDataStore.edit { it[Keys.THERMAL_GUARD] = enabled }
    }

    suspend fun setRequestMaxRefreshRate(enabled: Boolean) {
        context.ultraFpsDataStore.edit { it[Keys.REQUEST_MAX_HZ] = enabled }
    }

    suspend fun setAutoDndOnBoost(enabled: Boolean) {
        context.ultraFpsDataStore.edit { it[Keys.AUTO_DND] = enabled }
    }

    suspend fun setAutoDetectFreeFire(enabled: Boolean) {
        context.ultraFpsDataStore.edit { it[Keys.AUTO_FREE_FIRE] = enabled }
    }

    suspend fun setCrosshairEnabled(enabled: Boolean) {
        context.ultraFpsDataStore.edit { it[Keys.CROSSHAIR_ENABLED] = enabled }
    }

    suspend fun setCrosshairStyle(style: CrosshairStyle) {
        context.ultraFpsDataStore.edit { it[Keys.CROSSHAIR_STYLE] = style.name }
    }

    suspend fun setCrosshairColor(color: CrosshairColor) {
        context.ultraFpsDataStore.edit { it[Keys.CROSSHAIR_COLOR] = color.name }
    }

    suspend fun setDragGuideEnabled(enabled: Boolean) {
        context.ultraFpsDataStore.edit { it[Keys.DRAG_GUIDE_ENABLED] = enabled }
    }

    suspend fun setDragGuideHeightDp(heightDp: Int) {
        context.ultraFpsDataStore.edit { it[Keys.DRAG_GUIDE_HEIGHT_DP] = heightDp.coerceIn(48, 140) }
    }

    suspend fun setCrosshairScale(scalePercent: Int) {
        context.ultraFpsDataStore.edit { it[Keys.CROSSHAIR_SCALE] = scalePercent.coerceIn(70, 150) }
    }

    suspend fun setCrosshairAlpha(alphaPercent: Int) {
        context.ultraFpsDataStore.edit { it[Keys.CROSSHAIR_ALPHA] = alphaPercent.coerceIn(35, 100) }
    }

    suspend fun setCrosshairOffsetYDp(offsetDp: Int) {
        context.ultraFpsDataStore.edit { it[Keys.CROSSHAIR_OFFSET_Y_DP] = offsetDp.coerceIn(-30, 30) }
    }

    suspend fun saveBubblePosition(x: Int, y: Int) {
        context.ultraFpsDataStore.edit {
            it[Keys.BUBBLE_X] = x
            it[Keys.BUBBLE_Y] = y
        }
    }

    suspend fun savePanelPosition(x: Int, y: Int) {
        context.ultraFpsDataStore.edit {
            it[Keys.PANEL_X] = x
            it[Keys.PANEL_Y] = y
        }
    }

    suspend fun resetFloatingPositions() {
        context.ultraFpsDataStore.edit {
            it.remove(Keys.BUBBLE_X)
            it.remove(Keys.BUBBLE_Y)
            it.remove(Keys.PANEL_X)
            it.remove(Keys.PANEL_Y)
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.ultraFpsDataStore.edit { it[Keys.ONBOARDING_DONE] = completed }
    }

    suspend fun setUpdateManifestUrl(url: String) {
        context.ultraFpsDataStore.edit { it[Keys.UPDATE_MANIFEST_URL] = url.trim().ifBlank { ReleaseConfig.DEFAULT_MANIFEST_URL } }
    }

    suspend fun setLastUpdateCheckMs(timestampMs: Long) {
        context.ultraFpsDataStore.edit { it[Keys.LAST_UPDATE_CHECK_MS] = timestampMs }
    }

    suspend fun setSensiPreset(preset: SensiPreset) {
        context.ultraFpsDataStore.edit {
            it[Keys.SENSI_PRESET] = preset.name
            it[Keys.CUSTOM_SENSI_BOOST_PCT] = preset.defaultBoostPct
        }
    }

    suspend fun setAutoApplySensiOnGame(enabled: Boolean) {
        context.ultraFpsDataStore.edit { it[Keys.AUTO_APPLY_SENSI] = enabled }
    }

    suspend fun setCustomSensiBoostPct(boostPct: Int) {
        context.ultraFpsDataStore.edit { it[Keys.CUSTOM_SENSI_BOOST_PCT] = boostPct.coerceIn(0, 20) }
    }

    suspend fun setLastNotifiedUpdateVersion(versionCode: Int) {
        context.ultraFpsDataStore.edit { it[Keys.LAST_NOTIFIED_UPDATE_VER] = versionCode }
    }

    suspend fun setWeaponClass(weaponClass: WeaponClass) {
        context.ultraFpsDataStore.edit { it[Keys.WEAPON_CLASS] = weaponClass.name }
    }

    suspend fun setHeadMarkerEnabled(enabled: Boolean) {
        context.ultraFpsDataStore.edit { it[Keys.HEAD_MARKER_ENABLED] = enabled }
    }

    suspend fun setFireButtonGuideEnabled(enabled: Boolean) {
        context.ultraFpsDataStore.edit { it[Keys.FIRE_BUTTON_GUIDE_ENABLED] = enabled }
    }

    suspend fun saveFireGuidePosition(x: Int, y: Int) {
        context.ultraFpsDataStore.edit {
            it[Keys.FIRE_GUIDE_X] = x
            it[Keys.FIRE_GUIDE_Y] = y
        }
    }

    suspend fun setFireGuideLocked(locked: Boolean) {
        context.ultraFpsDataStore.edit { it[Keys.FIRE_GUIDE_LOCKED] = locked }
    }

    suspend fun setFireGuideScalePct(scalePct: Int) {
        context.ultraFpsDataStore.edit { it[Keys.FIRE_GUIDE_SCALE_PCT] = scalePct.coerceIn(35, 65) }
    }

    suspend fun setHeadshotFeel(feel: HeadshotFeel) {
        context.ultraFpsDataStore.edit { it[Keys.HEADSHOT_FEEL] = feel.name }
    }

    suspend fun setUpdateReminderCadence(cadence: UpdateReminderCadence) {
        context.ultraFpsDataStore.edit { it[Keys.UPDATE_REMINDER_CADENCE] = cadence.name }
    }

    suspend fun setUpdateReminderGameQuiet(enabled: Boolean) {
        context.ultraFpsDataStore.edit { it[Keys.UPDATE_REMINDER_GAME_QUIET] = enabled }
    }

    suspend fun savePendingUpdate(versionCode: Int, versionName: String, notes: String, resetStep: Boolean) {
        context.ultraFpsDataStore.edit {
            it[Keys.PENDING_UPDATE_VER_CODE] = versionCode
            it[Keys.PENDING_UPDATE_VER_NAME] = versionName
            it[Keys.PENDING_UPDATE_NOTES] = notes
            if (resetStep) it[Keys.PENDING_UPDATE_STEP] = 0
        }
    }

    suspend fun advanceUpdateReminder(nextStep: Int, nextFireMs: Long) {
        context.ultraFpsDataStore.edit {
            it[Keys.PENDING_UPDATE_STEP] = nextStep.coerceAtLeast(0)
            it[Keys.PENDING_UPDATE_NEXT_FIRE_MS] = nextFireMs
        }
    }

    suspend fun clearPendingUpdate() {
        context.ultraFpsDataStore.edit {
            it[Keys.PENDING_UPDATE_VER_CODE] = 0
            it[Keys.PENDING_UPDATE_VER_NAME] = ""
            it[Keys.PENDING_UPDATE_NOTES] = ""
            it[Keys.PENDING_UPDATE_STEP] = 0
            it[Keys.PENDING_UPDATE_NEXT_FIRE_MS] = 0L
        }
    }

    suspend fun saveGameProfile(profile: GameAutoProfile) {
        context.ultraFpsDataStore.edit { prefs ->
            val current = GameProfileCodec.decode(prefs[Keys.GAME_PROFILES_JSON]).toMutableMap()
            current[profile.packageName] = profile.copy(
                customBoostPct = profile.customBoostPct.coerceIn(0, 20)
            )
            prefs[Keys.GAME_PROFILES_JSON] = GameProfileCodec.encode(current)
        }
    }

    suspend fun deleteGameProfile(packageName: String) {
        context.ultraFpsDataStore.edit { prefs ->
            val current = GameProfileCodec.decode(prefs[Keys.GAME_PROFILES_JSON]).toMutableMap()
            if (current.remove(packageName) != null) {
                prefs[Keys.GAME_PROFILES_JSON] = GameProfileCodec.encode(current)
            }
        }
    }

    suspend fun setLastHandledRemotePresetId(presetId: String) {
        context.ultraFpsDataStore.edit { prefs ->
            prefs[Keys.LAST_HANDLED_REMOTE_PRESET_ID] = presetId.trim().take(64)
        }
    }
}
