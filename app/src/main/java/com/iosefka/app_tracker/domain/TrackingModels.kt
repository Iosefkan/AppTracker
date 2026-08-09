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
    /** The limit resolved for the current tracking day (weekday vs weekend). Enforcement/UI read this. */
    val limitMinutes: Int,
    /** Configured limit for Mon–Fri (0 = always blocked). */
    val weekdayLimitMinutes: Int = 0,
    /** Configured limit for Sat/Sun (0 = always blocked). */
    val weekendLimitMinutes: Int = 0,
    /** Whether this app is currently being tracked/enforced. Toggled per app. */
    val active: Boolean = false,
    val usedMillis: Long = 0L,
    val blocked: Boolean = false,
    /** Bitmask of already-fired warning thresholds; see [Thresholds]. */
    val thresholdsFired: Int = 0,
) {
    val limitMillis: Long get() = limitMinutes * 60_000L
    val remainingMillis: Long get() = (limitMillis - usedMillis).coerceAtLeast(0L)
    val progress: Float
        get() = if (limitMillis <= 0L) 1f else (usedMillis.toFloat() / limitMillis).coerceIn(0f, 1f)

    /** A 0-minute limit means the app is blocked whenever it's opened. */
    val isAlwaysBlocked: Boolean get() = limitMinutes <= 0
    val weekendDiffers: Boolean get() = weekdayLimitMinutes != weekendLimitMinutes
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
