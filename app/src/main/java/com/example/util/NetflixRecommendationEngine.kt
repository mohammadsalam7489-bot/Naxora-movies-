package com.example.util

import com.example.data.local.ContinueWatchingEntry
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry
import com.example.model.TitleRating

/**
 * Genuine content-based recommendation, match-percentage, Top-10 ranking,
 * and Kids-Mode filtering engine for Naxora Movies.
 */
object NetflixRecommendationEngine {

    private val matureKeywords = listOf(
        "horror", "crime", "slasher", "dead", "murder", "kill",
        "serial", "thriller", "psycho", "dark", "evil", "terror",
        "affair", "narcos", "ozark", "blinders", "mummy"
    )

    fun filterForProfile(
        movies: List<PremiumMovieEntry>,
        isKidsMode: Boolean
    ): List<PremiumMovieEntry> {
        if (!isKidsMode) return movies
        return movies.filter { movie ->
            val combined = "${movie.title} ${movie.genre} ${movie.features.joinToString(" ")}".lowercase()
            matureKeywords.none { kw -> kw in combined }
        }
    }

    fun computeMatchPercent(
        movie: PremiumMovieEntry,
        allMovies: List<PremiumMovieEntry>,
        ratings: Map<String, TitleRating>,
        myListIds: Set<String>,
        continueWatching: List<ContinueWatchingEntry>
    ): Int {
        val currentRating = ratings[movie.id]
        if (currentRating == TitleRating.THUMBS_DOWN) return 54
        if (currentRating == TitleRating.DOUBLE_THUMBS_UP) return 99
        if (currentRating == TitleRating.THUMBS_UP) return 96

        val byId = allMovies.associateBy { it.id }
        val positiveGenres = mutableSetOf<String>()
        val positiveCategories = mutableSetOf<PremiumMediaCategory>()
        val positiveLangs = mutableSetOf<String>()

        val seedIds = buildSet {
            addAll(myListIds)
            continueWatching.forEach { add(it.id) }
            ratings.forEach { (id, r) ->
                if (r == TitleRating.THUMBS_UP || r == TitleRating.DOUBLE_THUMBS_UP) add(id)
            }
        }

        seedIds.forEach { id ->
            val m = byId[id] ?: return@forEach
            positiveCategories += m.category
            m.genre.split("•", ",").map { it.trim().lowercase() }.filter { it.isNotBlank() }.forEach {
                positiveGenres += it
            }
            m.languages.map { it.trim().lowercase() }.forEach { positiveLangs += it }
        }

        var score = if (movie.isTrending) 88 else 82
        if (movie.id in myListIds) score += 6
        if (movie.category in positiveCategories) score += 5
        val movieGenres = movie.genre.split("•", ",").map { it.trim().lowercase() }
        val genreHits = movieGenres.count { it in positiveGenres }
        score += (genreHits * 4).coerceAtMost(8)
        if (movie.languages.any { it.trim().lowercase() in positiveLangs }) score += 2
        if (movie.isNewRelease) score += 2

        return score.coerceIn(72, 99)
    }

    fun findSimilarMovies(
        target: PremiumMovieEntry,
        catalog: List<PremiumMovieEntry>,
        limit: Int = 6
    ): List<PremiumMovieEntry> {
        val targetGenres = target.genre.split("•", ",").map { it.trim().lowercase() }.filter { it.isNotBlank() }.toSet()
        val targetLangs = target.languages.map { it.trim().lowercase() }.toSet()

        return catalog
            .asSequence()
            .filter { it.id != target.id }
            .sortedByDescending { candidate ->
                var pts = 0
                if (candidate.category == target.category) pts += 40
                val candGenres = candidate.genre.split("•", ",").map { it.trim().lowercase() }
                pts += candGenres.count { it in targetGenres } * 25
                pts += candidate.languages.count { it.trim().lowercase() in targetLangs } * 10
                if (candidate.isClassicPublicDomain && target.isClassicPublicDomain) pts += 12
                if (candidate.isTrending) pts += 5
                pts
            }
            .take(limit)
            .toList()
    }

    fun buildForYouRecommendations(
        catalog: List<PremiumMovieEntry>,
        ratings: Map<String, TitleRating>,
        myListIds: Set<String>,
        continueWatching: List<ContinueWatchingEntry>,
        limit: Int = 14
    ): Pair<String, List<PremiumMovieEntry>> {
        val byId = catalog.associateBy { it.id }
        val anchorId = ratings.entries
            .firstOrNull { it.value == TitleRating.DOUBLE_THUMBS_UP || it.value == TitleRating.THUMBS_UP }
            ?.key
            ?: continueWatching.firstOrNull()?.id
            ?: myListIds.firstOrNull()

        val anchorMovie = anchorId?.let { byId[it] }
        if (anchorMovie != null) {
            val picks = findSimilarMovies(
                target = anchorMovie,
                catalog = catalog.filter { ratings[it.id] != TitleRating.THUMBS_DOWN && !it.isUpcoming },
                limit = limit
            )
            if (picks.isNotEmpty()) {
                return "Because you liked ${anchorMovie.title}" to picks
            }
        }

        val fallback = catalog
            .filter { !it.isUpcoming && ratings[it.id] != TitleRating.THUMBS_DOWN }
            .sortedByDescending {
                (if (it.isTrending) 3 else 0) + (if (it.isNewRelease) 2 else 0) + (if (it.isClassicPublicDomain) 1 else 0)
            }
            .take(limit)
        return "Top Picks for You" to fallback
    }

    fun buildTop10(
        catalog: List<PremiumMovieEntry>,
        seriesOnly: Boolean
    ): List<PremiumMovieEntry> {
        return catalog
            .filter { !it.isUpcoming }
            .filter { if (seriesOnly) it.category == PremiumMediaCategory.SERIES else it.category != PremiumMediaCategory.SERIES }
            .sortedByDescending { movie ->
                var weight = 0
                if (movie.isTrending) weight += 100
                if (movie.hasOriginalPosterArtwork) weight += 50
                if (movie.isNewRelease) weight += 30
                if (movie.releaseYear == "2026") weight += 20
                if (movie.isClassicPublicDomain) weight += 10
                weight
            }
            .take(10)
    }

    fun extractAllGenres(catalog: List<PremiumMovieEntry>): List<String> {
        return catalog
            .flatMap { it.genre.split("•", ",") }
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.equals("Full Movie", true) }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
    }
}
