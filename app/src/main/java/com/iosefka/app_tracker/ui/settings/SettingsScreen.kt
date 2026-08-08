package com.iosefka.app_tracker.ui.settings

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iosefka.app_tracker.R
import com.iosefka.app_tracker.ui.components.AngularCard
import com.iosefka.app_tracker.ui.components.P5Tag
import com.iosefka.app_tracker.ui.components.ScreenScaffold
import com.iosefka.app_tracker.util.LocaleManager
import com.iosefka.app_tracker.util.TimeFormat

@Composable
fun SettingsScreen(
    vm: SettingsViewModel,
    onBack: () -> Unit,
    onOpenPermissions: () -> Unit,
) {
    val context = LocalContext.current
    val resetHour by vm.resetHour.collectAsStateWithLifecycle()
    val resetMinute by vm.resetMinute.collectAsStateWithLifecycle()
    var showResetDialog by remember { mutableStateOf(false) }
    var currentLang by remember { mutableStateOf(LocaleManager.getPersistedLanguage(context)) }

    fun changeLanguage(tag: String) {
        if (tag == currentLang) return
        currentLang = tag
        LocaleManager.setLanguage(context, tag)
        (context as? Activity)?.recreate()
    }

    ScreenScaffold(title = stringResource(R.string.action_settings), onBack = onBack) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Language
            SettingsSection(stringResource(R.string.settings_language)) {
                LanguageRow(stringResource(R.string.settings_language_system), LocaleManager.SYSTEM, currentLang, ::changeLanguage)
                LanguageRow(stringResource(R.string.settings_language_en), "en", currentLang, ::changeLanguage)
                LanguageRow(stringResource(R.string.settings_language_ru), "ru", currentLang, ::changeLanguage)
            }

            // Reset time
            SettingsSection(stringResource(R.string.settings_reset_time)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        TimeFormat.formatClock(resetHour, resetMinute),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(onClick = { showResetDialog = true }) {
                        Text(stringResource(R.string.action_change))
                    }
                }
            }

            // Permissions
            SettingsSection(stringResource(R.string.settings_permissions)) {
                OutlinedButton(
                    onClick = onOpenPermissions,
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                ) {
                    Text(stringResource(R.string.action_open_settings))
                }
            }

            // About
            SettingsSection(stringResource(R.string.settings_about)) {
                Text(
                    stringResource(R.string.settings_about_text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }

    if (showResetDialog) {
        ResetTimeDialog(
            initialHour = resetHour,
            initialMinute = resetMinute,
            onConfirm = { h, m ->
                vm.setResetTime(h, m)
                showResetDialog = false
            },
            onDismiss = { showResetDialog = false },
        )
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column {
        P5Tag(title, modifier = Modifier.padding(bottom = 10.dp))
        AngularCard(modifier = Modifier.fillMaxWidth()) { Column { content() } }
    }
}

@Composable
private fun LanguageRow(label: String, tag: String, current: String, onSelect: (String) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(selected = current == tag, onClick = { onSelect(tag) })
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = current == tag, onClick = { onSelect(tag) })
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ResetTimeDialog(
    initialHour: Int,
    initialMinute: Int,
    onConfirm: (Int, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var hour by remember { mutableIntStateOf(initialHour) }
    var minute by remember { mutableIntStateOf(initialMinute) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_reset_time)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                TimeStepper(stringResource(R.string.configure_hours), hour, 23) { hour = it }
                TimeStepper(stringResource(R.string.configure_minutes), minute, 59) { minute = it }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(hour, minute) }) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun TimeStepper(label: String, value: Int, max: Int, onChange: (Int) -> Unit) {
    val step = if (max == 59) 5 else 1
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedIconButton(onClick = { onChange(((value - step) + (max + 1)) % (max + 1)) }) {
                Icon(Icons.Filled.Remove, contentDescription = null)
            }
            Text(
                value.toString().padStart(2, '0'),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(48.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            OutlinedIconButton(onClick = { onChange((value + step) % (max + 1)) }) {
                Icon(Icons.Filled.Add, contentDescription = null)
            }
        }
    }
}
