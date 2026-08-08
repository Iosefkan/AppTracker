package com.iosefka.app_tracker.ui.setup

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iosefka.app_tracker.R
import com.iosefka.app_tracker.domain.InstalledApp
import com.iosefka.app_tracker.ui.components.AngularCard
import com.iosefka.app_tracker.ui.components.P5PrimaryButton
import com.iosefka.app_tracker.ui.components.P5Tag
import com.iosefka.app_tracker.ui.components.ScreenScaffold
import com.iosefka.app_tracker.ui.theme.P5
import com.iosefka.app_tracker.util.TimeFormat

@Composable
fun ConfigureScreen(
    vm: SetupViewModel,
    onBack: () -> Unit,
    onStarted: () -> Unit,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ScreenScaffold(
        title = stringResource(R.string.configure_title),
        onBack = onBack,
        bottomBar = {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(P5.Ink)
                    .padding(16.dp),
            ) {
                P5PrimaryButton(
                    text = stringResource(R.string.configure_start),
                    onClick = { vm.startTracking(context) { onStarted() } },
                    enabled = state.canStart,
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
                    P5Tag(stringResource(R.string.tag_step, 2))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.configure_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(state.selectedApps, key = { it.packageName }) { app ->
                val minutes = state.limitsMinutes[app.packageName] ?: SetupViewModel.DEFAULT_LIMIT_MINUTES
                LimitEditor(
                    app = app,
                    minutes = minutes,
                    totalText = TimeFormat.formatDuration(context, minutes * 60_000L),
                    onHoursDelta = { delta ->
                        val h = (minutes / 60 + delta).coerceIn(0, 24)
                        vm.setLimit(app.packageName, h * 60 + minutes % 60)
                    },
                    onMinutesDelta = { delta ->
                        val newMins = ((minutes % 60) + delta + 60) % 60
                        vm.setLimit(app.packageName, (minutes / 60) * 60 + newMins)
                    },
                )
            }
        }
    }
}

@Composable
private fun LimitEditor(
    app: InstalledApp,
    minutes: Int,
    totalText: String,
    onHoursDelta: (Int) -> Unit,
    onMinutesDelta: (Int) -> Unit,
) {
    AngularCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIcon(app, size = 36)
                Spacer(Modifier.width(12.dp))
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.configure_per_day, totalText),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Stepper(
                    label = stringResource(R.string.configure_hours),
                    value = minutes / 60,
                    onDecrement = { onHoursDelta(-1) },
                    onIncrement = { onHoursDelta(+1) },
                )
                Stepper(
                    label = stringResource(R.string.configure_minutes),
                    value = minutes % 60,
                    onDecrement = { onMinutesDelta(-1) },
                    onIncrement = { onMinutesDelta(+1) },
                )
            }
        }
    }
}

@Composable
private fun Stepper(
    label: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedIconButton(onClick = onDecrement) {
                Icon(Icons.Filled.Remove, contentDescription = null)
            }
            Text(
                text = value.toString().padStart(2, '0'),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(48.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            OutlinedIconButton(onClick = onIncrement) {
                Icon(Icons.Filled.Add, contentDescription = null)
            }
        }
    }
}
