package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.data.local.ContinueWatchingEntry
import com.example.model.DownloadStatus
import com.example.model.DownloadedMovieRecord
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry
import com.example.model.TitleRating
import com.example.ui.theme.ChristmasCrimson
import com.example.ui.theme.ChristmasGold
import com.example.ui.theme.ChristmasPine
import com.example.ui.theme.ChristmasSnow
import com.example.ui.theme.CinemaCardSurface
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.NetflixRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen

@Composable
fun NetflixShelfSection(
    title: String,
    movies: List<PremiumMovieEntry>,
    resolvedPosterUrls: Map<String, String>,
    onMovieClick: (PremiumMovieEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    if (movies.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (title.contains("Classic", ignoreCase = true) || title.contains("Coming", ignoreCase = true)) {
                SnowflakeCrestSticker(size = 17.dp)
            } else {
                HollyMistletoeSticker(size = 18.dp)
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(movies, key = { "${title}_${it.id}" }) { movie ->
                NetflixPosterTile(
                    movie = movie,
                    onlinePosterUrl = resolvedPosterUrls[movie.id],
                    onClick = { onMovieClick(movie) }
                )
            }
        }
    }
}

@Composable
fun NetflixContinueWatchingShelf(
    items: List<ContinueWatchingEntry>,
    onItemClick: (ContinueWatchingEntry) -> Unit,
    onRemoveItem: ((ContinueWatchingEntry) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChristmasJingleBellsSticker(size = 18.dp)
            Text(
                text = "Continue Watching",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items, key = { it.id }) { entry ->
                ContinueWatchingTile(
                    entry = entry,
                    onClick = { onItemClick(entry) },
                    onRemoveClick = onRemoveItem?.let { remove -> { remove(entry) } }
                )
            }
        }
    }
}

@Composable
private fun ContinueWatchingTile(
    entry: ContinueWatchingEntry,
    onClick: () -> Unit,
    onRemoveClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val painter = entry.posterUrl?.let { url ->
        rememberAsyncImagePainter(
            model = ImageRequest.Builder(context)
                .data(url)
                .crossfade(true)
                .build()
        )
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = CinemaCardSurface,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(
                    ChristmasSnow.copy(alpha = 0.45f),
                    ChristmasCrimson.copy(alpha = 0.45f),
                    ChristmasGold.copy(alpha = 0.45f)
                )
            )
        ),
        modifier = Modifier
            .width(156.dp)
            .height(104.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("continue_watching_${entry.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (painter != null) {
                Image(
                    painter = painter,
                    contentDescription = entry.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x33000000), Color(0xCC06080E))
                        )
                    )
            )

            ChristmasSnowCapRim(
                height = 4.dp,
                modifier = Modifier.align(Alignment.TopCenter)
            )
            HollyMistletoeSticker(
                size = 16.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
            )

            if (onRemoveClick != null) {
                IconButton(
                    onClick = onRemoveClick,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .minimumInteractiveComponentSize()
                        .testTag("remove_continue_${entry.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Remove ${entry.title}",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = Color(0xBB000000),
                border = BorderStroke(1.5.dp, Color.White),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Resume ${entry.title}",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Color.White.copy(alpha = 0.22f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(entry.progressFraction)
                            .background(NetflixRed)
                    )
                }
            }
        }
    }
}

@Composable
fun NetflixPosterTile(
    movie: PremiumMovieEntry,
    onlinePosterUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val remotePainter = if (!movie.hasOriginalPosterArtwork && !onlinePosterUrl.isNullOrBlank()) {
        rememberAsyncImagePainter(
            model = ImageRequest.Builder(context)
                .data(onlinePosterUrl)
                .addHeader(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                )
                .crossfade(true)
                .build()
        )
    } else {
        null
    }
    val hasLoadedOnlinePoster = remotePainter?.state is AsyncImagePainter.State.Success

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = CinemaCardSurface,
        border = BorderStroke(
            1.05.dp,
            Brush.linearGradient(
                listOf(
                    ChristmasSnow.copy(alpha = 0.55f),
                    ChristmasCrimson.copy(alpha = 0.55f),
                    ChristmasGold.copy(alpha = 0.48f)
                )
            )
        ),
        modifier = modifier
            .width(118.dp)
            .height(174.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("premium_movie_card_${movie.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!hasLoadedOnlinePoster) {
                Image(
                    painter = painterResource(id = movie.posterResId),
                    contentDescription = movie.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (remotePainter != null) {
                Image(
                    painter = remotePainter,
                    contentDescription = movie.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Subtle bottom readability gradient when displaying title fallback
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = if (movie.hasOriginalPosterArtwork || hasLoadedOnlinePoster) {
                                listOf(Color.Transparent, Color(0x44000000), Color(0xC805070C))
                            } else {
                                listOf(Color(0x55000000), Color(0xAA05070C), Color(0xEE05070C))
                            }
                        )
                    )
            )

            // Festive snow frost cap + Christmas sticker on every poster image
            ChristmasSnowCapRim(
                height = 5.dp,
                modifier = Modifier.align(Alignment.TopCenter)
            )
            ChristmasCornerSticker(
                seedKey = movie.id,
                size = 21.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
            )

            // Minimal badge: Upcoming date or HD
            if (movie.isUpcoming) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Color(0xCC111722),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                        Text(
                            text = movie.upcomingReleaseDate.take(10),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            } else if (movie.isTrending || movie.releaseBadge.contains("SAVED LINK")) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = NetflixRed,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                ) {
                    Text(
                        text = if (movie.releaseBadge.contains("SAVED LINK")) "LINK" else "HD",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }

            if (!movie.hasOriginalPosterArtwork && !hasLoadedOnlinePoster) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        shadow = Shadow(
                            color = Color.Black,
                            offset = Offset(0f, 2f),
                            blurRadius = 8f
                        )
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 8.dp)
                )
            }

            // Crisp bottom title caption on poster
            Text(
                text = movie.title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 7.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun NetflixUnifiedCatalogRowCard(
    movie: PremiumMovieEntry,
    onlinePosterUrl: String?,
    isInMyList: Boolean,
    onPlayClick: () -> Unit,
    onToggleMyList: () -> Unit,
    onOpenDetails: () -> Unit
) {
    val context = LocalContext.current
    val remotePainter = if (!movie.hasOriginalPosterArtwork && !onlinePosterUrl.isNullOrBlank()) {
        rememberAsyncImagePainter(
            model = ImageRequest.Builder(context)
                .data(onlinePosterUrl)
                .crossfade(true)
                .build()
        )
    } else {
        null
    }
    val hasLoadedOnlinePoster = remotePainter?.state is AsyncImagePainter.State.Success

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CinemaCardSurface,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(
                    ChristmasCrimson.copy(alpha = 0.45f),
                    ChristmasGold.copy(alpha = 0.4f),
                    ChristmasPine.copy(alpha = 0.4f)
                )
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpenDetails)
            .testTag("unified_catalog_card_${movie.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(74.dp)
                    .height(106.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1A202E))
            ) {
                if (!hasLoadedOnlinePoster) {
                    Image(
                        painter = painterResource(id = movie.posterResId),
                        contentDescription = movie.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (remotePainter != null) {
                    Image(
                        painter = remotePainter,
                        contentDescription = movie.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                ChristmasSnowCapRim(
                    height = 4.dp,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
                ChristmasCornerSticker(
                    seedKey = movie.id,
                    size = 16.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                )
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = NetflixRed,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                ) {
                    Text(
                        text = if (movie.isClassicPublicDomain) "STREAM" else "LINK",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = listOfNotNull(
                        movie.releaseYear.takeIf { it.isNotBlank() },
                        movie.category.label,
                        movie.languages.joinToString(", ").takeIf { it.isNotBlank() }
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onPlayClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("open_movie_link_${movie.id}")
                    ) {
                        Icon(
                            imageVector = if (movie.isUpcoming) Icons.Rounded.Lock else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (movie.isUpcoming) "Coming Soon" else "Play",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    IconButton(
                        onClick = onToggleMyList,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (isInMyList) Icons.Rounded.Check else Icons.Rounded.Add,
                            contentDescription = "My List",
                            tint = if (isInMyList) NetflixRed else Color.White
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetflixMovieDetailSheet(
    movie: PremiumMovieEntry,
    onlinePosterUrl: String?,
    isInMyList: Boolean,
    isCustomLink: Boolean,
    matchPercent: Int = 92,
    currentRating: TitleRating = TitleRating.NONE,
    downloadRecord: DownloadedMovieRecord? = null,
    isReminderSet: Boolean = false,
    similarMovies: List<PremiumMovieEntry> = emptyList(),
    resolvedPosterUrls: Map<String, String> = emptyMap(),
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
    onOpenInBrowser: () -> Unit,
    onToggleMyList: () -> Unit,
    onRate: (TitleRating) -> Unit = {},
    onShare: () -> Unit = {},
    onDownload: () -> Unit = {},
    onToggleReminder: () -> Unit = {},
    onSelectSimilarMovie: (PremiumMovieEntry) -> Unit = {},
    onDeleteCustomLink: (() -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    var showRatePicker by remember(movie.id) { mutableStateOf(false) }

    val remotePainter = if (!movie.hasOriginalPosterArtwork && !onlinePosterUrl.isNullOrBlank()) {
        rememberAsyncImagePainter(
            model = ImageRequest.Builder(context)
                .data(onlinePosterUrl)
                .crossfade(true)
                .build()
        )
    } else {
        null
    }
    val hasLoadedOnlinePoster = remotePainter?.state is AsyncImagePainter.State.Success

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CinemaSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .background(CinemaCardSurface)
            ) {
                if (!hasLoadedOnlinePoster) {
                    Image(
                        painter = painterResource(id = movie.posterResId),
                        contentDescription = movie.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (remotePainter != null) {
                    Image(
                        painter = remotePainter,
                        contentDescription = movie.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x22000000), Color(0xF50A0D14))
                            )
                        )
                )
                ChristmasSnowCapRim(
                    height = 6.dp,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
                HolidayFairyLightsStrip(
                    bulbCount = 18,
                    stripHeight = 14.dp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
                SantaHatSticker(
                    size = 28.dp,
                    tiltDegrees = -14f,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 12.dp, top = 16.dp)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(Color(0x99000000))
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextPrimary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "$matchPercent% Match",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = VerifiedGreen
                    )
                    Text(
                        text = movie.releaseYear.ifBlank { "2026" },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MidnightSurfaceHigh,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                    ) {
                        Text(
                            text = movie.qualityOptions.firstOrNull()?.substringBefore(" ") ?: "HD",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = movie.durationOrSeasons,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = listOfNotNull(
                        movie.category.label,
                        movie.genre,
                        movie.languages.joinToString(", ")
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                if (movie.features.isNotEmpty()) {
                    Text(
                        text = movie.features.joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Primary Play / Remind Me Button
                Button(
                    onClick = {
                        if (movie.isUpcoming) {
                            onToggleReminder()
                        } else {
                            onDismiss()
                            onPlay()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (movie.isUpcoming && isReminderSet) MidnightSurfaceHigh else Color.White,
                        contentColor = if (movie.isUpcoming && isReminderSet) Color.White else Color.Black
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("detail_play_btn")
                ) {
                    Icon(
                        imageVector = when {
                            movie.isUpcoming && isReminderSet -> Icons.Rounded.NotificationsActive
                            movie.isUpcoming -> Icons.Rounded.NotificationsNone
                            else -> Icons.Rounded.PlayArrow
                        },
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            movie.isUpcoming && isReminderSet -> "Reminder Set (${movie.upcomingReleaseDate})"
                            movie.isUpcoming -> "Remind Me • ${movie.upcomingReleaseDate}"
                            downloadRecord?.status == DownloadStatus.SUCCESSFUL -> "Play Downloaded Offline"
                            movie.isClassicPublicDomain -> "Play"
                            else -> "Watch / Stream"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                // Real Download / Open Browser Button
                if (!movie.isUpcoming && movie.directRedirectUrl.isNotBlank()) {
                    val isDownloaded = downloadRecord?.status == DownloadStatus.SUCCESSFUL
                    val isDownloading = downloadRecord?.status == DownloadStatus.RUNNING ||
                        downloadRecord?.status == DownloadStatus.PENDING

                    Button(
                        onClick = {
                            if (isDownloaded) {
                                onDismiss()
                                onPlay()
                            } else {
                                onDownload()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF232938),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("detail_download_btn")
                    ) {
                        Icon(
                            imageVector = if (isDownloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                            contentDescription = null,
                            tint = if (isDownloaded) VerifiedGreen else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                isDownloaded -> "Downloaded for Offline"
                                isDownloading -> "Downloading ${downloadRecord?.progressPercent ?: 0}%"
                                else -> "Download"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (isDownloaded) VerifiedGreen else Color.White
                        )
                    }

                    if (isDownloading && downloadRecord != null) {
                        LinearProgressIndicator(
                            progress = { (downloadRecord.progressPercent / 100f).coerceIn(0f, 1f) },
                            color = NetflixRed,
                            trackColor = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                        )
                    }
                }

                // Netflix 3-Action Icon Bar: My List | Rate | Share (plus Browser)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onToggleMyList)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("detail_mylist_btn")
                    ) {
                        Icon(
                            imageVector = if (isInMyList) Icons.Rounded.Check else Icons.Rounded.Add,
                            contentDescription = "My List",
                            tint = if (isInMyList) NetflixRed else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (isInMyList) "My List ✓" else "My List",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isInMyList) NetflixRed else TextSecondary
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showRatePicker = !showRatePicker }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("detail_rate_toggle_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ThumbUp,
                            contentDescription = "Rate",
                            tint = if (currentRating != TitleRating.NONE) NetflixRed else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (currentRating == TitleRating.NONE) "Rate" else currentRating.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (currentRating != TitleRating.NONE) NetflixRed else TextSecondary
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onShare)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("detail_share_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Share",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }

                    if (!movie.isUpcoming && movie.directRedirectUrl.isNotBlank()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onDismiss()
                                    onOpenInBrowser()
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Open in browser",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Browser",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                if (showRatePicker) {
                    NetflixRatingSelectorRow(
                        currentRating = currentRating,
                        onSelectRating = { r ->
                            onRate(r)
                            showRatePicker = false
                        }
                    )
                }

                if (isCustomLink && onDeleteCustomLink != null) {
                    TextButton(
                        onClick = {
                            onDismiss()
                            onDeleteCustomLink()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = NetflixRed)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Remove Saved Link", color = NetflixRed)
                    }
                }

                if (similarMovies.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    NetflixMoreLikeThisSection(
                        similarMovies = similarMovies,
                        resolvedPosterUrls = resolvedPosterUrls,
                        onSelectMovie = onSelectSimilarMovie
                    )
                }
            }
        }
    }
}

@Composable
fun AddCustomMovieLinkDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, url: String, language: String, category: PremiumMediaCategory) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var language by remember { mutableStateOf("Hindi") }
    var selectedCategory by remember { mutableStateOf(PremiumMediaCategory.BOLLYWOOD) }

    val selectableCategories = listOf(
        PremiumMediaCategory.BOLLYWOOD,
        PremiumMediaCategory.SOUTH,
        PremiumMediaCategory.HOLLYWOOD,
        PremiumMediaCategory.SERIES
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CinemaSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = "Save Movie Link",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Movie Title") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NetflixRed,
                        unfocusedBorderColor = MidnightBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = NetflixRed,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_link_title_input")
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Movie / Stream URL (https://...)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NetflixRed,
                        unfocusedBorderColor = MidnightBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = NetflixRed,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_link_url_input")
                )
                OutlinedTextField(
                    value = language,
                    onValueChange = { language = it },
                    label = { Text("Language (Hindi / English / Dual)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NetflixRed,
                        unfocusedBorderColor = MidnightBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = NetflixRed,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(selectableCategories) { cat ->
                        val selected = selectedCategory == cat
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) NetflixRed else MidnightSurfaceHigh,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedCategory = cat }
                        ) {
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, url, language, selectedCategory) },
                enabled = title.isNotBlank() && url.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = NetflixRed, contentColor = Color.White),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
