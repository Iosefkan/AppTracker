package com.iosefka.app_tracker.tracking

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.iosefka.app_tracker.appContainer
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Hourly backstop: rolls the day over after the reset boundary even if the process was killed,
 * and (watchdog) re-starts the foreground service if tracking is active but it was killed.
 */
class DailyResetWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val engine = applicationContext.appContainer.trackingEngine
        engine.loaded.first { it } // ensure state is loaded before acting
        engine.forceRolloverCheck()
        if (engine.state.value.anyActive) {
            try {
                TrackingForegroundService.start(applicationContext)
            } catch (_: Exception) {
                // Background FGS starts are OS/vendor-gated; enforcement still runs via accessibility.
            }
            engine.ensureStarted()
        }
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "daily_reset_check"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<DailyResetWorker>(1, TimeUnit.HOURS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }
}
