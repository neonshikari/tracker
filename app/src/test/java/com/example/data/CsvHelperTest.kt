package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Test

class CsvHelperTest {
    @Test
    fun parseMediaType_invalidString_returnsMovie() {
        val csv = """title,category
Test Title,INVALID_CATEGORY"""

        val result = CsvHelper.parseCsv(csv)

        assertEquals(1, result.successCount)
        assertEquals(1, result.items.size)
        // Since INVALID_CATEGORY doesn't contain movie, film, tv, etc., and throws exception in MediaType.valueOf, it should fallback to MediaType.MOVIE
        assertEquals(MediaType.MOVIE, result.items[0].category)
    }
}
