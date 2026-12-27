package com.example.service

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.UltraFpsApp
import com.example.engine.UpdateChecker
import com.example.engine.UpdateReminderScheduler
import com.example.model.UpdateCheckState
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Periodic background worker that checks GitHub Releases every 1 hour even when ULTRA FPS is closed,
 * kicking off the persistent escalating AlarmManager reminder chain (5m -> 10m -> 30m -> 1h -> 5h)
 * whenever a newer verified version exists, and cancelling it once updated.
 */
class UpdateCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? UltraFpsApp ?: return Result.success()
        val prefs = app.container.preferences
        val settings = prefs.settingsFlow.first()
        val url = settings.updateManifestUrl
        if (!url.startsWith("https://", ignoreCase = true)) {
            return Result.success()
        }

        val gameActive = FloatingAssistantService.detectedActiveGame.value != null
        return when (val result = UpdateChecker.checkForUpdates(url)) {
            is UpdateCheckState.UpdateAvailable -> {
                UpdateReminderScheduler.onUpdateDetected(
                    context = applicationContext,
                    manifest = result.manifest,
                    isGameActive = gameActive
                )
                Result.success()
            }
            is UpdateCheckState.UpToDate -> {
                UpdateReminderScheduler.clearAndCancel(applicationContext)
                Result.success()
            }
            is UpdateCheckState.Error -> {
                Result.retry()
            }
            else -> Result.success()
        }
    }

    companion object {
        private const val PERIODIC_WORK_NAME = "ultra_fps_auto_update_check"

        fun schedulePeriodic(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<UpdateCheckWorker>(1, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()
            runCatching {
                WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                    PERIODIC_WORK_NAME,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    request
                )
            }
        }

        fun checkSoonOnce(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = OneTimeWorkRequestBuilder<UpdateCheckWorker>()
                .setConstraints(constraints)
                .build()
            runCatching {
                WorkManager.getInstance(context).enqueue(request)
            }
        }
    }
}
