package com.example.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AlbumTrackTest {

    @Test
    fun `fromJson with empty JSONObject uses default fallbacks`() {
        val emptyJson = JSONObject()
        val track = AlbumTrack.fromJson(emptyJson)

        assertEquals(1, track.trackNumber)
        // We assert against the actual default values in AlbumTrack.kt
        // which differ slightly from the outdated snippet in the issue description.
        // Specifically, title defaults to "Track" and duration defaults to null (via ifBlank).
        assertEquals("Track", track.title)
        assertNull(track.duration)
        assertEquals(false, track.isFavorite)
        assertNull(track.previewUrl)
    }

    @Test
    fun `fromJson with valid JSONObject parses correctly`() {
        val json = JSONObject().apply {
            put("trackNumber", 5)
            put("title", "Never Gonna Give You Up")
            put("duration", "3:33")
            put("isFavorite", true)
            put("previewUrl", "https://example.com/preview")
        }

        val track = AlbumTrack.fromJson(json)

        assertEquals(5, track.trackNumber)
        assertEquals("Never Gonna Give You Up", track.title)
        assertEquals("3:33", track.duration)
        assertEquals(true, track.isFavorite)
        assertEquals("https://example.com/preview", track.previewUrl)
    }
}
