package com.sapremdonda.phonevibrator.ui.vibrate

import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sapremdonda.phonevibrator.R
import com.sapremdonda.phonevibrator.data.AppSettings
import com.sapremdonda.phonevibrator.domain.Countdown
import com.sapremdonda.phonevibrator.ui.components.AppCard
import com.sapremdonda.phonevibrator.ui.components.DangerButton
import com.sapremdonda.phonevibrator.ui.components.PrimaryButton
import com.sapremdonda.phonevibrator.ui.labelRes
import com.sapremdonda.phonevibrator.ui.percentLabel
import com.sapremdonda.phonevibrator.ui.theme.App
import com.sapremdonda.phonevibrator.ui.timerLabel
import com.sapremdonda.phonevibrator.vibration.RunState
import kotlinx.coroutines.delay

/** The centred "main visual": Start when idle, a big countdown and Stop while vibrating. */
@Composable
fun HeroCard(
    status: RunState,
    settings: AppSettings,
    canVibrate: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
) {
    val now by rememberNow(active = status.running)
    val progress = if (status.running && status.endAt != null) {
        Countdown.progress(status.startedAt, status.endAt, now)
    } else {
        null
    }

    AppCard {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            HeroVisual(running = status.running, progress = progress)
            Spacer(Modifier.height(16.dp))
            AnimatedContent(
                targetState = status.running,
                transitionSpec = { fadeIn(spring()) togetherWith fadeOut(spring()) },
                label = "hero",
            ) { running ->
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (running) {
                        val remaining = Countdown.remainingMs(status.endAt, now)
                        Text(
                            text = remaining?.let(Countdown::format) ?: stringResource(R.string.hero_vibrating),
                            style = MaterialTheme.typography.displaySmall,
                            color = App.colors.textPrimary,
                        )
                        Text(
                            text = stringResource(if (remaining != null) R.string.hero_left else R.string.hero_no_limit),
                            style = MaterialTheme.typography.bodyLarge,
                            color = App.colors.textSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(20.dp))
                        DangerButton(
                            text = stringResource(R.string.stop),
                            onClick = onStop,
                            icon = Icons.Rounded.Stop,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.hero_ready),
                            style = MaterialTheme.typography.titleLarge,
                            color = App.colors.textPrimary,
                        )
                        Text(
                            text = stringResource(
                                R.string.hero_summary,
                                stringResource(settings.pattern.labelRes()),
                                percentLabel(settings.strength),
                                timerLabel(settings.timerMinutes),
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = App.colors.textSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(20.dp))
                        PrimaryButton(
                            text = stringResource(R.string.start),
                            onClick = onStart,
                            enabled = canVibrate,
                            icon = Icons.Rounded.PlayArrow,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

/** A circle with the vibration icon. While running: rings ripple out, the icon shakes and a ring shows time left. */
@Composable
private fun HeroVisual(running: Boolean, progress: Float?) {
    val colors = App.colors
    val transition = rememberInfiniteTransition(label = "hero")
    val ripple by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_800, easing = LinearOutSlowInEasing)),
        label = "ripple",
    )
    val shake by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(70), RepeatMode.Reverse),
        label = "shake",
    )

    Box(Modifier.size(168.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val outer = size.minDimension / 2
            val core = outer * 0.52f
            if (running) {
                val ringStroke = Stroke(width = 2.dp.toPx())
                repeat(3) { i ->
                    val p = (ripple + i / 3f) % 1f
                    drawCircle(
                        color = colors.primary.copy(alpha = (1f - p) * 0.35f),
                        radius = core + (outer - 10.dp.toPx() - core) * p,
                        style = ringStroke,
                    )
                }
            }
            if (progress != null) {
                val width = 4.dp.toPx()
                val inset = width / 2
                drawCircle(color = colors.separator, radius = outer - inset, style = Stroke(width))
                drawArc(
                    color = colors.primary,
                    startAngle = -90f,
                    sweepAngle = 360f * (1f - progress),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - width, size.height - width),
                    style = Stroke(width, cap = StrokeCap.Round),
                )
            }
            drawCircle(color = if (running) colors.primary else colors.primarySoft, radius = core)
        }
        Icon(
            imageVector = Icons.Rounded.Vibration,
            contentDescription = null,
            tint = if (running) colors.onPrimary else colors.primary,
            modifier = Modifier
                .padding(4.dp)
                .size(44.dp)
                .graphicsLayer { rotationZ = if (running) shake else 0f },
        )
    }
}

/** The elapsedRealtime clock, ticking while [active]. */
@Composable
private fun rememberNow(active: Boolean): State<Long> =
    produceState(SystemClock.elapsedRealtime(), active) {
        value = SystemClock.elapsedRealtime()
        while (active) {
            delay(200)
            value = SystemClock.elapsedRealtime()
        }
    }
