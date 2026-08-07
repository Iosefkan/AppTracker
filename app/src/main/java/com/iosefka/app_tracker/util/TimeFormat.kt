package com.iosefka.app_tracker.util

import android.content.Context
import com.iosefka.app_tracker.R
import java.util.Locale

/** Localized duration formatting shared by the UI and notifications. */
object TimeFormat {

    /**
     * Formats [millis] as a localized "1h 20m" / "45m" string.
     * @param ceilMinutes round up to the next whole minute (used for "time remaining").
     */
    fun formatDuration(context: Context, millis: Long, ceilMinutes: Boolean = false): String {
        val safe = millis.coerceAtLeast(0L)
        val totalMinutes = if (ceilMinutes) {
            ((safe + 59_999L) / 60_000L).toInt()
        } else {
            (safe / 60_000L).toInt()
        }
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return if (hours > 0) {
            context.getString(R.string.time_h_m, hours, minutes)
        } else {
            context.getString(R.string.time_m, minutes)
        }
    }

    /** "HH:mm" for the daily reset time. */
    fun formatClock(hour: Int, minute: Int): String =
        String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
}
