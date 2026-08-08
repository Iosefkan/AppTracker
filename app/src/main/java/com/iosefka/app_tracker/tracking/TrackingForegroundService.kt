package com.iosefka.app_tracker.tracking

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.iosefka.app_tracker.R
import com.iosefka.app_tracker.appContainer
import com.iosefka.app_tracker.domain.TrackingState
import com.iosefka.app_tracker.notify.Notifications
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Keeps the process alive with an ongoing notification, drives the engine ticker, and turns
 * engine events into user-facing alerts. Enforcement itself is handled by the accessibility service.
 */
class TrackingForegroundService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var collectorsStarted = false

    private val engine get() = appContainer.trackingEngine
    private val notifications get() = appContainer.notifications

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        notifications.ensureChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = notifications.buildTrackingNotification(trackingText(engine.state.value))
        if (Build.VERSION.SDK_INT >= 34) {
            ServiceCompat.startForeground(
                this,
                Notifications.FGS_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(Notifications.FGS_ID, notification)
        }

        engine.ensureStarted()
        startCollectors()
        return START_STICKY
    }

    private fun startCollectors() {
        if (collectorsStarted) return
        collectorsStarted = true

        scope.launch {
            engine.events.collectLatest { event ->
                when (event) {
                    is TrackingEvent.Warning -> notifications.postWarning(event.app)
                    is TrackingEvent.LimitReached -> notifications.postLimitReached(event.app)
                }
            }
        }
        scope.launch {
            engine.state.collectLatest { state ->
                if (!state.anyActive) {
                    stopTracking()
                } else {
                    notifications.updateTrackingNotification(trackingText(state))
                }
            }
        }
    }

    private fun stopTracking() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun trackingText(state: TrackingState): String {
        val count = state.apps.count { it.active }
        return resources.getQuantityString(R.plurals.apps_tracked, count, count)
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, TrackingForegroundService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, TrackingForegroundService::class.java))
        }
    }
}
