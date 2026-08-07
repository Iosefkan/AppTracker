package com.iosefka.app_tracker.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iosefka.app_tracker.data.SettingsStore
import com.iosefka.app_tracker.di.AppContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(container: AppContainer) : ViewModel() {

    private val settings: SettingsStore = container.settingsStore

    val resetHour: StateFlow<Int> =
        settings.resetHour.stateIn(viewModelScope, SharingStarted.Eagerly, SettingsStore.DEFAULT_RESET_HOUR)
    val resetMinute: StateFlow<Int> =
        settings.resetMinute.stateIn(viewModelScope, SharingStarted.Eagerly, SettingsStore.DEFAULT_RESET_MINUTE)

    fun setResetTime(hour: Int, minute: Int) {
        viewModelScope.launch { settings.setResetTime(hour, minute) }
    }
}
