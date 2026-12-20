package com.example.data.network

import android.net.Uri
import com.example.model.CinemaPlayerLaunchData
import com.example.model.OnlineMovieSearchResult
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry
import com.example.model.StreamEpisodeItem
import com.example.model.StreamQualityVariant
import com.example.model.StreamSubtitleTrack
import com.example.util.SafeCinemaFilter
import com.example.util.SimpleJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

sealed interface OnlineMovieSearchState {
    data object Idle : OnlineMovieSearchState
    data class Loading(val query: String) : OnlineMovieSearchState
    data class Results(
        val query: String,
        val items: List<OnlineMovieSearchResult>
    ) : OnlineMovieSearchState
    data class Empty(val query: String, val message: String) : OnlineMovieSearchState
}

sealed interface StreamResolveResult {
    data class Ready(val launchData: CinemaPlayerLaunchData) : StreamResolveResult
    data class WebPortal(val message: String, val portalUrl: String) : StreamResolveResult
    data class Unavailable(val message: String, val fallbackUrl: String) : StreamResolveResult
}

internal data class ArchiveMovieDoc(
    val identifier: String,
    val title: String,
    val creator: String,
    val year: String,
    val description: String,
    val downloads: Int
)

internal data class ArchiveVideoFilePick(
    val downloadUrl: String,
    val sizeLabel: String?,
    val durationLabel: String?,
    val formatLabel: String,
    val heightPx: Int = 0,
    val rawSizeBytes: Long = 0L,
    val rawDurationSec: Long = 0L,
    val qualityLabel: String = "HD",
    val languageTag: String = "",
    val isLowBitrateDerivative: Boolean = false
)

internal data class ArchiveItemStreamsBundle(
    val episodes: List<StreamEpisodeItem>,
    val subtitles: List<StreamSubtitleTrack>
)

/**
 * Live legal Open-Cinema & Public Domain Movie Search + Stream Resolver powered by
 * Internet Archive (archive.org), direct video/HLS stream inspection, and official free movie portals.
 */
object OnlineMovieSearchService {

    private val posterLookup: MoviePosterLookupService by lazy {
        MoviePosterLookupService()
    }

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(14, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    fun isDirectVideoUrl(url: String): Boolean {
        val clean = url.trim().lowercase()
        if (!clean.startsWith("http://") && !clean.startsWith("https://")) return false
        if (clean.endsWith(".html") || clean.endsWith(".htm") || clean.endsWith(".php")) return false
        return clean.endsWith(".mp4") ||
            clean.endsWith(".mkv") ||
            clean.endsWith(".webm") ||
            clean.endsWith(".m3u8") ||
            ".mp4?" in clean ||
            ".mkv?" in clean ||
            ".webm?" in clean ||
            ".m3u8?" in clean ||
            "archive.org/download/" in clean ||
            "r2.dev/" in clean ||
            "video-downloads.googleusercontent.com/" in clean ||
            "googlevideo.com/videoplayback" in clean ||
            "mime=video" in clean
    }

    internal fun extractPlayableStreamUrlsFromHtml(html: String, baseUrl: String): List<String> {
        if (html.isBlank()) return emptyList()
        val found = LinkedHashSet<String>()
        val normalizedHtml = html
            .replace("\\/", "/")
            .replace("&amp;", "&")

        val directPattern = Regex(
            """https?://[^\s"'<>()\\]+?\.(?:mp4|mkv|webm|m3u8)(?:\?[^\s"'<>()\\]*)?""",
            RegexOption.IGNORE_CASE
        )
        directPattern.findAll(normalizedHtml).forEach { match ->
            val candidate = match.value.trimEnd(',', ';', '"', '\'')
            val lower = candidate.lowercase()
            if ("trailer" !in lower && ".jpg" !in lower && ".png" !in lower && ".svg" !in lower) {
                found += candidate
            }
        }

        val r2Pattern = Regex(
            """https?://(?:[a-z0-9-]+\.)*r2\.dev/[^\s"'<>()\\]+|https?://video-downloads\.googleusercontent\.com/[^\s"'<>()\\]+""",
            RegexOption.IGNORE_CASE
        )
        r2Pattern.findAll(normalizedHtml).forEach { match ->
            found += match.value.trimEnd(',', ';', '"', '\'')
        }

        // Also inspect <video src="..."> or <source src="..."> relative or absolute URLs
        val tagSrcPattern = Regex(
            """<(?:video|source)\b[^>]*\bsrc\s*=\s*["']([^"']+)["']""",
            RegexOption.IGNORE_CASE
        )
        tagSrcPattern.findAll(normalizedHtml).forEach { match ->
            val rawSrc = match.groupValues.getOrNull(1)?.trim().orEmpty()
            if (rawSrc.isNotBlank() && !rawSrc.startsWith("blob:", ignoreCase = true) && !rawSrc.startsWith("data:", ignoreCase = true)) {
                val resolved = runCatching {
                    java.net.URI(baseUrl).resolve(rawSrc).toString()
                }.getOrNull() ?: rawSrc
                if (resolved.startsWith("http", ignoreCase = true)) {
                    found += resolved
                }
            }
        }

        return found.toList()
    }

    fun buildArchiveMoviesSearchUrl(query: String): String {
        val clean = cleanMovieQuery(query).ifBlank { "hindi classic movie" }
        val encoded = URLEncoder.encode(clean, "UTF-8")
        return "https://archive.org/search?query=$encoded&and%5B%5D=mediatype%3A%22movies%22"
    }

    fun buildYoutubeOfficialFreeMovieUrl(query: String): String {
        val clean = cleanMovieQuery(query).ifBlank { "classic hindi" }
        val encoded = URLEncoder.encode("$clean full movie official", "UTF-8")
        return "https://www.youtube.com/results?search_query=$encoded"
    }

    fun buildPlexFreeSearchUrl(query: String): String {
        val clean = cleanMovieQuery(query).ifBlank { "classic movies" }
        val encoded = URLEncoder.encode(clean, "UTF-8")
        return "https://watch.plex.tv/search?q=$encoded"
    }

    suspend fun searchLegalMoviesOnline(query: String): OnlineMovieSearchState = withContext(Dispatchers.IO) {
        val cleaned = cleanMovieQuery(query)
        if (cleaned.length < 2) {
            return@withContext OnlineMovieSearchState.Idle
        }

        try {
            val safeTerm = cleaned.replace(Regex("[^\\p{L}\\p{N}\\s]"), " ").trim()
            if (safeTerm.length < 2) {
                return@withContext OnlineMovieSearchState.Empty(
                    query = query.trim(),
                    message = "Please enter a clearer movie name (e.g., Charade, Mayabazar, Awaara, Sherlock Holmes)."
                )
            }

            val lucene = "(title:($safeTerm) OR creator:($safeTerm) OR subject:($safeTerm) OR description:($safeTerm)) AND mediatype:(movies)"
            val encodedLucene = URLEncoder.encode(lucene, "UTF-8")
            val searchUrl = "https://archive.org/advancedsearch.php?q=$encodedLucene" +
                "&fl%5B%5D=identifier&fl%5B%5D=title&fl%5B%5D=creator&fl%5B%5D=year" +
                "&fl%5B%5D=description&fl%5B%5D=downloads&sort%5B%5D=downloads+desc" +
                "&rows=10&output=json"

            val rawDocs = fetchArchiveMovieDocs(searchUrl)
            // Filter out unsafe metadata or irrelevant title matches
            val docs = rawDocs.filter { doc ->
                SafeCinemaFilter.isFamilySafeMetadata(
                    title = doc.title,
                    description = doc.description,
                    subjects = doc.creator,
                    identifier = doc.identifier
                ) && SafeCinemaFilter.isRelevantTitleMatch(cleaned, doc.title)
            }

            if (docs.isEmpty()) {
                return@withContext OnlineMovieSearchState.Empty(
                    query = query.trim(),
                    message = "Internet Archive par \"$cleaned\" ke verified full-length aur family-safe results nahi mile. Neeche YouTube Official Free ya Archive web search try karein."
                )
            }

            val enriched = coroutineScope {
                docs.take(10).map { doc ->
                    async {
                        val filePick = fetchBestVideoFileForDoc(doc.identifier)
                        if (filePick == null) return@async null

                        // Ensure it's a real full-length movie using actual duration & size
                        val isFull = SafeCinemaFilter.isFullLengthMovie(
                            durationSec = filePick.rawDurationSec,
                            sizeBytes = filePick.rawSizeBytes,
                            fileNameOrTitle = "${doc.title} ${filePick.formatLabel}"
                        )
                        if (!isFull) return@async null

                        // Filter out ultra-poor < 300p micro derivatives if tiny size
                        if (filePick.heightPx in 1..280 && filePick.rawSizeBytes in 1L..95_000_000L) {
                            return@async null
                        }

                        // Resolve crisp external movie poster from internet (IMDb / Wikipedia / iTunes / DDG)
                        val resolvedPoster = try {
                            posterLookup.findCleanPosterForOnlineMovie(
                                rawTitle = doc.title,
                                releaseYear = doc.year,
                                searchQueryHint = cleaned
                            )
                        } catch (_: Exception) {
                            null
                        }

                        val isVerifiedExternal = !resolvedPoster.isNullOrBlank() &&
                            SafeCinemaFilter.isFamilySafeImageUrl(resolvedPoster)

                        val finalPoster = if (isVerifiedExternal) {
                            resolvedPoster!!
                        } else {
                            "https://archive.org/services/img/${doc.identifier}"
                        }

                        val inferredLang = filePick.languageTag.ifBlank {
                            detectExplicitLanguageTag("${doc.title} ${doc.description}") ?: ""
                        }

                        OnlineMovieSearchResult(
                            id = doc.identifier,
                            title = doc.title,
                            year = doc.year,
                            creatorOrDirector = doc.creator,
                            description = doc.description,
                            posterUrl = finalPoster,
                            archiveDetailsUrl = "https://archive.org/details/${doc.identifier}",
                            directMp4DownloadUrl = filePick.downloadUrl,
                            fileSizeLabel = filePick.sizeLabel,
                            durationLabel = filePick.durationLabel,
                            formatLabel = filePick.formatLabel,
                            downloadsCount = doc.downloads,
                            isExternalPosterVerified = isVerifiedExternal,
                            qualityLabel = filePick.qualityLabel,
                            languageTag = inferredLang
                        )
                    }
                }.awaitAll().filterNotNull()
            }

            if (enriched.isEmpty()) {
                return@withContext OnlineMovieSearchState.Empty(
                    query = query.trim(),
                    message = "No verified full-length HD movie prints matched \"$cleaned\"."
                )
            }

            val sorted = enriched.sortedByDescending { item ->
                val hdScore = when {
                    item.qualityLabel.contains("4K", ignoreCase = true) ||
                        item.qualityLabel.contains("2160", ignoreCase = true) ||
                        item.qualityLabel.contains("UHD", ignoreCase = true) -> 650_000
                    item.qualityLabel.contains("1080", ignoreCase = true) -> 400_000
                    item.qualityLabel.contains("720", ignoreCase = true) -> 280_000
                    item.qualityLabel.contains("480", ignoreCase = true) -> 120_000
                    item.qualityLabel.contains("512kb", ignoreCase = true) ||
                        item.qualityLabel.contains("Saver", ignoreCase = true) -> -150_000
                    else -> 80_000
                }
                (if (!item.directMp4DownloadUrl.isNullOrBlank()) 1_000_000 else 0) +
                    hdScore +
                    item.downloadsCount.coerceAtMost(500_000)
            }

            OnlineMovieSearchState.Results(query = query.trim(), items = sorted)
        } catch (_: Exception) {
            OnlineMovieSearchState.Empty(
                query = query.trim(),
                message = "Online search couldn't connect right now. Check internet or try free portals below."
            )
        }
    }

    /**
     * Looks up Hindi / dubbed or 4K UHD / 1080p prints for a movie title
     * when the active video stream only contains a single audio language or lower resolution.
     */
    suspend fun searchHindiOrAlternativeStreams(
        movieTitle: String,
        desiredLanguage: String = "Hindi",
        preferHd: Boolean = false,
        prefer4k: Boolean = false
    ): List<OnlineMovieSearchResult> = withContext(Dispatchers.IO) {
        val cleanBase = MoviePosterLookupService.normalizeOnlineMovieTitle(movieTitle)
            .ifBlank { cleanMovieQuery(movieTitle) }
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .trim()
        if (cleanBase.length < 2) return@withContext emptyList()

        val searchQuery = when {
            prefer4k -> "$cleanBase 4K 2160p UHD 1080p"
            preferHd -> "$cleanBase 1080p 720p HD"
            desiredLanguage.equals("English", ignoreCase = true) -> cleanBase
            else -> "$cleanBase $desiredLanguage"
        }

        return@withContext when (val state = searchLegalMoviesOnline(searchQuery)) {
            is OnlineMovieSearchState.Results -> state.items
            else -> emptyList()
        }
    }

    /**
     * Resolves an Archive.org movie/series item, direct R2/Google/MP4 stream URL, or web host portal
     * into playable multi-quality streams for the in-app Enhanced MX ExoPlayer — OR returns
     * StreamResolveResult.WebPortal so interactive host pages run inside our in-app stream-catcher
     * WebView without accidentally dumping downloads into the user's phone storage.
     */
    suspend fun resolveStreamForInAppPlayer(
        title: String,
        subtitleMeta: String,
        targetUrl: String,
        searchFallbackQuery: String = title
    ): StreamResolveResult = withContext(Dispatchers.IO) {
        val trimmedUrl = targetUrl.trim()
        val directLower = trimmedUrl.lowercase()

        // Case 0: Immediate direct video / HLS / R2 / Google Video Downloads stream
        if (isDirectVideoUrl(trimmedUrl)) {
            val archiveId = extractArchiveIdentifierFromUrl(trimmedUrl)
            if (!archiveId.isNullOrBlank()) {
                val bundle = fetchStreamsBundleForIdentifier(archiveId)
                if (bundle != null && bundle.episodes.isNotEmpty()) {
                    return@withContext StreamResolveResult.Ready(
                        CinemaPlayerLaunchData(
                            title = title,
                            subtitleMeta = subtitleMeta,
                            archiveDetailsUrl = "https://archive.org/details/$archiveId",
                            episodes = bundle.episodes,
                            subtitles = bundle.subtitles,
                            fallbackDirectUrl = trimmedUrl
                        )
                    )
                }
            }
            val variant = StreamQualityVariant(
                label = "HD Direct Stream",
                streamUrl = trimmedUrl,
                formatLabel = guessFormatFromUrl(trimmedUrl)
            )
            return@withContext StreamResolveResult.Ready(
                CinemaPlayerLaunchData(
                    title = title,
                    subtitleMeta = subtitleMeta,
                    archiveDetailsUrl = archiveId?.let { "https://archive.org/details/$it" } ?: trimmedUrl,
                    episodes = listOf(StreamEpisodeItem(index = 0, title = title, variants = listOf(variant))),
                    fallbackDirectUrl = trimmedUrl
                )
            )
        }

        // Case 1: Archive details URL -> /metadata/{id}/files
        val explicitId = extractArchiveIdentifierFromUrl(trimmedUrl)
        if (!explicitId.isNullOrBlank()) {
            val bundle = fetchStreamsBundleForIdentifier(explicitId)
            if (bundle != null && bundle.episodes.isNotEmpty()) {
                return@withContext StreamResolveResult.Ready(
                    CinemaPlayerLaunchData(
                        title = title,
                        subtitleMeta = subtitleMeta,
                        archiveDetailsUrl = "https://archive.org/details/$explicitId",
                        episodes = bundle.episodes,
                        subtitles = bundle.subtitles,
                        fallbackDirectUrl = trimmedUrl
                    )
                )
            }
        }

        // Case 2: Inspect external HTTP URL (follow redirects, check Content-Type or embedded HTML video tags)
        if (trimmedUrl.startsWith("http://", ignoreCase = true) || trimmedUrl.startsWith("https://", ignoreCase = true)) {
            val inspected = inspectExternalUrlForVideo(title, subtitleMeta, trimmedUrl)
            if (inspected != null) {
                return@withContext inspected
            }
        }

        // Case 3: Archive.org search fallback ONLY if URL is blank or already an Archive search link
        if (trimmedUrl.isBlank() || "archive.org" in directLower) {
            val cleanSearch = cleanMovieQuery(
                extractArchiveSearchQuery(trimmedUrl) ?: searchFallbackQuery.ifBlank { title }
            ).replace(Regex("[^\\p{L}\\p{N}\\s]"), " ").trim()

            if (cleanSearch.length >= 2) {
                try {
                    val lucene = "(title:($cleanSearch) OR creator:($cleanSearch) OR subject:($cleanSearch)) AND mediatype:(movies)"
                    val encodedLucene = URLEncoder.encode(lucene, "UTF-8")
                    val searchUrl = "https://archive.org/advancedsearch.php?q=$encodedLucene" +
                        "&fl%5B%5D=identifier&fl%5B%5D=title&fl%5B%5D=creator&fl%5B%5D=year" +
                        "&fl%5B%5D=description&fl%5B%5D=downloads&sort%5B%5D=downloads+desc" +
                        "&rows=5&output=json"
                    val docs = fetchArchiveMovieDocs(searchUrl)
                    for (doc in docs) {
                        val bundle = fetchStreamsBundleForIdentifier(doc.identifier)
                        if (bundle != null && bundle.episodes.isNotEmpty()) {
                            return@withContext StreamResolveResult.Ready(
                                CinemaPlayerLaunchData(
                                    title = title.ifBlank { doc.title },
                                    subtitleMeta = subtitleMeta.ifBlank { "${doc.year} • ${doc.creator}" },
                                    archiveDetailsUrl = "https://archive.org/details/${doc.identifier}",
                                    episodes = bundle.episodes,
                                    subtitles = bundle.subtitles,
                                    fallbackDirectUrl = "https://archive.org/details/${doc.identifier}"
                                )
                            )
                        }
                    }
                } catch (_: Exception) {
                    // Fall through
                }
            }
        }

        // Case 4: Interactive JS host page (transfer.it, filesdl, etc.) -> run in Smart In-App Stream Catcher
        if (trimmedUrl.startsWith("http://", ignoreCase = true) || trimmedUrl.startsWith("https://", ignoreCase = true)) {
            return@withContext StreamResolveResult.WebPortal(
                message = "Opening smart in-app player — any video stream or download link will play straight in Enhanced HD!",
                portalUrl = trimmedUrl
            )
        }

        StreamResolveResult.Unavailable(
            message = "Direct stream abhi available nahi hua — aap browser me open karke dekh sakte hain.",
            fallbackUrl = trimmedUrl
        )
    }

    private fun inspectExternalUrlForVideo(
        title: String,
        subtitleMeta: String,
        targetUrl: String
    ): StreamResolveResult? {
        return try {
            val req = Request.Builder()
                .url(targetUrl)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                )
                .header("Range", "bytes=0-131071")
                .get()
                .build()

            client.newCall(req).execute().use { resp ->
                val finalUrl = resp.request.url.toString()
                val contentType = resp.header("Content-Type")?.lowercase().orEmpty()
                val disposition = resp.header("Content-Disposition")?.lowercase().orEmpty()

                val isBinaryVideo = contentType.startsWith("video/") ||
                    "application/octet-stream" in contentType ||
                    "binary/octet-stream" in contentType ||
                    "mpegurl" in contentType ||
                    ".mp4" in disposition ||
                    ".mkv" in disposition ||
                    ".webm" in disposition ||
                    isDirectVideoUrl(finalUrl)

                if (resp.isSuccessful && isBinaryVideo && "text/html" !in contentType) {
                    val fmt = when {
                        ".mkv" in finalUrl.lowercase() || ".mkv" in disposition -> "MKV"
                        ".m3u8" in finalUrl.lowercase() || "mpegurl" in contentType -> "HLS"
                        ".webm" in finalUrl.lowercase() -> "WEBM"
                        else -> "MP4"
                    }
                    return StreamResolveResult.Ready(
                        CinemaPlayerLaunchData(
                            title = title,
                            subtitleMeta = subtitleMeta,
                            archiveDetailsUrl = targetUrl,
                            episodes = listOf(
                                StreamEpisodeItem(
                                    index = 0,
                                    title = title,
                                    variants = listOf(
                                        StreamQualityVariant(
                                            label = "HD Direct ($fmt)",
                                            streamUrl = finalUrl,
                                            formatLabel = fmt
                                        )
                                    )
                                )
                            ),
                            fallbackDirectUrl = targetUrl
                        )
                    )
                }

                if ("text/html" in contentType) {
                    val htmlSnippet = resp.body?.string()?.take(180_000).orEmpty()
                    val extracted = extractPlayableStreamUrlsFromHtml(htmlSnippet, finalUrl)
                    if (extracted.isNotEmpty()) {
                        val variants = extracted.take(6).mapIndexed { idx, streamUrl ->
                            val lowerUrl = streamUrl.lowercase()
                            val parsedHeight = Regex("(\\d{3,4})p").find(lowerUrl)?.groupValues?.getOrNull(1)?.toIntOrNull()
                                ?: if ("4k" in lowerUrl || "uhd" in lowerUrl) 2160 else 0
                            val q = when {
                                parsedHeight >= 2000 || "4k" in lowerUrl || "uhd" in lowerUrl -> "4K UHD"
                                parsedHeight > 0 -> "${parsedHeight}p"
                                idx == 0 -> "HD Stream"
                                else -> "Mirror ${idx + 1}"
                            }
                            StreamQualityVariant(
                                label = q,
                                streamUrl = streamUrl,
                                formatLabel = guessFormatFromUrl(streamUrl),
                                heightPx = parsedHeight
                            )
                        }
                        return StreamResolveResult.Ready(
                            CinemaPlayerLaunchData(
                                title = title,
                                subtitleMeta = subtitleMeta,
                                archiveDetailsUrl = finalUrl,
                                episodes = listOf(StreamEpisodeItem(index = 0, title = title, variants = variants)),
                                fallbackDirectUrl = targetUrl
                            )
                        )
                    }
                }
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchArchiveMovieDocs(url: String): List<ArchiveMovieDoc> {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "WebNexusCinema/1.0")
            .get()
            .build()
        return client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return emptyList()
            parseArchiveMovieSearchJson(resp.body?.string().orEmpty())
        }
    }

    private fun fetchBestVideoFileForDoc(identifier: String): ArchiveVideoFilePick? {
        return try {
            val req = Request.Builder()
                .url("https://archive.org/metadata/$identifier/files")
                .header("User-Agent", "WebNexusCinema/1.0")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                pickBestArchiveVideoFile(resp.body?.string().orEmpty(), identifier)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchStreamsBundleForIdentifier(identifier: String): ArchiveItemStreamsBundle? {
        return try {
            val req = Request.Builder()
                .url("https://archive.org/metadata/$identifier/files")
                .header("User-Agent", "WebNexusCinema/1.0")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                parseArchiveItemStreamsBundle(resp.body?.string().orEmpty(), identifier)
            }
        } catch (_: Exception) {
            null
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseArchiveItemStreamsBundle(rawFilesJson: String, identifier: String): ArchiveItemStreamsBundle? {
        return try {
            val root = SimpleJson.parse(rawFilesJson) as? Map<String, Any?> ?: return null
            val files = root["result"] as? List<Any?> ?: return null

            data class RawVideo(
                val name: String,
                val baseKey: String,
                val url: String,
                val format: String,
                val heightPx: Int,
                val sizeBytes: Long,
                val durationSec: Long,
                val isOriginal: Boolean,
                val languageTag: String?,
                val isLowBitrate: Boolean
            )

            val videos = mutableListOf<RawVideo>()
            val subtitles = mutableListOf<StreamSubtitleTrack>()

            files.forEach { entry ->
                val obj = entry as? Map<String, Any?> ?: return@forEach
                val name = (obj["name"] as? String)?.trim().orEmpty()
                if (name.isBlank()) return@forEach
                val lower = name.lowercase()
                val isPrivate = (obj["private"] as? String).equals("true", ignoreCase = true)
                if (isPrivate) return@forEach

                if (lower.endsWith(".vtt") || lower.endsWith(".srt")) {
                    val mime = if (lower.endsWith(".vtt")) "text/vtt" else "application/x-subrip"
                    val langHint = guessLanguageFromFilename(name)
                    subtitles += StreamSubtitleTrack(
                        label = "$langHint (${if (lower.endsWith(".vtt")) "VTT" else "SRT"})",
                        languageCode = langHint.take(2).lowercase(),
                        subtitleUrl = buildArchiveDownloadUrl(identifier, name),
                        mimeType = mime
                    )
                    return@forEach
                }

                val formatLabel = when {
                    lower.endsWith(".mp4") -> "MP4"
                    lower.endsWith(".mkv") -> "MKV"
                    lower.endsWith(".webm") -> "WEBM"
                    lower.endsWith(".ogv") -> "OGV"
                    else -> ""
                }
                if (formatLabel.isEmpty()) return@forEach

                val isTrailer = ("trailer" in lower || "sample" in lower || "preview" in lower) && "full" !in lower
                if (isTrailer && files.size > 3) return@forEach

                val heightPx = obj["height"]?.toString()?.toIntOrNull()
                    ?: Regex("(\\d{3,4})p").find(lower)?.groupValues?.getOrNull(1)?.toIntOrNull()
                    ?: if ("4k" in lower || "uhd" in lower) 2160 else 0
                val sizeBytes = obj["size"]?.toString()?.toLongOrNull() ?: 0L
                val lengthSec = parseDurationSeconds(obj["length"]?.toString())
                val isOriginal = (obj["source"] as? String).equals("original", ignoreCase = true)
                val baseKey = normalizeEpisodeGroupKey(name)
                val langTag = detectExplicitLanguageTag(name)
                val isLowBitrate = "_512kb" in lower || "_small" in lower || (heightPx in 1..380)

                videos += RawVideo(
                    name = name,
                    baseKey = baseKey,
                    url = buildArchiveDownloadUrl(identifier, name),
                    format = formatLabel,
                    heightPx = heightPx,
                    sizeBytes = sizeBytes,
                    durationSec = lengthSec,
                    isOriginal = isOriginal,
                    languageTag = langTag,
                    isLowBitrate = isLowBitrate
                )
            }

            if (videos.isEmpty()) return null

            // Group by base filename so derivatives and multi-language files become selectable variants of one item
            val grouped = videos.groupBy { it.baseKey }
            val episodes = grouped.entries
                .sortedBy { it.value.first().name.lowercase() }
                .mapIndexed { idx, (_, groupVideos) ->
                    val sortedVariants = groupVideos
                        .sortedWith(
                            compareBy<RawVideo> { it.isLowBitrate }
                                .thenByDescending { it.heightPx }
                                .thenByDescending { it.isOriginal }
                                .thenByDescending { it.format == "MP4" || it.format == "MKV" }
                                .thenByDescending { it.sizeBytes }
                        )
                        .distinctBy { "${it.heightPx}_${it.format}_${it.languageTag.orEmpty()}" }
                        .map { raw ->
                            val resLabel = when {
                                raw.heightPx >= 2000 -> "4K UHD"
                                raw.heightPx >= 1400 -> "2K QHD"
                                raw.heightPx >= 1000 -> "1080p HD"
                                raw.heightPx >= 700 -> "720p HD"
                                raw.heightPx >= 460 -> "480p SD"
                                raw.heightPx in 1..459 -> "${raw.heightPx}p Saver"
                                raw.isLowBitrate -> "Low (512kbps)"
                                raw.isOriginal -> "Original ${raw.format}"
                                else -> "${raw.format} Stream"
                            }
                            val finalLabel = if (!raw.languageTag.isNullOrBlank()) {
                                "$resLabel (${raw.languageTag})"
                            } else {
                                resLabel
                            }
                            StreamQualityVariant(
                                label = finalLabel,
                                streamUrl = raw.url,
                                formatLabel = raw.format,
                                sizeLabel = formatFileSize(raw.sizeBytes),
                                heightPx = raw.heightPx,
                                languageLabel = raw.languageTag
                            )
                        }

                    val longestDuration = groupVideos.maxOfOrNull { it.durationSec } ?: 0L
                    val cleanEpisodeName = groupVideos.first().name
                        .substringAfterLast('/')
                        .substringBeforeLast('.')
                        .replace('_', ' ')
                        .replace(Regex("\\s+"), " ")
                        .trim()
                        .ifBlank { "Part ${idx + 1}" }

                    StreamEpisodeItem(
                        index = idx,
                        title = cleanEpisodeName,
                        durationLabel = formatRuntime(longestDuration),
                        variants = sortedVariants
                    )
                }

            ArchiveItemStreamsBundle(
                episodes = episodes,
                subtitles = subtitles.distinctBy { it.subtitleUrl }
            )
        } catch (_: Exception) {
            null
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseArchiveMovieSearchJson(rawJson: String): List<ArchiveMovieDoc> {
        return try {
            val root = SimpleJson.parse(rawJson) as? Map<String, Any?> ?: return emptyList()
            val response = root["response"] as? Map<String, Any?> ?: return emptyList()
            val docs = response["docs"] as? List<Any?> ?: return emptyList()
            val seen = mutableSetOf<String>()

            docs.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val identifier = (obj["identifier"] as? String)?.trim().orEmpty()
                val title = when (val t = obj["title"]) {
                    is String -> t.trim()
                    is List<*> -> t.firstOrNull()?.toString()?.trim().orEmpty()
                    else -> ""
                }
                if (identifier.isBlank() || title.isBlank() || !seen.add(identifier)) return@mapNotNull null

                val creator = when (val c = obj["creator"]) {
                    is String -> c.trim()
                    is List<*> -> c.firstOrNull()?.toString()?.trim().orEmpty()
                    else -> ""
                }.ifBlank { "Public Domain Archive" }

                val year = obj["year"]?.toString()?.trim()
                    ?.take(4)
                    ?.takeIf { it.length == 4 && it.all(Char::isDigit) }
                    ?: "Classic"

                val rawDesc = when (val d = obj["description"]) {
                    is String -> d.trim()
                    is List<*> -> d.firstOrNull()?.toString()?.trim().orEmpty()
                    else -> ""
                }.replace(Regex("<[^>]+>"), " ")
                    .replace(Regex("\\s+"), " ")
                    .trim()
                    .take(150)

                val downloads = (obj["downloads"] as? Number)?.toInt() ?: 0

                ArchiveMovieDoc(
                    identifier = identifier,
                    title = title,
                    creator = creator,
                    year = year,
                    description = rawDesc.ifBlank { "Open-access public domain / archive film." },
                    downloads = downloads
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun pickBestArchiveVideoFile(rawFilesJson: String, identifier: String): ArchiveVideoFilePick? {
        return try {
            val root = SimpleJson.parse(rawFilesJson) as? Map<String, Any?> ?: return null
            val files = root["result"] as? List<Any?> ?: return null

            var bestName: String? = null
            var bestScore = Int.MIN_VALUE
            var bestSizeBytes = 0L
            var bestDurationSec = 0L
            var bestHeightPx = 0
            var bestFormat = "MP4"
            var bestIsLowBitrate = false

            files.forEach { entry ->
                val obj = entry as? Map<String, Any?> ?: return@forEach
                val name = (obj["name"] as? String)?.trim().orEmpty()
                if (name.isBlank()) return@forEach
                val lower = name.lowercase()
                val isPrivate = (obj["private"] as? String).equals("true", ignoreCase = true)
                if (isPrivate) return@forEach

                val (extScore, fmtLabel) = when {
                    lower.endsWith(".mp4") -> 100 to "MP4"
                    lower.endsWith(".mkv") -> 95 to "MKV"
                    lower.endsWith(".webm") -> 80 to "WEBM"
                    lower.endsWith(".ogv") -> 65 to "OGV"
                    else -> -1 to ""
                }
                if (extScore < 0) return@forEach

                val heightPx = obj["height"]?.toString()?.toIntOrNull()
                    ?: Regex("(\\d{3,4})p").find(lower)?.groupValues?.getOrNull(1)?.toIntOrNull()
                    ?: if ("4k" in lower || "uhd" in lower) 2160 else 0
                val sizeBytes = obj["size"]?.toString()?.toLongOrNull() ?: 0L
                val lengthSec = parseDurationSeconds(obj["length"]?.toString())
                val isTrailerOrSample = ("trailer" in lower || "sample" in lower || "preview" in lower) &&
                    "full" !in lower
                val isFeatureLength = lengthSec >= 1500L || sizeBytes >= 80_000_000L
                val isLowRes = "_512kb" in lower || "_small" in lower || (heightPx in 1..380)

                val resBonus = when {
                    heightPx >= 2000 -> 75
                    heightPx >= 1400 -> 60
                    heightPx >= 1000 -> 50
                    heightPx >= 700 -> 35
                    heightPx >= 480 -> 18
                    heightPx in 1..380 -> -35
                    else -> 0
                }
                val isOriginal = (obj["source"] as? String).equals("original", ignoreCase = true)

                val score = extScore +
                    resBonus +
                    (if (isFeatureLength) 35 else 0) +
                    (if (isOriginal) 25 else 0) -
                    (if ("_512kb" in lower) 65 else 0) -
                    (if (isTrailerOrSample) 60 else 0)

                if (score > bestScore) {
                    bestScore = score
                    bestName = name
                    bestSizeBytes = sizeBytes
                    bestDurationSec = lengthSec
                    bestHeightPx = heightPx
                    bestFormat = fmtLabel
                    bestIsLowBitrate = isLowRes
                }
            }

            val chosenName = bestName ?: return null
            val qLabel = when {
                bestHeightPx >= 2000 -> "4K UHD"
                bestHeightPx >= 1400 -> "2K QHD"
                bestHeightPx >= 1000 -> "1080p HD"
                bestHeightPx >= 700 -> "720p HD"
                bestHeightPx >= 460 -> "480p SD"
                bestHeightPx in 1..459 -> "${bestHeightPx}p Saver"
                bestIsLowBitrate -> "512kbps Low"
                else -> "HD $bestFormat"
            }

            ArchiveVideoFilePick(
                downloadUrl = buildArchiveDownloadUrl(identifier, chosenName),
                sizeLabel = formatFileSize(bestSizeBytes),
                durationLabel = formatRuntime(bestDurationSec),
                formatLabel = bestFormat,
                heightPx = bestHeightPx,
                rawSizeBytes = bestSizeBytes,
                rawDurationSec = bestDurationSec,
                qualityLabel = qLabel,
                languageTag = detectExplicitLanguageTag(chosenName).orEmpty(),
                isLowBitrateDerivative = bestIsLowBitrate
            )
        } catch (_: Exception) {
            null
        }
    }

    internal fun extractArchiveIdentifierFromUrl(url: String): String? {
        val detailsMatch = Regex("archive\\.org/(?:details|download)/([^/?#]+)", RegexOption.IGNORE_CASE)
            .find(url)
        return detailsMatch?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotBlank() }
    }

    private fun extractArchiveSearchQuery(url: String): String? {
        if (!url.contains("archive.org/search", ignoreCase = true)) return null
        return try {
            Uri.parse(url).getQueryParameter("query")
        } catch (_: Exception) {
            null
        }
    }

    private fun buildArchiveDownloadUrl(identifier: String, filePath: String): String {
        val encodedPath = filePath.split('/').joinToString("/") { segment ->
            URLEncoder.encode(segment, "UTF-8").replace("+", "%20")
        }
        return "https://archive.org/download/$identifier/$encodedPath"
    }

    private fun normalizeEpisodeGroupKey(name: String): String {
        return name.substringAfterLast('/')
            .substringBeforeLast('.')
            .lowercase()
            .replace(
                Regex("(_512kb|_ia|_archive|\\d{3,4}p|_hd|_sd|_hindi|_english|_tamil|_telugu|_malayalam|_bhojpuri|_dubbed|-hindi|-english|-dubbed)"),
                ""
            )
            .replace(Regex("[_\\-]+$"), "")
            .trim()
    }

    internal fun detectExplicitLanguageTag(raw: String): String? {
        val lower = " ${raw.lowercase()} "
        return when {
            Regex("(\\bhindi\\b|\\bhi_in\\b|_hindi|-hindi|dubbed)").containsMatchIn(lower) -> "Hindi"
            Regex("(\\btamil\\b|_tamil|-tamil)").containsMatchIn(lower) -> "Tamil"
            Regex("(\\btelugu\\b|_telugu|-telugu)").containsMatchIn(lower) -> "Telugu"
            Regex("(\\bmalayalam\\b|_malayalam|-malayalam)").containsMatchIn(lower) -> "Malayalam"
            Regex("(\\bbhojpuri\\b|_bhojpuri|-bhojpuri)").containsMatchIn(lower) -> "Bhojpuri"
            Regex("(\\benglish\\b|_english|-english|\\beng\\b)").containsMatchIn(lower) -> "English"
            Regex("(\\bspanish\\b|_spa|-spa)").containsMatchIn(lower) -> "Spanish"
            Regex("(\\bfrench\\b|_fre|-fre)").containsMatchIn(lower) -> "French"
            else -> null
        }
    }

    private fun guessLanguageFromFilename(name: String): String {
        val lower = name.lowercase()
        return when {
            "hi" in lower || "hindi" in lower -> "Hindi"
            "ta" in lower || "tamil" in lower -> "Tamil"
            "te" in lower || "telugu" in lower -> "Telugu"
            "es" in lower || "spa" in lower -> "Spanish"
            "fr" in lower -> "French"
            else -> "English"
        }
    }

    private fun guessFormatFromUrl(url: String): String {
        val lower = url.lowercase()
        return when {
            ".m3u8" in lower -> "HLS"
            ".mkv" in lower -> "MKV"
            ".webm" in lower -> "WEBM"
            ".ogv" in lower -> "OGV"
            else -> "MP4"
        }
    }

    internal fun cleanMovieQuery(raw: String): String {
        return raw.trim()
            .replace(Regex("\\s+"), " ")
            .take(80)
    }

    private fun parseDurationSeconds(raw: String?): Long {
        if (raw.isNullOrBlank()) return 0L
        val trimmed = raw.trim()
        if (":" in trimmed) {
            val parts = trimmed.split(":").mapNotNull { it.toDoubleOrNull()?.toLong() }
            return when (parts.size) {
                2 -> (parts[0] * 60L + parts[1]).coerceAtLeast(0L)
                3 -> (parts[0] * 3600L + parts[1] * 60L + parts[2]).coerceAtLeast(0L)
                else -> 0L
            }
        }
        return trimmed.toDoubleOrNull()?.toLong()?.coerceAtLeast(0L) ?: 0L
    }

    private fun formatFileSize(bytes: Long): String? {
        if (bytes <= 0L) return null
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1024.0) {
            String.format(java.util.Locale.US, "%.1f GB", mb / 1024.0)
        } else {
            String.format(java.util.Locale.US, "%.0f MB", mb.coerceAtLeast(1.0))
        }
    }

    private fun formatRuntime(seconds: Long): String? {
        if (seconds < 60L) return null
        val minsTotal = seconds / 60L
        val hrs = minsTotal / 60L
        val mins = minsTotal % 60L
        return if (hrs > 0L) "${hrs}h ${mins}m" else "${mins}m"
    }
}
