package com.sapremdonda.phonevibrator.vibration

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.sapremdonda.phonevibrator.domain.VibrationSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** What the service is doing. Times are on the elapsedRealtime clock. */
data class RunState(
    val running: Boolean = false,
    val startedAt: Long = 0L,
    val endAt: Long? = null,
)

/** Shared between the service (writes) and the screens (read). */
object VibrationStatus {
    private val mutableState = MutableStateFlow(RunState())
    val state: StateFlow<RunState> = mutableState.asStateFlow()

    internal fun set(state: RunState) {
        mutableState.value = state
    }
}

/** Starts, changes and stops the vibration service. */
object VibrationController {

    /** Starts vibrating, with a fresh timer. */
    fun start(context: Context, settings: VibrationSettings, timerMinutes: Int) =
        send(context, VibrationService.ACTION_START, settings, timerMinutes)

    /** Changes strength or pattern while running, keeping the timer as it is. */
    fun update(context: Context, settings: VibrationSettings) =
        send(context, VibrationService.ACTION_UPDATE, settings, timerMinutes = 0)

    fun stop(context: Context) {
        context.stopService(Intent(context, VibrationService::class.java))
    }

    private fun send(context: Context, action: String, settings: VibrationSettings, timerMinutes: Int) {
        val intent = Intent(context, VibrationService::class.java)
            .setAction(action)
            .putExtra(VibrationService.EXTRA_PATTERN, settings.pattern.id)
            .putExtra(VibrationService.EXTRA_STRENGTH, settings.strengthPercent)
            .putExtra(VibrationService.EXTRA_MINUTES, timerMinutes)
        ContextCompat.startForegroundService(context, intent)
    }
}
