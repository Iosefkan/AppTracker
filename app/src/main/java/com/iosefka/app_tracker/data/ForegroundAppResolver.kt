package com.iosefka.app_tracker.data

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context

/**
 * Resolves the *real* foreground app each tick from [UsageStatsManager]. Unlike raw
 * accessibility events, this ignores dialogs, keyboards and the notification shade, and it
 * still knows the foreground app after a service restart (no dependency on a new event firing).
 *
 * Requires the Usage Access grant; returns null when unavailable so callers can fall back to
 * the accessibility signal. The last resolved package is cached so a quiet foreground (no new
 * events) keeps counting.
 */
class ForegroundAppResolver(context: Context) {

    private val usm =
        context.applicationContext.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

    @Volatile private var lastKnown: String? = null
    @Volatile private var everResolved = false

    fun current(): String? {
        val now = System.currentTimeMillis()
        val recent = lastResumedBetween(now - SHORT_LOOKBACK_MS, now)
        if (recent != null) {
            lastKnown = recent
            everResolved = true
            return recent
        }
        // Cold start with a quiet foreground: do one wide lookup to establish the current app.
        if (!everResolved) {
            val wide = lastResumedBetween(now - WIDE_LOOKBACK_MS, now)
            if (wide != null) {
                lastKnown = wide
                everResolved = true
            }
        }
        return lastKnown
    }

    private fun lastResumedBetween(start: Long, end: Long): String? {
        if (end <= start) return null
        return try {
            val events = usm.queryEvents(start, end) ?: return null
            var latest: String? = null
            val event = UsageEvents.Event()
            while (events.getNextEvent(event)) {
                if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                    latest = event.packageName
                }
            }
            latest
        } catch (_: Exception) {
            null
        }
    }

    private companion object {
        const val SHORT_LOOKBACK_MS = 15_000L
        const val WIDE_LOOKBACK_MS = 2 * 60 * 60 * 1000L // 2h, cold-start only
    }
}
