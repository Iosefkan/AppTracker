package com.iosefka.app_tracker.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import com.iosefka.app_tracker.domain.TrackingState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

private object TrackingStateSerializer : Serializer<TrackingState> {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override val defaultValue: TrackingState = TrackingState()

    override suspend fun readFrom(input: InputStream): TrackingState =
        try {
            json.decodeFromString(TrackingState.serializer(), input.readBytes().decodeToString())
        } catch (_: Exception) {
            defaultValue
        }

    override suspend fun writeTo(t: TrackingState, output: OutputStream) {
        output.write(json.encodeToString(TrackingState.serializer(), t).encodeToByteArray())
    }
}

private val Context.trackingDataStore: DataStore<TrackingState> by dataStore(
    fileName = "tracking_state.json",
    serializer = TrackingStateSerializer,
)

/** Single source of truth for tracking configuration and live daily counters. */
class TrackingStore(private val context: Context) {

    val state: Flow<TrackingState> = context.trackingDataStore.data

    suspend fun get(): TrackingState = state.first()

    suspend fun update(transform: (TrackingState) -> TrackingState): TrackingState =
        context.trackingDataStore.updateData(transform)
}
