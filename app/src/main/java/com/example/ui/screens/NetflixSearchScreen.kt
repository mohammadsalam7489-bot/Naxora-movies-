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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.data.network.OnlineMovieSearchService
import com.example.data.network.OnlineMovieSearchState
import com.example.model.OnlineMovieSearchResult
import com.example.model.PremiumMovieEntry
import com.example.ui.components.NetflixUnifiedCatalogRowCard
import com.example.ui.components.OnlineMovieSearchPanel
import com.example.ui.theme.CinemaCardSurface
import com.example.ui.theme.NetflixRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun NetflixSearchScreen(
    movies: List<PremiumMovieEntry>,
    resolvedPosterUrls: Map<String, String>,
    myListIds: Set<String>,
    recentSearches: List<String>,
    onAddRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onToggleMyList: (String) -> Unit,
    onPlayMovie: (PremiumMovieEntry) -> Unit,
    onOpenDetails: (PremiumMovieEntry) -> Unit,
    onWatchOnlineResult: (OnlineMovieSearchResult) -> Unit,
    onOpenUrl: (String) -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToHome)

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var preferHindiOnly by rememberSaveable { mutableStateOf(true) }
    val coroutineScope = rememberCoroutineScope()
    var onlineSearchJob by remember { mutableStateOf<Job?>(null) }
    var onlineSearchState by remember { mutableStateOf<OnlineMovieSearchState>(OnlineMovieSearchState.Idle) }

    LaunchedEffect(searchQuery, preferHindiOnly) {
        val clean = searchQuery.trim()
        if (clean.length < 2) {
            onlineSearchJob?.cancel()
            onlineSearchState = OnlineMovieSearchState.Idle
        } else {
            delay(420L)
            onAddRecentSearch(clean)
            onlineSearchJob?.cancel()
            onlineSearchState = OnlineMovieSearchState.Loading(clean)
            onlineSearchJob = coroutineScope.launch {
                onlineSearchState = OnlineMovieSearchService.searchLegalMoviesOnline(
                    query = clean,
                    preferHindiOnly = preferHindiOnly
                )
            }
        }
    }

    val matchedCatalog = remember(movies, searchQuery, preferHindiOnly) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) {
            emptyList()
        } else {
            val base = movies.filter { item ->
                item.title.lowercase().contains(q) ||
                    item.category.label.lowercase().contains(q) ||
                    item.genre.lowercase().contains(q) ||
                    item.releaseYear.lowercase().contains(q) ||
                    item.languages.any { it.lowercase().contains(q) }
            }
            if (preferHindiOnly) {
                val hindiHits = base.filter { item -> item.languages.any { it.contains("hindi", ignoreCase = true) } }
                if (hindiHits.isNotEmpty()) hindiHits else base
            } else {
                base
            }
        }
    }

    val recommendedIdleList = remember(movies) {
        movies.filter { !it.isUpcoming }.sortedByDescending { it.isTrending }.take(18)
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Search",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CinemaCardSurface,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search shows, movies, genres or Hindi titles…",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                                    cursorBrush = SolidColor(NetflixRed),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(
                                        onSearch = {
                                            val clean = searchQuery.trim()
                                            if (clean.length >= 2) {
                                                onAddRecentSearch(clean)
                                                onlineSearchJob?.cancel()
                                                onlineSearchState = OnlineMovieSearchState.Loading(clean)
                                                onlineSearchJob = coroutineScope.launch {
                                                    onlineSearchState = OnlineMovieSearchService.searchLegalMoviesOnline(
                                                        query = clean,
                                                        preferHindiOnly = preferHindiOnly
                                                    )
                                                }
                                            }
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp)
                                        .testTag("netflix_tab_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        searchQuery = ""
                                        onlineSearchJob?.cancel()
                                        onlineSearchState = OnlineMovieSearchState.Idle
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = TextSecondary)
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = preferHindiOnly,
                            onClick = { preferHindiOnly = true },
                            label = { Text("Hindi Only", fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VerifiedGreen,
                                selectedLabelColor = Color.Black,
                                containerColor = CinemaCardSurface,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("search_filter_hindi_only")
                        )
                        FilterChip(
                            selected = !preferHindiOnly,
                            onClick = { preferHindiOnly = false },
                            label = { Text("All Languages", fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color.White,
                                selectedLabelColor = Color.Black,
                                containerColor = CinemaCardSurface,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("search_filter_all_languages")
                        )
                    }

                    if (searchQuery.isBlank() && recentSearches.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Searches",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextSecondary
                            )
                            TextButton(
                                onClick = onClearRecentSearches,
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Clear", color = NetflixRed)
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(recentSearches) { term ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = CinemaCardSurface,
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { searchQuery = term }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.History, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                                        Text(term, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (searchQuery.trim().isEmpty()) {
                item {
                    Text(
                        text = "Recommended TV Shows & Movies",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                }

                items(recommendedIdleList, key = { "rec_${it.id}" }) { movie ->
                    RecommendedSearchRow(
                        movie = movie,
                        onlinePosterUrl = resolvedPosterUrls[movie.id],
                        onCardClick = { onOpenDetails(movie) },
                        onPlayClick = { onPlayMovie(movie) },
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                }
            } else {
                if (matchedCatalog.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Top Results (${matchedCatalog.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            matchedCatalog.forEach { movie ->
                                NetflixUnifiedCatalogRowCard(
                                    movie = movie,
                                    onlinePosterUrl = resolvedPosterUrls[movie.id],
                                    isInMyList = movie.id in myListIds,
                                    onPlayClick = { onPlayMovie(movie) },
                                    onToggleMyList = { onToggleMyList(movie.id) },
                                    onOpenDetails = { onOpenDetails(movie) }
                                )
                            }
                        }
                    }
                }

                if (onlineSearchState !is OnlineMovieSearchState.Idle) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                            OnlineMovieSearchPanel(
                                searchState = onlineSearchState,
                                myListIds = myListIds,
                                onToggleMyList = { item -> onToggleMyList("online_${item.id}") },
                                onDismissSearch = {
                                    onlineSearchJob?.cancel()
                                    onlineSearchState = OnlineMovieSearchState.Idle
                                },
                                onWatchOnline = onWatchOnlineResult,
                                onOpenUrl = onOpenUrl
                            )
                        }
                    }
                }

                if (matchedCatalog.isEmpty() && onlineSearchState is OnlineMovieSearchState.Empty) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Movie, contentDescription = null, tint = TextMuted, modifier = Modifier.size(34.dp))
                            Text(
                                text = "No exact match for \"$searchQuery\"",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecommendedSearchRow(
    movie: PremiumMovieEntry,
    onlinePosterUrl: String?,
    onCardClick: () -> Unit,
    onPlayClick: () -> Unit,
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
        shape = RoundedCornerShape(10.dp),
        color = CinemaCardSurface,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onCardClick)
            .testTag("search_recommended_${movie.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(126.dp)
                    .height(74.dp)
                    .background(Color(0xFF151B28))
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
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, Color(0x55000000))
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${movie.releaseYear} • ${movie.category.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1
                )
            }

            IconButton(
                onClick = onPlayClick,
                modifier = Modifier
                    .padding(end = 6.dp)
                    .minimumInteractiveComponentSize()
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    border = BorderStroke(1.5.dp, Color.White),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play ${movie.title}",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
