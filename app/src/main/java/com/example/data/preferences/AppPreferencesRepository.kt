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
import com.example.model.LanguageMode
import com.example.model.ReleaseConfig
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
    val autoDetectFreeFire: Boolean = true,
    val bubbleX: Int = -1,
    val bubbleY: Int = -1,
    val panelX: Int = -1,
    val panelY: Int = -1,
    val onboardingCompleted: Boolean = false,
    val updateManifestUrl: String = ReleaseConfig.DEFAULT_MANIFEST_URL,
    val lastUpdateCheckMs: Long = 0L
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
        val AUTO_FREE_FIRE = booleanPreferencesKey("auto_detect_free_fire")
        val BUBBLE_X = intPreferencesKey("bubble_pos_x")
        val BUBBLE_Y = intPreferencesKey("bubble_pos_y")
        val PANEL_X = intPreferencesKey("panel_pos_x")
        val PANEL_Y = intPreferencesKey("panel_pos_y")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_completed")
        val UPDATE_MANIFEST_URL = stringPreferencesKey("update_manifest_url")
        val LAST_UPDATE_CHECK_MS = longPreferencesKey("last_update_check_ms")
    }

    val settingsFlow: Flow<UserSettings> = context.ultraFpsDataStore.data.map { prefs ->
        val langName = prefs[Keys.LANGUAGE_MODE] ?: LanguageMode.MIXED.name
        val lang = runCatching { LanguageMode.valueOf(langName) }.getOrDefault(LanguageMode.MIXED)
        val savedUrl = prefs[Keys.UPDATE_MANIFEST_URL].orEmpty().ifBlank { ReleaseConfig.DEFAULT_MANIFEST_URL }
        UserSettings(
            languageMode = lang,
            uiSoundsEnabled = prefs[Keys.UI_SOUNDS] ?: true,
            bgMusicEnabled = prefs[Keys.BG_MUSIC] ?: false,
            autoStartAssistant = prefs[Keys.AUTO_ASSISTANT] ?: true,
            showEdgeHandle = prefs[Keys.EDGE_HANDLE] ?: true,
            thermalSafetyGuard = prefs[Keys.THERMAL_GUARD] ?: true,
            requestMaxRefreshRate = prefs[Keys.REQUEST_MAX_HZ] ?: true,
            autoDetectFreeFire = prefs[Keys.AUTO_FREE_FIRE] ?: true,
            bubbleX = prefs[Keys.BUBBLE_X] ?: -1,
            bubbleY = prefs[Keys.BUBBLE_Y] ?: -1,
            panelX = prefs[Keys.PANEL_X] ?: -1,
            panelY = prefs[Keys.PANEL_Y] ?: -1,
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            updateManifestUrl = savedUrl,
            lastUpdateCheckMs = prefs[Keys.LAST_UPDATE_CHECK_MS] ?: 0L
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

    suspend fun setAutoDetectFreeFire(enabled: Boolean) {
        context.ultraFpsDataStore.edit { it[Keys.AUTO_FREE_FIRE] = enabled }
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
}
