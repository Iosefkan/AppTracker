package com.iosefka.app_tracker.domain

import java.time.LocalDate

/** Pure, Android-free analytics over [DailyUsageRecord]s, unit-tested directly. */
object HistoryAnalytics {

    data class DayTotal(val date: String, val usedMillis: Long)
    data class AppDay(val date: String, val usedMillis: Long, val limitMinutes: Int, val hitLimit: Boolean)

    /** The [days] calendar dates ending at [todayKey], oldest first. */
    fun lastDates(todayKey: String, days: Int): List<String> {
        val today = try {
            LocalDate.parse(todayKey)
        } catch (_: Exception) {
            return emptyList()
        }
        return (days - 1 downTo 0).map { today.minusDays(it.toLong()).toString() }
    }

    /** Total tracked usage per day across all apps, over the last [days], oldest first. */
    fun dailyTotals(records: List<DailyUsageRecord>, todayKey: String, days: Int): List<DayTotal> {
        val byDate = records.groupBy { it.date }
        return lastDates(todayKey, days).map { date ->
            DayTotal(date, byDate[date]?.sumOf { it.usedMillis } ?: 0L)
        }
    }

    /** One app's per-day series over the last [days], oldest first (missing days are zero). */
    fun perAppSeries(records: List<DailyUsageRecord>, pkg: String, todayKey: String, days: Int): List<AppDay> {
        val byDate = records.filter { it.packageName == pkg }.associateBy { it.date }
        return lastDates(todayKey, days).map { date ->
            val r = byDate[date]
            if (r == null) AppDay(date, 0L, 0, false)
            else AppDay(date, r.usedMillis, r.limitMinutes, r.hitLimit)
        }
    }

    /** Consecutive most-recent recorded days for [pkg] that stayed under the limit. */
    fun currentStreak(records: List<DailyUsageRecord>, pkg: String): Int {
        val ordered = records.filter { it.packageName == pkg }.sortedByDescending { it.date }
        var streak = 0
        for (r in ordered) {
            if (r.hitLimit) break
            streak++
        }
        return streak
    }

    /** How many of the last [days] have a record for [pkg] that stayed under the limit. */
    fun cleanDayCount(records: List<DailyUsageRecord>, pkg: String, todayKey: String, days: Int): Int {
        val cleanDates = records.filter { it.packageName == pkg && !it.hitLimit }.mapTo(HashSet()) { it.date }
        return lastDates(todayKey, days).count { it in cleanDates }
    }
}
