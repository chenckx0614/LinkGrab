package com.linkgrab.app.update

import android.util.Log
import com.linkgrab.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Checks for updates from Gitee releases.
 */
class UpdateChecker {

    companion object {
        private const val TAG = "UpdateChecker"
        private const val GITEE_API = "https://gitee.com/api/v5/repos/chenckx0614/LinkGrab/releases/latest"
        private const val GITEE_RELEASES_URL = "https://gitee.com/chenckx0614/LinkGrab/releases"
    }

    private val client = com.linkgrab.app.data.api.SharedHttp.newClient {
        connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
        readTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
    }

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Check for updates. Returns UpdateInfo if new version available, null if up-to-date.
     *
     * @param source 更新下载源："gitee"（默认）/ "github"。
     *   gitee 源不可达时仍回退 GitHub 兜底（国内网络对 GitHub 不稳，反之亦然）；
     *   用户明确选了 github 则只查 GitHub。
     */
    suspend fun checkForUpdate(source: String = "gitee"): UpdateResult = withContext(Dispatchers.IO) {
        try {
            val currentVersion = BuildConfig.VERSION_NAME
            Log.d(TAG, "Current version: $currentVersion (source=$source)")

            if (source == "github") {
                return@withContext tryGithubApi(currentVersion)
            }

            // Try Gitee API first, fallback to GitHub
            val result = tryGiteeApi(currentVersion)
            if (result != null) return@withContext result

            // Fallback: try GitHub API
            tryGithubApi(currentVersion)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Check failed: ${e.message}")
            UpdateResult.CheckFailed(error = e.message ?: "网络连接失败")
        }
    }

    private fun tryGiteeApi(currentVersion: String): UpdateResult? {
        return try {
            val request = Request.Builder()
                .url(GITEE_API)
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string() ?: return@use null

                if (response.code != 200) {
                    Log.d(TAG, "Gitee API returned ${response.code}")
                    return@use null
                }

                val release = json.decodeFromString<GiteeRelease>(body)
                val latestVersion = release.tag_name.removePrefix("v")

                // Skip if tag is not a valid version (e.g. "apk")
                if (!latestVersion.contains(".")) {
                    Log.d(TAG, "Gitee tag is not a version: ${release.tag_name}")
                    return@use null
                }

                val releaseNotes = release.body ?: ""
                Log.d(TAG, "Gitee latest: $latestVersion")

                if (isNewerVersion(latestVersion, currentVersion)) {
                    val apkUrl = release.assets
                        .firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }
                        ?.browser_download_url
                        ?: ""
                    UpdateResult.UpdateAvailable(
                        currentVersion = currentVersion,
                        latestVersion = latestVersion,
                        releaseNotes = releaseNotes,
                        htmlUrl = release.html_url ?: GITEE_RELEASES_URL,
                        apkDownloadUrl = apkUrl,
                    )
                } else {
                    UpdateResult.UpToDate(currentVersion = currentVersion)
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d(TAG, "Gitee API failed: ${e.message}")
            null
        }
    }

    private fun tryGithubApi(currentVersion: String): UpdateResult {
        val request = Request.Builder()
            .url("https://api.github.com/repos/chenckx0614/LinkGrab/releases/latest")
            .header("Accept", "application/json")
            .build()

        return client.newCall(request).execute().use { response ->
            val body = response.body?.string() ?: throw Exception("Empty response")

            if (response.code != 200) throw Exception("HTTP ${response.code}")

            val release = json.decodeFromString<GiteeRelease>(body)
            val latestVersion = release.tag_name.removePrefix("v")
            val releaseNotes = release.body ?: ""
            val htmlUrl = release.html_url ?: "https://github.com/chenckx0614/LinkGrab/releases"
            val apkUrl = release.assets
                .firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }
                ?.browser_download_url
                ?: ""

            Log.d(TAG, "GitHub latest: $latestVersion")

            if (isNewerVersion(latestVersion, currentVersion)) {
                UpdateResult.UpdateAvailable(
                    currentVersion = currentVersion,
                    latestVersion = latestVersion,
                    releaseNotes = releaseNotes,
                    htmlUrl = htmlUrl,
                    apkDownloadUrl = apkUrl,
                )
            } else {
                UpdateResult.UpToDate(currentVersion = currentVersion)
            }
        }
    }

    /**
     * Compare version strings (e.g. "1.2.1" vs "1.2.0").
     */
    private fun isNewerVersion(latest: String, current: String): Boolean {
        val latestParts = latest.split(".").map { it.toIntOrNull() ?: 0 }
        val currentParts = current.split(".").map { it.toIntOrNull() ?: 0 }

        val maxSize = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxSize) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }
}

@Serializable
data class GiteeRelease(
    val tag_name: String = "",
    val name: String = "",
    val body: String? = "",
    val html_url: String? = "",
    val published_at: String = "",
    val assets: List<GiteeReleaseAsset> = emptyList(),
)

@Serializable
data class GiteeReleaseAsset(
    val name: String = "",
    val browser_download_url: String = "",
    val size: Long = 0,
)

sealed class UpdateResult {
    data class UpdateAvailable(
        val currentVersion: String,
        val latestVersion: String,
        val releaseNotes: String,
        /**  release 页面，用于兜底打开浏览器 */
        val htmlUrl: String,
        /**  首个 .apk 资产的真实下载地址 */
        val apkDownloadUrl: String,
    ) : UpdateResult()

    data class UpToDate(val currentVersion: String) : UpdateResult()

    data class CheckFailed(val error: String) : UpdateResult()
}
