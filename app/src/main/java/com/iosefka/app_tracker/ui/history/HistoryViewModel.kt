package com.iosefka.app_tracker.ui.history

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iosefka.app_tracker.di.AppContainer
import com.iosefka.app_tracker.domain.DailyUsageRecord
import com.iosefka.app_tracker.domain.HistoryAnalytics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

class HistoryViewModel(private val container: AppContainer) : ViewModel() {

    data class AppHistory(
        val packageName: String,
        val label: String,
        val series: List<HistoryAnalytics.AppDay>,
        val streak: Int,
        val cleanDays: Int,
    )

    data class HistoryUi(
        val days: Int = 7,
        val totals: List<HistoryAnalytics.DayTotal> = emptyList(),
        val apps: List<AppHistory> = emptyList(),
        val bestStreak: Int = 0,
    )

    private val rangeDays = MutableStateFlow(7)

    fun setRange(days: Int) {
        rangeDays.value = days
    }

    val ui: StateFlow<HistoryUi> =
        combine(container.historyStore.records, container.trackingEngine.state, rangeDays) { records, state, days ->
            val todayKey = state.date.ifEmpty { LocalDate.now().toString() }
            // Include today's live counters (not yet written to history) so the newest bar is current.
            val todayRecords = state.apps
                .filter { it.usedMillis > 0L || it.active }
                .map {
                    DailyUsageRecord(
                        date = todayKey,
                        packageName = it.packageName,
                        label = it.label,
                        limitMinutes = it.limitMinutes,
                        usedMillis = it.usedMillis,
                        hitLimit = it.usedMillis >= it.limitMillis,
                    )
                }
            val all = records + todayRecords

            val apps = state.apps.map { app ->
                AppHistory(
                    packageName = app.packageName,
                    label = app.label,
                    series = HistoryAnalytics.perAppSeries(all, app.packageName, todayKey, days),
                    streak = HistoryAnalytics.currentStreak(all, app.packageName),
                    cleanDays = HistoryAnalytics.cleanDayCount(all, app.packageName, todayKey, days),
                )
            }
            HistoryUi(
                days = days,
                totals = HistoryAnalytics.dailyTotals(all, todayKey, days),
                apps = apps,
                bestStreak = apps.maxOfOrNull { it.streak } ?: 0,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUi())

    suspend fun icon(pkg: String): ImageBitmap? = container.installedApps.iconFor(pkg)
}
