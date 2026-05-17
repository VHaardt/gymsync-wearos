package com.technogym.wear.domain

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppSettings @Inject constructor(@ApplicationContext context: Context) {
    private val prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    private val _metronomeEnabled = MutableStateFlow(prefs.getBoolean("metronome", true))
    val metronomeEnabled: StateFlow<Boolean> = _metronomeEnabled.asStateFlow()

    private val _language = MutableStateFlow(prefs.getString("language", "it") ?: "it")
    val language: StateFlow<String> = _language.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(prefs.getBoolean("dark_theme", true))
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _autoTheme = MutableStateFlow(prefs.getBoolean("auto_theme", false))
    val autoTheme: StateFlow<Boolean> = _autoTheme.asStateFlow()

    private val _timerSoundEnabled = MutableStateFlow(prefs.getBoolean("timer_sound", true))
    val timerSoundEnabled: StateFlow<Boolean> = _timerSoundEnabled.asStateFlow()

    private val _inactivityTimeoutSeconds = MutableStateFlow(prefs.getInt("inactivity_timeout", 30))
    val inactivityTimeoutSeconds: StateFlow<Int> = _inactivityTimeoutSeconds.asStateFlow()

    fun setMetronome(enabled: Boolean) {
        _metronomeEnabled.value = enabled
        prefs.edit().putBoolean("metronome", enabled).apply()
    }

    fun setLanguage(lang: String) {
        _language.value = lang
        prefs.edit().putString("language", lang).apply()
    }

    fun setDarkTheme(dark: Boolean) {
        _isDarkTheme.value = dark
        prefs.edit().putBoolean("dark_theme", dark).apply()
    }

    fun setAutoTheme(auto: Boolean) {
        _autoTheme.value = auto
        prefs.edit().putBoolean("auto_theme", auto).apply()
    }

    fun setTimerSound(enabled: Boolean) {
        _timerSoundEnabled.value = enabled
        prefs.edit().putBoolean("timer_sound", enabled).apply()
    }

    fun setInactivityTimeout(seconds: Int) {
        _inactivityTimeoutSeconds.value = seconds
        prefs.edit().putInt("inactivity_timeout", seconds).apply()
    }

    fun getConsecutiveCompletions(exerciseId: String): Int =
        prefs.getInt("consec_$exerciseId", 0)

    fun incrementConsecutiveCompletions(exerciseId: String) {
        prefs.edit().putInt("consec_$exerciseId", getConsecutiveCompletions(exerciseId) + 1).apply()
    }

    fun resetConsecutiveCompletions(exerciseId: String) {
        prefs.edit().putInt("consec_$exerciseId", 0).apply()
    }

    fun setLastWorkout(planName: String, timeMs: Long) {
        prefs.edit()
            .putString("last_plan_name", planName)
            .putLong("last_workout_time", timeMs)
            .apply()
    }
}
