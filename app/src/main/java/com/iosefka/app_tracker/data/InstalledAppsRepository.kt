package com.iosefka.app_tracker.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import com.iosefka.app_tracker.domain.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/**
 * Lists user-facing (launchable) apps, excluding pure system apps and AppTracker itself.
 * Updated system apps (e.g. a preinstalled browser the user has updated) are kept, since
 * those are apps people actually use and want to limit.
 */
class InstalledAppsRepository(private val context: Context) {

    private val iconCache = ConcurrentHashMap<String, ImageBitmap>()
    @Volatile private var cached: List<InstalledApp>? = null

    suspend fun loadInstalledApps(forceReload: Boolean = false): List<InstalledApp> {
        cached?.let { if (!forceReload) return it }
        return withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val self = context.packageName
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved = pm.queryIntentActivities(intent, 0)
            val seen = HashSet<String>()
            val apps = ArrayList<InstalledApp>(resolved.size)
            for (ri in resolved) {
                val ai = ri.activityInfo?.applicationInfo ?: continue
                val pkg = ai.packageName
                if (pkg == self || !seen.add(pkg)) continue
                if (isPureSystemApp(ai)) continue
                val label = ai.loadLabel(pm).toString().ifBlank { pkg }
                val icon = loadIcon(pkg, ai)
                apps.add(InstalledApp(pkg, label, icon))
            }
            apps.sortWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
            apps.also { cached = it }
        }
    }

    /** Whether a package is currently installed (used to prune uninstalled tracked apps). */
    fun isInstalled(packageName: String): Boolean =
        try {
            context.packageManager.getApplicationInfo(packageName, 0)
            true
        } catch (_: Exception) {
            false
        }

    /** Icon for a specific package (cached), used by the dashboard and block screen. */
    suspend fun iconFor(packageName: String): ImageBitmap? {
        iconCache[packageName]?.let { return it }
        return withContext(Dispatchers.IO) {
            try {
                val ai = context.packageManager.getApplicationInfo(packageName, 0)
                loadIcon(packageName, ai)
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun loadIcon(pkg: String, ai: ApplicationInfo): ImageBitmap? {
        iconCache[pkg]?.let { return it }
        return try {
            val bmp = ai.loadIcon(context.packageManager).toBitmap().asImageBitmap()
            iconCache[pkg] = bmp
            bmp
        } catch (_: Exception) {
            null
        }
    }

    private fun isPureSystemApp(ai: ApplicationInfo): Boolean {
        val isSystem = ai.flags and ApplicationInfo.FLAG_SYSTEM != 0
        val isUpdatedSystem = ai.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP != 0
        return isSystem && !isUpdatedSystem
    }
}
