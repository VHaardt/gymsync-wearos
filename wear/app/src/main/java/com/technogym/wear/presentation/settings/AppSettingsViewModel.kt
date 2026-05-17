package com.technogym.wear.presentation.settings

import androidx.lifecycle.ViewModel
import com.technogym.wear.domain.AppSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class AppSettingsViewModel @Inject constructor(
    private val appSettings: AppSettings,
) : ViewModel() {
    val metronomeEnabled: StateFlow<Boolean> = appSettings.metronomeEnabled
    val language: StateFlow<String> = appSettings.language
    val isDarkTheme: StateFlow<Boolean> = appSettings.isDarkTheme
    val autoTheme: StateFlow<Boolean> = appSettings.autoTheme
    val timerSoundEnabled: StateFlow<Boolean> = appSettings.timerSoundEnabled
    val inactivityTimeoutSeconds: StateFlow<Int> = appSettings.inactivityTimeoutSeconds

    fun toggleMetronome() = appSettings.setMetronome(!appSettings.metronomeEnabled.value)
    fun setLanguage(lang: String) = appSettings.setLanguage(lang)
    fun toggleTheme() = appSettings.setDarkTheme(!appSettings.isDarkTheme.value)
    fun toggleAutoTheme() = appSettings.setAutoTheme(!appSettings.autoTheme.value)
    fun setThemeMode(mode: String) {
        when (mode) {
            "auto" -> appSettings.setAutoTheme(true)
            "dark" -> { appSettings.setAutoTheme(false); appSettings.setDarkTheme(true) }
            "light" -> { appSettings.setAutoTheme(false); appSettings.setDarkTheme(false) }
        }
    }
    fun toggleTimerSound() = appSettings.setTimerSound(!appSettings.timerSoundEnabled.value)
    fun setInactivityTimeout(seconds: Int) = appSettings.setInactivityTimeout(seconds)
}
