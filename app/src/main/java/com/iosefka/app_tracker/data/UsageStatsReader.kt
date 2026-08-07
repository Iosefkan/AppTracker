package com.iosefka.app_tracker.data

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context

/**
 * Reads real foreground time from [UsageStatsManager] (requires the Usage Access grant).
 * Used to seed the engine on startup so time spent while the service was dead isn't lost.
 * Best-effort: returns an empty map if the permission is missing.
 */
class UsageStatsReader(context: Context) {

    private val usm =
        context.applicationContext.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

    fun foregroundMillisSince(
        startEpochMillis: Long,
        endEpochMillis: Long,
        packages: Set<String>,
    ): Map<String, Long> {
        val result = HashMap<String, Long>()
        if (packages.isEmpty() || startEpochMillis <= 0L || endEpochMillis <= startEpochMillis) {
            return result
        }
        try {
            val events = usm.queryEvents(startEpochMillis, endEpochMillis) ?: return result
            val resumedAt = HashMap<String, Long>()
            val event = UsageEvents.Event()
            while (events.getNextEvent(event)) {
                val pkg = event.packageName ?: continue
                if (pkg !in packages) continue
                when (event.eventType) {
                    UsageEvents.Event.ACTIVITY_RESUMED ->
                        resumedAt[pkg] = event.timeStamp
                    UsageEvents.Event.ACTIVITY_PAUSED -> {
                        val start = resumedAt.remove(pkg) ?: continue
                        result[pkg] = (result[pkg] ?: 0L) + (event.timeStamp - start).coerceAtLeast(0L)
                    }
                }
            }
            // Apps still in the foreground at the end of the window.
            for ((pkg, start) in resumedAt) {
                result[pkg] = (result[pkg] ?: 0L) + (endEpochMillis - start).coerceAtLeast(0L)
            }
        } catch (_: Exception) {
            // No permission or transient failure; return whatever was gathered.
        }
        return result
    }
}
