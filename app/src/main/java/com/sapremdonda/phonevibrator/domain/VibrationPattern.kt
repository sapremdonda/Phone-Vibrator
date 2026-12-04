package com.sapremdonda.phonevibrator.domain

import kotlin.math.roundToInt

/**
 * One piece of a pattern: how long it lasts and how strong it is,
 * relative to the strength the user picked (0 = off, 1 = full).
 */
data class Step(val durationMs: Long, val level: Float) {
    init {
        require(durationMs > 0) { "durationMs must be positive" }
        require(level in 0f..1f) { "level must be between 0 and 1" }
    }

    val isOn: Boolean get() = level > 0f
}

/** Ready for VibrationEffect.createWaveform(timings, amplitudes, repeat). */
data class Waveform(val timings: List<Long>, val amplitudes: List<Int>, val repeatIndex: Int)

/**
 * Ready for VibrationEffect.createWaveform(timings, repeat), for motors without
 * amplitude control. Timings alternate off, on, off, on… starting with off.
 */
data class OnOffWaveform(val timings: List<Long>, val repeatIndex: Int)

enum class VibrationPattern(val id: String, val steps: List<Step>) {
    STEADY("steady", listOf(Step(1_000, 1f))),
    PULSE("pulse", listOf(Step(400, 1f), Step(400, 0f))),
    HEARTBEAT("heartbeat", listOf(Step(110, 1f), Step(120, 0f), Step(160, 0.7f), Step(700, 0f))),
    WAVES("waves", wavesSteps()),
    RAPID("rapid", listOf(Step(70, 1f), Step(70, 0f))),
    SOS("sos", sosSteps());

    /** Length of one loop of the pattern. */
    val cycleMs: Long get() = steps.sumOf { it.durationMs }

    companion object {
        val DEFAULT = STEADY

        fun fromId(id: String?): VibrationPattern = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

/** The pattern with real strengths, looping forever from the start. */
fun VibrationPattern.toWaveform(strengthPercent: Int): Waveform {
    val full = Strength.toAmplitude(strengthPercent)
    return Waveform(
        timings = steps.map { it.durationMs },
        amplitudes = steps.map { step ->
            if (!step.isOn) 0 else (full * step.level).roundToInt().coerceIn(1, Strength.MAX_AMPLITUDE)
        },
        repeatIndex = 0,
    )
}

/** The same rhythm as plain on/off, for motors that can't change strength. */
fun VibrationPattern.toOnOffWaveform(): OnOffWaveform {
    val merged = mutableListOf<Pair<Boolean, Long>>()
    for (step in steps) {
        val last = merged.lastOrNull()
        if (last != null && last.first == step.isOn) {
            merged[merged.lastIndex] = last.first to last.second + step.durationMs
        } else {
            merged += step.isOn to step.durationMs
        }
    }
    if (merged.first().first) merged.add(0, false to 0L)
    return OnOffWaveform(timings = merged.map { it.second }, repeatIndex = 0)
}

private fun wavesSteps(): List<Step> {
    val up = (1..8).map { Step(100, it / 8f) }
    val down = (7 downTo 1).map { Step(100, it / 8f) }
    return up + down + Step(250, 0f)
}

/** Morse code: · · ·  – – –  · · · with standard spacing (one unit = 150ms). */
private fun sosSteps(): List<Step> {
    val unit = 150L
    val gap = Step(unit, 0f)
    fun letter(length: Long) = listOf(Step(length, 1f), gap, Step(length, 1f), gap, Step(length, 1f))
    val letterGap = Step(unit * 3, 0f)
    val wordGap = Step(unit * 7, 0f)
    return letter(unit) + letterGap + letter(unit * 3) + letterGap + letter(unit) + wordGap
}
