package com.iosefka.app_tracker

import android.app.Application
import android.content.Context
import com.iosefka.app_tracker.di.AppContainer
import com.iosefka.app_tracker.tracking.DailyResetWorker
import com.iosefka.app_tracker.util.LocaleManager

class AppTrackerApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleManager.wrap(base))
    }

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.notifications.ensureChannels()
        DailyResetWorker.schedule(this)
    }
}

/** Convenience accessor for the manual DI container from any [Context]. */
val Context.appContainer: AppContainer
    get() = (applicationContext as AppTrackerApp).container
