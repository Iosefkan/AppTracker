package com.iosefka.app_tracker

import com.iosefka.app_tracker.domain.Thresholds
import com.iosefka.app_tracker.domain.TrackedAppState
import com.iosefka.app_tracker.domain.UsageLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UsageLogicTest {

    private fun app(limitMinutes: Int, usedMillis: Long = 0L, mask: Int = 0, blocked: Boolean = false) =
        TrackedAppState(
            packageName = "pkg",
            label = "App",
            limitMinutes = limitMinutes,
            usedMillis = usedMillis,
            thresholdsFired = mask,
            blocked = blocked,
        )

    private val min = 60_000L

    @Test
    fun accruesUsedTime() {
        val result = UsageLogic.applyElapsed(app(limitMinutes = 60), 5 * min)
        assertEquals(5 * min, result.app.usedMillis)
        assertFalse(result.becameBlocked)
        assertTrue(result.firedThresholdMinutes.isEmpty())
    }

    @Test
    fun fires30MinuteWarningOnCross() {
        // Limit 45m, use 16m -> remaining crosses from 45m to 29m.
        val result = UsageLogic.applyElapsed(app(limitMinutes = 45), 16 * min)
        assertEquals(listOf(30), result.firedThresholdMinutes)
        assertTrue(Thresholds.isFired(result.app.thresholdsFired, 0))
    }

    @Test
    fun doesNotFireThresholdAlreadyPassedAtStart() {
        // Limit 30m: the 30-minute threshold is not meaningful, must not fire on first use.
        val result = UsageLogic.applyElapsed(app(limitMinutes = 30), 1 * min)
        assertTrue(result.firedThresholdMinutes.isEmpty())
    }

    @Test
    fun fires1MinuteWarningNearEnd() {
        // Limit 10m, used 8m30s, add 1m -> remaining 30s crosses the 1-minute threshold.
        val result = UsageLogic.applyElapsed(app(limitMinutes = 10, usedMillis = 510_000L), 1 * min)
        assertEquals(listOf(1), result.firedThresholdMinutes)
        assertFalse(result.becameBlocked)
    }

    @Test
    fun becomesBlockedWhenLimitReached() {
        val result = UsageLogic.applyElapsed(app(limitMinutes = 1), 1 * min)
        assertTrue(result.becameBlocked)
        assertTrue(result.app.blocked)
        assertEquals(0L, result.app.remainingMillis)
    }

    @Test
    fun doesNotRefireSameThreshold() {
        val already = app(limitMinutes = 45, mask = Thresholds.withFired(0, 0)) // 30m already fired
        val result = UsageLogic.applyElapsed(already, 16 * min)
        assertTrue(result.firedThresholdMinutes.isEmpty())
    }

    @Test
    fun blockedAppDoesNotAccrue() {
        val blocked = app(limitMinutes = 10, usedMillis = 10 * min, blocked = true)
        val result = UsageLogic.applyElapsed(blocked, 5 * min)
        assertEquals(10 * min, result.app.usedMillis)
        assertFalse(result.becameBlocked)
    }

    @Test
    fun rollOverResetsCountersKeepsLimits() {
        val apps = listOf(app(limitMinutes = 30, usedMillis = 20 * min, mask = 7, blocked = true))
        val rolled = UsageLogic.rollOver(apps)
        assertEquals(0L, rolled[0].usedMillis)
        assertFalse(rolled[0].blocked)
        assertEquals(0, rolled[0].thresholdsFired)
        assertEquals(30, rolled[0].limitMinutes)
    }
}
