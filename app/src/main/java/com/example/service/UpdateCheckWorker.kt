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
import com.example.engine.UpdateNotificationHelper
import com.example.model.UpdateCheckState
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Periodic background worker that checks GitHub Releases even when ULTRA FPS is closed,
 * posting a high-priority system notification whenever a newer verified version exists.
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

        return when (val result = UpdateChecker.checkForUpdates(url)) {
            is UpdateCheckState.UpdateAvailable -> {
                if (settings.lastNotifiedUpdateVersion < result.manifest.versionCode) {
                    UpdateNotificationHelper.postUpdateAvailableNotification(applicationContext, result.manifest)
                    prefs.setLastNotifiedUpdateVersion(result.manifest.versionCode)
                }
                Result.success()
            }
            is UpdateCheckState.UpToDate -> {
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
            val request = PeriodicWorkRequestBuilder<UpdateCheckWorker>(6, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()
            runCatching {
                WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                    PERIODIC_WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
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
