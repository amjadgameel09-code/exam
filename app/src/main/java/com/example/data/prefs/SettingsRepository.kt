package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppColorTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.miqyasDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "miqyas_settings"
)

data class AppSettings(
    val isDarkMode: Boolean = true,
    val colorTheme: AppColorTheme = AppColorTheme.ROYAL_EMERALD,
    val quranFontSizeSp: Float = 24f,
    val defaultTimerMinutes: Int = 20,
    val soundEnabled: Boolean = true
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val COLOR_THEME = stringPreferencesKey("color_theme")
        val QURAN_FONT_SIZE_SP = floatPreferencesKey("quran_font_size_sp")
        val DEFAULT_TIMER_MINUTES = intPreferencesKey("default_timer_minutes")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    }

    val settingsFlow: Flow<AppSettings> = context.miqyasDataStore.data.map { prefs ->
        AppSettings(
            isDarkMode = prefs[Keys.IS_DARK_MODE] ?: true,
            colorTheme = AppColorTheme.fromId(prefs[Keys.COLOR_THEME]),
            quranFontSizeSp = prefs[Keys.QURAN_FONT_SIZE_SP] ?: 24f,
            defaultTimerMinutes = prefs[Keys.DEFAULT_TIMER_MINUTES] ?: 20,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.miqyasDataStore.edit { it[Keys.IS_DARK_MODE] = enabled }
    }

    suspend fun setColorTheme(theme: AppColorTheme) {
        context.miqyasDataStore.edit { it[Keys.COLOR_THEME] = theme.id }
    }

    suspend fun setQuranFontSizeSp(value: Float) {
        context.miqyasDataStore.edit { it[Keys.QURAN_FONT_SIZE_SP] = value.coerceIn(18f, 36f) }
    }

    suspend fun setDefaultTimerMinutes(minutes: Int) {
        context.miqyasDataStore.edit { it[Keys.DEFAULT_TIMER_MINUTES] = minutes.coerceIn(5, 90) }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.miqyasDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }
}
