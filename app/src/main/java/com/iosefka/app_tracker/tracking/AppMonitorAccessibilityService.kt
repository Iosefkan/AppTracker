package com.iosefka.app_tracker.tracking

import android.accessibilityservice.AccessibilityService
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import com.iosefka.app_tracker.appContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Detects the foreground app in real time and enforces blocks. This is the only component
 * that can eject the user (GLOBAL_ACTION_HOME) and cover a blocked app with the block screen.
 *
 * Accrual accuracy comes primarily from the usage-stats resolver in [TrackingEngine]; the
 * signal here is a low-latency fallback and the enforcement trigger. Noise windows (the
 * notification shade, the keyboard) are filtered so they don't look like a foreground change.
 */
class AppMonitorAccessibilityService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var blockController: BlockController
    private val noisePackages = mutableSetOf("com.android.systemui")

    private val engine get() = appContainer.trackingEngine

    override fun onServiceConnected() {
        super.onServiceConnected()
        instanceRunning = true
        blockController = BlockController(this)
        currentImePackage()?.let { noisePackages.add(it) }
        // Keep the accrual ticker alive whenever this service is bound, even if the FGS was killed.
        engine.ensureStarted()

        // Enforce as soon as an app crosses its limit: it is, by definition, the app in use now.
        scope.launch {
            engine.events.collectLatest { event ->
                if (event is TrackingEvent.LimitReached) enforce(event.app.packageName)
            }
        }
        // Drop the block screen once the app is no longer blocked (e.g. after the daily reset).
        scope.launch {
            engine.state.collectLatest {
                val shownPkg = blockController.shownForPackage
                if (shownPkg != null && !engine.isTrackedBlocked(shownPkg)) {
                    blockController.hide()
                }
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val pkg = event.packageName?.toString()?.takeIf { it.isNotBlank() } ?: return
        // Ignore our own windows and transient non-app windows (shade, keyboard, popups).
        if (pkg == packageName || pkg in noisePackages) return

        currentForeground = pkg
        engine.onForegroundChanged(pkg)

        if (engine.isTrackedBlocked(pkg)) {
            enforce(pkg)
        }
    }

    private fun enforce(pkg: String) {
        val label = engine.state.value.app(pkg)?.label ?: pkg
        performGlobalAction(GLOBAL_ACTION_HOME)
        blockController.show(label, pkg) {
            performGlobalAction(GLOBAL_ACTION_HOME)
            blockController.hide()
        }
    }

    private fun currentImePackage(): String? =
        try {
            Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
                ?.substringBefore('/')
                ?.takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }

    override fun onInterrupt() {}

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        instanceRunning = false
        if (::blockController.isInitialized) blockController.hide()
        scope.cancel()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        instanceRunning = false
        super.onDestroy()
    }

    companion object {
        @Volatile private var currentForeground: String? = null

        /** Whether the accessibility service is currently connected (used to warn if enforcement is off). */
        @Volatile var instanceRunning: Boolean = false
            private set
    }
}
