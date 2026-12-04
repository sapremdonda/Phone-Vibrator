package com.sapremdonda.phonevibrator.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sapremdonda.phonevibrator.data.AppSettings
import com.sapremdonda.phonevibrator.data.SettingsRepository
import com.sapremdonda.phonevibrator.data.ThemeMode
import com.sapremdonda.phonevibrator.domain.VibrationPattern
import com.sapremdonda.phonevibrator.vibration.RunState
import com.sapremdonda.phonevibrator.vibration.VibrationController
import com.sapremdonda.phonevibrator.vibration.VibrationPlayer
import com.sapremdonda.phonevibrator.vibration.VibrationStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** What the motor can do. */
data class MotorInfo(val hasVibrator: Boolean, val hasAmplitudeControl: Boolean)

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SettingsRepository(application)
    private val player = VibrationPlayer(application)

    val motor = MotorInfo(player.hasVibrator, player.hasAmplitudeControl)

    /** Null until the saved settings have loaded. */
    val settings: StateFlow<AppSettings?> =
        repository.settings.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val status: StateFlow<RunState> = VibrationStatus.state

    private val context get() = getApplication<Application>()
    private val current get() = settings.value ?: AppSettings()
    private val running get() = status.value.running

    fun start() {
        val s = current
        VibrationController.start(context, s.vibration, s.timerMinutes)
    }

    fun stop() = VibrationController.stop(context)

    fun setStrength(percent: Int) {
        val updated = current.copy(strength = percent)
        viewModelScope.launch { repository.setStrength(percent) }
        if (running) VibrationController.update(context, updated.vibration)
    }

    fun setPattern(pattern: VibrationPattern) {
        val updated = current.copy(pattern = pattern)
        viewModelScope.launch { repository.setPattern(pattern) }
        if (running) VibrationController.update(context, updated.vibration)
    }

    /** While running, a new timer starts counting from now. */
    fun setTimer(minutes: Int) {
        val updated = current.copy(timerMinutes = minutes)
        viewModelScope.launch { repository.setTimerMinutes(minutes) }
        if (running) VibrationController.start(context, updated.vibration, minutes)
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setKeepScreenOn(keep: Boolean) {
        viewModelScope.launch { repository.setKeepScreenOn(keep) }
    }

    fun testBuzz() {
        if (!running) player.buzz(current.strength)
    }

    fun resetSettings() {
        if (running) stop()
        viewModelScope.launch { repository.reset() }
    }
}
