package com.iosefka.app_tracker

import com.iosefka.app_tracker.domain.DailyUsageRecord
import com.iosefka.app_tracker.domain.HistoryAnalytics
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryAnalyticsTest {

    private val min = 60_000L
    private val today = "2026-08-08"

    private fun rec(date: String, pkg: String, usedMin: Long, hit: Boolean) =
        DailyUsageRecord(date, pkg, pkg, 60, usedMin * min, hit)

    private val records = listOf(
        rec("2026-08-06", "a", 10, hit = false),
        rec("2026-08-07", "a", 70, hit = true),
        rec("2026-08-08", "a", 5, hit = false),
    )

    @Test
    fun lastDatesAreChronological() {
        assertEquals(listOf("2026-08-06", "2026-08-07", "2026-08-08"), HistoryAnalytics.lastDates(today, 3))
    }

    @Test
    fun dailyTotalsFillGapsWithZero() {
        val totals = HistoryAnalytics.dailyTotals(records, today, 5)
        assertEquals(5, totals.size)
        assertEquals(0L, totals[0].usedMillis)          // 08-04, no record
        assertEquals(10 * min, totals[2].usedMillis)    // 08-06
        assertEquals(70 * min, totals[3].usedMillis)    // 08-07
        assertEquals(5 * min, totals[4].usedMillis)     // 08-08
    }

    @Test
    fun streakCountsRecentCleanDaysUntilAMiss() {
        // Most recent (08-08) is clean, previous (08-07) hit the limit -> streak of 1.
        assertEquals(1, HistoryAnalytics.currentStreak(records, "a"))
    }

    @Test
    fun cleanDayCountCountsUnderLimitDays() {
        assertEquals(2, HistoryAnalytics.cleanDayCount(records, "a", today, 7))
    }

    @Test
    fun perAppSeriesHasOneEntryPerDay() {
        val series = HistoryAnalytics.perAppSeries(records, "a", today, 7)
        assertEquals(7, series.size)
        assertEquals(5 * min, series.last().usedMillis)
        assertEquals(0L, series.first().usedMillis) // gap day
    }

    @Test
    fun unknownAppHasNoStreak() {
        assertEquals(0, HistoryAnalytics.currentStreak(records, "missing"))
    }
}
