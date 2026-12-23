package com.example.data.network

import android.net.Uri
import com.example.model.CinemaPlayerLaunchData
import com.example.model.OnlineMovieSearchResult
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry
import com.example.model.StreamEpisodeItem
import com.example.model.StreamQualityVariant
import com.example.model.StreamSubtitleTrack
import com.example.util.ExtractedPageLink
import com.example.util.SafeCinemaFilter
import com.example.util.SimpleJson
import com.example.util.WebAdAndRedirectShield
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
    data class WebPortal(
        val message: String,
        val portalUrl: String,
        val detectedLinks: List<ExtractedPageLink> = emptyList()
    ) : StreamResolveResult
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
            ("pixeldrain." in clean && "/api/file/" in clean) ||
            "video-downloads.googleusercontent.com/" in clean ||
            "googlevideo.com/videoplayback" in clean ||
            "mime=video" in clean
    }

    internal fun buildPixeldrainDirectApiUrl(url: String): String? {
        val match = Regex(
            """^https?://(pixeldrain\.(?:dev|com|net))/u/([A-Za-z0-9_-]+)(?:[/?#].*)?$""",
            RegexOption.IGNORE_CASE
        ).find(url.trim()) ?: return null
        val host = match.groupValues[1]
        val fileId = match.groupValues[2]
        return "https://$host/api/file/$fileId"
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

    fun buildArchiveHindiSearchUrl(query: String): String {
        val clean = cleanMovieQuery(query).ifBlank { "hindi movie" }
        val encoded = URLEncoder.encode("$clean hindi", "UTF-8")
        return "https://archive.org/search?query=$encoded&and%5B%5D=mediatype%3A%22movies%22"
    }

    fun buildYoutubeOfficialFreeMovieUrl(query: String): String {
        val clean = cleanMovieQuery(query).ifBlank { "classic hindi" }
        val encoded = URLEncoder.encode("$clean full movie hindi official", "UTF-8")
        return "https://www.youtube.com/results?search_query=$encoded"
    }

    fun buildDailymotionHindiSearchUrl(query: String): String {
        val clean = cleanMovieQuery(query).ifBlank { "hindi full movie" }
        val encoded = URLEncoder.encode("$clean hindi full movie", "UTF-8")
        return "https://www.dailymotion.com/search/$encoded/videos"
    }

    fun buildMxPlayerSearchUrl(query: String): String {
        val clean = cleanMovieQuery(query).ifBlank { "hindi movie" }
        val encoded = URLEncoder.encode(clean, "UTF-8")
        return "https://www.mxplayer.in/search?q=$encoded"
    }

    fun buildJustWatchIndiaUrl(query: String): String {
        val clean = cleanMovieQuery(query).ifBlank { "hindi movies" }
        val encoded = URLEncoder.encode(clean, "UTF-8")
        return "https://www.justwatch.com/in/search?q=$encoded"
    }

    fun buildPlexFreeSearchUrl(query: String): String {
        val clean = cleanMovieQuery(query).ifBlank { "classic movies" }
        val encoded = URLEncoder.encode(clean, "UTF-8")
        return "https://watch.plex.tv/search?q=$encoded"
    }

    internal data class ParsedQueryAndYear(val titleTerm: String, val yearHint: String?)

    internal fun splitQueryAndYear(raw: String): ParsedQueryAndYear {
        val clean = raw.replace(Regex("[^\\p{L}\\p{N}\\s]"), " ").replace(Regex("\\s+"), " ").trim()
        val yearMatch = Regex("""\b(19\d{2}|20\d{2})\b""").find(clean)
        val yearHint = yearMatch?.value
        val titleOnly = if (yearHint != null) {
            clean.replace(Regex("""\b${Regex.escape(yearHint)}\b"""), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
        } else {
            clean
        }
        return ParsedQueryAndYear(
            titleTerm = titleOnly.ifBlank { clean },
            yearHint = yearHint
        )
    }

    suspend fun searchLegalMoviesOnline(
        query: String,
        preferHindiOnly: Boolean = true
    ): OnlineMovieSearchState = withContext(Dispatchers.IO) {
        val cleaned = cleanMovieQuery(query)
        if (cleaned.length < 2) {
            return@withContext OnlineMovieSearchState.Idle
        }

        try {
            val parsed = splitQueryAndYear(cleaned)
            val safeTitle = parsed.titleTerm
            if (safeTitle.length < 2) {
                return@withContext OnlineMovieSearchState.Empty(
                    query = query.trim(),
                    message = "Please enter a clearer movie name (e.g., Madly 2016, Awaara, Drishyam)."
                )
            }

            val stripHindiSuffix = safeTitle
                .replace(Regex("""\b(hindi|dubbed|full|movie|film|hd|in|ki|movies)\b""", RegexOption.IGNORE_CASE), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
                .ifBlank { safeTitle }

            val yearClause = parsed.yearHint?.let { " OR year:($it)" }.orEmpty()
            val hindiLucene = "((title:($stripHindiSuffix) OR subject:($stripHindiSuffix) OR description:($stripHindiSuffix))$yearClause) AND (hindi OR dubbed OR bollywood OR language:(hin)) AND mediatype:(movies)"
            val generalLucene = "(title:($stripHindiSuffix) OR creator:($stripHindiSuffix) OR subject:($stripHindiSuffix) OR description:($stripHindiSuffix)) AND mediatype:(movies)"

            val archiveHindiUrl = "https://archive.org/advancedsearch.php?q=${URLEncoder.encode(hindiLucene, "UTF-8")}" +
                "&fl%5B%5D=identifier&fl%5B%5D=title&fl%5B%5D=creator&fl%5B%5D=year" +
                "&fl%5B%5D=description&fl%5B%5D=downloads&sort%5B%5D=downloads+desc" +
                "&rows=10&output=json"
            val archiveGeneralUrl = "https://archive.org/advancedsearch.php?q=${URLEncoder.encode(generalLucene, "UTF-8")}" +
                "&fl%5B%5D=identifier&fl%5B%5D=title&fl%5B%5D=creator&fl%5B%5D=year" +
                "&fl%5B%5D=description&fl%5B%5D=downloads&sort%5B%5D=downloads+desc" +
                "&rows=12&output=json"

            // Fetch Archive Hindi, Archive General, and Dailymotion Public API in parallel!
            val (archiveHindiDocs, archiveGeneralDocs, dailymotionResults) = coroutineScope {
                val hindiDef = async {
                    runCatching { fetchArchiveMovieDocs(archiveHindiUrl) }.getOrDefault(emptyList())
                }
                val generalDef = async {
                    runCatching { fetchArchiveMovieDocs(archiveGeneralUrl) }.getOrDefault(emptyList())
                }
                val dmDef = async {
                    runCatching {
                        fetchDailymotionFullMovies(
                            titleTerm = stripHindiSuffix,
                            yearHint = parsed.yearHint,
                            preferHindi = preferHindiOnly
                        )
                    }.getOrDefault(emptyList())
                }
                Triple(hindiDef.await(), generalDef.await(), dmDef.await())
            }

            // Merge & deduplicate Archive docs (Hindi hits first, exact year match boosted)
            val mergedDocs = (archiveHindiDocs + archiveGeneralDocs)
                .distinctBy { it.identifier }
                .filter { doc ->
                    SafeCinemaFilter.isFamilySafeMetadata(
                        title = doc.title,
                        description = doc.description,
                        subjects = doc.creator,
                        identifier = doc.identifier
                    ) && SafeCinemaFilter.isRelevantTitleMatch(stripHindiSuffix, doc.title)
                }
                .sortedByDescending { doc ->
                    val yearBonus = if (parsed.yearHint != null && doc.year.contains(parsed.yearHint)) 200_000 else 0
                    val hindiBonus = if (isHindiMetadata("${doc.title} ${doc.description} ${doc.identifier}")) 500_000 else 0
                    hindiBonus + yearBonus + doc.downloads.coerceAtMost(100_000)
                }

            val archiveEnriched = coroutineScope {
                mergedDocs.take(10).map { doc ->
                    async {
                        val filePick = fetchBestVideoFileForDoc(doc.identifier) ?: return@async null
                        val isFull = SafeCinemaFilter.isFullLengthMovie(
                            durationSec = filePick.rawDurationSec,
                            sizeBytes = filePick.rawSizeBytes,
                            fileNameOrTitle = "${doc.title} ${filePick.formatLabel}"
                        )
                        if (!isFull) return@async null
                        if (filePick.heightPx in 1..280 && filePick.rawSizeBytes in 1L..95_000_000L) {
                            return@async null
                        }

                        val resolvedPoster = runCatching {
                            posterLookup.findCleanPosterForOnlineMovie(
                                rawTitle = doc.title,
                                releaseYear = doc.year,
                                searchQueryHint = stripHindiSuffix
                            )
                        }.getOrNull()

                        val isVerifiedExternal = !resolvedPoster.isNullOrBlank() &&
                            SafeCinemaFilter.isFamilySafeImageUrl(resolvedPoster)

                        val finalPoster = if (isVerifiedExternal) {
                            resolvedPoster!!
                        } else {
                            "https://archive.org/services/img/${doc.identifier}"
                        }

                        val inferredLang = filePick.languageTag.ifBlank {
                            detectExplicitLanguageTag("${doc.title} ${doc.description} ${doc.identifier}") ?: ""
                        }
                        val hindiMatch = inferredLang.equals("Hindi", ignoreCase = true) ||
                            isHindiMetadata("${doc.title} ${doc.description} ${doc.identifier}")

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
                            languageTag = if (hindiMatch && inferredLang.isBlank()) "Hindi" else inferredLang,
                            sourceBadge = if (hindiMatch) "Archive Hindi" else "Archive HD",
                            isHindiMatch = hindiMatch
                        )
                    }
                }.awaitAll().filterNotNull()
            }

            val allMerged = (archiveEnriched + dailymotionResults).distinctBy { it.id }

            // Apply Hindi-first ranking; if Hindi Only is ON and strict Hindi hits exist, show ONLY Hindi hits first
            val filteredFinal = if (preferHindiOnly) {
                val strictHindi = allMerged.filter { it.isHindiMatch }
                if (strictHindi.isNotEmpty()) strictHindi else allMerged
            } else {
                allMerged
            }

            if (filteredFinal.isEmpty()) {
                return@withContext OnlineMovieSearchState.Empty(
                    query = query.trim(),
                    message = "\"$cleaned\" ke free direct streams Archive/Dailymotion par nahi mile. Neeche YouTube Official Hindi, MX Player Free, Dailymotion Hindi ya JustWatch IN se turant dhoondein!"
                )
            }

            val sorted = filteredFinal.sortedByDescending { item ->
                val hindiBoost = if (item.isHindiMatch) 2_000_000 else 0
                val directBoost = if (!item.directMp4DownloadUrl.isNullOrBlank()) 900_000 else 0
                val yearBoost = if (parsed.yearHint != null && item.year.contains(parsed.yearHint)) 350_000 else 0
                val hdScore = when {
                    item.qualityLabel.contains("4K", ignoreCase = true) ||
                        item.qualityLabel.contains("2160", ignoreCase = true) ||
                        item.qualityLabel.contains("UHD", ignoreCase = true) -> 500_000
                    item.qualityLabel.contains("1080", ignoreCase = true) -> 320_000
                    item.qualityLabel.contains("720", ignoreCase = true) -> 220_000
                    item.qualityLabel.contains("480", ignoreCase = true) -> 100_000
                    item.qualityLabel.contains("512kb", ignoreCase = true) ||
                        item.qualityLabel.contains("Saver", ignoreCase = true) -> -120_000
                    else -> 60_000
                }
                hindiBoost + directBoost + yearBoost + hdScore + item.downloadsCount.coerceAtMost(300_000)
            }

            OnlineMovieSearchState.Results(query = query.trim(), items = sorted)
        } catch (_: Exception) {
            OnlineMovieSearchState.Empty(
                query = query.trim(),
                message = "Online search couldn't connect right now. Check internet or try Hindi sources below."
            )
        }
    }

    private fun isHindiMetadata(raw: String): Boolean {
        val lower = raw.lowercase()
        return Regex("""\b(hindi|hin|dubbed|bollywood|dual audio|urdu)\b""").containsMatchIn(lower)
    }

    private fun fetchDailymotionFullMovies(
        titleTerm: String,
        yearHint: String?,
        preferHindi: Boolean
    ): List<OnlineMovieSearchResult> {
        val dmQuery = buildString {
            append(titleTerm)
            if (yearHint != null) append(" $yearHint")
            if (preferHindi) append(" hindi full movie") else append(" full movie")
        }
        val url = "https://api.dailymotion.com/videos" +
            "?search=${URLEncoder.encode(dmQuery, "UTF-8")}" +
            "&filters=long" +
            "&fields=id,title,thumbnail_url,url,duration,owner.screenname,language" +
            "&limit=8"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "NaxoraMovies/1.0")
            .get()
            .build()
        return client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return emptyList()
            parseDailymotionMoviesJson(resp.body?.string().orEmpty(), titleTerm, yearHint)
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseDailymotionMoviesJson(
        rawJson: String,
        titleTerm: String,
        yearHint: String? = null
    ): List<OnlineMovieSearchResult> {
        return try {
            val root = SimpleJson.parse(rawJson) as? Map<String, Any?> ?: return emptyList()
            val list = root["list"] as? List<Any?> ?: return emptyList()
            list.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val id = (obj["id"] as? String)?.trim().orEmpty()
                val title = (obj["title"] as? String)?.trim().orEmpty()
                val pageUrl = (obj["url"] as? String)?.trim().orEmpty()
                    .ifBlank { if (id.isNotBlank()) "https://www.dailymotion.com/video/$id" else "" }
                val thumb = (obj["thumbnail_url"] as? String)?.trim().orEmpty()
                val durationSec = (obj["duration"] as? Number)?.toLong() ?: 0L
                val owner = (obj["owner.screenname"] as? String)?.trim().orEmpty().ifBlank { "Dailymotion" }
                val apiLang = (obj["language"] as? String)?.trim().orEmpty().lowercase()

                if (id.isBlank() || title.isBlank() || !pageUrl.startsWith("https://")) return@mapNotNull null
                if (durationSec in 1L..1499L) return@mapNotNull null // Must be >= 25 min full feature
                if (!SafeCinemaFilter.isFamilySafeMetadata(title = title, creator = owner)) return@mapNotNull null
                if (!SafeCinemaFilter.isRelevantTitleMatch(titleTerm, title)) return@mapNotNull null

                val hindi = apiLang == "hi" || isHindiMetadata(title)
                val extractedYear = Regex("""\b(19\d{2}|20\d{2})\b""").find(title)?.value ?: yearHint.orEmpty()

                OnlineMovieSearchResult(
                    id = "dm_$id",
                    title = title,
                    year = extractedYear,
                    creatorOrDirector = owner,
                    description = "Watch free online via Dailymotion inside Naxora Ad-Shielded Player.",
                    posterUrl = thumb,
                    archiveDetailsUrl = pageUrl,
                    directMp4DownloadUrl = null,
                    fileSizeLabel = null,
                    durationLabel = formatRuntime(durationSec),
                    formatLabel = "WEB HD",
                    downloadsCount = 10_000,
                    isExternalPosterVerified = thumb.startsWith("https://"),
                    qualityLabel = "HD Stream",
                    languageTag = if (hindi) "Hindi" else apiLang.uppercase().take(3),
                    sourceBadge = if (hindi) "Dailymotion Hindi" else "Dailymotion",
                    isHindiMatch = hindi
                )
            }
        } catch (_: Exception) {
            emptyList()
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

    private data class HopFetchOutcome(
        val finalUrl: String,
        val directVideoFormat: String?,
        val htmlSnippet: String?,
        val directStreamUrls: List<String>,
        val candidateLinks: List<ExtractedPageLink>
    )

    private fun inspectExternalUrlForVideo(
        title: String,
        subtitleMeta: String,
        targetUrl: String
    ): StreamResolveResult? {
        val visited = mutableSetOf<String>()

        // Fast-path for Pixeldrain share URLs (/u/<id> -> /api/file/<id>) so they stream natively in ExoPlayer
        buildPixeldrainDirectApiUrl(targetUrl)?.let { pdApiUrl ->
            val pdOutcome = fetchHopOutcome(pdApiUrl, referer = targetUrl, visited = visited)
            if (pdOutcome != null) {
                buildReadyFromOutcome(title, subtitleMeta, targetUrl, pdOutcome)?.let { return it }
            }
        }

        val rootOutcome = fetchHopOutcome(targetUrl, referer = null, visited = visited) ?: return null

        buildReadyFromOutcome(title, subtitleMeta, targetUrl, rootOutcome)?.let { return it }

        val candidates = rootOutcome.candidateLinks
        val episodeRegex = Regex("""\b(ep(?:isode)?\s*\d+|part\s*\d+|s\d+e\d+)\b""", RegexOption.IGNORE_CASE)
        val episodeCandidates = candidates.filter { episodeRegex.containsMatchIn("${it.label} ${it.url}") }

        // Series / Multi-part page: resolve up to 6 episodes in 1-2 hops so all parts show inside the player
        if (episodeCandidates.size >= 2) {
            val resolvedEpisodes = mutableListOf<StreamEpisodeItem>()
            episodeCandidates.take(6).forEachIndexed { idx, epLink ->
                val epVariants = resolveUrlToDirectVariants(
                    startUrl = epLink.url,
                    referer = rootOutcome.finalUrl,
                    maxHops = 2,
                    visited = visited
                )
                if (epVariants.isNotEmpty()) {
                    resolvedEpisodes += StreamEpisodeItem(
                        index = resolvedEpisodes.size,
                        title = epLink.label.ifBlank { "Part ${idx + 1}" },
                        variants = epVariants
                    )
                }
            }
            if (resolvedEpisodes.isNotEmpty()) {
                return StreamResolveResult.Ready(
                    CinemaPlayerLaunchData(
                        title = title,
                        subtitleMeta = subtitleMeta,
                        archiveDetailsUrl = rootOutcome.finalUrl,
                        episodes = resolvedEpisodes,
                        fallbackDirectUrl = targetUrl
                    )
                )
            }
        }

        // Single Movie Redirect Hop (up to 3 safe hops with Referer header)
        val hopQueue = candidates
            .filterNot { WebAdAndRedirectShield.isAdOrMaliciousUrl(it.url) }
            .take(3)
        for (cand in hopQueue) {
            val variants = resolveUrlToDirectVariants(
                startUrl = cand.url,
                referer = rootOutcome.finalUrl,
                maxHops = 2,
                visited = visited
            )
            if (variants.isNotEmpty()) {
                return StreamResolveResult.Ready(
                    CinemaPlayerLaunchData(
                        title = title,
                        subtitleMeta = subtitleMeta,
                        archiveDetailsUrl = rootOutcome.finalUrl,
                        episodes = listOf(StreamEpisodeItem(index = 0, title = title, variants = variants)),
                        fallbackDirectUrl = targetUrl
                    )
                )
            }
        }

        // External host uses Cloudflare/JS challenge or button clicks: hand over already-parsed links to Shielded Web Catcher
        return StreamResolveResult.WebPortal(
            message = if (candidates.isNotEmpty()) {
                "Page scanned (${candidates.size} clean links ready, ads blocked)"
            } else {
                "Opening ad-shielded player — tap Play/Download inside page to stream in Enhanced HD!"
            },
            portalUrl = rootOutcome.finalUrl,
            detectedLinks = candidates
        )
    }

    private fun resolveUrlToDirectVariants(
        startUrl: String,
        referer: String?,
        maxHops: Int,
        visited: MutableSet<String>
    ): List<StreamQualityVariant> {
        if (isDirectVideoUrl(startUrl)) {
            return buildQualityVariantsFromUrls(listOf(startUrl))
        }
        var currentUrl = startUrl
        var currentReferer = referer
        repeat(maxHops.coerceIn(1, 3)) {
            val outcome = fetchHopOutcome(currentUrl, referer = currentReferer, visited = visited) ?: return emptyList()
            if (outcome.directVideoFormat != null) {
                return listOf(
                    StreamQualityVariant(
                        label = "HD Direct (${outcome.directVideoFormat})",
                        streamUrl = outcome.finalUrl,
                        formatLabel = outcome.directVideoFormat
                    )
                )
            }
            if (outcome.directStreamUrls.isNotEmpty()) {
                return buildQualityVariantsFromUrls(outcome.directStreamUrls)
            }
            val nextHop = outcome.candidateLinks.firstOrNull { cand ->
                cand.url !in visited && !WebAdAndRedirectShield.isAdOrMaliciousUrl(cand.url)
            } ?: return emptyList()
            if (nextHop.isDirectStream) {
                return buildQualityVariantsFromUrls(listOf(nextHop.url))
            }
            currentReferer = outcome.finalUrl
            currentUrl = nextHop.url
        }
        return emptyList()
    }

    private fun buildReadyFromOutcome(
        title: String,
        subtitleMeta: String,
        originUrl: String,
        outcome: HopFetchOutcome
    ): StreamResolveResult.Ready? {
        if (outcome.directVideoFormat != null) {
            return StreamResolveResult.Ready(
                CinemaPlayerLaunchData(
                    title = title,
                    subtitleMeta = subtitleMeta,
                    archiveDetailsUrl = originUrl,
                    episodes = listOf(
                        StreamEpisodeItem(
                            index = 0,
                            title = title,
                            variants = listOf(
                                StreamQualityVariant(
                                    label = "HD Direct (${outcome.directVideoFormat})",
                                    streamUrl = outcome.finalUrl,
                                    formatLabel = outcome.directVideoFormat
                                )
                            )
                        )
                    ),
                    fallbackDirectUrl = originUrl
                )
            )
        }
        if (outcome.directStreamUrls.isNotEmpty()) {
            return StreamResolveResult.Ready(
                CinemaPlayerLaunchData(
                    title = title,
                    subtitleMeta = subtitleMeta,
                    archiveDetailsUrl = outcome.finalUrl,
                    episodes = listOf(
                        StreamEpisodeItem(
                            index = 0,
                            title = title,
                            variants = buildQualityVariantsFromUrls(outcome.directStreamUrls)
                        )
                    ),
                    fallbackDirectUrl = originUrl
                )
            )
        }
        return null
    }

    private fun buildQualityVariantsFromUrls(urls: List<String>): List<StreamQualityVariant> {
        return urls.distinct().take(6).mapIndexed { idx, streamUrl ->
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
    }

    private fun fetchHopOutcome(
        targetUrl: String,
        referer: String?,
        visited: MutableSet<String>
    ): HopFetchOutcome? {
        if (!visited.add(targetUrl)) return null
        if (WebAdAndRedirectShield.isAdOrMaliciousUrl(targetUrl)) return null
        return try {
            val reqBuilder = Request.Builder()
                .url(targetUrl)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                )
                .header("Range", "bytes=0-131071")
                .get()
            if (!referer.isNullOrBlank()) {
                reqBuilder.header("Referer", referer)
            }

            client.newCall(reqBuilder.build()).execute().use { resp ->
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
                    return HopFetchOutcome(
                        finalUrl = finalUrl,
                        directVideoFormat = fmt,
                        htmlSnippet = null,
                        directStreamUrls = listOf(finalUrl),
                        candidateLinks = emptyList()
                    )
                }

                if ("text/html" in contentType) {
                    val htmlSnippet = resp.body?.string()?.take(200_000).orEmpty()
                    val directStreams = extractPlayableStreamUrlsFromHtml(htmlSnippet, finalUrl)
                    val metaOrJsRedirect = extractHtmlRedirectTarget(htmlSnippet, finalUrl)
                    val anchorCandidates = WebAdAndRedirectShield.extractCandidateLinksFromHtml(
                        html = htmlSnippet,
                        baseUrl = finalUrl,
                        isDirectVideoPredicate = ::isDirectVideoUrl
                    )
                    val mergedCandidates = buildList {
                        if (!metaOrJsRedirect.isNullOrBlank() &&
                            !WebAdAndRedirectShield.isAdOrMaliciousUrl(metaOrJsRedirect) &&
                            anchorCandidates.none { it.url == metaOrJsRedirect }
                        ) {
                            add(
                                ExtractedPageLink(
                                    label = "Direct Redirect",
                                    url = metaOrJsRedirect,
                                    isDirectStream = isDirectVideoUrl(metaOrJsRedirect)
                                )
                            )
                        }
                        addAll(anchorCandidates)
                    }
                    return HopFetchOutcome(
                        finalUrl = finalUrl,
                        directVideoFormat = null,
                        htmlSnippet = htmlSnippet,
                        directStreamUrls = directStreams,
                        candidateLinks = mergedCandidates
                    )
                }
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    internal fun extractHtmlRedirectTarget(html: String, baseUrl: String): String? {
        if (html.isBlank()) return null
        val metaRefresh = Regex(
            """<meta[^>]+http-equiv\s*=\s*["']?refresh["']?[^>]+content\s*=\s*["'][^"']*url=([^"'\s>]+)["']""",
            RegexOption.IGNORE_CASE
        ).find(html)?.groupValues?.getOrNull(1)?.trim()

        val jsLocation = Regex(
            """(?:window\.location(?:\.href)?|location\.replace)\s*(?:=|\()\s*["']([^"']+)["']""",
            RegexOption.IGNORE_CASE
        ).find(html)?.groupValues?.getOrNull(1)?.trim()

        val rawTarget = metaRefresh ?: jsLocation ?: return null
        val resolved = runCatching { java.net.URI(baseUrl).resolve(rawTarget).toString() }.getOrNull() ?: return null
        return resolved.takeIf { it.startsWith("http", ignoreCase = true) && !WebAdAndRedirectShield.isAdOrMaliciousUrl(it) }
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
