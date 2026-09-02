package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AlbumTrackTest {

    @Test
    fun parseList_nullOrBlank_returnsEmptyList() {
        assertTrue(AlbumTrack.parseList(null).isEmpty())
        assertTrue(AlbumTrack.parseList("").isEmpty())
        assertTrue(AlbumTrack.parseList("   ").isEmpty())
    }

    @Test
    fun parseList_validJsonArray_returnsParsedList() {
        val json = """
            [
                { "trackNumber": 1, "title": "Track 1", "duration": "3:00", "isFavorite": true },
                { "trackNumber": 2, "title": "Track 2" }
            ]
        """.trimIndent()

        val tracks = AlbumTrack.parseList(json)

        assertEquals(2, tracks.size)

        assertEquals(1, tracks[0].trackNumber)
        assertEquals("Track 1", tracks[0].title)
        assertEquals("3:00", tracks[0].duration)
        assertTrue(tracks[0].isFavorite)

        assertEquals(2, tracks[1].trackNumber)
        assertEquals("Track 2", tracks[1].title)
        assertEquals(null, tracks[1].duration)
        assertEquals(false, tracks[1].isFavorite)
    }

    @Test
    fun parseList_invalidJson_returnsEmptyList() {
        // Invalid JSON that triggers the catch block
        val invalidJson = ",,,"

        val tracks = AlbumTrack.parseList(invalidJson)

        assertTrue(tracks.isEmpty())
    }
}
