package com.sapremdonda.phonevibrator.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StrengthTest {

    @Test
    fun `percent maps onto the motor range`() {
        assertEquals(255, Strength.toAmplitude(100))
        assertEquals(128, Strength.toAmplitude(50))
        assertEquals(3, Strength.toAmplitude(1))
    }

    @Test
    fun `out of range percent is clamped`() {
        assertEquals(255, Strength.toAmplitude(400))
        assertEquals(3, Strength.toAmplitude(0))
        assertEquals(3, Strength.toAmplitude(-20))
    }

    @Test
    fun `slider values snap to steps of five within range`() {
        assertEquals(70, Strength.snap(71.9f))
        assertEquals(75, Strength.snap(72.6f))
        assertEquals(Strength.MIN, Strength.snap(0f))
        assertEquals(Strength.MAX, Strength.snap(130f))
    }

    @Test
    fun `slider has one stop per step between min and max`() {
        // 5, 10, … 100 is 20 values: the two ends plus 18 stops in between.
        assertEquals(18, Strength.SLIDER_STEPS)
    }

    @Test
    fun `presets match exact values only`() {
        assertEquals(StrengthPreset.HIGH, StrengthPreset.matching(75))
        assertEquals(StrengthPreset.MAX, StrengthPreset.matching(100))
        assertNull(StrengthPreset.matching(70))
    }

    @Test
    fun `default strength is one of the presets`() {
        assertEquals(StrengthPreset.HIGH, StrengthPreset.matching(Strength.DEFAULT))
    }
}
