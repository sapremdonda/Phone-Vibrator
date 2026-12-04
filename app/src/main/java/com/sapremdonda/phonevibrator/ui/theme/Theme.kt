package com.sapremdonda.phonevibrator.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.sapremdonda.phonevibrator.R

// ───────────────────────── Colours ─────────────────────────
// The only place colours are defined. Screens read them through App.colors.

@Immutable
data class AppColors(
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val onSecondary: Color,
    /** Text and icons on red (Stop, Delete) and other status colours. */
    val onDanger: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val background: Color,
    val surface: Color,
    val field: Color,
    val border: Color,
    val separator: Color,
    val green: Color,
    val red: Color,
    val orange: Color,
    val isDark: Boolean,
) {
    /** A soft tint of any colour, for icon circles and selection lenses. */
    fun soft(color: Color): Color = color.copy(alpha = if (isDark) 0.22f else 0.10f)

    val primarySoft: Color get() = soft(primary)
}

val LightAppColors = AppColors(
    primary = Color(0xFF000000),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFFFFFFF),
    onSecondary = Color(0xFF000000),
    onDanger = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF1C1C1E),
    textSecondary = Color(0xFF55555B),
    textTertiary = Color(0xFF85858C),
    background = Color(0xFFF2F3F7),
    surface = Color(0xFFFFFFFF),
    field = Color(0xFFF2F3F7),
    border = Color.Black.copy(alpha = 0.06f),
    separator = Color.Black.copy(alpha = 0.08f),
    green = Color(0xFF1E8E3E),
    red = Color(0xFFD70015),
    orange = Color(0xFFC93400),
    isDark = false,
)

val DarkAppColors = AppColors(
    // Black and white swap in dark mode, so the brand stays visible on black.
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF000000),
    secondary = Color(0xFF000000),
    onSecondary = Color(0xFFFFFFFF),
    onDanger = Color(0xFFFFFFFF),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFA1A1A8),
    textTertiary = Color(0xFF6E6E76),
    background = Color(0xFF000000),
    surface = Color(0xFF1C1C1E),
    field = Color(0xFF2C2C2E),
    border = Color.White.copy(alpha = 0.08f),
    separator = Color.White.copy(alpha = 0.10f),
    green = Color(0xFF30D158),
    red = Color(0xFFFF453A),
    orange = Color(0xFFFF9F0A),
    isDark = true,
)

fun appColors(dark: Boolean): AppColors = if (dark) DarkAppColors else LightAppColors

val LocalAppColors = staticCompositionLocalOf { LightAppColors }

object App {
    val colors: AppColors
        @Composable @ReadOnlyComposable get() = LocalAppColors.current
}

/** Maps the tokens onto Material's scheme, so stock components match. */
private fun AppColors.toColorScheme(): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    val primaryContainer = primarySoft.compositeOver(surface)
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = primary,
        inversePrimary = primary,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = soft(secondary).compositeOver(surface),
        onSecondaryContainer = secondary,
        tertiary = secondary,
        onTertiary = onSecondary,
        tertiaryContainer = soft(secondary).compositeOver(surface),
        onTertiaryContainer = secondary,
        background = background,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = field,
        onSurfaceVariant = textSecondary,
        surfaceTint = surface,
        surfaceBright = surface,
        surfaceDim = background,
        surfaceContainerLowest = surface,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = field,
        outline = border,
        outlineVariant = separator,
        error = red,
        onError = onDanger,
        errorContainer = soft(red).compositeOver(surface),
        onErrorContainer = red,
    )
}

// ───────────────────────── Shape and spacing ─────────────────────────

val AppShape = RoundedCornerShape(18.dp)
val SheetShape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)

private val AppShapes = Shapes(
    extraSmall = AppShape,
    small = AppShape,
    medium = AppShape,
    large = AppShape,
    extraLarge = AppShape,
)

object Spacing {
    val screenSide = 20.dp
    val cardGap = 12.dp
    val cardPadding = 18.dp
    val screenBottom = 32.dp
    val hairline = 1.dp
}

// ───────────────────────── Type ─────────────────────────

val Nunito = FontFamily(
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
)

private fun TextStyle.nunito(weight: FontWeight) = copy(fontFamily = Nunito, fontWeight = weight)

private val AppTypography = Typography().run {
    Typography(
        displayLarge = displayLarge.nunito(FontWeight.ExtraBold),
        displayMedium = displayMedium.nunito(FontWeight.ExtraBold),
        displaySmall = displaySmall.nunito(FontWeight.ExtraBold),
        headlineLarge = headlineLarge.nunito(FontWeight.ExtraBold),
        headlineMedium = headlineMedium.nunito(FontWeight.ExtraBold),
        headlineSmall = headlineSmall.nunito(FontWeight.ExtraBold),
        titleLarge = titleLarge.nunito(FontWeight.Bold),
        titleMedium = titleMedium.nunito(FontWeight.Bold),
        titleSmall = titleSmall.nunito(FontWeight.Bold),
        bodyLarge = bodyLarge.nunito(FontWeight.SemiBold),
        bodyMedium = bodyMedium.nunito(FontWeight.SemiBold),
        bodySmall = bodySmall.nunito(FontWeight.SemiBold),
        labelLarge = labelLarge.nunito(FontWeight.Bold),
        labelMedium = labelMedium.nunito(FontWeight.Bold),
        labelSmall = labelSmall.nunito(FontWeight.Bold),
    )
}

/** The largest font scale the layouts allow (Android's "Larger"). */
const val MAX_FONT_SCALE = 1.3f

/** Caps font scaling for everything inside. Popups are separate windows, so they call it again. */
@Composable
fun CapFontScale(content: @Composable () -> Unit) {
    val density = LocalDensity.current
    if (density.fontScale <= MAX_FONT_SCALE) {
        content()
    } else {
        CompositionLocalProvider(
            LocalDensity provides Density(density.density, MAX_FONT_SCALE),
            content = content,
        )
    }
}

// ───────────────────────── Theme ─────────────────────────

@Composable
fun AppTheme(dark: Boolean, content: @Composable () -> Unit) {
    val colors = appColors(dark)
    CompositionLocalProvider(LocalAppColors provides colors) {
        MaterialTheme(
            colorScheme = colors.toColorScheme(),
            typography = AppTypography,
            shapes = AppShapes,
        ) {
            CompositionLocalProvider(
                LocalContentColor provides colors.textPrimary,
                LocalTextStyle provides AppTypography.bodyLarge,
            ) {
                CapFontScale(content)
            }
        }
    }
}
