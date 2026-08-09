package com.iosefka.app_tracker.di

import android.content.Context
import com.iosefka.app_tracker.data.ForegroundAppResolver
import com.iosefka.app_tracker.data.HistoryStore
import com.iosefka.app_tracker.data.InstalledAppsRepository
import com.iosefka.app_tracker.data.Permissions
import com.iosefka.app_tracker.data.SettingsStore
import com.iosefka.app_tracker.data.TrackingStore
import com.iosefka.app_tracker.data.UsageStatsReader
import com.iosefka.app_tracker.notify.Notifications
import com.iosefka.app_tracker.tracking.TrackingEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Manual dependency container (no Hilt). Constructed once in [com.iosefka.app_tracker.AppTrackerApp]
 * and reachable from anywhere via [com.iosefka.app_tracker.appContainer].
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    /** Application-lifetime scope for the tracking engine. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val settingsStore = SettingsStore(appContext)
    val trackingStore = TrackingStore(appContext)
    val installedApps = InstalledAppsRepository(appContext)
    val notifications = Notifications(appContext)
    val permissions = Permissions(appContext)
    val historyStore = HistoryStore(appContext)
    private val usageStatsReader = UsageStatsReader(appContext)
    private val foregroundResolver = ForegroundAppResolver(appContext)

    val trackingEngine = TrackingEngine(
        context = appContext,
        trackingStore = trackingStore,
        settingsStore = settingsStore,
        scope = appScope,
        usageSeeder = { packages, since, end ->
            usageStatsReader.foregroundMillisSince(since, end, packages)
        },
        foregroundProvider = { foregroundResolver.current() },
        historyRecorder = { date, apps -> historyStore.recordDay(date, apps) },
        installedChecker = { pkg -> installedApps.isInstalled(pkg) },
    )
}
