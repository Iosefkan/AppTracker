package com.iosefka.app_tracker.notify

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.iosefka.app_tracker.MainActivity
import com.iosefka.app_tracker.R
import com.iosefka.app_tracker.domain.TrackedAppState
import com.iosefka.app_tracker.util.TimeFormat

/** Builds and posts all notifications: the ongoing tracking notification and the limit alerts. */
class Notifications(context: Context) {

    private val appContext = context.applicationContext
    private val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun ensureChannels() {
        val tracking = NotificationChannel(
            CHANNEL_TRACKING,
            appContext.getString(R.string.notif_channel_tracking_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = appContext.getString(R.string.notif_channel_tracking_desc)
            setShowBadge(false)
        }
        val alerts = NotificationChannel(
            CHANNEL_ALERTS,
            appContext.getString(R.string.notif_channel_alerts_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = appContext.getString(R.string.notif_channel_alerts_desc)
        }
        manager.createNotificationChannel(tracking)
        manager.createNotificationChannel(alerts)
    }

    fun buildTrackingNotification(contentText: String): Notification =
        NotificationCompat.Builder(appContext, CHANNEL_TRACKING)
            .setSmallIcon(R.drawable.ic_stat_timer)
            .setContentTitle(appContext.getString(R.string.notif_tracking_active))
            .setContentText(contentText)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openAppIntent())
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

    fun updateTrackingNotification(contentText: String) {
        notify(FGS_ID, buildTrackingNotification(contentText))
    }

    fun postWarning(app: TrackedAppState) {
        val remaining = TimeFormat.formatDuration(appContext, app.remainingMillis, ceilMinutes = true)
        val notification = NotificationCompat.Builder(appContext, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_timer)
            .setContentTitle(appContext.getString(R.string.notif_warning_title, app.label))
            .setContentText(appContext.getString(R.string.notif_warning_text, remaining))
            .setAutoCancel(true)
            .setContentIntent(openAppIntent())
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        notify(warningId(app.packageName), notification)
    }

    fun postLimitReached(app: TrackedAppState) {
        val notification = NotificationCompat.Builder(appContext, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_timer)
            .setContentTitle(appContext.getString(R.string.notif_limit_title))
            .setContentText(appContext.getString(R.string.notif_limit_text, app.label))
            .setAutoCancel(true)
            .setContentIntent(openAppIntent())
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        notify(limitId(app.packageName), notification)
    }

    fun cancelAllAlerts() {
        // The ongoing FGS notification is removed when the service stops; alerts are cleared here.
        manager.cancelAll()
    }

    /** Clears the warning + limit alerts for a single app (used when it is deactivated). */
    fun cancelForApp(pkg: String) {
        manager.cancel(warningId(pkg))
        manager.cancel(limitId(pkg))
    }

    private fun notify(id: Int, notification: Notification) {
        // POST_NOTIFICATIONS is enforced by the OS; if denied, this is a no-op.
        if (NotificationManagerCompat.from(appContext).areNotificationsEnabled()) {
            try {
                manager.notify(id, notification)
            } catch (_: SecurityException) {
                // Permission revoked mid-flight; ignore.
            }
        }
    }

    private fun openAppIntent(): PendingIntent {
        val intent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            appContext,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    private fun warningId(pkg: String): Int = 100_000 + (pkg.hashCode() and 0x7FFF)
    private fun limitId(pkg: String): Int = 200_000 + (pkg.hashCode() and 0x7FFF)

    companion object {
        const val CHANNEL_TRACKING = "tracking"
        const val CHANNEL_ALERTS = "alerts"
        const val FGS_ID = 1
    }
}
