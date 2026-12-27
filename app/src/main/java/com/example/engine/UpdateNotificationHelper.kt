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

    private const val CHANNEL_ID = "ultra_fps_updates_channel"
    private const val NOTIFICATION_ID = 4201

    fun postUpdateAvailableNotification(context: Context, manifest: UpdateManifest) {
        if (!PermissionHelper.hasNotificationPermission(context)) return
        runCatching {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "App Updates",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alerts automatically when a new ULTRA FPS version is released"
                }
                nm.createNotificationChannel(channel)
            }
            val openIntent = PendingIntent.getActivity(
                context,
                4200,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("ULTRA FPS v${manifest.versionName} আপডেট এসেছে!")
                .setContentText("নতুন ফিচার ও উন্নতি পেতে ট্যাপ করে আপডেট করুন।")
                .setStyle(
                    NotificationCompat.BigTextStyle().bigText(
                        manifest.releaseNotes.ifBlank {
                            "ULTRA FPS v${manifest.versionName} আপডেট পাওয়া গেছে। অ্যাপ খুলে ১-ট্যাপে আপডেট করুন।"
                        }
                    )
                )
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(openIntent)
                .build()
            nm.notify(NOTIFICATION_ID, notification)
        }
    }
}
