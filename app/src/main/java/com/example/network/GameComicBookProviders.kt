package com.example.network

import com.example.data.MediaType
import com.example.data.SearchResultItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.supervisorScope
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID

internal object GameComicBookProviders {

    // ========================
    // VIDEO GAMES PROVIDERS
    // ========================

    suspend fun fetchWikipediaGames(encodedQuery: String): List<SearchResultItem> {
        return try {
            val urlStr =
                "https://en.wikipedia.org/w/api.php?action=query&format=json&generator=search&gsrsearch=$encodedQuery+video+game&gsrlimit=6&prop=pageimages|extracts|info&pithumbsize=600&exintro=1&explaintext=1"
            val jsonStr = MediaHttpClient.get(urlStr) ?: return emptyList()
            val pages = JSONObject(jsonStr)
                .optJSONObject("query")
                ?.optJSONObject("pages")
                ?: return emptyList()

            val results = mutableListOf<SearchResultItem>()
            val keys = pages.keys()
            while (keys.hasNext()) {
                val page = pages.getJSONObject(keys.next())
                val rawTitle = page.optString("title")
                val cleanTitle = rawTitle.replace(" (video game)", "").replace(" (game)", "").trim()
                if (cleanTitle.isBlank() || cleanTitle.startsWith("List of") || cleanTitle.startsWith("Category:")) continue

                val extract = page.optString("extract", "")
                val extractLower = extract.lowercase()
                if (!extractLower.contains("game") && !extractLower.contains("playstation") &&
                    !extractLower.contains("nintendo") && !extractLower.contains("xbox") &&
                    !extractLower.contains("fromsoftware") && !extractLower.contains("rpg") &&
                    !extractLower.contains("action") && !extractLower.contains("adventure")
                ) {
                    continue
                }

                val thumbUrl = page.optJSONObject("thumbnail")?.optString("source")?.ifBlank { null }
                val releaseYear = SearchRanking.YEAR_REGEX.find(extract)?.value ?: "2022"
                val developer = SearchRanking.WIKI_DEV_REGEX.find(extract)?.groupValues?.get(1)?.trim() ?: "Video Game"
                val genres = when {
                    extractLower.contains("action role-playing") || extractLower.contains("action-rpg") || extractLower.contains("soulslike") -> "Action RPG, Dark Fantasy"
                    extractLower.contains("role-playing") || extractLower.contains("rpg") -> "Role-Playing (RPG), Adventure"
                    extractLower.contains("first-person shooter") || extractLower.contains("fps") -> "First-Person Shooter, Action"
                    extractLower.contains("platform") -> "Platformer, Adventure"
                    extractLower.contains("action-adventure") -> "Action-Adventure"
                    extractLower.contains("survival horror") -> "Survival Horror, Adventure"
                    extractLower.contains("stealth") -> "Stealth, Action"
                    extractLower.contains("racing") -> "Racing, Simulation"
                    extractLower.contains("fighting") -> "Fighting, Action"
                    else -> "Video Game, Action-Adventure"
                }

                results.add(
                    SearchResultItem(
                        id = "wiki-game-${page.optLong("pageid")}",
                        title = cleanTitle,
                        category = MediaType.GAME,
                        releaseYear = releaseYear,
                        creator = developer,
                        genres = genres,
                        synopsis = if (extract.length > 300) extract.take(300) + "..." else extract.ifBlank { "Video game entry for $cleanTitle." },
                        totalProgress = 40,
                        thumbnailUrl = thumbUrl,
                        backdropUrl = thumbUrl,
                        defaultRating = 4.8f
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun fetchSteamGames(encodedQuery: String): List<SearchResultItem> = supervisorScope {
        try {
            val urlStr = "https://store.steampowered.com/api/storesearch/?term=$encodedQuery&l=english&cc=US"
            val jsonStr = MediaHttpClient.get(urlStr) ?: return@supervisorScope emptyList()
            val items = JSONObject(jsonStr).optJSONArray("items") ?: return@supervisorScope emptyList()

            val maxItems = minOf(items.length(), 8)
            val deferredDetails = (0 until minOf(maxItems, 2)).associateWith { idx ->
                val id = items.getJSONObject(idx).optLong("id")
                async(Dispatchers.IO) {
                    try {
                        val detailJson = MediaHttpClient.get("https://store.steampowered.com/api/appdetails?appids=$id")
                        if (detailJson != null) JSONObject(detailJson) else null
                    } catch (_: Exception) {
                        null
                    }
                }
            }

            val results = ArrayList<SearchResultItem>(maxItems)
            for (i in 0 until maxItems) {
                val item = items.getJSONObject(i)
                val name = item.optString("name")
                if (name.isBlank()) continue

                val id = item.optLong("id")
                val metascore = item.optInt("metascore", 85)
                val portraitCover = "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/$id/library_600x900_2x.jpg"
                val headerImage = "https://cdn.cloudflare.steamstatic.com/steam/apps/$id/header.jpg"

                var releaseYear = "2022"
                var developer = "Steam Game"
                var genreStr = "Video Game, Action"
                var synopsis = "PC Video game available on Steam Store & SteamDB."

                if (i < 2) {
                    try {
                        val detailRoot = deferredDetails[i]?.await()
                        val appObj = detailRoot?.optJSONObject(id.toString())
                        if (appObj?.optBoolean("success") == true) {
                            val data = appObj.optJSONObject("data")
                            if (data != null) {
                                val shortDesc = data.optString("short_description", "")
                                if (shortDesc.isNotBlank()) synopsis = shortDesc

                                val dateStr = data.optJSONObject("release_date")?.optString("date", "")
                                if (!dateStr.isNullOrBlank()) {
                                    SearchRanking.YEAR_REGEX.find(dateStr)?.value?.let { releaseYear = it }
                                }

                                val devsArr = data.optJSONArray("developers")
                                if (devsArr != null && devsArr.length() > 0) {
                                    developer = devsArr.getString(0)
                                }

                                val genresArr = data.optJSONArray("genres")
                                if (genresArr != null && genresArr.length() > 0) {
                                    genreStr = (0 until genresArr.length()).joinToString(", ") {
                                        genresArr.getJSONObject(it).optString("description")
                                    }
                                }
                            }
                        }
                    } catch (_: Exception) {
                        // Keep defaults
                    }
                }

                results.add(
                    SearchResultItem(
                        id = "steam-game-$id",
                        title = name,
                        category = MediaType.GAME,
                        releaseYear = releaseYear,
                        creator = developer,
                        genres = genreStr,
                        synopsis = synopsis,
                        totalProgress = 40,
                        thumbnailUrl = portraitCover,
                        backdropUrl = headerImage,
                        defaultRating = (metascore / 20.0).toFloat().coerceIn(1.0f, 5.0f)
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * IGDB v4 Games API using real Twitch OAuth2 Client Credentials flow via .env secrets.
     * Automatically refreshes expired/401 tokens once.
     */
    suspend fun fetchIgdbGames(rawQuery: String): List<SearchResultItem> {
        val sanitizedQuery = rawQuery
            .replace("\\", "")
            .replace("\"", "")
            .replace(";", "")
            .replace("\n", " ")
            .replace("\r", " ")
            .trim()
        if (sanitizedQuery.isBlank()) return emptyList()

        val initialCredentials = TwitchOAuthManager.getAccessToken() ?: return emptyList()
        val queryBody =
            "fields name, summary, cover.image_id, first_release_date, involved_companies.company.name, genres.name, total_rating; search \"$sanitizedQuery\"; limit 8;"

        suspend fun queryWith(clientId: String, token: String): HttpResult {
            return MediaHttpClient.postRawDetailed(
                url = "https://api.igdb.com/v4/games",
                body = queryBody,
                headers = mapOf(
                    "Client-ID" to clientId,
                    "Authorization" to "Bearer $token"
                )
            )
        }

        var response = queryWith(initialCredentials.first, initialCredentials.second)
        if (response.code == 401) {
            TwitchOAuthManager.invalidateToken()
            val refreshed = TwitchOAuthManager.getAccessToken(forceRefresh = true) ?: return emptyList()
            response = queryWith(refreshed.first, refreshed.second)
        }

        if (!response.isSuccessful || response.body.isNullOrBlank()) return emptyList()

        return try {
            val array = JSONArray(response.body)
            val results = ArrayList<SearchResultItem>(array.length())
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                val name = item.optString("name")
                if (name.isBlank()) continue

                val id = item.optLong("id")
                val summary = item.optString("summary", "Video game entry for $name.")
                val rating = (item.optDouble("total_rating", 85.0) / 20.0).toFloat().coerceIn(1.0f, 5.0f)

                val coverImageId = item.optJSONObject("cover")?.optString("image_id", "").orEmpty()
                val coverUrl = coverImageId.takeIf { it.isNotBlank() }?.let {
                    "https://images.igdb.com/igdb/image/upload/t_cover_big/$it.jpg"
                }
                val backdropUrl = coverImageId.takeIf { it.isNotBlank() }?.let {
                    "https://images.igdb.com/igdb/image/upload/t_1080p/$it.jpg"
                }

                var releaseYear = "2022"
                val releaseTimestamp = item.optLong("first_release_date", 0L)
                if (releaseTimestamp > 0) {
                    val cal = Calendar.getInstance()
                    cal.timeInMillis = releaseTimestamp * 1000L
                    releaseYear = cal.get(Calendar.YEAR).toString()
                }

                val companiesArr = item.optJSONArray("involved_companies")
                val developer = if (companiesArr != null && companiesArr.length() > 0) {
                    companiesArr.getJSONObject(0)
                        .optJSONObject("company")
                        ?.optString("name", "Video Game")
                        ?: "Video Game"
                } else "Video Game"

                val genresArr = item.optJSONArray("genres")
                val genreStr = if (genresArr != null && genresArr.length() > 0) {
                    (0 until genresArr.length()).joinToString(", ") {
                        genresArr.getJSONObject(it).optString("name")
                    }
                } else "Action-Adventure"

                results.add(
                    SearchResultItem(
                        id = "igdb-game-$id",
                        title = name,
                        category = MediaType.GAME,
                        releaseYear = releaseYear,
                        creator = developer,
                        genres = genreStr,
                        synopsis = summary,
                        totalProgress = 40,
                        thumbnailUrl = coverUrl,
                        backdropUrl = backdropUrl,
                        defaultRating = rating
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun fetchCheapSharkGames(encodedQuery: String): List<SearchResultItem> {
        val urlStr = "https://www.cheapshark.com/api/1.0/games?title=$encodedQuery&limit=8"
        val jsonStr = MediaHttpClient.get(urlStr) ?: return emptyList()

        return try {
            val array = JSONArray(jsonStr)
            val results = ArrayList<SearchResultItem>(array.length())
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                val title = item.optString("external")
                if (title.isBlank()) continue

                val id = item.optString("gameID", UUID.randomUUID().toString())
                val thumb = item.optString("thumb", "")

                results.add(
                    SearchResultItem(
                        id = "cheapshark-$id",
                        title = title,
                        category = MediaType.GAME,
                        releaseYear = "2022",
                        creator = "PC Game",
                        genres = "Video Game",
                        synopsis = "Video game listing for $title.",
                        totalProgress = 40,
                        thumbnailUrl = thumb.ifBlank { null },
                        backdropUrl = thumb.ifBlank { null },
                        defaultRating = 4.5f
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    // ========================
    // BOOKS PROVIDERS
    // ========================

    suspend fun fetchGoogleBooks(encodedQuery: String): List<SearchResultItem> {
        val urlStr = "https://www.googleapis.com/books/v1/volumes?q=$encodedQuery&maxResults=8"
        val jsonStr = MediaHttpClient.get(urlStr) ?: return emptyList()

        return try {
            val items = JSONObject(jsonStr).optJSONArray("items") ?: return emptyList()
            val results = ArrayList<SearchResultItem>(items.length())
            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i)
                val volumeInfo = item.optJSONObject("volumeInfo") ?: continue
                val title = volumeInfo.optString("title")
                if (title.isBlank()) continue

                val authorsArr = volumeInfo.optJSONArray("authors")
                val authorStr = if (authorsArr != null && authorsArr.length() > 0) authorsArr.getString(0) else "Author"
                val publishedDate = volumeInfo.optString("publishedDate", "2022").take(4)
                val description = SearchRanking.stripHtml(volumeInfo.optString("description", "No description available."))
                val pageCount = volumeInfo.optInt("pageCount", 320)

                val imageLinks = volumeInfo.optJSONObject("imageLinks")
                var coverUrl = imageLinks?.optString("thumbnail") ?: imageLinks?.optString("smallThumbnail") ?: ""
                if (coverUrl == "null") coverUrl = ""
                coverUrl = coverUrl.replace("http://", "https://")

                results.add(
                    SearchResultItem(
                        id = "gbooks-${item.optString("id", UUID.randomUUID().toString())}",
                        title = title,
                        category = MediaType.BOOK,
                        releaseYear = publishedDate.ifBlank { "2022" },
                        creator = authorStr,
                        genres = "Literature, Fiction",
                        synopsis = description.take(250) + if (description.length > 250) "..." else "",
                        totalProgress = if (pageCount > 0) pageCount else 320,
                        thumbnailUrl = coverUrl.ifBlank { null },
                        backdropUrl = coverUrl.ifBlank { null },
                        defaultRating = 4.7f
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun fetchOpenLibraryBooks(encodedQuery: String): List<SearchResultItem> {
        val urlStr = "https://openlibrary.org/search.json?q=$encodedQuery&limit=6&sort=editions"
        val jsonStr = MediaHttpClient.get(urlStr) ?: return emptyList()

        return try {
            val docs = JSONObject(jsonStr).optJSONArray("docs") ?: return emptyList()
            val results = ArrayList<SearchResultItem>(docs.length())
            for (i in 0 until docs.length()) {
                val doc = docs.getJSONObject(i)
                val title = doc.optString("title")
                if (title.isBlank()) continue

                val key = doc.optString("key", UUID.randomUUID().toString()).replace("/", "-")
                val authors = doc.optJSONArray("author_name")
                val authorStr = if (authors != null && authors.length() > 0) authors.getString(0) else "Author"
                val year = doc.optInt("first_publish_year", 2021).toString()
                val coverI = doc.optInt("cover_i", 0)
                val pages = doc.optInt("number_of_pages_median", 350)
                val coverUrl = if (coverI > 0) "https://covers.openlibrary.org/b/id/$coverI-L.jpg" else null

                results.add(
                    SearchResultItem(
                        id = "openlib-$key",
                        title = title,
                        category = MediaType.BOOK,
                        releaseYear = year,
                        creator = authorStr,
                        genres = "Literature, Fiction",
                        synopsis = "Work by $authorStr, published in $year.",
                        totalProgress = if (pages > 0) pages else 350,
                        thumbnailUrl = coverUrl,
                        backdropUrl = coverUrl,
                        defaultRating = 4.5f
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Tertiary Books Provider: Hardcover GraphQL API (https://api.hardcover.app/v1/graphql).
     * Uses parameterized GraphQL variables and Bearer token from .env (HARDCOVER_API_KEY).
     */
    suspend fun fetchHardcoverBooks(rawQuery: String): List<SearchResultItem> {
        val apiKey = SecretsConfig.hardcoverApiKey ?: return emptyList()
        val trimmed = rawQuery.trim()
        if (trimmed.isBlank()) return emptyList()

        val authHeader = if (apiKey.startsWith("Bearer ", ignoreCase = true)) {
            apiKey
        } else {
            "Bearer $apiKey"
        }

        val graphqlPayload = JSONObject().apply {
            put(
                "query",
                """
                query SearchBooks(${'$'}searchTerm: String!) {
                  books(
                    where: { title: { _ilike: ${'$'}searchTerm } }
                    limit: 8
                    order_by: { users_count: desc }
                  ) {
                    id
                    title
                    description
                    pages
                    release_year
                    rating
                    image {
                      url
                    }
                    contributions {
                      author {
                        name
                      }
                    }
                  }
                }
                """.trimIndent()
            )
            put("variables", JSONObject().put("searchTerm", "%$trimmed%"))
        }

        val jsonStr = MediaHttpClient.postJson(
            url = "https://api.hardcover.app/v1/graphql",
            jsonBody = graphqlPayload.toString(),
            headers = mapOf("Authorization" to authHeader)
        ) ?: return emptyList()

        return try {
            val books = JSONObject(jsonStr)
                .optJSONObject("data")
                ?.optJSONArray("books")
                ?: return emptyList()

            val results = ArrayList<SearchResultItem>(books.length())
            for (i in 0 until books.length()) {
                val book = books.getJSONObject(i)
                val title = book.optString("title")
                if (title.isBlank()) continue

                val id = book.optString("id", UUID.randomUUID().toString())
                val description = SearchRanking.stripHtml(
                    book.optString("description", "").takeIf { it != "null" }.orEmpty()
                )
                val pages = book.optInt("pages", 320).let { if (it > 0) it else 320 }
                val releaseYearRaw = book.optInt("release_year", 0)
                val releaseYear = if (releaseYearRaw in 1400..2100) releaseYearRaw.toString() else "2022"
                val rating = book.optDouble("rating", 4.5).takeIf { !it.isNaN() && it > 0.0 } ?: 4.5

                val coverUrl = book.optJSONObject("image")
                    ?.optString("url", "")
                    ?.takeIf { it.isNotBlank() && it != "null" }
                    ?.replace("http://", "https://")

                val contributions = book.optJSONArray("contributions")
                val authorName = if (contributions != null && contributions.length() > 0) {
                    contributions.getJSONObject(0)
                        .optJSONObject("author")
                        ?.optString("name", "")
                        ?.takeIf { it.isNotBlank() && it != "null" }
                        ?: "Author"
                } else "Author"

                results.add(
                    SearchResultItem(
                        id = "hardcover-$id",
                        title = title,
                        category = MediaType.BOOK,
                        releaseYear = releaseYear,
                        creator = authorName,
                        genres = "Literature, Fiction",
                        synopsis = if (description.isNotBlank()) {
                            description.take(250) + if (description.length > 250) "..." else ""
                        } else {
                            "Book by $authorName ($releaseYear)."
                        },
                        totalProgress = pages,
                        thumbnailUrl = coverUrl,
                        backdropUrl = coverUrl,
                        defaultRating = rating.toFloat().coerceIn(1.0f, 5.0f)
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    // ========================
    // COMICS PROVIDERS (NO iTunes)
    // ========================

    suspend fun fetchComicVineComics(encodedQuery: String): List<SearchResultItem> {
        val apiKey = SecretsConfig.comicVineApiKey ?: return emptyList()
        val urlStr =
            "https://comicvine.gamespot.com/api/search/?api_key=$apiKey&format=json&query=$encodedQuery&resources=volume,issue&limit=10"
        val jsonStr = MediaHttpClient.get(urlStr) ?: return emptyList()

        return try {
            val items = JSONObject(jsonStr).optJSONArray("results") ?: return emptyList()
            val results = ArrayList<SearchResultItem>(items.length())
            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i)
                val name = item.optString("name")
                if (name.isBlank() || name == "null") continue

                val id = item.optString("id", UUID.randomUUID().toString())
                val deck = SearchRanking.stripHtml(item.optString("deck", "Comic series."))
                val startYear = item.optString("start_year", "2020")
                val issueCount = item.optInt("count_of_issues", 6)
                val publisherName = item.optJSONObject("publisher")?.optString("name", "Comic Publisher") ?: "Comic Publisher"

                val imageObj = item.optJSONObject("image")
                var coverUrl = imageObj?.optString("medium_url")
                    ?: imageObj?.optString("small_url")
                    ?: imageObj?.optString("original_url")
                    ?: ""
                if (coverUrl == "null") coverUrl = ""
                coverUrl = coverUrl.replace("http://", "https://")

                results.add(
                    SearchResultItem(
                        id = "comicvine-$id",
                        title = name,
                        category = MediaType.COMIC,
                        releaseYear = if (startYear.isNotBlank() && startYear != "null") startYear else "2020",
                        creator = publisherName,
                        genres = "Comic Book, Graphic Novel",
                        synopsis = deck.ifBlank { "ComicVine series entry." },
                        totalProgress = if (issueCount > 0) issueCount else 6,
                        thumbnailUrl = coverUrl.ifBlank { null },
                        backdropUrl = coverUrl.ifBlank { null },
                        defaultRating = 4.8f
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun fetchGoogleBooksComics(encodedQuery: String): List<SearchResultItem> = supervisorScope {
        val queryVariants = listOf(
            "$encodedQuery+subject:comics",
            "$encodedQuery+graphic+novel"
        )
        val rawResponses = queryVariants.map { qp ->
            async(Dispatchers.IO) {
                MediaHttpClient.get("https://www.googleapis.com/books/v1/volumes?q=$qp&maxResults=8")
            }
        }.awaitAll()

        val seenIds = mutableSetOf<String>()
        val results = mutableListOf<SearchResultItem>()

        for (jsonStr in rawResponses) {
            if (jsonStr == null) continue
            try {
                val items = JSONObject(jsonStr).optJSONArray("items") ?: continue
                for (i in 0 until items.length()) {
                    val item = items.getJSONObject(i)
                    val idStr = item.optString("id", UUID.randomUUID().toString())
                    if (!seenIds.add(idStr)) continue

                    val volumeInfo = item.optJSONObject("volumeInfo") ?: continue
                    val title = volumeInfo.optString("title")
                    if (title.isBlank()) continue

                    val authorsArr = volumeInfo.optJSONArray("authors")
                    val authorStr = if (authorsArr != null && authorsArr.length() > 0) authorsArr.getString(0) else "Comic Creator"
                    val publishedDate = volumeInfo.optString("publishedDate", "2020").take(4)
                    val description = SearchRanking.stripHtml(volumeInfo.optString("description", "Comic book / graphic novel."))
                    val pageCount = volumeInfo.optInt("pageCount", 6)

                    val imageLinks = volumeInfo.optJSONObject("imageLinks")
                    var coverUrl = imageLinks?.optString("thumbnail") ?: imageLinks?.optString("smallThumbnail") ?: ""
                    if (coverUrl == "null") coverUrl = ""
                    coverUrl = coverUrl.replace("http://", "https://").replace("&edge=curl", "")

                    results.add(
                        SearchResultItem(
                            id = "gbooks-comic-$idStr",
                            title = title,
                            category = MediaType.COMIC,
                            releaseYear = publishedDate.ifBlank { "2020" },
                            creator = authorStr,
                            genres = "Comic Book, Graphic Novel",
                            synopsis = description.take(250) + if (description.length > 250) "..." else "",
                            totalProgress = if (pageCount in 1..1000) pageCount else 6,
                            thumbnailUrl = coverUrl.ifBlank { null },
                            backdropUrl = coverUrl.ifBlank { null },
                            defaultRating = 4.8f
                        )
                    )
                }
            } catch (_: Exception) {
                // Ignore malformed variant response
            }
        }
        results
    }

    suspend fun fetchOpenLibraryComics(encodedQuery: String): List<SearchResultItem> {
        val urlStr = "https://openlibrary.org/search.json?q=$encodedQuery&limit=12&sort=editions"
        val jsonStr = MediaHttpClient.get(urlStr) ?: return emptyList()

        return try {
            val docs = JSONObject(jsonStr).optJSONArray("docs") ?: return emptyList()
            val results = ArrayList<SearchResultItem>(docs.length())
            for (i in 0 until docs.length()) {
                val doc = docs.getJSONObject(i)
                val title = doc.optString("title")
                if (title.isBlank()) continue

                val keyStr = doc.optString("key", UUID.randomUUID().toString()).replace("/", "_")
                val authors = doc.optJSONArray("author_name")
                val authorStr = if (authors != null && authors.length() > 0) authors.getString(0) else "Comic Creator"
                val firstYear = doc.optInt("first_publish_year", 2020)
                val coverId = doc.optInt("cover_i", -1)
                val coverUrl = if (coverId > 0) "https://covers.openlibrary.org/b/id/$coverId-M.jpg" else null

                results.add(
                    SearchResultItem(
                        id = "openlib-comic-$keyStr",
                        title = title,
                        category = MediaType.COMIC,
                        releaseYear = "$firstYear",
                        creator = authorStr,
                        genres = "Comic Book, Graphic Novel",
                        synopsis = "Comic/Graphic Novel publication: $title.",
                        totalProgress = 6,
                        thumbnailUrl = coverUrl,
                        backdropUrl = coverUrl,
                        defaultRating = 4.7f
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }
}
