package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MediaItemTest {

    @Test
    fun getSeasons_withNonSeasonCategory_returnsEmptyList() {
        val categories = listOf(
            MediaType.MOVIE, MediaType.GAME, MediaType.BOOK,
            MediaType.COMIC, MediaType.MANGA, MediaType.MUSIC
        )

        categories.forEach { category ->
            val mediaItem = MediaItem(
                title = "Test $category",
                category = category
            )
            assertTrue(
                "Category $category should return empty list for getSeasons()",
                mediaItem.getSeasons().isEmpty()
            )
        }
    }

    @Test
    fun getSeasons_withTvShowOrAnime_generatesDefaultSeasonsWhenDataEmpty() {
        val tvShow = MediaItem(
            title = "Test TV Show",
            category = MediaType.TV_SHOW,
            totalProgress = 12
        )
        val tvSeasons = tvShow.getSeasons()
        assertEquals(1, tvSeasons.size)
        assertEquals(12, tvSeasons.first().episodeCount)

        val anime = MediaItem(
            title = "Test Anime",
            category = MediaType.ANIME,
            totalProgress = 24
        )
        val animeSeasons = anime.getSeasons()
        assertEquals(2, animeSeasons.size) // 12 and 12
    }

    @Test
    fun getSeasons_withTvShow_parsesValidSeasonsData() {
        val tvShow = MediaItem(
            title = "Test TV Show",
            category = MediaType.TV_SHOW,
            seasonsData = "[{\"seasonNumber\":1,\"name\":\"Season 1\",\"episodeCount\":10},{\"seasonNumber\":2,\"name\":\"Season 2\",\"episodeCount\":15}]"
        )
        val seasons = tvShow.getSeasons()
        assertEquals(2, seasons.size)

        assertEquals(1, seasons[0].seasonNumber)
        assertEquals("Season 1", seasons[0].name)
        assertEquals(10, seasons[0].episodeCount)

        assertEquals(2, seasons[1].seasonNumber)
        assertEquals("Season 2", seasons[1].name)
        assertEquals(15, seasons[1].episodeCount)
    }

    @Test
    fun getSeasons_withAnime_parsesSimpleFormatSeasonsData() {
        val anime = MediaItem(
            title = "Test Anime",
            category = MediaType.ANIME,
            seasonsData = "1:12,2:24"
        )
        val seasons = anime.getSeasons()
        assertEquals(2, seasons.size)

        assertEquals(1, seasons[0].seasonNumber)
        assertEquals("Season 1", seasons[0].name)
        assertEquals(12, seasons[0].episodeCount)

        assertEquals(2, seasons[1].seasonNumber)
        assertEquals("Season 2", seasons[1].name)
        assertEquals(24, seasons[1].episodeCount)
    }
}
