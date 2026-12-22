package com.wallflow.app.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object WallpaperScheduler {
    private const val PERIODIC_WORK_NAME = "wallflow_auto_changer"

    fun schedule(context: Context, intervalMinutes: Long) {
        val clampedMinutes = intervalMinutes.coerceAtLeast(15L)
        val request = PeriodicWorkRequestBuilder<WallpaperChangeWorker>(
            clampedMinutes,
            TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(PERIODIC_WORK_NAME)
    }

    fun triggerNow(context: Context) {
        val req = OneTimeWorkRequestBuilder<WallpaperChangeWorker>().build()
        WorkManager.getInstance(context).enqueue(req)
    }
}
