package com.iosefka.app_tracker

import com.iosefka.app_tracker.domain.TrackedAppState
import com.iosefka.app_tracker.domain.TrackingState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackingStateTest {

    private fun app(pkg: String, active: Boolean = false) =
        TrackedAppState(packageName = pkg, label = pkg, limitMinutes = 60, active = active)

    @Test
    fun anyActiveFalseWhenNoneActive() {
        val state = TrackingState(apps = listOf(app("a"), app("b")))
        assertFalse(state.anyActive)
    }

    @Test
    fun anyActiveTrueWhenAtLeastOneActive() {
        val state = TrackingState(apps = listOf(app("a"), app("b", active = true)))
        assertTrue(state.anyActive)
    }

    @Test
    fun addedAppsDefaultInactive() {
        assertFalse(app("a").active)
    }

    @Test
    fun appLookupMisses() {
        val state = TrackingState(apps = listOf(app("a")))
        assertNull(state.app("missing"))
    }
}
