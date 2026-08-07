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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import com.iosefka.app_tracker.appContainer
import com.iosefka.app_tracker.ui.dashboard.DashboardScreen
import com.iosefka.app_tracker.ui.dashboard.DashboardViewModel
import com.iosefka.app_tracker.ui.onboarding.OnboardingScreen
import com.iosefka.app_tracker.ui.onboarding.OnboardingViewModel
import com.iosefka.app_tracker.ui.settings.SettingsScreen
import com.iosefka.app_tracker.ui.settings.SettingsViewModel
import com.iosefka.app_tracker.ui.setup.ConfigureScreen
import com.iosefka.app_tracker.ui.setup.SelectScreen
import com.iosefka.app_tracker.ui.setup.SetupViewModel

private object Routes {
    const val ONBOARDING = "onboarding"
    const val SETUP_GRAPH = "setup"
    const val SELECT = "select"
    const val CONFIGURE = "configure"
    const val DASHBOARD = "dashboard"
    const val SETTINGS = "settings"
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
        when {
            container.trackingEngine.state.value.active -> Routes.DASHBOARD
            container.permissions.snapshot().requiredGranted -> Routes.SETUP_GRAPH
            else -> Routes.ONBOARDING
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.ONBOARDING) {
            val vm: OnboardingViewModel = viewModel(factory = containerViewModelFactory { OnboardingViewModel(it) })
            OnboardingScreen(
                vm = vm,
                onDone = {
                    // Reached from Settings while tracking: just go back. Otherwise continue setup.
                    if (container.trackingEngine.state.value.active) {
                        navController.popBackStack()
                    } else {
                        navController.navigate(Routes.SETUP_GRAPH) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    }
                },
            )
        }

        navigation(startDestination = Routes.SELECT, route = Routes.SETUP_GRAPH) {
            composable(Routes.SELECT) { entry ->
                val parent = remember(entry) { navController.getBackStackEntry(Routes.SETUP_GRAPH) }
                val vm: SetupViewModel = viewModel(parent, factory = containerViewModelFactory { SetupViewModel(it) })
                SelectScreen(
                    vm = vm,
                    onContinue = { navController.navigate(Routes.CONFIGURE) },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                )
            }
            composable(Routes.CONFIGURE) { entry ->
                val parent = remember(entry) { navController.getBackStackEntry(Routes.SETUP_GRAPH) }
                val vm: SetupViewModel = viewModel(parent, factory = containerViewModelFactory { SetupViewModel(it) })
                ConfigureScreen(
                    vm = vm,
                    onBack = { navController.popBackStack() },
                    onStarted = {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.SETUP_GRAPH) { inclusive = true }
                        }
                    },
                )
            }
        }

        composable(Routes.DASHBOARD) {
            val vm: DashboardViewModel = viewModel(factory = containerViewModelFactory { DashboardViewModel(it) })
            DashboardScreen(
                vm = vm,
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onStopped = {
                    navController.navigate(Routes.SETUP_GRAPH) {
                        popUpTo(Routes.DASHBOARD) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.SETTINGS) {
            val vm: SettingsViewModel = viewModel(factory = containerViewModelFactory { SettingsViewModel(it) })
            SettingsScreen(
                vm = vm,
                onBack = { navController.popBackStack() },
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
