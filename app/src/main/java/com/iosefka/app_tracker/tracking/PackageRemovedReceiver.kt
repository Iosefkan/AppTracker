package com.iosefka.app_tracker.tracking

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.iosefka.app_tracker.appContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Drops a tracked app from the list as soon as it's uninstalled (backed up by a prune on load). */
class PackageRemovedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_PACKAGE_FULLY_REMOVED && action != Intent.ACTION_PACKAGE_REMOVED) return
        if (intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) return // an update, not a removal
        val pkg = intent.data?.schemeSpecificPart ?: return

        val pending = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val engine = appContext.appContainer.trackingEngine
                engine.loaded.first { it } // avoid racing the initial load
                if (engine.state.value.app(pkg) != null) {
                    TrackingController.removeApp(appContext, pkg)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
