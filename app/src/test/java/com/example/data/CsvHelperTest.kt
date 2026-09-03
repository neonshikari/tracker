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
    fun exportToCsv_validItems_returnsCorrectCsvString() {
        val item1 = MediaItem(
            id = "test-id-1",
            title = "Inception",
            originalTitle = null,
            category = MediaType.MOVIE,
            status = MediaStatus.COMPLETED,
            rating = 5.0f,
            progress = 1,
            totalProgress = 1,
            releaseYear = "2010",
            creator = "Christopher Nolan",
            genres = "Sci-Fi, Action",
            synopsis = "A thief who steals corporate secrets through the use of dream-sharing technology.",
            notes = "Great movie!",
            isFavorite = true,
            thumbnailUrl = "thumb1.jpg",
            backdropUrl = "back1.jpg",
            addedDate = 1000L,
            lastUpdated = 2000L
        )

        val item2 = MediaItem(
            id = "test-id-2",
            title = "The \"Matrix\"", // Testing escaped quotes
            originalTitle = "Matrix",
            category = MediaType.MOVIE,
            status = MediaStatus.PLAN_TO_WATCH,
            rating = 0.0f,
            progress = 0,
            totalProgress = 1,
            releaseYear = "1999",
            creator = "Wachowskis",
            genres = "Action, Sci-Fi", // Testing comma
            synopsis = "Line1\nLine2", // Testing newlines
            notes = null,
            isFavorite = false,
            thumbnailUrl = null,
            backdropUrl = null,
            addedDate = 3000L,
            lastUpdated = 4000L
        )

        val resultCsv = CsvHelper.exportToCsv(listOf(item1, item2))

        val expectedHeader = "id,title,originalTitle,category,status,rating,progress,totalProgress,releaseYear,creator,genres,synopsis,notes,isFavorite,thumbnailUrl,backdropUrl,addedDate,lastUpdated\n"
        val expectedRow1 = "test-id-1,Inception,,MOVIE,COMPLETED,5.0,1,1,2010,Christopher Nolan,\"Sci-Fi, Action\",A thief who steals corporate secrets through the use of dream-sharing technology.,Great movie!,true,thumb1.jpg,back1.jpg,1000,2000\n"
        val expectedRow2 = "test-id-2,\"The \"\"Matrix\"\"\",Matrix,MOVIE,PLAN_TO_WATCH,0.0,0,1,1999,Wachowskis,\"Action, Sci-Fi\",\"Line1\nLine2\",,false,,,3000,4000\n"

        assertEquals(expectedHeader + expectedRow1 + expectedRow2, resultCsv)
    }

    @Test
    fun exportToCsv_emptyList_returnsOnlyHeader() {
        val resultCsv = CsvHelper.exportToCsv(emptyList())
        val expectedHeader = "id,title,originalTitle,category,status,rating,progress,totalProgress,releaseYear,creator,genres,synopsis,notes,isFavorite,thumbnailUrl,backdropUrl,addedDate,lastUpdated\n"
        assertEquals(expectedHeader, resultCsv)
    }
}
