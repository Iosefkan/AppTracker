package com.iosefka.app_tracker.ui.addapps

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

/** Picks installed apps to add to the tracking list, excluding apps already tracked. */
class AddAppsViewModel(private val container: AppContainer) : ViewModel() {

    data class UiState(
        val loading: Boolean = true,
        val apps: List<InstalledApp> = emptyList(),
        val query: String = "",
        val selected: Set<String> = emptySet(),
    ) {
        val filtered: List<InstalledApp>
            get() = if (query.isBlank()) apps
            else apps.filter { it.label.contains(query.trim(), ignoreCase = true) }

        val canAdd: Boolean get() = selected.isNotEmpty()
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val tracked = container.trackingEngine.state.value.apps.mapTo(HashSet()) { it.packageName }
            val apps = container.installedApps.loadInstalledApps().filter { it.packageName !in tracked }
            _state.update { it.copy(loading = false, apps = apps) }
        }
    }

    fun setQuery(query: String) = _state.update { it.copy(query = query) }

    fun toggle(pkg: String) = _state.update { s ->
        s.copy(selected = if (pkg in s.selected) s.selected - pkg else s.selected + pkg)
    }

    fun addSelected(context: Context, onDone: () -> Unit) {
        val s = _state.value
        if (!s.canAdd) return
        val toAdd = s.apps
            .filter { it.packageName in s.selected }
            .map {
                TrackedAppState(
                    packageName = it.packageName,
                    label = it.label,
                    limitMinutes = DEFAULT_LIMIT_MINUTES,
                    weekdayLimitMinutes = DEFAULT_LIMIT_MINUTES,
                    weekendLimitMinutes = DEFAULT_LIMIT_MINUTES,
                )
            }
        viewModelScope.launch {
            TrackingController.addApps(context.applicationContext, toAdd)
            onDone()
        }
    }

    companion object {
        const val DEFAULT_LIMIT_MINUTES = 60
    }
}
