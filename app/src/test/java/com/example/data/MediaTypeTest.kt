package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Test

class MediaTypeTest {

    @Test
    fun getActionLabel_movies_returnsWatch() {
        assertEquals("Watch", MediaType.MOVIE.getActionLabel())
        assertEquals("Watch", MediaType.TV_SHOW.getActionLabel())
        assertEquals("Watch", MediaType.ANIME.getActionLabel())
    }

    @Test
    fun getActionLabel_games_returnsPlay() {
        assertEquals("Play", MediaType.GAME.getActionLabel())
    }

    @Test
    fun getActionLabel_reading_returnsRead() {
        assertEquals("Read", MediaType.BOOK.getActionLabel())
        assertEquals("Read", MediaType.MANGA.getActionLabel())
        assertEquals("Read", MediaType.COMIC.getActionLabel())
    }

    @Test
    fun getActionLabel_music_returnsListen() {
        assertEquals("Listen", MediaType.MUSIC.getActionLabel())
    }
}
