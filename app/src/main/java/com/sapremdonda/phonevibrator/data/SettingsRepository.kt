package com.sapremdonda.phonevibrator.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sapremdonda.phonevibrator.domain.Countdown
import com.sapremdonda.phonevibrator.domain.Strength
import com.sapremdonda.phonevibrator.domain.VibrationPattern
import com.sapremdonda.phonevibrator.domain.VibrationSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

enum class ThemeMode(val id: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    fun isDark(systemDark: Boolean): Boolean = when (this) {
        SYSTEM -> systemDark
        LIGHT -> false
        DARK -> true
    }

    companion object {
        fun fromId(id: String?): ThemeMode = entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val keepScreenOn: Boolean = false,
    val strength: Int = Strength.DEFAULT,
    val pattern: VibrationPattern = VibrationPattern.DEFAULT,
    val timerMinutes: Int = Countdown.DEFAULT_MINUTES,
) {
    val vibration: VibrationSettings get() = VibrationSettings(pattern, strength)
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(context: Context) {

    private val store = context.applicationContext.dataStore

    val settings: Flow<AppSettings> = store.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { prefs ->
            val defaults = AppSettings()
            AppSettings(
                themeMode = ThemeMode.fromId(prefs[THEME]),
                keepScreenOn = prefs[KEEP_SCREEN_ON] ?: defaults.keepScreenOn,
                strength = (prefs[STRENGTH] ?: defaults.strength).coerceIn(Strength.MIN, Strength.MAX),
                pattern = VibrationPattern.fromId(prefs[PATTERN]),
                timerMinutes = prefs[TIMER_MINUTES]?.takeIf { it in Countdown.OPTIONS } ?: defaults.timerMinutes,
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) = store.edit { it[THEME] = mode.id }
    suspend fun setKeepScreenOn(keep: Boolean) = store.edit { it[KEEP_SCREEN_ON] = keep }
    suspend fun setStrength(percent: Int) = store.edit { it[STRENGTH] = percent }
    suspend fun setPattern(pattern: VibrationPattern) = store.edit { it[PATTERN] = pattern.id }
    suspend fun setTimerMinutes(minutes: Int) = store.edit { it[TIMER_MINUTES] = minutes }
    suspend fun reset() = store.edit { it.clear() }

    private companion object {
        val THEME = stringPreferencesKey("theme")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val STRENGTH = intPreferencesKey("strength")
        val PATTERN = stringPreferencesKey("pattern")
        val TIMER_MINUTES = intPreferencesKey("timer_minutes")
    }
}
