package com.iosefka.app_tracker.ui.setup

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iosefka.app_tracker.di.AppContainer
import com.iosefka.app_tracker.domain.InstalledApp
import com.iosefka.app_tracker.domain.TrackedAppState
import com.iosefka.app_tracker.tracking.TrackingController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Shared state for the two setup screens (choose apps, then set limits). Scoped to the setup nav graph. */
class SetupViewModel(private val container: AppContainer) : ViewModel() {

    data class UiState(
        val loading: Boolean = true,
        val apps: List<InstalledApp> = emptyList(),
        val query: String = "",
        val selected: Set<String> = emptySet(),
        val limitsMinutes: Map<String, Int> = emptyMap(),
    ) {
        val filtered: List<InstalledApp>
            get() = if (query.isBlank()) apps
            else apps.filter { it.label.contains(query.trim(), ignoreCase = true) }

        val selectedApps: List<InstalledApp>
            get() = apps.filter { it.packageName in selected }

        val canContinue: Boolean get() = selected.isNotEmpty()

        val canStart: Boolean
            get() = selected.isNotEmpty() && selected.all { (limitsMinutes[it] ?: 0) >= 1 }
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val apps = container.installedApps.loadInstalledApps()
            _state.update { it.copy(loading = false, apps = apps) }
        }
    }

    fun setQuery(query: String) = _state.update { it.copy(query = query) }

    fun toggle(pkg: String) = _state.update { s ->
        if (pkg in s.selected) {
            s.copy(selected = s.selected - pkg)
        } else {
            val limits = if (s.limitsMinutes.containsKey(pkg)) s.limitsMinutes
            else s.limitsMinutes + (pkg to DEFAULT_LIMIT_MINUTES)
            s.copy(selected = s.selected + pkg, limitsMinutes = limits)
        }
    }

    fun setLimit(pkg: String, minutes: Int) = _state.update {
        it.copy(limitsMinutes = it.limitsMinutes + (pkg to minutes.coerceIn(1, MAX_LIMIT_MINUTES)))
    }

    fun startTracking(context: Context, onDone: () -> Unit) {
        val s = _state.value
        if (!s.canStart) return
        val selected = s.selectedApps.map { app ->
            TrackedAppState(
                packageName = app.packageName,
                label = app.label,
                limitMinutes = s.limitsMinutes[app.packageName] ?: DEFAULT_LIMIT_MINUTES,
            )
        }
        viewModelScope.launch {
            TrackingController.start(context.applicationContext, selected)
            onDone()
        }
    }

    companion object {
        const val DEFAULT_LIMIT_MINUTES = 60
        const val MAX_LIMIT_MINUTES = 24 * 60
    }
}
