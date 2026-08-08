package com.iosefka.app_tracker.domain

import kotlinx.serialization.Serializable

/**
 * Per-app tracking record for the current day. Holds both the user's configured
 * limit and the live counters. Persisted as part of [TrackingState].
 */
@Serializable
data class TrackedAppState(
    val packageName: String,
    val label: String,
    val limitMinutes: Int,
    /** Whether this app is currently being tracked/enforced. Toggled per app. */
    val active: Boolean = false,
    val usedMillis: Long = 0L,
    val blocked: Boolean = false,
    /** Bitmask of already-fired warning thresholds; see [Thresholds]. */
    val thresholdsFired: Int = 0,
) {
    val limitMillis: Long get() = limitMinutes * 60_000L
    val remainingMillis: Long get() = (limitMillis - usedMillis).coerceAtLeast(0L)
    val isOverLimit: Boolean get() = usedMillis >= limitMillis
    val progress: Float
        get() = if (limitMillis <= 0L) 1f else (usedMillis.toFloat() / limitMillis).coerceIn(0f, 1f)
}

/**
 * The single source of truth for tracking. [date] is the local calendar day these
 * counters belong to (yyyy-MM-dd); when the real day differs, counters roll over.
 */
@Serializable
data class TrackingState(
    val date: String = "",
    val apps: List<TrackedAppState> = emptyList(),
) {
    fun app(pkg: String): TrackedAppState? = apps.firstOrNull { it.packageName == pkg }
    fun isTracked(pkg: String): Boolean = apps.any { it.packageName == pkg }

    /** True when at least one app is actively tracked (drives the foreground service). */
    val anyActive: Boolean get() = apps.any { it.active }
}

/** Warning thresholds, in minutes remaining, and their bitmask positions. */
object Thresholds {
    val MINUTES = intArrayOf(30, 10, 1)

    fun bit(index: Int): Int = 1 shl index
    fun isFired(mask: Int, index: Int): Boolean = mask and bit(index) != 0
    fun withFired(mask: Int, index: Int): Int = mask or bit(index)
}
