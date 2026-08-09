package com.iosefka.app_tracker.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iosefka.app_tracker.R
import com.iosefka.app_tracker.appContainer
import com.iosefka.app_tracker.domain.TrackedAppState
import com.iosefka.app_tracker.ui.components.AngularCard
import com.iosefka.app_tracker.ui.components.InfoBanner
import com.iosefka.app_tracker.ui.components.P5OutlineButton
import com.iosefka.app_tracker.ui.components.P5PrimaryButton
import com.iosefka.app_tracker.ui.components.P5Tag
import com.iosefka.app_tracker.ui.components.ScreenScaffold
import com.iosefka.app_tracker.ui.theme.AccentDanger
import com.iosefka.app_tracker.ui.theme.AccentWarning
import com.iosefka.app_tracker.ui.theme.P5
import com.iosefka.app_tracker.util.TimeFormat

@Composable
fun HomeScreen(
    vm: HomeViewModel,
    onAddApps: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val resetText by vm.resetTimeText.collectAsStateWithLifecycle()
    val accessibilityOn by vm.accessibilityOn.collectAsStateWithLifecycle()
    val challenge by vm.challenge.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var editing by remember { mutableStateOf<TrackedAppState?>(null) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refreshWarnings() }

    ScreenScaffold(
        title = stringResource(R.string.dashboard_title),
        headerActions = {
            IconButton(onClick = onAddApps) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.action_add_apps))
            }
            IconButton(onClick = onOpenHistory) {
                Icon(Icons.Filled.BarChart, contentDescription = stringResource(R.string.history_title))
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.action_settings))
            }
        },
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!accessibilityOn) {
                item {
                    Column(
                        Modifier.clickable {
                            context.startActivity(context.appContainer.permissions.accessibilityIntent())
                        },
                    ) {
                        InfoBanner(
                            text = stringResource(R.string.warn_accessibility_off_title) + "\n" +
                                stringResource(R.string.warn_accessibility_off_text),
                            emphasized = true,
                        )
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    P5Tag(stringResource(R.string.tag_today))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.dashboard_resets_at, resetText),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (state.apps.isEmpty()) {
                item { EmptyState(onAddApps = onAddApps) }
            } else {
                items(state.apps, key = { it.packageName }) { app ->
                    AppRow(
                        app = app,
                        vm = vm,
                        onEdit = { editing = app },
                    )
                }
            }
        }
    }

    editing?.let { app ->
        EditLimitDialog(
            app = app,
            onSave = { weekday, weekend ->
                vm.setLimits(context, app.packageName, weekday, weekend)
                editing = null
            },
            onDismiss = { editing = null },
        )
    }

    if (challenge.visible) {
        DeactivateDialog(
            state = challenge,
            onInput = vm::onInput,
            onRegenerate = vm::regenerate,
            onConfirm = { vm.confirmDeactivate(context) },
            onDismiss = vm::dismissChallenge,
        )
    }
}

@Composable
private fun EmptyState(onAddApps: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(R.string.home_empty),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(20.dp))
        P5PrimaryButton(
            text = stringResource(R.string.action_add_apps),
            onClick = onAddApps,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun AppRow(app: TrackedAppState, vm: HomeViewModel, onEdit: () -> Unit) {
    val context = LocalContext.current
    val icon by produceState<ImageBitmap?>(initialValue = null, app.packageName) {
        value = vm.icon(app.packageName)
    }
    val barColor = when {
        app.blocked -> AccentDanger
        app.remainingMillis <= 10 * 60_000L -> AccentWarning
        else -> MaterialTheme.colorScheme.primary
    }

    AngularCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconOrPlaceholder(icon, app.label, 44)
                Spacer(Modifier.width(12.dp))
                Text(
                    app.label,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                StatusTag(app)
            }

            Spacer(Modifier.height(14.dp))

            if (app.active) {
                if (app.blocked) {
                    Text(
                        stringResource(R.string.dashboard_blocked).uppercase(),
                        style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                        color = AccentDanger,
                    )
                } else {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            TimeFormat.formatDuration(context, app.remainingMillis, ceilMinutes = true),
                            style = MaterialTheme.typography.headlineMedium.copy(fontStyle = FontStyle.Italic),
                            color = barColor,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.dashboard_left).uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                AngularProgress(fraction = app.progress, color = barColor)
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(
                        R.string.dashboard_used_of_limit,
                        TimeFormat.formatDuration(context, app.usedMillis),
                        TimeFormat.formatDuration(context, app.limitMillis),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                P5OutlineButton(
                    text = stringResource(R.string.action_deactivate),
                    onClick = { vm.openChallenge(app.packageName, app.label) },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                if (app.isAlwaysBlocked) {
                    Text(
                        stringResource(R.string.always_blocked).uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(fontStyle = FontStyle.Italic),
                        color = AccentDanger,
                    )
                } else {
                    Text(
                        stringResource(R.string.configure_per_day, TimeFormat.formatDuration(context, app.limitMillis)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (app.weekendDiffers) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.weekend_differs),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(16.dp))
                P5PrimaryButton(
                    text = stringResource(R.string.action_activate),
                    onClick = { vm.activate(context, app.packageName) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onEdit) { Text(stringResource(R.string.action_edit)) }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { vm.remove(context, app.packageName) }) {
                        Text(stringResource(R.string.action_remove), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusTag(app: TrackedAppState) {
    when {
        app.active && app.blocked ->
            P5Tag(stringResource(R.string.tag_blocked), background = P5.Danger, contentColor = P5.Bone)
        app.active ->
            P5Tag(stringResource(R.string.status_active))
        else ->
            P5Tag(
                stringResource(R.string.status_off),
                background = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
    }
}

@Composable
private fun AngularProgress(fraction: Float, color: Color) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(10.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .background(color),
        )
    }
}

@Composable
private fun IconOrPlaceholder(icon: ImageBitmap?, label: String, size: Int) {
    if (icon != null) {
        Image(bitmap = icon, contentDescription = null, modifier = Modifier.size(size.dp))
    } else {
        Surface(color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.size(size.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    label.take(1).uppercase(),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun DeactivateDialog(
    state: HomeViewModel.ChallengeUi,
    onInput: (String) -> Unit,
    onRegenerate: () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.disable_title_app, state.label)) },
        text = {
            Column {
                Text(stringResource(R.string.disable_explain), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(16.dp))
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                    SelectionContainer {
                        Text(
                            state.phrase,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onRegenerate) { Text(stringResource(R.string.disable_regenerate)) }
                OutlinedTextField(
                    value = state.input,
                    onValueChange = onInput,
                    singleLine = true,
                    isError = state.error,
                    placeholder = { Text(stringResource(R.string.disable_phrase_hint)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (state.error) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.disable_mismatch),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirm, enabled = state.input.isNotBlank()) {
                Text(stringResource(R.string.action_deactivate))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
