@file:OptIn(ExperimentalLayoutApi::class)

package com.sapremdonda.phonevibrator.ui.vibrate

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.sapremdonda.phonevibrator.R
import com.sapremdonda.phonevibrator.data.AppSettings
import com.sapremdonda.phonevibrator.domain.Countdown
import com.sapremdonda.phonevibrator.domain.Strength
import com.sapremdonda.phonevibrator.domain.StrengthPreset
import com.sapremdonda.phonevibrator.domain.VibrationPattern
import com.sapremdonda.phonevibrator.ui.AppViewModel
import com.sapremdonda.phonevibrator.ui.components.AppCard
import com.sapremdonda.phonevibrator.ui.components.AppScreen
import com.sapremdonda.phonevibrator.ui.components.AppSlider
import com.sapremdonda.phonevibrator.ui.components.CardTitle
import com.sapremdonda.phonevibrator.ui.components.ChoiceChip
import com.sapremdonda.phonevibrator.ui.components.NoticeRow
import com.sapremdonda.phonevibrator.ui.descriptionRes
import com.sapremdonda.phonevibrator.ui.labelRes
import com.sapremdonda.phonevibrator.ui.percentLabel
import com.sapremdonda.phonevibrator.ui.timerLabel
import com.sapremdonda.phonevibrator.ui.theme.App
import com.sapremdonda.phonevibrator.vibration.RunState

@Composable
fun VibrateScreen(viewModel: AppViewModel, settings: AppSettings, status: RunState, bottomPadding: Dp) {
    val context = LocalContext.current
    // Android 13+ asks before showing the notification. Vibration starts either way.
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { viewModel.start() }
    val onStart = {
        val needsAsk = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (needsAsk) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS) else viewModel.start()
    }

    AppScreen(title = R.string.vibrate_title, bottomPadding = bottomPadding) {
        if (!viewModel.motor.hasVibrator) {
            AppCard {
                NoticeRow(Icons.Rounded.WarningAmber, stringResource(R.string.no_vibrator), App.colors.orange)
            }
        }
        HeroCard(
            status = status,
            settings = settings,
            canVibrate = viewModel.motor.hasVibrator,
            onStart = onStart,
            onStop = viewModel::stop,
        )
        StrengthCard(
            strength = settings.strength,
            adjustable = viewModel.motor.hasAmplitudeControl,
            onChange = viewModel::setStrength,
        )
        PatternCard(selected = settings.pattern, onSelect = viewModel::setPattern)
        TimerCard(selected = settings.timerMinutes, onSelect = viewModel::setTimer)
    }
}

@Composable
private fun StrengthCard(strength: Int, adjustable: Boolean, onChange: (Int) -> Unit) {
    // The slider moves freely; the motor only changes when the finger lifts.
    var draft by remember(strength) { mutableFloatStateOf(strength.toFloat()) }
    val snapped = Strength.snap(draft)
    AppCard {
        CardTitle(stringResource(R.string.strength), trailing = percentLabel(snapped))
        AppSlider(
            value = draft,
            onValueChange = { draft = it },
            onValueChangeFinished = { onChange(Strength.snap(draft)) },
            valueRange = Strength.MIN.toFloat()..Strength.MAX.toFloat(),
            steps = Strength.SLIDER_STEPS,
            enabled = adjustable,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StrengthPreset.entries.forEach { preset ->
                ChoiceChip(
                    label = stringResource(preset.labelRes()),
                    selected = snapped == preset.percent,
                    enabled = adjustable,
                    onClick = {
                        draft = preset.percent.toFloat()
                        onChange(preset.percent)
                    },
                )
            }
        }
        if (!adjustable) {
            Spacer(Modifier.height(12.dp))
            NoticeRow(Icons.Rounded.WarningAmber, stringResource(R.string.no_strength_control), App.colors.orange)
        }
    }
}

@Composable
private fun PatternCard(selected: VibrationPattern, onSelect: (VibrationPattern) -> Unit) {
    AppCard {
        CardTitle(stringResource(R.string.pattern))
        Spacer(Modifier.height(12.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            VibrationPattern.entries.forEach { pattern ->
                ChoiceChip(
                    label = stringResource(pattern.labelRes()),
                    selected = pattern == selected,
                    onClick = { onSelect(pattern) },
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        PatternPreview(selected, App.colors.primary)
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(selected.descriptionRes()),
            style = MaterialTheme.typography.bodyMedium,
            color = App.colors.textSecondary,
        )
    }
}

/** Bars for each buzz in the pattern: width is how long, height is how strong. */
@Composable
private fun PatternPreview(pattern: VibrationPattern, color: Color) {
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(28.dp),
    ) {
        val loops = (PREVIEW_MS / pattern.cycleMs).toInt().coerceIn(1, 10)
        val totalMs = pattern.cycleMs * loops
        val gap = 2.dp.toPx()
        val radius = CornerRadius(3.dp.toPx())
        var x = 0f
        repeat(loops) {
            pattern.steps.forEach { step ->
                val width = size.width * step.durationMs / totalMs
                if (step.isOn) {
                    val height = size.height * (0.25f + 0.75f * step.level)
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(x, (size.height - height) / 2),
                        size = Size((width - gap).coerceAtLeast(1f), height),
                        cornerRadius = radius,
                    )
                }
                x += width
            }
        }
    }
}

private const val PREVIEW_MS = 2_000L

@Composable
private fun TimerCard(selected: Int, onSelect: (Int) -> Unit) {
    AppCard {
        CardTitle(stringResource(R.string.timer))
        Spacer(Modifier.height(12.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Countdown.OPTIONS.forEach { minutes ->
                ChoiceChip(
                    label = timerLabel(minutes),
                    selected = minutes == selected,
                    onClick = { onSelect(minutes) },
                )
            }
        }
    }
}
