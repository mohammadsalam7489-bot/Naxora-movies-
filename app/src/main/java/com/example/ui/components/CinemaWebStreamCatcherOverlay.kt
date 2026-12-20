package com.example.ui.components

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.network.OnlineMovieSearchService
import com.example.ui.theme.CinemaCardSurface
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.NetflixRed
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen

/**
 * In-app Smart WebView Stream Catcher.
 * Opens web host pages inside the app and intercepts video/download URLs (.mp4, .mkv, .m3u8,
 * R2/Google file downloads) so movies launch straight into Naxora's GPU-Enhanced MX Player
 * instead of triggering an unwanted Chrome file download to device storage.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CinemaWebStreamCatcherOverlay(
    title: String,
    portalUrl: String,
    onStreamCaptured: (streamUrl: String) -> Unit,
    onDownloadOfflineRequested: (streamUrl: String) -> Unit,
    onOpenExternalBrowser: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pageProgress by remember { mutableIntStateOf(0) }
    var currentUrl by remember(portalUrl) { mutableStateOf(portalUrl) }
    var detectedStreamUrl by remember(portalUrl) { mutableStateOf<String?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var didAutoLaunchCapture by remember(portalUrl) { mutableStateOf(false) }

    BackHandler {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onClose()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                destroy()
            }
            webViewRef = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .safeDrawingPadding()
            .testTag("cinema_web_stream_catcher")
    ) {
        // Dark Top Bar
        Surface(
            color = CinemaSurface,
            border = BorderStroke(1.dp, MidnightBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("web_catcher_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Tap Play/Download inside page to stream in Enhanced HD",
                        style = MaterialTheme.typography.labelSmall,
                        color = OfficialGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = { onOpenExternalBrowser(currentUrl) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Open in external browser",
                        tint = TextSecondary
                    )
                }
            }
        }

        if (pageProgress in 1..99) {
            LinearProgressIndicator(
                progress = { pageProgress / 100f },
                color = NetflixRed,
                trackColor = Color.Black,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(android.graphics.Color.BLACK)
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            mediaPlaybackRequiresUserGesture = false
                            useWideViewPort = true
                            loadWithOverviewMode = true
                            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            userAgentString =
                                "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                pageProgress = newProgress
                            }
                        }

                        setDownloadListener { downloadUrl, _, _, mimetype, _ ->
                            val clean = downloadUrl?.trim().orEmpty()
                            if (clean.startsWith("http://", ignoreCase = true) ||
                                clean.startsWith("https://", ignoreCase = true)
                            ) {
                                val lower = clean.lowercase()
                                val isInstallerOrArchive = lower.endsWith(".apk") ||
                                    lower.endsWith(".exe") ||
                                    lower.endsWith(".zip")
                                val looksLikeVideo = OnlineMovieSearchService.isDirectVideoUrl(clean) ||
                                    mimetype.orEmpty().startsWith("video/", ignoreCase = true) ||
                                    mimetype.orEmpty().contains("octet-stream", ignoreCase = true) ||
                                    !isInstallerOrArchive

                                if (looksLikeVideo && !didAutoLaunchCapture) {
                                    didAutoLaunchCapture = true
                                    detectedStreamUrl = clean
                                    post {
                                        stopLoading()
                                        onStreamCaptured(clean)
                                    }
                                }
                            }
                        }

                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val nextUrl = request?.url?.toString().orEmpty()
                                currentUrl = nextUrl
                                if (OnlineMovieSearchService.isDirectVideoUrl(nextUrl) && !didAutoLaunchCapture) {
                                    didAutoLaunchCapture = true
                                    detectedStreamUrl = nextUrl
                                    view?.post { onStreamCaptured(nextUrl) }
                                    return true
                                }
                                return false
                            }

                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): WebResourceResponse? {
                                val reqUrl = request?.url?.toString().orEmpty()
                                if (reqUrl.startsWith("http", ignoreCase = true) &&
                                    isProbableVideoResourceRequest(reqUrl)
                                ) {
                                    view?.post {
                                        detectedStreamUrl = reqUrl
                                    }
                                }
                                return super.shouldInterceptRequest(view, request)
                            }
                        }

                        loadUrl(portalUrl)
                        webViewRef = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Instant Stream Intercepted Banner when a video/HLS URL is detected on the page
            androidx.compose.animation.AnimatedVisibility(
                visible = !detectedStreamUrl.isNullOrBlank(),
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(14.dp)
            ) {
                detectedStreamUrl?.let { captured ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CinemaCardSurface.copy(alpha = 0.96f),
                        border = BorderStroke(1.5.dp, VerifiedGreen.copy(alpha = 0.8f)),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("detected_stream_play_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = VerifiedGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "HD Video Stream Ready — Watch Without Downloading",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onStreamCaptured(captured) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VerifiedGreen,
                                        contentColor = Color.Black
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Play in Enhanced HD", fontWeight = FontWeight.ExtraBold)
                                }

                                OutlinedButton(
                                    onClick = { onDownloadOfflineRequested(captured) },
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = "Save Offline", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun isProbableVideoResourceRequest(url: String): Boolean {
    val lower = url.lowercase()
    if (".js" in lower || ".css" in lower || ".png" in lower || ".jpg" in lower || ".webp" in lower || ".svg" in lower || ".woff" in lower) {
        return false
    }
    return ".m3u8" in lower ||
        ".mp4" in lower ||
        ".mkv" in lower ||
        ".webm" in lower ||
        "r2.dev/" in lower ||
        "video-downloads.googleusercontent.com/" in lower ||
        "googlevideo.com/videoplayback" in lower
}
