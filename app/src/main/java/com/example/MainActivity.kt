package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.analytics.AnalyticsTracker
import com.example.model.CinemaPlayerLaunchData
import com.example.security.ensureFirebaseInitialized
import com.example.ui.WebNexusViewModel
import com.example.ui.components.CinemaVideoPlayerOverlay
import com.example.ui.components.MidnightAtmosphereBackground
import com.example.ui.components.WebNexusSplashOverlay
import com.example.ui.screens.PremiumScreen
import com.example.ui.theme.WebNexusTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ensureFirebaseInitialized(applicationContext)

        enableEdgeToEdge()
        setContent {
            WebNexusTheme {
                NaxoraMoviesAppRoot()
            }
        }
    }
}

@Composable
fun NaxoraMoviesAppRoot(
    viewModel: WebNexusViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val premiumMovies by viewModel.premiumMovies.collectAsStateWithLifecycle()
    val resolvedPosterUrls by viewModel.resolvedPosterUrls.collectAsStateWithLifecycle()
    val isFetchingPosters by viewModel.isFetchingPosters.collectAsStateWithLifecycle()

    var activeCinemaPlayerData by remember { mutableStateOf<CinemaPlayerLaunchData?>(null) }
    var splashFinished by rememberSaveable { mutableStateOf(false) }
    var revealProgress by remember { mutableFloatStateOf(if (splashFinished) 1f else 0f) }

    LaunchedEffect(Unit) {
        AnalyticsTracker.logScreenView(context, "NAXORA_MOVIES")
    }

    val browserUnavailableMsg = stringResource(R.string.browser_unavailable)

    val contentScale = if (splashFinished) 1f else 0.94f + 0.06f * revealProgress
    val contentAlpha = if (splashFinished) 1f else revealProgress.coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize()) {
        MidnightAtmosphereBackground(
            modifier = Modifier.graphicsLayer {
                scaleX = contentScale
                scaleY = contentScale
                alpha = contentAlpha
            }
        ) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
            ) { innerPadding ->
                PremiumScreen(
                    movies = premiumMovies,
                    resolvedPosterUrls = resolvedPosterUrls,
                    isFetchingPosters = isFetchingPosters,
                    onRefreshPosters = { viewModel.refreshMoviePosters(forceRefresh = true) },
                    onOpenMovieUrl = { url ->
                        if (url.isNotBlank() && !openExternalUrl(context, url)) {
                            scope.launch {
                                snackbarHostState.showSnackbar(browserUnavailableMsg)
                            }
                        }
                    },
                    onLaunchInAppPlayer = { launchData ->
                        activeCinemaPlayerData = launchData
                    },
                    onShowCinemaMessage = { msg ->
                        scope.launch {
                            snackbarHostState.showSnackbar(msg)
                        }
                    },
                    onUpcomingMovieClick = { upcoming ->
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "${upcoming.title} releases on ${upcoming.upcomingReleaseDate}. Download is locked until release."
                            )
                        }
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        activeCinemaPlayerData?.let { playerData ->
            CinemaVideoPlayerOverlay(
                launchData = playerData,
                onClose = { activeCinemaPlayerData = null },
                onOpenInBrowser = { url ->
                    activeCinemaPlayerData = null
                    if (url.isNotBlank() && !openExternalUrl(context, url)) {
                        scope.launch {
                            snackbarHostState.showSnackbar(browserUnavailableMsg)
                        }
                    }
                }
            )
        }

        if (!splashFinished) {
            WebNexusSplashOverlay(
                onRevealProgressChanged = { progress -> revealProgress = progress },
                onFinished = {
                    revealProgress = 1f
                    splashFinished = true
                }
            )
        }
    }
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
