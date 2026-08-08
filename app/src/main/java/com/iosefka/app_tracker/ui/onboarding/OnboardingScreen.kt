package com.iosefka.app_tracker.ui.onboarding

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iosefka.app_tracker.R
import com.iosefka.app_tracker.ui.components.AngularCard
import com.iosefka.app_tracker.ui.components.InfoBanner
import com.iosefka.app_tracker.ui.components.P5PrimaryButton
import com.iosefka.app_tracker.ui.components.P5Tag
import com.iosefka.app_tracker.ui.components.ScreenScaffold
import com.iosefka.app_tracker.ui.theme.P5

@Composable
fun OnboardingScreen(
    vm: OnboardingViewModel,
    onDone: () -> Unit,
) {
    val statuses by vm.statuses.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refresh() }

    val notificationsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { vm.refresh() }

    fun requestNotifications() {
        if (Build.VERSION.SDK_INT >= 33) {
            notificationsLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        } else {
            context.startActivity(vm.permissions.notificationSettingsIntent())
        }
    }

    ScreenScaffold(
        title = stringResource(R.string.onboarding_title),
        bottomBar = {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(P5.Ink)
                    .padding(16.dp),
            ) {
                P5PrimaryButton(
                    text = stringResource(R.string.action_continue),
                    onClick = {
                        vm.markOnboardingComplete()
                        onDone()
                    },
                    enabled = statuses.requiredGranted,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    P5Tag(stringResource(R.string.settings_permissions))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.onboarding_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item { InfoBanner(text = stringResource(R.string.onboarding_disclaimer)) }

            item {
                PermissionRow(
                    title = stringResource(R.string.perm_accessibility_title),
                    desc = stringResource(R.string.perm_accessibility_desc),
                    granted = statuses.accessibility,
                    required = true,
                    onGrant = { context.startActivity(vm.permissions.accessibilityIntent()) },
                )
            }
            item {
                PermissionRow(
                    title = stringResource(R.string.perm_overlay_title),
                    desc = stringResource(R.string.perm_overlay_desc),
                    granted = statuses.overlay,
                    required = true,
                    onGrant = { context.startActivity(vm.permissions.overlayIntent()) },
                )
            }
            item {
                PermissionRow(
                    title = stringResource(R.string.perm_notifications_title),
                    desc = stringResource(R.string.perm_notifications_desc),
                    granted = statuses.notifications,
                    required = true,
                    onGrant = { requestNotifications() },
                )
            }
            item {
                PermissionRow(
                    title = stringResource(R.string.perm_usage_title),
                    desc = stringResource(R.string.perm_usage_desc),
                    granted = statuses.usageAccess,
                    required = true,
                    onGrant = { context.startActivity(vm.permissions.usageAccessIntent()) },
                )
            }
            item {
                PermissionRow(
                    title = stringResource(R.string.perm_battery_title),
                    desc = stringResource(R.string.perm_battery_desc),
                    granted = statuses.batteryIgnored,
                    required = false,
                    onGrant = { context.startActivity(vm.permissions.batteryIntent()) },
                )
            }
        }
    }
}

@Composable
private fun PermissionRow(
    title: String,
    desc: String,
    granted: Boolean,
    required: Boolean,
    onGrant: () -> Unit,
) {
    AngularCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                StatusChip(granted = granted, required = required)
            }
            Spacer(Modifier.height(6.dp))
            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (!granted) {
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = onGrant, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.action_grant))
                }
            }
        }
    }
}

@Composable
private fun StatusChip(granted: Boolean, required: Boolean) {
    val (label, bg, fg) = when {
        granted -> Triple(
            stringResource(R.string.perm_status_granted),
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.onPrimary,
        )
        required -> Triple(
            stringResource(R.string.perm_status_required),
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
        )
        else -> Triple(
            stringResource(R.string.perm_status_recommended),
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
    Surface(color = bg, contentColor = fg) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
