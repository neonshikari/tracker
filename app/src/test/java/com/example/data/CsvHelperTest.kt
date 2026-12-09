package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
    fun parseMediaType_unknownString_returnsMovie() {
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

    @Test
    fun exportAndImportRoundTrip_preservesAllFieldsAndSpecialCharacters() {
        val seasonsJson = "[{\"seasonNumber\":1,\"name\":\"Season 1\",\"episodeCount\":9,\"airYear\":\"2021\"}]"
        val tracksJson = "[{\"trackNumber\":1,\"title\":\"Come Together\",\"duration\":\"4:20\",\"isFavorite\":true}]"
        val items = listOf(
            MediaItem(
                id = "show-arcane",
                title = "Arcane",
                originalTitle = "Arcane: League of Legends",
                category = MediaType.TV_SHOW,
                status = MediaStatus.IN_PROGRESS,
                rating = 4.9f,
                timesWatched = 2,
                progress = 12,
                totalProgress = 18,
                thumbnailUrl = "https://example.com/arcane.jpg",
                backdropUrl = "https://example.com/arcane_bg.jpg",
                releaseYear = "2021",
                creator = "Fortiche, Riot Games",
                genres = "Animation, Sci-Fi",
                synopsis = "Two sisters, \"Vi\" and Jinx.\nSeason 1 in Piltover.",
                isFavorite = true,
                notes = "Masterpiece, 10/10",
                seasonsData = seasonsJson,
                addedDate = 1700000001000L,
                lastUpdated = 1700000002000L
            ),
            MediaItem(
                id = "album-abbey",
                title = "Abbey Road",
                category = MediaType.MUSIC,
                status = MediaStatus.COMPLETED,
                rating = 5.0f,
                timesWatched = 7,
                progress = 17,
                totalProgress = 17,
                releaseYear = null,
                creator = "The Beatles",
                isFavorite = false,
                tracksData = tracksJson,
                addedDate = 1700000003000L,
                lastUpdated = 1700000004000L
            )
        )

        val csvWithBom = "\uFEFF" + CsvHelper.exportToCsv(items)
        val parsed = CsvHelper.parseCsv(csvWithBom)

        assertEquals(2, parsed.items.size)
        assertEquals(0, parsed.skippedCount)

        val first = parsed.items[0]
        assertEquals("show-arcane", first.id)
        assertEquals("Arcane", first.title)
        assertEquals("Arcane: League of Legends", first.originalTitle)
        assertEquals(MediaType.TV_SHOW, first.category)
        assertEquals(MediaStatus.IN_PROGRESS, first.status)
        assertEquals(4.9f, first.rating)
        assertEquals(2, first.timesWatched)
        assertEquals(12, first.progress)
        assertEquals(18, first.totalProgress)
        assertEquals("Fortiche, Riot Games", first.creator)
        assertEquals("Two sisters, \"Vi\" and Jinx.\nSeason 1 in Piltover.", first.synopsis)
        assertTrue(first.isFavorite)
        assertEquals(seasonsJson, first.seasonsData)
        assertEquals(1700000001000L, first.addedDate)
        assertEquals(1700000002000L, first.lastUpdated)

        val second = parsed.items[1]
        assertEquals("album-abbey", second.id)
        assertEquals(MediaType.MUSIC, second.category)
        assertEquals(7, second.timesWatched)
        assertNull(second.releaseYear)
        assertFalse(second.isFavorite)
        assertEquals(tracksJson, second.tracksData)
    }

    @Test
    fun exportByCategory_createsSeparatePayloadsPerPopulatedCategoryAndRoundTrips() {
        val library = listOf(
            MediaItem(id = "m1", title = "Inception", category = MediaType.MOVIE, status = MediaStatus.COMPLETED),
            MediaItem(id = "b1", title = "Dune", category = MediaType.BOOK, status = MediaStatus.COMPLETED),
            MediaItem(id = "b2", title = "Foundation", category = MediaType.BOOK, status = MediaStatus.IN_PROGRESS)
        )

        val perCategory = CsvHelper.exportByCategory(library)

        assertEquals(setOf(MediaType.MOVIE, MediaType.BOOK), perCategory.keys)
        val parsedMovies = CsvHelper.parseCsv(perCategory.getValue(MediaType.MOVIE))
        val parsedBooks = CsvHelper.parseCsv(perCategory.getValue(MediaType.BOOK))

        assertEquals(listOf("Inception"), parsedMovies.items.map { it.title })
        assertEquals(listOf("Dune", "Foundation"), parsedBooks.items.map { it.title })
    }

    @Test
    fun parseCsv_withSelectedFallback_preservesExplicitCsvCategoryAndFallsBackWhenMissing() {
        val csv = "title,category,status\n" +
            "Attack on Titan,ANIME,COMPLETED\n" +
            "The Hobbit,,IN_PROGRESS"

        val parsed = CsvHelper.parseCsv(csv, targetCategory = MediaType.BOOK)

        assertEquals(2, parsed.items.size)
        assertEquals(MediaType.ANIME, parsed.items[0].category)
        assertEquals(MediaType.BOOK, parsed.items[1].category)
    }

    @Test
    fun sampleTemplates_matchCanonicalExportFormatAndParseCleanly() {
        val allSample = CsvHelper.getSampleCsvForCategory(null)
        val parsedAll = CsvHelper.parseCsv(allSample)
        assertEquals(3, parsedAll.items.size)

        for (category in MediaType.entries) {
            val catSample = CsvHelper.getSampleCsvForCategory(category)
            val parsedCat = CsvHelper.parseCsv(catSample, targetCategory = category)
            assertTrue(parsedCat.items.isNotEmpty())
            assertTrue(parsedCat.items.all { it.category == category })
        }
    }

    @Test
    fun mergeImportedItems_updatesExistingByIdOrTitleAndCategoryWithoutDuplicating() {
        val existing = listOf(
            MediaItem(
                id = "id-1",
                title = "Dune",
                category = MediaType.BOOK,
                status = MediaStatus.IN_PROGRESS,
                progress = 100,
                addedDate = 1000L
            ),
            MediaItem(
                id = "id-2",
                title = "Interstellar",
                category = MediaType.MOVIE,
                status = MediaStatus.PLAN_TO_WATCH,
                addedDate = 2000L
            )
        )

        val incoming = listOf(
            // Match by ID
            MediaItem(
                id = "id-1",
                title = "Dune",
                category = MediaType.BOOK,
                status = MediaStatus.COMPLETED,
                progress = 688,
                addedDate = 9999L
            ),
            // Match by normalized title + category despite different generated ID
            MediaItem(
                id = "random-new-uuid",
                title = "  interstellar ",
                category = MediaType.MOVIE,
                status = MediaStatus.COMPLETED,
                rating = 5.0f,
                addedDate = 9999L
            ),
            // Brand new entry
            MediaItem(
                id = "id-3",
                title = "Arrival",
                category = MediaType.MOVIE,
                status = MediaStatus.COMPLETED
            )
        )

        val (merged, counts) = MediaRepository.mergeImportedItems(incoming, existing, now = 5000L)

        assertEquals(1, counts.first) // 1 added
        assertEquals(2, counts.second) // 2 updated
        assertEquals(3, merged.size)

        val updatedDune = merged.first { it.id == "id-1" }
        assertEquals(MediaStatus.COMPLETED, updatedDune.status)
        assertEquals(1000L, updatedDune.addedDate)

        val updatedInterstellar = merged.first { it.id == "id-2" }
        assertEquals(MediaStatus.COMPLETED, updatedInterstellar.status)
        assertEquals(5.0f, updatedInterstellar.rating)
        assertEquals(2000L, updatedInterstellar.addedDate)
    }
}
