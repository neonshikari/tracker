package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Test

class CsvHelperTest {

    @Test
    fun `parseMediaStatus fallback to PLAN_TO_WATCH when exception thrown for invalid status`() {
        // Given an invalid status string that doesn't match any keyword and isn't a valid Enum name
        // E.g. UNKNOWN_STATUS doesn't match 'progress', 'complete', 'plan', 'hold', 'drop'
        // and throws IllegalArgumentException in MediaStatus.valueOf()
        val csvContent = """
            title,status
            Test Movie,UNKNOWN_STATUS
        """.trimIndent()

        // When parsing the CSV
        val result = CsvHelper.parseCsv(csvContent)

        // Then it should fall back to PLAN_TO_WATCH in the catch block
        assertEquals(1, result.successCount)
        assertEquals(MediaStatus.PLAN_TO_WATCH, result.items[0].status)
    }

    @Test
    fun `parseMediaStatus falls back to PLAN_TO_WATCH for completely random string`() {
        val csvContent = """
            title,status
            Test Book,RANDOM_123!@#
        """.trimIndent()

        val result = CsvHelper.parseCsv(csvContent)

        assertEquals(1, result.successCount)
        assertEquals(MediaStatus.PLAN_TO_WATCH, result.items[0].status)
    }
}
