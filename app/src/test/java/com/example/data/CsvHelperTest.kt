package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvHelperTest {

    @Test
    fun parseCsv_withEmptyString_returnsError() {
        val result = CsvHelper.parseCsv("")

        assertTrue(result.items.isEmpty())
        assertEquals(0, result.totalRows)
        assertEquals(0, result.successCount)
        assertEquals(0, result.skippedCount)
        assertEquals("CSV file is empty.", result.errorMessage)
    }
}
