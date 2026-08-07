package com.iosefka.app_tracker.domain

/**
 * Pure accounting logic, isolated from Android so it can be unit-tested directly.
 * Given elapsed foreground time, it advances a [TrackedAppState] and reports which
 * warning thresholds newly crossed and whether the app just hit its limit.
 */
object UsageLogic {

    data class TickResult(
        val app: TrackedAppState,
        val firedThresholdMinutes: List<Int>,
        val becameBlocked: Boolean,
    )

    fun applyElapsed(app: TrackedAppState, elapsedMillis: Long): TickResult {
        if (elapsedMillis <= 0L || app.blocked) {
            return TickResult(app, emptyList(), false)
        }

        val prevRemaining = app.remainingMillis
        val newUsed = app.usedMillis + elapsedMillis
        val newRemaining = (app.limitMillis - newUsed).coerceAtLeast(0L)

        var mask = app.thresholdsFired
        val fired = ArrayList<Int>()
        Thresholds.MINUTES.forEachIndexed { index, minutes ->
            val thresholdMillis = minutes * 60_000L
            val crossed = prevRemaining > thresholdMillis && newRemaining <= thresholdMillis
            if (crossed && !Thresholds.isFired(mask, index)) {
                mask = Thresholds.withFired(mask, index)
                fired.add(minutes)
            }
        }

        val becameBlocked = newUsed >= app.limitMillis
        val updated = app.copy(
            usedMillis = newUsed,
            thresholdsFired = mask,
            blocked = app.blocked || becameBlocked,
        )
        return TickResult(updated, fired, becameBlocked && !app.blocked)
    }

    /** Resets daily counters while keeping the configured limits. */
    fun rollOver(apps: List<TrackedAppState>): List<TrackedAppState> =
        apps.map { it.copy(usedMillis = 0L, blocked = false, thresholdsFired = 0) }
}
