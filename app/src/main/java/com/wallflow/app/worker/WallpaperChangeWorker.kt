package com.wallflow.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.wallflow.app.data.WallpaperPreferences
import kotlin.random.Random

/**
 * Runs periodically in the background via WorkManager to automatically rotate
 * the phone's Home / Lock Screen wallpaper from the user's queue.
 */
class WallpaperChangeWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = WallpaperPreferences(applicationContext)
        val state = prefs.getSnapshot()
        if (!state.autoEnabled) return Result.success()

        val allItems = WallpaperApplier.allAvailable(state.customUris)
        val pool = allItems.filter { it.id in state.queue }.ifEmpty { allItems }
        if (pool.isEmpty()) return Result.success()

        val next = if (state.shuffle && pool.size > 1) {
            pool.filter { it.id != state.currentId }.random(Random)
        } else {
            val idx = pool.indexOfFirst { it.id == state.currentId }
            pool[(idx + 1) % pool.size]
        }

        val ok = WallpaperApplier.apply(applicationContext, next, state.target)
        if (ok) {
            prefs.setCurrentId(next.id)
        }
        return if (ok) Result.success() else Result.retry()
    }
}
