package com.iosefka.app_tracker.tracking

import android.accessibilityservice.AccessibilityService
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
 */
class AppMonitorAccessibilityService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var blockController: BlockController

    private val engine get() = appContainer.trackingEngine

    override fun onServiceConnected() {
        super.onServiceConnected()
        instanceRunning = true
        blockController = BlockController(this)
        // Keep the accrual ticker alive whenever this service is bound, even if the FGS was killed.
        engine.ensureStarted()

        // Enforce immediately when an app crosses its limit while in the foreground.
        scope.launch {
            engine.events.collectLatest { event ->
                if (event is TrackingEvent.LimitReached) {
                    if (currentForeground == event.app.packageName) enforce(event.app.packageName)
                }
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
        if (event == null) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOWS_CHANGED
        ) return

        val pkg = event.packageName?.toString()?.takeIf { it.isNotBlank() } ?: return
        if (pkg == packageName) return // ignore our own windows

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
