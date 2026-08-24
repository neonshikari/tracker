package com.example.network

import com.example.data.MediaType
import com.example.data.SearchResultItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID

class MediaSearchEngine {

    // Primary TMDb API keys for high-reliability Movie & TV search
    private val tmdbApiKeys = listOf(
        "15d2dde12714272b31f0a402262e0717",
        "f8e5a35071192e4132049b165213b3c3",
        "38a7330554157d620cd212354c46f499",
        "c2007886a01ddf4e7c08796850d5360f",
        "2251ee2b4506eb365fb93060bf3d8396"
    )

    // Primary OMDb API keys for Movie & Cinema search
    private val omdbApiKeys = listOf(
        "trilogy",
        "b78e24e1",
        "5e68340d",
        "2d34e6d7"
    )

    // Primary ComicVine API keys for Comic search
    private val comicVineApiKeys = listOf(
        "43321bd8db1a3bd665ad5646f902dc3a73c0ae06"
    )

    // RAWG API keys for Video Games
    private val rawgApiKeys = listOf(
        "c53a71e5963a4311806507d0577039da",
        "a220268579d44a2c892b1a13e2f5ff51",
        "3a0937a502694380a9db5c5dd7817db7"
    )

    // Rich curated catalog for instant search matches
    private val catalog: List<SearchResultItem> = listOf(
        // MOVIES
        SearchResultItem(
            id = "mov-dune2",
            title = "Dune: Part Two",
            category = MediaType.MOVIE,
            releaseYear = "2024",
            creator = "Denis Villeneuve",
            genres = "Sci-Fi, Adventure, Drama",
            synopsis = "Paul Atreides unites with Chani and the Fremen while seeking revenge against the conspirators who destroyed his family.",
            totalProgress = 166,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/1pdfLPoA6S3Mft1M9KIm332f1y7.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/xOMo8A8M2P3P0L9B1uG3l33.jpg",
            defaultRating = 4.8f
        ),
        SearchResultItem(
            id = "mov-inception",
            title = "Inception",
            category = MediaType.MOVIE,
            releaseYear = "2010",
            creator = "Christopher Nolan",
            genres = "Sci-Fi, Action, Heist",
            synopsis = "A thief who steals corporate secrets through dream-sharing technology is given the inverse task of planting an idea into the mind of a C.E.O.",
            totalProgress = 148,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/oYuLE1311oA8L329381.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/s3T131923.jpg",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "mov-interstellar",
            title = "Interstellar",
            category = MediaType.MOVIE,
            releaseYear = "2014",
            creator = "Christopher Nolan",
            genres = "Sci-Fi, Drama, Mystery",
            synopsis = "When Earth becomes uninhabitable, Joseph Cooper leads an interstellar space mission through a wormhole to find a new home for humanity.",
            totalProgress = 169,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/x2LSRK2Cm7M3uzm2i123.jpg",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "mov-batman",
            title = "The Dark Knight",
            category = MediaType.MOVIE,
            releaseYear = "2008",
            creator = "Christopher Nolan",
            genres = "Action, Crime, Drama",
            synopsis = "When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest psychological tests.",
            totalProgress = 152,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/qJ2tW6WMUDA9M1A139.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/nMK283912.jpg",
            defaultRating = 5.0f
        ),

        // TV SHOWS
        SearchResultItem(
            id = "tv-arcane",
            title = "Arcane",
            category = MediaType.TV_SHOW,
            releaseYear = "2021",
            creator = "Fortiche / Riot Games",
            genres = "Animation, Action, Sci-Fi",
            synopsis = "Set in utopian Piltover and underground Zaun, the story follows the origins of Vi and Jinx.",
            totalProgress = 18,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/fqld228419.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/3819238.jpg",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "tv-breakingbad",
            title = "Breaking Bad",
            category = MediaType.TV_SHOW,
            releaseYear = "2008",
            creator = "Vince Gilligan",
            genres = "Crime, Drama, Thriller",
            synopsis = "A chemistry teacher diagnosed with inoperable lung cancer turns to manufacturing and selling methamphetamine with a former student.",
            totalProgress = 62,
            thumbnailUrl = "https://image.tmdb.org/t/p/w500/ztkUQ810.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/ztkUQ810.jpg",
            defaultRating = 5.0f
        ),

        // GAMES
        SearchResultItem(
            id = "game-eldenring",
            title = "Elden Ring",
            category = MediaType.GAME,
            releaseYear = "2022",
            creator = "FromSoftware",
            genres = "Action RPG, Fantasy",
            synopsis = "Brandish the power of the Elden Ring and become an Elden Lord in the Lands Between.",
            totalProgress = 40,
            thumbnailUrl = "https://cdn.cloudflare.steamstatic.com/steam/apps/1245620/header.jpg",
            backdropUrl = "https://cdn.cloudflare.steamstatic.com/steam/apps/1245620/header.jpg",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "game-cyberpunk",
            title = "Cyberpunk 2077",
            category = MediaType.GAME,
            releaseYear = "2020",
            creator = "CD PROJEKT RED",
            genres = "RPG, Open World, Sci-Fi",
            synopsis = "Cyberpunk 2077 is an open-world, action-adventure story set in Night City.",
            totalProgress = 50,
            thumbnailUrl = "https://cdn.cloudflare.steamstatic.com/steam/apps/1091500/header.jpg",
            backdropUrl = "https://cdn.cloudflare.steamstatic.com/steam/apps/1091500/header.jpg",
            defaultRating = 4.8f
        ),

        // BOOKS
        SearchResultItem(
            id = "book-hailmary",
            title = "Project Hail Mary",
            category = MediaType.BOOK,
            releaseYear = "2021",
            creator = "Andy Weir",
            genres = "Sci-Fi, Hard Sci-Fi",
            synopsis = "Ryland Grace is the sole survivor on a desperate, last-chance mission to save humanity from extinction.",
            totalProgress = 496,
            thumbnailUrl = "https://covers.openlibrary.org/b/isbn/9780593135204-L.jpg",
            backdropUrl = "https://covers.openlibrary.org/b/isbn/9780593135204-L.jpg",
            defaultRating = 4.8f
        ),
        SearchResultItem(
            id = "book-dune",
            title = "Dune",
            category = MediaType.BOOK,
            releaseYear = "1965",
            creator = "Frank Herbert",
            genres = "Sci-Fi, Masterpiece",
            synopsis = "Set on the desert planet Arrakis, Dune is the story of the boy Paul Atreides, heir to a noble family tasking with ruling an inhospitable world.",
            totalProgress = 688,
            thumbnailUrl = "https://covers.openlibrary.org/b/isbn/9780441172719-L.jpg",
            backdropUrl = "https://covers.openlibrary.org/b/isbn/9780441172719-L.jpg",
            defaultRating = 4.9f
        ),

        // COMICS
        SearchResultItem(
            id = "comic-watchmen",
            title = "Watchmen",
            category = MediaType.COMIC,
            releaseYear = "1986",
            creator = "Alan Moore, Dave Gibbons",
            genres = "Graphic Novel, Superhero, Mystery",
            synopsis = "In an alternate 1985 America, costumed superheroes are part of the fabric of everyday society.",
            totalProgress = 12,
            thumbnailUrl = "https://covers.openlibrary.org/b/isbn/9781401238964-L.jpg",
            backdropUrl = "https://covers.openlibrary.org/b/isbn/9781401238964-L.jpg",
            defaultRating = 5.0f
        ),

        // MANGA
        SearchResultItem(
            id = "manga-berserk",
            title = "Berserk",
            category = MediaType.MANGA,
            releaseYear = "1989",
            creator = "Kentaro Miura",
            genres = "Dark Fantasy, Action",
            synopsis = "Guts, a lone mercenary known as the Black Swordsman, seeks revenge against Griffith.",
            totalProgress = 373,
            thumbnailUrl = null,
            backdropUrl = null,
            defaultRating = 5.0f
        ),

        // ANIME
        SearchResultItem(
            id = "ani-fmab",
            title = "Fullmetal Alchemist: Brotherhood",
            category = MediaType.ANIME,
            releaseYear = "2009",
            creator = "Bones / Hiromu Arakawa",
            genres = "Action, Adventure, Fantasy",
            synopsis = "Two brothers search for a Philosopher's Stone after a failed alchemy attempt.",
            totalProgress = 64,
            thumbnailUrl = null,
            backdropUrl = null,
            defaultRating = 5.0f
        ),

        // MUSIC ALBUMS
        SearchResultItem(
            id = "album-darkside",
            title = "The Dark Side of the Moon",
            category = MediaType.MUSIC,
            releaseYear = "1973",
            creator = "Pink Floyd",
            genres = "Progressive Rock, Psychedelic Rock",
            synopsis = "The eighth studio album by the English rock band Pink Floyd, exploring themes of conflict, greed, time, and mental illness.",
            totalProgress = 10,
            thumbnailUrl = "https://coverartarchive.org/release-group/a5f22f7f-0545-4235-8664-969d2d0f074a/front-500",
            backdropUrl = "https://coverartarchive.org/release-group/a5f22f7f-0545-4235-8664-969d2d0f074a/front-500",
            defaultRating = 5.0f
        ),
        SearchResultItem(
            id = "album-abbeyroad",
            title = "Abbey Road",
            category = MediaType.MUSIC,
            releaseYear = "1969",
            creator = "The Beatles",
            genres = "Rock, Pop Rock",
            synopsis = "The eleventh studio album by the English rock band the Beatles, featuring legendary tracks like Come Together and Here Comes the Sun.",
            totalProgress = 17,
            thumbnailUrl = "https://coverartarchive.org/release-group/5fb5eb5e-56e6-3195-a2fe-fe813eb9ee8e/front-500",
            backdropUrl = "https://coverartarchive.org/release-group/5fb5eb5e-56e6-3195-a2fe-fe813eb9ee8e/front-500",
            defaultRating = 5.0f
        ),
        SearchResultItem(
            id = "album-thriller",
            title = "Thriller",
            category = MediaType.MUSIC,
            releaseYear = "1982",
            creator = "Michael Jackson",
            genres = "Pop, Post-Disco, Funk, Rock",
            synopsis = "The sixth studio album by Michael Jackson, becoming the best-selling album of all time worldwide.",
            totalProgress = 9,
            thumbnailUrl = "https://coverartarchive.org/release-group/f3f382dc-3904-3758-b6ff-aa7d4b4a11f2/front-500",
            backdropUrl = "https://coverartarchive.org/release-group/f3f382dc-3904-3758-b6ff-aa7d4b4a11f2/front-500",
            defaultRating = 5.0f
        ),
        SearchResultItem(
            id = "album-ram",
            title = "Random Access Memories",
            category = MediaType.MUSIC,
            releaseYear = "2013",
            creator = "Daft Punk",
            genres = "Electronic, Disco, Funk",
            synopsis = "The fourth and final studio album by the French electronic music duo Daft Punk, featuring Get Lucky.",
            totalProgress = 13,
            thumbnailUrl = "https://coverartarchive.org/release-group/8c7e0c45-ca68-45b0-8c29-450f3b499120/front-500",
            backdropUrl = "https://coverartarchive.org/release-group/8c7e0c45-ca68-45b0-8c29-450f3b499120/front-500",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "album-1989",
            title = "1989 (Taylor's Version)",
            category = MediaType.MUSIC,
            releaseYear = "2023",
            creator = "Taylor Swift",
            genres = "Synth-Pop, Pop",
            synopsis = "The fourth re-recorded album by Taylor Swift, celebrating her definitive transition to pure pop.",
            totalProgress = 21,
            thumbnailUrl = "https://coverartarchive.org/release-group/79dc6e88-6617-48f1-bd1b-df0e3fdf3998/front-500",
            backdropUrl = "https://coverartarchive.org/release-group/79dc6e88-6617-48f1-bd1b-df0e3fdf3998/front-500",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "album-21",
            title = "21",
            category = MediaType.MUSIC,
            releaseYear = "2011",
            creator = "Adele",
            genres = "Soul, Pop, R&B",
            synopsis = "The second studio album by English singer-songwriter Adele, featuring Rolling in the Deep and Someone Like You.",
            totalProgress = 11,
            thumbnailUrl = "https://coverartarchive.org/release-group/f27118bf-bf94-3b60-aa2a-6058d4a3b7d1/front-500",
            backdropUrl = "https://coverartarchive.org/release-group/f27118bf-bf94-3b60-aa2a-6058d4a3b7d1/front-500",
            defaultRating = 4.9f
        )
    )

    suspend fun search(query: String, filterCategory: MediaType? = null): List<SearchResultItem> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()

        if (trimmed.isEmpty()) {
            return@withContext emptyList()
        }

        val apiResults = mutableListOf<SearchResultItem>()
        val encoded = try { URLEncoder.encode(trimmed, "UTF-8") } catch (e: Exception) { trimmed }

        // Route API queries based on requested category to ensure high precision
        when (filterCategory) {
            MediaType.MOVIE -> {
                fetchTmdbMovies(encoded, apiResults)
                fetchOmdbMovies(encoded, apiResults)
                fetchItunesMedia(encoded, MediaType.MOVIE, apiResults)
                if (apiResults.isEmpty()) {
                    fetchWikipedia(encoded, MediaType.MOVIE, apiResults)
                }
            }
            MediaType.TV_SHOW -> {
                fetchTmdbTvShows(encoded, apiResults)
                fetchTVMazeShows(encoded, apiResults)
                fetchItunesMedia(encoded, MediaType.TV_SHOW, apiResults)
            }
            MediaType.GAME -> {
                fetchSteamGames(encoded, apiResults)
                fetchRawgGames(encoded, apiResults)
                fetchCheapSharkGames(encoded, apiResults)
                fetchItunesMedia(encoded, MediaType.GAME, apiResults)
                if (apiResults.isEmpty()) {
                    fetchWikipedia(encoded, MediaType.GAME, apiResults)
                }
            }
            MediaType.BOOK -> {
                fetchGoogleBooks(encoded, isComicSearch = false, targetCategory = MediaType.BOOK, results = apiResults)
                fetchOpenLibraryBooks(encoded, apiResults)
            }
            MediaType.COMIC -> {
                fetchComicVineComics(encoded, apiResults)
                fetchGoogleBooksComics(encoded, apiResults)
                fetchOpenLibraryComics(encoded, apiResults)
                fetchItunesComics(encoded, apiResults)
            }
            MediaType.MANGA -> {
                fetchAniList(trimmed, "MANGA", apiResults)
                fetchKitsuManga(encoded, apiResults)
                fetchJikanManga(encoded, apiResults)
            }
            MediaType.ANIME -> {
                fetchAniList(trimmed, "ANIME", apiResults)
                fetchKitsuAnime(encoded, apiResults)
                fetchJikanAnime(encoded, apiResults)
            }
            MediaType.MUSIC -> {
                fetchMusicBrainzAlbums(encoded, trimmed, apiResults)
                fetchItunesAlbums(encoded, trimmed, apiResults)
                fetchDeezerAlbums(encoded, apiResults)
            }
            null -> {
                // Multi-category search
                fetchTmdbMovies(encoded, apiResults)
                fetchOmdbMovies(encoded, apiResults)
                fetchTmdbTvShows(encoded, apiResults)
                fetchComicVineComics(encoded, apiResults)
                fetchSteamGames(encoded, apiResults)
                fetchRawgGames(encoded, apiResults)
                fetchAniList(trimmed, "ANIME", apiResults)
                fetchAniList(trimmed, "MANGA", apiResults)
                fetchGoogleBooks(encoded, isComicSearch = false, targetCategory = MediaType.BOOK, results = apiResults)
                fetchMusicBrainzAlbums(encoded, trimmed, apiResults)
                fetchItunesAlbums(encoded, trimmed, apiResults)
            }
        }

        // Search local curated catalog matches
        val catalogMatches = catalog.filter { item ->
            val matchesCategory = filterCategory == null || item.category == filterCategory
            val matchesQuery = item.title.lowercase().contains(trimmed.lowercase()) ||
                    (item.creator?.lowercase()?.contains(trimmed.lowercase()) == true) ||
                    (item.genres?.lowercase()?.contains(trimmed.lowercase()) == true)
            matchesCategory && matchesQuery
        }

        // Filter API results strictly by requested category if provided
        val filteredApi = if (filterCategory != null) {
            apiResults.filter { it.category == filterCategory }
        } else {
            apiResults
        }

        val combined = (filteredApi + catalogMatches).distinctBy { "${it.category}-${it.title.lowercase().trim()}" }

        // Sort results by relevancy and popularity across all media types
        val sortedResults = combined.sortedByDescending { item ->
            calculateRelevancyAndPopularityScore(item, trimmed)
        }

        return@withContext sortedResults
    }

    /**
     * Calculates a ranking score based on title match relevancy, creator/artist match, rating, and release date.
     */
    private fun calculateRelevancyAndPopularityScore(item: SearchResultItem, query: String): Double {
        val q = query.lowercase().trim()
        val titleLower = item.title.lowercase().trim()
        var score = 0.0

        // 1. Exact Title Match
        if (titleLower == q) {
            score += 2000.0
        }
        // 2. Title Starts With Query
        else if (titleLower.startsWith(q)) {
            score += 1000.0
        }
        // 3. Title Contains Full Query
        else if (titleLower.contains(q)) {
            score += 500.0
        }

        // 4. Word Level Matches
        val qWords = q.split("\\s+".toRegex()).filter { it.isNotBlank() }
        var wordsMatched = 0
        for (word in qWords) {
            if (word.length >= 2 && titleLower.contains(word)) {
                wordsMatched++
                score += 80.0
            }
        }
        if (qWords.isNotEmpty() && wordsMatched == qWords.size) {
            score += 250.0 // All query words found in title
        }

        // 5. Creator / Artist / Author / Publisher Match
        val creatorLower = item.creator?.lowercase()?.trim() ?: ""
        if (creatorLower == q) {
            score += 2000.0 // Exact artist match (e.g. user entered artist name -> boost artist's albums!)
        } else if (creatorLower.startsWith(q)) {
            score += 1000.0
        } else if (creatorLower.contains(q)) {
            score += 600.0
        } else {
            var creatorWordsMatched = 0
            for (word in qWords) {
                if (word.length >= 2 && creatorLower.contains(word)) {
                    creatorWordsMatched++
                    score += 60.0
                }
            }
            if (qWords.isNotEmpty() && creatorWordsMatched == qWords.size) {
                score += 300.0 // All query words found in creator/artist name
            }
        }

        // 6. Genre Match
        val genreLower = item.genres?.lowercase()?.trim() ?: ""
        if (genreLower.contains(q)) {
            score += 150.0
        }

        // 7. Synopsis Match
        val synopsisLower = item.synopsis?.lowercase()?.trim() ?: ""
        if (synopsisLower.contains(q)) {
            score += 40.0
        }

        // 8. Popularity & Rating Weight
        score += (item.defaultRating ?: 4.0f) * 20.0

        // 9. Recency Boost
        val year = item.releaseYear?.toIntOrNull() ?: 2000
        if (year in 1900..2028) {
            score += (year - 1900) * 0.1
        }

        // 10. Poster / Artwork Quality Boost
        if (!item.thumbnailUrl.isNullOrBlank()) {
            score += 50.0
        }

        return score
    }

    // Steam Store Games API Integration
    private fun fetchSteamGames(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://store.steampowered.com/api/storesearch/?term=$encodedQuery&l=english&cc=US"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val items = root.optJSONArray("items") ?: return

        for (i in 0 until minOf(items.length(), 8)) {
            val item = items.getJSONObject(i)
            val name = item.optString("name")
            if (name.isBlank()) continue

            val id = item.optLong("id")
            val metascore = item.optInt("metascore", 85)
            val headerImage = "https://cdn.cloudflare.steamstatic.com/steam/apps/$id/header.jpg"

            results.add(
                SearchResultItem(
                    id = "steam-game-$id",
                    title = name,
                    category = MediaType.GAME,
                    releaseYear = "2022",
                    creator = "Steam PC",
                    genres = "Video Game, Action",
                    synopsis = "PC Video game available on Steam Store.",
                    totalProgress = 40,
                    thumbnailUrl = headerImage,
                    backdropUrl = headerImage,
                    defaultRating = (metascore / 20.0).toFloat().coerceIn(1.0f, 5.0f)
                )
            )
        }
    }

    // RAWG Video Games API Integration
    private fun fetchRawgGames(encodedQuery: String, results: MutableList<SearchResultItem>) {
        for (key in rawgApiKeys) {
            val urlStr = "https://api.rawg.io/api/games?search=$encodedQuery&key=$key&page_size=8"
            val jsonStr = httpGet(urlStr) ?: continue
            val root = JSONObject(jsonStr)
            val items = root.optJSONArray("results") ?: continue

            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i)
                val name = item.optString("name")
                if (name.isBlank()) continue

                val id = item.optLong("id")
                val rating = item.optDouble("rating", 4.2)
                val released = item.optString("released", "2022").take(4)
                val bgImage = item.optString("background_image", "")

                val genresArr = item.optJSONArray("genres")
                val genreStr = if (genresArr != null && genresArr.length() > 0) {
                    (0 until genresArr.length()).joinToString(", ") { genresArr.getJSONObject(it).optString("name") }
                } else "Video Game"

                results.add(
                    SearchResultItem(
                        id = "rawg-game-$id",
                        title = name,
                        category = MediaType.GAME,
                        releaseYear = if (released.isNotBlank()) released else "2022",
                        creator = "Video Game",
                        genres = genreStr,
                        synopsis = "Video game entry for $name.",
                        totalProgress = 40,
                        thumbnailUrl = bgImage.ifBlank { null },
                        backdropUrl = bgImage.ifBlank { null },
                        defaultRating = rating.toFloat().coerceIn(1.0f, 5.0f)
                    )
                )
            }
            if (items.length() > 0) break
        }
    }

    // CheapShark Video Games API
    private fun fetchCheapSharkGames(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://www.cheapshark.com/api/1.0/games?title=$encodedQuery&limit=8"
        val jsonStr = httpGet(urlStr) ?: return
        val array = JSONArray(jsonStr)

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
    }

    // AniList GraphQL API for Anime & Manga
    private fun fetchAniList(rawQuery: String, type: String, results: MutableList<SearchResultItem>) {
        val graphql = JSONObject()
        graphql.put("query", """
            query (${'$'}search: String, ${'$'}type: MediaType) {
              Page(perPage: 8) {
                media(search: ${'$'}search, type: ${'$'}type) {
                  id
                  title {
                    romaji
                    english
                    native
                  }
                  coverImage {
                    extraLarge
                    large
                    medium
                  }
                  bannerImage
                  startDate {
                    year
                  }
                  episodes
                  chapters
                  averageScore
                  description
                  genres
                  studios(isMain: true) {
                    nodes {
                      name
                    }
                  }
                  staff(perPage: 1) {
                    nodes {
                      name { full }
                    }
                  }
                }
              }
            }
        """.trimIndent())

        val variables = JSONObject()
        variables.put("search", rawQuery)
        variables.put("type", type)
        graphql.put("variables", variables)

        val jsonStr = httpPost("https://graphql.anilist.co", graphql.toString()) ?: return
        val root = JSONObject(jsonStr)
        val data = root.optJSONObject("data") ?: return
        val page = data.optJSONObject("Page") ?: return
        val mediaArray = page.optJSONArray("media") ?: return

        val targetCategory = if (type == "ANIME") MediaType.ANIME else MediaType.MANGA

        for (i in 0 until mediaArray.length()) {
            val item = mediaArray.getJSONObject(i)
            val titleObj = item.optJSONObject("title")
            val title = titleObj?.optString("english", titleObj.optString("romaji", titleObj.optString("native", ""))) ?: ""
            if (title.isBlank()) continue

            val id = item.optLong("id")
            val desc = item.optString("description", "").replace(Regex("<[^>]*>"), "")
            val score = item.optDouble("averageScore", 80.0) / 20.0
            val startDateObj = item.optJSONObject("startDate")
            val year = startDateObj?.optInt("year", 2022)?.toString() ?: "2022"

            val episodes = item.optInt("episodes", 24)
            val chapters = item.optInt("chapters", 100)

            val coverObj = item.optJSONObject("coverImage")
            var coverUrl = coverObj?.optString("extraLarge")
                ?: coverObj?.optString("large")
                ?: coverObj?.optString("medium")
                ?: ""
            if (coverUrl == "null") coverUrl = ""

            val bannerUrl = item.optString("bannerImage", "")

            val studioArr = item.optJSONObject("studios")?.optJSONArray("nodes")
            val studioName = if (studioArr != null && studioArr.length() > 0) studioArr.getJSONObject(0).optString("name") else null
            val staffArr = item.optJSONObject("staff")?.optJSONArray("nodes")
            val staffName = if (staffArr != null && staffArr.length() > 0) staffArr.getJSONObject(0).optJSONObject("name")?.optString("full") else null
            val creatorName = studioName ?: staffName ?: if (type == "ANIME") "Anime Studio" else "Manga Author"

            val genresArr = item.optJSONArray("genres")
            val genreStr = if (genresArr != null && genresArr.length() > 0) {
                (0 until genresArr.length()).joinToString(", ") { genresArr.getString(it) }
            } else if (type == "ANIME") "Anime" else "Manga"

            results.add(
                SearchResultItem(
                    id = "anilist-${type.lowercase()}-$id",
                    title = title,
                    category = targetCategory,
                    releaseYear = if (year != "0" && year.isNotBlank()) year else "2022",
                    creator = creatorName,
                    genres = genreStr,
                    synopsis = if (desc.isNotBlank()) desc.take(250) + "..." else "AniList $type entry.",
                    totalProgress = if (type == "ANIME") (if (episodes > 0) episodes else 24) else (if (chapters > 0) chapters else 100),
                    thumbnailUrl = coverUrl.ifBlank { null },
                    backdropUrl = if (bannerUrl.isNotBlank() && bannerUrl != "null") bannerUrl else coverUrl.ifBlank { null },
                    defaultRating = score.toFloat().coerceIn(1.0f, 5.0f)
                )
            )
        }
    }

    // OMDb API Integration for Movies and Cinema
    private fun fetchOmdbMovies(encodedQuery: String, results: MutableList<SearchResultItem>) {
        for (key in omdbApiKeys) {
            val urlStr = "https://www.omdbapi.com/?s=$encodedQuery&type=movie&apikey=$key"
            val jsonStr = httpGet(urlStr) ?: continue
            val root = JSONObject(jsonStr)
            if (root.optString("Response", "False").equals("False", ignoreCase = true)) continue

            val searchArray = root.optJSONArray("Search") ?: continue
            for (i in 0 until searchArray.length()) {
                val movie = searchArray.getJSONObject(i)
                val title = movie.optString("Title")
                if (title.isBlank()) continue

                val imdbID = movie.optString("imdbID", UUID.randomUUID().toString())
                val year = movie.optString("Year", "2022").take(4)
                var poster = movie.optString("Poster", "")
                if (poster == "N/A" || poster == "null") poster = ""

                results.add(
                    SearchResultItem(
                        id = "omdb-$imdbID",
                        title = title,
                        category = MediaType.MOVIE,
                        releaseYear = if (year.isNotBlank()) year else "2022",
                        creator = "IMDb Feature",
                        genres = "Movie, Cinema",
                        synopsis = "Feature film '$title' ($year).",
                        totalProgress = 120,
                        thumbnailUrl = poster.ifBlank { null },
                        backdropUrl = poster.ifBlank { null },
                        defaultRating = 4.7f
                    )
                )
            }
            if (searchArray.length() > 0) break
        }
    }

    // TMDb Movies API Integration
    private fun fetchTmdbMovies(encodedQuery: String, results: MutableList<SearchResultItem>) {
        for (key in tmdbApiKeys) {
            val urlStr = "https://api.themoviedb.org/3/search/movie?api_key=$key&query=$encodedQuery&include_adult=false&language=en-US"
            val jsonStr = httpGet(urlStr) ?: continue
            val root = JSONObject(jsonStr)
            val items = root.optJSONArray("results") ?: continue

            for (i in 0 until minOf(items.length(), 10)) {
                val item = items.getJSONObject(i)
                val title = item.optString("title", item.optString("original_title", ""))
                if (title.isBlank()) continue

                val id = item.optLong("id")
                val releaseDate = item.optString("release_date", "2023").take(4)
                val overview = item.optString("overview", "Movie entry.")
                val voteAvg = item.optDouble("vote_average", 7.5)
                val posterPath = item.optString("poster_path", "")
                val backdropPath = item.optString("backdrop_path", "")

                val posterUrl = if (posterPath.isNotBlank() && posterPath != "null") {
                    "https://image.tmdb.org/t/p/w500$posterPath"
                } else null

                val backdropUrl = if (backdropPath.isNotBlank() && backdropPath != "null") {
                    "https://image.tmdb.org/t/p/w780$backdropPath"
                } else posterUrl

                results.add(
                    SearchResultItem(
                        id = "tmdb-mov-$id",
                        title = title,
                        category = MediaType.MOVIE,
                        releaseYear = if (releaseDate.isNotBlank()) releaseDate else "2023",
                        creator = "TMDb Feature",
                        genres = "Movie, Cinema",
                        synopsis = if (overview.isNotBlank()) overview else "TMDb Movie Result",
                        totalProgress = 120,
                        thumbnailUrl = posterUrl,
                        backdropUrl = backdropUrl,
                        defaultRating = (voteAvg / 2.0).toFloat().coerceIn(1.0f, 5.0f)
                    )
                )
            }
            if (items.length() > 0) break
        }
    }

    // TMDb TV Shows API Integration
    private fun fetchTmdbTvShows(encodedQuery: String, results: MutableList<SearchResultItem>) {
        for (key in tmdbApiKeys) {
            val urlStr = "https://api.themoviedb.org/3/search/tv?api_key=$key&query=$encodedQuery&include_adult=false&language=en-US"
            val jsonStr = httpGet(urlStr) ?: continue
            val root = JSONObject(jsonStr)
            val items = root.optJSONArray("results") ?: continue

            for (i in 0 until minOf(items.length(), 10)) {
                val item = items.getJSONObject(i)
                val name = item.optString("name", item.optString("original_name", ""))
                if (name.isBlank()) continue

                val id = item.optLong("id")
                val firstAirDate = item.optString("first_air_date", "2022").take(4)
                val overview = item.optString("overview", "TV Series.")
                val voteAvg = item.optDouble("vote_average", 8.0)
                val posterPath = item.optString("poster_path", "")
                val backdropPath = item.optString("backdrop_path", "")

                val posterUrl = if (posterPath.isNotBlank() && posterPath != "null") {
                    "https://image.tmdb.org/t/p/w500$posterPath"
                } else null

                val backdropUrl = if (backdropPath.isNotBlank() && backdropPath != "null") {
                    "https://image.tmdb.org/t/p/w780$backdropPath"
                } else posterUrl

                results.add(
                    SearchResultItem(
                        id = "tmdb-tv-$id",
                        title = name,
                        category = MediaType.TV_SHOW,
                        releaseYear = if (firstAirDate.isNotBlank()) firstAirDate else "2022",
                        creator = "TV Network",
                        genres = "TV Series, Drama",
                        synopsis = if (overview.isNotBlank()) overview else "TMDb TV Series Result",
                        totalProgress = 12,
                        thumbnailUrl = posterUrl,
                        backdropUrl = backdropUrl,
                        defaultRating = (voteAvg / 2.0).toFloat().coerceIn(1.0f, 5.0f)
                    )
                )
            }
            if (items.length() > 0) break
        }
    }

    // ComicVine API Integration for Comics
    private fun fetchComicVineComics(encodedQuery: String, results: MutableList<SearchResultItem>) {
        for (key in comicVineApiKeys) {
            val urlStr = "https://comicvine.gamespot.com/api/search/?api_key=$key&format=json&query=$encodedQuery&resources=volume,issue&limit=10"
            val jsonStr = httpGet(urlStr) ?: continue
            val root = JSONObject(jsonStr)
            val items = root.optJSONArray("results") ?: continue

            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i)
                val name = item.optString("name")
                if (name.isBlank() || name == "null") continue

                val id = item.optString("id", UUID.randomUUID().toString())
                val deck = item.optString("deck", "Comic series.").replace(Regex("<[^>]*>"), "")
                val startYear = item.optString("start_year", "2020")
                val issueCount = item.optInt("count_of_issues", 6)

                val publisherObj = item.optJSONObject("publisher")
                val publisherName = publisherObj?.optString("name", "Comic Publisher") ?: "Comic Publisher"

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
                        synopsis = if (deck.isNotBlank()) deck else "ComicVine series entry.",
                        totalProgress = if (issueCount > 0) issueCount else 6,
                        thumbnailUrl = coverUrl.ifBlank { null },
                        backdropUrl = coverUrl.ifBlank { null },
                        defaultRating = 4.8f
                    )
                )
            }
            if (items.length() > 0) break
        }
    }

    // Google Books Comics Search
    private fun fetchGoogleBooksComics(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val queryVariants = listOf(
            "$encodedQuery+subject:comics",
            "$encodedQuery+graphic+novel",
            encodedQuery
        )
        val seenIds = mutableSetOf<String>()

        for (qp in queryVariants) {
            val urlStr = "https://www.googleapis.com/books/v1/volumes?q=$qp&maxResults=10"
            val jsonStr = httpGet(urlStr) ?: continue
            val root = JSONObject(jsonStr)
            val items = root.optJSONArray("items") ?: continue

            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i)
                val idStr = item.optString("id", UUID.randomUUID().toString())
                if (seenIds.contains(idStr)) continue

                val volumeInfo = item.optJSONObject("volumeInfo") ?: continue
                val title = volumeInfo.optString("title")
                if (title.isBlank()) continue

                seenIds.add(idStr)

                val authorsArr = volumeInfo.optJSONArray("authors")
                val authorStr = if (authorsArr != null && authorsArr.length() > 0) authorsArr.getString(0) else "Comic Creator"
                val publishedDate = volumeInfo.optString("publishedDate", "2020").take(4)
                val description = volumeInfo.optString("description", "Comic book / graphic novel.").replace(Regex("<[^>]*>"), "")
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
                        releaseYear = if (publishedDate.isNotBlank()) publishedDate else "2020",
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
            if (results.count { it.category == MediaType.COMIC } >= 8) break
        }
    }

    // OpenLibrary API for Comics
    private fun fetchOpenLibraryComics(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://openlibrary.org/search.json?q=$encodedQuery&limit=12"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val docs = root.optJSONArray("docs") ?: return

        for (i in 0 until docs.length()) {
            val doc = docs.getJSONObject(i)
            val title = doc.optString("title")
            if (title.isBlank()) continue

            val keyStr = doc.optString("key", UUID.randomUUID().toString()).replace("/", "_")
            val authors = doc.optJSONArray("author_name")
            val authorStr = if (authors != null && authors.length() > 0) authors.getString(0) else "Comic Creator"
            val firstYear = doc.optInt("first_publish_year", 2020)
            val coverId = doc.optInt("cover_i", -1)

            val coverUrl = if (coverId > 0) {
                "https://covers.openlibrary.org/b/id/$coverId-M.jpg"
            } else null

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
    }

    // iTunes Ebooks Search for Comics
    private fun fetchItunesComics(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://itunes.apple.com/search?term=$encodedQuery&entity=ebook&limit=10"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val items = root.optJSONArray("results") ?: return

        for (i in 0 until items.length()) {
            val item = items.getJSONObject(i)
            val trackName = item.optString("trackName", item.optString("collectionName", ""))
            if (trackName.isBlank()) continue

            val artistName = item.optString("artistName", "Comic Creator")
            val releaseDate = item.optString("releaseDate", "2022").take(4)
            val description = item.optString("description", "Comic release.").replace(Regex("<[^>]*>"), "")
            val artwork = item.optString("artworkUrl100", "").replace("100x100bb", "600x600bb")

            results.add(
                SearchResultItem(
                    id = "itunes-comic-${item.optLong("trackId", UUID.randomUUID().hashCode().toLong())}",
                    title = trackName,
                    category = MediaType.COMIC,
                    releaseYear = if (releaseDate.isNotBlank()) releaseDate else "2022",
                    creator = artistName,
                    genres = "Comic, Graphic Novel",
                    synopsis = description.take(250) + if (description.length > 250) "..." else "",
                    totalProgress = 6,
                    thumbnailUrl = artwork.ifBlank { null },
                    backdropUrl = artwork.ifBlank { null },
                    defaultRating = 4.7f
                )
            )
        }
    }

    // Google Books API (Supports Books)
    private fun fetchGoogleBooks(encodedQuery: String, isComicSearch: Boolean, targetCategory: MediaType, results: MutableList<SearchResultItem>) {
        val urlStr = "https://www.googleapis.com/books/v1/volumes?q=$encodedQuery&maxResults=8"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val items = root.optJSONArray("items") ?: return

        for (i in 0 until items.length()) {
            val item = items.getJSONObject(i)
            val volumeInfo = item.optJSONObject("volumeInfo") ?: continue
            val title = volumeInfo.optString("title")
            if (title.isBlank()) continue

            val authorsArr = volumeInfo.optJSONArray("authors")
            val authorStr = if (authorsArr != null && authorsArr.length() > 0) authorsArr.getString(0) else "Author"
            val publishedDate = volumeInfo.optString("publishedDate", "2022").take(4)
            val description = volumeInfo.optString("description", "No description available.").replace(Regex("<[^>]*>"), "")
            val pageCount = volumeInfo.optInt("pageCount", 320)

            val imageLinks = volumeInfo.optJSONObject("imageLinks")
            var coverUrl = imageLinks?.optString("thumbnail") ?: imageLinks?.optString("smallThumbnail") ?: ""
            if (coverUrl == "null") coverUrl = ""
            coverUrl = coverUrl.replace("http://", "https://")

            results.add(
                SearchResultItem(
                    id = "gbooks-${item.optString("id", UUID.randomUUID().toString())}",
                    title = title,
                    category = targetCategory,
                    releaseYear = if (publishedDate.isNotBlank()) publishedDate else "2022",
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
    }

    // Kitsu API for Manga & Manhwa
    private fun fetchKitsuManga(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://kitsu.io/api/edge/manga?filter%5Btext%5D=$encodedQuery&page%5Blimit%5D=8"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val data = root.optJSONArray("data") ?: return

        for (i in 0 until data.length()) {
            val item = data.getJSONObject(i)
            val attr = item.optJSONObject("attributes") ?: continue
            val title = attr.optString("canonicalTitle", attr.optJSONObject("titles")?.optString("en", ""))
            if (title.isBlank()) continue

            val synopsis = attr.optString("synopsis", "No synopsis available.").take(250)
            val ratingRaw = attr.optString("averageRating", "80.0").toDoubleOrNull() ?: 80.0
            val startDate = attr.optString("startDate", "2020").take(4)
            val chapterCount = attr.optInt("chapterCount", 100)

            val posterObj = attr.optJSONObject("posterImage")
            var posterUrl = posterObj?.optString("medium") ?: posterObj?.optString("small") ?: posterObj?.optString("original") ?: ""
            if (posterUrl == "null") posterUrl = ""

            results.add(
                SearchResultItem(
                    id = "kitsu-manga-${item.optString("id")}",
                    title = title,
                    category = MediaType.MANGA,
                    releaseYear = if (startDate.isNotBlank()) startDate else "2020",
                    creator = "Manga Artist",
                    genres = "Manga, Action, Fantasy",
                    synopsis = synopsis + if (synopsis.length >= 250) "..." else "",
                    totalProgress = if (chapterCount > 0) chapterCount else 100,
                    thumbnailUrl = posterUrl.ifBlank { null },
                    backdropUrl = posterUrl.ifBlank { null },
                    defaultRating = (ratingRaw / 20.0).toFloat().coerceIn(1.0f, 5.0f)
                )
            )
        }
    }

    // Kitsu API for Anime
    private fun fetchKitsuAnime(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://kitsu.io/api/edge/anime?filter%5Btext%5D=$encodedQuery&page%5Blimit%5D=8"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val data = root.optJSONArray("data") ?: return

        for (i in 0 until data.length()) {
            val item = data.getJSONObject(i)
            val attr = item.optJSONObject("attributes") ?: continue
            val title = attr.optString("canonicalTitle", attr.optJSONObject("titles")?.optString("en", ""))
            if (title.isBlank()) continue

            val synopsis = attr.optString("synopsis", "No synopsis available.").take(250)
            val ratingRaw = attr.optString("averageRating", "85.0").toDoubleOrNull() ?: 85.0
            val startDate = attr.optString("startDate", "2021").take(4)
            val episodeCount = attr.optInt("episodeCount", 24)

            val posterObj = attr.optJSONObject("posterImage")
            var posterUrl = posterObj?.optString("medium") ?: posterObj?.optString("small") ?: posterObj?.optString("original") ?: ""
            if (posterUrl == "null") posterUrl = ""

            results.add(
                SearchResultItem(
                    id = "kitsu-ani-${item.optString("id")}",
                    title = title,
                    category = MediaType.ANIME,
                    releaseYear = if (startDate.isNotBlank()) startDate else "2021",
                    creator = "Anime Studio",
                    genres = "Anime, Fantasy, Sci-Fi",
                    synopsis = synopsis + if (synopsis.length >= 250) "..." else "",
                    totalProgress = if (episodeCount > 0) episodeCount else 24,
                    thumbnailUrl = posterUrl.ifBlank { null },
                    backdropUrl = posterUrl.ifBlank { null },
                    defaultRating = (ratingRaw / 20.0).toFloat().coerceIn(1.0f, 5.0f)
                )
            )
        }
    }

    private fun fetchTVMazeShows(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://api.tvmaze.com/search/shows?q=$encodedQuery"
        val jsonStr = httpGet(urlStr) ?: return
        val array = JSONArray(jsonStr)
        for (i in 0 until minOf(array.length(), 8)) {
            val wrapper = array.getJSONObject(i)
            val show = wrapper.optJSONObject("show") ?: continue
            val name = show.optString("name")
            if (name.isBlank()) continue
            val id = show.optLong("id")
            val premiered = show.optString("premiered", "2022").take(4)
            val summaryRaw = show.optString("summary", "TV series.").replace(Regex("<[^>]*>"), "")
            val rating = show.optJSONObject("rating")?.optDouble("average", 8.0) ?: 8.0
            val genresArr = show.optJSONArray("genres")
            val genreStr = if (genresArr != null && genresArr.length() > 0) {
                (0 until genresArr.length()).joinToString(", ") { genresArr.getString(it) }
            } else "Drama, TV"

            val imageObj = show.optJSONObject("image")
            var poster = imageObj?.optString("original") ?: imageObj?.optString("medium") ?: ""
            if (poster == "null") poster = ""

            results.add(
                SearchResultItem(
                    id = "tvmaze-$id",
                    title = name,
                    category = MediaType.TV_SHOW,
                    releaseYear = if (premiered.isNotBlank()) premiered else "2022",
                    creator = "TV Network",
                    genres = genreStr,
                    synopsis = summaryRaw.take(240) + "...",
                    totalProgress = 12,
                    thumbnailUrl = poster.ifBlank { null },
                    backdropUrl = poster.ifBlank { null },
                    defaultRating = (rating / 2.0).toFloat().coerceIn(1.0f, 5.0f)
                )
            )
        }
    }

    private fun fetchJikanAnime(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://api.jikan.moe/v4/anime?q=$encodedQuery&limit=6"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val data = root.optJSONArray("data") ?: return
        for (i in 0 until data.length()) {
            val item = data.getJSONObject(i)
            val title = item.optString("title")
            if (title.isBlank()) continue
            val malId = item.optLong("mal_id")
            val score = item.optDouble("score", 8.5) / 2.0
            val episodes = item.optInt("episodes", 24)
            val synopsis = item.optString("synopsis", "No synopsis available.").take(250) + "..."
            val images = item.optJSONObject("images")?.optJSONObject("jpg")
            var poster = images?.optString("large_image_url") ?: images?.optString("image_url") ?: ""
            if (poster == "null") poster = ""
            val year = item.optInt("year", 2023).toString()

            results.add(
                SearchResultItem(
                    id = "jikan-ani-$malId",
                    title = title,
                    category = MediaType.ANIME,
                    releaseYear = if (year != "0") year else "2023",
                    creator = "MyAnimeList Studio",
                    genres = "Anime, Fantasy, Action",
                    synopsis = synopsis,
                    totalProgress = if (episodes > 0) episodes else 24,
                    thumbnailUrl = poster.ifBlank { null },
                    backdropUrl = poster.ifBlank { null },
                    defaultRating = score.toFloat().coerceIn(1.0f, 5.0f)
                )
            )
        }
    }

    private fun fetchJikanManga(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://api.jikan.moe/v4/manga?q=$encodedQuery&limit=6"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val data = root.optJSONArray("data") ?: return
        for (i in 0 until data.length()) {
            val item = data.getJSONObject(i)
            val title = item.optString("title")
            if (title.isBlank()) continue
            val malId = item.optLong("mal_id")
            val score = item.optDouble("score", 8.2) / 2.0
            val chapters = item.optInt("chapters", 100)
            val synopsis = item.optString("synopsis", "No synopsis available.").take(250) + "..."
            val images = item.optJSONObject("images")?.optJSONObject("jpg")
            var poster = images?.optString("large_image_url") ?: images?.optString("image_url") ?: ""
            if (poster == "null") poster = ""

            results.add(
                SearchResultItem(
                    id = "jikan-manga-$malId",
                    title = title,
                    category = MediaType.MANGA,
                    releaseYear = "2022",
                    creator = "Manga Author",
                    genres = "Manga, Action, Drama",
                    synopsis = synopsis,
                    totalProgress = if (chapters > 0) chapters else 100,
                    thumbnailUrl = poster.ifBlank { null },
                    backdropUrl = poster.ifBlank { null },
                    defaultRating = score.toFloat().coerceIn(1.0f, 5.0f)
                )
            )
        }
    }

    private fun fetchOpenLibraryBooks(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://openlibrary.org/search.json?q=$encodedQuery&limit=6"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val docs = root.optJSONArray("docs") ?: return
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

            val coverUrl = if (coverI > 0) {
                "https://covers.openlibrary.org/b/id/$coverI-L.jpg"
            } else null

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
    }

    private fun fetchItunesMedia(encodedQuery: String, filterCategory: MediaType, results: MutableList<SearchResultItem>) {
        val mediaTypeParam = when (filterCategory) {
            MediaType.MOVIE -> "movie"
            MediaType.TV_SHOW -> "tvShow"
            MediaType.GAME -> "software"
            else -> "movie"
        }
        val urlStr = "https://itunes.apple.com/search?term=$encodedQuery&media=$mediaTypeParam&limit=8"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val array = root.optJSONArray("results") ?: return

        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val trackName = item.optString("trackName", item.optString("collectionName", ""))
            if (trackName.isBlank()) continue

            val artistName = item.optString("artistName", "Creator")
            val artwork = item.optString("artworkUrl100", "").replace("100x100bb", "600x600bb")
            val genre = item.optString("primaryGenreName", "General")
            val releaseDate = item.optString("releaseDate", "2023").take(4)
            val description = item.optString("longDescription", item.optString("description", "Media entry."))

            results.add(
                SearchResultItem(
                    id = "itunes-${item.optLong("trackId", item.optLong("collectionId", UUID.randomUUID().hashCode().toLong()))}",
                    title = trackName,
                    category = filterCategory,
                    releaseYear = if (releaseDate.isNotBlank()) releaseDate else "2023",
                    creator = artistName,
                    genres = genre,
                    synopsis = description.take(220) + "...",
                    totalProgress = when (filterCategory) {
                        MediaType.MOVIE -> 120
                        MediaType.TV_SHOW -> 12
                        MediaType.GAME -> 40
                        else -> 100
                    },
                    thumbnailUrl = artwork.ifBlank { null },
                    backdropUrl = artwork.ifBlank { null },
                    defaultRating = 4.6f
                )
            )
        }
    }

    // MusicBrainz Album and Artist Integration
    private fun fetchMusicBrainzAlbums(encodedQuery: String, rawQuery: String, results: MutableList<SearchResultItem>) {
        val seenMbids = mutableSetOf<String>()

        // 1. Search release-groups by query (finds albums matching title, artist, or tags)
        val rgUrl = "https://musicbrainz.org/ws/2/release-group/?query=$encodedQuery&fmt=json&limit=25"
        parseMusicBrainzReleaseGroups(rgUrl, seenMbids, results)

        // 2. Search artist first; if matched, fetch artist's full discography of release-groups (albums & EPs)
        val artistUrl = "https://musicbrainz.org/ws/2/artist/?query=$encodedQuery&fmt=json&limit=3"
        val artistJson = httpGet(artistUrl)
        if (artistJson != null) {
            try {
                val root = JSONObject(artistJson)
                val artists = root.optJSONArray("artists")
                if (artists != null) {
                    for (i in 0 until artists.length().coerceAtMost(2)) {
                        val artistObj = artists.getJSONObject(i)
                        val artistId = artistObj.optString("id")
                        val artistScore = artistObj.optInt("score", 0)
                        if (artistId.isNotBlank() && artistScore >= 70) {
                            val discographyUrl = "https://musicbrainz.org/ws/2/release-group?artist=$artistId&type=album|ep&fmt=json&limit=30"
                            parseMusicBrainzReleaseGroups(discographyUrl, seenMbids, results)
                        }
                    }
                }
            } catch (e: Exception) {
                // Ignore parsing errors
            }
        }
    }

    private fun parseMusicBrainzReleaseGroups(urlStr: String, seenMbids: MutableSet<String>, results: MutableList<SearchResultItem>) {
        val jsonStr = httpGet(urlStr) ?: return
        try {
            val root = JSONObject(jsonStr)
            val releaseGroups = root.optJSONArray("release-groups") ?: return
            for (i in 0 until releaseGroups.length()) {
                val rg = releaseGroups.getJSONObject(i)
                val mbid = rg.optString("id")
                if (mbid.isBlank() || seenMbids.contains(mbid)) continue
                seenMbids.add(mbid)

                val title = rg.optString("title")
                if (title.isBlank()) continue

                val firstReleaseDate = rg.optString("first-release-date", "2020").take(4)
                val primaryType = rg.optString("primary-type", "Album")

                var artistName = "Music Artist"
                val artistCredits = rg.optJSONArray("artist-credit")
                if (artistCredits != null && artistCredits.length() > 0) {
                    val firstCredit = artistCredits.opt(0)
                    if (firstCredit is JSONObject) {
                        artistName = firstCredit.optString("name", "Music Artist")
                    } else if (firstCredit is String) {
                        artistName = firstCredit
                    }
                }

                val tags = rg.optJSONArray("tags")
                val genres = if (tags != null && tags.length() > 0) {
                    (0 until tags.length().coerceAtMost(3))
                        .mapNotNull { tags.optJSONObject(it)?.optString("name") }
                        .filter { it.isNotBlank() }
                        .joinToString(", ") { it.replaceFirstChar { c -> c.uppercase() } }
                } else primaryType

                // Cover art archive
                val coverUrl = "https://coverartarchive.org/release-group/$mbid/front-500"

                results.add(
                    SearchResultItem(
                        id = "mb-$mbid",
                        title = title,
                        category = MediaType.MUSIC,
                        releaseYear = if (firstReleaseDate.isNotBlank()) firstReleaseDate else "2020",
                        creator = artistName,
                        genres = if (genres.isNotBlank()) genres else "Album",
                        synopsis = "$primaryType by $artistName ($firstReleaseDate).",
                        totalProgress = 10,
                        thumbnailUrl = coverUrl,
                        backdropUrl = coverUrl,
                        defaultRating = 4.8f
                    )
                )
            }
        } catch (e: Exception) {
            // Ignore
        }
    }

    // iTunes Music Album Search Integration
    private fun fetchItunesAlbums(encodedQuery: String, rawQuery: String, results: MutableList<SearchResultItem>) {
        val seenIds = mutableSetOf<String>()

        // 1. Direct album query
        val albumUrl = "https://itunes.apple.com/search?term=$encodedQuery&entity=album&limit=25"
        parseItunesAlbums(albumUrl, seenIds, results)

        // 2. Artist search -> lookup discography of albums
        val artistSearchUrl = "https://itunes.apple.com/search?term=$encodedQuery&entity=musicArtist&limit=2"
        val artistJson = httpGet(artistSearchUrl)
        if (artistJson != null) {
            try {
                val root = JSONObject(artistJson)
                val artistResults = root.optJSONArray("results")
                if (artistResults != null) {
                    for (i in 0 until artistResults.length()) {
                        val artistObj = artistResults.getJSONObject(i)
                        val artistId = artistObj.optLong("artistId", 0L)
                        if (artistId > 0) {
                            val lookupUrl = "https://itunes.apple.com/lookup?id=$artistId&entity=album&limit=25"
                            parseItunesAlbums(lookupUrl, seenIds, results)
                        }
                    }
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    private fun parseItunesAlbums(urlStr: String, seenIds: MutableSet<String>, results: MutableList<SearchResultItem>) {
        val jsonStr = httpGet(urlStr) ?: return
        try {
            val root = JSONObject(jsonStr)
            val items = root.optJSONArray("results") ?: return
            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i)
                val wrapperType = item.optString("wrapperType")
                if (wrapperType.isNotEmpty() && wrapperType != "collection") continue

                val collectionId = item.optLong("collectionId", 0L)
                val collectionIdStr = if (collectionId > 0) "$collectionId" else UUID.randomUUID().toString()
                if (seenIds.contains(collectionIdStr)) continue
                seenIds.add(collectionIdStr)

                val albumName = item.optString("collectionName", item.optString("trackName", ""))
                if (albumName.isBlank()) continue

                val artistName = item.optString("artistName", "Artist")
                val artwork = item.optString("artworkUrl100", "").replace("100x100bb", "600x600bb")
                val trackCount = item.optInt("trackCount", 10)
                val genre = item.optString("primaryGenreName", "Music")
                val releaseDate = item.optString("releaseDate", "2023").take(4)
                val copyright = item.optString("copyright", "")

                results.add(
                    SearchResultItem(
                        id = "itunes-album-$collectionIdStr",
                        title = albumName,
                        category = MediaType.MUSIC,
                        releaseYear = if (releaseDate.isNotBlank()) releaseDate else "2023",
                        creator = artistName,
                        genres = genre,
                        synopsis = if (copyright.isNotBlank()) "$albumName by $artistName. $copyright" else "Studio album by $artistName ($releaseDate) containing $trackCount tracks.",
                        totalProgress = if (trackCount > 0) trackCount else 10,
                        thumbnailUrl = artwork.ifBlank { null },
                        backdropUrl = artwork.ifBlank { null },
                        defaultRating = 4.8f
                    )
                )
            }
        } catch (e: Exception) {
            // Ignore
        }
    }

    // Deezer Music Album Search Integration
    private fun fetchDeezerAlbums(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val seenIds = mutableSetOf<String>()

        val albumUrl = "https://api.deezer.com/search/album?q=$encodedQuery&limit=25"
        val jsonStr = httpGet(albumUrl)
        if (jsonStr != null) {
            try {
                val root = JSONObject(jsonStr)
                val data = root.optJSONArray("data")
                if (data != null) {
                    for (i in 0 until data.length()) {
                        val albumObj = data.getJSONObject(i)
                        val idStr = albumObj.optString("id", "")
                        if (idStr.isBlank() || seenIds.contains(idStr)) continue
                        seenIds.add(idStr)

                        val title = albumObj.optString("title", "")
                        if (title.isBlank()) continue

                        val artistObj = albumObj.optJSONObject("artist")
                        val artistName = artistObj?.optString("name", "Artist") ?: "Artist"
                        val coverUrl = albumObj.optString("cover_big", albumObj.optString("cover_medium", ""))
                        val nbTracks = albumObj.optInt("nb_tracks", 10)

                        results.add(
                            SearchResultItem(
                                id = "deezer-album-$idStr",
                                title = title,
                                category = MediaType.MUSIC,
                                releaseYear = "2022",
                                creator = artistName,
                                genres = "Music, Album",
                                synopsis = "Album by $artistName.",
                                totalProgress = if (nbTracks > 0) nbTracks else 10,
                                thumbnailUrl = coverUrl.ifBlank { null },
                                backdropUrl = coverUrl.ifBlank { null },
                                defaultRating = 4.8f
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    private fun fetchWikipedia(encodedQuery: String, filterCategory: MediaType, results: MutableList<SearchResultItem>) {
        val urlStr = "https://en.wikipedia.org/w/api.php?action=opensearch&search=$encodedQuery&limit=4&format=json"
        val jsonStr = httpGet(urlStr) ?: return
        val array = JSONArray(jsonStr)
        if (array.length() >= 4) {
            val titles = array.getJSONArray(1)
            val descriptions = array.getJSONArray(2)
            for (i in 0 until titles.length()) {
                val title = titles.getString(i)
                val desc = if (i < descriptions.length()) descriptions.getString(i) else "Media entry"
                results.add(
                    SearchResultItem(
                        id = "wiki-${UUID.randomUUID().toString().take(8)}",
                        title = title,
                        category = filterCategory,
                        releaseYear = "2023",
                        creator = "Wikipedia Search",
                        genres = "General",
                        synopsis = desc.ifBlank { "Media result for $title." },
                        totalProgress = 100,
                        thumbnailUrl = null,
                        backdropUrl = null,
                        defaultRating = 4.5f
                    )
                )
            }
        }
    }

    private fun httpGet(urlStr: String): String? {
        return try {
            val safeUrl = urlStr.replace("[", "%5B").replace("]", "%5D").replace(" ", "%20")
            val uri = java.net.URI(safeUrl)
            val conn = uri.toURL().openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 7000
            conn.readTimeout = 7000
            conn.instanceFollowRedirects = true
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36 MediaTracker/1.0")
            conn.setRequestProperty("Accept", "application/json, text/plain, */*")
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else null
        } catch (e: Exception) {
            null
        }
    }

    private fun httpPost(urlStr: String, jsonBody: String): String? {
        return try {
            val url = URL(urlStr)
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.connectTimeout = 7000
            conn.readTimeout = 7000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Accept", "application/json")
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) MediaTracker/1.0")
            conn.outputStream.use { os ->
                os.write(jsonBody.toByteArray(Charsets.UTF_8))
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else null
        } catch (e: Exception) {
            null
        }
    }

    fun getPopularRecommendations(): List<SearchResultItem> {
        return catalog.shuffled().take(6)
    }
}
