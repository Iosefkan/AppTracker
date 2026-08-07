package com.iosefka.app_tracker.data

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Process
import android.provider.Settings
import android.text.TextUtils
import androidx.core.app.NotificationManagerCompat
import com.iosefka.app_tracker.tracking.AppMonitorAccessibilityService

data class PermissionStatuses(
    val usageAccess: Boolean,
    val accessibility: Boolean,
    val overlay: Boolean,
    val notifications: Boolean,
    val batteryIgnored: Boolean,
) {
    /** These must all be granted before tracking can start, be measured accurately, and enforced. */
    val requiredGranted: Boolean get() = usageAccess && accessibility && overlay && notifications
}

/** Reads special-access permission states and provides intents to the right Settings screens. */
class Permissions(context: Context) {

    private val appContext = context.applicationContext

    fun snapshot(): PermissionStatuses = PermissionStatuses(
        usageAccess = isUsageAccessGranted(),
        accessibility = isAccessibilityEnabled(),
        overlay = Settings.canDrawOverlays(appContext),
        notifications = NotificationManagerCompat.from(appContext).areNotificationsEnabled(),
        batteryIgnored = isBatteryOptimizationIgnored(),
    )

    fun isUsageAccessGranted(): Boolean {
        return try {
            val appOps = appContext.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
            val mode = appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                appContext.packageName,
            )
            mode == AppOpsManager.MODE_ALLOWED
        } catch (_: Exception) {
            false
        }
    }

    fun isAccessibilityEnabled(): Boolean {
        if (AppMonitorAccessibilityService.instanceRunning) return true
        val expected = "${appContext.packageName}/${AppMonitorAccessibilityService::class.java.name}"
        val enabled = Settings.Secure.getString(
            appContext.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ) ?: return false
        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabled)
        while (splitter.hasNext()) {
            if (splitter.next().equals(expected, ignoreCase = true)) return true
        }
        return false
    }

    fun isBatteryOptimizationIgnored(): Boolean {
        val pm = appContext.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
        return pm.isIgnoringBatteryOptimizations(appContext.packageName)
    }

    fun usageAccessIntent(): Intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)

    fun accessibilityIntent(): Intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)

    fun overlayIntent(): Intent = Intent(
        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
        Uri.parse("package:${appContext.packageName}"),
    )

    fun notificationSettingsIntent(): Intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, appContext.packageName)

    @Suppress("BatteryLife")
    fun batteryIntent(): Intent = Intent(
        Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
        Uri.parse("package:${appContext.packageName}"),
    )
}
