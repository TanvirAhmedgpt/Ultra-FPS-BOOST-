package com.example.engine

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.BuildConfig
import com.example.UltraFpsApp
import com.example.model.UpdateManifest
import com.example.service.UpdateReminderReceiver
import kotlinx.coroutines.flow.first

/**
 * Play-compliant persistent escalating update reminder scheduler using AlarmManager.setAndAllowWhileIdle.
 * - Immediately notifies when an update is detected.
 * - Repeats on 5m -> 10m -> 30m -> 1h -> 5h cadence (or user-selected fixed interval) until installed.
 * - Automatically cancels when BuildConfig.VERSION_CODE >= pending version or server reports UpToDate.
 * - Uses NO restricted USE_EXACT_ALARM permission.
 */
object UpdateReminderScheduler {

    const val ACTION_UPDATE_REMINDER = "com.example.action.UPDATE_REMINDER"
    private const val REQUEST_CODE = 4209

    suspend fun onUpdateDetected(
        context: Context,
        manifest: UpdateManifest,
        isGameActive: Boolean
    ) {
        if (manifest.versionCode <= BuildConfig.VERSION_CODE) {
            clearAndCancel(context)
            return
        }
        val app = context.applicationContext as? UltraFpsApp ?: return
        val prefs = app.container.preferences
        val settings = prefs.settingsFlow.first()

        val isNewVersion = settings.pendingUpdateVersionCode != manifest.versionCode
        val currentStep = if (isNewVersion) 0 else settings.pendingUpdateReminderStep
        val delayMin = settings.updateReminderCadence.nextDelayMinutes(currentStep)
        val nextFireMs = System.currentTimeMillis() + delayMin * 60_000L

        prefs.savePendingUpdate(
            versionCode = manifest.versionCode,
            versionName = manifest.versionName,
            notes = manifest.releaseNotes,
            resetStep = isNewVersion
        )
        prefs.advanceUpdateReminder(nextStep = currentStep + 1, nextFireMs = nextFireMs)

        val quiet = isGameActive && settings.updateReminderGameQuiet
        UpdateNotificationHelper.postUpdateAvailableNotification(
            context = context,
            manifest = manifest,
            reminderNumber = currentStep + 1,
            nextIntervalMinutes = delayMin,
            quietForActiveGame = quiet
        )
        prefs.setLastNotifiedUpdateVersion(manifest.versionCode)
        scheduleAlarmAt(context, nextFireMs)
    }

    suspend fun fireScheduledReminder(context: Context, isGameActive: Boolean) {
        val app = context.applicationContext as? UltraFpsApp ?: return
        val prefs = app.container.preferences
        val settings = prefs.settingsFlow.first()

        val pendingCode = settings.pendingUpdateVersionCode
        if (pendingCode <= 0 || BuildConfig.VERSION_CODE >= pendingCode) {
            clearAndCancel(context)
            return
        }

        val step = settings.pendingUpdateReminderStep
        val delayMin = settings.updateReminderCadence.nextDelayMinutes(step)
        val nextFireMs = System.currentTimeMillis() + delayMin * 60_000L
        prefs.advanceUpdateReminder(nextStep = step + 1, nextFireMs = nextFireMs)

        val manifest = UpdateManifest(
            packageName = BuildConfig.APPLICATION_ID,
            versionCode = pendingCode,
            versionName = settings.pendingUpdateVersionName.ifBlank { "New" },
            releaseNotes = settings.pendingUpdateNotes
        )

        val quiet = isGameActive && settings.updateReminderGameQuiet
        UpdateNotificationHelper.postUpdateAvailableNotification(
            context = context,
            manifest = manifest,
            reminderNumber = step + 1,
            nextIntervalMinutes = delayMin,
            quietForActiveGame = quiet
        )
        scheduleAlarmAt(context, nextFireMs)
    }

    suspend fun rescheduleIfPending(context: Context) {
        val app = context.applicationContext as? UltraFpsApp ?: return
        val prefs = app.container.preferences
        val settings = prefs.settingsFlow.first()

        val pendingCode = settings.pendingUpdateVersionCode
        if (pendingCode <= 0 || BuildConfig.VERSION_CODE >= pendingCode) {
            clearAndCancel(context)
            return
        }

        val now = System.currentTimeMillis()
        val fireAt = if (settings.pendingUpdateNextFireMs > now + 15_000L) {
            settings.pendingUpdateNextFireMs
        } else {
            val nextMin = settings.updateReminderCadence.nextDelayMinutes(settings.pendingUpdateReminderStep)
            val target = now + nextMin * 60_000L
            prefs.advanceUpdateReminder(settings.pendingUpdateReminderStep, target)
            target
        }
        scheduleAlarmAt(context, fireAt)
    }

    suspend fun clearAndCancel(context: Context) {
        cancelAlarm(context)
        UpdateNotificationHelper.cancelUpdateNotification(context)
        val app = context.applicationContext as? UltraFpsApp ?: return
        app.container.preferences.clearPendingUpdate()
    }

    fun sendTestReminder(context: Context, cadenceMinutes: Long) {
        val demoManifest = UpdateManifest(
            packageName = BuildConfig.APPLICATION_ID,
            versionCode = BuildConfig.VERSION_CODE + 1,
            versionName = "TEST",
            releaseNotes = "এইভাবেই আপডেট এলে নোটিফিকেশন আসবে এবং ইনস্টল না করা পর্যন্ত রিমাইন্ডার চালু থাকবে।"
        )
        UpdateNotificationHelper.postUpdateAvailableNotification(
            context = context,
            manifest = demoManifest,
            reminderNumber = 1,
            nextIntervalMinutes = cadenceMinutes,
            quietForActiveGame = false
        )
    }

    private fun scheduleAlarmAt(context: Context, triggerAtMs: Long) {
        runCatching {
            val am = context.getSystemService(AlarmManager::class.java) ?: return
            val pi = buildPendingIntent(context)
            am.cancel(pi)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
            } else {
                am.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
            }
        }
    }

    private fun cancelAlarm(context: Context) {
        runCatching {
            val am = context.getSystemService(AlarmManager::class.java) ?: return
            am.cancel(buildPendingIntent(context))
        }
    }

    private fun buildPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, UpdateReminderReceiver::class.java).apply {
            action = ACTION_UPDATE_REMINDER
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
