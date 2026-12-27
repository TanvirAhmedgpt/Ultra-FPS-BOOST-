package com.example.engine

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.model.UpdateManifest

object UpdateNotificationHelper {

    private const val CHANNEL_URGENT_ID = "ultra_fps_updates_channel"
    private const val CHANNEL_QUIET_ID = "ultra_fps_updates_quiet_channel"
    private const val NOTIFICATION_ID = 4201

    fun postUpdateAvailableNotification(
        context: Context,
        manifest: UpdateManifest,
        reminderNumber: Int = 1,
        nextIntervalMinutes: Long? = null,
        quietForActiveGame: Boolean = false
    ) {
        if (!PermissionHelper.hasNotificationPermission(context)) return
        runCatching {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            ensureChannels(nm)

            val openIntent = PendingIntent.getActivity(
                context,
                4200,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("open_updates", true)
                },
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val nextLabel = nextIntervalMinutes?.let { formatIntervalBn(it) }
            val title = if (reminderNumber <= 1) {
                "ULTRA FPS v${manifest.versionName} আপডেট এসেছে!"
            } else {
                "আপডেট রিমাইন্ডার #$reminderNumber • v${manifest.versionName}"
            }
            val shortText = if (nextLabel != null) {
                "আপডেট না দেওয়া পর্যন্ত $nextLabel পর পর মনে করিয়ে দেওয়া হবে।"
            } else {
                "নতুন ফিচার ও উন্নতি পেতে ট্যাপ করে আপডেট করুন।"
            }
            val expandedText = buildString {
                if (manifest.releaseNotes.isNotBlank()) {
                    appendLine(manifest.releaseNotes.trim())
                    appendLine()
                }
                if (nextLabel != null) {
                    append("পরবর্তী রিমাইন্ডার: $nextLabel পর (আপডেট ইনস্টল হলে অটো বন্ধ হবে)।")
                } else {
                    append("ট্যাপ করে ১-ক্লিকে ভেরিফাইড APK ডাউনলোড ও ইনস্টল করুন।")
                }
            }

            val channelId = if (quietForActiveGame) CHANNEL_QUIET_ID else CHANNEL_URGENT_ID
            val priority = if (quietForActiveGame) NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_HIGH

            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(shortText)
                .setStyle(NotificationCompat.BigTextStyle().bigText(expandedText))
                .setPriority(priority)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setOnlyAlertOnce(quietForActiveGame)
                .setAutoCancel(true)
                .setContentIntent(openIntent)
                .addAction(
                    R.mipmap.ic_launcher,
                    "UPDATE NOW",
                    openIntent
                )

            nm.notify(NOTIFICATION_ID, builder.build())
        }
    }

    fun cancelUpdateNotification(context: Context) {
        runCatching {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            nm.cancel(NOTIFICATION_ID)
        }
    }

    private fun ensureChannels(nm: NotificationManager) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val urgent = NotificationChannel(
            CHANNEL_URGENT_ID,
            "App Updates (Reminders)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts immediately and reminds you until ULTRA FPS is updated"
            enableVibration(true)
            vibrationPattern = longArrayOf(0L, 120L, 80L, 160L)
        }
        val quiet = NotificationChannel(
            CHANNEL_QUIET_ID,
            "App Updates (In-Game Quiet)",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Silent shade-only update reminders while a game is actively running"
            setSound(null, null)
            enableVibration(false)
        }
        nm.createNotificationChannel(urgent)
        nm.createNotificationChannel(quiet)
    }

    fun formatIntervalBn(minutes: Long): String = when {
        minutes >= 60L && minutes % 60L == 0L -> "${minutes / 60L} ঘণ্টা"
        minutes >= 60L -> "${minutes / 60L} ঘণ্টা ${minutes % 60L} মিনিট"
        else -> "$minutes মিনিট"
    }

    fun formatIntervalEn(minutes: Long): String = when {
        minutes >= 60L && minutes % 60L == 0L -> "${minutes / 60L}h"
        minutes >= 60L -> "${minutes / 60L}h ${minutes % 60L}m"
        else -> "${minutes}m"
    }
}
