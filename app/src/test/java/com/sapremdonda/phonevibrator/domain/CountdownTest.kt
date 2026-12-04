package com.sapremdonda.phonevibrator.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CountdownTest {

    @Test
    fun `no limit has no end time`() {
        assertNull(Countdown.endAt(startMs = 1_000, minutes = Countdown.NO_LIMIT))
        assertNull(Countdown.endAt(startMs = 1_000, minutes = -3))
    }

    @Test
    fun `end time is start plus the minutes`() {
        assertEquals(1_000L + 5 * 60_000L, Countdown.endAt(startMs = 1_000, minutes = 5))
    }

    @Test
    fun `an hour does not overflow`() {
        assertEquals(3_600_000L, Countdown.endAt(startMs = 0, minutes = 60))
    }

    @Test
    fun `remaining time counts down and stops at zero`() {
        assertEquals(60_000L, Countdown.remainingMs(endAt = 100_000, nowMs = 40_000))
        assertEquals(0L, Countdown.remainingMs(endAt = 100_000, nowMs = 100_000))
        assertEquals(0L, Countdown.remainingMs(endAt = 100_000, nowMs = 250_000))
        assertNull(Countdown.remainingMs(endAt = null, nowMs = 40_000))
    }

    @Test
    fun `finished only once the end time is reached`() {
        assertFalse(Countdown.isFinished(endAt = 100_000, nowMs = 99_999))
        assertTrue(Countdown.isFinished(endAt = 100_000, nowMs = 100_000))
        assertFalse(Countdown.isFinished(endAt = null, nowMs = Long.MAX_VALUE))
    }

    @Test
    fun `progress goes from zero to one`() {
        assertEquals(0f, Countdown.progress(startMs = 0, endAt = 1_000, nowMs = 0), 0f)
        assertEquals(0.25f, Countdown.progress(startMs = 0, endAt = 1_000, nowMs = 250), 0f)
        assertEquals(1f, Countdown.progress(startMs = 0, endAt = 1_000, nowMs = 5_000), 0f)
        assertEquals(0f, Countdown.progress(startMs = 0, endAt = null, nowMs = 500), 0f)
    }

    @Test
    fun `format shows minutes and seconds`() {
        assertEquals("0:00", Countdown.format(0))
        assertEquals("0:01", Countdown.format(1))
        assertEquals("0:01", Countdown.format(1_000))
        assertEquals("0:59", Countdown.format(58_001))
        assertEquals("4:05", Countdown.format(245_000))
        assertEquals("10:00", Countdown.format(600_000))
    }

    @Test
    fun `format adds hours when needed`() {
        assertEquals("1:00:00", Countdown.format(3_600_000))
        assertEquals("1:02:03", Countdown.format(3_723_000))
    }

    @Test
    fun `format treats negative time as zero`() {
        assertEquals("0:00", Countdown.format(-5_000))
    }

    @Test
    fun `timer options start with no limit and include the default`() {
        assertEquals(Countdown.NO_LIMIT, Countdown.OPTIONS.first())
        assertTrue(Countdown.DEFAULT_MINUTES in Countdown.OPTIONS)
    }
}
