package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.skillMapPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "skillmap_ui_prefs"
)

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

data class UiPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val voiceAutoSpeak: Boolean = true,
    val hapticsEnabled: Boolean = true
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val VOICE_AUTO_SPEAK = booleanPreferencesKey("voice_auto_speak")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    }

    val preferences: Flow<UiPreferences> = context.skillMapPrefsDataStore.data.map { prefs ->
        val mode = ThemeMode.entries.firstOrNull {
            it.name == prefs[Keys.THEME_MODE]
        } ?: ThemeMode.SYSTEM
        UiPreferences(
            themeMode = mode,
            voiceAutoSpeak = prefs[Keys.VOICE_AUTO_SPEAK] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.skillMapPrefsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setVoiceAutoSpeak(enabled: Boolean) {
        context.skillMapPrefsDataStore.edit { it[Keys.VOICE_AUTO_SPEAK] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.skillMapPrefsDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }
}
