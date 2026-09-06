package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Test

class CsvHelperTest {

    @Test
    fun parseRating_invalidString_returnsZero() {
        val result = CsvHelper.parseCsv(
            "title,category,status,rating\n" +
            "Test Movie,MOVIE,COMPLETED,ABC"
        )

        assertEquals(1, result.items.size)
        assertEquals(0.0f, result.items[0].rating)
    }

    @Test
    fun parseRating_validFloat_returnsFloat() {
        val result = CsvHelper.parseCsv(
            "title,category,status,rating\n" +
            "Test Movie,MOVIE,COMPLETED,4.5"
        )

        assertEquals(1, result.items.size)
        assertEquals(4.5f, result.items[0].rating)
    }

    @Test
    fun parseRating_tenPointScale_returnsFivePointScale() {
        val result = CsvHelper.parseCsv(
            "title,category,status,rating\n" +
            "Test Movie,MOVIE,COMPLETED,8.0"
        )

        assertEquals(1, result.items.size)
        assertEquals(4.0f, result.items[0].rating)
    }

    @Test
    fun parseRating_outOfBoundsHigh_returnsFive() {
        val result = CsvHelper.parseCsv(
            "title,category,status,rating\n" +
            "Test Movie,MOVIE,COMPLETED,100.0"
        )

        assertEquals(1, result.items.size)
        assertEquals(5.0f, result.items[0].rating)
    }

    @Test
    fun parseRating_outOfBoundsLow_returnsZero() {
        val result = CsvHelper.parseCsv(
            "title,category,status,rating\n" +
            "Test Movie,MOVIE,COMPLETED,-5.0"
        )

        assertEquals(1, result.items.size)
        assertEquals(0.0f, result.items[0].rating)
    }

    @Test
    fun parseRating_emptyString_returnsZero() {
        val result = CsvHelper.parseCsv(
            "title,category,status,rating\n" +
            "Test Movie,MOVIE,COMPLETED,"
        )

        assertEquals(1, result.items.size)
        assertEquals(0.0f, result.items[0].rating)
    }

    @Test
    fun parseMediaType_invalidString_returnsMovie() {
        val result = CsvHelper.parseCsv(
            "title,category,status,rating\n" +
            "Test Item,INVALID_CATEGORY,COMPLETED,5.0"
        )

        assertEquals(1, result.items.size)
        assertEquals(MediaType.MOVIE, result.items[0].category)
    }

    @Test
    fun parseMediaType_unknownString_throwsException_returnsMovie() {
        // "UNKNOWN_TYPE" doesn't match predefined lowercase strings,
        // falling into the `else` block where MediaType.valueOf("UNKNOWN_TYPE") throws,
        // which gets caught and returns MediaType.MOVIE.
        val result = CsvHelper.parseCsv(
            "title,category,status,rating\n" +
            "Test Item,UNKNOWN_TYPE,COMPLETED,5.0"
        )

        assertEquals(1, result.items.size)
        assertEquals(MediaType.MOVIE, result.items[0].category)
    }

    @Test
    fun parseMediaType_validEnumString_returnsEnum() {
        val result = CsvHelper.parseCsv(
            "title,category,status,rating\n" +
            "Test Item,ANIME,COMPLETED,5.0"
        )

        assertEquals(1, result.items.size)
        assertEquals(MediaType.ANIME, result.items[0].category)
    }
}
