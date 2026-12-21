package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ContinueWatchingEntry
import com.example.model.NetflixProfile
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry
import com.example.model.TitleRating
import com.example.ui.components.ChristmasFestiveBadgePill
import com.example.ui.components.HolidayFairyLightsStrip
import com.example.ui.components.LiveNaxoraLogo
import com.example.ui.components.MovieShowcaseCarousel
import com.example.ui.components.NetflixCategoriesOverlayDialog
import com.example.ui.components.NetflixContinueWatchingShelf
import com.example.ui.components.NetflixProfileAvatarBadge
import com.example.ui.components.NetflixShelfSection
import com.example.ui.components.NetflixTop10ShelfSection
import com.example.ui.components.NetflixUnifiedCatalogRowCard
import com.example.ui.components.SnowflakeCrestSticker
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChristmasCrimson
import com.example.ui.theme.ChristmasGold
import com.example.ui.theme.CinemaCardSurface
import com.example.ui.theme.NetflixRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.NetflixRecommendationEngine

@Composable
fun PremiumScreen(
    movies: List<PremiumMovieEntry>,
    customLinks: List<PremiumMovieEntry>,
    activeProfile: NetflixProfile,
    myListIds: Set<String>,
    continueWatching: List<ContinueWatchingEntry>,
    ratings: Map<String, TitleRating>,
    resolvedPosterUrls: Map<String, String> = emptyMap(),
    isFetchingPosters: Boolean = false,
    onRefreshPosters: () -> Unit = {},
    onOpenSearchTab: () -> Unit = {},
    onOpenMyNetflixTab: () -> Unit = {},
    onOpenAddLinkDialog: () -> Unit = {},
    onPlayMovie: (PremiumMovieEntry) -> Unit,
    onResumeContinueWatching: (ContinueWatchingEntry) -> Unit,
    onRemoveContinueWatching: (ContinueWatchingEntry) -> Unit,
    onToggleMyList: (String) -> Unit,
    onOpenDetails: (PremiumMovieEntry) -> Unit,
    onUpcomingMovieClick: (PremiumMovieEntry) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedCategory by rememberSaveable { mutableStateOf(PremiumMediaCategory.ALL) }
    var selectedGenre by rememberSaveable { mutableStateOf<String?>(null) }
    var showCategoriesOverlay by rememberSaveable { mutableStateOf(false) }

    val availableGenres = remember(movies) {
        NetflixRecommendationEngine.extractAllGenres(movies)
    }

    val filteredCatalog = remember(movies, selectedCategory, selectedGenre) {
        val catMatches = when (selectedCategory) {
            PremiumMediaCategory.ALL -> movies
            PremiumMediaCategory.CLASSICS -> movies.filter {
                it.isClassicPublicDomain || it.category == PremiumMediaCategory.CLASSICS
            }
            PremiumMediaCategory.UPCOMING -> movies.filter { it.isUpcoming }
            else -> movies.filter { it.category == selectedCategory }
        }
        val genreFilter = selectedGenre
        if (genreFilter.isNullOrBlank()) {
            catMatches
        } else {
            catMatches.filter { it.genre.contains(genreFilter, ignoreCase = true) }
        }
    }

    val top10Movies = remember(movies) {
        NetflixRecommendationEngine.buildTop10(movies, seriesOnly = false)
    }

    val (forYouTitle, forYouMovies) = remember(movies, ratings, myListIds, continueWatching) {
        NetflixRecommendationEngine.buildForYouRecommendations(
            catalog = movies,
            ratings = ratings,
            myListIds = myListIds,
            continueWatching = continueWatching
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Authentic Netflix Home Top Bar ("For [Profile]" + Search + Add Link + Profile Avatar)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HolidayFairyLightsStrip(
                        bulbCount = 20,
                        stripHeight = 12.dp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LiveNaxoraLogo(
                                size = 34.dp,
                                cornerRadius = 10.dp,
                                primaryAccent = ChampagneGold,
                                secondaryAccent = NetflixRed,
                                contentDescription = "Naxora Movies"
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "For ${activeProfile.name}",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = TextPrimary
                                )
                                ChristmasFestiveBadgePill(
                                    label = if (activeProfile.isKidsMode) "KIDS CINEMA" else "NAXORA NETFLIX"
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = onOpenAddLinkDialog,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("cinema_add_link_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddLink,
                                    contentDescription = "Save custom movie link",
                                    tint = ChristmasGold
                                )
                            }

                            IconButton(
                                onClick = onRefreshPosters,
                                enabled = !isFetchingPosters,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("premium_refresh_posters_icon")
                            ) {
                                if (isFetchingPosters) {
                                    CircularProgressIndicator(
                                        color = NetflixRed,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Refresh posters",
                                        tint = Color.White
                                    )
                                }
                            }

                            IconButton(
                                onClick = onOpenSearchTab,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("premium_header_search_icon")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Search movies",
                                    tint = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.width(2.dp))

                            NetflixProfileAvatarBadge(
                                profile = activeProfile,
                                size = 30.dp,
                                onClick = onOpenMyNetflixTab
                            )
                        }
                    }

                    // 2. Authentic Netflix Category & Genre Quick Filter Bar
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!selectedGenre.isNullOrBlank()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = Color.White,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable { selectedGenre = null }
                                        .testTag("clear_genre_chip")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = selectedGenre!!,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = Color.Black
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear genre",
                                            tint = Color.Black,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        items(PremiumMediaCategory.entries) { cat ->
                            val isSelected = selectedGenre == null && selectedCategory == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedGenre = null
                                    selectedCategory = cat
                                },
                                leadingIcon = if (isSelected) {
                                    { SnowflakeCrestSticker(size = 14.dp, tint = ChristmasCrimson) }
                                } else {
                                    null
                                },
                                label = {
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelLarge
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
                                    selected = isSelected,
                                    borderColor = ChristmasGold.copy(alpha = 0.25f),
                                    selectedBorderColor = ChristmasGold
                                ),
                                modifier = Modifier.testTag("premium_filter_${cat.id}")
                            )
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = CinemaCardSurface,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { showCategoriesOverlay = true }
                                    .testTag("netflix_categories_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Categories",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "All categories",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Hero Billboard Spotlight
            item {
                Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                    MovieShowcaseCarousel(
                        movies = filteredCatalog,
                        resolvedPosterUrls = resolvedPosterUrls,
                        myListIds = myListIds,
                        onOpenMovie = onPlayMovie,
                        onUpcomingClick = onUpcomingMovieClick,
                        onToggleMyList = { movie -> onToggleMyList(movie.id) },
                        onShowDetails = onOpenDetails
                    )
                }
            }

            if (selectedCategory == PremiumMediaCategory.ALL && selectedGenre == null) {
                // 4. Continue Watching for [Profile]
                if (continueWatching.isNotEmpty()) {
                    item {
                        NetflixContinueWatchingShelf(
                            items = continueWatching,
                            onItemClick = onResumeContinueWatching,
                            onRemoveItem = onRemoveContinueWatching
                        )
                    }
                }

                // 5. Real Top 10 Movies Today
                if (top10Movies.isNotEmpty()) {
                    item {
                        NetflixTop10ShelfSection(
                            title = "Movies in India Today",
                            movies = top10Movies,
                            resolvedPosterUrls = resolvedPosterUrls,
                            onMovieClick = onOpenDetails
                        )
                    }
                }

                // 6. Real Personalized "Because you liked..." / "Top Picks for You"
                if (forYouMovies.isNotEmpty()) {
                    item {
                        NetflixShelfSection(
                            title = forYouTitle,
                            movies = forYouMovies,
                            resolvedPosterUrls = resolvedPosterUrls,
                            onMovieClick = onOpenDetails
                        )
                    }
                }

                // 7. My List
                if (myListIds.isNotEmpty()) {
                    val savedCatalog = movies.filter { it.id in myListIds }
                    if (savedCatalog.isNotEmpty()) {
                        item {
                            NetflixShelfSection(
                                title = "My List",
                                movies = savedCatalog,
                                resolvedPosterUrls = resolvedPosterUrls,
                                onMovieClick = onOpenDetails
                            )
                        }
                    }
                }

                // 8. User Added Links
                if (customLinks.isNotEmpty()) {
                    item {
                        NetflixShelfSection(
                            title = "My Added Links",
                            movies = customLinks,
                            resolvedPosterUrls = resolvedPosterUrls,
                            onMovieClick = onOpenDetails
                        )
                    }
                }

                // 9. Genre & Language Shelves
                val trending = movies.filter { it.isTrending && !it.isUpcoming }
                val bollywood = movies.filter { it.category == PremiumMediaCategory.BOLLYWOOD && !it.isUpcoming }
                val south = movies.filter { it.category == PremiumMediaCategory.SOUTH && !it.isUpcoming }
                val hollywood = movies.filter { it.category == PremiumMediaCategory.HOLLYWOOD && !it.isUpcoming }
                val series = movies.filter { it.category == PremiumMediaCategory.SERIES && !it.isUpcoming }
                val classics = movies.filter { it.isClassicPublicDomain }
                val upcoming = movies.filter { it.isUpcoming }

                if (trending.isNotEmpty()) {
                    item {
                        NetflixShelfSection(
                            title = "Trending Now",
                            movies = trending,
                            resolvedPosterUrls = resolvedPosterUrls,
                            onMovieClick = onOpenDetails
                        )
                    }
                }
                if (bollywood.isNotEmpty()) {
                    item {
                        NetflixShelfSection(
                            title = "Bollywood",
                            movies = bollywood,
                            resolvedPosterUrls = resolvedPosterUrls,
                            onMovieClick = onOpenDetails
                        )
                    }
                }
                if (south.isNotEmpty()) {
                    item {
                        NetflixShelfSection(
                            title = "South Indian Cinema",
                            movies = south,
                            resolvedPosterUrls = resolvedPosterUrls,
                            onMovieClick = onOpenDetails
                        )
                    }
                }
                if (hollywood.isNotEmpty()) {
                    item {
                        NetflixShelfSection(
                            title = "Hollywood",
                            movies = hollywood,
                            resolvedPosterUrls = resolvedPosterUrls,
                            onMovieClick = onOpenDetails
                        )
                    }
                }
                if (series.isNotEmpty()) {
                    item {
                        NetflixShelfSection(
                            title = "Binge-Worthy Series",
                            movies = series,
                            resolvedPosterUrls = resolvedPosterUrls,
                            onMovieClick = onOpenDetails
                        )
                    }
                }
                if (classics.isNotEmpty()) {
                    item {
                        NetflixShelfSection(
                            title = "Playable Online Stream Library",
                            movies = classics,
                            resolvedPosterUrls = resolvedPosterUrls,
                            onMovieClick = onOpenDetails
                        )
                    }
                }
                if (upcoming.isNotEmpty()) {
                    item {
                        NetflixShelfSection(
                            title = "Coming Soon (Dec 2026 – Jan 2027)",
                            movies = upcoming,
                            resolvedPosterUrls = resolvedPosterUrls,
                            onMovieClick = onOpenDetails
                        )
                    }
                }
            } else {
                // Filtered Category / Genre Grid List
                val headerLabel = selectedGenre ?: selectedCategory.label
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "$headerLabel (${filteredCatalog.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        filteredCatalog.forEach { movie ->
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
        }
    }

    if (showCategoriesOverlay) {
        NetflixCategoriesOverlayDialog(
            selectedCategory = selectedCategory,
            selectedGenre = selectedGenre,
            availableGenres = availableGenres,
            onSelectCategory = { selectedCategory = it },
            onSelectGenre = { selectedGenre = it },
            onDismiss = { showCategoriesOverlay = false }
        )
    }
}
