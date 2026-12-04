package com.sapremdonda.phonevibrator.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sapremdonda.phonevibrator.ui.theme.App
import com.sapremdonda.phonevibrator.ui.theme.AppShape
import com.sapremdonda.phonevibrator.ui.theme.Spacing
import kotlin.math.abs
import kotlin.math.roundToInt

// ───────────────────────── Motion ─────────────────────────

/** A gentle spring shrink while pressed. */
fun Modifier.pressScale(interactionSource: InteractionSource, pressedScale: Float = 0.97f): Modifier =
    composed {
        val pressed by interactionSource.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (pressed) pressedScale else 1f,
            animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
            label = "pressScale",
        )
        graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    }

/**
 * Scale 1 → [peak] → 1 each time [trigger] becomes true, but not on first show.
 * Returns the current scale.
 */
@Composable
private fun popScale(trigger: Boolean, peak: Float): Float {
    val scale = remember { Animatable(1f) }
    val firstRun = remember { booleanArrayOf(true) }
    LaunchedEffect(trigger) {
        if (firstRun[0]) {
            firstRun[0] = false
            return@LaunchedEffect
        }
        if (trigger) {
            scale.animateTo(peak, tween(durationMillis = 90, easing = FastOutSlowInEasing))
            scale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
        }
    }
    return scale.value
}

// ───────────────────────── Layout ─────────────────────────

/** A scrolling, left-aligned screen with a big title. */
@Composable
fun AppScreen(
    @StringRes title: Int,
    bottomPadding: Dp,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(start = Spacing.screenSide, end = Spacing.screenSide, top = 12.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(Spacing.cardGap),
    ) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.headlineLarge,
            color = App.colors.textPrimary,
            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
        )
        content()
    }
}

/** A flat card: surface colour, 1dp hairline border, no shadow. */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(Spacing.cardPadding),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = App.colors
    val source = remember { MutableInteractionSource() }
    val clickModifier = if (onClick != null) {
        Modifier
            .pressScale(source)
            .clip(AppShape)
            .clickable(interactionSource = source, indication = LocalIndication.current, onClick = onClick)
    } else {
        Modifier.clip(AppShape)
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(clickModifier)
            .background(colors.surface)
            .border(Spacing.hairline, colors.border, AppShape)
            .padding(contentPadding),
        content = content,
    )
}

/** A small label above a group of cards or fields. No icon. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = App.colors.textSecondary,
        modifier = modifier.padding(start = 4.dp, top = 8.dp),
    )
}

/** Title for the top of a card. */
@Composable
fun CardTitle(text: String, modifier: Modifier = Modifier, trailing: String? = null) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = App.colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) {
            Text(text = trailing, style = MaterialTheme.typography.titleMedium, color = App.colors.primary)
        }
    }
}

/** A thin line between rows inside a card, starting after the icon. */
@Composable
fun RowSeparator(startIndent: Dp = 68.dp) {
    HorizontalDivider(
        modifier = Modifier.padding(start = startIndent),
        thickness = Dp.Hairline,
        color = App.colors.separator,
    )
}

/** An icon with a coloured line of text, for warnings and notes. */
@Composable
fun NoticeRow(icon: ImageVector, text: String, tint: Color, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = App.colors.textSecondary)
    }
}

// ───────────────────────── Buttons ─────────────────────────

private val ButtonHeight = 50.dp

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) = FilledButton(text, onClick, modifier, enabled, icon, App.colors.primary, App.colors.onPrimary)

/** Filled red, for Stop, Delete and confirming anything destructive. */
@Composable
fun DangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) = FilledButton(text, onClick, modifier, enabled, icon, App.colors.red, App.colors.onDanger)

@Composable
private fun FilledButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    icon: ImageVector?,
    container: Color,
    content: Color,
) {
    val colors = App.colors
    val source = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        modifier = modifier.pressScale(source).height(ButtonHeight),
        enabled = enabled,
        shape = AppShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = colors.field,
            disabledContentColor = colors.textTertiary,
        ),
        elevation = null,
        contentPadding = PaddingValues(horizontal = 20.dp),
        interactionSource = source,
    ) {
        ButtonLabel(text, icon)
    }
}

/** Same size as PrimaryButton, outlined with tinted text. */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    tint: Color = App.colors.primary,
) {
    val colors = App.colors
    val source = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.pressScale(source).height(ButtonHeight),
        enabled = enabled,
        shape = AppShape,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = tint,
            disabledContentColor = colors.textTertiary,
        ),
        border = BorderStroke(Spacing.hairline, colors.separator),
        contentPadding = PaddingValues(horizontal = 20.dp),
        interactionSource = source,
    ) {
        ButtonLabel(text, icon)
    }
}

/** One line, bold; long labels shrink a little instead of being cut off. */
@Composable
private fun RowScope.ButtonLabel(text: String, icon: ImageVector?) {
    if (icon != null) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
    }
    BasicText(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
            fontSize = 17.sp,
            color = LocalContentColor.current,
            textAlign = TextAlign.Center,
        ),
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 17.sp, stepSize = 0.5.sp),
    )
}

// ───────────────────────── Choices and inputs ─────────────────────────

/** A chip for picking one option. Filled with primary when selected, and pops when picked. */
@Composable
fun ChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = App.colors
    val pop = popScale(trigger = selected, peak = 1.07f)
    val source = remember { MutableInteractionSource() }
    val background by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.field,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "chipBackground",
    )
    val content by animateColorAsState(
        targetValue = if (selected) colors.onPrimary else colors.textPrimary,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "chipContent",
    )
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pop
                scaleY = pop
            }
            .pressScale(source)
            .alpha(if (enabled) 1f else 0.5f)
            .heightIn(min = 40.dp)
            .clip(AppShape)
            .background(background)
            .border(Spacing.hairline, if (selected) Color.Transparent else colors.border, AppShape)
            .selectable(
                selected = selected,
                interactionSource = source,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = content, maxLines = 1)
    }
}

@Composable
fun AppSwitch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, enabled: Boolean = true) {
    val colors = App.colors
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = colors.onPrimary,
            checkedTrackColor = colors.primary,
            checkedBorderColor = colors.primary,
            uncheckedThumbColor = colors.textTertiary,
            uncheckedTrackColor = colors.field,
            uncheckedBorderColor = colors.textTertiary.copy(alpha = 0.5f),
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val colors = App.colors
    val state = remember(steps, valueRange) { SliderState(value, steps, valueRange) }
    SideEffect { if (state.value != value) state.value = value }
    Slider(
        state = state,
        onValueChange = {
            state.value = it
            onValueChange(it)
        },
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        onValueChangeFinished = onValueChangeFinished,
        colors = SliderDefaults.colors(
            thumbColor = colors.primary,
            activeTrackColor = colors.primary,
            inactiveTrackColor = colors.textTertiary.copy(alpha = 0.25f),
            activeTickColor = Color.Transparent,
            inactiveTickColor = Color.Transparent,
            disabledThumbColor = colors.textTertiary,
            disabledActiveTrackColor = colors.textTertiary,
            disabledInactiveTrackColor = colors.textTertiary.copy(alpha = 0.2f),
            disabledActiveTickColor = Color.Transparent,
            disabledInactiveTickColor = Color.Transparent,
        ),
    )
}

// ───────────────────────── Settings rows ─────────────────────────

/** An icon in a soft 36dp circle. */
@Composable
fun IconCircle(icon: ImageVector, modifier: Modifier = Modifier, tint: Color = App.colors.primary) {
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(App.colors.soft(tint)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

/**
 * Icon circle, title, short line below, then [trailing] (a switch, say).
 * With no trailing content, a clickable row shows a chevron.
 */
@Composable
fun SettingsRow(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    danger: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = App.colors
    val accent = if (danger) colors.red else colors.primary
    val clickModifier = if (onClick != null) {
        Modifier.clickable(enabled = enabled, onClick = onClick)
    } else {
        Modifier
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(clickModifier)
            .alpha(if (enabled) 1f else 0.5f)
            .padding(horizontal = Spacing.cardPadding, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconCircle(icon, tint = accent)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (danger) colors.red else colors.textPrimary,
            )
            if (subtitle != null) {
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            }
        }
        when {
            trailing != null -> {
                Spacer(Modifier.width(12.dp))
                trailing()
            }
            onClick != null -> Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.textTertiary,
            )
        }
    }
}

// ───────────────────────── Floating tab bar ─────────────────────────

data class TabItem(val label: String, val icon: ImageVector)

val TabBarHeight = 64.dp
private val TabWidth = 96.dp
private val TabBarInset = 6.dp

/**
 * A floating pill in the style of iOS "liquid glass". A lens springs to the
 * selected tab, stretching while it moves and settling with a small wobble.
 */
@Composable
fun FloatingTabBar(
    items: List<TabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = App.colors
    val position = remember { Animatable(selectedIndex.toFloat()) }
    LaunchedEffect(selectedIndex) {
        position.animateTo(
            targetValue = selectedIndex.toFloat(),
            animationSpec = spring(dampingRatio = 0.55f, stiffness = 380f),
        )
    }
    val tabWidthPx = with(LocalDensity.current) { TabWidth.toPx() }
    val glass = colors.surface.copy(alpha = if (colors.isDark) 0.80f else 0.86f)

    Box(
        modifier = modifier
            .height(TabBarHeight)
            .clip(CircleShape)
            .background(glass)
            .border(Spacing.hairline, colors.border, CircleShape)
            .padding(TabBarInset),
    ) {
        // The lens.
        Box(
            Modifier
                .width(TabWidth)
                .fillMaxHeight()
                .offset { IntOffset((position.value * tabWidthPx).roundToInt(), 0) }
                .graphicsLayer {
                    // Reading value here re-runs this block every frame of the spring.
                    position.value
                    val stretch = (abs(position.velocity) * 0.07f).coerceAtMost(0.35f)
                    scaleX = 1f + stretch
                    scaleY = 1f - stretch * 0.35f
                }
                .clip(CircleShape)
                .background(colors.primarySoft),
        )
        Row {
            items.forEachIndexed { index, item ->
                TabButton(
                    item = item,
                    selected = index == selectedIndex,
                    onClick = { onSelect(index) },
                    modifier = Modifier.width(TabWidth).fillMaxHeight(),
                )
            }
        }
    }
}

@Composable
private fun TabButton(item: TabItem, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val colors = App.colors
    val pop = popScale(trigger = selected, peak = 1.2f)
    val tint by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.textSecondary,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tabTint",
    )
    Column(
        modifier = modifier
            .clip(CircleShape)
            .selectable(
                selected = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = pop
                    scaleY = pop
                },
        )
        Text(text = item.label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
    }
}
