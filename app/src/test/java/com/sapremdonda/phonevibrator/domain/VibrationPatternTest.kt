package com.sapremdonda.phonevibrator.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VibrationPatternTest {

    @Test
    fun `every pattern has valid timings and amplitudes`() {
        for (pattern in VibrationPattern.entries) {
            val waveform = pattern.toWaveform(Strength.MAX)
            assertEquals(pattern.name, waveform.timings.size, waveform.amplitudes.size)
            assertTrue(pattern.name, waveform.timings.all { it > 0 })
            assertTrue(pattern.name, waveform.amplitudes.all { it in 0..255 })
            assertTrue(pattern.name, waveform.amplitudes.any { it > 0 })
            assertEquals(pattern.name, 0, waveform.repeatIndex)
            assertEquals(pattern.name, pattern.cycleMs, waveform.timings.sum())
        }
    }

    @Test
    fun `pattern ids are unique and round trip`() {
        val ids = VibrationPattern.entries.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        for (pattern in VibrationPattern.entries) {
            assertEquals(pattern, VibrationPattern.fromId(pattern.id))
        }
    }

    @Test
    fun `unknown or missing id falls back to the default`() {
        assertEquals(VibrationPattern.DEFAULT, VibrationPattern.fromId("nope"))
        assertEquals(VibrationPattern.DEFAULT, VibrationPattern.fromId(null))
    }

    @Test
    fun `strength scales the amplitudes`() {
        assertEquals(listOf(255, 0), VibrationPattern.PULSE.toWaveform(100).amplitudes)
        assertEquals(listOf(128, 0), VibrationPattern.PULSE.toWaveform(50).amplitudes)
        assertEquals(listOf(64, 0), VibrationPattern.PULSE.toWaveform(25).amplitudes)
    }

    @Test
    fun `a quiet step never rounds down to silence`() {
        val amplitudes = VibrationPattern.WAVES.toWaveform(Strength.MIN).amplitudes
        val steps = VibrationPattern.WAVES.steps
        steps.forEachIndexed { i, step ->
            if (step.isOn) assertTrue("step $i", amplitudes[i] >= 1) else assertEquals(0, amplitudes[i])
        }
    }

    @Test
    fun `heartbeat second beat is softer than the first`() {
        val amps = VibrationPattern.HEARTBEAT.toWaveform(100).amplitudes
        assertEquals(255, amps[0])
        assertEquals(179, amps[2])
    }

    @Test
    fun `on off version starts with off and keeps the same total length`() {
        for (pattern in VibrationPattern.entries) {
            val onOff = pattern.toOnOffWaveform()
            assertEquals(pattern.name, pattern.cycleMs, onOff.timings.sum())
            assertEquals(pattern.name, 0, onOff.repeatIndex)
            assertTrue(pattern.name, onOff.timings.drop(1).all { it > 0 })
        }
    }

    @Test
    fun `on off version of steady is a single long buzz`() {
        assertEquals(listOf(0L, 1_000L), VibrationPattern.STEADY.toOnOffWaveform().timings)
    }

    @Test
    fun `on off version of pulse keeps the rhythm`() {
        assertEquals(listOf(0L, 400L, 400L), VibrationPattern.PULSE.toOnOffWaveform().timings)
    }

    @Test
    fun `on off version merges the soft steps of waves into one buzz`() {
        assertEquals(listOf(0L, 1_500L, 250L), VibrationPattern.WAVES.toOnOffWaveform().timings)
    }

    @Test
    fun `sos spells three short three long three short`() {
        val onDurations = VibrationPattern.SOS.steps.filter { it.isOn }.map { it.durationMs }
        assertEquals(listOf(150L, 150L, 150L, 450L, 450L, 450L, 150L, 150L, 150L), onDurations)
        assertEquals(1_050L, VibrationPattern.SOS.steps.last().durationMs)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `a step must have a length`() {
        Step(0, 1f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `a step level must be within 0 and 1`() {
        Step(100, 1.5f)
    }
}
