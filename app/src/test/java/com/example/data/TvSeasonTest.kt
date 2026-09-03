package com.example.data

import org.junit.Test
import org.junit.Assert.*

class TvSeasonTest {

    @Test
    fun getWatchedCount_zeroWatched_returnsZeroAndNotCompleted() {
        val season1 = TvSeason(seasonNumber = 1, episodeCount = 10)
        val seasons = listOf(season1)

        val result = season1.getWatchedCount(seasons, 0)

        assertEquals(0, result.first)
        assertFalse(result.second)
    }

    @Test
    fun getWatchedCount_partiallyWatched_returnsWatchedCountAndNotCompleted() {
        val season1 = TvSeason(seasonNumber = 1, episodeCount = 10)
        val seasons = listOf(season1)

        val result = season1.getWatchedCount(seasons, 5)

        assertEquals(5, result.first)
        assertFalse(result.second)
    }

    @Test
    fun getWatchedCount_fullyWatched_returnsTotalCountAndCompleted() {
        val season1 = TvSeason(seasonNumber = 1, episodeCount = 10)
        val seasons = listOf(season1)

        val result = season1.getWatchedCount(seasons, 10)

        assertEquals(10, result.first)
        assertTrue(result.second)
    }

    @Test
    fun getWatchedCount_multipleSeasons_previousSeasonFullyWatched() {
        val season1 = TvSeason(seasonNumber = 1, episodeCount = 10)
        val season2 = TvSeason(seasonNumber = 2, episodeCount = 12)
        val seasons = listOf(season1, season2)

        val result1 = season1.getWatchedCount(seasons, 15)
        assertEquals(10, result1.first)
        assertTrue(result1.second)

        val result2 = season2.getWatchedCount(seasons, 15)
        assertEquals(5, result2.first)
        assertFalse(result2.second)
    }

    @Test
    fun getWatchedCount_multipleSeasons_doesNotReachCurrentSeason() {
        val season1 = TvSeason(seasonNumber = 1, episodeCount = 10)
        val season2 = TvSeason(seasonNumber = 2, episodeCount = 12)
        val seasons = listOf(season1, season2)

        val result2 = season2.getWatchedCount(seasons, 5)

        assertEquals(0, result2.first)
        assertFalse(result2.second)
    }

    @Test
    fun getWatchedCount_exceedsTotalEpisodes_returnsMaxAndCompleted() {
        val season1 = TvSeason(seasonNumber = 1, episodeCount = 10)
        val season2 = TvSeason(seasonNumber = 2, episodeCount = 12)
        val seasons = listOf(season1, season2)

        val result2 = season2.getWatchedCount(seasons, 50)

        assertEquals(12, result2.first)
        assertTrue(result2.second)
    }

    @Test
    fun getWatchedCount_zeroEpisodeSeason_returnsZeroAndNotCompleted() {
        val season1 = TvSeason(seasonNumber = 1, episodeCount = 0)
        val seasons = listOf(season1)

        val result = season1.getWatchedCount(seasons, 5)

        assertEquals(0, result.first)
        assertFalse(result.second)
    }

    @Test
    fun getWatchedCount_negativeWatched_returnsZeroAndNotCompleted() {
        val season1 = TvSeason(seasonNumber = 1, episodeCount = 10)
        val seasons = listOf(season1)

        val result = season1.getWatchedCount(seasons, -5)

        assertEquals(0, result.first)
        assertFalse(result.second)
    }
}
