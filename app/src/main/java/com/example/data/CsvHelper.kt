package com.example.data

import java.util.UUID

data class CsvParseResult(
    val items: List<MediaItem>,
    val totalRows: Int,
    val successCount: Int,
    val skippedCount: Int,
    val errorMessage: String? = null
)

object CsvHelper {

    private const val CSV_HEADER = "id,title,originalTitle,category,status,rating,progress,totalProgress,releaseYear,creator,genres,synopsis,notes,isFavorite,thumbnailUrl,backdropUrl,addedDate,lastUpdated"

    /**
     * Exports all items into a single RFC-4180 compliant CSV string.
     */
    fun exportToCsv(items: List<MediaItem>): String {
        val sb = StringBuilder()
        sb.append(CSV_HEADER).append("\n")

        for (item in items) {
            val row = listOf(
                escapeCsv(item.id),
                escapeCsv(item.title),
                escapeCsv(item.originalTitle ?: ""),
                escapeCsv(item.category.name),
                escapeCsv(item.status.name),
                item.rating.toString(),
                item.progress.toString(),
                item.totalProgress.toString(),
                escapeCsv(item.releaseYear ?: ""),
                escapeCsv(item.creator ?: ""),
                escapeCsv(item.genres ?: ""),
                escapeCsv(item.synopsis ?: ""),
                escapeCsv(item.notes ?: ""),
                item.isFavorite.toString(),
                escapeCsv(item.thumbnailUrl ?: ""),
                escapeCsv(item.backdropUrl ?: ""),
                item.addedDate.toString(),
                item.lastUpdated.toString()
            )
            sb.append(row.joinToString(",")).append("\n")
        }

        return sb.toString()
    }

    /**
     * Generates a sample template CSV tailored for a specific category or all categories.
     */
    fun getSampleCsvForCategory(category: MediaType?): String {
        return when (category) {
            MediaType.MUSIC -> {
                "title,creator,status,rating,progress,totalProgress,releaseYear,genres,synopsis,notes\n" +
                "\"The Dark Side of the Moon\",\"Pink Floyd\",\"COMPLETED\",5.0,10,10,\"1973\",\"Progressive Rock, Psychedelic\",\"Legendary concept album.\",\"Masterpiece vinyl\"\n" +
                "\"Abbey Road\",\"The Beatles\",\"COMPLETED\",5.0,17,17,\"1969\",\"Rock, Pop Rock\",\"Eleventh studio album.\",\"Favorite track: Something\"\n" +
                "\"Random Access Memories\",\"Daft Punk\",\"IN_PROGRESS\",4.8,8,13,\"2013\",\"Electronic, Funk\",\"Daft Punk fourth studio album.\",\"Listening on loop\""
            }
            MediaType.MOVIE -> {
                "title,creator,status,rating,progress,totalProgress,releaseYear,genres,synopsis,notes\n" +
                "\"Inception\",\"Christopher Nolan\",\"COMPLETED\",5.0,1,1,\"2010\",\"Sci-Fi, Action\",\"Mind-bending dream heist thriller.\",\"Incredible sound design\"\n" +
                "\"Interstellar\",\"Christopher Nolan\",\"COMPLETED\",5.0,1,1,\"2014\",\"Sci-Fi, Adventure\",\"Journey beyond the stars to save humanity.\",\"Hans Zimmer score\"\n" +
                "\"Dune: Part Two\",\"Denis Villeneuve\",\"PLAN_TO_WATCH\",0.0,0,1,\"2024\",\"Sci-Fi, Adventure\",\"Paul Atreides unites with the Fremen.\",\"Watch in IMAX\""
            }
            MediaType.TV_SHOW -> {
                "title,creator,status,rating,progress,totalProgress,releaseYear,genres,synopsis,notes\n" +
                "\"Breaking Bad\",\"Vince Gilligan\",\"COMPLETED\",5.0,62,62,\"2008\",\"Drama, Crime\",\"Chemistry teacher turns meth kingpin.\",\"All-time greatest series\"\n" +
                "\"Stranger Things\",\"The Duffer Brothers\",\"IN_PROGRESS\",4.5,25,34,\"2016\",\"Sci-Fi, Horror, Drama\",\"Kids uncover supernatural mysteries.\",\"Season 4 is amazing\""
            }
            MediaType.GAME -> {
                "title,creator,status,rating,progress,totalProgress,releaseYear,genres,synopsis,notes\n" +
                "\"Elden Ring\",\"FromSoftware\",\"COMPLETED\",5.0,120,120,\"2022\",\"Action RPG, Open World\",\"Rise, Tarnished, and become Elden Lord.\",\"Beat Malenia solo!\"\n" +
                "\"The Witcher 3: Wild Hunt\",\"CD Projekt Red\",\"COMPLETED\",5.0,150,150,\"2015\",\"RPG, Open World\",\"Geralt searches for Ciri.\",\"Both DLCs completed\""
            }
            MediaType.BOOK -> {
                "title,creator,status,rating,progress,totalProgress,releaseYear,genres,synopsis,notes\n" +
                "\"Dune\",\"Frank Herbert\",\"COMPLETED\",5.0,688,688,\"1965\",\"Sci-Fi, Space Opera\",\"Epic story of politics and survival on Arrakis.\",\"Classic science fiction\"\n" +
                "\"Project Hail Mary\",\"Andy Weir\",\"COMPLETED\",4.9,496,496,\"2021\",\"Sci-Fi, Hard Fiction\",\"A lone astronaut must save the Earth.\",\"Rocky is the best\""
            }
            MediaType.COMIC -> {
                "title,creator,status,rating,progress,totalProgress,releaseYear,genres,synopsis,notes\n" +
                "\"Watchmen\",\"Alan Moore, Dave Gibbons\",\"COMPLETED\",5.0,12,12,\"1986\",\"Graphic Novel, Superhero\",\"Deconstruction of the superhero genre.\",\"Essential read\"\n" +
                "\"The Sandman\",\"Neil Gaiman\",\"IN_PROGRESS\",4.8,24,75,\"1989\",\"Dark Fantasy, Mythology\",\"The Lord of Dreams returns.\",\"Preludes & Nocturnes\""
            }
            MediaType.MANGA -> {
                "title,creator,status,rating,progress,totalProgress,releaseYear,genres,synopsis,notes\n" +
                "\"Berserk\",\"Kentaro Miura\",\"IN_PROGRESS\",5.0,300,375,\"1989\",\"Dark Fantasy, Action\",\"The journey of Guts, the Black Swordsman.\",\"Golden Age arc is unmatched\"\n" +
                "\"Monster\",\"Naoki Urasawa\",\"COMPLETED\",5.0,162,162,\"1994\",\"Psychological Thriller, Mystery\",\"Dr. Tenma pursues Johan Liebert.\",\"Peak storytelling\""
            }
            MediaType.ANIME -> {
                "title,creator,status,rating,progress,totalProgress,releaseYear,genres,synopsis,notes\n" +
                "\"Steins;Gate\",\"White Fox\",\"COMPLETED\",5.0,24,24,\"2011\",\"Sci-Fi, Psychological Thriller\",\"Eccentric scientist discovers time travel.\",\"El Psy Kongroo\"\n" +
                "\"Attack on Titan\",\"Wit Studio / MAPPA\",\"COMPLETED\",4.9,89,89,\"2013\",\"Action, Dark Fantasy\",\"Humanity fights against giant Titans.\",\"Shinzou wo Sasageyo\""
            }
            null -> {
                "category,title,creator,status,rating,progress,totalProgress,releaseYear,genres,synopsis,notes\n" +
                "\"MUSIC\",\"The Dark Side of the Moon\",\"Pink Floyd\",\"COMPLETED\",5.0,10,10,\"1973\",\"Progressive Rock\",\"Legendary concept album.\",\"Vinyl edition\"\n" +
                "\"MOVIE\",\"Inception\",\"Christopher Nolan\",\"COMPLETED\",5.0,1,1,\"2010\",\"Sci-Fi, Action\",\"Mind-bending dream heist.\",\"Iconic soundtrack\"\n" +
                "\"BOOK\",\"Dune\",\"Frank Herbert\",\"COMPLETED\",5.0,688,688,\"1965\",\"Sci-Fi\",\"Epic tale of Arrakis.\",\"Sci-fi essential\""
            }
        }
    }

    /**
     * Parses raw CSV text into a list of MediaItems.
     * @param csvContent The CSV text content.
     * @param targetCategory If importing for a specific category, overrides rows missing category or defaults to this category.
     */
    fun parseCsv(csvContent: String, targetCategory: MediaType? = null): CsvParseResult {
        if (csvContent.isBlank()) {
            return CsvParseResult(emptyList(), 0, 0, 0, "CSV file is empty.")
        }

        val rows = parseCsvRows(csvContent)
        if (rows.isEmpty()) {
            return CsvParseResult(emptyList(), 0, 0, 0, "No readable rows found in CSV.")
        }

        // Determine if first row is a header
        val firstRow = rows[0]
        val headerMap = mutableMapOf<String, Int>()
        var dataStartIndex = 0

        val hasHeader = firstRow.any { cell ->
            val lower = cell.trim().lowercase()
            lower in listOf("title", "name", "album", "category", "type", "creator", "artist", "author", "director", "status", "rating", "progress", "year", "genres")
        }

        if (hasHeader) {
            firstRow.forEachIndexed { index, name ->
                val normalized = name.trim().lowercase().replace(" ", "").replace("_", "")
                headerMap[normalized] = index
            }
            dataStartIndex = 1
        }

        val items = mutableListOf<MediaItem>()
        var skippedCount = 0

        for (i in dataStartIndex until rows.size) {
            val row = rows[i]
            if (row.isEmpty() || (row.size == 1 && row[0].isBlank())) {
                continue
            }

            val item = parseRowToMediaItem(row, hasHeader, headerMap, targetCategory)
            if (item != null) {
                items.add(item)
            } else {
                skippedCount++
            }
        }

        return CsvParseResult(
            items = items,
            totalRows = rows.size - dataStartIndex,
            successCount = items.size,
            skippedCount = skippedCount,
            errorMessage = if (items.isEmpty()) "No valid media records found." else null
        )
    }

    private fun parseRowToMediaItem(
        row: List<String>,
        hasHeader: Boolean,
        headerMap: Map<String, Int>,
        targetCategory: MediaType?
    ): MediaItem? {
        try {
            fun getCell(vararg keys: String, defaultIdx: Int = -1): String? {
                if (hasHeader) {
                    for (k in keys) {
                        val norm = k.lowercase().replace(" ", "").replace("_", "")
                        val idx = headerMap[norm]
                        if (idx != null && idx < row.size) {
                            val v = row[idx].trim()
                            if (v.isNotEmpty()) return v
                        }
                    }
                }
                if (defaultIdx in row.indices) {
                    val v = row[defaultIdx].trim()
                    if (v.isNotEmpty()) return v
                }
                return null
            }

            // Parse title (mandatory)
            val title = getCell("title", "name", "album", "book", "show", "movie", defaultIdx = 0)
            if (title.isNullOrBlank()) {
                return null
            }

            // Parse category
            val categoryStr = getCell("category", "type", "mediatype", defaultIdx = 3)
            val resolvedCategory: MediaType = if (targetCategory != null) {
                targetCategory
            } else if (categoryStr != null) {
                parseMediaType(categoryStr)
            } else {
                MediaType.MOVIE
            }

            // Parse creator
            val creator = getCell("creator", "artist", "author", "director", "developer", "studio", defaultIdx = 9)

            // Parse status
            val statusStr = getCell("status", "state", defaultIdx = 4)
            val status = parseMediaStatus(statusStr)

            // Parse rating
            val ratingStr = getCell("rating", "score", "stars", defaultIdx = 5)
            val rating = parseRating(ratingStr)

            // Parse progress and total progress
            val progressStr = getCell("progress", "current", "episodeswatched", "chaptersread", "pagesread", "trackslistened", defaultIdx = 6)
            val totalProgressStr = getCell("totalprogress", "total", "episodes", "chapters", "pages", "tracks", "hours", defaultIdx = 7)
            val progress = progressStr?.toIntOrNull() ?: 0
            val totalProgress = totalProgressStr?.toIntOrNull() ?: 0

            // Other metadata
            val releaseYear = getCell("releaseyear", "year", "date", defaultIdx = 8)
            val genres = getCell("genres", "genre", "tags", defaultIdx = 10)
            val synopsis = getCell("synopsis", "description", "overview", "summary", defaultIdx = 11)
            val notes = getCell("notes", "comment", "review", defaultIdx = 12)
            val isFavorite = getCell("isfavorite", "favorite", "fav", defaultIdx = 13)?.toBooleanStrictOrNull() ?: false
            val thumbnailUrl = getCell("thumbnailurl", "image", "cover", "poster", defaultIdx = 14)
            val backdropUrl = getCell("backdropurl", "backdrop", defaultIdx = 15)
            val customId = getCell("id", defaultIdx = -1) ?: UUID.randomUUID().toString()

            return MediaItem(
                id = customId,
                title = title,
                category = resolvedCategory,
                status = status,
                rating = rating,
                progress = progress.coerceAtLeast(0),
                totalProgress = totalProgress.coerceAtLeast(0),
                releaseYear = releaseYear ?: "2024",
                creator = creator,
                genres = genres,
                synopsis = synopsis,
                notes = notes,
                isFavorite = isFavorite,
                thumbnailUrl = thumbnailUrl,
                backdropUrl = backdropUrl,
                addedDate = System.currentTimeMillis(),
                lastUpdated = System.currentTimeMillis()
            )
        } catch (e: Exception) {
            return null
        }
    }

    private fun parseMediaType(raw: String): MediaType {
        val lower = raw.trim().lowercase()
        return when {
            lower.contains("music") || lower.contains("album") || lower.contains("song") -> MediaType.MUSIC
            lower.contains("movie") || lower.contains("film") -> MediaType.MOVIE
            lower.contains("tv") || lower.contains("show") || lower.contains("series") -> MediaType.TV_SHOW
            lower.contains("game") || lower.contains("gaming") -> MediaType.GAME
            lower.contains("comic") -> MediaType.COMIC
            lower.contains("manga") -> MediaType.MANGA
            lower.contains("anime") -> MediaType.ANIME
            lower.contains("book") || lower.contains("novel") -> MediaType.BOOK
            else -> {
                try {
                    MediaType.valueOf(raw.trim().uppercase())
                } catch (e: Exception) {
                    MediaType.MOVIE
                }
            }
        }
    }

    private fun parseMediaStatus(raw: String?): MediaStatus {
        if (raw.isNullOrBlank()) return MediaStatus.PLAN_TO_WATCH
        val lower = raw.trim().lowercase()
        return when {
            lower.contains("progress") || lower.contains("watching") || lower.contains("playing") || lower.contains("reading") || lower.contains("listening") -> MediaStatus.IN_PROGRESS
            lower.contains("complete") || lower.contains("finished") || lower.contains("done") -> MediaStatus.COMPLETED
            lower.contains("plan") || lower.contains("backlog") || lower.contains("want") || lower.contains("queue") -> MediaStatus.PLAN_TO_WATCH
            lower.contains("hold") || lower.contains("paused") -> MediaStatus.ON_HOLD
            lower.contains("drop") || lower.contains("abandon") -> MediaStatus.DROPPED
            else -> {
                try {
                    MediaStatus.valueOf(raw.trim().uppercase())
                } catch (e: Exception) {
                    MediaStatus.PLAN_TO_WATCH
                }
            }
        }
    }

    private fun parseRating(raw: String?): Float {
        if (raw.isNullOrBlank()) return 0.0f
        return try {
            val num = raw.trim().toFloat()
            if (num > 5.0f && num <= 10.0f) {
                num / 2.0f // Convert 10-point scale to 5.0 scale
            } else {
                num.coerceIn(0.0f, 5.0f)
            }
        } catch (e: Exception) {
            0.0f
        }
    }

    /**
     * Splits CSV into rows and cells handling quoted commas, escaped quotes, and newlines.
     */
    private fun parseCsvRows(csvText: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val currentCell = StringBuilder()
        var insideQuotes = false
        var i = 0
        val len = csvText.length

        while (i < len) {
            val c = csvText[i]

            if (c == '"') {
                if (insideQuotes && i + 1 < len && csvText[i + 1] == '"') {
                    // Escaped quote ("")
                    currentCell.append('"')
                    i++
                } else {
                    insideQuotes = !insideQuotes
                }
            } else if (c == ',' && !insideQuotes) {
                currentRow.add(currentCell.toString())
                currentCell.clear()
            } else if ((c == '\n' || c == '\r') && !insideQuotes) {
                if (c == '\r' && i + 1 < len && csvText[i + 1] == '\n') {
                    i++
                }
                currentRow.add(currentCell.toString())
                currentCell.clear()
                if (currentRow.any { it.isNotBlank() }) {
                    rows.add(currentRow.toList())
                }
                currentRow.clear()
            } else {
                currentCell.append(c)
            }
            i++
        }

        if (currentCell.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(currentCell.toString())
            if (currentRow.any { it.isNotBlank() }) {
                rows.add(currentRow.toList())
            }
        }

        return rows
    }

    private fun escapeCsv(value: String): String {
        return if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
    }
}
