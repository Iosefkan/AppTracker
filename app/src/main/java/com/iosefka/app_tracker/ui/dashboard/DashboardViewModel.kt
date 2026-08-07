package com.iosefka.app_tracker.ui.dashboard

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

class DashboardViewModel(private val container: AppContainer) : ViewModel() {

    val state: StateFlow<TrackingState> = container.trackingEngine.state

    val resetTimeText: StateFlow<String> =
        combine(container.settingsStore.resetHour, container.settingsStore.resetMinute) { h, m ->
            TimeFormat.formatClock(h, m)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, "00:00")

    private val _accessibilityOn = MutableStateFlow(true)
    val accessibilityOn: StateFlow<Boolean> = _accessibilityOn.asStateFlow()

    private val _challenge = MutableStateFlow(ChallengeUi())
    val challenge: StateFlow<ChallengeUi> = _challenge.asStateFlow()

    data class ChallengeUi(
        val visible: Boolean = false,
        val phrase: String = "",
        val input: String = "",
        val error: Boolean = false,
    )

    fun refreshWarnings() {
        _accessibilityOn.value = container.permissions.isAccessibilityEnabled()
    }

    suspend fun icon(pkg: String): ImageBitmap? = container.installedApps.iconFor(pkg)

    fun openChallenge() {
        _challenge.value = ChallengeUi(visible = true, phrase = ChallengeGenerator.generate())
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

    fun confirmStop(context: Context, onStopped: () -> Unit) {
        val c = _challenge.value
        if (!ChallengeGenerator.matches(c.phrase, c.input)) {
            _challenge.value = c.copy(error = true)
            return
        }
        viewModelScope.launch {
            TrackingController.stop(context.applicationContext)
            dismissChallenge()
            onStopped()
        }
    }
}
