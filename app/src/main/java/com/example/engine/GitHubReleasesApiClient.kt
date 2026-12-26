package com.example.engine

import com.example.BuildConfig
import com.example.model.GitHubReleaseItem
import com.example.model.GitHubWorkflowRun
import com.example.model.ReleaseConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GitHubReleasesApiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    data class DashboardPayload(
        val serverReachable: Boolean,
        val releases: List<GitHubReleaseItem>,
        val latestRun: GitHubWorkflowRun?,
        val errorMessage: String? = null
    )

    suspend fun fetchPublicStatus(): DashboardPayload = withContext(Dispatchers.IO) {
        try {
            val releasesReq = Request.Builder()
                .url("${ReleaseConfig.GITHUB_API_BASE}/releases?per_page=15")
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "ULTRA-FPS-Android/${BuildConfig.VERSION_NAME}")
                .build()

            val releases = client.newCall(releasesReq).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext DashboardPayload(
                        serverReachable = false,
                        releases = emptyList(),
                        latestRun = null,
                        errorMessage = "GitHub API returned HTTP ${resp.code}"
                    )
                }
                parseReleasesJson(resp.body?.string().orEmpty())
            }

            val runsReq = Request.Builder()
                .url("${ReleaseConfig.GITHUB_API_BASE}/actions/runs?per_page=1")
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "ULTRA-FPS-Android/${BuildConfig.VERSION_NAME}")
                .build()

            val latestRun = runCatching {
                client.newCall(runsReq).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    parseLatestWorkflowRun(resp.body?.string().orEmpty())
                }
            }.getOrNull()

            DashboardPayload(
                serverReachable = true,
                releases = releases,
                latestRun = latestRun
            )
        } catch (e: Exception) {
            DashboardPayload(
                serverReachable = false,
                releases = emptyList(),
                latestRun = null,
                errorMessage = e.message ?: "Unable to connect to GitHub API"
            )
        }
    }

    fun parseReleasesJson(rawJson: String): List<GitHubReleaseItem> {
        if (rawJson.isBlank()) return emptyList()
        val array = JSONArray(rawJson)
        val result = mutableListOf<GitHubReleaseItem>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val assets = obj.optJSONArray("assets") ?: JSONArray()
            var downloads = 0L
            var apkSizeBytes = 0L
            for (j in 0 until assets.length()) {
                val asset = assets.optJSONObject(j) ?: continue
                downloads += asset.optLong("download_count", 0L)
                val name = asset.optString("name")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkSizeBytes = asset.optLong("size", 0L)
                }
            }
            result.add(
                GitHubReleaseItem(
                    tagName = obj.optString("tag_name"),
                    name = obj.optString("name").ifBlank { obj.optString("tag_name") },
                    publishedAt = obj.optString("published_at").take(10),
                    isPrerelease = obj.optBoolean("prerelease", false),
                    totalDownloads = downloads,
                    apkSizeMb = apkSizeBytes / (1024.0 * 1024.0),
                    htmlUrl = obj.optString("html_url")
                )
            )
        }
        return result
    }

    fun parseLatestWorkflowRun(rawJson: String): GitHubWorkflowRun? {
        if (rawJson.isBlank()) return null
        val root = JSONObject(rawJson)
        val runs = root.optJSONArray("workflow_runs") ?: return null
        if (runs.length() == 0) return null
        val run = runs.optJSONObject(0) ?: return null
        return GitHubWorkflowRun(
            name = run.optString("name", "CI Build"),
            status = run.optString("status", "unknown"),
            conclusion = run.optString("conclusion").takeIf { it.isNotBlank() && it != "null" } ?: "in progress",
            branch = run.optString("head_branch", "main"),
            updatedAt = run.optString("updated_at").take(16).replace("T", " "),
            htmlUrl = run.optString("html_url")
        )
    }

    /**
     * Verifies an in-memory GitHub Personal Access Token strictly matches owner account.
     * Token is NEVER persisted to disk or embedded in the APK.
     */
    suspend fun verifyOwnerToken(token: String): Result<String> = withContext(Dispatchers.IO) {
        val clean = token.trim()
        if (clean.isBlank()) return@withContext Result.failure(IllegalArgumentException("Token is empty"))
        try {
            val req = Request.Builder()
                .url("https://api.github.com/user")
                .header("Authorization", "Bearer $clean")
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "ULTRA-FPS-Android/${BuildConfig.VERSION_NAME}")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("Auth failed (HTTP ${resp.code})"))
                }
                val login = JSONObject(resp.body?.string().orEmpty()).optString("login")
                if (!login.equals(ReleaseConfig.GITHUB_OWNER, ignoreCase = true)) {
                    return@withContext Result.failure(
                        SecurityException("Access denied: '@$login' is not repository owner '@${ReleaseConfig.GITHUB_OWNER}'.")
                    )
                }
                Result.success(login)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Triggers workflow_dispatch on release-apk.yml using the owner's in-memory token.
     */
    suspend fun triggerReleaseWorkflow(
        token: String,
        branch: String = "release",
        releaseNotes: String,
        mandatory: Boolean
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("ref", branch)
                put("inputs", JSONObject().apply {
                    put("release_notes", releaseNotes.ifBlank { "ULTRA FPS verified release build." })
                    put("mandatory", mandatory.toString())
                })
            }
            val body = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val req = Request.Builder()
                .url("${ReleaseConfig.GITHUB_API_BASE}/actions/workflows/release-apk.yml/dispatches")
                .header("Authorization", "Bearer ${token.trim()}")
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "ULTRA-FPS-Android/${BuildConfig.VERSION_NAME}")
                .post(body)
                .build()
            client.newCall(req).execute().use { resp ->
                if (resp.code == 204) {
                    Result.success("Release workflow dispatched on '$branch' branch!")
                } else {
                    Result.failure(IllegalStateException("GitHub responded HTTP ${resp.code}. Ensure workflow exists on default branch & token has 'actions:write' scope."))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
