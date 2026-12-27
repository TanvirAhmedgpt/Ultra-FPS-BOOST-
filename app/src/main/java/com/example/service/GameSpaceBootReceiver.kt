package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.UltraFpsApp
import com.example.engine.PermissionHelper
import com.example.model.FloatingPanelMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Restarts the silent Game Space background watcher after phone reboot or app update
 * whenever the user has Auto Game Space enabled and Usage Access granted.
 */
class GameSpaceBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }
        val app = context.applicationContext as? UltraFpsApp ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                UpdateCheckWorker.schedulePeriodic(context)
                UpdateCheckWorker.checkSoonOnce(context)
                com.example.engine.UpdateReminderScheduler.rescheduleIfPending(context)
                val settings = app.container.preferences.settingsFlow.first()
                if (settings.autoStartAssistant &&
                    (PermissionHelper.hasUsageStatsAccess(context) || PermissionHelper.hasAccessibilityServiceEnabled(context))
                ) {
                    FloatingAssistantService.startWatcher(context)
                }
            } catch (_: Exception) {
                // Ignore if OS restricts background FGS startup on this ROM
            } finally {
                pending.finish()
            }
        }
    }
}
