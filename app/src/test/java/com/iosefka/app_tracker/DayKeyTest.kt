package com.iosefka.app_tracker

import com.iosefka.app_tracker.util.DayKey
import org.junit.Assert.assertEquals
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
}
