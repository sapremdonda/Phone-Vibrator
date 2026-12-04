package com.sapremdonda.phonevibrator.vibration

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.sapremdonda.phonevibrator.domain.Strength
import com.sapremdonda.phonevibrator.domain.VibrationSettings
import com.sapremdonda.phonevibrator.domain.toOnOffWaveform
import com.sapremdonda.phonevibrator.domain.toWaveform

/**
 * Talks to the motor directly.
 *
 * - No Compose HapticFeedback and no predefined effects (EFFECT_CLICK etc.):
 *   many motors can't play them, and some phones mute them when touch feedback is off.
 * - Every call says what it is for (alarm). Without that, some phones (vivo)
 *   treat it as touch feedback and silence it. Alarm usage also keeps
 *   vibrating after the screen turns off.
 */
class VibrationPlayer(context: Context) {

    private val vibrator: Vibrator = context.defaultVibrator()

    val hasVibrator: Boolean get() = vibrator.hasVibrator()
    val hasAmplitudeControl: Boolean get() = vibrator.hasAmplitudeControl()

    /** Plays the pattern on a loop until [stop]. */
    fun play(settings: VibrationSettings) = vibrate(effectFor(settings))

    /** A single short buzz, to check the motor. */
    fun buzz(strengthPercent: Int, durationMs: Long = 300) {
        val amplitude = if (hasAmplitudeControl) {
            Strength.toAmplitude(strengthPercent)
        } else {
            VibrationEffect.DEFAULT_AMPLITUDE
        }
        vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
    }

    fun stop() = vibrator.cancel()

    private fun effectFor(settings: VibrationSettings): VibrationEffect =
        if (hasAmplitudeControl) {
            val waveform = settings.pattern.toWaveform(settings.strengthPercent)
            VibrationEffect.createWaveform(
                waveform.timings.toLongArray(),
                waveform.amplitudes.toIntArray(),
                waveform.repeatIndex,
            )
        } else {
            val waveform = settings.pattern.toOnOffWaveform()
            VibrationEffect.createWaveform(waveform.timings.toLongArray(), waveform.repeatIndex)
        }

    private fun vibrate(effect: VibrationEffect) {
        if (!hasVibrator) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            vibrator.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM))
        } else {
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            @Suppress("DEPRECATION")
            vibrator.vibrate(effect, attributes)
        }
    }
}

/** VibratorManager.defaultVibrator on Android 12+, the old service before that. */
fun Context.defaultVibrator(): Vibrator =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        getSystemService(VibratorManager::class.java).defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        getSystemService(Vibrator::class.java)
    }
