package com.iosefka.app_tracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.iosefka.app_tracker.AppTrackerApp
import com.iosefka.app_tracker.di.AppContainer

/** Builds a ViewModel factory that injects the manual [AppContainer]. */
inline fun <reified VM : ViewModel> containerViewModelFactory(
    crossinline create: (AppContainer) -> VM,
) = viewModelFactory {
    initializer { create(container()) }
}

fun CreationExtras.container(): AppContainer =
    (this[APPLICATION_KEY] as AppTrackerApp).container
