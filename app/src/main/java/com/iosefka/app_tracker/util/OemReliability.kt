package com.iosefka.app_tracker.util

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build

/**
 * Best-effort deep-links to OEM "autostart / protected apps" screens. Aggressive vendors
 * (Xiaomi, Huawei, Oppo, Vivo…) kill background services unless the app is whitelisted there.
 * Returns null when the device/vendor screen is unknown or unavailable.
 */
object OemReliability {

    fun autostartIntent(context: Context): Intent? {
        val candidates = when (Build.MANUFACTURER.lowercase()) {
            "xiaomi", "redmi", "poco" -> listOf(
                component("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"),
            )
            "huawei", "honor" -> listOf(
                component("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"),
                component("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity"),
            )
            "oppo", "realme" -> listOf(
                component("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"),
                component("com.oppo.safe", "com.oppo.safe.permission.startup.StartupAppListActivity"),
            )
            "vivo", "iqoo" -> listOf(
                component("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"),
                component("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity"),
            )
            "oneplus" -> listOf(
                component("com.oneplus.security", "com.oneplus.security.chainlaunch.view.ChainLaunchAppListActivity"),
            )
            else -> emptyList()
        }
        val pm = context.packageManager
        return candidates.firstOrNull { it.resolveActivity(pm) != null }
    }

    fun hasAutostartScreen(context: Context): Boolean = autostartIntent(context) != null

    private fun component(pkg: String, cls: String): Intent =
        Intent().setComponent(ComponentName(pkg, cls)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
