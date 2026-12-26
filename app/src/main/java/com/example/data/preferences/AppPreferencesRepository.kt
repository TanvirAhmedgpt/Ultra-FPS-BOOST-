package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.LanguageMode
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
    val onboardingCompleted: Boolean = false,
    val updateManifestUrl: String = ""
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE_MODE = stringPreferencesKey("language_mode")
        val UI_SOUNDS = booleanPreferencesKey("ui_sounds_enabled")
        val BG_MUSIC = booleanPreferencesKey("bg_music_enabled")
        val AUTO_ASSISTANT = booleanPreferencesKey("auto_start_assistant")
        val EDGE_HANDLE = booleanPreferencesKey("show_edge_handle")
        val THERMAL_GUARD = booleanPreferencesKey("thermal_safety_guard")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_completed")
        val UPDATE_MANIFEST_URL = stringPreferencesKey("update_manifest_url")
    }

    val settingsFlow: Flow<UserSettings> = context.ultraFpsDataStore.data.map { prefs ->
        val langName = prefs[Keys.LANGUAGE_MODE] ?: LanguageMode.MIXED.name
        val lang = runCatching { LanguageMode.valueOf(langName) }.getOrDefault(LanguageMode.MIXED)
        UserSettings(
            languageMode = lang,
            uiSoundsEnabled = prefs[Keys.UI_SOUNDS] ?: true,
            bgMusicEnabled = prefs[Keys.BG_MUSIC] ?: false,
            autoStartAssistant = prefs[Keys.AUTO_ASSISTANT] ?: true,
            showEdgeHandle = prefs[Keys.EDGE_HANDLE] ?: true,
            thermalSafetyGuard = prefs[Keys.THERMAL_GUARD] ?: true,
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            updateManifestUrl = prefs[Keys.UPDATE_MANIFEST_URL] ?: ""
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

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.ultraFpsDataStore.edit { it[Keys.ONBOARDING_DONE] = completed }
    }

    suspend fun setUpdateManifestUrl(url: String) {
        context.ultraFpsDataStore.edit { it[Keys.UPDATE_MANIFEST_URL] = url.trim() }
    }
}
