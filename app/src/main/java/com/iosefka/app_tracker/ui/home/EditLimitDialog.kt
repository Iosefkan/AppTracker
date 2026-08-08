package com.iosefka.app_tracker.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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

private const val MAX_MINUTES = 24 * 60

/** Edits an app's daily limit with 1-minute steppers. Only shown for inactive apps. */
@Composable
fun EditLimitDialog(
    app: TrackedAppState,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var minutes by remember(app.packageName) { mutableIntStateOf(app.limitMinutes) }

    fun setHours(hours: Int) {
        minutes = hours.coerceIn(0, 24) * 60 + minutes % 60
    }
    fun setMinutes(mins: Int) {
        minutes = (minutes / 60) * 60 + (mins + 60) % 60 // wrap 0..59, hours unchanged
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.configure_title)) },
        text = {
            Column {
                Text(app.label, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.configure_per_day, TimeFormat.formatDuration(context, minutes * 60_000L)),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(16.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    LabeledStepper(
                        label = stringResource(R.string.configure_hours),
                        value = minutes / 60,
                        onDecrement = { setHours(minutes / 60 - 1) },
                        onIncrement = { setHours(minutes / 60 + 1) },
                    )
                    LabeledStepper(
                        label = stringResource(R.string.configure_minutes),
                        value = minutes % 60,
                        onDecrement = { setMinutes(minutes % 60 - 1) },
                        onIncrement = { setMinutes(minutes % 60 + 1) },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(minutes.coerceIn(1, MAX_MINUTES)) }) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
