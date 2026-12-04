package com.sapremdonda.phonevibrator.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.sapremdonda.phonevibrator.R
import com.sapremdonda.phonevibrator.data.ThemeMode
import com.sapremdonda.phonevibrator.domain.Countdown
import com.sapremdonda.phonevibrator.domain.StrengthPreset
import com.sapremdonda.phonevibrator.domain.VibrationPattern

// The domain stays free of Android, so its words live here.

@StringRes
fun VibrationPattern.labelRes(): Int = when (this) {
    VibrationPattern.STEADY -> R.string.pattern_steady
    VibrationPattern.PULSE -> R.string.pattern_pulse
    VibrationPattern.HEARTBEAT -> R.string.pattern_heartbeat
    VibrationPattern.WAVES -> R.string.pattern_waves
    VibrationPattern.RAPID -> R.string.pattern_rapid
    VibrationPattern.SOS -> R.string.pattern_sos
}

@StringRes
fun VibrationPattern.descriptionRes(): Int = when (this) {
    VibrationPattern.STEADY -> R.string.pattern_steady_description
    VibrationPattern.PULSE -> R.string.pattern_pulse_description
    VibrationPattern.HEARTBEAT -> R.string.pattern_heartbeat_description
    VibrationPattern.WAVES -> R.string.pattern_waves_description
    VibrationPattern.RAPID -> R.string.pattern_rapid_description
    VibrationPattern.SOS -> R.string.pattern_sos_description
}

@StringRes
fun StrengthPreset.labelRes(): Int = when (this) {
    StrengthPreset.LOW -> R.string.strength_low
    StrengthPreset.MEDIUM -> R.string.strength_medium
    StrengthPreset.HIGH -> R.string.strength_high
    StrengthPreset.MAX -> R.string.strength_max
}

@StringRes
fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
}

@Composable
fun timerLabel(minutes: Int): String = when {
    minutes <= Countdown.NO_LIMIT -> stringResource(R.string.timer_no_limit)
    minutes % 60 == 0 -> pluralStringResource(R.plurals.timer_hours, minutes / 60, minutes / 60)
    else -> stringResource(R.string.timer_minutes, minutes)
}

@Composable
fun percentLabel(percent: Int): String = stringResource(R.string.percent, percent)
