package com.example

import com.example.data.local.PremiumCatalogData
import com.example.data.network.MoviePosterLookupService
import com.example.data.network.OnlineMovieSearchService
import com.example.model.PremiumMediaCategory
import com.example.ui.components.buildShowcaseSlides
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WebNexusUnitTest {

    @Test
    fun `premium catalog contains 107 released titles and 37 locked upcoming Dec 2026 and Jan 2027 movies`() {
        val allItems = PremiumCatalogData.newReleases
        assertEquals(107 + 37, allItems.size)
        assertEquals(allItems.size, allItems.map { it.id }.toSet().size)
        assertTrue(allItems.all { it.features.isNotEmpty() })

        val released = allItems.filter { !it.isUpcoming }
        val upcoming = allItems.filter { it.isUpcoming }
        assertEquals(107, released.size)
        assertEquals(37, upcoming.size)
        assertTrue(released.all { it.directRedirectUrl.startsWith("https://") })
        assertTrue(released.any { it.isTrending })

        // Verify replaced and newly added December 23, 2026 links
        assertEquals(
            "https://transfer.it/t/hyzQrbpHVZxZ",
            released.first { it.id == "avengers_doomsday_2026" }.directRedirectUrl
        )
        assertEquals(
            "https://pub-7eeac0482e864410aecd740e265118b1.r2.dev/b02363871d4d74ef5a6bac5b183f91ff?token=1798029310",
            released.first { it.id == "hollywood_the_night_mother_returns_home_2026" }.directRedirectUrl
        )
        assertTrue(released.any { it.directRedirectUrl == "https://transfer.it/t/oADMTGx1ERhI" })
        assertTrue(released.any { it.directRedirectUrl == "https://gofile.io/d/HTWw9Zoo" })
        assertTrue(released.any { it.directRedirectUrl == "https://pixeldrain.dev/u/L8xdE2Xt" })
        assertTrue(released.any { it.directRedirectUrl == "https://pub-54e2a12be850445595650ffdfc80b76f.r2.dev/399df264c956ee93af3917ef926ece87?token=1798028531" })

        assertTrue(upcoming.all { it.directRedirectUrl.isBlank() })
        assertEquals(12, upcoming.count { it.upcomingReleaseDate.contains("Dec", ignoreCase = true) && it.upcomingReleaseDate.contains("2026") })
        assertEquals(25, upcoming.count { it.upcomingReleaseDate.contains("Jan", ignoreCase = true) && it.upcomingReleaseDate.contains("2027") })
        assertTrue(upcoming.any { it.category == PremiumMediaCategory.BOLLYWOOD })
        assertTrue(upcoming.any { it.category == PremiumMediaCategory.SOUTH })
        assertTrue(upcoming.any { it.category == PremiumMediaCategory.HOLLYWOOD })

        val slides = buildShowcaseSlides(allItems)
        assertTrue(slides.any { it.isTrending && !it.isUpcoming })
        assertTrue(slides.any { it.isUpcoming })
    }

    @Test
    fun `movie poster lookup normalizes titles, filters non-matching names, and extracts ddg tokens`() {
        assertEquals("Panchayat", MoviePosterLookupService.normalizeSearchTitle("Panchayat S05"))
        assertEquals("Drishyam 3", MoviePosterLookupService.normalizeSearchTitle("Drishyam 3 - The Conclusion"))
        assertEquals("Drishyam 3 The Conclusion", MoviePosterLookupService.normalizeFullTitle("Drishyam 3 - The Conclusion"))
        assertEquals("Street Fighter", MoviePosterLookupService.normalizeSearchTitle("Street Fighter 2026"))
        assertTrue(MoviePosterLookupService.isReasonableTitleMatch("Drishyam 3", "Drishyam 3 (2026 film)"))
        assertFalse(MoviePosterLookupService.isReasonableTitleMatch("Hope", "Arizona Desert"))
        assertEquals(
            "4-1234567890",
            MoviePosterLookupService.extractDuckDuckGoVqd("vqd=4-1234567890&amp;other=1")
        )
    }

    @Test
    fun `classic pre-2026 catalog has curated legal bollywood south hollywood and series merged into allCatalogMovies`() {
        val classics = PremiumCatalogData.classicMovies
        assertTrue("Expected at least 20 legal pre-2026 classic films & series", classics.size >= 20)
        assertTrue(classics.all { it.isClassicPublicDomain })
        assertTrue(classics.all { !it.isUpcoming })
        assertTrue(classics.all { (it.releaseYear.toIntOrNull() ?: 9999) < 2026 })
        assertTrue(classics.all { it.directRedirectUrl.startsWith("https://archive.org/") })

        assertTrue(classics.any { it.category == PremiumMediaCategory.BOLLYWOOD })
        assertTrue(classics.any { it.category == PremiumMediaCategory.SOUTH })
        assertTrue(classics.any { it.category == PremiumMediaCategory.HOLLYWOOD })
        assertTrue(classics.any { it.category == PremiumMediaCategory.SERIES })

        val allMovies = PremiumCatalogData.allCatalogMovies
        assertEquals(PremiumCatalogData.newReleases.size + classics.size, allMovies.size)
        assertEquals(allMovies.size, allMovies.map { it.id }.toSet().size)
    }

    @Test
    fun `online movie search parses archive metadata, picks feature mp4 over trailer, and extracts stream bundles`() {
        val searchJson = """
            {
              "response": {
                "docs": [
                  {
                    "identifier": "awaara_1951_classic",
                    "title": ["Awaara (1951)"],
                    "creator": "Raj Kapoor",
                    "year": "1951",
                    "description": "<p>Classic <b>Hindi</b> drama by Raj Kapoor.</p>",
                    "downloads": 84210
                  }
                ]
              }
            }
        """.trimIndent()
        val docs = OnlineMovieSearchService.parseArchiveMovieSearchJson(searchJson)
        assertEquals(1, docs.size)
        val doc = docs.first()
        assertEquals("awaara_1951_classic", doc.identifier)
        assertEquals("Awaara (1951)", doc.title)

        val filesJson = """
            {
              "result": [
                { "name": "awaara_trailer.mp4", "size": "12000000", "length": "120" },
                { "name": "Awaara 1951 Full Movie.mp4", "source": "original", "size": "786432000", "length": "02:50:00" }
              ]
            }
        """.trimIndent()
        val pick = OnlineMovieSearchService.pickBestArchiveVideoFile(filesJson, doc.identifier)
        assertTrue(pick != null)
        assertEquals(
            "https://archive.org/download/awaara_1951_classic/Awaara%201951%20Full%20Movie.mp4",
            pick!!.downloadUrl
        )
    }

    @Test
    fun `netflix recommendation engine computes dynamic match score, top 10, similar titles, and kids mode filter`() {
        val catalog = PremiumCatalogData.allCatalogMovies
        val target = catalog.first { !it.isUpcoming }

        val top10Movies = com.example.util.NetflixRecommendationEngine.buildTop10(catalog, seriesOnly = false)
        assertEquals(10, top10Movies.size)
        assertTrue(top10Movies.none { it.isUpcoming })

        val top10Series = com.example.util.NetflixRecommendationEngine.buildTop10(catalog, seriesOnly = true)
        assertTrue(top10Series.isNotEmpty())
        assertTrue(top10Series.all { it.category == PremiumMediaCategory.SERIES })

        val similar = com.example.util.NetflixRecommendationEngine.findSimilarMovies(target, catalog, limit = 6)
        assertEquals(6, similar.size)
        assertTrue(similar.none { it.id == target.id })

        val lovedScore = com.example.util.NetflixRecommendationEngine.computeMatchPercent(
            movie = target,
            allMovies = catalog,
            ratings = mapOf(target.id to com.example.model.TitleRating.DOUBLE_THUMBS_UP),
            myListIds = emptySet(),
            continueWatching = emptyList()
        )
        assertEquals(99, lovedScore)

        val kidsCatalog = com.example.util.NetflixRecommendationEngine.filterForProfile(catalog, isKidsMode = true)
        assertTrue(kidsCatalog.size < catalog.size)

        val progressEntry = com.example.data.local.ContinueWatchingEntry(
            id = "test",
            title = "Test",
            subtitle = "2026",
            targetUrl = "https://example.com/v.mp4",
            posterUrl = null,
            isPlayableInApp = true,
            lastWatchedAtMs = 1L,
            positionMs = 50_000L,
            durationMs = 100_000L
        )
        assertEquals(0.5f, progressEntry.progressFraction, 0.01f)
    }

    @Test
    fun `picture enhance presets and direct stream extraction behave accurately`() {
        val original = com.example.ui.player.PictureEnhanceSettings(
            presetName = com.example.ui.player.PictureEnhancePreset.ORIGINAL.label,
            sharpness = com.example.ui.player.PictureEnhancePreset.ORIGINAL.sharpness,
            contrast = com.example.ui.player.PictureEnhancePreset.ORIGINAL.contrast,
            vibrance = com.example.ui.player.PictureEnhancePreset.ORIGINAL.vibrance,
            shadowLift = com.example.ui.player.PictureEnhancePreset.ORIGINAL.shadowLift,
            warmth = com.example.ui.player.PictureEnhancePreset.ORIGINAL.warmth
        )
        assertFalse(original.isEnhanced)

        val defaultAiHdr = com.example.ui.player.PictureEnhanceSettings()
        assertTrue(defaultAiHdr.isEnhanced)
        assertTrue(defaultAiHdr.sharpness > 0.5f)
        assertEquals("AI Vivid HD", defaultAiHdr.presetName)

        assertTrue(OnlineMovieSearchService.isDirectVideoUrl("https://pub-12345.r2.dev/movie/stream_720p"))
        assertTrue(OnlineMovieSearchService.isDirectVideoUrl("https://video-downloads.googleusercontent.com/AG6m1234"))
        assertTrue(OnlineMovieSearchService.isDirectVideoUrl("https://cdn.example.com/film.mp4?token=abc"))
        assertTrue(OnlineMovieSearchService.isDirectVideoUrl("https://cdn.example.com/master.m3u8"))
        assertTrue(OnlineMovieSearchService.isDirectVideoUrl("https://pixeldrain.dev/api/file/KWn3tppN"))
        assertEquals(
            "https://pixeldrain.dev/api/file/KWn3tppN",
            OnlineMovieSearchService.buildPixeldrainDirectApiUrl("https://pixeldrain.dev/u/KWn3tppN")
        )
        assertFalse(OnlineMovieSearchService.isDirectVideoUrl("https://transfer.it/t/abc123.html"))

        val sampleHtml = """
            <html><body>
            <video controls>
                <source src="https://cdn.example.com/movies/dhoom_1080p.mp4" type="video/mp4">
            </video>
            <script>var stream = "https://pub-999.r2.dev/hd/movie_file";</script>
            </body></html>
        """.trimIndent()
        val extracted = OnlineMovieSearchService.extractPlayableStreamUrlsFromHtml(sampleHtml, "https://example.com/watch")
        assertTrue(extracted.any { it.contains("dhoom_1080p.mp4") })
        assertTrue(extracted.any { it.contains("r2.dev/hd/movie_file") })
    }

    @Test
    fun `data saver helper chooses low bitrate variant, hindi priority, and estimates hourly net usage`() {
        val variants = listOf(
            com.example.model.StreamQualityVariant(
                label = "1080p HD (English)",
                streamUrl = "https://example.com/1080_en.mp4",
                heightPx = 1080,
                sizeLabel = "1.8 GB",
                languageLabel = "English"
            ),
            com.example.model.StreamQualityVariant(
                label = "360p Data Saver",
                streamUrl = "https://example.com/360_en.mp4",
                heightPx = 360,
                sizeLabel = "210 MB",
                languageLabel = "English"
            ),
            com.example.model.StreamQualityVariant(
                label = "480p Hindi Dub",
                streamUrl = "https://example.com/480_hi.mp4",
                heightPx = 480,
                sizeLabel = "390 MB",
                languageLabel = "Hindi"
            )
        )

        // Prefers Hindi + low-data 480p over heavy 1080p English
        val saverIdx = com.example.util.NetworkDataSaverHelper.selectOptimalVariantIndex(
            variants = variants,
            preferDataSaver = true,
            preferHindi = true
        )
        assertEquals(2, saverIdx)

        // Without Hindi variant, strictly picks 360p Data Saver
        val noHindiSaverIdx = com.example.util.NetworkDataSaverHelper.selectOptimalVariantIndex(
            variants = variants.take(2),
            preferDataSaver = true,
            preferHindi = true
        )
        assertEquals(1, noHindiSaverIdx)

        val hourly = com.example.util.NetworkDataSaverHelper.estimateHourlyDataLabel(450_000)
        assertTrue(hourly.contains("MB/hr"))

        assertTrue(
            com.example.util.NetworkDataSaverHelper.shouldUseLowDataCap(
                mode = com.example.util.DataSaverMode.ALWAYS_SAVER,
                net = com.example.util.NetworkStatusInfo(true, false, 50_000, false, "Wi-Fi Fast")
            )
        )
        assertFalse(
            com.example.util.NetworkDataSaverHelper.shouldUseLowDataCap(
                mode = com.example.util.DataSaverMode.ALWAYS_HD,
                net = com.example.util.NetworkStatusInfo(true, true, 1200, true, "Slow Mobile Data")
            )
        )
    }

    @Test
    fun `hindi subtitle helper cleans markup, detects devanagari, and parses online subtitle candidates`() {
        assertEquals(
            "Hello my friend!",
            com.example.util.HindiSubtitleDubEngine.cleanSubtitleMarkup("{\\an8}<i>Hello</i>   my friend!")
        )
        assertTrue(com.example.util.HindiSubtitleDubEngine.containsDevanagari("नमस्ते दोस्त"))
        assertFalse(com.example.util.HindiSubtitleDubEngine.containsDevanagari("Hello world"))

        assertEquals(
            "Dhoom 3",
            com.example.data.network.OnlineSubtitleSearchService.cleanSubtitleSearchTitle("Dhoom 3 (2013) 720p Hindi Dubbed")
        )

        val sampleYifyHtml = """
            <table>
              <tr><td>English</td><td><a href="/subtitles/dhoom-3-english-123">Download</a></td></tr>
              <tr><td>Hindi</td><td><a href="/subtitles/dhoom-3-hindi-456">Download</a></td></tr>
            </table>
        """.trimIndent()
        val parsed = com.example.data.network.OnlineSubtitleSearchService.parseYifySubtitleCandidates(sampleYifyHtml)
        assertEquals(2, parsed.size)
        assertEquals("hi", parsed.first().langCode)
        assertEquals("en", parsed.last().langCode)
    }

    @Test
    fun `unlimited 5g 4k mode picks 2160p uhd variant, uncapped estimate, and recognizes 5g fast net`() {
        val variants = listOf(
            com.example.model.StreamQualityVariant(
                label = "720p HD",
                streamUrl = "https://example.com/720.mp4",
                heightPx = 720,
                sizeLabel = "650 MB"
            ),
            com.example.model.StreamQualityVariant(
                label = "1080p Full HD",
                streamUrl = "https://example.com/1080.mp4",
                heightPx = 1080,
                sizeLabel = "1.8 GB"
            ),
            com.example.model.StreamQualityVariant(
                label = "4K UHD",
                streamUrl = "https://example.com/2160_4k.mp4",
                heightPx = 2160,
                sizeLabel = "4.8 GB"
            )
        )

        val uhdIdx = com.example.util.NetworkDataSaverHelper.selectOptimalVariantIndex(
            variants = variants,
            preferDataSaver = false,
            preferHindi = true,
            preferUhd4k = true
        )
        assertEquals(2, uhdIdx)

        val fast5gNet = com.example.util.NetworkStatusInfo(
            isConnected = true,
            isMeteredCellular = true,
            estimatedDownstreamKbps = 85_000,
            isSlowNetwork = false,
            label = "5G Fast Net",
            isUltraFast5gOrWifi = true
        )
        assertFalse(
            com.example.util.NetworkDataSaverHelper.shouldUseLowDataCap(
                mode = com.example.util.DataSaverMode.AUTO,
                net = fast5gNet
            )
        )
        assertFalse(
            com.example.util.NetworkDataSaverHelper.shouldUseLowDataCap(
                mode = com.example.util.DataSaverMode.UNLIMITED_4K,
                net = fast5gNet
            )
        )
        val uhdEstimate = com.example.util.NetworkDataSaverHelper.estimateHourlyDataLabel(
            bitrateBps = Int.MAX_VALUE,
            is4kMode = true
        )
        assertTrue(uhdEstimate.contains("4K"))
    }

    @Test
    fun `hinglish naturalizer, character voice detection, and lip sync pacing behave accurately`() {
        val hinglish = com.example.util.HindiSubtitleDubEngine.naturalizeToHinglish(
            "कृपया प्रतीक्षा करें, यह एक असंभव समस्या है। धन्यवाद!"
        )
        assertTrue(hinglish.contains("Please"))
        assertTrue(hinglish.contains("Wait करो"))
        assertTrue(hinglish.contains("Impossible"))
        assertTrue(hinglish.contains("Problem"))
        assertTrue(hinglish.contains("Thank you"))

        assertEquals(
            "Wait करो",
            com.example.util.HindiSubtitleDubEngine.stripSpeakerTagsForSpeech("[Sarah]: Wait करो")
        )

        assertEquals(
            com.example.util.DubCharacterVoice.FEMALE,
            com.example.util.HindiSubtitleDubEngine.detectCharacterFromCue(
                rawEnglishLine = "Sarah: I am coming right now!",
                translatedLine = "मैं अभी आ रही हूँ!",
                previousVoice = com.example.util.DubCharacterVoice.MALE
            )
        )
        assertEquals(
            com.example.util.DubCharacterVoice.KID_BOY,
            com.example.util.HindiSubtitleDubEngine.detectCharacterFromCue(
                rawEnglishLine = "[Little Boy]: Look at that car!",
                translatedLine = "वो कार देखो!",
                previousVoice = com.example.util.DubCharacterVoice.MALE
            )
        )
        assertEquals(
            com.example.util.DubCharacterVoice.ELDER_MAN,
            com.example.util.HindiSubtitleDubEngine.detectCharacterFromCue(
                rawEnglishLine = "Grandpa: Be careful, son.",
                translatedLine = "Careful रहो, बेटा।",
                previousVoice = com.example.util.DubCharacterVoice.FEMALE
            )
        )
        assertEquals(
            com.example.util.DubCharacterVoice.ELDER_WOMAN,
            com.example.util.HindiSubtitleDubEngine.detectCharacterFromCue(
                rawEnglishLine = "[Old Lady]: Where did they go?",
                translatedLine = "वे कहाँ गए?",
                previousVoice = com.example.util.DubCharacterVoice.MALE
            )
        )

        // Multi-line dialogue with short turn & breath pause builds distinct plans with pauses
        val plans = com.example.util.HindiSubtitleDubEngine.buildSpokenSegmentPlans(
            rawLines = listOf("John: Wait a second...", "Sarah: No problem!"),
            spokenLines = listOf("John: प्रतीक्षा करें...", "Sarah: कोई समस्या नहीं!"),
            characterOverride = com.example.util.DubCharacterVoice.AUTO_DETECT,
            syncPacing = com.example.util.DubSyncPacing.LIP_SYNC,
            languageStyle = com.example.util.DubLanguageStyle.HINGLISH,
            previousVoice = com.example.util.DubCharacterVoice.FEMALE
        )
        assertEquals(2, plans.size)
        assertEquals(com.example.util.DubCharacterVoice.MALE, plans[0].character)
        assertEquals(com.example.util.DubCharacterVoice.FEMALE, plans[1].character)
        assertTrue(plans[0].pauseAfterMs > 0L)
        assertTrue(plans[1].pitch > plans[0].pitch)
        assertTrue(plans[0].text.contains("Wait करो"))
        assertTrue(plans[1].text.contains("No problem"))
    }

    @Test
    fun `web ad shield blocks ad domains and apk hijacks while extracting series episodes cleanly`() {
        // Blocks malicious / ad / popup / betting / apk URLs
        assertTrue(com.example.util.WebAdAndRedirectShield.isAdOrMaliciousUrl("https://cdn.popads.net/pop.js"))
        assertTrue(com.example.util.WebAdAndRedirectShield.isAdOrMaliciousUrl("https://googleads.g.doubleclick.net/pagead"))
        assertTrue(com.example.util.WebAdAndRedirectShield.isAdOrMaliciousUrl("https://promo.1xbet-mirror.com/bonus"))
        assertTrue(com.example.util.WebAdAndRedirectShield.isAdOrMaliciousUrl("https://badhost.xyz/installer.apk?v=1"))
        assertTrue(com.example.util.WebAdAndRedirectShield.isAdOrMaliciousUrl("intent://launch#Intent;end"))

        // Allows legitimate streaming / movie host URLs
        assertFalse(com.example.util.WebAdAndRedirectShield.isAdOrMaliciousUrl("https://filmyzilla108.com/movies/123"))
        assertFalse(com.example.util.WebAdAndRedirectShield.isAdOrMaliciousUrl("https://pub-12345.r2.dev/stream/film.mp4"))
        assertFalse(com.example.util.WebAdAndRedirectShield.isAdOrMaliciousUrl("https://new8.filesdl.top/cloud/abc"))

        // Navigation guard allows same-domain and trusted cloud hops, blocks sudden off-site ad redirects
        assertTrue(
            com.example.util.WebAdAndRedirectShield.shouldAllowNavigation(
                currentPageUrl = "https://filmyzilla108.com/series/panchayat",
                targetUrl = "https://new8.filesdl.top/cloud/ep1",
                isDirectVideo = false
            )
        )
        assertFalse(
            com.example.util.WebAdAndRedirectShield.shouldAllowNavigation(
                currentPageUrl = "https://filmyzilla108.com/series/panchayat",
                targetUrl = "https://random-scam-offer.biz/spin-wheel",
                isDirectVideo = false
            )
        )

        // Extracts Series Episodes & Direct Links while ignoring Home/Login/Ads
        val seriesHtml = """
            <html><body>
              <a href="/home">Home</a>
              <a href="https://doubleclick.net/clk">Ad Banner</a>
              <a href="/cloud/ep1-page">Episode 1 (720p)</a>
              <a href="https://pub-999.r2.dev/ep2_1080p.mp4">Episode 2 Direct</a>
              <a href="/server/fast-mirror">Server 1 Download</a>
            </body></html>
        """.trimIndent()
        val extracted = com.example.util.WebAdAndRedirectShield.extractCandidateLinksFromHtml(
            html = seriesHtml,
            baseUrl = "https://filmyzilla108.com/show/1",
            isDirectVideoPredicate = OnlineMovieSearchService::isDirectVideoUrl
        )
        assertEquals(3, extracted.size)
        assertTrue(extracted.first().isDirectStream)
        assertTrue(extracted.any { it.label.contains("Episode 1") })
        assertTrue(extracted.any { it.url == "https://filmyzilla108.com/server/fast-mirror" })

        val redirectHtml = """
            <html><head>
              <meta http-equiv="refresh" content="0;url=https://new6.filesdl.top/cloud/final-hop">
            </head></html>
        """.trimIndent()
        assertEquals(
            "https://new6.filesdl.top/cloud/final-hop",
            OnlineMovieSearchService.extractHtmlRedirectTarget(redirectHtml, "https://linkmake.in/view/123")
        )
    }

    @Test
    fun `github app update checker parses repo urls, compares ci build tags, and extracts apk release asset`() {
        assertEquals(
            "mdsalam/naxora-movies",
            com.example.data.network.AppUpdateService.normalizeGitHubRepo("https://github.com/mdsalam/naxora-movies.git")
        )
        assertEquals(
            "mdsalam/naxora-movies",
            com.example.data.network.AppUpdateService.normalizeGitHubRepo("mdsalam/naxora-movies")
        )
        assertEquals(null, com.example.data.network.AppUpdateService.normalizeGitHubRepo("not-a-repo"))

        assertTrue(
            com.example.data.network.AppUpdateService.isRemoteVersionNewer(
                remoteTag = "v1.0.15-20261220190000",
                installedVersionName = "1.0.14",
                installedCiBuildNumber = 14
            )
        )
        assertFalse(
            com.example.data.network.AppUpdateService.isRemoteVersionNewer(
                remoteTag = "v1.0.14-20261220190000",
                installedVersionName = "1.0.14",
                installedCiBuildNumber = 14
            )
        )
        assertTrue(
            com.example.data.network.AppUpdateService.isRemoteVersionNewer(
                remoteTag = "v2.0.0",
                installedVersionName = "1.0.99",
                installedCiBuildNumber = 99
            )
        )

        val releaseJson = """
            {
              "tag_name": "v1.0.15-20261220190000",
              "name": "Naxora Movies v1.0.15",
              "body": "Added Ad-Shield + Auto Update Alert",
              "html_url": "https://github.com/mdsalam/naxora-movies/releases/tag/v1.0.15-20261220190000",
              "published_at": "2026-12-20T19:00:00Z",
              "draft": false,
              "assets": [
                {
                  "name": "NaxoraMovies-v1.0.15-20261220190000.apk",
                  "size": 24117248,
                  "browser_download_url": "https://github.com/mdsalam/naxora-movies/releases/download/v1.0.15/NaxoraMovies.apk"
                }
              ]
            }
        """.trimIndent()
        val parsed = com.example.data.network.AppUpdateService.parseReleaseObjectJson(
            rawJson = releaseJson,
            repoSlug = "mdsalam/naxora-movies",
            installedVersionName = "1.0.14",
            installedCiBuildNumber = 14
        )
        assertTrue(parsed != null)
        assertTrue(parsed!!.isUpdateAvailable)
        assertEquals("v1.0.15", parsed.displayVersion)
        assertEquals(
            "https://github.com/mdsalam/naxora-movies/releases/download/v1.0.15/NaxoraMovies.apk",
            parsed.apkDownloadUrl
        )
        assertEquals("23.0 MB", parsed.apkSizeLabel)
    }

    @Test
    fun `multi-source hindi search splits year hints, parses dailymotion full movies, and builds legal portal urls`() {
        val split = OnlineMovieSearchService.splitQueryAndYear("madly 2016")
        assertEquals("madly", split.titleTerm)
        assertEquals("2016", split.yearHint)

        val dmJson = """
            {
              "list": [
                {
                  "id": "x8abc12",
                  "title": "Madly (2016) Full Movie Hindi Dubbed",
                  "thumbnail_url": "https://s1.dmcdn.net/v/abc/x480",
                  "url": "https://www.dailymotion.com/video/x8abc12",
                  "duration": 5820,
                  "owner.screenname": "CinemaHub",
                  "language": "hi"
                },
                {
                  "id": "x8short",
                  "title": "Madly 2016 Official Trailer",
                  "thumbnail_url": "https://s1.dmcdn.net/v/short/x480",
                  "url": "https://www.dailymotion.com/video/x8short",
                  "duration": 140,
                  "owner.screenname": "Trailers",
                  "language": "en"
                }
              ]
            }
        """.trimIndent()
        val parsed = OnlineMovieSearchService.parseDailymotionMoviesJson(dmJson, "madly", "2016")
        assertEquals(1, parsed.size)
        val movie = parsed.first()
        assertEquals("dm_x8abc12", movie.id)
        assertEquals("Dailymotion Hindi", movie.sourceBadge)
        assertTrue(movie.isHindiMatch)
        assertEquals("2016", movie.year)

        assertTrue(OnlineMovieSearchService.buildDailymotionHindiSearchUrl("madly 2016").contains("dailymotion.com/search/"))
        assertTrue(OnlineMovieSearchService.buildMxPlayerSearchUrl("madly 2016").contains("mxplayer.in/search"))
        assertTrue(OnlineMovieSearchService.buildJustWatchIndiaUrl("madly 2016").contains("justwatch.com/in/search"))
        assertTrue(OnlineMovieSearchService.buildArchiveHindiSearchUrl("madly 2016").contains("hindi"))
    }
}
