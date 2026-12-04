package com.sapremdonda.phonevibrator.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sapremdonda.phonevibrator.BuildConfig
import com.sapremdonda.phonevibrator.R
import com.sapremdonda.phonevibrator.data.AppSettings
import com.sapremdonda.phonevibrator.data.ThemeMode
import com.sapremdonda.phonevibrator.ui.AppViewModel
import com.sapremdonda.phonevibrator.ui.components.AppCard
import com.sapremdonda.phonevibrator.ui.components.AppScreen
import com.sapremdonda.phonevibrator.ui.components.AppSheet
import com.sapremdonda.phonevibrator.ui.components.AppSwitch
import com.sapremdonda.phonevibrator.ui.components.ConfirmSheet
import com.sapremdonda.phonevibrator.ui.components.IconCircle
import com.sapremdonda.phonevibrator.ui.components.RowSeparator
import com.sapremdonda.phonevibrator.ui.components.SectionLabel
import com.sapremdonda.phonevibrator.ui.components.SettingsRow
import com.sapremdonda.phonevibrator.ui.labelRes
import com.sapremdonda.phonevibrator.ui.theme.App
import com.sapremdonda.phonevibrator.vibration.RunState

@Composable
fun SettingsScreen(viewModel: AppViewModel, settings: AppSettings, status: RunState, bottomPadding: Dp) {
    var showTheme by rememberSaveable { mutableStateOf(false) }
    var confirmReset by rememberSaveable { mutableStateOf(false) }

    AppScreen(title = R.string.settings_title, bottomPadding = bottomPadding) {
        SectionLabel(stringResource(R.string.section_appearance))
        RowsCard {
            SettingsRow(
                icon = Icons.Rounded.Palette,
                title = stringResource(R.string.theme),
                subtitle = stringResource(settings.themeMode.labelRes()),
                onClick = { showTheme = true },
            )
        }

        SectionLabel(stringResource(R.string.section_vibration))
        RowsCard {
            SettingsRow(
                icon = Icons.Rounded.WbSunny,
                title = stringResource(R.string.keep_screen_on),
                subtitle = stringResource(R.string.keep_screen_on_subtitle),
                onClick = { viewModel.setKeepScreenOn(!settings.keepScreenOn) },
                trailing = { AppSwitch(checked = settings.keepScreenOn, onCheckedChange = viewModel::setKeepScreenOn) },
            )
            RowSeparator()
            SettingsRow(
                icon = Icons.Rounded.Vibration,
                title = stringResource(R.string.test_buzz),
                subtitle = stringResource(
                    if (status.running) R.string.test_buzz_busy else R.string.test_buzz_subtitle,
                ),
                enabled = viewModel.motor.hasVibrator && !status.running,
                onClick = viewModel::testBuzz,
            )
            RowSeparator()
            SettingsRow(
                icon = Icons.Rounded.Tune,
                title = stringResource(R.string.strength_control),
                subtitle = stringResource(
                    if (viewModel.motor.hasAmplitudeControl) R.string.strength_control_yes else R.string.strength_control_no,
                ),
            )
        }

        SectionLabel(stringResource(R.string.section_other))
        RowsCard {
            SettingsRow(
                icon = Icons.Rounded.Info,
                title = stringResource(R.string.version),
                subtitle = BuildConfig.VERSION_NAME,
            )
            RowSeparator()
            SettingsRow(
                icon = Icons.Rounded.RestartAlt,
                title = stringResource(R.string.reset_settings),
                subtitle = stringResource(R.string.reset_settings_subtitle),
                danger = true,
                onClick = { confirmReset = true },
            )
        }
    }

    if (showTheme) {
        ThemeSheet(
            current = settings.themeMode,
            onPick = viewModel::setThemeMode,
            onDismiss = { showTheme = false },
        )
    }
    if (confirmReset) {
        ConfirmSheet(
            text = stringResource(R.string.reset_confirm_text),
            confirmLabel = stringResource(R.string.reset),
            onConfirm = viewModel::resetSettings,
            onDismiss = { confirmReset = false },
        )
    }
}

/** A card holding settings rows edge to edge. */
@Composable
private fun RowsCard(content: @Composable () -> Unit) {
    AppCard(contentPadding = PaddingValues(vertical = 4.dp)) { content() }
}

@Composable
private fun ThemeSheet(current: ThemeMode, onPick: (ThemeMode) -> Unit, onDismiss: () -> Unit) {
    AppSheet(title = stringResource(R.string.theme), onDismiss = onDismiss, showDone = true) { closer ->
        ThemeMode.entries.forEach { mode ->
            ThemeOption(
                mode = mode,
                selected = mode == current,
                // Close first; the theme then changes behind the cover.
                onClick = { closer.close { onPick(mode) } },
            )
        }
    }
}

@Composable
private fun ThemeOption(mode: ThemeMode, selected: Boolean, onClick: () -> Unit) {
    val colors = App.colors
    val icon: ImageVector = when (mode) {
        ThemeMode.SYSTEM -> Icons.Rounded.PhoneAndroid
        ThemeMode.LIGHT -> Icons.Rounded.LightMode
        ThemeMode.DARK -> Icons.Rounded.DarkMode
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconCircle(icon)
        Spacer(Modifier.width(14.dp))
        Text(
            text = stringResource(mode.labelRes()),
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(Icons.Rounded.Check, contentDescription = stringResource(R.string.option_selected), tint = colors.primary)
        }
    }
}
