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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.model.NetflixProfile
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry
import com.example.model.TitleRating
import com.example.ui.theme.CinemaCardSurface
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.NetflixRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun NetflixTop10ShelfSection(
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
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = NetflixRed
            ) {
                Text(
                    text = "TOP 10",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            itemsIndexed(movies, key = { idx, it -> "top10_${idx}_${it.id}" }) { index, movie ->
                Top10RankedPosterCard(
                    rank = index + 1,
                    movie = movie,
                    onlinePosterUrl = resolvedPosterUrls[movie.id],
                    onClick = { onMovieClick(movie) }
                )
            }
        }
    }
}

@Composable
private fun Top10RankedPosterCard(
    rank: Int,
    movie: PremiumMovieEntry,
    onlinePosterUrl: String?,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(if (rank >= 10) 156.dp else 144.dp)
            .height(172.dp)
            .clickable(onClick = onClick)
            .testTag("top10_card_${rank}_${movie.id}")
    ) {
        // Oversized outlined rank numeral tucked behind the left edge of the poster
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-2).dp, y = 10.dp)
        ) {
            Text(
                text = rank.toString(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 86.sp,
                    fontWeight = FontWeight.Black,
                    drawStyle = Stroke(width = 7f, join = StrokeJoin.Round)
                ),
                color = Color.White.copy(alpha = 0.85f)
            )
            Text(
                text = rank.toString(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 86.sp,
                    fontWeight = FontWeight.Black
                ),
                color = Color(0xFF0A0E18)
            )
        }

        NetflixPosterTile(
            movie = movie,
            onlinePosterUrl = onlinePosterUrl,
            onClick = onClick,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(114.dp)
                .height(168.dp)
        )
    }
}

@Composable
fun NetflixProfileAvatarBadge(
    profile: NetflixProfile,
    size: Dp = 32.dp,
    onClick: (() -> Unit)? = null
) {
    val bgColor = Color(profile.avatarColorHex)
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.5f)),
        modifier = Modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = if (profile.isKidsMode) "KIDS" else profile.name.take(1).uppercase(),
                style = if (profile.isKidsMode) {
                    MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp)
                } else {
                    MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
                },
                color = Color.White
            )
        }
    }
}

@Composable
fun NetflixRatingSelectorRow(
    currentRating: TitleRating,
    onSelectRating: (TitleRating) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MidnightSurfaceHigh,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            RatingChoiceButton(
                icon = Icons.Rounded.ThumbDown,
                label = "Not for me",
                selected = currentRating == TitleRating.THUMBS_DOWN,
                onClick = {
                    onSelectRating(
                        if (currentRating == TitleRating.THUMBS_DOWN) TitleRating.NONE else TitleRating.THUMBS_DOWN
                    )
                },
                testTag = "rate_thumbs_down"
            )
            RatingChoiceButton(
                icon = Icons.Rounded.ThumbUp,
                label = "I like this",
                selected = currentRating == TitleRating.THUMBS_UP,
                onClick = {
                    onSelectRating(
                        if (currentRating == TitleRating.THUMBS_UP) TitleRating.NONE else TitleRating.THUMBS_UP
                    )
                },
                testTag = "rate_thumbs_up"
            )
            RatingChoiceButton(
                icon = if (currentRating == TitleRating.DOUBLE_THUMBS_UP) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                label = "Love this!",
                selected = currentRating == TitleRating.DOUBLE_THUMBS_UP,
                onClick = {
                    onSelectRating(
                        if (currentRating == TitleRating.DOUBLE_THUMBS_UP) TitleRating.NONE else TitleRating.DOUBLE_THUMBS_UP
                    )
                },
                testTag = "rate_love"
            )
        }
    }
}

@Composable
private fun RatingChoiceButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) NetflixRed else Color.White,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) NetflixRed else TextSecondary
        )
    }
}

@Composable
fun NetflixMoreLikeThisSection(
    similarMovies: List<PremiumMovieEntry>,
    resolvedPosterUrls: Map<String, String>,
    onSelectMovie: (PremiumMovieEntry) -> Unit
) {
    if (similarMovies.isEmpty()) return

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "More Like This",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary
        )

        val rows = similarMovies.chunked(3)
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { item ->
                    SimilarGridPosterCard(
                        movie = item,
                        onlinePosterUrl = resolvedPosterUrls[item.id],
                        onClick = { onSelectMovie(item) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SimilarGridPosterCard(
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
                .crossfade(true)
                .build()
        )
    } else {
        null
    }
    val hasLoaded = remotePainter?.state is AsyncImagePainter.State.Success

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = CinemaCardSurface,
        modifier = modifier
            .height(142.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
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
                            listOf(Color.Transparent, Color(0xCC05070C))
                        )
                    )
            )
            Text(
                text = movie.title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp)
            )
        }
    }
}

@Composable
fun NetflixCategoriesOverlayDialog(
    selectedCategory: PremiumMediaCategory,
    selectedGenre: String?,
    availableGenres: List<String>,
    onSelectCategory: (PremiumMediaCategory) -> Unit,
    onSelectGenre: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xEB05070D))
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 68.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Categories & Genres",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary
                    )
                }

                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PremiumMediaCategory.entries.forEach { cat ->
                            val active = selectedGenre == null && selectedCategory == cat
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium
                                ),
                                color = if (active) Color.White else TextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onSelectGenre(null)
                                        onSelectCategory(cat)
                                        onDismiss()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                if (availableGenres.isNotEmpty()) {
                    item {
                        Text(
                            text = "Browse by Genre",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = NetflixRed,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    itemsIndexed(availableGenres) { _, genre ->
                        val active = selectedGenre.equals(genre, ignoreCase = true)
                        Text(
                            text = genre,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Normal
                            ),
                            color = if (active) Color.White else TextMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onSelectCategory(PremiumMediaCategory.ALL)
                                    onSelectGenre(genre)
                                    onDismiss()
                                }
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(54.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onDismiss)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close categories",
                        tint = Color.Black,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun NetflixAddProfileDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, colorHex: Long, isKidsMode: Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var isKids by remember { mutableStateOf(false) }
    val palette = listOf(0xFFE50914L, 0xFF00B4D8L, 0xFF28B463L, 0xFFFFA54FL, 0xFFA77BFFL)
    var selectedColor by remember { mutableLongStateOf(palette.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CinemaSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = "Create Profile",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Profile Name") },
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    palette.forEach { hex ->
                        val active = selectedColor == hex
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(hex),
                            border = BorderStroke(if (active) 2.5.dp else 1.dp, if (active) Color.White else Color.Transparent),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedColor = hex }
                        ) {
                            if (active) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Kids Mode", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("Filters out mature horror, crime & 18+ titles", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Switch(
                        checked = isKids,
                        onCheckedChange = { isKids = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NetflixRed)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, selectedColor, isKids) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = NetflixRed, contentColor = Color.White),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
