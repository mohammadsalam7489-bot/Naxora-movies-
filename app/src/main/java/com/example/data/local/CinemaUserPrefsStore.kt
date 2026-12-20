package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.R
import com.example.model.NetflixProfile
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry
import com.example.model.TitleRating
import com.example.util.DataSaverMode
import org.json.JSONArray
import org.json.JSONObject

data class ContinueWatchingEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val targetUrl: String,
    val posterUrl: String?,
    val isPlayableInApp: Boolean,
    val lastWatchedAtMs: Long,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
) {
    val progressFraction: Float
        get() = if (durationMs > 0L && positionMs > 0L) {
            (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0.06f, 0.98f)
        } else {
            0.14f
        }
}

/**
 * Persists real Netflix-style per-profile Cinema state:
 * Profiles (with Kids Mode), My List, Continue Watching with exact ExoPlayer playback position,
 * Ratings (Thumbs Down / Up / Love), Upcoming Reminders, Search History, Download Quality & Custom Links.
 */
class CinemaUserPrefsStore(context: Context? = null) {

    private val prefs: SharedPreferences? = context?.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private fun profileKey(base: String, profileId: String = getActiveProfileId()): String {
        return if (profileId == DEFAULT_PROFILE_ID) base else "${profileId}_$base"
    }

    // === PROFILES ===
    fun loadProfiles(): List<NetflixProfile> {
        val raw = prefs?.getString(KEY_PROFILES, null)
        val parsed = if (!raw.isNullOrBlank()) {
            try {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val id = obj.optString("id")
                        val name = obj.optString("name")
                        if (id.isNotBlank() && name.isNotBlank()) {
                            add(
                                NetflixProfile(
                                    id = id,
                                    name = name,
                                    avatarColorHex = obj.optLong("color", 0xFFE50914L),
                                    isKidsMode = obj.optBoolean("kids", false)
                                )
                            )
                        }
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
        if (parsed.isNotEmpty()) return parsed

        val defaults = listOf(
            NetflixProfile(id = DEFAULT_PROFILE_ID, name = "Main", avatarColorHex = 0xFFE50914L, isKidsMode = false),
            NetflixProfile(id = "kids", name = "Kids", avatarColorHex = 0xFF00B4D8L, isKidsMode = true)
        )
        saveProfiles(defaults)
        return defaults
    }

    private fun saveProfiles(profiles: List<NetflixProfile>) {
        val arr = JSONArray()
        profiles.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("color", p.avatarColorHex)
                    put("kids", p.isKidsMode)
                }
            )
        }
        prefs?.edit()?.putString(KEY_PROFILES, arr.toString())?.apply()
    }

    fun getActiveProfileId(): String {
        return prefs?.getString(KEY_ACTIVE_PROFILE, DEFAULT_PROFILE_ID)
            ?.takeIf { it.isNotBlank() }
            ?: DEFAULT_PROFILE_ID
    }

    fun setActiveProfileId(profileId: String): NetflixProfile {
        prefs?.edit()?.putString(KEY_ACTIVE_PROFILE, profileId)?.apply()
        val profiles = loadProfiles()
        return profiles.firstOrNull { it.id == profileId } ?: profiles.first()
    }

    fun addProfile(name: String, avatarColorHex: Long, isKidsMode: Boolean): List<NetflixProfile> {
        val clean = name.trim().take(18)
        if (clean.isBlank()) return loadProfiles()
        val current = loadProfiles().toMutableList()
        val newProfile = NetflixProfile(
            id = "prof_${System.currentTimeMillis()}",
            name = clean,
            avatarColorHex = avatarColorHex,
            isKidsMode = isKidsMode
        )
        current.add(newProfile)
        saveProfiles(current)
        setActiveProfileId(newProfile.id)
        return current
    }

    fun deleteProfile(profileId: String): List<NetflixProfile> {
        if (profileId == DEFAULT_PROFILE_ID) return loadProfiles()
        val updated = loadProfiles().filterNot { it.id == profileId }
        saveProfiles(updated)
        if (getActiveProfileId() == profileId) {
            setActiveProfileId(DEFAULT_PROFILE_ID)
        }
        return updated
    }

    // === MY LIST ===
    fun loadMyListIds(profileId: String = getActiveProfileId()): Set<String> {
        val raw = prefs?.getString(profileKey(KEY_MY_LIST, profileId), null) ?: return emptySet()
        return try {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    arr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
                }
            }
        } catch (_: Exception) {
            emptySet()
        }
    }

    fun toggleMyList(movieId: String, profileId: String = getActiveProfileId()): Set<String> {
        val updated = loadMyListIds(profileId).toMutableSet()
        if (!updated.add(movieId)) {
            updated.remove(movieId)
        }
        prefs?.edit()?.putString(profileKey(KEY_MY_LIST, profileId), JSONArray(updated.toList()).toString())?.apply()
        return updated
    }

    // === CONTINUE WATCHING WITH PLAYBACK PROGRESS ===
    fun loadContinueWatching(profileId: String = getActiveProfileId()): List<ContinueWatchingEntry> {
        val raw = prefs?.getString(profileKey(KEY_CONTINUE_WATCHING, profileId), null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val title = obj.optString("title")
                    val url = obj.optString("url")
                    if (id.isNotBlank() && title.isNotBlank() && url.isNotBlank()) {
                        add(
                            ContinueWatchingEntry(
                                id = id,
                                title = title,
                                subtitle = obj.optString("subtitle"),
                                targetUrl = url,
                                posterUrl = obj.optString("posterUrl").takeIf { it.isNotBlank() },
                                isPlayableInApp = obj.optBoolean("inApp", false),
                                lastWatchedAtMs = obj.optLong("ts", 0L),
                                positionMs = obj.optLong("posMs", 0L),
                                durationMs = obj.optLong("durMs", 0L)
                            )
                        )
                    }
                }
            }.sortedByDescending { it.lastWatchedAtMs }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun recordWatched(
        entry: ContinueWatchingEntry,
        profileId: String = getActiveProfileId()
    ): List<ContinueWatchingEntry> {
        val existingList = loadContinueWatching(profileId)
        val existing = existingList.firstOrNull { it.id == entry.id }
        val merged = if (existing != null && entry.positionMs == 0L && existing.positionMs > 0L) {
            entry.copy(positionMs = existing.positionMs, durationMs = existing.durationMs)
        } else {
            entry
        }
        val updated = (listOf(merged) + existingList.filterNot { it.id == entry.id }).take(12)
        persistContinueWatching(updated, profileId)
        return updated
    }

    fun updatePlaybackProgress(
        movieId: String,
        positionMs: Long,
        durationMs: Long,
        profileId: String = getActiveProfileId()
    ): List<ContinueWatchingEntry> {
        val existingList = loadContinueWatching(profileId)
        val target = existingList.firstOrNull { it.id == movieId } ?: return existingList
        val updatedEntry = target.copy(
            positionMs = positionMs.coerceAtLeast(0L),
            durationMs = durationMs.coerceAtLeast(0L),
            lastWatchedAtMs = System.currentTimeMillis()
        )
        val updated = listOf(updatedEntry) + existingList.filterNot { it.id == movieId }
        persistContinueWatching(updated, profileId)
        return updated
    }

    fun removeContinueWatching(
        movieId: String,
        profileId: String = getActiveProfileId()
    ): List<ContinueWatchingEntry> {
        val updated = loadContinueWatching(profileId).filterNot { it.id == movieId }
        persistContinueWatching(updated, profileId)
        return updated
    }

    private fun persistContinueWatching(items: List<ContinueWatchingEntry>, profileId: String) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("subtitle", item.subtitle)
                    put("url", item.targetUrl)
                    put("posterUrl", item.posterUrl.orEmpty())
                    put("inApp", item.isPlayableInApp)
                    put("ts", item.lastWatchedAtMs)
                    put("posMs", item.positionMs)
                    put("durMs", item.durationMs)
                }
            )
        }
        prefs?.edit()?.putString(profileKey(KEY_CONTINUE_WATCHING, profileId), arr.toString())?.apply()
    }

    // === RATINGS ===
    fun loadRatings(profileId: String = getActiveProfileId()): Map<String, TitleRating> {
        val raw = prefs?.getString(profileKey(KEY_RATINGS, profileId), null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val ratingId = obj.optString(key)
                    val rating = TitleRating.entries.firstOrNull { it.id == ratingId }
                    if (rating != null && rating != TitleRating.NONE) {
                        put(key, rating)
                    }
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun setRating(
        movieId: String,
        rating: TitleRating,
        profileId: String = getActiveProfileId()
    ): Map<String, TitleRating> {
        val updated = loadRatings(profileId).toMutableMap()
        if (rating == TitleRating.NONE) {
            updated.remove(movieId)
        } else {
            updated[movieId] = rating
        }
        val obj = JSONObject()
        updated.forEach { (id, r) -> obj.put(id, r.id) }
        prefs?.edit()?.putString(profileKey(KEY_RATINGS, profileId), obj.toString())?.apply()
        return updated
    }

    // === UPCOMING REMINDERS ===
    fun loadReminderIds(profileId: String = getActiveProfileId()): Set<String> {
        val raw = prefs?.getString(profileKey(KEY_REMINDERS, profileId), null) ?: return emptySet()
        return try {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    arr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
                }
            }
        } catch (_: Exception) {
            emptySet()
        }
    }

    fun toggleReminder(movieId: String, profileId: String = getActiveProfileId()): Set<String> {
        val updated = loadReminderIds(profileId).toMutableSet()
        if (!updated.add(movieId)) {
            updated.remove(movieId)
        }
        prefs?.edit()?.putString(profileKey(KEY_REMINDERS, profileId), JSONArray(updated.toList()).toString())?.apply()
        return updated
    }

    // === RECENT SEARCHES ===
    fun loadRecentSearches(profileId: String = getActiveProfileId()): List<String> {
        val raw = prefs?.getString(profileKey(KEY_RECENT_SEARCHES, profileId), null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    arr.optString(i).trim().takeIf { it.isNotBlank() }?.let(::add)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun addRecentSearch(query: String, profileId: String = getActiveProfileId()): List<String> {
        val clean = query.trim()
        if (clean.length < 2) return loadRecentSearches(profileId)
        val updated = (listOf(clean) + loadRecentSearches(profileId).filterNot { it.equals(clean, ignoreCase = true) })
            .take(10)
        prefs?.edit()?.putString(profileKey(KEY_RECENT_SEARCHES, profileId), JSONArray(updated).toString())?.apply()
        return updated
    }

    fun clearRecentSearches(profileId: String = getActiveProfileId()): List<String> {
        prefs?.edit()?.remove(profileKey(KEY_RECENT_SEARCHES, profileId))?.apply()
        return emptyList()
    }

    // === DOWNLOAD QUALITY & DATA SAVER PREFERENCES ===
    fun isHighDownloadQuality(): Boolean = prefs?.getBoolean(KEY_DOWNLOAD_HIGH_QUALITY, true) ?: true

    fun setHighDownloadQuality(high: Boolean) {
        prefs?.edit()?.putBoolean(KEY_DOWNLOAD_HIGH_QUALITY, high)?.apply()
    }

    fun getDataSaverMode(): DataSaverMode {
        val raw = prefs?.getString(KEY_DATA_SAVER_MODE, DataSaverMode.AUTO.id)
        return DataSaverMode.entries.firstOrNull { it.id == raw } ?: DataSaverMode.AUTO
    }

    fun setDataSaverMode(mode: DataSaverMode) {
        prefs?.edit()?.putString(KEY_DATA_SAVER_MODE, mode.id)?.apply()
    }

    // === GITHUB APP UPDATE SETTINGS ===
    fun getGitHubRepoSlug(): String = prefs?.getString(KEY_GITHUB_REPO_SLUG, "")?.trim().orEmpty()

    fun setGitHubRepoSlug(repoSlug: String) {
        prefs?.edit()?.putString(KEY_GITHUB_REPO_SLUG, repoSlug.trim())?.apply()
    }

    fun getDismissedUpdateTag(): String = prefs?.getString(KEY_DISMISSED_UPDATE_TAG, "")?.trim().orEmpty()

    fun setDismissedUpdateTag(tagName: String) {
        prefs?.edit()?.putString(KEY_DISMISSED_UPDATE_TAG, tagName.trim())?.apply()
    }

    // === CUSTOM USER LINKS (SHARED ACROSS DEVICE) ===
    fun loadCustomMovies(): List<PremiumMovieEntry> {
        val raw = prefs?.getString(KEY_CUSTOM_LINKS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val title = obj.optString("title")
                    val url = obj.optString("url")
                    if (id.isBlank() || title.isBlank() || url.isBlank()) continue
                    val catId = obj.optString("category", PremiumMediaCategory.BOLLYWOOD.id)
                    val category = PremiumMediaCategory.entries.firstOrNull { it.id == catId }
                        ?: PremiumMediaCategory.BOLLYWOOD
                    val lang = obj.optString("language", "Hindi").ifBlank { "Hindi" }
                    add(
                        PremiumMovieEntry(
                            id = id,
                            title = title,
                            category = category,
                            releaseYear = obj.optString("year", "2026").ifBlank { "2026" },
                            releaseBadge = "SAVED LINK",
                            genre = obj.optString("genre", "Custom Link").ifBlank { "Custom Link" },
                            languages = listOf(lang),
                            durationOrSeasons = "Custom Link",
                            qualityOptions = listOf("HD", "Original"),
                            posterResId = defaultBackdropForCategory(category),
                            features = emptyList(),
                            directRedirectUrl = url,
                            isNewRelease = true,
                            isClassicPublicDomain = isDirectPlayableUrl(url)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun addCustomMovieLink(
        title: String,
        url: String,
        language: String = "Hindi",
        category: PremiumMediaCategory = PremiumMediaCategory.BOLLYWOOD
    ): List<PremiumMovieEntry> {
        val cleanTitle = title.trim()
        val cleanUrl = url.trim()
        if (cleanTitle.isBlank() || cleanUrl.isBlank()) return loadCustomMovies()

        val existingArr = try {
            JSONArray(prefs?.getString(KEY_CUSTOM_LINKS, "[]") ?: "[]")
        } catch (_: Exception) {
            JSONArray()
        }
        val obj = JSONObject().apply {
            put("id", "custom_${System.currentTimeMillis()}")
            put("title", cleanTitle)
            put("url", cleanUrl)
            put("language", language.trim().ifBlank { "Hindi" })
            put("category", category.id)
            put("year", "2026")
            put("genre", category.label)
        }
        val nextArr = JSONArray().apply {
            put(obj)
            for (i in 0 until existingArr.length()) {
                put(existingArr.get(i))
            }
        }
        prefs?.edit()?.putString(KEY_CUSTOM_LINKS, nextArr.toString())?.apply()
        return loadCustomMovies()
    }

    fun removeCustomMovieLink(id: String): List<PremiumMovieEntry> {
        val existingArr = try {
            JSONArray(prefs?.getString(KEY_CUSTOM_LINKS, "[]") ?: "[]")
        } catch (_: Exception) {
            return emptyList()
        }
        val filtered = JSONArray()
        for (i in 0 until existingArr.length()) {
            val obj = existingArr.optJSONObject(i) ?: continue
            if (obj.optString("id") != id) filtered.put(obj)
        }
        prefs?.edit()?.putString(KEY_CUSTOM_LINKS, filtered.toString())?.apply()
        return loadCustomMovies()
    }

    private fun isDirectPlayableUrl(url: String): Boolean {
        val lower = url.lowercase()
        return lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".webm") ||
            lower.endsWith(".m3u8") || "archive.org/details/" in lower || "archive.org/download/" in lower ||
            "r2.dev/" in lower
    }

    private fun defaultBackdropForCategory(category: PremiumMediaCategory): Int = when (category) {
        PremiumMediaCategory.HOLLYWOOD -> R.drawable.cinema_mystery_bg_1796833253652
        PremiumMediaCategory.SOUTH -> R.drawable.cinema_action_bg_1796833255250
        PremiumMediaCategory.SERIES -> R.drawable.cinema_epic_bg_1796833255423
        else -> R.drawable.cinema_comedy_bg_1796833255398
    }

    companion object {
        private const val PREFS_NAME = "naxora_movies_cinema_prefs"
        private const val DEFAULT_PROFILE_ID = "main"
        private const val KEY_PROFILES = "netflix_profiles"
        private const val KEY_ACTIVE_PROFILE = "active_profile_id"
        private const val KEY_MY_LIST = "my_list_ids"
        private const val KEY_CONTINUE_WATCHING = "continue_watching"
        private const val KEY_RATINGS = "title_ratings"
        private const val KEY_REMINDERS = "upcoming_reminders"
        private const val KEY_RECENT_SEARCHES = "recent_searches"
        private const val KEY_DOWNLOAD_HIGH_QUALITY = "download_high_quality"
        private const val KEY_DATA_SAVER_MODE = "data_saver_mode"
        private const val KEY_CUSTOM_LINKS = "custom_movie_links"
        private const val KEY_GITHUB_REPO_SLUG = "github_repo_slug"
        private const val KEY_DISMISSED_UPDATE_TAG = "dismissed_update_tag"
    }
}
