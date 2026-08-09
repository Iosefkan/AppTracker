package com.iosefka.app_tracker.util

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Computes the "tracking day" key (yyyy-MM-dd) that a moment belongs to, given the
 * configured daily reset time. Shifting [now] back by the reset offset means the day
 * only rolls over once the reset time passes — the robust backstop for missed alarms.
 */
object DayKey {
    fun current(
        resetHour: Int,
        resetMinute: Int,
        now: LocalDateTime = LocalDateTime.now(),
    ): String {
        val shifted = now.minusHours(resetHour.toLong()).minusMinutes(resetMinute.toLong())
        return shifted.toLocalDate().toString()
    }

    fun isWeekend(dateKey: String): Boolean =
        try {
            val day = LocalDate.parse(dateKey).dayOfWeek
            day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY
        } catch (_: Exception) {
            false
        }

    /** The limit that applies on [dateKey] given separate weekday/weekend configs. */
    fun resolveLimit(weekdayMinutes: Int, weekendMinutes: Int, dateKey: String): Int =
        if (isWeekend(dateKey)) weekendMinutes else weekdayMinutes

    /** Epoch millis of the moment the given tracking day began (its reset boundary). */
    fun dayStartEpochMillis(dateKey: String, resetHour: Int, resetMinute: Int): Long =
        try {
            LocalDate.parse(dateKey)
                .atTime(resetHour, resetMinute)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        } catch (_: Exception) {
            0L
        }
}
