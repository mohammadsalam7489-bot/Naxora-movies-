package com.example.ui.components

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Message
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Shield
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
import com.example.util.ExtractedPageLink
import com.example.util.WebAdAndRedirectShield
import org.json.JSONArray
import java.io.ByteArrayInputStream

/**
 * In-app Smart WebView Stream Catcher with Ad-Shield, Popup Blocker & Series Part Extractor.
 * Opens redirect/series host pages inside the app, strips clickjack ads, blocks off-site ad
 * redirects, surfaces Series Parts/Episodes in a clean tap-bar, and catches MP4/MKV/HLS streams
 * so movies launch straight into Naxora's GPU-Enhanced MX Player.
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
    initialCandidateLinks: List<ExtractedPageLink> = emptyList(),
    modifier: Modifier = Modifier
) {
    var pageProgress by remember { mutableIntStateOf(0) }
    var currentUrl by remember(portalUrl) { mutableStateOf(portalUrl) }
    var detectedStreamUrl by remember(portalUrl) { mutableStateOf<String?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var didAutoLaunchCapture by remember(portalUrl) { mutableStateOf(false) }
    var blockedAdsCount by remember(portalUrl) { mutableIntStateOf(0) }
    var blockedNotice by remember(portalUrl) { mutableStateOf<String?>(null) }
    var canGoBack by remember(portalUrl) { mutableStateOf(false) }
    var extractedLinks by remember(portalUrl) { mutableStateOf(initialCandidateLinks) }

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
        // Dark Top Bar with Ad-Shield status and Previous Page / Close actions
        Surface(
            color = CinemaSurface,
            border = BorderStroke(1.dp, MidnightBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = {
                        val wv = webViewRef
                        if (wv != null && wv.canGoBack()) {
                            wv.goBack()
                        } else {
                            onClose()
                        }
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("web_catcher_prev_page_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (canGoBack) "Previous page" else "Close viewer",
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
                        text = if (extractedLinks.isNotEmpty()) {
                            "Pick Part/Server chip below or tap Download in page"
                        } else {
                            "Ad-Shield Active • Tap Play/Download to stream in HD"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = OfficialGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Shield Pill showing blocked popups/ads/wrong redirects
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = VerifiedGreen.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .heightIn(min = 32.dp)
                        .testTag("ad_shield_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Ad shield active",
                            tint = VerifiedGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (blockedAdsCount > 0) "Shield $blockedAdsCount" else "Shield On",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = VerifiedGreen
                        )
                    }
                }

                IconButton(
                    onClick = { webViewRef?.reload() },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = "Reload page",
                        tint = TextSecondary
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

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("web_catcher_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close stream catcher",
                        tint = Color.White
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

        // Clean Extracted Series Parts / Episode / Server Link Bar
        AnimatedVisibility(visible = extractedLinks.isNotEmpty()) {
            Surface(
                color = CinemaCardSurface,
                border = BorderStroke(1.dp, MidnightBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("detected_parts_strip")
            ) {
                Column(
                    modifier = Modifier.padding(top = 6.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Detected Parts & Clean Links (${extractedLinks.size}) — No Ad Redirects",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(extractedLinks, key = { idx, item -> "${idx}_${item.url}" }) { _, link ->
                            val isDirect = link.isDirectStream
                            Surface(
                                onClick = {
                                    blockedNotice = null
                                    if (isDirect) {
                                        detectedStreamUrl = link.url
                                        onStreamCaptured(link.url)
                                    } else {
                                        webViewRef?.loadUrl(link.url)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isDirect) VerifiedGreen.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.08f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isDirect) VerifiedGreen.copy(alpha = 0.8f) else OfficialGold.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isDirect) Icons.Rounded.PlayArrow else Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = if (isDirect) VerifiedGreen else OfficialGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = link.label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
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
                            javaScriptCanOpenWindowsAutomatically = false
                            setSupportMultipleWindows(false)
                            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            userAgentString =
                                "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                pageProgress = newProgress
                            }

                            override fun onCreateWindow(
                                view: WebView?,
                                isDialog: Boolean,
                                isUserGesture: Boolean,
                                resultMsg: Message?
                            ): Boolean {
                                blockedAdsCount += 1
                                blockedNotice = "Blocked popup ad window"
                                return false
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
                                    lower.endsWith(".zip") ||
                                    WebAdAndRedirectShield.isAdOrMaliciousUrl(clean)

                                if (isInstallerOrArchive) {
                                    blockedAdsCount += 1
                                    blockedNotice = "Blocked suspicious APK/ad download"
                                    return@setDownloadListener
                                }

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
                                val isDirect = OnlineMovieSearchService.isDirectVideoUrl(nextUrl)
                                if (isDirect && !didAutoLaunchCapture) {
                                    didAutoLaunchCapture = true
                                    detectedStreamUrl = nextUrl
                                    view?.post { onStreamCaptured(nextUrl) }
                                    return true
                                }

                                if (!WebAdAndRedirectShield.shouldAllowNavigation(currentUrl, nextUrl, isDirect)) {
                                    blockedAdsCount += 1
                                    val blockedHost = runCatching { Uri.parse(nextUrl).host }.getOrNull() ?: "ad-site"
                                    blockedNotice = "Blocked wrong redirect ($blockedHost)"
                                    return true
                                }

                                blockedNotice = null
                                currentUrl = nextUrl
                                return false
                            }

                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): WebResourceResponse? {
                                val reqUrl = request?.url?.toString().orEmpty()
                                if (WebAdAndRedirectShield.isAdOrMaliciousUrl(reqUrl)) {
                                    view?.post { blockedAdsCount += 1 }
                                    return WebResourceResponse(
                                        "text/plain",
                                        "utf-8",
                                        ByteArrayInputStream(ByteArray(0))
                                    )
                                }
                                if (reqUrl.startsWith("http", ignoreCase = true) &&
                                    isProbableVideoResourceRequest(reqUrl)
                                ) {
                                    view?.post {
                                        detectedStreamUrl = reqUrl
                                    }
                                }
                                return super.shouldInterceptRequest(view, request)
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                canGoBack = view?.canGoBack() == true
                                if (!url.isNullOrBlank()) {
                                    currentUrl = url
                                }
                                view?.evaluateJavascript(WebAdAndRedirectShield.ANTI_AD_AND_DOM_CLEANUP_JS, null)
                                view?.evaluateJavascript(DOM_LINKS_SCAN_JS) { raw ->
                                    val scanned = parseDomScanJson(raw, url ?: currentUrl)
                                    if (scanned.isNotEmpty()) {
                                        extractedLinks = (scanned + extractedLinks)
                                            .distinctBy { it.url }
                                            .take(18)
                                    }
                                }
                            }
                        }

                        loadUrl(portalUrl)
                        webViewRef = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Blocked Wrong Redirect / Ad Notification Toast at top of WebView
            androidx.compose.animation.AnimatedVisibility(
                visible = !blockedNotice.isNullOrBlank(),
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF1F1616).copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.7f)),
                    modifier = Modifier.testTag("blocked_redirect_toast")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Block,
                            contentDescription = null,
                            tint = OfficialGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = blockedNotice.orEmpty(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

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

private const val DOM_LINKS_SCAN_JS: String = """
    (function() {
      try {
        var out = [];
        var seen = {};
        document.querySelectorAll('a[href]').forEach(function(a) {
          var href = a.href || '';
          if (!href || href.indexOf('http') !== 0) return;
          if (seen[href]) return;
          var txt = (a.innerText || a.textContent || '').replace(/\s+/g, ' ').trim();
          var low = (txt + ' ' + href).toLowerCase();
          if (/(ep\s*\d+|episode\s*\d+|part\s*\d+|s\d+e\d+|download|server|stream|watch|720p|1080p|480p|4k|\.mp4|\.mkv|\.m3u8|r2\.dev|filesdl|linkmake|transfer\.it)/.test(low)) {
            seen[href] = true;
            out.push({ label: (txt || 'Stream Link').slice(0, 36), url: href });
          }
        });
        return JSON.stringify(out.slice(0, 18));
      } catch (e) { return '[]'; }
    })();
"""

private fun parseDomScanJson(rawEvaluateResult: String?, pageUrl: String): List<ExtractedPageLink> {
    if (rawEvaluateResult.isNullOrBlank() || rawEvaluateResult == "null") return emptyList()
    return runCatching {
        // evaluateJavascript wraps string return values as a JSON-encoded string literal
        val unwrapped = if (rawEvaluateResult.startsWith("\"") && rawEvaluateResult.endsWith("\"")) {
            org.json.JSONTokener(rawEvaluateResult).nextValue() as? String ?: return emptyList()
        } else {
            rawEvaluateResult
        }
        val arr = JSONArray(unwrapped)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val url = obj.optString("url").trim()
                val label = obj.optString("label").trim()
                if (url.startsWith("http", ignoreCase = true) &&
                    !WebAdAndRedirectShield.isAdOrMaliciousUrl(url) &&
                    url != pageUrl
                ) {
                    val isDirect = OnlineMovieSearchService.isDirectVideoUrl(url)
                    add(
                        ExtractedPageLink(
                            label = label.ifBlank { "Part / Server ${i + 1}" },
                            url = url,
                            isDirectStream = isDirect
                        )
                    )
                }
            }
        }.sortedByDescending { it.isDirectStream }
    }.getOrDefault(emptyList())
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
