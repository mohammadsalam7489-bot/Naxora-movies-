package com.example.data.network

import com.example.BuildConfig
import com.example.util.SimpleJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Locale
import java.util.concurrent.TimeUnit

data class AppReleaseUpdateInfo(
    val repoSlug: String,
    val tagName: String,
    val displayVersion: String,
    val title: String,
    val releaseNotes: String,
    val releasePageUrl: String,
    val apkDownloadUrl: String?,
    val apkFileName: String?,
    val apkSizeLabel: String?,
    val publishedAt: String,
    val isUpdateAvailable: Boolean
)

sealed interface AppUpdateCheckState {
    data object Idle : AppUpdateCheckState
    data object Checking : AppUpdateCheckState
    data class UpdateAvailable(val release: AppReleaseUpdateInfo) : AppUpdateCheckState
    data class UpToDate(val currentVersion: String, val latestTag: String?, val repoSlug: String) : AppUpdateCheckState
    data class NeedsRepoConfig(val currentVersion: String) : AppUpdateCheckState
    data class Error(val message: String) : AppUpdateCheckState
}

/**
 * Checks GitHub Releases (`releases/latest`) for newer APK builds triggered on `git push`
 * via `.github/workflows/android-release.yml`.
 */
object AppUpdateService {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    fun resolveEffectiveRepo(userSavedRepo: String?): String? {
        return normalizeGitHubRepo(userSavedRepo)
            ?: normalizeGitHubRepo(BuildConfig.GITHUB_REPO)
    }

    fun normalizeGitHubRepo(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isBlank()) return null
        val cleaned = trimmed
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removePrefix("https://www.github.com/")
            .removePrefix("http://www.github.com/")
            .removePrefix("github.com/")
            .removeSuffix(".git")
            .trim('/')
        val parts = cleaned.split('/').filter { it.isNotBlank() }
        if (parts.size < 2) return null
        val owner = parts[0]
        val repo = parts[1]
        val validSegment = Regex("^[A-Za-z0-9._-]+$")
        if (!validSegment.matches(owner) || !validSegment.matches(repo)) return null
        return "$owner/$repo"
    }

    /**
     * Parses tags such as `v1.0.14-20261220183000`, `v2.1.0`, or `1.0.3` into `[major, minor, patch]`.
     */
    fun parseVersionTuple(rawVersionOrTag: String): List<Int> {
        val beforeDash = rawVersionOrTag.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .substringBefore('+')
            .trim()
        val nums = Regex("\\d+").findAll(beforeDash)
            .mapNotNull { it.value.toIntOrNull() }
            .take(3)
            .toList()
        if (nums.isEmpty()) return listOf(0, 0, 0)
        return listOf(
            nums.getOrElse(0) { 0 },
            nums.getOrElse(1) { 0 },
            nums.getOrElse(2) { 0 }
        )
    }

    fun extractDisplayVersion(rawTag: String): String {
        val core = rawTag.trim().substringBefore('-').trim()
        return if (core.startsWith("v", ignoreCase = true)) core else "v$core"
    }

    fun isRemoteVersionNewer(
        remoteTag: String,
        installedVersionName: String,
        installedCiBuildNumber: Int = 0
    ): Boolean {
        val remote = parseVersionTuple(remoteTag)
        var local = parseVersionTuple(installedVersionName)
        if (installedCiBuildNumber > 0 && local == listOf(1, 0, 0)) {
            local = listOf(1, 0, installedCiBuildNumber)
        }
        for (i in 0..2) {
            if (remote[i] > local[i]) return true
            if (remote[i] < local[i]) return false
        }
        return false
    }

    suspend fun checkForGitHubUpdate(
        repoSlug: String?,
        installedVersionName: String = BuildConfig.VERSION_NAME,
        installedCiBuildNumber: Int = BuildConfig.CI_BUILD_NUMBER
    ): AppUpdateCheckState = withContext(Dispatchers.IO) {
        val normalizedRepo = resolveEffectiveRepo(repoSlug)
            ?: return@withContext AppUpdateCheckState.NeedsRepoConfig(currentVersion = "v$installedVersionName")

        try {
            val latestUrl = "https://api.github.com/repos/$normalizedRepo/releases/latest"
            val latestBody = fetchGitHubApiJson(latestUrl)
            val parsedInfo = if (latestBody != null) {
                parseReleaseObjectJson(
                    rawJson = latestBody,
                    repoSlug = normalizedRepo,
                    installedVersionName = installedVersionName,
                    installedCiBuildNumber = installedCiBuildNumber
                )
            } else {
                // Fallback to /releases?per_page=1 if latest isn't flagged yet
                val listUrl = "https://api.github.com/repos/$normalizedRepo/releases?per_page=1"
                val listBody = fetchGitHubApiJson(listUrl)
                if (listBody != null) {
                    parseFirstReleaseFromArrayJson(
                        rawJson = listBody,
                        repoSlug = normalizedRepo,
                        installedVersionName = installedVersionName,
                        installedCiBuildNumber = installedCiBuildNumber
                    )
                } else {
                    null
                }
            }

            if (parsedInfo == null) {
                return@withContext AppUpdateCheckState.Error(
                    "Koi published APK release abhi '$normalizedRepo' par nahi mili. GitHub push ke baad Action complete hone par check karein."
                )
            }

            if (parsedInfo.isUpdateAvailable) {
                AppUpdateCheckState.UpdateAvailable(parsedInfo)
            } else {
                AppUpdateCheckState.UpToDate(
                    currentVersion = "v$installedVersionName",
                    latestTag = parsedInfo.displayVersion,
                    repoSlug = normalizedRepo
                )
            }
        } catch (e: Exception) {
            AppUpdateCheckState.Error("Update check failed: ${e.message ?: "Network error"}")
        }
    }

    private fun fetchGitHubApiJson(url: String): String? {
        val req = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .header("User-Agent", "NaxoraMovies-Android-Updater/1.0")
            .get()
            .build()
        return client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            resp.body?.string()?.takeIf { it.isNotBlank() }
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseReleaseObjectJson(
        rawJson: String,
        repoSlug: String,
        installedVersionName: String,
        installedCiBuildNumber: Int = 0
    ): AppReleaseUpdateInfo? {
        val map = SimpleJson.parse(rawJson) as? Map<String, Any?> ?: return null
        return mapToReleaseInfo(map, repoSlug, installedVersionName, installedCiBuildNumber)
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseFirstReleaseFromArrayJson(
        rawJson: String,
        repoSlug: String,
        installedVersionName: String,
        installedCiBuildNumber: Int = 0
    ): AppReleaseUpdateInfo? {
        val list = SimpleJson.parse(rawJson) as? List<Any?> ?: return null
        val firstMap = list.firstOrNull() as? Map<String, Any?> ?: return null
        return mapToReleaseInfo(firstMap, repoSlug, installedVersionName, installedCiBuildNumber)
    }

    @Suppress("UNCHECKED_CAST")
    private fun mapToReleaseInfo(
        map: Map<String, Any?>,
        repoSlug: String,
        installedVersionName: String,
        installedCiBuildNumber: Int
    ): AppReleaseUpdateInfo? {
        val isDraft = map["draft"] as? Boolean ?: false
        if (isDraft) return null
        val tagName = (map["tag_name"] as? String)?.trim().orEmpty()
        if (tagName.isBlank()) return null

        val name = (map["name"] as? String)?.trim().orEmpty().ifBlank { "Naxora Movies $tagName" }
        val body = (map["body"] as? String)?.trim().orEmpty()
        val htmlUrl = (map["html_url"] as? String)?.trim().orEmpty()
            .ifBlank { "https://github.com/$repoSlug/releases/latest" }
        val publishedAt = (map["published_at"] as? String)?.trim().orEmpty().take(10)

        val assets = map["assets"] as? List<Any?> ?: emptyList()
        var apkUrl: String? = null
        var apkName: String? = null
        var apkSizeBytes = 0L

        for (entry in assets) {
            val asset = entry as? Map<String, Any?> ?: continue
            val aName = (asset["name"] as? String)?.trim().orEmpty()
            val dlUrl = (asset["browser_download_url"] as? String)?.trim().orEmpty()
            if (aName.endsWith(".apk", ignoreCase = true) && dlUrl.startsWith("https://", ignoreCase = true)) {
                apkUrl = dlUrl
                apkName = aName
                apkSizeBytes = (asset["size"] as? Number)?.toLong() ?: 0L
                break
            }
        }

        val apkSizeLabel = if (apkSizeBytes > 0L) {
            String.format(Locale.US, "%.1f MB", apkSizeBytes / (1024.0 * 1024.0))
        } else {
            null
        }

        val newer = isRemoteVersionNewer(
            remoteTag = tagName,
            installedVersionName = installedVersionName,
            installedCiBuildNumber = installedCiBuildNumber
        )

        return AppReleaseUpdateInfo(
            repoSlug = repoSlug,
            tagName = tagName,
            displayVersion = extractDisplayVersion(tagName),
            title = name,
            releaseNotes = body,
            releasePageUrl = htmlUrl,
            apkDownloadUrl = apkUrl,
            apkFileName = apkName,
            apkSizeLabel = apkSizeLabel,
            publishedAt = publishedAt,
            isUpdateAvailable = newer
        )
    }
}
