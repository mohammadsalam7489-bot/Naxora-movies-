package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.media.AudioManager
import android.net.Uri
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ClosedCaptionDisabled
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.text.CueGroup
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.PlayerView
import com.example.data.network.OnlineMovieSearchService
import com.example.data.network.OnlineSubtitleSearchService
import com.example.data.network.StreamResolveResult
import com.example.model.CinemaPlayerLaunchData
import com.example.model.OnlineMovieSearchResult
import com.example.model.StreamSubtitleTrack
import com.example.ui.player.NaxoraPictureEnhanceEffect
import com.example.ui.player.PictureEnhancePreset
import com.example.ui.player.PictureEnhanceSettings
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.NetflixRed
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.util.DataSaverMode
import com.example.util.DubCharacterVoice
import com.example.util.DubLanguageStyle
import com.example.util.DubSyncPacing
import com.example.util.HindiSubtitleDubEngine
import com.example.util.HindiTranslatorState
import com.example.util.NetworkDataSaverHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class MxPlayerSheet {
    NONE,
    QUALITY_GRAPHICS,
    AUDIO_LANGUAGE,
    SUBTITLES,
    SPEED,
    EPISODES
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun CinemaVideoPlayerOverlay(
    launchData: CinemaPlayerLaunchData,
    initialPositionMs: Long = 0L,
    isInPictureInPictureMode: Boolean = false,
    dataSaverMode: DataSaverMode = DataSaverMode.AUTO,
    onDataSaverModeChanged: (DataSaverMode) -> Unit = {},
    onProgressSaved: (positionMs: Long, durationMs: Long) -> Unit = { _, _ -> },
    onEnterPictureInPicture: (() -> Unit)? = null,
    onDownloadStream: ((title: String, streamUrl: String) -> Unit)? = null,
    onClose: () -> Unit,
    onOpenInBrowser: (String) -> Unit,
    onOpenWebPortal: (String) -> Unit = onOpenInBrowser,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val coroutineScope = rememberCoroutineScope()
    val activity = remember(context) { context.findActivity() }
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    var currentDataSaverMode by remember(dataSaverMode) { mutableStateOf(dataSaverMode) }
    val networkStatus = remember(context) { NetworkDataSaverHelper.readNetworkStatus(context) }
    val shouldSaveData = remember(currentDataSaverMode, networkStatus) {
        NetworkDataSaverHelper.shouldUseLowDataCap(currentDataSaverMode, networkStatus)
    }

    var activeLaunchData by remember(launchData) { mutableStateOf(launchData) }
    var currentEpisodeIndex by remember(activeLaunchData) {
        mutableIntStateOf(
            activeLaunchData.initialEpisodeIndex.coerceIn(0, (activeLaunchData.episodes.size - 1).coerceAtLeast(0))
        )
    }
    val currentEpisode = activeLaunchData.episodes.getOrNull(currentEpisodeIndex)
        ?: activeLaunchData.episodes.firstOrNull()
    val variants = currentEpisode?.variants.orEmpty()
    val preferUhd4k = currentDataSaverMode == DataSaverMode.UNLIMITED_4K
    var activeVariantIndex by remember(currentEpisodeIndex, activeLaunchData) {
        mutableIntStateOf(
            NetworkDataSaverHelper.selectOptimalVariantIndex(
                variants = variants,
                preferDataSaver = shouldSaveData,
                preferHindi = true,
                preferUhd4k = preferUhd4k
            )
        )
    }
    val activeVariant = variants.getOrNull(activeVariantIndex) ?: variants.firstOrNull()

    val customSubtitles = remember(activeLaunchData) {
        mutableStateListOf<StreamSubtitleTrack>().apply {
            addAll(activeLaunchData.subtitles)
        }
    }
    var subtitleReloadNonce by remember { mutableIntStateOf(0) }

    var isControlsVisible by remember { mutableStateOf(true) }
    var isScreenLocked by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPositionMs by remember { mutableLongStateOf(0L) }
    var detectedVideoResLabel by remember { mutableStateOf<String?>(null) }

    var aspectMode by remember { mutableStateOf(MxAspectMode.FIT) }
    var enhanceSettings by remember(preferUhd4k) {
        mutableStateOf(
            if (preferUhd4k) {
                val p = PictureEnhancePreset.UHD_4K_MASTER
                PictureEnhanceSettings(
                    presetName = p.label,
                    sharpness = p.sharpness,
                    contrast = p.contrast,
                    vibrance = p.vibrance,
                    shadowLift = p.shadowLift,
                    warmth = p.warmth
                )
            } else {
                PictureEnhanceSettings()
            }
        )
    }
    val enhanceSettingsRef = remember { AtomicReference(enhanceSettings) }
    SideEffect {
        enhanceSettingsRef.set(enhanceSettings)
    }
    var gpuEnhancerAvailable by remember { mutableStateOf(true) }
    var adaptiveQualityCap by remember(currentDataSaverMode, shouldSaveData) {
        mutableStateOf(
            when {
                currentDataSaverMode == DataSaverMode.UNLIMITED_4K -> MxAdaptiveQualityCap.UHD_4K
                shouldSaveData -> MxAdaptiveQualityCap.DATA_SAVER
                currentDataSaverMode == DataSaverMode.ALWAYS_HD -> MxAdaptiveQualityCap.CAP_1080P
                else -> MxAdaptiveQualityCap.UHD_4K
            }
        )
    }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }

    val configuration = LocalConfiguration.current
    val isDeviceCurrentlyLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    var isLandscape by remember { mutableStateOf(isDeviceCurrentlyLandscape) }

    LaunchedEffect(isDeviceCurrentlyLandscape) {
        isLandscape = isDeviceCurrentlyLandscape
    }

    LaunchedEffect(activeLaunchData.autoLandscape) {
        if (activeLaunchData.autoLandscape && !isLandscape) {
            isLandscape = true
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
    }

    var activeSheet by remember { mutableStateOf(MxPlayerSheet.NONE) }
    var lastTapResetToken by remember { mutableIntStateOf(0) }
    var doubleTapFeedbackText by remember { mutableStateOf<String?>(null) }

    // Audio, Hindi Translate & HD alternative search state inside player
    var hindiAlternatives by remember { mutableStateOf<List<OnlineMovieSearchResult>>(emptyList()) }
    var isSearchingHindi by remember { mutableStateOf(false) }
    var hindiSearchAttempted by remember { mutableStateOf(false) }

    var hdAlternatives by remember { mutableStateOf<List<OnlineMovieSearchResult>>(emptyList()) }
    var isSearchingHd by remember { mutableStateOf(false) }

    var hindiSubtitlesEnabled by remember { mutableStateOf(false) }
    var hindiVoiceDubEnabled by remember { mutableStateOf(false) }
    var dubLanguageStyle by remember { mutableStateOf(DubLanguageStyle.HINGLISH) }
    var dubCharacterVoice by remember { mutableStateOf(DubCharacterVoice.AUTO_DETECT) }
    var dubSyncPacing by remember { mutableStateOf(DubSyncPacing.LIP_SYNC) }
    var activeDetectedVoice by remember { mutableStateOf(DubCharacterVoice.MALE) }
    var hindiTranslatorState by remember { mutableStateOf<HindiTranslatorState>(HindiTranslatorState.Idle) }
    var rawCueText by remember { mutableStateOf("") }
    var liveHindiSubtitleText by remember { mutableStateOf<String?>(null) }
    var isSearchingOnlineSubtitles by remember { mutableStateOf(false) }
    var isTtsDuckingAudio by remember { mutableStateOf(false) }

    val hindiEngine = remember(context) {
        HindiSubtitleDubEngine(context) { speaking ->
            isTtsDuckingAudio = speaking
        }
    }

    val toggleOrientation: () -> Unit = {
        val nextLandscape = !isLandscape
        isLandscape = nextLandscape
        activity?.requestedOrientation = if (nextLandscape) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        doubleTapFeedbackText = if (nextLandscape) "Landscape Fullscreen" else "Portrait Mode"
        lastTapResetToken++
    }

    var audioTracks by remember { mutableStateOf<List<DetectedAudioTrackUi>>(emptyList()) }
    var embeddedVideoTracks by remember { mutableStateOf<List<DetectedVideoTrackUi>>(emptyList()) }
    var textTracks by remember { mutableStateOf<List<DetectedTextTrackUi>>(emptyList()) }
    var isSubtitlesDisabled by remember { mutableStateOf(false) }
    var isAudioMuted by remember { mutableStateOf(false) }

    var gestureHudLabel by remember { mutableStateOf<String?>(null) }
    var gestureHudProgress by remember { mutableFloatStateOf(0f) }
    var gestureIsBrightness by remember { mutableStateOf(false) }
    var gestureSeekPreviewText by remember { mutableStateOf<String?>(null) }

    var brightnessLevel by remember {
        val current = activity?.window?.attributes?.screenBrightness ?: -1f
        mutableFloatStateOf(if (current in 0.05f..1f) current else 0.65f)
    }

    val trackSelector = remember(context) {
        DefaultTrackSelector(context).apply {
            val builder = buildUponParameters()
                .setPreferredAudioLanguages("hi", "hin", "hindi", "hi-in", "en")
                .setPreferredTextLanguages("hi", "hin", "en")
            if (adaptiveQualityCap == MxAdaptiveQualityCap.UHD_4K) {
                builder.clearVideoSizeConstraints()
                    .setMaxVideoBitrate(Int.MAX_VALUE)
                    .setForceHighestSupportedBitrate(true)
            } else {
                val startMaxH = adaptiveQualityCap.maxHeight
                val startMaxW = (startMaxH * 16) / 9
                builder.setMaxVideoSize(startMaxW, startMaxH)
                    .setMaxVideoBitrate(adaptiveQualityCap.maxBitrateBps)
                    .setForceHighestSupportedBitrate(false)
            }
            setParameters(builder)
        }
    }

    val loadControl = remember(shouldSaveData, currentDataSaverMode) {
        when {
            currentDataSaverMode == DataSaverMode.UNLIMITED_4K -> {
                DefaultLoadControl.Builder()
                    .setBufferDurationsMs(
                        /* minBufferMs= */ 24_000,
                        /* maxBufferMs= */ 60_000,
                        /* bufferForPlaybackMs= */ 1_500,
                        /* bufferForPlaybackAfterRebufferMs= */ 3_000
                    )
                    .build()
            }
            shouldSaveData -> {
                DefaultLoadControl.Builder()
                    .setBufferDurationsMs(
                        /* minBufferMs= */ 12_000,
                        /* maxBufferMs= */ 24_000,
                        /* bufferForPlaybackMs= */ 1_200,
                        /* bufferForPlaybackAfterRebufferMs= */ 2_500
                    )
                    .setPrioritizeTimeOverSizeThresholds(true)
                    .build()
            }
            else -> {
                DefaultLoadControl.Builder()
                    .setBufferDurationsMs(18_000, 40_000, 1_500, 3_500)
                    .build()
            }
        }
    }

    val exoPlayer = remember(context, trackSelector) {
        ExoPlayer.Builder(context)
            .setTrackSelector(trackSelector)
            .setLoadControl(loadControl)
            .build()
            .apply {
                runCatching {
                    setVideoEffects(listOf(NaxoraPictureEnhanceEffect(enhanceSettingsRef)))
                }.onFailure {
                    gpuEnhancerAvailable = false
                }
                playWhenReady = true
            }
    }

    val applyQualityCap: (MxAdaptiveQualityCap) -> Unit = { cap ->
        adaptiveQualityCap = cap
        val builder = exoPlayer.trackSelectionParameters
            .buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
        if (cap == MxAdaptiveQualityCap.UHD_4K) {
            builder.clearVideoSizeConstraints()
                .setMaxVideoBitrate(Int.MAX_VALUE)
                .setForceHighestSupportedBitrate(true)
        } else {
            val maxH = cap.maxHeight
            val maxW = (maxH * 16) / 9
            builder.setMaxVideoSize(maxW, maxH)
                .setMaxVideoBitrate(cap.maxBitrateBps)
                .setForceHighestSupportedBitrate(false)
        }
        exoPlayer.trackSelectionParameters = builder.build()
    }

    var pendingSeekRestoreMs by remember(launchData) {
        mutableLongStateOf(initialPositionMs.coerceAtLeast(0L))
    }

    val triggerOnlineSubtitleSearch: () -> Unit = {
        if (!isSearchingOnlineSubtitles) {
            isSearchingOnlineSubtitles = true
            coroutineScope.launch {
                val found = OnlineSubtitleSearchService.searchAndDownloadSubtitlesOnline(
                    context = context,
                    movieTitle = activeLaunchData.title
                )
                isSearchingOnlineSubtitles = false
                if (found.isNotEmpty()) {
                    found.forEach { track ->
                        if (customSubtitles.none { it.subtitleUrl == track.subtitleUrl }) {
                            customSubtitles.add(track)
                        }
                    }
                    isSubtitlesDisabled = false
                    val hasNativeHindi = found.any { it.languageCode == "hi" }
                    if (!hasNativeHindi) {
                        hindiSubtitlesEnabled = true
                    }
                    pendingSeekRestoreMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                        .buildUpon()
                        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                        .setPreferredTextLanguage(if (hasNativeHindi) "hi" else "en")
                        .build()
                    subtitleReloadNonce++
                    doubleTapFeedbackText = if (hasNativeHindi) {
                        "Hindi Subtitles Loaded!"
                    } else {
                        "Subtitles Loaded + Auto Hindi ON"
                    }
                    activeSheet = MxPlayerSheet.NONE
                } else {
                    doubleTapFeedbackText = "No online subtitle matched — use Add .SRT"
                }
                lastTapResetToken++
            }
        }
    }

    LaunchedEffect(isAudioMuted, isTtsDuckingAudio, hindiVoiceDubEnabled) {
        exoPlayer.volume = when {
            isAudioMuted -> 0f
            isTtsDuckingAudio && hindiVoiceDubEnabled -> 0.22f
            else -> 1f
        }
    }

    LaunchedEffect(hindiSubtitlesEnabled, hindiVoiceDubEnabled) {
        if (hindiVoiceDubEnabled && !hindiSubtitlesEnabled) {
            hindiSubtitlesEnabled = true
        }
        if (hindiSubtitlesEnabled || hindiVoiceDubEnabled) {
            isSubtitlesDisabled = false
            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                .build()
            if (hindiVoiceDubEnabled) hindiEngine.initTts()
            hindiEngine.ensureHindiModelReady { st ->
                hindiTranslatorState = st
            }
        } else {
            liveHindiSubtitleText = null
            hindiEngine.stopSpeaking()
        }
    }

    LaunchedEffect(isPlaying, hindiVoiceDubEnabled) {
        if (!isPlaying || !hindiVoiceDubEnabled) {
            hindiEngine.stopSpeaking()
        }
    }

    LaunchedEffect(
        rawCueText,
        isPlaying,
        hindiSubtitlesEnabled,
        hindiVoiceDubEnabled,
        dubLanguageStyle,
        dubCharacterVoice,
        dubSyncPacing,
        hindiTranslatorState
    ) {
        if (!hindiSubtitlesEnabled) {
            liveHindiSubtitleText = null
            return@LaunchedEffect
        }
        if (rawCueText.isBlank()) {
            liveHindiSubtitleText = null
            hindiEngine.stopSpeaking()
            return@LaunchedEffect
        }
        val translated = hindiEngine.translateCueToDisplayText(
            rawCueText = rawCueText,
            style = dubLanguageStyle
        )
        liveHindiSubtitleText = translated
        if (hindiVoiceDubEnabled && isPlaying && translated.isNotBlank()) {
            activeDetectedVoice = hindiEngine.speakDialogueWithCharacterAndSync(
                rawEnglishCue = rawCueText,
                translatedCueText = translated,
                characterOverride = dubCharacterVoice,
                syncPacing = dubSyncPacing,
                languageStyle = dubLanguageStyle
            )
        }
    }

    var nextEpisodeCountdownSec by remember { mutableIntStateOf(-1) }

    // File picker to attach local .srt or .vtt subtitle files without broad permissions
    val subtitleFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val imported = copyPickedSubtitleToCache(context, uri)
            if (imported != null) {
                customSubtitles.add(imported)
                isSubtitlesDisabled = false
                pendingSeekRestoreMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                    .buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                    .setPreferredTextLanguage(imported.languageCode)
                    .build()
                subtitleReloadNonce++
                doubleTapFeedbackText = "Subtitle Added: ${imported.label}"
                lastTapResetToken++
                activeSheet = MxPlayerSheet.NONE
            } else {
                doubleTapFeedbackText = "Couldn't read subtitle file"
            }
        }
    }

    fun buildMediaItem(streamUrl: String): MediaItem {
        val subtitleConfigs = customSubtitles.map { sub ->
            MediaItem.SubtitleConfiguration.Builder(Uri.parse(sub.subtitleUrl))
                .setMimeType(sub.mimeType)
                .setLanguage(sub.languageCode)
                .setLabel(sub.label)
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build()
        }
        val isHlsUrl = streamUrl.contains(".m3u8", ignoreCase = true) ||
            streamUrl.contains("/hls", ignoreCase = true) ||
            activeVariant?.formatLabel.equals("HLS", ignoreCase = true)
        return MediaItem.Builder()
            .setUri(streamUrl)
            .apply {
                if (isHlsUrl) setMimeType(MimeTypes.APPLICATION_M3U8)
            }
            .setSubtitleConfigurations(subtitleConfigs)
            .build()
    }

    LaunchedEffect(activeVariant?.streamUrl, subtitleReloadNonce) {
        val url = activeVariant?.streamUrl ?: return@LaunchedEffect
        playbackError = null
        isBuffering = true
        val restorePos = pendingSeekRestoreMs
        pendingSeekRestoreMs = 0L
        exoPlayer.setMediaItem(buildMediaItem(url), restorePos)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    val switchToAlternativeStream: (OnlineMovieSearchResult) -> Unit = { alt ->
        coroutineScope.launch {
            isBuffering = true
            activeSheet = MxPlayerSheet.NONE
            val targetUrl = alt.directMp4DownloadUrl ?: alt.archiveDetailsUrl
            val resolved = OnlineMovieSearchService.resolveStreamForInAppPlayer(
                title = alt.title,
                subtitleMeta = "${alt.year} • ${alt.qualityLabel}",
                targetUrl = targetUrl,
                searchFallbackQuery = alt.title
            )
            when (resolved) {
                is StreamResolveResult.Ready -> {
                    pendingSeekRestoreMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                    activeLaunchData = resolved.launchData
                    doubleTapFeedbackText = "Switched to ${alt.title}"
                }
                is StreamResolveResult.WebPortal -> {
                    isBuffering = false
                    onOpenWebPortal(resolved.portalUrl)
                }
                is StreamResolveResult.Unavailable -> {
                    isBuffering = false
                    doubleTapFeedbackText = "Alternative stream unavailable"
                }
            }
        }
    }

    DisposableEffect(activity, view) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val insetsController = activity?.let { WindowCompat.getInsetsController(it.window, view) }
        insetsController?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            onProgressSaved(
                exoPlayer.currentPosition.coerceAtLeast(0L),
                exoPlayer.duration.coerceAtLeast(0L)
            )
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            insetsController?.show(WindowInsetsCompat.Type.systemBars())
            hindiEngine.release()
            exoPlayer.release()
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                val h = videoSize.height
                if (h > 0) {
                    detectedVideoResLabel = when {
                        h >= 2000 -> "4K 2160p"
                        h >= 1400 -> "2K 1440p"
                        h >= 1000 -> "1080p HD"
                        h >= 700 -> "720p HD"
                        else -> "${h}p"
                    }
                }
            }

            override fun onCues(cueGroup: CueGroup) {
                rawCueText = cueGroup.cues
                    .mapNotNull { it.text?.toString()?.trim() }
                    .filter { it.isNotBlank() }
                    .joinToString("\n")
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                }
                if (playbackState == Player.STATE_ENDED &&
                    activeLaunchData.episodes.size > 1 &&
                    currentEpisodeIndex < activeLaunchData.episodes.lastIndex
                ) {
                    nextEpisodeCountdownSec = 5
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
                if (gpuEnhancerAvailable &&
                    (error.errorCode == PlaybackException.ERROR_CODE_VIDEO_FRAME_PROCESSING_FAILED ||
                        error.errorCode == PlaybackException.ERROR_CODE_VIDEO_FRAME_PROCESSOR_INIT_FAILED)
                ) {
                    gpuEnhancerAvailable = false
                    val savedPos = exoPlayer.currentPosition.coerceAtLeast(0L)
                    runCatching {
                        exoPlayer.setVideoEffects(emptyList())
                        activeVariant?.streamUrl?.let { url ->
                            exoPlayer.setMediaItem(buildMediaItem(url), savedPos)
                        }
                        exoPlayer.prepare()
                        exoPlayer.playWhenReady = true
                    }
                    doubleTapFeedbackText = "Standard Video Mode Activated"
                    return
                }
                isBuffering = false
                playbackError = error.localizedMessage
                    ?: "Stream failed to load. Try another quality or open in browser."
            }

            override fun onTracksChanged(tracks: Tracks) {
                val parsedAudio = mutableListOf<DetectedAudioTrackUi>()
                val parsedVideo = mutableListOf<DetectedVideoTrackUi>()
                val parsedText = mutableListOf<DetectedTextTrackUi>()

                tracks.groups.forEachIndexed { gIdx, group ->
                    when (group.type) {
                        C.TRACK_TYPE_AUDIO -> {
                            for (tIdx in 0 until group.length) {
                                val fmt = group.getTrackFormat(tIdx)
                                val langName = fmt.language?.let {
                                    Locale.forLanguageTag(it).displayLanguage.takeIf { d -> d.isNotBlank() && !d.equals("und", true) }
                                } ?: fmt.label?.takeIf { it.isNotBlank() } ?: "Original Track ${parsedAudio.size + 1}"
                                val ch = if (fmt.channelCount > 0) "${fmt.channelCount}ch" else ""
                                val br = if (fmt.bitrate > 0) "${fmt.bitrate / 1000} kbps" else ""
                                val detail = listOf(ch, br, fmt.sampleMimeType?.substringAfter('/'))
                                    .filter { !it.isNullOrBlank() }
                                    .joinToString(" • ")
                                parsedAudio += DetectedAudioTrackUi(
                                    id = "a_${gIdx}_$tIdx",
                                    label = langName.replaceFirstChar { it.uppercase() },
                                    detail = detail.ifBlank { "Stereo Audio" },
                                    groupIndex = gIdx,
                                    trackIndex = tIdx,
                                    isSelected = group.isTrackSelected(tIdx)
                                )
                            }
                        }

                        C.TRACK_TYPE_VIDEO -> {
                            for (tIdx in 0 until group.length) {
                                val fmt = group.getTrackFormat(tIdx)
                                val res = if (fmt.height > 0) "${fmt.height}p" else "Video ${parsedVideo.size + 1}"
                                val br = if (fmt.bitrate > 0) "${fmt.bitrate / 1000} kbps" else ""
                                parsedVideo += DetectedVideoTrackUi(
                                    id = "v_${gIdx}_$tIdx",
                                    label = res,
                                    detail = listOf("${fmt.width}x${fmt.height}".takeIf { fmt.width > 0 }, br)
                                        .filterNotNull()
                                        .filter { it.isNotBlank() }
                                        .joinToString(" • "),
                                    groupIndex = gIdx,
                                    trackIndex = tIdx,
                                    isSelected = group.isTrackSelected(tIdx)
                                )
                            }
                        }

                        C.TRACK_TYPE_TEXT -> {
                            for (tIdx in 0 until group.length) {
                                val fmt = group.getTrackFormat(tIdx)
                                val label = fmt.label?.takeIf { it.isNotBlank() }
                                    ?: fmt.language?.let {
                                        Locale.forLanguageTag(it).displayLanguage.takeIf { d -> d.isNotBlank() && !d.equals("und", true) }
                                    }
                                    ?: "Subtitles ${parsedText.size + 1}"
                                parsedText += DetectedTextTrackUi(
                                    id = "t_${gIdx}_$tIdx",
                                    label = label,
                                    groupIndex = gIdx,
                                    trackIndex = tIdx,
                                    isSelected = group.isTrackSelected(tIdx)
                                )
                            }
                        }
                    }
                }
                audioTracks = parsedAudio
                embeddedVideoTracks = parsedVideo
                textTracks = parsedText
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    LaunchedEffect(exoPlayer) {
        var tick = 0
        while (true) {
            if (!isScrubbing) {
                val cur = exoPlayer.currentPosition.coerceAtLeast(0L)
                positionMs = cur
                val dur = exoPlayer.duration
                if (dur > 0L) durationMs = dur
                if (tick % 14 == 0 && cur > 1500L && dur > 0L) {
                    onProgressSaved(cur, dur)
                }
            }
            tick++
            delay(350L)
        }
    }

    LaunchedEffect(nextEpisodeCountdownSec) {
        if (nextEpisodeCountdownSec > 0) {
            delay(1_000L)
            nextEpisodeCountdownSec--
        } else if (nextEpisodeCountdownSec == 0) {
            if (currentEpisodeIndex < activeLaunchData.episodes.lastIndex) {
                currentEpisodeIndex++
                activeVariantIndex = 0
            }
            nextEpisodeCountdownSec = -1
        }
    }

    LaunchedEffect(isControlsVisible, isPlaying, activeSheet, lastTapResetToken) {
        if (isControlsVisible && isPlaying && activeSheet == MxPlayerSheet.NONE) {
            delay(4_200L)
            isControlsVisible = false
        }
    }

    LaunchedEffect(gestureHudLabel) {
        if (gestureHudLabel != null) {
            delay(1_100L)
            gestureHudLabel = null
        }
    }
    LaunchedEffect(doubleTapFeedbackText) {
        if (doubleTapFeedbackText != null) {
            delay(1_100L)
            doubleTapFeedbackText = null
        }
    }

    BackHandler {
        when {
            activeSheet != MxPlayerSheet.NONE -> activeSheet = MxPlayerSheet.NONE
            isScreenLocked -> isScreenLocked = false
            isLandscape -> {
                isLandscape = false
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                doubleTapFeedbackText = "Portrait Mode"
            }
            else -> {
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                onClose()
            }
        }
    }

    val languageVariants = remember(variants) {
        variants.mapIndexedNotNull { idx, v ->
            val lang = v.languageLabel?.takeIf { it.isNotBlank() }
            if (lang != null) idx to v else null
        }.distinctBy { it.second.languageLabel }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("mx_cinema_player_overlay")
    ) {
        val playerWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val playerHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    player = exoPlayer
                    resizeMode = aspectMode.resizeMode
                }
            },
            update = { pv ->
                pv.player = exoPlayer
                pv.resizeMode = aspectMode.resizeMode
                pv.subtitleView?.visibility = if (hindiSubtitlesEnabled) {
                    android.view.View.GONE
                } else {
                    android.view.View.VISIBLE
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Translated On-Device Live Hinglish / Hindi Subtitle Pill Overlay
        if (hindiSubtitlesEnabled && !liveHindiSubtitleText.isNullOrBlank() && !isInPictureInPictureMode) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .safeDrawingPadding()
                    .padding(horizontal = 20.dp, vertical = if (isControlsVisible) 98.dp else 28.dp)
                    .testTag("live_hindi_subtitle_overlay")
            ) {
                if (hindiVoiceDubEnabled) {
                    val voiceTag = if (dubCharacterVoice == DubCharacterVoice.AUTO_DETECT) {
                        "Voice: ${activeDetectedVoice.label} • ${if (dubLanguageStyle == DubLanguageStyle.HINGLISH) "Hinglish" else "हिन्दी"}"
                    } else {
                        "Voice: ${dubCharacterVoice.label} • ${if (dubLanguageStyle == DubLanguageStyle.HINGLISH) "Hinglish" else "हिन्दी"}"
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color(0xCC111622),
                        border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = voiceTag,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = OfficialGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xCC06080D)
                ) {
                    Text(
                        text = liveHindiSubtitleText.orEmpty(),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        if (enhanceSettings.splitCompare && enhanceSettings.isEnhanced && gpuEnhancerAvailable && !isInPictureInPictureMode) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .safeDrawingPadding()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xBB0A0D14),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = "Original  |  ${enhanceSettings.presetName}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = OfficialGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Gesture Layer (Brightness left, Volume right, Seek horizontal, Double-tap +-10s)
        var horizontalDragActive by remember { mutableStateOf(false) }
        var verticalDragMode by remember { mutableIntStateOf(0) }
        var accumulatedSeekDeltaMs by remember { mutableLongStateOf(0L) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isScreenLocked, playerWidthPx, playerHeightPx, durationMs) {
                    detectTapGestures(
                        onTap = {
                            if (activeSheet != MxPlayerSheet.NONE) {
                                activeSheet = MxPlayerSheet.NONE
                            } else {
                                isControlsVisible = !isControlsVisible
                                lastTapResetToken++
                            }
                        },
                        onDoubleTap = { offset ->
                            if (isScreenLocked) return@detectTapGestures
                            val relX = offset.x / playerWidthPx
                            when {
                                relX < 0.35f -> {
                                    val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                                    exoPlayer.seekTo(target)
                                    positionMs = target
                                    doubleTapFeedbackText = "-10s"
                                }
                                relX > 0.65f -> {
                                    val maxDur = exoPlayer.duration.coerceAtLeast(0L)
                                    val target = if (maxDur > 0L) {
                                        (exoPlayer.currentPosition + 10_000L).coerceAtMost(maxDur)
                                    } else {
                                        exoPlayer.currentPosition + 10_000L
                                    }
                                    exoPlayer.seekTo(target)
                                    positionMs = target
                                    doubleTapFeedbackText = "+10s"
                                }
                                else -> {
                                    if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                }
                            }
                            lastTapResetToken++
                        }
                    )
                }
                .pointerInput(isScreenLocked, playerWidthPx, playerHeightPx, durationMs) {
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            if (isScreenLocked || activeSheet != MxPlayerSheet.NONE) return@detectDragGestures
                            horizontalDragActive = false
                            verticalDragMode = if (startOffset.x < playerWidthPx * 0.5f) 1 else 2
                            accumulatedSeekDeltaMs = 0L
                        },
                        onDrag = { change, dragAmount ->
                            if (isScreenLocked || activeSheet != MxPlayerSheet.NONE) return@detectDragGestures
                            change.consume()

                            if (!horizontalDragActive && abs(dragAmount.x) > abs(dragAmount.y) * 1.35f && abs(dragAmount.x) > 4f) {
                                horizontalDragActive = true
                                verticalDragMode = 0
                            }

                            if (horizontalDragActive) {
                                val deltaMs = ((dragAmount.x / playerWidthPx) * 90_000f).toLong()
                                accumulatedSeekDeltaMs += deltaMs
                                val maxDur = exoPlayer.duration.coerceAtLeast(0L)
                                val basePos = exoPlayer.currentPosition.coerceAtLeast(0L)
                                val previewTarget = if (maxDur > 0L) {
                                    (basePos + accumulatedSeekDeltaMs).coerceIn(0L, maxDur)
                                } else {
                                    (basePos + accumulatedSeekDeltaMs).coerceAtLeast(0L)
                                }
                                val sign = if (accumulatedSeekDeltaMs >= 0) "+" else "-"
                                gestureSeekPreviewText = "${formatPlayerTime(previewTarget)} ($sign${formatPlayerTime(abs(accumulatedSeekDeltaMs))})"
                            } else if (verticalDragMode == 1) {
                                val delta = -dragAmount.y / (playerHeightPx * 0.65f)
                                brightnessLevel = (brightnessLevel + delta).coerceIn(0.05f, 1.0f)
                                activity?.window?.let { win ->
                                    val lp = win.attributes
                                    lp.screenBrightness = brightnessLevel
                                    win.attributes = lp
                                }
                                gestureIsBrightness = true
                                gestureHudProgress = brightnessLevel
                                gestureHudLabel = "Brightness ${(brightnessLevel * 100).roundToInt()}%"
                            } else if (verticalDragMode == 2) {
                                val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                                val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                val deltaSteps = ((-dragAmount.y / (playerHeightPx * 0.55f)) * maxVol).roundToInt()
                                val nextVol = (curVol + deltaSteps).coerceIn(0, maxVol)
                                if (deltaSteps != 0) {
                                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, nextVol, 0)
                                }
                                val pct = ((nextVol.toFloat() / maxVol.toFloat()) * 100f).roundToInt()
                                gestureIsBrightness = false
                                gestureHudProgress = nextVol.toFloat() / maxVol.toFloat()
                                gestureHudLabel = "Volume $pct%"
                            }
                        },
                        onDragEnd = {
                            if (horizontalDragActive && accumulatedSeekDeltaMs != 0L) {
                                val maxDur = exoPlayer.duration.coerceAtLeast(0L)
                                val basePos = exoPlayer.currentPosition.coerceAtLeast(0L)
                                val finalTarget = if (maxDur > 0L) {
                                    (basePos + accumulatedSeekDeltaMs).coerceIn(0L, maxDur)
                                } else {
                                    (basePos + accumulatedSeekDeltaMs).coerceAtLeast(0L)
                                }
                                exoPlayer.seekTo(finalTarget)
                                positionMs = finalTarget
                            }
                            horizontalDragActive = false
                            verticalDragMode = 0
                            accumulatedSeekDeltaMs = 0L
                            gestureSeekPreviewText = null
                        },
                        onDragCancel = {
                            horizontalDragActive = false
                            verticalDragMode = 0
                            accumulatedSeekDeltaMs = 0L
                            gestureSeekPreviewText = null
                        }
                    )
                }
        )

        // Gesture feedback HUDs
        gestureHudLabel?.let { label ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xCC0A0D14),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (gestureIsBrightness) Icons.Rounded.BrightnessHigh else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = Color.White
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Box(
                            modifier = Modifier
                                .width(110.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(gestureHudProgress.coerceIn(0f, 1f))
                                    .background(NetflixRed)
                            )
                        }
                    }
                }
            }
        }

        gestureSeekPreviewText?.let { preview ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xDD080B12),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Text(
                    text = preview,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        doubleTapFeedbackText?.let { feedback ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xCC0A0D14),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .safeDrawingPadding()
                    .padding(top = 68.dp)
            ) {
                Text(
                    text = feedback,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        if (isBuffering && playbackError == null) {
            CircularProgressIndicator(
                color = NetflixRed,
                strokeWidth = 3.5.dp,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        playbackError?.let { err ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xF00B0E16),
                border = BorderStroke(1.dp, NetflixRed.copy(alpha = 0.55f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 360.dp)
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Playback Error",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(text = err, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                playbackError = null
                                isBuffering = true
                                exoPlayer.prepare()
                                exoPlayer.play()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NetflixRed, contentColor = Color.White),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry")
                        }
                        OutlinedButton(
                            onClick = { onOpenInBrowser(activeLaunchData.archiveDetailsUrl) },
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Browser", color = Color.White)
                        }
                    }
                }
            }
        }

        // Locked Screen Unlock Button
        AnimatedVisibility(
            visible = isScreenLocked && isControlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(bottom = 24.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xCC0A0D14),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { isScreenLocked = false }
                    .testTag("mx_unlock_screen_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.LockOpen, contentDescription = "Unlock screen", tint = Color.White)
                    Text("Screen Locked • Tap to Unlock", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Comfortable Netflix-style Player Controls HUD (automatically hidden in PiP)
        AnimatedVisibility(
            visible = !isScreenLocked && isControlsVisible && !isInPictureInPictureMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x55000000))
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xCC000000), Color.Transparent)
                            )
                        )
                        .safeDrawingPadding()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                            onClose()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("mx_player_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Close player",
                            tint = Color.White
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (activeLaunchData.isLiveStream) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = NetflixRed
                                ) {
                                    Text(
                                        text = "LIVE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (activeLaunchData.episodes.size > 1 && currentEpisode != null) {
                                    "${activeLaunchData.title} • ${currentEpisode.title}"
                                } else {
                                    activeLaunchData.title
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = listOfNotNull(
                                activeVariant?.label ?: adaptiveQualityCap.label,
                                detectedVideoResLabel?.let { "Playing $it" }
                            ).distinct().joinToString(" • "),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1
                        )
                    }

                    if (activeLaunchData.episodes.size > 1) {
                        NetflixHudChipButton(
                            icon = Icons.Rounded.List,
                            label = "Ep ${currentEpisodeIndex + 1}/${activeLaunchData.episodes.size}",
                            onClick = { activeSheet = MxPlayerSheet.EPISODES },
                            testTag = "mx_episodes_btn"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    val hudModeLabel = when {
                        currentDataSaverMode == DataSaverMode.UNLIMITED_4K || adaptiveQualityCap == MxAdaptiveQualityCap.UHD_4K -> "4K"
                        adaptiveQualityCap == MxAdaptiveQualityCap.DATA_SAVER || adaptiveQualityCap == MxAdaptiveQualityCap.CAP_480P -> "360p"
                        else -> "HD"
                    }
                    NetflixHudChipButton(
                        icon = if (hudModeLabel == "4K") Icons.Rounded.HighQuality else Icons.Rounded.DataSaverOn,
                        label = hudModeLabel,
                        isAccent = hudModeLabel == "360p" || hudModeLabel == "4K",
                        onClick = {
                            val nextMode = when (currentDataSaverMode) {
                                DataSaverMode.ALWAYS_SAVER -> DataSaverMode.UNLIMITED_4K
                                DataSaverMode.UNLIMITED_4K -> DataSaverMode.AUTO
                                else -> DataSaverMode.UNLIMITED_4K
                            }
                            currentDataSaverMode = nextMode
                            onDataSaverModeChanged(nextMode)
                            val nextCap = when (nextMode) {
                                DataSaverMode.ALWAYS_SAVER -> MxAdaptiveQualityCap.DATA_SAVER
                                DataSaverMode.UNLIMITED_4K -> MxAdaptiveQualityCap.UHD_4K
                                DataSaverMode.ALWAYS_HD -> MxAdaptiveQualityCap.CAP_1080P
                                DataSaverMode.AUTO -> if (NetworkDataSaverHelper.shouldUseLowDataCap(nextMode, networkStatus)) {
                                    MxAdaptiveQualityCap.DATA_SAVER
                                } else {
                                    MxAdaptiveQualityCap.UHD_4K
                                }
                            }
                            applyQualityCap(nextCap)
                            if (nextMode == DataSaverMode.UNLIMITED_4K && variants.size > 1) {
                                val bestIdx = NetworkDataSaverHelper.selectOptimalVariantIndex(
                                    variants = variants,
                                    preferDataSaver = false,
                                    preferHindi = true,
                                    preferUhd4k = true
                                )
                                if (bestIdx != activeVariantIndex) {
                                    pendingSeekRestoreMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                                    activeVariantIndex = bestIdx
                                }
                            }
                            doubleTapFeedbackText = "${nextMode.label} (${NetworkDataSaverHelper.estimateHourlyDataLabel(nextCap.maxBitrateBps, nextMode == DataSaverMode.UNLIMITED_4K)})"
                            lastTapResetToken++
                        },
                        testTag = "mx_data_saver_toggle_btn"
                    )
                    Spacer(modifier = Modifier.width(6.dp))

                    if (gpuEnhancerAvailable) {
                        NetflixHudChipButton(
                            icon = Icons.Rounded.AutoAwesome,
                            label = if (enhanceSettings.isEnhanced) "HD+" else "Orig",
                            isAccent = enhanceSettings.isEnhanced,
                            onClick = {
                                val nextPreset = if (enhanceSettings.isEnhanced) {
                                    PictureEnhancePreset.ORIGINAL
                                } else {
                                    if (currentDataSaverMode == DataSaverMode.UNLIMITED_4K) {
                                        PictureEnhancePreset.UHD_4K_MASTER
                                    } else {
                                        PictureEnhancePreset.AI_VIVID_HD
                                    }
                                }
                                enhanceSettings = PictureEnhanceSettings(
                                    presetName = nextPreset.label,
                                    sharpness = nextPreset.sharpness,
                                    contrast = nextPreset.contrast,
                                    vibrance = nextPreset.vibrance,
                                    shadowLift = nextPreset.shadowLift,
                                    warmth = nextPreset.warmth,
                                    splitCompare = enhanceSettings.splitCompare
                                )
                                doubleTapFeedbackText = if (nextPreset == PictureEnhancePreset.ORIGINAL) {
                                    "Picture Enhancer: Original"
                                } else {
                                    "Picture Enhancer: ${nextPreset.label} ON"
                                }
                                lastTapResetToken++
                            },
                            testTag = "mx_ai_enhance_toggle_btn"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    NetflixHudChipButton(
                        icon = Icons.Rounded.HighQuality,
                        label = detectedVideoResLabel?.substringBefore(" ")
                            ?: activeVariant?.label?.substringBefore(" ")
                            ?: "HD",
                        isAccent = true,
                        onClick = { activeSheet = MxPlayerSheet.QUALITY_GRAPHICS },
                        testTag = "mx_graphics_btn"
                    )
                    Spacer(modifier = Modifier.width(4.dp))

                    if (onEnterPictureInPicture != null) {
                        IconButton(
                            onClick = {
                                isControlsVisible = false
                                onEnterPictureInPicture()
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("mx_pip_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureInPictureAlt,
                                contentDescription = "Picture-in-Picture",
                                tint = Color.White
                            )
                        }
                    }

                    IconButton(
                        onClick = toggleOrientation,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("mx_top_rotate_btn")
                    ) {
                        Icon(
                            imageVector = if (isLandscape) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                            contentDescription = "Toggle landscape",
                            tint = Color.White
                        )
                    }
                }

                // Center Transport Controls
                if (!isBuffering || playbackError == null) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(26.dp)
                    ) {
                        if (activeLaunchData.episodes.size > 1) {
                            IconButton(
                                onClick = {
                                    if (currentEpisodeIndex > 0) {
                                        currentEpisodeIndex--
                                        activeVariantIndex = 0
                                    }
                                },
                                enabled = currentEpisodeIndex > 0,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipPrevious,
                                    contentDescription = "Previous episode",
                                    tint = if (currentEpisodeIndex > 0) Color.White else TextMuted,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                                exoPlayer.seekTo(target)
                                positionMs = target
                                lastTapResetToken++
                            },
                            modifier = Modifier
                                .size(54.dp)
                                .testTag("mx_rewind_10_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay10,
                                contentDescription = "Rewind 10s",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier
                                .size(66.dp)
                                .clip(CircleShape)
                                .clickable {
                                    if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                    lastTapResetToken++
                                }
                                .testTag("mx_play_pause_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                    tint = Color.Black,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                val maxDur = exoPlayer.duration.coerceAtLeast(0L)
                                val target = if (maxDur > 0L) {
                                    (exoPlayer.currentPosition + 10_000L).coerceAtMost(maxDur)
                                } else {
                                    exoPlayer.currentPosition + 10_000L
                                }
                                exoPlayer.seekTo(target)
                                positionMs = target
                                lastTapResetToken++
                            },
                            modifier = Modifier
                                .size(54.dp)
                                .testTag("mx_forward_10_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forward10,
                                contentDescription = "Forward 10s",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        if (activeLaunchData.episodes.size > 1) {
                            IconButton(
                                onClick = {
                                    if (currentEpisodeIndex < activeLaunchData.episodes.lastIndex) {
                                        currentEpisodeIndex++
                                        activeVariantIndex = 0
                                    }
                                },
                                enabled = currentEpisodeIndex < activeLaunchData.episodes.lastIndex,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = "Next episode",
                                    tint = if (currentEpisodeIndex < activeLaunchData.episodes.lastIndex) Color.White else TextMuted,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom Netflix Seekbar + Comfortable Action Strip
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xE6000000))
                            )
                        )
                        .safeDrawingPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val displayedPos = if (isScrubbing) scrubPositionMs else positionMs
                    val safeMax = durationMs.coerceAtLeast(1L)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = formatPlayerTime(displayedPos),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                        Slider(
                            value = (displayedPos.toFloat() / safeMax.toFloat()).coerceIn(0f, 1f),
                            onValueChange = { frac ->
                                isScrubbing = true
                                scrubPositionMs = (frac * safeMax).toLong()
                                lastTapResetToken++
                            },
                            onValueChangeFinished = {
                                exoPlayer.seekTo(scrubPositionMs)
                                positionMs = scrubPositionMs
                                isScrubbing = false
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = NetflixRed,
                                activeTrackColor = NetflixRed,
                                inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mx_seek_slider")
                        )
                        Text(
                            text = if (durationMs > 0L) formatPlayerTime(durationMs) else "--:--",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { isScreenLocked = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("mx_lock_screen_btn")
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = "Lock screen", tint = Color.White)
                        }

                        NetflixHudChipButton(
                            icon = Icons.Rounded.Speed,
                            label = if (playbackSpeed == 1.0f) "1x" else "${playbackSpeed}x",
                            isAccent = playbackSpeed != 1.0f,
                            onClick = { activeSheet = MxPlayerSheet.SPEED },
                            testTag = "mx_speed_btn"
                        )

                        NetflixHudChipButton(
                            icon = Icons.Rounded.Language,
                            label = "Audio",
                            onClick = { activeSheet = MxPlayerSheet.AUDIO_LANGUAGE },
                            testTag = "mx_audio_language_btn"
                        )

                        NetflixHudChipButton(
                            icon = if (isSubtitlesDisabled) Icons.Rounded.ClosedCaptionDisabled else Icons.Rounded.ClosedCaption,
                            label = "CC",
                            isAccent = !isSubtitlesDisabled && textTracks.isNotEmpty(),
                            onClick = { activeSheet = MxPlayerSheet.SUBTITLES },
                            testTag = "mx_subtitles_btn"
                        )

                        NetflixHudChipButton(
                            icon = Icons.Rounded.AspectRatio,
                            label = aspectMode.label,
                            onClick = {
                                val nextOrd = (aspectMode.ordinal + 1) % MxAspectMode.entries.size
                                aspectMode = MxAspectMode.entries[nextOrd]
                                lastTapResetToken++
                            },
                            testTag = "mx_aspect_btn"
                        )

                        IconButton(
                            onClick = {
                                isAudioMuted = !isAudioMuted
                                exoPlayer.volume = if (isAudioMuted) 0f else 1f
                                lastTapResetToken++
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (isAudioMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeDown,
                                contentDescription = if (isAudioMuted) "Unmute" else "Mute",
                                tint = if (isAudioMuted) NetflixRed else Color.White
                            )
                        }
                    }
                }
            }
        }

        // Netflix Auto-Play Next Episode Countdown Card
        if (nextEpisodeCountdownSec >= 0 && !isInPictureInPictureMode && activeLaunchData.episodes.size > 1) {
            val nextEp = activeLaunchData.episodes.getOrNull(currentEpisodeIndex + 1)
            if (nextEp != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xEE0B0E16),
                    border = BorderStroke(1.dp, NetflixRed.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .safeDrawingPadding()
                        .padding(18.dp)
                        .widthIn(max = 310.dp)
                        .testTag("next_episode_countdown_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Next Episode in ${nextEpisodeCountdownSec}s",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                        Text(
                            text = "Ep ${currentEpisodeIndex + 2}: ${nextEp.title}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    nextEpisodeCountdownSec = -1
                                    currentEpisodeIndex++
                                    activeVariantIndex = 0
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Next Ep", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { nextEpisodeCountdownSec = -1 },
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Cancel", color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Bottom Sheet Dialogs
        if (activeSheet != MxPlayerSheet.NONE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { activeSheet = MxPlayerSheet.NONE },
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    color = CinemaSurface,
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {}
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .safeDrawingPadding()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (activeSheet) {
                            MxPlayerSheet.QUALITY_GRAPHICS -> {
                                QualityAndGraphicsSheetContent(
                                    variants = variants,
                                    activeVariantIndex = activeVariantIndex,
                                    embeddedVideoTracks = embeddedVideoTracks,
                                    detectedSourceResolution = detectedVideoResLabel,
                                    adaptiveCap = adaptiveQualityCap,
                                    dataSaverMode = currentDataSaverMode,
                                    networkStatus = networkStatus,
                                    enhanceSettings = enhanceSettings,
                                    gpuEnhancerAvailable = gpuEnhancerAvailable,
                                    aspectMode = aspectMode,
                                    hdAlternativeResults = hdAlternatives,
                                    isSearchingHdAlternatives = isSearchingHd,
                                    onSelectVariant = { idx ->
                                        if (idx != activeVariantIndex && idx in variants.indices) {
                                            pendingSeekRestoreMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                                            activeVariantIndex = idx
                                        }
                                        activeSheet = MxPlayerSheet.NONE
                                    },
                                    onSelectEmbeddedVideoTrack = { track ->
                                        val group = exoPlayer.currentTracks.groups.getOrNull(track.groupIndex)
                                        if (group != null) {
                                            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                                .buildUpon()
                                                .setOverrideForType(
                                                    TrackSelectionOverride(group.mediaTrackGroup, track.trackIndex)
                                                )
                                                .build()
                                        }
                                        activeSheet = MxPlayerSheet.NONE
                                    },
                                    onSelectAdaptiveCap = { cap ->
                                        applyQualityCap(cap)
                                        activeSheet = MxPlayerSheet.NONE
                                    },
                                    onSelectDataSaverMode = { nextMode ->
                                        currentDataSaverMode = nextMode
                                        onDataSaverModeChanged(nextMode)
                                        val cap = when (nextMode) {
                                            DataSaverMode.ALWAYS_SAVER -> MxAdaptiveQualityCap.DATA_SAVER
                                            DataSaverMode.ALWAYS_HD -> MxAdaptiveQualityCap.CAP_1080P
                                            DataSaverMode.UNLIMITED_4K -> MxAdaptiveQualityCap.UHD_4K
                                            DataSaverMode.AUTO -> if (NetworkDataSaverHelper.shouldUseLowDataCap(nextMode, networkStatus)) {
                                                MxAdaptiveQualityCap.DATA_SAVER
                                            } else {
                                                MxAdaptiveQualityCap.UHD_4K
                                            }
                                        }
                                        applyQualityCap(cap)
                                        if (nextMode == DataSaverMode.UNLIMITED_4K && variants.size > 1) {
                                            val bestIdx = NetworkDataSaverHelper.selectOptimalVariantIndex(
                                                variants = variants,
                                                preferDataSaver = false,
                                                preferHindi = true,
                                                preferUhd4k = true
                                            )
                                            if (bestIdx != activeVariantIndex) {
                                                pendingSeekRestoreMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                                                activeVariantIndex = bestIdx
                                            }
                                        }
                                    },
                                    onUpdateEnhanceSettings = { nextSettings ->
                                        enhanceSettings = nextSettings
                                    },
                                    onSelectAspect = { aspectMode = it },
                                    onSearchBetterHdPrint = {
                                        if (!isSearchingHd) {
                                            isSearchingHd = true
                                            coroutineScope.launch {
                                                hdAlternatives = OnlineMovieSearchService.searchHindiOrAlternativeStreams(
                                                    movieTitle = activeLaunchData.title,
                                                    preferHd = true,
                                                    prefer4k = currentDataSaverMode == DataSaverMode.UNLIMITED_4K || adaptiveQualityCap == MxAdaptiveQualityCap.UHD_4K
                                                )
                                                isSearchingHd = false
                                            }
                                        }
                                    },
                                    onSwitchToAlternativeResult = switchToAlternativeStream,
                                    onDownloadActiveVariant = {
                                        val streamUrl = activeVariant?.streamUrl
                                        if (!streamUrl.isNullOrBlank()) {
                                            if (onDownloadStream != null) {
                                                onDownloadStream(activeLaunchData.title, streamUrl)
                                                activeSheet = MxPlayerSheet.NONE
                                            } else {
                                                onOpenInBrowser(streamUrl)
                                            }
                                        }
                                    }
                                )
                            }

                            MxPlayerSheet.AUDIO_LANGUAGE -> {
                                AudioLanguageSheetContent(
                                    audioTracks = audioTracks,
                                    variantsWithLanguage = languageVariants,
                                    activeVariantIndex = activeVariantIndex,
                                    isMuted = isAudioMuted,
                                    hindiSubtitlesEnabled = hindiSubtitlesEnabled,
                                    hindiVoiceDubEnabled = hindiVoiceDubEnabled,
                                    dubLanguageStyle = dubLanguageStyle,
                                    dubCharacterVoice = dubCharacterVoice,
                                    dubSyncPacing = dubSyncPacing,
                                    activeDetectedVoice = activeDetectedVoice,
                                    hindiTranslatorState = hindiTranslatorState,
                                    hasAnySubtitleSource = textTracks.isNotEmpty() || customSubtitles.isNotEmpty(),
                                    isSearchingOnlineSubtitles = isSearchingOnlineSubtitles,
                                    hindiAlternativeResults = hindiAlternatives,
                                    isSearchingHindi = isSearchingHindi,
                                    hindiSearchAttempted = hindiSearchAttempted,
                                    onToggleMute = {
                                        isAudioMuted = !isAudioMuted
                                    },
                                    onToggleHindiSubtitles = { enabled ->
                                        hindiSubtitlesEnabled = enabled
                                    },
                                    onToggleHindiVoiceDub = { enabled ->
                                        hindiVoiceDubEnabled = enabled
                                    },
                                    onSelectDubLanguageStyle = { dubLanguageStyle = it },
                                    onSelectDubCharacterVoice = { dubCharacterVoice = it },
                                    onSelectDubSyncPacing = { dubSyncPacing = it },
                                    onSearchOnlineSubtitles = triggerOnlineSubtitleSearch,
                                    onSelectVariantIndex = { idx ->
                                        if (idx != activeVariantIndex && idx in variants.indices) {
                                            pendingSeekRestoreMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                                            activeVariantIndex = idx
                                        }
                                        activeSheet = MxPlayerSheet.NONE
                                    },
                                    onSelectAudioTrack = { track ->
                                        val group = exoPlayer.currentTracks.groups.getOrNull(track.groupIndex)
                                        if (group != null) {
                                            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                                .buildUpon()
                                                .setOverrideForType(
                                                    TrackSelectionOverride(group.mediaTrackGroup, track.trackIndex)
                                                )
                                                .build()
                                        }
                                        activeSheet = MxPlayerSheet.NONE
                                    },
                                    onSearchHindiAudioStream = {
                                        if (!isSearchingHindi) {
                                            isSearchingHindi = true
                                            hindiSearchAttempted = true
                                            coroutineScope.launch {
                                                hindiAlternatives = OnlineMovieSearchService.searchHindiOrAlternativeStreams(
                                                    movieTitle = activeLaunchData.title,
                                                    desiredLanguage = "Hindi"
                                                )
                                                isSearchingHindi = false
                                            }
                                        }
                                    },
                                    onSwitchToHindiResult = switchToAlternativeStream
                                )
                            }

                            MxPlayerSheet.SUBTITLES -> {
                                SubtitlesSheetContent(
                                    textTracks = textTracks,
                                    isSubtitlesDisabled = isSubtitlesDisabled,
                                    hindiSubtitlesEnabled = hindiSubtitlesEnabled,
                                    dubLanguageStyle = dubLanguageStyle,
                                    isSearchingOnlineSubtitles = isSearchingOnlineSubtitles,
                                    onDisableSubtitles = {
                                        isSubtitlesDisabled = true
                                        hindiSubtitlesEnabled = false
                                        hindiVoiceDubEnabled = false
                                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                            .buildUpon()
                                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                            .build()
                                        activeSheet = MxPlayerSheet.NONE
                                    },
                                    onSelectSubtitleTrack = { track ->
                                        val group = exoPlayer.currentTracks.groups.getOrNull(track.groupIndex)
                                        if (group != null) {
                                            isSubtitlesDisabled = false
                                            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                                .buildUpon()
                                                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                                .setOverrideForType(
                                                    TrackSelectionOverride(group.mediaTrackGroup, track.trackIndex)
                                                )
                                                .build()
                                        }
                                        activeSheet = MxPlayerSheet.NONE
                                    },
                                    onToggleHindiSubtitles = { enabled ->
                                        hindiSubtitlesEnabled = enabled
                                    },
                                    onSelectDubLanguageStyle = { dubLanguageStyle = it },
                                    onSearchOnlineSubtitles = triggerOnlineSubtitleSearch,
                                    onPickSubtitleFile = {
                                        subtitleFilePicker.launch(arrayOf("*/*"))
                                    },
                                    onAddSubtitleUrl = { subUrl ->
                                        val isVtt = subUrl.lowercase().contains(".vtt")
                                        val mime = if (isVtt) MimeTypes.TEXT_VTT else MimeTypes.APPLICATION_SUBRIP
                                        customSubtitles.add(
                                            StreamSubtitleTrack(
                                                label = "Custom URL (${if (isVtt) "VTT" else "SRT"})",
                                                languageCode = "hi",
                                                subtitleUrl = subUrl,
                                                mimeType = mime
                                            )
                                        )
                                        isSubtitlesDisabled = false
                                        pendingSeekRestoreMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                            .buildUpon()
                                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                            .build()
                                        subtitleReloadNonce++
                                        activeSheet = MxPlayerSheet.NONE
                                    }
                                )
                            }

                            MxPlayerSheet.SPEED -> {
                                SpeedSheetContent(
                                    currentSpeed = playbackSpeed,
                                    onSelectSpeed = { speed ->
                                        playbackSpeed = speed
                                        exoPlayer.playbackParameters = PlaybackParameters(speed)
                                        activeSheet = MxPlayerSheet.NONE
                                    }
                                )
                            }

                            MxPlayerSheet.EPISODES -> {
                                EpisodesSheetContent(
                                    launchData = activeLaunchData,
                                    currentEpisodeIndex = currentEpisodeIndex,
                                    onSelectEpisode = { idx ->
                                        currentEpisodeIndex = idx
                                        activeVariantIndex = 0
                                        activeSheet = MxPlayerSheet.NONE
                                    }
                                )
                            }

                            MxPlayerSheet.NONE -> Unit
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NetflixHudChipButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isAccent: Boolean = false,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isAccent) Color(0xCC1E0A0D) else Color(0x990A0D14),
        border = BorderStroke(1.dp, if (isAccent) NetflixRed.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.22f)),
        modifier = Modifier
            .height(40.dp)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isAccent) NetflixRed else Color.White,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

private fun copyPickedSubtitleToCache(context: Context, uri: Uri): StreamSubtitleTrack? {
    return try {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        if (rawBytes.isEmpty()) return null
        val previewHeader = rawBytes.take(128).toByteArray().toString(Charsets.UTF_8)
        val isVtt = previewHeader.contains("WEBVTT", ignoreCase = true) ||
            uri.toString().lowercase().contains(".vtt")
        val ext = if (isVtt) "vtt" else "srt"
        val mime = if (isVtt) MimeTypes.TEXT_VTT else MimeTypes.APPLICATION_SUBRIP

        val dir = File(context.cacheDir, "subtitles").apply { mkdirs() }
        val outFile = File(dir, "custom_sub_${System.currentTimeMillis()}.$ext")
        outFile.writeBytes(rawBytes)

        val displayName = uri.lastPathSegment?.substringAfterLast('/')
            ?.take(28)
            ?.ifBlank { "Custom" }
            ?: "Custom"

        StreamSubtitleTrack(
            label = "$displayName (${ext.uppercase(Locale.US)})",
            languageCode = "hi",
            subtitleUrl = Uri.fromFile(outFile).toString(),
            mimeType = mime
        )
    } catch (_: Exception) {
        null
    }
}

private fun formatPlayerTime(millis: Long): String {
    val totalSec = (millis / 1000L).coerceAtLeast(0L)
    val hrs = totalSec / 3600L
    val mins = (totalSec % 3600L) / 60L
    val secs = totalSec % 60L
    return if (hrs > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
