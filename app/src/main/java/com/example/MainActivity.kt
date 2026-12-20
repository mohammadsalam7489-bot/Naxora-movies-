package com.example

import android.app.PictureInPictureParams
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.CinemaDownloadManager
import com.example.data.local.CinemaUserPrefsStore
import com.example.data.local.ContinueWatchingEntry
import com.example.data.local.DownloadEnqueueResult
import com.example.data.network.AppReleaseUpdateInfo
import com.example.data.network.AppUpdateCheckState
import com.example.data.network.AppUpdateService
import com.example.data.network.OnlineMovieSearchService
import com.example.data.network.StreamResolveResult
import com.example.model.CinemaPlayerLaunchData
import com.example.model.DownloadedMovieRecord
import com.example.model.NetflixTab
import com.example.model.OnlineMovieSearchResult
import com.example.model.PremiumMovieEntry
import com.example.model.StreamEpisodeItem
import com.example.model.StreamQualityVariant
import com.example.ui.WebNexusViewModel
import com.example.ui.components.AddCustomMovieLinkDialog
import com.example.ui.components.AppUpdateAvailableDialog
import com.example.ui.components.CinemaVideoPlayerOverlay
import com.example.ui.components.CinemaWebStreamCatcherOverlay
import com.example.ui.components.MidnightAtmosphereBackground
import com.example.ui.components.NetflixMovieDetailSheet
import com.example.ui.components.NetflixProfileAvatarBadge
import com.example.ui.components.WebNexusSplashOverlay
import com.example.ui.screens.NetflixMyNetflixScreen
import com.example.ui.screens.NetflixNewAndHotScreen
import com.example.ui.screens.NetflixSearchScreen
import com.example.ui.screens.PremiumScreen
import com.example.ui.theme.CinemaCardSurface
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.NetflixRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.WebNexusTheme
import com.example.util.DataSaverMode
import com.example.util.ExtractedPageLink
import com.example.util.NetflixRecommendationEngine
import com.example.util.NetworkDataSaverHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private data class WebCatcherLaunch(
    val movieId: String,
    val title: String,
    val subtitle: String,
    val portalUrl: String,
    val resumeMs: Long,
    val detectedLinks: List<ExtractedPageLink> = emptyList()
)

class MainActivity : ComponentActivity() {

    private val pipModeState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            WebNexusTheme {
                NaxoraMoviesAppRoot(
                    isInPictureInPictureMode = pipModeState.value,
                    onEnterPictureInPicture = { enterCinemaPipMode() }
                )
            }
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        pipModeState.value = isInPictureInPictureMode
    }

    private fun enterCinemaPipMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching {
                val params = PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(16, 9))
                    .build()
                enterPictureInPictureMode(params)
            }
        }
    }
}

@Composable
fun NaxoraMoviesAppRoot(
    isInPictureInPictureMode: Boolean = false,
    onEnterPictureInPicture: (() -> Unit)? = null,
    viewModel: WebNexusViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val prefsStore = remember(context) { CinemaUserPrefsStore(context) }
    val downloadManager = remember(context) { CinemaDownloadManager(context) }

    val premiumMovies by viewModel.premiumMovies.collectAsStateWithLifecycle()
    val resolvedPosterUrls by viewModel.resolvedPosterUrls.collectAsStateWithLifecycle()
    val isFetchingPosters by viewModel.isFetchingPosters.collectAsStateWithLifecycle()
    val downloads by downloadManager.downloads.collectAsStateWithLifecycle()

    // Per-profile state
    var profiles by remember { mutableStateOf(prefsStore.loadProfiles()) }
    var activeProfile by remember {
        val activeId = prefsStore.getActiveProfileId()
        mutableStateOf(profiles.firstOrNull { it.id == activeId } ?: profiles.first())
    }
    var myListIds by remember { mutableStateOf(prefsStore.loadMyListIds(activeProfile.id)) }
    var continueWatching by remember { mutableStateOf(prefsStore.loadContinueWatching(activeProfile.id)) }
    var ratings by remember { mutableStateOf(prefsStore.loadRatings(activeProfile.id)) }
    var reminderIds by remember { mutableStateOf(prefsStore.loadReminderIds(activeProfile.id)) }
    var recentSearches by remember { mutableStateOf(prefsStore.loadRecentSearches(activeProfile.id)) }
    var highQualityDownloads by remember { mutableStateOf(prefsStore.isHighDownloadQuality()) }
    var dataSaverMode by remember { mutableStateOf(prefsStore.getDataSaverMode()) }
    var customLinks by remember { mutableStateOf(prefsStore.loadCustomMovies()) }
    var savedGitHubRepo by remember { mutableStateOf(prefsStore.getGitHubRepoSlug()) }
    val effectiveGitHubRepo = remember(savedGitHubRepo) {
        AppUpdateService.resolveEffectiveRepo(savedGitHubRepo).orEmpty()
    }
    var appUpdateState by remember { mutableStateOf<AppUpdateCheckState>(AppUpdateCheckState.Idle) }
    var pendingUpdateDialog by remember { mutableStateOf<AppReleaseUpdateInfo?>(null) }

    val triggerUpdateCheck: (Boolean) -> Unit = { showDialogIfAvailable ->
        scope.launch {
            appUpdateState = AppUpdateCheckState.Checking
            val result = AppUpdateService.checkForGitHubUpdate(repoSlug = effectiveGitHubRepo)
            appUpdateState = result
            if (result is AppUpdateCheckState.UpdateAvailable) {
                val dismissedTag = prefsStore.getDismissedUpdateTag()
                if (showDialogIfAvailable || result.release.tagName != dismissedTag) {
                    pendingUpdateDialog = result.release
                }
            }
        }
    }

    LaunchedEffect(effectiveGitHubRepo) {
        if (effectiveGitHubRepo.isNotBlank()) {
            appUpdateState = AppUpdateCheckState.Checking
            val result = AppUpdateService.checkForGitHubUpdate(repoSlug = effectiveGitHubRepo)
            appUpdateState = result
            if (result is AppUpdateCheckState.UpdateAvailable &&
                result.release.tagName != prefsStore.getDismissedUpdateTag()
            ) {
                pendingUpdateDialog = result.release
            }
        } else {
            appUpdateState = AppUpdateCheckState.NeedsRepoConfig("v${BuildConfig.VERSION_NAME}")
        }
    }

    val reloadProfileData: (String) -> Unit = { pid ->
        myListIds = prefsStore.loadMyListIds(pid)
        continueWatching = prefsStore.loadContinueWatching(pid)
        ratings = prefsStore.loadRatings(pid)
        reminderIds = prefsStore.loadReminderIds(pid)
        recentSearches = prefsStore.loadRecentSearches(pid)
    }

    val combinedCatalog = remember(premiumMovies, customLinks, activeProfile.isKidsMode) {
        NetflixRecommendationEngine.filterForProfile(
            movies = customLinks + premiumMovies,
            isKidsMode = activeProfile.isKidsMode
        )
    }

    var currentTab by rememberSaveable { mutableStateOf(NetflixTab.HOME) }
    var showAddLinkDialog by rememberSaveable { mutableStateOf(false) }
    var selectedDetailMovie by remember { mutableStateOf<PremiumMovieEntry?>(null) }

    // Player & smart web stream catcher launch state
    var activeCinemaPlayerData by remember { mutableStateOf<CinemaPlayerLaunchData?>(null) }
    var activePlayerMovieId by remember { mutableStateOf<String?>(null) }
    var activePlayerInitialPosMs by remember { mutableLongStateOf(0L) }
    var activeWebCatcherTarget by remember { mutableStateOf<WebCatcherLaunch?>(null) }
    var resolvingStreamTitle by remember { mutableStateOf<String?>(null) }
    var streamResolveJob by remember { mutableStateOf<Job?>(null) }

    var splashFinished by rememberSaveable { mutableStateOf(false) }
    var revealProgress by remember { mutableFloatStateOf(if (splashFinished) 1f else 0f) }

    val browserUnavailableMsg = stringResource(R.string.browser_unavailable)
    val contentScale = if (splashFinished) 1f else 0.94f + 0.06f * revealProgress
    val contentAlpha = if (splashFinished) 1f else revealProgress.coerceIn(0f, 1f)

    val launchInAppPlayerWithTracking: (String, CinemaPlayerLaunchData, Long) -> Unit = { movieId, data, startPos ->
        activePlayerMovieId = movieId
        activePlayerInitialPosMs = startPos
        activeCinemaPlayerData = data
    }

    val deviceVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val displayName = resolveDocumentDisplayName(context, uri)
            val localId = "device_${uri.toString().hashCode()}"
            val savedPos = continueWatching.firstOrNull { it.id == localId }?.positionMs ?: 0L
            continueWatching = prefsStore.recordWatched(
                ContinueWatchingEntry(
                    id = localId,
                    title = displayName,
                    subtitle = "Device Video • Enhanced HD",
                    targetUrl = uri.toString(),
                    posterUrl = null,
                    isPlayableInApp = true,
                    lastWatchedAtMs = System.currentTimeMillis(),
                    positionMs = savedPos
                ),
                profileId = activeProfile.id
            )
            launchInAppPlayerWithTracking(
                localId,
                CinemaPlayerLaunchData(
                    title = displayName,
                    subtitleMeta = "Device Video • GPU Enhanced Player",
                    archiveDetailsUrl = uri.toString(),
                    episodes = listOf(
                        StreamEpisodeItem(
                            index = 0,
                            title = displayName,
                            variants = listOf(
                                StreamQualityVariant(label = "Local File", streamUrl = uri.toString())
                            )
                        )
                    )
                ),
                savedPos
            )
        }
    }

    val handlePlayMovie: (PremiumMovieEntry) -> Unit = { movie ->
        val localOfflineUri = downloadManager.getCompletedLocalUri(movie.id)
        val savedEntry = continueWatching.firstOrNull { it.id == movie.id }
        val resumeMs = savedEntry?.positionMs ?: 0L

        when {
            movie.isUpcoming || movie.directRedirectUrl.isBlank() -> {
                scope.launch {
                    snackbarHostState.showSnackbar(
                        "${movie.title} releases on ${movie.upcomingReleaseDate}. Tap Remind Me to get notified!"
                    )
                }
            }
            localOfflineUri != null -> {
                continueWatching = prefsStore.recordWatched(
                    ContinueWatchingEntry(
                        id = movie.id,
                        title = movie.title,
                        subtitle = "Offline • ${movie.releaseYear}",
                        targetUrl = localOfflineUri,
                        posterUrl = resolvedPosterUrls[movie.id],
                        isPlayableInApp = true,
                        lastWatchedAtMs = System.currentTimeMillis(),
                        positionMs = resumeMs,
                        durationMs = savedEntry?.durationMs ?: 0L
                    ),
                    profileId = activeProfile.id
                )
                launchInAppPlayerWithTracking(
                    movie.id,
                    CinemaPlayerLaunchData(
                        title = movie.title,
                        subtitleMeta = "Offline Playback • ${movie.releaseYear}",
                        archiveDetailsUrl = movie.directRedirectUrl,
                        episodes = listOf(
                            StreamEpisodeItem(
                                index = 0,
                                title = "Offline File",
                                variants = listOf(
                                    StreamQualityVariant(label = "Offline HD", streamUrl = localOfflineUri)
                                )
                            )
                        )
                    ),
                    resumeMs
                )
            }
            else -> {
                continueWatching = prefsStore.recordWatched(
                    ContinueWatchingEntry(
                        id = movie.id,
                        title = movie.title,
                        subtitle = "${movie.releaseYear} • ${movie.genre}",
                        targetUrl = movie.directRedirectUrl,
                        posterUrl = resolvedPosterUrls[movie.id],
                        isPlayableInApp = true,
                        lastWatchedAtMs = System.currentTimeMillis(),
                        positionMs = resumeMs,
                        durationMs = savedEntry?.durationMs ?: 0L
                    ),
                    profileId = activeProfile.id
                )
                streamResolveJob?.cancel()
                resolvingStreamTitle = movie.title
                streamResolveJob = scope.launch {
                    val res = OnlineMovieSearchService.resolveStreamForInAppPlayer(
                        title = movie.title,
                        subtitleMeta = "${movie.releaseYear} • ${movie.genre}",
                        targetUrl = movie.directRedirectUrl,
                        searchFallbackQuery = "${movie.title} ${movie.releaseYear}"
                    )
                    resolvingStreamTitle = null
                    when (res) {
                        is StreamResolveResult.Ready -> {
                            launchInAppPlayerWithTracking(movie.id, res.launchData, resumeMs)
                        }
                        is StreamResolveResult.WebPortal -> {
                            activeWebCatcherTarget = WebCatcherLaunch(
                                movieId = movie.id,
                                title = movie.title,
                                subtitle = "${movie.releaseYear} • ${movie.genre}",
                                portalUrl = res.portalUrl,
                                resumeMs = resumeMs,
                                detectedLinks = res.detectedLinks
                            )
                        }
                        is StreamResolveResult.Unavailable -> {
                            snackbarHostState.showSnackbar(res.message)
                            if (!openExternalUrl(context, res.fallbackUrl)) {
                                snackbarHostState.showSnackbar(browserUnavailableMsg)
                            }
                        }
                    }
                }
            }
        }
    }

    val handlePlayOnlineResult: (OnlineMovieSearchResult) -> Unit = { item ->
        val trackId = "online_${item.id}"
        val savedPos = continueWatching.firstOrNull { it.id == trackId }?.positionMs ?: 0L
        continueWatching = prefsStore.recordWatched(
            ContinueWatchingEntry(
                id = trackId,
                title = item.title,
                subtitle = "${item.year} • ${item.qualityLabel}",
                targetUrl = item.directMp4DownloadUrl ?: item.archiveDetailsUrl,
                posterUrl = item.posterUrl,
                isPlayableInApp = true,
                lastWatchedAtMs = System.currentTimeMillis(),
                positionMs = savedPos
            ),
            profileId = activeProfile.id
        )
        streamResolveJob?.cancel()
        resolvingStreamTitle = item.title
        streamResolveJob = scope.launch {
            val preferredUrl = item.directMp4DownloadUrl ?: item.archiveDetailsUrl
            val res = OnlineMovieSearchService.resolveStreamForInAppPlayer(
                title = item.title,
                subtitleMeta = "${item.year} • ${item.creatorOrDirector}",
                targetUrl = preferredUrl,
                searchFallbackQuery = item.title
            )
            resolvingStreamTitle = null
            when (res) {
                is StreamResolveResult.Ready -> launchInAppPlayerWithTracking(trackId, res.launchData, savedPos)
                is StreamResolveResult.WebPortal -> {
                    activeWebCatcherTarget = WebCatcherLaunch(
                        movieId = trackId,
                        title = item.title,
                        subtitle = "${item.year} • ${item.creatorOrDirector}",
                        portalUrl = res.portalUrl,
                        resumeMs = savedPos,
                        detectedLinks = res.detectedLinks
                    )
                }
                is StreamResolveResult.Unavailable -> {
                    snackbarHostState.showSnackbar(res.message)
                    if (!openExternalUrl(context, res.fallbackUrl)) {
                        snackbarHostState.showSnackbar(browserUnavailableMsg)
                    }
                }
            }
        }
    }

    val handleResumeContinueWatching: (ContinueWatchingEntry) -> Unit = { entry ->
        val localOfflineUri = downloadManager.getCompletedLocalUri(entry.id)
        if (localOfflineUri != null) {
            launchInAppPlayerWithTracking(
                entry.id,
                CinemaPlayerLaunchData(
                    title = entry.title,
                    subtitleMeta = entry.subtitle,
                    archiveDetailsUrl = entry.targetUrl,
                    episodes = listOf(
                        StreamEpisodeItem(
                            index = 0,
                            title = "Offline File",
                            variants = listOf(StreamQualityVariant(label = "Offline HD", streamUrl = localOfflineUri))
                        )
                    )
                ),
                entry.positionMs
            )
        } else if (entry.targetUrl.startsWith("content://", ignoreCase = true) ||
            entry.targetUrl.startsWith("file://", ignoreCase = true)
        ) {
            launchInAppPlayerWithTracking(
                entry.id,
                CinemaPlayerLaunchData(
                    title = entry.title,
                    subtitleMeta = entry.subtitle,
                    archiveDetailsUrl = entry.targetUrl,
                    episodes = listOf(
                        StreamEpisodeItem(
                            index = 0,
                            title = entry.title,
                            variants = listOf(StreamQualityVariant(label = "Device Video", streamUrl = entry.targetUrl))
                        )
                    )
                ),
                entry.positionMs
            )
        } else {
            streamResolveJob?.cancel()
            resolvingStreamTitle = entry.title
            streamResolveJob = scope.launch {
                val res = OnlineMovieSearchService.resolveStreamForInAppPlayer(
                    title = entry.title,
                    subtitleMeta = entry.subtitle,
                    targetUrl = entry.targetUrl,
                    searchFallbackQuery = entry.title
                )
                resolvingStreamTitle = null
                when (res) {
                    is StreamResolveResult.Ready -> {
                        launchInAppPlayerWithTracking(entry.id, res.launchData, entry.positionMs)
                    }
                    is StreamResolveResult.WebPortal -> {
                        activeWebCatcherTarget = WebCatcherLaunch(
                            movieId = entry.id,
                            title = entry.title,
                            subtitle = entry.subtitle,
                            portalUrl = res.portalUrl,
                            resumeMs = entry.positionMs,
                            detectedLinks = res.detectedLinks
                        )
                    }
                    is StreamResolveResult.Unavailable -> {
                        snackbarHostState.showSnackbar(res.message)
                        openExternalUrl(context, res.fallbackUrl)
                    }
                }
            }
        }
    }

    val handleDownloadMovie: (PremiumMovieEntry) -> Unit = { movie ->
        if (movie.isUpcoming || movie.directRedirectUrl.isBlank()) {
            scope.launch { snackbarHostState.showSnackbar("${movie.title} is not released yet.") }
        } else if (downloadManager.isDirectDownloadableVideoUrl(movie.directRedirectUrl)) {
            when (
                val res = downloadManager.startDownload(
                    movieId = movie.id,
                    title = movie.title,
                    subtitle = "${movie.releaseYear} • ${movie.category.label}",
                    remoteUrl = movie.directRedirectUrl,
                    posterUrl = resolvedPosterUrls[movie.id]
                )
            ) {
                is DownloadEnqueueResult.Started -> {
                    scope.launch { snackbarHostState.showSnackbar("Downloading \"${movie.title}\" — check My Netflix → Downloads") }
                }
                is DownloadEnqueueResult.AlreadyDownloaded -> {
                    scope.launch { snackbarHostState.showSnackbar("\"${movie.title}\" is already downloaded offline.") }
                }
                is DownloadEnqueueResult.ExternalLinkOnly -> openExternalUrl(context, res.url)
                is DownloadEnqueueResult.Failed -> {
                    scope.launch { snackbarHostState.showSnackbar(res.reason) }
                }
            }
        } else if (movie.isClassicPublicDomain) {
            // Resolve best Archive.org MP4 first (picking 720p/1080p based on highQualityDownloads setting)
            scope.launch {
                snackbarHostState.showSnackbar("Resolving direct MP4 for \"${movie.title}\"…")
                val res = OnlineMovieSearchService.resolveStreamForInAppPlayer(
                    title = movie.title,
                    subtitleMeta = movie.releaseYear,
                    targetUrl = movie.directRedirectUrl,
                    searchFallbackQuery = movie.title
                )
                when (res) {
                    is StreamResolveResult.Ready -> {
                        val variants = res.launchData.episodes.firstOrNull()?.variants.orEmpty()
                        val useLow = !highQualityDownloads || dataSaverMode == DataSaverMode.ALWAYS_SAVER
                        val chosenIdx = NetworkDataSaverHelper.selectOptimalVariantIndex(
                            variants = variants,
                            preferDataSaver = useLow,
                            preferHindi = true,
                            preferUhd4k = !useLow && dataSaverMode == DataSaverMode.UNLIMITED_4K
                        )
                        val chosen = variants.getOrNull(chosenIdx) ?: variants.firstOrNull()
                        val mp4Url = chosen?.streamUrl
                        if (!mp4Url.isNullOrBlank()) {
                            downloadManager.startDownload(
                                movieId = movie.id,
                                title = movie.title,
                                subtitle = "${movie.releaseYear} • ${chosen.label}",
                                remoteUrl = mp4Url,
                                posterUrl = resolvedPosterUrls[movie.id]
                            )
                            snackbarHostState.showSnackbar("Downloading \"${movie.title}\" (${chosen.label})")
                        } else {
                            openExternalUrl(context, movie.directRedirectUrl)
                        }
                    }
                    is StreamResolveResult.WebPortal -> {
                        activeWebCatcherTarget = WebCatcherLaunch(
                            movieId = movie.id,
                            title = movie.title,
                            subtitle = "${movie.releaseYear} • ${movie.genre}",
                            portalUrl = res.portalUrl,
                            resumeMs = 0L,
                            detectedLinks = res.detectedLinks
                        )
                    }
                    is StreamResolveResult.Unavailable -> openExternalUrl(context, res.fallbackUrl)
                }
            }
        } else {
            openExternalUrl(context, movie.directRedirectUrl)
        }
    }

    val handlePlayOfflineDownload: (DownloadedMovieRecord) -> Unit = { rec ->
        val localUri = downloadManager.getCompletedLocalUri(rec.movieId) ?: rec.localUri
        if (localUri.isNullOrBlank()) {
            scope.launch { snackbarHostState.showSnackbar("Downloaded file not found on device.") }
        } else {
            val savedPos = continueWatching.firstOrNull { it.id == rec.movieId }?.positionMs ?: 0L
            launchInAppPlayerWithTracking(
                rec.movieId,
                CinemaPlayerLaunchData(
                    title = rec.title,
                    subtitleMeta = "Offline Download • ${rec.subtitle}",
                    archiveDetailsUrl = rec.remoteUrl,
                    episodes = listOf(
                        StreamEpisodeItem(
                            index = 0,
                            title = "Offline Playback",
                            variants = listOf(StreamQualityVariant(label = "Offline HD", streamUrl = localUri))
                        )
                    )
                ),
                savedPos
            )
        }
    }

    val handleShareMovie: (PremiumMovieEntry) -> Unit = { movie ->
        shareMovieIntent(context, movie)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        MidnightAtmosphereBackground(
            modifier = Modifier.graphicsLayer {
                scaleX = contentScale
                scaleY = contentScale
                alpha = contentAlpha
            }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 840.dp && !isInPictureInPictureMode

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = Color(0xEE070A12),
                            contentColor = TextPrimary,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            NetflixTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        NetflixTabNavIcon(
                                            tab = tab,
                                            selected = selected,
                                            activeProfile = activeProfile,
                                            hasAppUpdate = appUpdateState is AppUpdateCheckState.UpdateAvailable
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = if (tab == NetflixTab.MY_NETFLIX) activeProfile.name else tab.label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = Color.White,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted,
                                        indicatorColor = NetflixRed.copy(alpha = 0.24f)
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.route}")
                                )
                            }
                        }
                    }

                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        bottomBar = {
                            if (!useNavigationRail && !isInPictureInPictureMode) {
                                NavigationBar(
                                    containerColor = Color(0xF5070A11),
                                    contentColor = TextPrimary,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    NetflixTab.entries.forEach { tab ->
                                        val selected = currentTab == tab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { currentTab = tab },
                                            icon = {
                                                NetflixTabNavIcon(
                                                    tab = tab,
                                                    selected = selected,
                                                    activeProfile = activeProfile,
                                                    hasAppUpdate = appUpdateState is AppUpdateCheckState.UpdateAvailable
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = if (tab == NetflixTab.MY_NETFLIX) activeProfile.name else tab.label,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                    ),
                                                    maxLines = 1
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = Color.White,
                                                selectedTextColor = Color.White,
                                                unselectedIconColor = TextMuted,
                                                unselectedTextColor = TextMuted,
                                                indicatorColor = NetflixRed.copy(alpha = 0.24f)
                                            ),
                                            modifier = Modifier.testTag("nav_tab_${tab.route}")
                                        )
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) { innerPadding ->
                        when (currentTab) {
                            NetflixTab.HOME -> {
                                PremiumScreen(
                                    movies = combinedCatalog,
                                    customLinks = customLinks,
                                    activeProfile = activeProfile,
                                    myListIds = myListIds,
                                    continueWatching = continueWatching,
                                    ratings = ratings,
                                    resolvedPosterUrls = resolvedPosterUrls,
                                    isFetchingPosters = isFetchingPosters,
                                    onRefreshPosters = { viewModel.refreshMoviePosters(forceRefresh = true) },
                                    onOpenSearchTab = { currentTab = NetflixTab.SEARCH },
                                    onOpenMyNetflixTab = { currentTab = NetflixTab.MY_NETFLIX },
                                    onOpenAddLinkDialog = { showAddLinkDialog = true },
                                    onPlayMovie = handlePlayMovie,
                                    onResumeContinueWatching = handleResumeContinueWatching,
                                    onRemoveContinueWatching = { entry ->
                                        continueWatching = prefsStore.removeContinueWatching(entry.id, activeProfile.id)
                                    },
                                    onToggleMyList = { id ->
                                        myListIds = prefsStore.toggleMyList(id, activeProfile.id)
                                    },
                                    onOpenDetails = { movie -> selectedDetailMovie = movie },
                                    onUpcomingMovieClick = { upcoming ->
                                        selectedDetailMovie = upcoming
                                    },
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }

                            NetflixTab.NEW_AND_HOT -> {
                                NetflixNewAndHotScreen(
                                    movies = combinedCatalog,
                                    resolvedPosterUrls = resolvedPosterUrls,
                                    myListIds = myListIds,
                                    reminderIds = reminderIds,
                                    onPlayMovie = handlePlayMovie,
                                    onOpenDetails = { movie -> selectedDetailMovie = movie },
                                    onToggleMyList = { movie ->
                                        myListIds = prefsStore.toggleMyList(movie.id, activeProfile.id)
                                    },
                                    onToggleReminder = { movie ->
                                        reminderIds = prefsStore.toggleReminder(movie.id, activeProfile.id)
                                        val isSet = movie.id in reminderIds
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                if (isSet) "Reminder set for ${movie.title}" else "Reminder removed"
                                            )
                                        }
                                    },
                                    onShareMovie = handleShareMovie,
                                    onBackToHome = { currentTab = NetflixTab.HOME },
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }

                            NetflixTab.SEARCH -> {
                                NetflixSearchScreen(
                                    movies = combinedCatalog,
                                    resolvedPosterUrls = resolvedPosterUrls,
                                    myListIds = myListIds,
                                    recentSearches = recentSearches,
                                    onAddRecentSearch = { q ->
                                        recentSearches = prefsStore.addRecentSearch(q, activeProfile.id)
                                    },
                                    onClearRecentSearches = {
                                        recentSearches = prefsStore.clearRecentSearches(activeProfile.id)
                                    },
                                    onToggleMyList = { id ->
                                        myListIds = prefsStore.toggleMyList(id, activeProfile.id)
                                    },
                                    onPlayMovie = handlePlayMovie,
                                    onOpenDetails = { movie -> selectedDetailMovie = movie },
                                    onWatchOnlineResult = handlePlayOnlineResult,
                                    onOpenUrl = { url ->
                                        if (url.isNotBlank() && !openExternalUrl(context, url)) {
                                            scope.launch { snackbarHostState.showSnackbar(browserUnavailableMsg) }
                                        }
                                    },
                                    onBackToHome = { currentTab = NetflixTab.HOME },
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }

                            NetflixTab.MY_NETFLIX -> {
                                NetflixMyNetflixScreen(
                                    profiles = profiles,
                                    activeProfile = activeProfile,
                                    allCatalogMovies = combinedCatalog,
                                    customLinks = customLinks,
                                    resolvedPosterUrls = resolvedPosterUrls,
                                    myListIds = myListIds,
                                    ratings = ratings,
                                    reminderIds = reminderIds,
                                    downloads = downloads,
                                    highQualityDownloads = highQualityDownloads,
                                    dataSaverMode = dataSaverMode,
                                    effectiveGitHubRepo = effectiveGitHubRepo,
                                    appUpdateState = appUpdateState,
                                    onSaveGitHubRepo = { input ->
                                        val normalized = AppUpdateService.normalizeGitHubRepo(input)
                                        if (normalized != null) {
                                            prefsStore.setGitHubRepoSlug(normalized)
                                            savedGitHubRepo = normalized
                                            scope.launch {
                                                snackbarHostState.showSnackbar("GitHub repo linked: $normalized")
                                            }
                                        } else {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Valid GitHub format dalein (e.g. username/repo)")
                                            }
                                        }
                                    },
                                    onCheckForAppUpdate = { triggerUpdateCheck(true) },
                                    onInstallAppUpdate = { release ->
                                        val dlUrl = release.apkDownloadUrl ?: release.releasePageUrl
                                        if (!openExternalUrl(context, dlUrl)) {
                                            scope.launch { snackbarHostState.showSnackbar(browserUnavailableMsg) }
                                        }
                                    },
                                    onSelectProfile = { profile ->
                                        activeProfile = prefsStore.setActiveProfileId(profile.id)
                                        reloadProfileData(profile.id)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Switched to ${profile.name}")
                                        }
                                    },
                                    onCreateProfile = { name, colorHex, kids ->
                                        profiles = prefsStore.addProfile(name, colorHex, kids)
                                        val created = profiles.last()
                                        activeProfile = created
                                        reloadProfileData(created.id)
                                    },
                                    onDeleteProfile = { profile ->
                                        profiles = prefsStore.deleteProfile(profile.id)
                                        val activeId = prefsStore.getActiveProfileId()
                                        activeProfile = profiles.firstOrNull { it.id == activeId } ?: profiles.first()
                                        reloadProfileData(activeProfile.id)
                                    },
                                    onToggleHighQualityDownloads = { enabled ->
                                        highQualityDownloads = enabled
                                        prefsStore.setHighDownloadQuality(enabled)
                                    },
                                    onSelectDataSaverMode = { mode ->
                                        dataSaverMode = mode
                                        prefsStore.setDataSaverMode(mode)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Data Saver: ${mode.label}")
                                        }
                                    },
                                    onPlayOfflineDownload = handlePlayOfflineDownload,
                                    onRemoveDownload = { movieId ->
                                        downloadManager.removeDownload(movieId)
                                    },
                                    onPickDeviceVideoFile = {
                                        deviceVideoPicker.launch(arrayOf("video/*"))
                                    },
                                    onOpenMovieDetails = { movie -> selectedDetailMovie = movie },
                                    onOpenAddLinkDialog = { showAddLinkDialog = true },
                                    onBackToHome = { currentTab = NetflixTab.HOME },
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                        }
                    }
                }
            }
        }

        // In-App Smart WebView Stream Catcher (stops accidental Chrome file downloads)
        activeWebCatcherTarget?.let { target ->
            CinemaWebStreamCatcherOverlay(
                title = target.title,
                portalUrl = target.portalUrl,
                initialCandidateLinks = target.detectedLinks,
                onStreamCaptured = { capturedUrl ->
                    activeWebCatcherTarget = null
                    launchInAppPlayerWithTracking(
                        target.movieId,
                        CinemaPlayerLaunchData(
                            title = target.title,
                            subtitleMeta = target.subtitle,
                            archiveDetailsUrl = target.portalUrl,
                            episodes = listOf(
                                StreamEpisodeItem(
                                    index = 0,
                                    title = target.title,
                                    variants = listOf(
                                        StreamQualityVariant(
                                            label = "HD Direct Stream",
                                            streamUrl = capturedUrl
                                        )
                                    )
                                )
                            ),
                            fallbackDirectUrl = capturedUrl
                        ),
                        target.resumeMs
                    )
                },
                onDownloadOfflineRequested = { capturedUrl ->
                    downloadManager.startDownload(
                        movieId = target.movieId,
                        title = target.title,
                        subtitle = target.subtitle,
                        remoteUrl = capturedUrl,
                        posterUrl = resolvedPosterUrls[target.movieId]
                    )
                    scope.launch {
                        snackbarHostState.showSnackbar("Downloading \"${target.title}\" inside Naxora → My Netflix")
                    }
                },
                onOpenExternalBrowser = { url ->
                    if (!openExternalUrl(context, url)) {
                        scope.launch { snackbarHostState.showSnackbar(browserUnavailableMsg) }
                    }
                },
                onClose = { activeWebCatcherTarget = null }
            )
        }

        // Loading overlay while resolving direct HD stream for in-app player
        resolvingStreamTitle?.let { title ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xBA04060B))
                    .clickable(enabled = true) {},
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CinemaCardSurface,
                    border = BorderStroke(1.dp, NetflixRed.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = NetflixRed, strokeWidth = 3.dp)
                        Text(
                            text = "Loading \"$title\"…",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        TextButton(
                            onClick = {
                                streamResolveJob?.cancel()
                                resolvingStreamTitle = null
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Cancel", color = Color.White)
                        }
                    }
                }
            }
        }

        activeCinemaPlayerData?.let { playerData ->
            CinemaVideoPlayerOverlay(
                launchData = playerData,
                initialPositionMs = activePlayerInitialPosMs,
                isInPictureInPictureMode = isInPictureInPictureMode,
                dataSaverMode = dataSaverMode,
                onDataSaverModeChanged = { nextMode ->
                    dataSaverMode = nextMode
                    prefsStore.setDataSaverMode(nextMode)
                },
                onProgressSaved = { posMs, durMs ->
                    activePlayerMovieId?.let { id ->
                        continueWatching = prefsStore.updatePlaybackProgress(
                            movieId = id,
                            positionMs = posMs,
                            durationMs = durMs,
                            profileId = activeProfile.id
                        )
                    }
                },
                onEnterPictureInPicture = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    onEnterPictureInPicture
                } else {
                    null
                },
                onDownloadStream = { title, url ->
                    val movieId = activePlayerMovieId ?: "stream_${title.hashCode()}"
                    if (downloadManager.isDirectDownloadableVideoUrl(url)) {
                        downloadManager.startDownload(
                            movieId = movieId,
                            title = title,
                            subtitle = "In-App Stream",
                            remoteUrl = url,
                            posterUrl = resolvedPosterUrls[movieId]
                        )
                        scope.launch {
                            snackbarHostState.showSnackbar("Downloading \"$title\" — check My Netflix → Downloads")
                        }
                    } else {
                        openExternalUrl(context, url)
                    }
                },
                onClose = {
                    activeCinemaPlayerData = null
                    activePlayerMovieId = null
                    activePlayerInitialPosMs = 0L
                },
                onOpenInBrowser = { url ->
                    activeCinemaPlayerData = null
                    activePlayerMovieId = null
                    activePlayerInitialPosMs = 0L
                    if (url.isNotBlank() && !openExternalUrl(context, url)) {
                        scope.launch { snackbarHostState.showSnackbar(browserUnavailableMsg) }
                    }
                },
                onOpenWebPortal = { portalUrl ->
                    val curData = activeCinemaPlayerData
                    val curId = activePlayerMovieId ?: "portal_${portalUrl.hashCode()}"
                    activeCinemaPlayerData = null
                    activePlayerMovieId = null
                    activePlayerInitialPosMs = 0L
                    activeWebCatcherTarget = WebCatcherLaunch(
                        movieId = curId,
                        title = curData?.title ?: "Stream Portal",
                        subtitle = curData?.subtitleMeta.orEmpty(),
                        portalUrl = portalUrl,
                        resumeMs = 0L
                    )
                }
            )
        }

        if (!splashFinished && !isInPictureInPictureMode) {
            WebNexusSplashOverlay(
                onRevealProgressChanged = { progress -> revealProgress = progress },
                onFinished = {
                    revealProgress = 1f
                    splashFinished = true
                }
            )
        }
    }

    selectedDetailMovie?.let { detailMovie ->
        val isCustom = detailMovie.id.startsWith("custom_")
        val matchPct = remember(detailMovie.id, ratings, myListIds, continueWatching) {
            NetflixRecommendationEngine.computeMatchPercent(
                movie = detailMovie,
                allMovies = combinedCatalog,
                ratings = ratings,
                myListIds = myListIds,
                continueWatching = continueWatching
            )
        }
        val similarMovies = remember(detailMovie.id, combinedCatalog) {
            NetflixRecommendationEngine.findSimilarMovies(detailMovie, combinedCatalog, limit = 6)
        }
        val downloadRecord = downloads.firstOrNull { it.movieId == detailMovie.id }

        NetflixMovieDetailSheet(
            movie = detailMovie,
            onlinePosterUrl = resolvedPosterUrls[detailMovie.id],
            isInMyList = detailMovie.id in myListIds,
            isCustomLink = isCustom,
            matchPercent = matchPct,
            currentRating = ratings[detailMovie.id] ?: com.example.model.TitleRating.NONE,
            downloadRecord = downloadRecord,
            isReminderSet = detailMovie.id in reminderIds,
            similarMovies = similarMovies,
            resolvedPosterUrls = resolvedPosterUrls,
            onDismiss = { selectedDetailMovie = null },
            onPlay = { handlePlayMovie(detailMovie) },
            onOpenInBrowser = {
                if (detailMovie.directRedirectUrl.isNotBlank() && !openExternalUrl(context, detailMovie.directRedirectUrl)) {
                    scope.launch { snackbarHostState.showSnackbar(browserUnavailableMsg) }
                }
            },
            onToggleMyList = { myListIds = prefsStore.toggleMyList(detailMovie.id, activeProfile.id) },
            onRate = { r ->
                ratings = prefsStore.setRating(detailMovie.id, r, activeProfile.id)
                scope.launch {
                    val msg = if (r == com.example.model.TitleRating.NONE) "Rating cleared" else "Rated: ${r.label}"
                    snackbarHostState.showSnackbar(msg)
                }
            },
            onShare = { handleShareMovie(detailMovie) },
            onDownload = { handleDownloadMovie(detailMovie) },
            onToggleReminder = {
                reminderIds = prefsStore.toggleReminder(detailMovie.id, activeProfile.id)
                val isSet = detailMovie.id in reminderIds
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (isSet) "Reminder set for ${detailMovie.title}" else "Reminder removed"
                    )
                }
            },
            onSelectSimilarMovie = { nextMovie -> selectedDetailMovie = nextMovie },
            onDeleteCustomLink = if (isCustom) {
                {
                    customLinks = prefsStore.removeCustomMovieLink(detailMovie.id)
                    scope.launch { snackbarHostState.showSnackbar("Removed saved link") }
                }
            } else {
                null
            }
        )
    }

    if (showAddLinkDialog) {
        AddCustomMovieLinkDialog(
            onDismiss = { showAddLinkDialog = false },
            onSave = { title, url, lang, cat ->
                customLinks = prefsStore.addCustomMovieLink(
                    title = title,
                    url = url,
                    language = lang,
                    category = cat
                )
                showAddLinkDialog = false
                scope.launch { snackbarHostState.showSnackbar("Saved \"$title\" to Cinema") }
            }
        )
    }

    pendingUpdateDialog?.let { release ->
        AppUpdateAvailableDialog(
            release = release,
            onUpdateNow = {
                pendingUpdateDialog = null
                val dlUrl = release.apkDownloadUrl ?: release.releasePageUrl
                if (!openExternalUrl(context, dlUrl)) {
                    scope.launch { snackbarHostState.showSnackbar(browserUnavailableMsg) }
                }
            },
            onRemindLater = {
                prefsStore.setDismissedUpdateTag(release.tagName)
                pendingUpdateDialog = null
            }
        )
    }
}

@Composable
private fun NetflixTabNavIcon(
    tab: NetflixTab,
    selected: Boolean,
    activeProfile: com.example.model.NetflixProfile,
    hasAppUpdate: Boolean = false
) {
    when (tab) {
        NetflixTab.HOME -> Icon(
            imageVector = if (selected) Icons.Rounded.Home else Icons.Outlined.Home,
            contentDescription = tab.label
        )
        NetflixTab.NEW_AND_HOT -> Icon(
            imageVector = if (selected) Icons.Rounded.Whatshot else Icons.Outlined.Whatshot,
            contentDescription = tab.label
        )
        NetflixTab.SEARCH -> Icon(
            imageVector = if (selected) Icons.Rounded.Search else Icons.Outlined.Search,
            contentDescription = tab.label
        )
        NetflixTab.MY_NETFLIX -> if (hasAppUpdate) {
            BadgedBox(
                badge = {
                    Badge(containerColor = VerifiedGreen)
                }
            ) {
                NetflixProfileAvatarBadge(
                    profile = activeProfile,
                    size = 24.dp
                )
            }
        } else {
            NetflixProfileAvatarBadge(
                profile = activeProfile,
                size = 24.dp
            )
        }
    }
}

private fun shareMovieIntent(context: Context, movie: PremiumMovieEntry) {
    val shareText = buildString {
        append("Watch \"${movie.title}\" (${movie.releaseYear}) on Naxora Movies")
        if (movie.genre.isNotBlank()) append("\nGenre: ${movie.genre}")
        if (movie.directRedirectUrl.isNotBlank()) append("\n${movie.directRedirectUrl}")
    }
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, movie.title)
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    val chooser = Intent.createChooser(sendIntent, "Share ${movie.title}").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(chooser) }
}

private fun openExternalUrl(context: Context, url: String): Boolean {
    return try {
        val customTabExtras = Bundle().apply {
            putBinder("android.support.customtabs.extra.SESSION", null)
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            putExtras(customTabExtras)
            putExtra("android.support.customtabs.extra.TOOLBAR_COLOR", 0xFF06070A.toInt())
            putExtra("android.support.customtabs.extra.ENABLE_URLBAR_HIDING", true)
            putExtra("android.support.customtabs.extra.TITLE_VISIBILITY", 0)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        false
    }
}

private fun resolveDocumentDisplayName(context: Context, uri: Uri): String {
    runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val raw = cursor.getString(idx)?.trim().orEmpty()
                        if (raw.isNotBlank()) return raw.substringBeforeLast('.')
                    }
                }
            }
    }
    return uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.')?.ifBlank { "Device Video" }
        ?: "Device Video"
}
