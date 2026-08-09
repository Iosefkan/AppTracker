package com.iosefka.app_tracker.domain

import kotlinx.serialization.Serializable

/** A closed day's usage for one app, written at the daily rollover. */
@Serializable
data class DailyUsageRecord(
    val date: String,          // yyyy-MM-dd tracking day
    val packageName: String,
    val label: String,
    val limitMinutes: Int,     // the limit that applied that day
    val usedMillis: Long,
    val hitLimit: Boolean,
)

@Serializable
data class UsageHistory(
    val records: List<DailyUsageRecord> = emptyList(),
)
