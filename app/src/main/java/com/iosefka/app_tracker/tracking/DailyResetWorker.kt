package com.iosefka.app_tracker.tracking

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.iosefka.app_tracker.appContainer
import java.util.concurrent.TimeUnit

/**
 * Backstop that clears daily counters after the reset boundary even if the app process was
 * killed (the engine also rolls over lazily on every tick while alive).
 */
class DailyResetWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        applicationContext.appContainer.trackingEngine.forceRolloverCheck()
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
