package com.example.engine

import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.text.TextUtils
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.model.PermissionItem
import com.example.model.PermissionKey
import com.example.service.GameSpaceAccessibilityService

object PermissionHelper {

    fun canDrawOverlays(context: Context): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun hasUsageStatsAccess(context: Context): Boolean {
        return try {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                appOps.unsafeCheckOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            } else {
                @Suppress("DEPRECATION")
                appOps.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            }
            mode == AppOpsManager.MODE_ALLOWED
        } catch (_: Exception) {
            false
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        return try {
            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            pm.isIgnoringBatteryOptimizations(context.packageName)
        } catch (_: Exception) {
            false
        }
    }

    fun hasDndPolicyAccess(context: Context): Boolean {
        return try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.isNotificationPolicyAccessGranted
        } catch (_: Exception) {
            false
        }
    }

    fun canWriteSystemSettings(context: Context): Boolean {
        return try {
            Settings.System.canWrite(context)
        } catch (_: Exception) {
            false
        }
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun hasAccessibilityServiceEnabled(context: Context): Boolean {
        return runCatching {
            val expectedComponent = "${context.packageName}/${GameSpaceAccessibilityService::class.java.name}"
            val expectedShort = "${context.packageName}/.service.GameSpaceAccessibilityService"
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            val splitter = TextUtils.SimpleStringSplitter(':')
            splitter.setString(enabledServices)
            while (splitter.hasNext()) {
                val component = splitter.next()
                if (component.equals(expectedComponent, ignoreCase = true) ||
                    component.equals(expectedShort, ignoreCase = true)
                ) {
                    return true
                }
            }
            false
        }.getOrDefault(false)
    }

    fun getAllPermissionItems(context: Context): List<PermissionItem> {
        return listOf(
            PermissionItem(
                key = PermissionKey.OVERLAY,
                titleEn = "Display Over Other Apps",
                titleBn = "অন্য অ্যাপের উপর ভাসমান প্যানেল",
                descEn = "Required to display the compact Floating Gaming Assistant side HUD while playing.",
                descBn = "গেম খেলার সময় স্ক্রিনের পাশে ফ্লোটিং গেমিং অ্যাসিস্ট্যান্ট দেখাতে এটি প্রয়োজন।",
                isGranted = canDrawOverlays(context),
                isRequired = true
            ),
            PermissionItem(
                key = PermissionKey.USAGE_ACCESS,
                titleEn = "Usage Access",
                titleBn = "ইউজএজ অ্যাক্সেস (গেম শনাক্তকরণ)",
                descEn = "Allows automatic detection when Free Fire or other games open or close.",
                descBn = "ফ্রি ফায়ার বা অন্য গেম চালু ও বন্ধ হলে অটোমেটিক বুঝতে এই অনুমতি প্রয়োজন।",
                isGranted = hasUsageStatsAccess(context),
                isRequired = true
            ),
            PermissionItem(
                key = PermissionKey.ACCESSIBILITY,
                titleEn = "Instant Game Space Watcher",
                titleBn = "অটো গেম স্পেস ওয়াচার (Accessibility)",
                descEn = "Recommended: starts Game Space & Sensi instantly when opening any game directly from home screen, even if ULTRA FPS is closed.",
                descBn = "রেকমেন্ডেড: অ্যাপ বন্ধ থাকলেও বা হোম স্ক্রিন থেকে সরাসরি গেম খুললে ~০.১ সেকেন্ডে অটো গেম স্পেস ও সেন্সি চালু করে।",
                isGranted = hasAccessibilityServiceEnabled(context),
                isRequired = false
            ),
            PermissionItem(
                key = PermissionKey.NOTIFICATIONS,
                titleEn = "Notifications",
                titleBn = "নোটিফিকেশন অনুমতি",
                descEn = "Shows active assistant controls and thermal safety alerts in Android 13+.",
                descBn = "অ্যাসিস্ট্যান্ট চালু রাখার সার্ভিস ও তাপমাত্রা সতর্কতা দেখাতে প্রয়োজন।",
                isGranted = hasNotificationPermission(context),
                isRequired = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                isSupportedOnDevice = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            ),
            PermissionItem(
                key = PermissionKey.BATTERY_OPTIMIZATION,
                titleEn = "Unrestricted Background",
                titleBn = "ব্যাটারি অপ্টিমাইজেশন ছাড় (ঐচ্ছিক)",
                descEn = "Prevents Android from closing the floating gaming HUD mid-match.",
                descBn = "ম্যাচ চলাকালীন সিস্টেম যেন ফ্লোটিং HUD বন্ধ না করে তার জন্য সহায়ক।",
                isGranted = isIgnoringBatteryOptimizations(context),
                isRequired = false
            ),
            PermissionItem(
                key = PermissionKey.DND_ACCESS,
                titleEn = "Do Not Disturb Access",
                titleBn = "ডু নট ডিস্টার্ব অ্যাক্সেস (অটো DND)",
                descEn = "Lets the single Boost ON switch silence calls & notifications automatically and restore them on OFF.",
                descBn = "এক সুইচে Boost ON করলে অটোমেটিক কল ও নোটিফিকেশন সাইলেন্ট করে এবং OFF করলে আগের অবস্থায় ফিরিয়ে দেয়।",
                isGranted = hasDndPolicyAccess(context),
                isRequired = false
            ),
            PermissionItem(
                key = PermissionKey.WRITE_SETTINGS,
                titleEn = "Modify System Settings (Refresh Rate)",
                titleBn = "সিস্টেম সেটিংস (রিফ্রেশ রেট অনুরোধ)",
                descEn = "Optional: lets Boost ON request peak_refresh_rate on supported phones and restore it safely on OFF.",
                descBn = "ঐচ্ছিক: সমর্থিত ফোনে Boost ON করলে হাই রিফ্রেশ রেট সেট করার চেষ্টা করে এবং OFF করলে ফিরিয়ে আনে।",
                isGranted = canWriteSystemSettings(context),
                isRequired = false
            ),
            PermissionItem(
                key = PermissionKey.INSTALL_PACKAGES,
                titleEn = "Install Verified Updates",
                titleBn = "আপডেট APK ইনস্টল অনুমতি (Phase 2)",
                descEn = "Needed only in Phase 2 when installing signed GitHub Releases APK updates.",
                descBn = "Phase 2-এ ভেরিফাইড GitHub Releases আপডেট APK ইনস্টল করতে লাগবে।",
                isGranted = canRequestPackageInstalls(context),
                isRequired = false,
                isSupportedOnDevice = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
            )
        )
    }

    fun openPermissionSettings(context: Context, key: PermissionKey) {
        val intent = when (key) {
            PermissionKey.OVERLAY -> Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            )
            PermissionKey.USAGE_ACCESS -> Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            PermissionKey.ACCESSIBILITY -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            PermissionKey.NOTIFICATIONS -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                }
            } else {
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:${context.packageName}")
                )
            }
            PermissionKey.BATTERY_OPTIMIZATION -> Intent(
                Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
            )
            PermissionKey.DND_ACCESS -> Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
            PermissionKey.WRITE_SETTINGS -> Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:${context.packageName}")
            )
            PermissionKey.INSTALL_PACKAGES -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                )
            } else {
                Intent(Settings.ACTION_SECURITY_SETTINGS)
            }
        }.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        runCatching { context.startActivity(intent) }.onFailure {
            val fallback = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            runCatching { context.startActivity(fallback) }
        }
    }

    fun openDisplaySettings(context: Context) {
        val intent = Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }.onFailure {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

    fun openBatterySaverSettings(context: Context) {
        val intent = Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }.onFailure {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

    fun openAppDetailsSettings(context: Context, packageName: String) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:$packageName")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun openDeveloperOptions(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }.onFailure {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_DEVICE_INFO_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }.onFailure {
                runCatching {
                    context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
        }
    }

    fun openPointerSpeedSettings(context: Context) {
        val intent = Intent("android.settings.POINTER_SPEED")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }.onFailure {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }.onFailure {
                openDeveloperOptions(context)
            }
        }
    }

    fun getMemoryInfo(context: Context): ActivityManager.MemoryInfo {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        return ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
    }
}
