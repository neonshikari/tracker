package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SearchResultItemTest {

    @Test
    fun getSeasons_withTvShowAndNullSeasonsData_returnsFallbackSeasons() {
        val tvShow = SearchResultItem(
            id = "1",
            title = "Test TV Show",
            category = MediaType.TV_SHOW,
            seasonsData = null,
            totalProgress = 12
        )
        val tvSeasons = tvShow.getSeasons()
        assertEquals(1, tvSeasons.size)
        assertEquals(12, tvSeasons.first().episodeCount)
    }

    @Test
    fun getSeasons_withAnimeAndNullSeasonsData_returnsFallbackSeasons() {
        val anime = SearchResultItem(
            id = "2",
            title = "Test Anime",
            category = MediaType.ANIME,
            seasonsData = null,
            totalProgress = 24
        )
        val animeSeasons = anime.getSeasons()
        assertEquals(2, animeSeasons.size)
        assertEquals(12, animeSeasons[0].episodeCount)
        assertEquals(12, animeSeasons[1].episodeCount)
    }

    @Test
    fun getSeasons_withNonSeasonCategory_returnsEmptyList() {
        val categories = listOf(
            MediaType.MOVIE, MediaType.GAME, MediaType.BOOK,
            MediaType.COMIC, MediaType.MANGA, MediaType.MUSIC
        )

        categories.forEach { category ->
            val mediaItem = SearchResultItem(
                id = "3",
                title = "Test $category",
                category = category
            )
            assertTrue(
                "Category $category should return empty list for getSeasons()",
                mediaItem.getSeasons().isEmpty()
            )
        }
    }
}
