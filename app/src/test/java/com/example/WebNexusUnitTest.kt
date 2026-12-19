package com.example

import com.example.data.local.PremiumCatalogData
import com.example.data.network.MoviePosterLookupService
import com.example.data.network.OnlineMovieSearchService
import com.example.model.PremiumMediaCategory
import com.example.ui.components.buildShowcaseSlides
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WebNexusUnitTest {

    @Test
    fun `premium catalog contains 91 released titles and 4 locked upcoming December 2026 movies`() {
        val allItems = PremiumCatalogData.newReleases
        assertEquals(95, allItems.size)
        assertEquals(allItems.size, allItems.map { it.id }.toSet().size)
        assertTrue(allItems.all { it.features.isNotEmpty() })

        val released = allItems.filter { !it.isUpcoming }
        val upcoming = allItems.filter { it.isUpcoming }
        assertEquals(91, released.size)
        assertEquals(4, upcoming.size)
        assertTrue(released.all { it.directRedirectUrl.startsWith("https://") })
        assertTrue(released.any { it.isTrending })

        assertTrue(upcoming.all { it.directRedirectUrl.isBlank() })
        assertTrue(upcoming.all { it.upcomingReleaseDate.contains("Dec", ignoreCase = true) })
        assertTrue(upcoming.all { it.upcomingReleaseDate.contains("2026") })

        val slides = buildShowcaseSlides(allItems)
        assertTrue(slides.any { it.isTrending && !it.isUpcoming })
        assertTrue(slides.any { it.isUpcoming })
    }

    @Test
    fun `movie poster lookup normalizes titles, filters non-matching names, and extracts ddg tokens`() {
        assertEquals("Panchayat", MoviePosterLookupService.normalizeSearchTitle("Panchayat S05"))
        assertEquals("Drishyam 3", MoviePosterLookupService.normalizeSearchTitle("Drishyam 3 - The Conclusion"))
        assertEquals("Drishyam 3 The Conclusion", MoviePosterLookupService.normalizeFullTitle("Drishyam 3 - The Conclusion"))
        assertEquals("Street Fighter", MoviePosterLookupService.normalizeSearchTitle("Street Fighter 2026"))
        assertTrue(MoviePosterLookupService.isReasonableTitleMatch("Drishyam 3", "Drishyam 3 (2026 film)"))
        assertFalse(MoviePosterLookupService.isReasonableTitleMatch("Hope", "Arizona Desert"))
        assertEquals(
            "4-1234567890",
            MoviePosterLookupService.extractDuckDuckGoVqd("vqd=4-1234567890&amp;other=1")
        )
    }

    @Test
    fun `classic pre-2026 catalog has curated legal bollywood south hollywood and series merged into allCatalogMovies`() {
        val classics = PremiumCatalogData.classicMovies
        assertTrue("Expected at least 20 legal pre-2026 classic films & series", classics.size >= 20)
        assertTrue(classics.all { it.isClassicPublicDomain })
        assertTrue(classics.all { !it.isUpcoming })
        assertTrue(classics.all { (it.releaseYear.toIntOrNull() ?: 9999) < 2026 })
        assertTrue(classics.all { it.directRedirectUrl.startsWith("https://archive.org/") })

        assertTrue(classics.any { it.category == PremiumMediaCategory.BOLLYWOOD })
        assertTrue(classics.any { it.category == PremiumMediaCategory.SOUTH })
        assertTrue(classics.any { it.category == PremiumMediaCategory.HOLLYWOOD })
        assertTrue(classics.any { it.category == PremiumMediaCategory.SERIES })

        val allMovies = PremiumCatalogData.allCatalogMovies
        assertEquals(PremiumCatalogData.newReleases.size + classics.size, allMovies.size)
        assertEquals(allMovies.size, allMovies.map { it.id }.toSet().size)
    }

    @Test
    fun `online movie search parses archive metadata, picks feature mp4 over trailer, and extracts stream bundles`() {
        val searchJson = """
            {
              "response": {
                "docs": [
                  {
                    "identifier": "awaara_1951_classic",
                    "title": ["Awaara (1951)"],
                    "creator": "Raj Kapoor",
                    "year": "1951",
                    "description": "<p>Classic <b>Hindi</b> drama by Raj Kapoor.</p>",
                    "downloads": 84210
                  }
                ]
              }
            }
        """.trimIndent()
        val docs = OnlineMovieSearchService.parseArchiveMovieSearchJson(searchJson)
        assertEquals(1, docs.size)
        val doc = docs.first()
        assertEquals("awaara_1951_classic", doc.identifier)
        assertEquals("Awaara (1951)", doc.title)

        val filesJson = """
            {
              "result": [
                { "name": "awaara_trailer.mp4", "size": "12000000", "length": "120" },
                { "name": "Awaara 1951 Full Movie.mp4", "source": "original", "size": "786432000", "length": "02:50:00" }
              ]
            }
        """.trimIndent()
        val pick = OnlineMovieSearchService.pickBestArchiveVideoFile(filesJson, doc.identifier)
        assertTrue(pick != null)
        assertEquals(
            "https://archive.org/download/awaara_1951_classic/Awaara%201951%20Full%20Movie.mp4",
            pick!!.downloadUrl
        )
    }
}
