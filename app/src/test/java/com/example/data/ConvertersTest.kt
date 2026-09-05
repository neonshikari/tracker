package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun toMediaType_validInput_returnsCorrectEnum() {
        assertEquals(MediaType.MOVIE, converters.toMediaType("MOVIE"))
        assertEquals(MediaType.TV_SHOW, converters.toMediaType("TV_SHOW"))
        assertEquals(MediaType.GAME, converters.toMediaType("GAME"))
    }

    @Test
    fun toMediaType_invalidInput_returnsMovieFallback() {
        assertEquals(MediaType.MOVIE, converters.toMediaType("UNKNOWN_TYPE"))
        assertEquals(MediaType.MOVIE, converters.toMediaType(""))
    }

    @Test
    fun fromMediaType_returnsStringRepresentation() {
        assertEquals("MOVIE", converters.fromMediaType(MediaType.MOVIE))
        assertEquals("TV_SHOW", converters.fromMediaType(MediaType.TV_SHOW))
        assertEquals("GAME", converters.fromMediaType(MediaType.GAME))
    }

    @Test
    fun fromMediaStatus_returnsStringRepresentation() {
        assertEquals("IN_PROGRESS", converters.fromMediaStatus(MediaStatus.IN_PROGRESS))
        assertEquals("COMPLETED", converters.fromMediaStatus(MediaStatus.COMPLETED))
        assertEquals("PLAN_TO_WATCH", converters.fromMediaStatus(MediaStatus.PLAN_TO_WATCH))
    }
}
