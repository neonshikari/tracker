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
    fun parseMediaStatus_invalidString_returnsPlanToWatch() {
        val result = CsvHelper.parseCsv(
            "title,category,status,rating\n" +
            "Test Item,MOVIE,INVALID_STATUS,5.0"
        )

        assertEquals(1, result.items.size)
        assertEquals(MediaStatus.PLAN_TO_WATCH, result.items[0].status)
    }
}
