package com.example.data

import java.util.UUID

data class CsvParseResult(
    val items: List<MediaItem>,
    val totalRows: Int,
    val successCount: Int,
    val skippedCount: Int,
    val errorMessage: String? = null
)

data class CsvImportResult(
    val parseResult: CsvParseResult,
    val addedCount: Int,
    val updatedCount: Int
) {
    val importedCount: Int get() = addedCount + updatedCount
    val skippedCount: Int get() = parseResult.skippedCount
    val errorMessage: String? get() = parseResult.errorMessage
}

object CsvHelper {

    private const val CSV_HEADER =
        "id,title,originalTitle,category,status,rating,timesWatched,progress,totalProgress,releaseYear,creator,genres,synopsis,notes,isFavorite,thumbnailUrl,backdropUrl,seasonsData,tracksData,addedDate,lastUpdated"

    /**
     * Exports items into a single RFC-4180 compliant CSV string using the canonical template.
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
                item.timesWatched.toString(),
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
                escapeCsv(item.seasonsData ?: ""),
                escapeCsv(item.tracksData ?: ""),
                item.addedDate.toString(),
                item.lastUpdated.toString()
            )
            sb.append(row.joinToString(",")).append("\n")
        }

        return sb.toString()
    }

    /**
     * Groups items by category (in enum order) and generates a separate CSV payload per non-empty category.
     */
    fun exportByCategory(items: List<MediaItem>): Map<MediaType, String> {
        val grouped = LinkedHashMap<MediaType, String>()
        for (category in MediaType.entries) {
            val categoryItems = items.filter { it.category == category }
            if (categoryItems.isNotEmpty()) {
                grouped[category] = exportToCsv(categoryItems)
            }
        }
        return grouped
    }

    /**
     * Generates a sample template CSV using the exact canonical export template,
     * tailored for a specific category or the whole library.
     */
    fun getSampleCsvForCategory(category: MediaType?): String {
        val now = 1700000000000L
        val samples = when (category) {
            MediaType.MUSIC -> listOf(
                MediaItem(
                    id = "sample-music-1",
                    title = "The Dark Side of the Moon",
                    category = MediaType.MUSIC,
                    status = MediaStatus.COMPLETED,
                    rating = 5.0f,
                    timesWatched = 4,
                    progress = 10,
                    totalProgress = 10,
                    releaseYear = "1973",
                    creator = "Pink Floyd",
                    genres = "Progressive Rock, Psychedelic",
                    synopsis = "Legendary concept album.",
                    notes = "Masterpiece vinyl",
                    isFavorite = true,
                    addedDate = now,
                    lastUpdated = now
                ),
                MediaItem(
                    id = "sample-music-2",
                    title = "Random Access Memories",
                    category = MediaType.MUSIC,
                    status = MediaStatus.IN_PROGRESS,
                    rating = 4.8f,
                    timesWatched = 1,
                    progress = 8,
                    totalProgress = 13,
                    releaseYear = "2013",
                    creator = "Daft Punk",
                    genres = "Electronic, Funk",
                    synopsis = "Fourth studio album by Daft Punk.",
                    notes = "Listening on loop",
                    addedDate = now,
                    lastUpdated = now
                )
            )
            MediaType.MOVIE -> listOf(
                MediaItem(
                    id = "sample-movie-1",
                    title = "Inception",
                    category = MediaType.MOVIE,
                    status = MediaStatus.COMPLETED,
                    rating = 5.0f,
                    timesWatched = 2,
                    releaseYear = "2010",
                    creator = "Christopher Nolan",
                    genres = "Sci-Fi, Action",
                    synopsis = "Mind-bending dream heist thriller.",
                    notes = "Incredible sound design",
                    isFavorite = true,
                    addedDate = now,
                    lastUpdated = now
                )
            )
            MediaType.TV_SHOW -> listOf(
                MediaItem(
                    id = "sample-tv-1",
                    title = "Breaking Bad",
                    category = MediaType.TV_SHOW,
                    status = MediaStatus.COMPLETED,
                    rating = 5.0f,
                    timesWatched = 1,
                    progress = 62,
                    totalProgress = 62,
                    releaseYear = "2008",
                    creator = "Vince Gilligan",
                    genres = "Drama, Crime",
                    synopsis = "Chemistry teacher turns meth kingpin.",
                    notes = "All-time greatest series",
                    isFavorite = true,
                    addedDate = now,
                    lastUpdated = now
                )
            )
            MediaType.GAME -> listOf(
                MediaItem(
                    id = "sample-game-1",
                    title = "Elden Ring",
                    category = MediaType.GAME,
                    status = MediaStatus.COMPLETED,
                    rating = 5.0f,
                    timesWatched = 1,
                    progress = 120,
                    totalProgress = 120,
                    releaseYear = "2022",
                    creator = "FromSoftware",
                    genres = "Action RPG, Open World",
                    synopsis = "Rise, Tarnished, and become Elden Lord.",
                    notes = "Beat Malenia solo",
                    isFavorite = true,
                    addedDate = now,
                    lastUpdated = now
                )
            )
            MediaType.BOOK -> listOf(
                MediaItem(
                    id = "sample-book-1",
                    title = "Dune",
                    category = MediaType.BOOK,
                    status = MediaStatus.COMPLETED,
                    rating = 5.0f,
                    timesWatched = 1,
                    progress = 688,
                    totalProgress = 688,
                    releaseYear = "1965",
                    creator = "Frank Herbert",
                    genres = "Sci-Fi, Space Opera",
                    synopsis = "Epic story of politics and survival on Arrakis.",
                    notes = "Classic science fiction",
                    isFavorite = true,
                    addedDate = now,
                    lastUpdated = now
                )
            )
            MediaType.COMIC -> listOf(
                MediaItem(
                    id = "sample-comic-1",
                    title = "Watchmen",
                    category = MediaType.COMIC,
                    status = MediaStatus.COMPLETED,
                    rating = 5.0f,
                    timesWatched = 1,
                    progress = 12,
                    totalProgress = 12,
                    releaseYear = "1986",
                    creator = "Alan Moore, Dave Gibbons",
                    genres = "Graphic Novel, Superhero",
                    synopsis = "Deconstruction of the superhero genre.",
                    notes = "Essential read",
                    addedDate = now,
                    lastUpdated = now
                )
            )
            MediaType.MANGA -> listOf(
                MediaItem(
                    id = "sample-manga-1",
                    title = "Monster",
                    category = MediaType.MANGA,
                    status = MediaStatus.COMPLETED,
                    rating = 5.0f,
                    timesWatched = 1,
                    progress = 162,
                    totalProgress = 162,
                    releaseYear = "1994",
                    creator = "Naoki Urasawa",
                    genres = "Psychological Thriller, Mystery",
                    synopsis = "Dr. Tenma pursues Johan Liebert.",
                    notes = "Peak storytelling",
                    addedDate = now,
                    lastUpdated = now
                )
            )
            MediaType.ANIME -> listOf(
                MediaItem(
                    id = "sample-anime-1",
                    title = "Steins;Gate",
                    category = MediaType.ANIME,
                    status = MediaStatus.COMPLETED,
                    rating = 5.0f,
                    timesWatched = 2,
                    progress = 24,
                    totalProgress = 24,
                    releaseYear = "2011",
                    creator = "White Fox",
                    genres = "Sci-Fi, Psychological Thriller",
                    synopsis = "Eccentric scientist discovers time travel.",
                    notes = "El Psy Kongroo",
                    isFavorite = true,
                    addedDate = now,
                    lastUpdated = now
                )
            )
            null -> listOf(
                MediaItem(
                    id = "sample-movie-1",
                    title = "Inception",
                    category = MediaType.MOVIE,
                    status = MediaStatus.COMPLETED,
                    rating = 5.0f,
                    timesWatched = 2,
                    releaseYear = "2010",
                    creator = "Christopher Nolan",
                    genres = "Sci-Fi, Action",
                    synopsis = "Mind-bending dream heist.",
                    notes = "Iconic soundtrack",
                    isFavorite = true,
                    addedDate = now,
                    lastUpdated = now
                ),
                MediaItem(
                    id = "sample-music-1",
                    title = "The Dark Side of the Moon",
                    category = MediaType.MUSIC,
                    status = MediaStatus.COMPLETED,
                    rating = 5.0f,
                    timesWatched = 4,
                    progress = 10,
                    totalProgress = 10,
                    releaseYear = "1973",
                    creator = "Pink Floyd",
                    genres = "Progressive Rock",
                    synopsis = "Legendary concept album.",
                    notes = "Vinyl edition",
                    addedDate = now,
                    lastUpdated = now
                ),
                MediaItem(
                    id = "sample-book-1",
                    title = "Dune",
                    category = MediaType.BOOK,
                    status = MediaStatus.COMPLETED,
                    rating = 5.0f,
                    timesWatched = 1,
                    progress = 688,
                    totalProgress = 688,
                    releaseYear = "1965",
                    creator = "Frank Herbert",
                    genres = "Sci-Fi",
                    synopsis = "Epic tale of Arrakis.",
                    notes = "Sci-fi essential",
                    addedDate = now,
                    lastUpdated = now
                )
            )
        }
        return exportToCsv(samples)
    }

    /**
     * Parses raw CSV text into MediaItems.
     * Supports the full canonical export template as well as simpler custom CSVs.
     * Category precedence per row: valid CSV category -> targetCategory fallback -> MediaType.MOVIE.
     */
    fun parseCsv(csvContent: String, targetCategory: MediaType? = null): CsvParseResult {
        val cleanedContent = csvContent.removePrefix("\uFEFF")
        if (cleanedContent.isBlank()) {
            return CsvParseResult(emptyList(), 0, 0, 0, "CSV file is empty.")
        }

        val rows = parseCsvRows(cleanedContent)
        if (rows.isEmpty()) {
            return CsvParseResult(emptyList(), 0, 0, 0, "No readable rows found in CSV.")
        }

        val firstRow = rows[0]
        val headerMap = mutableMapOf<String, Int>()
        var dataStartIndex = 0

        val hasHeader = firstRow.any { cell ->
            val norm = cell.trim().lowercase().replace(" ", "").replace("_", "")
            norm in HEADER_DETECTION_TOKENS
        }

        if (hasHeader) {
            firstRow.forEachIndexed { index, name ->
                val normalized = name.trim().lowercase().replace(" ", "").replace("_", "")
                if (normalized.isNotEmpty() && normalized !in headerMap) {
                    headerMap[normalized] = index
                }
            }
            dataStartIndex = 1
        }

        val items = mutableListOf<MediaItem>()
        var skippedCount = 0

        for (i in dataStartIndex until rows.size) {
            val row = rows[i]
            if (row.isEmpty() || row.all { it.isBlank() }) {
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
            totalRows = (rows.size - dataStartIndex).coerceAtLeast(0),
            successCount = items.size,
            skippedCount = skippedCount,
            errorMessage = if (items.isEmpty()) "No valid media records found." else null
        )
    }

    /**
     * Builds the canonical deduplication key used when matching items without matching IDs.
     */
    fun normalizedTitleCategoryKey(category: MediaType, title: String): Pair<MediaType, String> {
        return category to title.trim().lowercase()
    }

    private fun parseRowToMediaItem(
        row: List<String>,
        hasHeader: Boolean,
        headerMap: Map<String, Int>,
        targetCategory: MediaType?
    ): MediaItem? {
        try {
            fun getCell(vararg keys: String, positionalIdx: Int = -1): String? {
                if (hasHeader) {
                    for (k in keys) {
                        val norm = k.lowercase().replace(" ", "").replace("_", "")
                        val idx = headerMap[norm]
                        if (idx != null && idx < row.size) {
                            val v = row[idx].trim()
                            if (v.isNotEmpty()) return v
                        }
                    }
                    return null
                }
                if (positionalIdx in row.indices) {
                    val v = row[positionalIdx].trim()
                    if (v.isNotEmpty()) return v
                }
                return null
            }

            val isFullHeaderlessExport = !hasHeader && row.size >= 18
            val title = getCell("title", "name", "album", "book", "show", "movie", positionalIdx = if (isFullHeaderlessExport) 1 else 0)
            if (title.isNullOrBlank()) {
                return null
            }

            val categoryStr = getCell("category", "type", "mediatype", positionalIdx = 3)
            val parsedCsvCategory = categoryStr?.let { parseMediaTypeOrNull(it) }
            val resolvedCategory: MediaType = parsedCsvCategory ?: targetCategory ?: MediaType.MOVIE

            val originalTitle = getCell("originaltitle", "alttitle", positionalIdx = 2)
            val statusStr = getCell("status", "state", positionalIdx = 4)
            val status = parseMediaStatus(statusStr)

            val ratingStr = getCell("rating", "score", "stars", positionalIdx = 5)
            val rating = parseRating(ratingStr)

            val timesWatchedStr = getCell("timeswatched", "rewatches", "playcount", positionalIdx = 6)
            val timesWatched = (timesWatchedStr?.toIntOrNull() ?: 0).coerceAtLeast(0)

            val progressStr = getCell("progress", "current", "episodeswatched", "chaptersread", "pagesread", "trackslistened", positionalIdx = 7)
            val totalProgressStr = getCell("totalprogress", "total", "episodes", "chapters", "pages", "tracks", "hours", positionalIdx = 8)
            val progress = (progressStr?.toIntOrNull() ?: 0).coerceAtLeast(0)
            val totalProgress = (totalProgressStr?.toIntOrNull() ?: 0).coerceAtLeast(0)

            val releaseYear = getCell("releaseyear", "year", "date", positionalIdx = 9)
            val creator = getCell("creator", "artist", "author", "director", "developer", "studio", positionalIdx = 10)
            val genres = getCell("genres", "genre", "tags", positionalIdx = 11)
            val synopsis = getCell("synopsis", "description", "overview", "summary", positionalIdx = 12)
            val notes = getCell("notes", "comment", "review", positionalIdx = 13)
            val isFavorite = parseBoolean(getCell("isfavorite", "favorite", "fav", positionalIdx = 14))
            val thumbnailUrl = getCell("thumbnailurl", "image", "cover", "poster", positionalIdx = 15)
            val backdropUrl = getCell("backdropurl", "backdrop", positionalIdx = 16)
            val seasonsData = getCell("seasonsdata", "seasons", positionalIdx = 17)
            val tracksData = getCell("tracksdata", "tracks", positionalIdx = 18)

            val now = System.currentTimeMillis()
            val addedDate = getCell("addeddate", "createdat", positionalIdx = 19)
                ?.toLongOrNull()?.takeIf { it > 0L } ?: now
            val lastUpdated = getCell("lastupdated", "updatedat", positionalIdx = 20)
                ?.toLongOrNull()?.takeIf { it > 0L } ?: now

            val customId = getCell("id", positionalIdx = if (isFullHeaderlessExport) 0 else -1) ?: UUID.randomUUID().toString()

            return MediaItem(
                id = customId,
                title = title,
                originalTitle = originalTitle,
                category = resolvedCategory,
                status = status,
                rating = rating,
                timesWatched = timesWatched,
                progress = progress,
                totalProgress = totalProgress,
                thumbnailUrl = thumbnailUrl,
                backdropUrl = backdropUrl,
                releaseYear = releaseYear,
                creator = creator,
                genres = genres,
                synopsis = synopsis,
                isFavorite = isFavorite,
                notes = notes,
                seasonsData = seasonsData,
                tracksData = tracksData,
                addedDate = addedDate,
                lastUpdated = lastUpdated
            )
        } catch (_: Exception) {
            return null
        }
    }

    private fun parseBoolean(raw: String?): Boolean {
        return when (raw?.trim()?.lowercase()) {
            "true", "1", "yes", "y" -> true
            else -> false
        }
    }

    private fun parseMediaTypeOrNull(raw: String): MediaType? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null

        MediaType.entries.firstOrNull {
            it.name.equals(trimmed, ignoreCase = true) ||
                it.displayName.equals(trimmed, ignoreCase = true)
        }?.let { return it }

        val lower = trimmed.lowercase()
        return when {
            lower.contains("music") || lower.contains("album") || lower.contains("song") -> MediaType.MUSIC
            lower.contains("movie") || lower.contains("film") -> MediaType.MOVIE
            lower.contains("tv") || lower.contains("show") || lower.contains("series") -> MediaType.TV_SHOW
            lower.contains("game") || lower.contains("gaming") -> MediaType.GAME
            lower.contains("comic") -> MediaType.COMIC
            lower.contains("manga") -> MediaType.MANGA
            lower.contains("anime") -> MediaType.ANIME
            lower.contains("book") || lower.contains("novel") -> MediaType.BOOK
            else -> null
        }
    }

    private fun parseMediaStatus(raw: String?): MediaStatus {
        if (raw.isNullOrBlank()) return MediaStatus.PLAN_TO_WATCH
        val trimmed = raw.trim()
        MediaStatus.entries.firstOrNull {
            it.name.equals(trimmed, ignoreCase = true) ||
                it.displayName.equals(trimmed, ignoreCase = true)
        }?.let { return it }

        val lower = trimmed.lowercase()
        return when {
            lower.contains("progress") || lower.contains("watching") || lower.contains("playing") || lower.contains("reading") || lower.contains("listening") -> MediaStatus.IN_PROGRESS
            lower.contains("complete") || lower.contains("finished") || lower.contains("done") -> MediaStatus.COMPLETED
            lower.contains("plan") || lower.contains("backlog") || lower.contains("want") || lower.contains("queue") -> MediaStatus.PLAN_TO_WATCH
            lower.contains("hold") || lower.contains("paused") -> MediaStatus.ON_HOLD
            lower.contains("drop") || lower.contains("abandon") -> MediaStatus.DROPPED
            else -> MediaStatus.PLAN_TO_WATCH
        }
    }

    private fun parseRating(raw: String?): Float {
        if (raw.isNullOrBlank()) return 0.0f
        return try {
            val num = raw.trim().toFloat()
            if (num > 5.0f && num <= 10.0f) {
                num / 2.0f
            } else {
                num.coerceIn(0.0f, 5.0f)
            }
        } catch (_: Exception) {
            0.0f
        }
    }

    /**
     * Splits CSV into rows and cells handling quoted commas, escaped quotes, and embedded newlines.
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

    private val HEADER_DETECTION_TOKENS = setOf(
        "id", "title", "originaltitle", "name", "album", "category", "type",
        "mediatype", "creator", "artist", "author", "director", "status",
        "rating", "timeswatched", "progress", "totalprogress", "releaseyear",
        "year", "genres", "seasonsdata", "tracksdata"
    )
}
