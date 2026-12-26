package com.example.engine

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.model.ReleaseConfig
import com.example.model.UpdateCheckState
import com.example.model.UpdateManifest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

object UpdateChecker {

    private val sha256Regex = Regex("^[a-fA-F0-9]{64}$")

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    fun isValidSha256Format(hex: String): Boolean = sha256Regex.matches(hex.trim())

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
                .header("User-Agent", "ULTRA-FPS-Android/${BuildConfig.VERSION_NAME}")
                .build()
            client.newCall(request).execute().use { response ->
                if (response.code == 404) {
                    // Fallback: inspect GitHub Releases API in case GitHub auto-renamed the uploaded
                    // asset (e.g. update-manifest.1.json) when editing a release.
                    val fallbackResult = tryGitHubApiManifestFallback(trimmed)
                    return@withContext fallbackResult ?: UpdateCheckState.NoReleasePublished(ReleaseConfig.GITHUB_RELEASES_URL)
                }
                if (!response.isSuccessful) {
                    return@withContext UpdateCheckState.Error(
                        messageEn = "GitHub Releases returned HTTP ${response.code}.",
                        messageBn = "GitHub Releases থেকে HTTP ${response.code} রেসপন্স এসেছে।"
                    )
                }
                val body = response.body?.string().orEmpty()
                parseAndValidateManifest(body, trimmed)
            }
        } catch (e: Exception) {
            UpdateCheckState.Error(
                messageEn = "Unable to check GitHub Releases: ${e.message ?: "Network error"}",
                messageBn = "GitHub Releases যাচাই করা যায়নি: ইন্টারনেট সংযোগ পরীক্ষা করুন।"
            )
        }
    }

    /**
     * Parses a release-manifest JSON payload and validates package identity, HTTPS URL, and SHA-256.
     */
    internal fun parseAndValidateManifest(body: String, sourceUrl: String): UpdateCheckState {
        val json = JSONObject(body)
        val manifest = UpdateManifest(
            packageName = json.optString("packageName").trim(),
            versionCode = json.optInt("versionCode", 0),
            versionName = json.optString("versionName").trim(),
            apkUrl = json.optString("apkUrl").trim(),
            sha256 = json.optString("sha256").trim(),
            releaseNotes = json.optString("releaseNotes").trim(),
            mandatory = json.optBoolean("mandatory", false),
            minSupportedVersion = json.optInt("minSupportedVersion", 1),
            releaseDate = json.optString("releaseDate").trim()
        )

        if (manifest.packageName != BuildConfig.APPLICATION_ID) {
            return UpdateCheckState.Error(
                messageEn = "Manifest rejected: packageName mismatch (${manifest.packageName}).",
                messageBn = "নিরাপত্তার কারণে ভিন্ন packageName প্রত্যাখ্যান করা হয়েছে।"
            )
        }

        return if (manifest.versionCode > BuildConfig.VERSION_CODE) {
            if (!manifest.apkUrl.startsWith("https://", ignoreCase = true)) {
                return UpdateCheckState.Error(
                    messageEn = "Rejected insecure non-HTTPS APK download URL.",
                    messageBn = "অনিরাপদ APK ডাউনলোড লিংক প্রত্যাখ্যান করা হয়েছে।"
                )
            }
            if (!isValidSha256Format(manifest.sha256)) {
                return UpdateCheckState.Error(
                    messageEn = "Rejected update: invalid or missing 64-char SHA-256 checksum.",
                    messageBn = "ভুল বা অনুপস্থিত SHA-256 চেকসাম এর কারণে আপডেট বাতিল করা হয়েছে।"
                )
            }
            UpdateCheckState.UpdateAvailable(manifest)
        } else {
            UpdateCheckState.UpToDate(System.currentTimeMillis(), sourceUrl)
        }
    }

    /**
     * Extracts the best manifest asset download URL from a GitHub latest-release API JSON payload.
     * Prefers exact 'update-manifest.json', then falls back to 'update-manifest*.json' (e.g. '.1.json').
     */
    internal fun extractManifestAssetUrlFromReleaseJson(releaseJson: String): Pair<String, String>? {
        val obj = JSONObject(releaseJson)
        val assets = obj.optJSONArray("assets") ?: return null
        var exact: Pair<String, String>? = null
        var renamed: Pair<String, String>? = null
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name").trim()
            val url = asset.optString("browser_download_url").trim()
            if (!url.startsWith("https://", ignoreCase = true)) continue
            if (name.equals("update-manifest.json", ignoreCase = true)) {
                exact = name to url
                break
            }
            if (renamed == null &&
                name.startsWith("update-manifest", ignoreCase = true) &&
                name.endsWith(".json", ignoreCase = true)
            ) {
                renamed = name to url
            }
        }
        return exact ?: renamed
    }

    private fun tryGitHubApiManifestFallback(originalUrl: String): UpdateCheckState? {
        if (!originalUrl.contains("github.com/${ReleaseConfig.GITHUB_OWNER}/${ReleaseConfig.GITHUB_REPO_NAME}", ignoreCase = true)) {
            return null
        }
        return runCatching {
            val apiReq = Request.Builder()
                .url("${ReleaseConfig.GITHUB_API_BASE}/releases/latest")
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "ULTRA-FPS-Android/${BuildConfig.VERSION_NAME}")
                .build()
            val (assetName, assetUrl) = client.newCall(apiReq).execute().use { apiResp ->
                if (!apiResp.isSuccessful) return@runCatching null
                val raw = apiResp.body?.string().orEmpty()
                val tagName = runCatching { JSONObject(raw).optString("tag_name") }.getOrDefault("")
                val match = extractManifestAssetUrlFromReleaseJson(raw)
                if (match == null) {
                    return@runCatching UpdateCheckState.Error(
                        messageEn = "Release ${tagName.ifBlank { "latest" }} exists, but 'update-manifest.json' asset is missing. Upload update-manifest.json in Attach binaries.",
                        messageBn = "রিলিজ ${tagName.ifBlank { "latest" }} পাওয়া গেছে, কিন্তু 'update-manifest.json' ফাইলটি নেই। Attach binaries বক্সে আপলোড করুন।"
                    )
                }
                match
            } ?: return@runCatching null

            // Fetch the discovered HTTPS manifest asset and apply full validation
            val manifestReq = Request.Builder()
                .url(assetUrl)
                .header("Accept", "application/json")
                .header("User-Agent", "ULTRA-FPS-Android/${BuildConfig.VERSION_NAME}")
                .build()
            client.newCall(manifestReq).execute().use { mResp ->
                if (!mResp.isSuccessful) {
                    return@runCatching UpdateCheckState.Error(
                        messageEn = "Found '$assetName' on GitHub Releases, but download failed (HTTP ${mResp.code}).",
                        messageBn = "GitHub রিলিজে '$assetName' পাওয়া গেছে, তবে পড়া যায়নি (HTTP ${mResp.code})।"
                    )
                }
                parseAndValidateManifest(mResp.body?.string().orEmpty(), assetUrl)
            }
        }.getOrNull()
    }

    suspend fun downloadAndVerifyApk(
        context: Context,
        manifest: UpdateManifest,
        onProgress: (progressPercent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit
    ): UpdateCheckState = withContext(Dispatchers.IO) {
        if (!manifest.apkUrl.startsWith("https://", ignoreCase = true)) {
            return@withContext UpdateCheckState.Error(
                messageEn = "Only HTTPS APK downloads are allowed.",
                messageBn = "শুধুমাত্র HTTPS APK ডাউনলোড অনুমোদিত।"
            )
        }
        if (!isValidSha256Format(manifest.sha256)) {
            return@withContext UpdateCheckState.Error(
                messageEn = "Missing valid SHA-256 checksum in manifest.",
                messageBn = "ম্যানিফেস্টে সঠিক SHA-256 চেকসাম পাওয়া যায়নি।"
            )
        }

        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        // Clean previous cached APK before starting new download
        updatesDir.listFiles()?.forEach { runCatching { it.delete() } }
        val targetFile = File(updatesDir, "ultra_fps_v${manifest.versionCode}.apk")

        try {
            val request = Request.Builder()
                .url(manifest.apkUrl)
                .header("User-Agent", "ULTRA-FPS-Android/${BuildConfig.VERSION_NAME}")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext UpdateCheckState.Error(
                        messageEn = "APK download failed (HTTP ${response.code}).",
                        messageBn = "APK ডাউনলোড ব্যর্থ হয়েছে (HTTP ${response.code})।"
                    )
                }
                val body = response.body ?: return@withContext UpdateCheckState.Error(
                    messageEn = "Empty APK download response.",
                    messageBn = "খালি APK ফাইল পাওয়া গেছে।"
                )
                val totalBytes = body.contentLength()
                var downloadedBytes = 0L
                var lastReportedPct = -1

                body.byteStream().use { input ->
                    FileOutputStream(targetFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            downloadedBytes += read
                            val pct = if (totalBytes > 0) {
                                ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            } else {
                                0
                            }
                            if (pct != lastReportedPct) {
                                lastReportedPct = pct
                                onProgress(pct, downloadedBytes, totalBytes)
                            }
                        }
                        output.flush()
                    }
                }
            }

            // Step 1: Verify SHA-256 checksum
            if (!verifySha256(targetFile, manifest.sha256)) {
                runCatching { targetFile.delete() }
                return@withContext UpdateCheckState.Error(
                    messageEn = "Security check failed: SHA-256 checksum mismatch! File deleted.",
                    messageBn = "নিরাপত্তা যাচাই ব্যর্থ: SHA-256 মিলেনি! ফাইলটি মুছে ফেলা হয়েছে।"
                )
            }

            // Step 2: Verify APK archive package identity matches this installed app
            val archiveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageArchiveInfo(
                    targetFile.absolutePath,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageArchiveInfo(targetFile.absolutePath, 0)
            }

            if (archiveInfo == null || archiveInfo.packageName != BuildConfig.APPLICATION_ID) {
                runCatching { targetFile.delete() }
                return@withContext UpdateCheckState.Error(
                    messageEn = "Security check failed: APK package identity mismatch! File deleted.",
                    messageBn = "নিরাপত্তা যাচাই ব্যর্থ: APK packageName মিলেনি! ফাইলটি মুছে ফেলা হয়েছে।"
                )
            }

            UpdateCheckState.ReadyToInstall(
                manifest = manifest,
                apkFilePath = targetFile.absolutePath,
                verifiedSha256 = manifest.sha256.lowercase()
            )
        } catch (e: Exception) {
            runCatching { targetFile.delete() }
            UpdateCheckState.Error(
                messageEn = "Download interrupted: ${e.message ?: "Network error"}",
                messageBn = "ডাউনলোড ব্যাহত হয়েছে: ইন্টারনেট পরীক্ষা করে আবার চেষ্টা করুন।"
            )
        }
    }

    fun verifySha256(file: File, expectedHex: String): Boolean {
        if (!file.exists() || expectedHex.isBlank()) return false
        val actual = computeSha256(file)
        return actual.equals(expectedHex.trim(), ignoreCase = true)
    }

    fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(16 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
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
