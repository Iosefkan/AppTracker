package com.iosefka.app_tracker.tracking

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.iosefka.app_tracker.appContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Resumes the foreground tracking service after a reboot if tracking was active. */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_LOCKED_BOOT_COMPLETED
        ) return

        val pending = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val anyActive = appContext.appContainer.trackingStore.get().anyActive
                if (anyActive) {
                    // Starting a foreground service from BOOT_COMPLETED is an allowed exemption.
                    TrackingForegroundService.start(appContext)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
