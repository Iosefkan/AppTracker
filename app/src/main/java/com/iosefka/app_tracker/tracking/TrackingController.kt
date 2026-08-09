package com.iosefka.app_tracker.tracking

import android.content.Context
import com.iosefka.app_tracker.appContainer
import com.iosefka.app_tracker.di.AppContainer
import com.iosefka.app_tracker.domain.TrackedAppState

/** Per-app tracking operations, coordinating the engine, the foreground service, and alerts. */
object TrackingController {

    suspend fun addApps(context: Context, apps: List<TrackedAppState>) {
        context.appContainer.trackingEngine.addApps(apps)
    }

    suspend fun removeApp(context: Context, pkg: String) {
        val container = context.appContainer
        container.trackingEngine.removeApp(pkg)
        stopServiceIfIdle(context, container)
    }

    suspend fun setLimits(context: Context, pkg: String, weekdayMinutes: Int, weekendMinutes: Int) {
        context.appContainer.trackingEngine.setLimits(pkg, weekdayMinutes, weekendMinutes)
    }

    suspend fun activate(context: Context, pkg: String) {
        context.appContainer.trackingEngine.activateApp(pkg)
        TrackingForegroundService.start(context)
    }

    suspend fun deactivate(context: Context, pkg: String) {
        val container = context.appContainer
        container.trackingEngine.deactivateApp(pkg)
        container.notifications.cancelForApp(pkg)
        stopServiceIfIdle(context, container)
    }

    private fun stopServiceIfIdle(context: Context, container: AppContainer) {
        if (!container.trackingEngine.state.value.anyActive) {
            TrackingForegroundService.stop(context)
            container.notifications.cancelAllAlerts()
        }
    }
}
