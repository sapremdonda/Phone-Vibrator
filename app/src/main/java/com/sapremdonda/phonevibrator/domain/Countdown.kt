package com.sapremdonda.phonevibrator.domain

/** Timer maths. All times are milliseconds on one monotonic clock (elapsedRealtime). */
object Countdown {
    const val NO_LIMIT = 0
    const val DEFAULT_MINUTES = 10
    val OPTIONS: List<Int> = listOf(NO_LIMIT, 1, 5, 10, 15, 30, 60)

    /** When the timer ends, or null when there is no time limit. */
    fun endAt(startMs: Long, minutes: Int): Long? =
        if (minutes <= NO_LIMIT) null else startMs + minutes * 60_000L

    /** Time left, never negative, or null when there is no time limit. */
    fun remainingMs(endAt: Long?, nowMs: Long): Long? = endAt?.let { (it - nowMs).coerceAtLeast(0L) }

    fun isFinished(endAt: Long?, nowMs: Long): Boolean = endAt != null && nowMs >= endAt

    /** How much of the timer has passed, from 0 to 1. Always 0 with no time limit. */
    fun progress(startMs: Long, endAt: Long?, nowMs: Long): Float {
        if (endAt == null || endAt <= startMs) return 0f
        return ((nowMs - startMs).toFloat() / (endAt - startMs)).coerceIn(0f, 1f)
    }

    /**
     * "4:05" or "1:02:03". Rounds up to the whole second so the display
     * shows 0:01 until the very end, never 0:00 while still running.
     */
    fun format(ms: Long): String {
        val totalSeconds = (ms.coerceAtLeast(0L) + 999) / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) "$hours:${minutes.pad()}:${seconds.pad()}" else "$minutes:${seconds.pad()}"
    }

    private fun Long.pad() = toString().padStart(2, '0')
}
