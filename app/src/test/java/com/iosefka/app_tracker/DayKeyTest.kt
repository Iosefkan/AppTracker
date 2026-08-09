package com.iosefka.app_tracker

import com.iosefka.app_tracker.util.DayKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class DayKeyTest {

    @Test
    fun midnightResetUsesCalendarDate() {
        val now = LocalDateTime.of(2026, 8, 8, 2, 0)
        assertEquals("2026-08-08", DayKey.current(0, 0, now))
    }

    @Test
    fun beforeCustomResetStillCountsAsPreviousDay() {
        // Reset at 04:00; at 02:00 we are still in the previous tracking day.
        val now = LocalDateTime.of(2026, 8, 8, 2, 0)
        assertEquals("2026-08-07", DayKey.current(4, 0, now))
    }

    @Test
    fun afterCustomResetRollsToNewDay() {
        val now = LocalDateTime.of(2026, 8, 8, 5, 0)
        assertEquals("2026-08-08", DayKey.current(4, 0, now))
    }

    @Test
    fun dayStartEpochIsPositiveForValidKey() {
        assertTrue(DayKey.dayStartEpochMillis("2026-08-08", 0, 0) > 0L)
    }

    @Test
    fun dayStartEpochZeroForInvalidKey() {
        assertEquals(0L, DayKey.dayStartEpochMillis("not-a-date", 0, 0))
    }

    // 2023-01-01 was a Sunday, so 01-07 = Sat, 01-08 = Sun, 01-09 = Mon.
    @Test
    fun weekendDetection() {
        assertTrue(DayKey.isWeekend("2023-01-07"))
        assertTrue(DayKey.isWeekend("2023-01-08"))
        assertFalse(DayKey.isWeekend("2023-01-09"))
    }

    @Test
    fun resolveLimitPicksWeekendOnWeekend() {
        assertEquals(60, DayKey.resolveLimit(60, 180, "2023-01-09")) // Monday -> weekday
        assertEquals(180, DayKey.resolveLimit(60, 180, "2023-01-08")) // Sunday -> weekend
    }

    @Test
    fun resolveLimitSupportsAlwaysBlockedZero() {
        assertEquals(0, DayKey.resolveLimit(0, 60, "2023-01-09")) // weekday always-blocked
    }
}
