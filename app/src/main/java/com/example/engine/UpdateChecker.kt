package com.example.engine

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.model.UpdateCheckState
import com.example.model.UpdateManifest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

object UpdateChecker {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun checkForUpdates(manifestUrl: String): UpdateCheckState = withContext(Dispatchers.IO) {
        val trimmed = manifestUrl.trim()
        if (trimmed.isBlank()) {
            return@withContext UpdateCheckState.NotConfigured
        }
        if (!trimmed.startsWith("https://", ignoreCase = true)) {
            return@withContext UpdateCheckState.Error(
                messageEn = "Only secure HTTPS manifest URLs are allowed.",
                messageBn = "নিরাপত্তার জন্য শুধুমাত্র HTTPS লিংক ব্যবহার করা যাবে।"
            )
        }

        return@withContext try {
            val request = Request.Builder()
                .url(trimmed)
                .header("Accept", "application/json")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext UpdateCheckState.Error(
                        messageEn = "Server responded with HTTP ${response.code}",
                        messageBn = "সার্ভার থেকে HTTP ${response.code} রেসপন্স এসেছে"
                    )
                }
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val manifest = UpdateManifest(
                    packageName = json.optString("packageName"),
                    versionCode = json.optInt("versionCode", 0),
                    versionName = json.optString("versionName"),
                    apkUrl = json.optString("apkUrl"),
                    sha256 = json.optString("sha256"),
                    releaseNotes = json.optString("releaseNotes"),
                    mandatory = json.optBoolean("mandatory", false),
                    minSupportedVersion = json.optInt("minSupportedVersion", 1),
                    releaseDate = json.optString("releaseDate")
                )

                if (manifest.packageName.isNotBlank() && manifest.packageName != BuildConfig.APPLICATION_ID) {
                    return@withContext UpdateCheckState.Error(
                        messageEn = "Package mismatch rejected for security.",
                        messageBn = "নিরাপত্তার কারণে ভিন্ন packageName প্রত্যাখ্যান করা হয়েছে।"
                    )
                }

                if (manifest.versionCode > BuildConfig.VERSION_CODE && manifest.apkUrl.startsWith("https://")) {
                    UpdateCheckState.UpdateAvailable(manifest)
                } else {
                    UpdateCheckState.UpToDate(System.currentTimeMillis(), trimmed)
                }
            }
        } catch (e: Exception) {
            UpdateCheckState.Error(
                messageEn = "Unable to check updates: ${e.message ?: "Network error"}",
                messageBn = "আপডেট যাচাই করা যায়নি: ইন্টারনেট বা URL পরীক্ষা করুন।"
            )
        }
    }

    fun verifySha256(file: File, expectedHex: String): Boolean {
        if (!file.exists() || expectedHex.isBlank()) return false
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        val actual = digest.digest().joinToString("") { "%02x".format(it) }
        return actual.equals(expectedHex.trim(), ignoreCase = true)
    }

    fun buildInstallIntent(context: Context, apkFile: File): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${BuildConfig.APPLICATION_ID}.fileprovider",
            apkFile
        )
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}
