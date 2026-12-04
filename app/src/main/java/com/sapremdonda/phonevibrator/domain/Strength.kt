package com.sapremdonda.phonevibrator.domain

import kotlin.math.roundToInt

object Strength {
    const val MIN = 5
    const val MAX = 100
    const val STEP = 5
    const val DEFAULT = 75
    const val MAX_AMPLITUDE = 255

    /** Number of in-between stops on a slider from MIN to MAX in STEP increments. */
    const val SLIDER_STEPS = (MAX - MIN) / STEP - 1

    /** Maps a 1–100% strength to the motor's 1–255 amplitude. */
    fun toAmplitude(percent: Int): Int =
        (percent.coerceIn(1, 100) * MAX_AMPLITUDE / 100f).roundToInt().coerceIn(1, MAX_AMPLITUDE)

    /** Rounds a slider value to the nearest step, kept within MIN..MAX. */
    fun snap(value: Float): Int = ((value / STEP).roundToInt() * STEP).coerceIn(MIN, MAX)
}

enum class StrengthPreset(val percent: Int) {
    LOW(25),
    MEDIUM(50),
    HIGH(75),
    MAX(100);

    companion object {
        fun matching(percent: Int): StrengthPreset? = entries.firstOrNull { it.percent == percent }
    }
}

/** Everything the motor needs to know to play. */
data class VibrationSettings(val pattern: VibrationPattern, val strengthPercent: Int)
