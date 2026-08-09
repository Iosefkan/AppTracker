package com.iosefka.app_tracker.ui.home

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.iosefka.app_tracker.R
import com.iosefka.app_tracker.domain.TrackedAppState
import com.iosefka.app_tracker.ui.components.LabeledStepper
import com.iosefka.app_tracker.util.TimeFormat

/** Edits an app's weekday & weekend daily limits (1-minute steps; 0 = always blocked). Inactive apps only. */
@Composable
fun EditLimitDialog(
    app: TrackedAppState,
    onSave: (weekday: Int, weekend: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var weekday by remember(app.packageName) { mutableIntStateOf(app.weekdayLimitMinutes) }
    var weekend by remember(app.packageName) { mutableIntStateOf(app.weekendLimitMinutes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.configure_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(app.label, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(16.dp))
                LimitGroup(stringResource(R.string.limit_weekday), weekday, context) { weekday = it }
                Spacer(Modifier.height(20.dp))
                LimitGroup(stringResource(R.string.limit_weekend), weekend, context) { weekend = it }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(weekday, weekend) }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
private fun LimitGroup(title: String, minutes: Int, context: Context, onChange: (Int) -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Text(
                text = if (minutes <= 0) stringResource(R.string.always_blocked)
                else TimeFormat.formatDuration(context, minutes * 60_000L),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            LabeledStepper(
                label = stringResource(R.string.configure_hours),
                value = minutes / 60,
                onDecrement = { onChange((minutes / 60 - 1).coerceIn(0, 24) * 60 + minutes % 60) },
                onIncrement = { onChange((minutes / 60 + 1).coerceIn(0, 24) * 60 + minutes % 60) },
            )
            LabeledStepper(
                label = stringResource(R.string.configure_minutes),
                value = minutes % 60,
                onDecrement = { onChange((minutes / 60) * 60 + (minutes % 60 - 1 + 60) % 60) },
                onIncrement = { onChange((minutes / 60) * 60 + (minutes % 60 + 1) % 60) },
            )
        }
    }
}
