package com.iosefka.app_tracker.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import com.iosefka.app_tracker.domain.DailyUsageRecord
import com.iosefka.app_tracker.domain.TrackedAppState
import com.iosefka.app_tracker.domain.UsageHistory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream
import java.time.LocalDate

private object UsageHistorySerializer : Serializer<UsageHistory> {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    override val defaultValue = UsageHistory()
    override suspend fun readFrom(input: InputStream): UsageHistory =
        try {
            json.decodeFromString(UsageHistory.serializer(), input.readBytes().decodeToString())
        } catch (_: Exception) {
            defaultValue
        }

    override suspend fun writeTo(t: UsageHistory, output: OutputStream) {
        output.write(json.encodeToString(UsageHistory.serializer(), t).encodeToByteArray())
    }
}

private val Context.historyDataStore: DataStore<UsageHistory> by dataStore(
    fileName = "history.json",
    serializer = UsageHistorySerializer,
)

/** Persists closed-day usage records for the History screen. */
class HistoryStore(private val context: Context) {

    val records: Flow<List<DailyUsageRecord>> = context.historyDataStore.data.map { it.records }

    /** Records the closing day. Apps with no usage that weren't active are skipped. */
    suspend fun recordDay(date: String, apps: List<TrackedAppState>) {
        val dayRecords = apps
            .filter { it.usedMillis > 0L || it.active }
            .map {
                DailyUsageRecord(
                    date = date,
                    packageName = it.packageName,
                    label = it.label,
                    limitMinutes = it.limitMinutes,
                    usedMillis = it.usedMillis,
                    hitLimit = it.usedMillis >= it.limitMillis,
                )
            }
        if (dayRecords.isEmpty()) return

        context.historyDataStore.updateData { history ->
            val pkgs = dayRecords.mapTo(HashSet()) { it.packageName }
            // Replace any existing records for this same day (idempotent re-roll), then prune.
            val kept = history.records.filterNot { it.date == date && it.packageName in pkgs }
            UsageHistory(prune(kept + dayRecords, date))
        }
    }

    private fun prune(records: List<DailyUsageRecord>, latest: String): List<DailyUsageRecord> {
        val cutoff = try {
            LocalDate.parse(latest).minusDays(KEEP_DAYS).toString()
        } catch (_: Exception) {
            return records
        }
        return records.filter { it.date >= cutoff }
    }

    private companion object {
        const val KEEP_DAYS = 90L
    }
}
