package com.example.data.network

import android.content.Context
import com.example.R
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry
import org.json.JSONArray
import org.json.JSONObject

/**
 * Merges any previously staged movie OTA catalog entries into the Movies catalog.
 */
object LiveOtaPatchService {

    private const val PREFS_NAME = "naxora_movies_ota_patch_prefs"
    private const val KEY_PATCH_JSON = "applied_patch_json"

    fun mergeMovies(baseMovies: List<PremiumMovieEntry>, context: Context): List<PremiumMovieEntry> {
        val extras = loadStoredExtraMovies(context)
        if (extras.isEmpty()) return baseMovies
        val overrideIds = extras.map { it.id }.toSet()
        val remainingBase = baseMovies.filterNot { it.id in overrideIds }
        return (extras + remainingBase).distinctBy { it.id }
    }

    private fun loadStoredExtraMovies(context: Context): List<PremiumMovieEntry> {
        return try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_PATCH_JSON, null)?.takeIf { it.isNotBlank() } ?: return emptyList()
            val obj = JSONObject(raw)
            parseMoviesArray(obj.optJSONArray("extraMovies"))
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseMoviesArray(arr: JSONArray?): List<PremiumMovieEntry> {
        if (arr == null) return emptyList()
        val list = mutableListOf<PremiumMovieEntry>()
        for (i in 0 until arr.length()) {
            val m = arr.optJSONObject(i) ?: continue
            val id = m.optString("id").trim()
            val title = m.optString("title").trim()
            if (id.isBlank() || title.isBlank()) continue
            val catStr = m.optString("category", "BOLLYWOOD").trim()
            val category = PremiumMediaCategory.entries.firstOrNull {
                it.name.equals(catStr, ignoreCase = true) || it.id.equals(catStr, ignoreCase = true)
            } ?: PremiumMediaCategory.BOLLYWOOD

            val directUrl = m.optString("directRedirectUrl").trim()
            if (directUrl.isNotBlank() && !directUrl.startsWith("https://", ignoreCase = true)) continue

            list += PremiumMovieEntry(
                id = id,
                title = title,
                category = category,
                releaseYear = m.optString("releaseYear", "2026").ifBlank { "2026" },
                releaseBadge = m.optString("releaseBadge", "Live OTA").ifBlank { "Live OTA" },
                genre = m.optString("genre", "Cinema • HD").ifBlank { "Cinema • HD" },
                languages = parseStringArray(m.optJSONArray("languages")).ifEmpty { listOf("Hindi") },
                durationOrSeasons = m.optString("durationOrSeasons", "2h 15m").ifBlank { "2h 15m" },
                qualityOptions = parseStringArray(m.optJSONArray("qualityOptions")).ifEmpty { listOf("1080p", "720p") },
                posterResId = R.drawable.ic_launcher_foreground,
                features = parseStringArray(m.optJSONArray("features")).ifEmpty { listOf("Live Patch") },
                directRedirectUrl = directUrl,
                hasOriginalPosterArtwork = false,
                isNewRelease = m.optBoolean("isNewRelease", true),
                isUpcoming = m.optBoolean("isUpcoming", false),
                upcomingReleaseDate = m.optString("upcomingReleaseDate", ""),
                isTrending = m.optBoolean("isTrending", true),
                isClassicPublicDomain = m.optBoolean("isClassicPublicDomain", false)
            )
        }
        return list
    }

    private fun parseStringArray(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val out = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val item = arr.optString(i).trim()
            if (item.isNotBlank()) out += item
        }
        return out
    }
}
