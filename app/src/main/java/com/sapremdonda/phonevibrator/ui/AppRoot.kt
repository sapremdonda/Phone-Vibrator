package com.sapremdonda.phonevibrator.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sapremdonda.phonevibrator.R
import com.sapremdonda.phonevibrator.data.AppSettings
import com.sapremdonda.phonevibrator.ui.components.FloatingTabBar
import com.sapremdonda.phonevibrator.ui.components.TabBarHeight
import com.sapremdonda.phonevibrator.ui.components.TabItem
import com.sapremdonda.phonevibrator.ui.settings.SettingsScreen
import com.sapremdonda.phonevibrator.ui.theme.AppColors
import com.sapremdonda.phonevibrator.ui.theme.AppTheme
import com.sapremdonda.phonevibrator.ui.theme.App
import com.sapremdonda.phonevibrator.ui.theme.Spacing
import com.sapremdonda.phonevibrator.ui.theme.appColors
import com.sapremdonda.phonevibrator.ui.vibrate.VibrateScreen
import kotlinx.coroutines.delay

private const val COVER_IN_MS = 180
private const val COVER_HOLD_MS = 650L
private const val COVER_OUT_MS = 250

private val TabBarBottomGap = 12.dp

/**
 * Applies the theme. When the theme changes, a cover fades in, the theme
 * switches underneath it, then the cover fades out. The cover is drawn in the
 * app's own window, not a Dialog, which would flicker.
 */
@Composable
fun AppRoot(viewModel: AppViewModel, onDarkThemeApplied: (Boolean) -> Unit) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    // Until the saved settings load, the window background shows.
    settings?.let { ThemedApp(viewModel, it, onDarkThemeApplied) }
}

@Composable
private fun ThemedApp(viewModel: AppViewModel, settings: AppSettings, onDarkThemeApplied: (Boolean) -> Unit) {
    val systemDark = isSystemInDarkTheme()
    var appliedMode by rememberSaveable { mutableStateOf(settings.themeMode) }
    val cover = remember { Animatable(0f) }

    LaunchedEffect(settings.themeMode) {
        if (settings.themeMode != appliedMode) {
            cover.animateTo(1f, tween(COVER_IN_MS, easing = FastOutSlowInEasing))
            appliedMode = settings.themeMode
            delay(COVER_HOLD_MS)
        }
        cover.animateTo(0f, tween(COVER_OUT_MS, easing = FastOutSlowInEasing))
    }

    val dark = appliedMode.isDark(systemDark)
    LaunchedEffect(dark) { onDarkThemeApplied(dark) }

    AppTheme(dark = dark) {
        MainTabs(viewModel, settings)
        ThemeCover(alpha = cover.value, colors = appColors(settings.themeMode.isDark(systemDark)))
    }
}

/** Fills the window with the new theme's background and swallows touches. */
@Composable
private fun ThemeCover(alpha: Float, colors: AppColors) {
    if (alpha <= 0f) return
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { this.alpha = alpha }
            .background(colors.background)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) awaitPointerEvent().changes.forEach { it.consume() }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Vibration,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(56.dp),
        )
    }
}

private enum class Tab { VIBRATE, SETTINGS }

@Composable
private fun MainTabs(viewModel: AppViewModel, settings: AppSettings) {
    val status by viewModel.status.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(Tab.VIBRATE) }
    val stateHolder = rememberSaveableStateHolder()

    BackHandler(enabled = tab != Tab.VIBRATE) { tab = Tab.VIBRATE }

    // Keep the screen on while vibrating, if asked.
    val view = LocalView.current
    val keepOn = settings.keepScreenOn && status.running
    DisposableEffect(keepOn) {
        view.keepScreenOn = keepOn
        onDispose { view.keepScreenOn = false }
    }

    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomPadding = navBottom + TabBarBottomGap + TabBarHeight + Spacing.screenBottom

    Box(
        Modifier
            .fillMaxSize()
            .background(App.colors.background),
    ) {
        Crossfade(targetState = tab, animationSpec = spring(), label = "tabs") { current ->
            stateHolder.SaveableStateProvider(current) {
                when (current) {
                    Tab.VIBRATE -> VibrateScreen(viewModel, settings, status, bottomPadding)
                    Tab.SETTINGS -> SettingsScreen(viewModel, settings, status, bottomPadding)
                }
            }
        }
        FloatingTabBar(
            items = listOf(
                TabItem(stringResource(R.string.tab_vibrate), Icons.Rounded.Vibration),
                TabItem(stringResource(R.string.tab_settings), Icons.Rounded.Settings),
            ),
            selectedIndex = tab.ordinal,
            onSelect = { tab = Tab.entries[it] },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = TabBarBottomGap),
        )
    }
}
