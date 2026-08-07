package com.iosefka.app_tracker.tracking

import android.content.Context
import com.iosefka.app_tracker.appContainer
import com.iosefka.app_tracker.domain.TrackedAppState

/** Central entry point for starting/stopping tracking (engine + foreground service + alerts). */
object TrackingController {

    suspend fun start(context: Context, selected: List<TrackedAppState>) {
        val container = context.appContainer
        container.trackingEngine.startTracking(selected)
        TrackingForegroundService.start(context)
    }

    suspend fun stop(context: Context) {
        val container = context.appContainer
        container.trackingEngine.stopTracking()
        TrackingForegroundService.stop(context)
        container.notifications.cancelAllAlerts()
    }
}
