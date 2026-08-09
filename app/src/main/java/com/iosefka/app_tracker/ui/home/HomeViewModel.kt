package com.iosefka.app_tracker.ui.home

import android.content.Context
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iosefka.app_tracker.di.AppContainer
import com.iosefka.app_tracker.domain.TrackingState
import com.iosefka.app_tracker.tracking.ChallengeGenerator
import com.iosefka.app_tracker.tracking.TrackingController
import com.iosefka.app_tracker.util.TimeFormat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(private val container: AppContainer) : ViewModel() {

    val state: StateFlow<TrackingState> = container.trackingEngine.state

    val resetTimeText: StateFlow<String> =
        combine(container.settingsStore.resetHour, container.settingsStore.resetMinute) { h, m ->
            TimeFormat.formatClock(h, m)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, "00:00")

    private val _accessibilityOn = MutableStateFlow(true)
    val accessibilityOn: StateFlow<Boolean> = _accessibilityOn.asStateFlow()

    private val _challenge = MutableStateFlow(ChallengeUi())
    val challenge: StateFlow<ChallengeUi> = _challenge.asStateFlow()

    /** Per-app deactivation code prompt. */
    data class ChallengeUi(
        val visible: Boolean = false,
        val packageName: String = "",
        val label: String = "",
        val phrase: String = "",
        val input: String = "",
        val error: Boolean = false,
    )

    fun refreshWarnings() {
        _accessibilityOn.value = container.permissions.isAccessibilityEnabled()
    }

    suspend fun icon(pkg: String): ImageBitmap? = container.installedApps.iconFor(pkg)

    fun activate(context: Context, pkg: String) {
        viewModelScope.launch { TrackingController.activate(context.applicationContext, pkg) }
    }

    fun remove(context: Context, pkg: String) {
        viewModelScope.launch { TrackingController.removeApp(context.applicationContext, pkg) }
    }

    fun setLimits(context: Context, pkg: String, weekdayMinutes: Int, weekendMinutes: Int) {
        viewModelScope.launch {
            TrackingController.setLimits(context.applicationContext, pkg, weekdayMinutes, weekendMinutes)
        }
    }

    // --- Deactivation challenge ---

    fun openChallenge(pkg: String, label: String) {
        _challenge.value = ChallengeUi(
            visible = true,
            packageName = pkg,
            label = label,
            phrase = ChallengeGenerator.generate(),
        )
    }

    fun regenerate() {
        _challenge.value = _challenge.value.copy(phrase = ChallengeGenerator.generate(), input = "", error = false)
    }

    fun onInput(text: String) {
        _challenge.value = _challenge.value.copy(input = text, error = false)
    }

    fun dismissChallenge() {
        _challenge.value = ChallengeUi()
    }

    fun confirmDeactivate(context: Context) {
        val c = _challenge.value
        if (!ChallengeGenerator.matches(c.phrase, c.input)) {
            _challenge.value = c.copy(error = true)
            return
        }
        val pkg = c.packageName
        viewModelScope.launch {
            TrackingController.deactivate(context.applicationContext, pkg)
            dismissChallenge()
        }
    }
}
