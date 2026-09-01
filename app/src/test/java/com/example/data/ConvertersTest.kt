package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun `toMediaType handles valid values`() {
        assertEquals(MediaType.MOVIE, converters.toMediaType("MOVIE"))
        assertEquals(MediaType.TV_SHOW, converters.toMediaType("TV_SHOW"))
        assertEquals(MediaType.GAME, converters.toMediaType("GAME"))
    }

    @Test
    fun `toMediaType handles unknown values by falling back to MOVIE`() {
        assertEquals(MediaType.MOVIE, converters.toMediaType("UNKNOWN_VALUE"))
        assertEquals(MediaType.MOVIE, converters.toMediaType(""))
    }

    @Test
    fun `fromMediaType returns correct string`() {
        assertEquals("MOVIE", converters.fromMediaType(MediaType.MOVIE))
        assertEquals("TV_SHOW", converters.fromMediaType(MediaType.TV_SHOW))
        assertEquals("GAME", converters.fromMediaType(MediaType.GAME))
    }

    @Test
    fun `toMediaStatus handles valid values`() {
        assertEquals(MediaStatus.IN_PROGRESS, converters.toMediaStatus("IN_PROGRESS"))
        assertEquals(MediaStatus.PLAN_TO_WATCH, converters.toMediaStatus("PLAN_TO_WATCH"))
        assertEquals(MediaStatus.COMPLETED, converters.toMediaStatus("COMPLETED"))
    }

    @Test
    fun `toMediaStatus handles unknown values by falling back to PLAN_TO_WATCH`() {
        assertEquals(MediaStatus.PLAN_TO_WATCH, converters.toMediaStatus("UNKNOWN_VALUE"))
        assertEquals(MediaStatus.PLAN_TO_WATCH, converters.toMediaStatus(""))
    }

    @Test
    fun `fromMediaStatus returns correct string`() {
        assertEquals("IN_PROGRESS", converters.fromMediaStatus(MediaStatus.IN_PROGRESS))
        assertEquals("PLAN_TO_WATCH", converters.fromMediaStatus(MediaStatus.PLAN_TO_WATCH))
        assertEquals("COMPLETED", converters.fromMediaStatus(MediaStatus.COMPLETED))
    }
}
