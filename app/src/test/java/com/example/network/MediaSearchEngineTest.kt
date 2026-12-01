package com.example.network

import com.example.data.MediaType
import com.example.data.MusicSearchOption
import com.example.data.SearchResultItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaSearchEngineTest {

    @Test
    fun secretsConfigRejectsBlankAndPlaceholderValues() {
        assertNull(SecretsConfig.sanitize(""))
        assertNull(SecretsConfig.sanitize("   "))
        assertNull(SecretsConfig.sanitize("YOUR_TMDB_API_KEY"))
        assertNull(SecretsConfig.sanitize("your_hardcover_token"))
        assertNull(SecretsConfig.sanitize("placeholder"))
        assertNull(SecretsConfig.sanitize("null"))
        assertEquals("abc123validkey", SecretsConfig.sanitize("  abc123validkey  "))
    }

    @Test
    fun searchCacheReturnsHitAndEvictsOldestWhenCapacityExceeded() {
        var now = 1_000L
        val cache = SearchCache(maxEntries = 2, ttlMillis = 5_000L, clock = { now })

        val key1 = SearchCacheKey(MediaType.MOVIE, "dune", MusicSearchOption.ALBUM)
        val key2 = SearchCacheKey(MediaType.MOVIE, "matrix", MusicSearchOption.ALBUM)
        val key3 = SearchCacheKey(MediaType.MOVIE, "arrival", MusicSearchOption.ALBUM)

        val item1 = listOf(sampleItem("1", "Dune", MediaType.MOVIE))
        val item2 = listOf(sampleItem("2", "The Matrix", MediaType.MOVIE))
        val item3 = listOf(sampleItem("3", "Arrival", MediaType.MOVIE))

        cache.put(key1, item1)
        cache.put(key2, item2)

        // Touch key1 so key2 becomes LRU
        assertEquals(item1, cache.get(key1))

        // Insert key3 -> key2 should be evicted
        cache.put(key3, item3)
        assertNull(cache.get(key2))
        assertEquals(item1, cache.get(key1))
        assertEquals(item3, cache.get(key3))

        // Advance clock past TTL -> entries expire
        now += 6_000L
        assertNull(cache.get(key1))
        assertNull(cache.get(key3))
    }

    @Test
    fun searchRankingDeduplicatesAndRanksExactMatchesHighest() {
        val raw = listOf(
            sampleItem("a", "Dune: Messiah", MediaType.MOVIE, defaultRating = 4.2f),
            sampleItem("b", "Dune", MediaType.MOVIE, defaultRating = 4.8f),
            sampleItem("c", "dune", MediaType.MOVIE, defaultRating = 4.5f)
        )

        val ranked = SearchRanking.deduplicateAndRank(raw, "dune")

        assertEquals(2, ranked.size)
        assertEquals("Dune", ranked.first().title)
    }

    @Test
    fun searchRankingPrioritizesMusicStudioAlbumsOverSingles() {
        val single = sampleItem("s1", "Nevermind (Single)", MediaType.MUSIC, totalProgress = 1)
        val album = sampleItem("a1", "Nevermind", MediaType.MUSIC, totalProgress = 12)

        val ranked = SearchRanking.deduplicateAndRank(listOf(single, album), "nevermind")

        assertEquals("a1", ranked.first().id)
        assertEquals(0, SearchRanking.getMusicReleaseTier(album))
        assertEquals(2, SearchRanking.getMusicReleaseTier(single))
    }

    @Test
    fun searchRankingStripsHtmlAndScoresExactTitleAbovePartialMatch() {
        assertEquals("Hello World", SearchRanking.stripHtml("<p>Hello <b>World</b></p>"))

        val exact = sampleItem("1", "Interstellar", MediaType.MOVIE)
        val partial = sampleItem("2", "Interstellar Journey Documentary", MediaType.MOVIE)

        val exactScore = SearchRanking.calculateRelevancyAndPopularityScore(exact, "interstellar")
        val partialScore = SearchRanking.calculateRelevancyAndPopularityScore(partial, "interstellar")

        assertTrue(exactScore > partialScore)
    }

    private fun sampleItem(
        id: String,
        title: String,
        category: MediaType,
        defaultRating: Float = 4.5f,
        totalProgress: Int = 0
    ) = SearchResultItem(
        id = id,
        title = title,
        category = category,
        releaseYear = "2021",
        creator = "Creator",
        genres = "Sci-Fi",
        synopsis = "Synopsis",
        thumbnailUrl = "https://example.com/poster.jpg",
        backdropUrl = "https://example.com/backdrop.jpg",
        totalProgress = totalProgress,
        defaultRating = defaultRating
    )
}
