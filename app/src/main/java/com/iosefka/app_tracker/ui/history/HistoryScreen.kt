package com.iosefka.app_tracker.ui.history

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iosefka.app_tracker.R
import com.iosefka.app_tracker.domain.HistoryAnalytics
import com.iosefka.app_tracker.ui.components.AngularCard
import com.iosefka.app_tracker.ui.components.P5Tag
import com.iosefka.app_tracker.ui.components.ScreenScaffold
import com.iosefka.app_tracker.ui.theme.AccentDanger
import com.iosefka.app_tracker.ui.theme.P5
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun HistoryScreen(
    vm: HistoryViewModel,
    onBack: () -> Unit,
) {
    val ui by vm.ui.collectAsStateWithLifecycle()

    ScreenScaffold(title = stringResource(R.string.history_title), onBack = onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RangeChip(stringResource(R.string.range_7d), ui.days == 7) { vm.setRange(7) }
                    Spacer(Modifier.width(8.dp))
                    RangeChip(stringResource(R.string.range_30d), ui.days == 30) { vm.setRange(30) }
                    Spacer(Modifier.weight(1f))
                    P5Tag(stringResource(R.string.streak_format, ui.bestStreak))
                }
            }

            item {
                AngularCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            stringResource(R.string.history_total_usage).uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(12.dp))
                        UsageBars(ui.totals, showLabels = ui.days <= 7)
                    }
                }
            }

            if (ui.apps.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.history_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(ui.apps, key = { it.packageName }) { app -> AppHistoryCard(app, vm) }
            }
        }
    }
}

@Composable
private fun RangeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    P5Tag(
        text = label,
        modifier = Modifier.clickable(onClick = onClick),
        background = if (selected) P5.Acid else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (selected) P5.Ink else MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun UsageBars(totals: List<HistoryAnalytics.DayTotal>, showLabels: Boolean) {
    val bar = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceVariant
    val maxUsed = (totals.maxOfOrNull { it.usedMillis } ?: 0L).coerceAtLeast(1L)

    Column {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(140.dp),
        ) {
            val n = totals.size
            if (n == 0) return@Canvas
            val gap = 4.dp.toPx()
            val barW = ((size.width - gap * (n - 1)) / n).coerceAtLeast(1f)
            totals.forEachIndexed { i, t ->
                val x = i * (barW + gap)
                drawRect(track, topLeft = Offset(x, 0f), size = Size(barW, size.height))
                val h = (t.usedMillis.toFloat() / maxUsed) * size.height
                drawRect(bar, topLeft = Offset(x, size.height - h), size = Size(barW, h))
            }
        }
        if (showLabels) {
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth()) {
                totals.forEach {
                    Text(
                        dayInitial(it.date),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun AppHistoryCard(app: HistoryViewModel.AppHistory, vm: HistoryViewModel) {
    val icon by produceState<ImageBitmap?>(initialValue = null, app.packageName) { value = vm.icon(app.packageName) }
    AngularCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Image(bitmap = icon!!, contentDescription = null, modifier = Modifier.size(40.dp))
                } else {
                    Box(Modifier.size(40.dp).background(MaterialTheme.colorScheme.secondaryContainer))
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    app.label,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                P5Tag(stringResource(R.string.streak_format, app.streak))
            }
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(R.string.under_limit_format, app.cleanDays, app.series.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(10.dp))
            AppBars(app.series)
        }
    }
}

@Composable
private fun AppBars(series: List<HistoryAnalytics.AppDay>) {
    val bar = MaterialTheme.colorScheme.primary
    val over = AccentDanger
    val track = MaterialTheme.colorScheme.surfaceVariant
    val maxUsed = (series.maxOfOrNull { it.usedMillis } ?: 0L).coerceAtLeast(1L)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(44.dp),
    ) {
        val n = series.size
        if (n == 0) return@Canvas
        val gap = 3.dp.toPx()
        val barW = ((size.width - gap * (n - 1)) / n).coerceAtLeast(1f)
        series.forEachIndexed { i, d ->
            val x = i * (barW + gap)
            drawRect(track, topLeft = Offset(x, 0f), size = Size(barW, size.height))
            val h = (d.usedMillis.toFloat() / maxUsed) * size.height
            drawRect(if (d.hitLimit) over else bar, topLeft = Offset(x, size.height - h), size = Size(barW, h))
        }
    }
}

private fun dayInitial(date: String): String =
    try {
        LocalDate.parse(date).dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault())
    } catch (_: Exception) {
        ""
    }
