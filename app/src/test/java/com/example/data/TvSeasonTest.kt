package com.example.data

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TvSeasonTest {

    @Test
    fun `parseList with null string returns empty list`() {
        val result = TvSeason.parseList(null)
        assertTrue(result.isEmpty())
    }

    @Test
    fun `parseList with empty string returns empty list`() {
        val result = TvSeason.parseList("")
        assertTrue(result.isEmpty())
    }

    @Test
    fun `parseList with valid JSON array returns parsed list`() {
        val jsonArray = JSONArray()

        val season1 = JSONObject().apply {
            put("seasonNumber", 1)
            put("name", "Season 1")
            put("episodeCount", 10)
        }
        val season2 = JSONObject().apply {
            put("seasonNumber", 2)
            put("name", "Season 2")
            put("episodeCount", 12)
        }

        jsonArray.put(season1)
        jsonArray.put(season2)

        val result = TvSeason.parseList(jsonArray.toString())

        assertEquals(2, result.size)
        assertEquals(1, result[0].seasonNumber)
        assertEquals(10, result[0].episodeCount)
        assertEquals(2, result[1].seasonNumber)
        assertEquals(12, result[1].episodeCount)
    }

    @Test
    fun `parseList with invalid JSON string falls back to simple parsing`() {
        // Since "invalid_json_string" is not valid JSON, it falls back to the simple string parsing.
        // It splits by "," -> ["invalid_json_string"]
        // Then splits by ":" -> ["invalid_json_string"]
        // The first part "invalid_json_string" toIntOrNull returns null, so sNum = 1
        // Since there is no second part, epCount = 10
        val result = TvSeason.parseList("invalid_json_string")
        assertEquals(1, result.size)
        assertEquals(1, result[0].seasonNumber)
        assertEquals(10, result[0].episodeCount)
    }

    @Test
    fun `parseList with valid simple string format parses correctly`() {
        val result = TvSeason.parseList("1:10,2:12")
        assertEquals(2, result.size)
        assertEquals(1, result[0].seasonNumber)
        assertEquals(10, result[0].episodeCount)
        assertEquals(2, result[1].seasonNumber)
        assertEquals(12, result[1].episodeCount)
    }
}
