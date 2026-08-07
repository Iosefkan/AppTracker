package com.iosefka.app_tracker.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iosefka.app_tracker.data.Permissions
import com.iosefka.app_tracker.data.PermissionStatuses
import com.iosefka.app_tracker.data.SettingsStore
import com.iosefka.app_tracker.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OnboardingViewModel(container: AppContainer) : ViewModel() {

    val permissions: Permissions = container.permissions
    private val settings: SettingsStore = container.settingsStore

    private val _statuses = MutableStateFlow(permissions.snapshot())
    val statuses: StateFlow<PermissionStatuses> = _statuses.asStateFlow()

    fun refresh() {
        _statuses.value = permissions.snapshot()
    }

    fun markOnboardingComplete() {
        viewModelScope.launch { settings.setOnboardingComplete(true) }
    }
}
