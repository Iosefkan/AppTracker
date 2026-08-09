package com.iosefka.app_tracker.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.iosefka.app_tracker.appContainer
import com.iosefka.app_tracker.ui.addapps.AddAppsScreen
import com.iosefka.app_tracker.ui.addapps.AddAppsViewModel
import com.iosefka.app_tracker.ui.history.HistoryScreen
import com.iosefka.app_tracker.ui.history.HistoryViewModel
import com.iosefka.app_tracker.ui.home.HomeScreen
import com.iosefka.app_tracker.ui.home.HomeViewModel
import com.iosefka.app_tracker.ui.onboarding.OnboardingScreen
import com.iosefka.app_tracker.ui.onboarding.OnboardingViewModel
import com.iosefka.app_tracker.ui.settings.SettingsScreen
import com.iosefka.app_tracker.ui.settings.SettingsViewModel

private object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val ADD = "add"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
}

/**
 * Pops only when there's somewhere to go back to. Without this guard, two quick taps on a
 * screen's back button pop twice — the second popping the start destination and leaving the
 * NavHost with an empty back stack (a black screen until restart).
 */
private fun NavController.popBackStackSafely() {
    if (previousBackStackEntry != null) popBackStack()
}

@Composable
fun AppRoot() {
    val container = LocalContext.current.appContainer
    val loaded by container.trackingEngine.loaded.collectAsStateWithLifecycle()

    if (!loaded) {
        Splash()
        return
    }

    val navController = rememberNavController()
    val startDestination = remember {
        if (container.permissions.snapshot().requiredGranted) Routes.HOME else Routes.ONBOARDING
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.ONBOARDING) {
            val vm: OnboardingViewModel = viewModel(factory = containerViewModelFactory { OnboardingViewModel(it) })
            OnboardingScreen(
                vm = vm,
                onDone = {
                    // Opened from Settings → go back; first-run onboarding → continue to Home.
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    } else {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    }
                },
            )
        }

        composable(Routes.HOME) {
            val vm: HomeViewModel = viewModel(factory = containerViewModelFactory { HomeViewModel(it) })
            HomeScreen(
                vm = vm,
                onAddApps = { navController.navigate(Routes.ADD) },
                onOpenHistory = { navController.navigate(Routes.HISTORY) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }

        composable(Routes.HISTORY) {
            val vm: HistoryViewModel = viewModel(factory = containerViewModelFactory { HistoryViewModel(it) })
            HistoryScreen(vm = vm, onBack = { navController.popBackStackSafely() })
        }

        composable(Routes.ADD) {
            val vm: AddAppsViewModel = viewModel(factory = containerViewModelFactory { AddAppsViewModel(it) })
            AddAppsScreen(
                vm = vm,
                onBack = { navController.popBackStackSafely() },
                onAdded = { navController.popBackStackSafely() },
            )
        }

        composable(Routes.SETTINGS) {
            val vm: SettingsViewModel = viewModel(factory = containerViewModelFactory { SettingsViewModel(it) })
            SettingsScreen(
                vm = vm,
                onBack = { navController.popBackStackSafely() },
                onOpenPermissions = { navController.navigate(Routes.ONBOARDING) },
            )
        }
    }
}

@Composable
private fun Splash() {
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}
