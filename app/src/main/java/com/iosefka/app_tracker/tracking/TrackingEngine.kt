package com.iosefka.app_tracker.tracking

import android.content.Context
import android.os.PowerManager
import android.os.SystemClock
import com.iosefka.app_tracker.data.SettingsStore
import com.iosefka.app_tracker.data.TrackingStore
import com.iosefka.app_tracker.domain.TrackedAppState
import com.iosefka.app_tracker.domain.TrackingState
import com.iosefka.app_tracker.domain.UsageLogic
import com.iosefka.app_tracker.util.DayKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface TrackingEvent {
    data class Warning(val app: TrackedAppState, val thresholdMinutes: Int) : TrackingEvent
    data class LimitReached(val app: TrackedAppState) : TrackingEvent
}

/**
 * The heart of tracking: keeps the authoritative in-memory [TrackingState], accrues
 * foreground time each second, emits warning/limit events, rolls the day over, and
 * persists (throttled) to [TrackingStore]. Foreground detection and block enforcement
 * live in the accessibility service; this class only owns state and accounting.
 */
class TrackingEngine(
    context: Context,
    private val trackingStore: TrackingStore,
    settingsStore: SettingsStore,
    private val scope: CoroutineScope,
    /** Optional: real foreground time (pkg, sinceEpoch, endEpoch) -> millis, from usage stats. */
    private val usageSeeder: ((Set<String>, Long, Long) -> Map<String, Long>)? = null,
    /** Optional: authoritative current foreground package (from usage stats). Preferred over accessibility. */
    private val foregroundProvider: (() -> String?)? = null,
) {
    private val appContext = context.applicationContext
    private val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as PowerManager

    private val _state = MutableStateFlow(TrackingState())
    val state: StateFlow<TrackingState> = _state.asStateFlow()

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    private val _events = MutableSharedFlow<TrackingEvent>(extraBufferCapacity = 32)
    val events: SharedFlow<TrackingEvent> = _events.asSharedFlow()

    @Volatile private var foregroundPkg: String? = null
    @Volatile private var resetHour = SettingsStore.DEFAULT_RESET_HOUR
    @Volatile private var resetMinute = SettingsStore.DEFAULT_RESET_MINUTE

    private var tickerJob: Job? = null
    private val mutex = Mutex()
    private var lastTickMark = SystemClock.elapsedRealtime()
    private var lastPersist = 0L

    init {
        scope.launch {
            _state.value = trackingStore.get()
            rolloverIfNeeded()
            seedFromUsageStats()
            _loaded.value = true
            startTicker()
        }
        scope.launch { settingsStore.resetHour.collect { resetHour = it } }
        scope.launch { settingsStore.resetMinute.collect { resetMinute = it } }
    }

    fun onForegroundChanged(pkg: String?) {
        foregroundPkg = pkg
    }

    fun isTrackedBlocked(pkg: String?): Boolean {
        if (pkg == null) return false
        val app = _state.value.app(pkg) ?: return false
        return app.active && app.blocked
    }

    /** Ensures the accrual ticker is running (called by the foreground and accessibility services). */
    fun ensureStarted() {
        startTicker()
    }

    /** Adds apps to the tracking list (inactive, counters cleared). Existing apps are kept. */
    suspend fun addApps(newApps: List<TrackedAppState>) = mutex.withLock {
        if (newApps.isEmpty()) return@withLock
        val existing = _state.value.apps
        val existingPkgs = existing.mapTo(HashSet()) { it.packageName }
        val toAdd = newApps
            .filter { it.packageName !in existingPkgs }
            .map { it.copy(active = false, usedMillis = 0L, blocked = false, thresholdsFired = 0) }
        if (toAdd.isEmpty()) return@withLock
        val date = _state.value.date.ifEmpty { DayKey.current(resetHour, resetMinute) }
        _state.value = _state.value.copy(date = date, apps = existing + toAdd)
        persist(force = true)
    }

    suspend fun removeApp(pkg: String) = mutex.withLock {
        _state.value = _state.value.copy(apps = _state.value.apps.filterNot { it.packageName == pkg })
        persist(force = true)
    }

    /** Changes an app's daily limit — only allowed while the app is inactive. */
    suspend fun setLimit(pkg: String, minutes: Int) = mutex.withLock {
        _state.value = _state.value.copy(
            apps = _state.value.apps.map {
                if (it.packageName == pkg && !it.active) it.copy(limitMinutes = minutes.coerceAtLeast(1)) else it
            },
        )
        persist(force = true)
    }

    suspend fun activateApp(pkg: String) = mutex.withLock {
        _state.value = _state.value.copy(
            apps = _state.value.apps.map {
                if (it.packageName == pkg) it.copy(active = true, blocked = it.usedMillis >= it.limitMillis) else it
            },
        )
        lastTickMark = SystemClock.elapsedRealtime()
        persist(force = true)
        startTicker()
    }

    suspend fun deactivateApp(pkg: String) = mutex.withLock {
        _state.value = _state.value.copy(
            apps = _state.value.apps.map { if (it.packageName == pkg) it.copy(active = false) else it },
        )
        persist(force = true)
    }

    private fun startTicker() {
        if (tickerJob?.isActive == true) return
        lastTickMark = SystemClock.elapsedRealtime()
        tickerJob = scope.launch {
            while (isActive) {
                delay(TICK_MS)
                tick()
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    private suspend fun tick() = mutex.withLock {
        val now = SystemClock.elapsedRealtime()
        val elapsed = now - lastTickMark
        lastTickMark = now

        rolloverIfNeeded()

        // Only count time when the screen is on and an active, unblocked tracked app is in front.
        if (!powerManager.isInteractive) {
            maybePersist(now)
            return@withLock
        }
        // Prefer the authoritative usage-stats foreground; fall back to the accessibility signal.
        val pkg = foregroundProvider?.invoke() ?: foregroundPkg
        if (pkg != null) foregroundPkg = pkg
        if (pkg == null) {
            maybePersist(now)
            return@withLock
        }
        val app = _state.value.app(pkg)
        if (app == null || !app.active || app.blocked) {
            maybePersist(now)
            return@withLock
        }

        val result = UsageLogic.applyElapsed(app, elapsed)
        replaceApp(result.app)
        result.firedThresholdMinutes.forEach { minutes ->
            _events.emit(TrackingEvent.Warning(result.app, minutes))
        }
        if (result.becameBlocked) {
            _events.emit(TrackingEvent.LimitReached(result.app))
            persist(force = true)
        } else {
            maybePersist(now)
        }
    }

    private fun replaceApp(updated: TrackedAppState) {
        _state.value = _state.value.copy(
            apps = _state.value.apps.map { if (it.packageName == updated.packageName) updated else it },
        )
    }

    /** One-time reconciliation: raise counters to real measured usage for the current day. */
    private fun seedFromUsageStats() {
        val seeder = usageSeeder ?: return
        val s = _state.value
        val activeApps = s.apps.filter { it.active }
        if (activeApps.isEmpty()) return
        val since = DayKey.dayStartEpochMillis(s.date, resetHour, resetMinute)
        if (since <= 0L) return
        val measured = seeder(activeApps.map { it.packageName }.toSet(), since, System.currentTimeMillis())
        if (measured.isEmpty()) return
        _state.value = s.copy(
            apps = s.apps.map { app ->
                val m = measured[app.packageName] ?: 0L
                if (m <= app.usedMillis) app
                else app.copy(usedMillis = m, blocked = app.blocked || m >= app.limitMillis)
            },
        )
    }

    private suspend fun rolloverIfNeeded() {
        val key = DayKey.current(resetHour, resetMinute)
        val current = _state.value
        if (current.date == key) return
        _state.value = current.copy(date = key, apps = UsageLogic.rollOver(current.apps))
        persist(force = true)
    }

    private suspend fun maybePersist(now: Long) {
        if (now - lastPersist >= PERSIST_INTERVAL_MS) persist(force = true)
    }

    private suspend fun persist(force: Boolean) {
        if (!force && SystemClock.elapsedRealtime() - lastPersist < PERSIST_INTERVAL_MS) return
        val snapshot = _state.value
        trackingStore.update { snapshot }
        lastPersist = SystemClock.elapsedRealtime()
    }

    /** Forces a rollover check + reset (used by the daily reset worker). */
    suspend fun forceRolloverCheck() = mutex.withLock { rolloverIfNeeded() }

    private companion object {
        const val TICK_MS = 1_000L
        const val PERSIST_INTERVAL_MS = 10_000L
    }
}
