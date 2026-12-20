package com.example.data.network

import android.content.Context
import android.net.Uri
import androidx.media3.common.MimeTypes
import com.example.model.StreamSubtitleTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayInputStream
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import java.util.zip.ZipInputStream

/**
 * Fetches real .srt / .vtt subtitles online for a movie title so even English-only movie links
 * can immediately show Hindi subtitles or translate English subtitles to Hindi + Hindi Voice Assist.
 * Searches Internet Archive .srt/.vtt bundles and open YIFY Subtitles .zip/.srt tracks.
 */
object OnlineSubtitleSearchService {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(14, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    suspend fun searchAndDownloadSubtitlesOnline(
        context: Context,
        movieTitle: String
    ): List<StreamSubtitleTrack> = withContext(Dispatchers.IO) {
        val cleanTitle = cleanSubtitleSearchTitle(movieTitle)
        if (cleanTitle.length < 2) return@withContext emptyList()

        val foundTracks = mutableListOf<StreamSubtitleTrack>()

        // 1. Search YifySubtitles open index (returns small ~25KB .zip containing .srt)
        runCatching {
            val yifyTracks = searchYifySubtitles(context.applicationContext, cleanTitle)
            foundTracks += yifyTracks
        }

        // 2. Also check Internet Archive movie metadata for .srt / .vtt
        if (foundTracks.none { it.languageCode == "hi" }) {
            runCatching {
                val archiveState = OnlineMovieSearchService.searchLegalMoviesOnline(cleanTitle)
                if (archiveState is OnlineMovieSearchState.Results) {
                    val topUrl = archiveState.items.firstOrNull()?.archiveDetailsUrl
                    if (!topUrl.isNullOrBlank()) {
                        val resolved = OnlineMovieSearchService.resolveStreamForInAppPlayer(
                            title = cleanTitle,
                            subtitleMeta = "",
                            targetUrl = topUrl,
                            searchFallbackQuery = cleanTitle
                        )
                        if (resolved is StreamResolveResult.Ready) {
                            foundTracks += resolved.launchData.subtitles
                        }
                    }
                }
            }
        }

        foundTracks
            .distinctBy { it.subtitleUrl }
            .sortedBy { if (it.languageCode == "hi") 0 else 1 }
    }

    private fun searchYifySubtitles(context: Context, cleanTitle: String): List<StreamSubtitleTrack> {
        val encoded = URLEncoder.encode(cleanTitle, "UTF-8")
        val searchUrl = "https://yifysubtitles.ch/search?q=$encoded"
        val searchHtml = fetchString(searchUrl) ?: return emptyList()

        // Match movie page href="/movie-imdb/tt1234567"
        val movieHref = Regex("""href=["'](/movie-imdb/[^"']+)["']""", RegexOption.IGNORE_CASE)
            .find(searchHtml)?.groupValues?.getOrNull(1)
            ?: return emptyList()

        val moviePageUrl = "https://yifysubtitles.ch$movieHref"
        val movieHtml = fetchString(moviePageUrl) ?: return emptyList()

        // Find subtitle detail rows: prefer Hindi first, then English
        val subLinks = parseYifySubtitleCandidates(movieHtml)
        val results = mutableListOf<StreamSubtitleTrack>()

        val dir = File(context.cacheDir, "subtitles").apply { mkdirs() }
        subLinks.take(3).forEachIndexed { idx, cand ->
            val subDetailHtml = fetchString("https://yifysubtitles.ch${cand.detailHref}") ?: return@forEachIndexed
            val zipUrl = Regex("""https?://[^\s"'<>]+\.zip|/subtitle/[^\s"'<>]+\.zip""", RegexOption.IGNORE_CASE)
                .find(subDetailHtml)?.value
                ?: return@forEachIndexed
            val absoluteZipUrl = if (zipUrl.startsWith("http", ignoreCase = true)) {
                zipUrl
            } else {
                "https://yifysubtitles.ch$zipUrl"
            }

            val srtBytes = downloadAndExtractFirstSrtFromZip(absoluteZipUrl) ?: return@forEachIndexed
            val outFile = File(dir, "online_sub_${cand.langCode}_${System.currentTimeMillis()}_$idx.srt")
            outFile.writeBytes(srtBytes)

            results += StreamSubtitleTrack(
                label = "${cand.languageName} (Online SRT)",
                languageCode = cand.langCode,
                subtitleUrl = Uri.fromFile(outFile).toString(),
                mimeType = MimeTypes.APPLICATION_SUBRIP
            )
        }
        return results
    }

    internal data class YifySubCandidate(
        val languageName: String,
        val langCode: String,
        val detailHref: String
    )

    internal fun parseYifySubtitleCandidates(html: String): List<YifySubCandidate> {
        val candidates = mutableListOf<YifySubCandidate>()
        // Match rows containing Hindi or English and /subtitles/...
        val rowRegex = Regex("""<tr[^>]*>(.*?)</tr>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        rowRegex.findAll(html).forEach { rowMatch ->
            val row = rowMatch.groupValues[1]
            val lower = row.lowercase()
            val href = Regex("""href=["'](/subtitles/[^"']+)["']""", RegexOption.IGNORE_CASE)
                .find(row)?.groupValues?.getOrNull(1) ?: return@forEach

            when {
                "hindi" in lower -> candidates += YifySubCandidate("Hindi", "hi", href)
                "english" in lower -> candidates += YifySubCandidate("English", "en", href)
            }
        }
        return candidates
            .distinctBy { it.langCode to it.detailHref }
            .sortedBy { if (it.langCode == "hi") 0 else 1 }
    }

    private fun downloadAndExtractFirstSrtFromZip(zipUrl: String): ByteArray? {
        return try {
            val req = Request.Builder()
                .url(zipUrl)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 Chrome/126.0.0.0 Mobile Safari/537.36"
                )
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val rawZip = resp.body?.bytes() ?: return null
                ZipInputStream(ByteArrayInputStream(rawZip)).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        val nameLower = entry.name.lowercase()
                        if (!entry.isDirectory && (nameLower.endsWith(".srt") || nameLower.endsWith(".vtt"))) {
                            return zis.readBytes().takeIf { it.isNotEmpty() }
                        }
                        entry = zis.nextEntry
                    }
                    null
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchString(url: String): String? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 Chrome/126.0.0.0 Mobile Safari/537.36"
                )
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                resp.body?.string()?.take(250_000)
            }
        } catch (_: Exception) {
            null
        }
    }

    internal fun cleanSubtitleSearchTitle(raw: String): String {
        return MoviePosterLookupService.normalizeOnlineMovieTitle(raw)
            .replace(Regex("\\b(19|20)\\d{2}\\b"), "")
            .replace(Regex("\\b(hindi|english|dubbed|720p|1080p|480p|hd|season\\s*\\d+|s\\d+)\\b", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(60)
    }
}
