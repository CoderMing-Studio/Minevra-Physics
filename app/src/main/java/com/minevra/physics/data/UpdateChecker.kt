package com.minevra.physics.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val latestVersion: String,
    val releaseNotes: String,
    val directApkUrl: String,
    val releasePageUrl: String
)

object UpdateChecker {
    const val CURRENT_VERSION = "1.1.0"
    const val GITHUB_REPO_URL = "https://github.com/CoderMing-Studio/Minevra-Physics"
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/CoderMing-Studio/Minevra-Physics/releases/latest"

    suspend fun checkLatestRelease(): AppUpdateInfo? = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val url = URL(LATEST_RELEASE_API)
            conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 10_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "MinevraPhysics/$CURRENT_VERSION")
                setRequestProperty("Accept", "application/vnd.github.v3+json")
            }
            if (conn.responseCode !in 200..299) return@withContext null

            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val json = JSONObject(body)
            val tagName = json.optString("tag_name", "").trim()
            val latest = tagName.removePrefix("v").removePrefix("V").trim()
            if (latest.isEmpty() || !isNewerVersion(latest, CURRENT_VERSION)) {
                return@withContext null
            }

            val htmlUrl = json.optString("html_url", "$GITHUB_REPO_URL/releases/latest")
            var apkUrl = ""
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name", "")
                    val dl = asset.optString("browser_download_url", "")
                    if (name.endsWith(".apk", ignoreCase = true) && dl.isNotBlank()) {
                        apkUrl = dl
                        break
                    }
                }
            }

            val notes = json.optString("body", "").trim()
                .ifBlank { "Yeni Minevra Physics sürümü yayınlandı." }

            AppUpdateInfo(
                latestVersion = latest,
                releaseNotes = notes,
                directApkUrl = apkUrl.ifBlank { htmlUrl },
                releasePageUrl = htmlUrl
            )
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    fun isNewerVersion(remote: String, current: String): Boolean {
        val rParts = remote.split('.', '-').mapNotNull { it.toIntOrNull() }
        val cParts = current.split('.', '-').mapNotNull { it.toIntOrNull() }
        val maxLen = maxOf(rParts.size, cParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }
}
