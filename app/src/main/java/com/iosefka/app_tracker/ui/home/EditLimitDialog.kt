package com.iosefka.app_tracker.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.iosefka.app_tracker.R
import com.iosefka.app_tracker.domain.TrackedAppState
import com.iosefka.app_tracker.util.TimeFormat

/** Edits an app's daily limit with 1-minute steppers. Only shown for inactive apps. */
@Composable
fun EditLimitDialog(
    app: TrackedAppState,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var minutes by remember(app.packageName) { mutableIntStateOf(app.limitMinutes) }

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
                    Stepper(
                        label = stringResource(R.string.configure_hours),
                        value = minutes / 60,
                        onDecrement = { minutes = (((minutes / 60) - 1).coerceIn(0, 24)) * 60 + minutes % 60 },
                        onIncrement = { minutes = (((minutes / 60) + 1).coerceIn(0, 24)) * 60 + minutes % 60 },
                    )
                    Stepper(
                        label = stringResource(R.string.configure_minutes),
                        value = minutes % 60,
                        onDecrement = { minutes = (minutes / 60) * 60 + (((minutes % 60) - 1 + 60) % 60) },
                        onIncrement = { minutes = (minutes / 60) * 60 + (((minutes % 60) + 1) % 60) },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(minutes.coerceIn(1, 24 * 60)) }) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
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
                textAlign = TextAlign.Center,
                modifier = Modifier.width(48.dp),
            )
            OutlinedIconButton(onClick = onIncrement) {
                Icon(Icons.Filled.Add, contentDescription = null)
            }
        }
    }
}
