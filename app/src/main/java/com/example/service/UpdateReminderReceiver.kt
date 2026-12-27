package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.engine.UpdateReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Lightweight receiver invoked by AlarmManager.setAndAllowWhileIdle to fire
 * persistent update reminders until the user upgrades to the latest release.
 */
class UpdateReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != UpdateReminderScheduler.ACTION_UPDATE_REMINDER) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val gameActive = FloatingAssistantService.detectedActiveGame.value != null
                UpdateReminderScheduler.fireScheduledReminder(context.applicationContext, gameActive)
            } catch (_: Exception) {
                // Keep receiver safe against unexpected OEM process teardown
            } finally {
                pending.finish()
            }
        }
    }
}
