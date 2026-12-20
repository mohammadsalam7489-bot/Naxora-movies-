package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.model.PremiumMovieEntry
import com.example.ui.theme.ChristmasCrimson
import com.example.ui.theme.ChristmasGold
import com.example.ui.theme.CinemaCardSurface
import com.example.ui.theme.NetflixRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.NetflixRecommendationEngine

private enum class NewAndHotFilter(val label: String) {
    COMING_SOON("Coming Soon"),
    EVERYONES_WATCHING("Everyone's Watching"),
    TOP_10_MOVIES("Top 10 Movies"),
    TOP_10_SERIES("Top 10 Series")
}

@Composable
fun NetflixNewAndHotScreen(
    movies: List<PremiumMovieEntry>,
    resolvedPosterUrls: Map<String, String>,
    myListIds: Set<String>,
    reminderIds: Set<String>,
    onPlayMovie: (PremiumMovieEntry) -> Unit,
    onOpenDetails: (PremiumMovieEntry) -> Unit,
    onToggleMyList: (PremiumMovieEntry) -> Unit,
    onToggleReminder: (PremiumMovieEntry) -> Unit,
    onShareMovie: (PremiumMovieEntry) -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToHome)

    var activeFilter by rememberSaveable { mutableStateOf(NewAndHotFilter.COMING_SOON) }

    val feedItems = remember(movies, activeFilter) {
        when (activeFilter) {
            NewAndHotFilter.COMING_SOON -> movies.filter { it.isUpcoming }
            NewAndHotFilter.EVERYONES_WATCHING -> movies.filter { !it.isUpcoming && it.isTrending }.take(18)
            NewAndHotFilter.TOP_10_MOVIES -> NetflixRecommendationEngine.buildTop10(movies, seriesOnly = false)
            NewAndHotFilter.TOP_10_SERIES -> NetflixRecommendationEngine.buildTop10(movies, seriesOnly = true)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "New & Hot",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(NewAndHotFilter.entries) { filter ->
                            val selected = activeFilter == filter
                            FilterChip(
                                selected = selected,
                                onClick = { activeFilter = filter },
                                label = {
                                    Text(
                                        text = filter.label,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color.White,
                                    selectedLabelColor = Color.Black,
                                    containerColor = CinemaCardSurface,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = Color.White.copy(alpha = 0.16f),
                                    selectedBorderColor = Color.White
                                ),
                                modifier = Modifier.testTag("new_hot_filter_${filter.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (feedItems.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No titles available in this section right now.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                }
            } else {
                itemsIndexed(feedItems, key = { idx, it -> "${activeFilter.name}_${idx}_${it.id}" }) { index, movie ->
                    NewAndHotFeedCard(
                        rankBadge = if (activeFilter == NewAndHotFilter.TOP_10_MOVIES ||
                            activeFilter == NewAndHotFilter.TOP_10_SERIES
                        ) {
                            "#${index + 1} Today"
                        } else if (movie.isUpcoming) {
                            "Coming ${movie.upcomingReleaseDate}"
                        } else {
                            movie.releaseBadge.ifBlank { "Now Streaming" }
                        },
                        movie = movie,
                        onlinePosterUrl = resolvedPosterUrls[movie.id],
                        isInMyList = movie.id in myListIds,
                        isReminderSet = movie.id in reminderIds,
                        onCardClick = { onOpenDetails(movie) },
                        onPlayClick = { onPlayMovie(movie) },
                        onToggleMyList = { onToggleMyList(movie) },
                        onToggleReminder = { onToggleReminder(movie) },
                        onShareClick = { onShareMovie(movie) },
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun NewAndHotFeedCard(
    rankBadge: String,
    movie: PremiumMovieEntry,
    onlinePosterUrl: String?,
    isInMyList: Boolean,
    isReminderSet: Boolean,
    onCardClick: () -> Unit,
    onPlayClick: () -> Unit,
    onToggleMyList: () -> Unit,
    onToggleReminder: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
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
    val hasLoaded = remotePainter?.state is AsyncImagePainter.State.Success

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CinemaCardSurface,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(
                    ChristmasCrimson.copy(alpha = 0.4f),
                    ChristmasGold.copy(alpha = 0.35f)
                )
            )
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onCardClick)
            .testTag("new_hot_card_${movie.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(206.dp)
                    .background(Color(0xFF101520))
            ) {
                if (!hasLoaded) {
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
                                listOf(Color(0x22000000), Color(0xDC080B12))
                            )
                        )
                )

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = NetflixRed,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = rankBadge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = listOfNotNull(
                        movie.releaseYear.takeIf { it.isNotBlank() },
                        movie.genre,
                        movie.languages.joinToString(", ")
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )

                if (movie.features.isNotEmpty()) {
                    Text(
                        text = movie.features.joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (movie.isUpcoming) {
                        Button(
                            onClick = onToggleReminder,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isReminderSet) Color(0xFF232A3B) else Color.White,
                                contentColor = if (isReminderSet) Color.White else Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("remind_me_btn_${movie.id}")
                        ) {
                            Icon(
                                imageVector = if (isReminderSet) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isReminderSet) "Reminder Set" else "Remind Me",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Button(
                            onClick = onPlayClick,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Play", fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onToggleMyList)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (isInMyList) Icons.Rounded.Check else Icons.Rounded.Add,
                                contentDescription = "My List",
                                tint = if (isInMyList) NetflixRed else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Text("My List", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onShareClick)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Text("Share", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}
