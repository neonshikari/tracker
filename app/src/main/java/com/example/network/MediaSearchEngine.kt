package com.example.network

import com.example.data.MediaType
import com.example.data.SearchResultItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID

class MediaSearchEngine {

    // Curated catalog fallback database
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
            thumbnailUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=1000&auto=format&fit=crop",
            defaultRating = 4.8f
        ),
        SearchResultItem(
            id = "mov-interstellar",
            title = "Interstellar",
            category = MediaType.MOVIE,
            releaseYear = "2014",
            creator = "Christopher Nolan",
            genres = "Sci-Fi, Drama, Mystery",
            synopsis = "When Earth becomes uninhabitable, Joseph Cooper leads a interstellar space mission to find a new home for humanity.",
            totalProgress = 169,
            thumbnailUrl = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1506703719100-a0f3a48c0f86?w=1000&auto=format&fit=crop",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "mov-spiritedaway",
            title = "Spirited Away",
            category = MediaType.MOVIE,
            releaseYear = "2001",
            creator = "Hayao Miyazaki",
            genres = "Animation, Fantasy, Adventure",
            synopsis = "A young girl wanders into a world ruled by gods, witches, and spirits where humans are turned into beasts.",
            totalProgress = 125,
            thumbnailUrl = "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1000&auto=format&fit=crop",
            defaultRating = 4.9f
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
            thumbnailUrl = "https://images.unsplash.com/photo-1563089145-599997674d42?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1550745165-9bc0b252726f?w=1000&auto=format&fit=crop",
            defaultRating = 4.9f
        ),
        SearchResultItem(
            id = "tv-severance",
            title = "Severance",
            category = MediaType.TV_SHOW,
            releaseYear = "2022",
            creator = "Dan Erickson",
            genres = "Sci-Fi, Mystery, Thriller",
            synopsis = "Mark leads a team of office workers whose memories have been surgically divided between their work and personal lives.",
            totalProgress = 19,
            thumbnailUrl = "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1497215728101-856f4ea42174?w=1000&auto=format&fit=crop",
            defaultRating = 4.8f
        ),
        // GAMES
        SearchResultItem(
            id = "game-eldenring",
            title = "Elden Ring",
            category = MediaType.GAME,
            releaseYear = "2022",
            creator = "FromSoftware / Miyazaki",
            genres = "Action RPG, Open World",
            synopsis = "Brandish the power of the Elden Ring and become an Elden Lord in the Lands Between.",
            totalProgress = 100,
            thumbnailUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1511512578047-dfb367046420?w=1000&auto=format&fit=crop",
            defaultRating = 4.9f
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
            thumbnailUrl = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=1000&auto=format&fit=crop",
            defaultRating = 4.8f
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
            thumbnailUrl = "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1000&auto=format&fit=crop",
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
            thumbnailUrl = "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=500&auto=format&fit=crop",
            backdropUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1000&auto=format&fit=crop",
            defaultRating = 5.0f
        )
    )

    suspend fun search(query: String, filterCategory: MediaType? = null): List<SearchResultItem> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()

        if (trimmed.isEmpty()) {
            return@withContext catalog.filter { item -> filterCategory == null || item.category == filterCategory }
        }

        val apiResults = mutableListOf<SearchResultItem>()

        // Attempt Live Public API Fetching based on Category / Query
        try {
            val encoded = URLEncoder.encode(trimmed, "UTF-8")

            // 1. Anime API (Jikan API)
            if (filterCategory == null || filterCategory == MediaType.ANIME) {
                fetchJikanAnime(encoded, apiResults)
            }

            // 2. Manga API (Jikan Manga)
            if (filterCategory == null || filterCategory == MediaType.MANGA) {
                fetchJikanManga(encoded, apiResults)
            }

            // 3. Books API (OpenLibrary)
            if (filterCategory == null || filterCategory == MediaType.BOOK) {
                fetchOpenLibraryBooks(encoded, apiResults)
            }

            // 4. Movies, TV, Games API (iTunes Search)
            if (filterCategory == null || filterCategory == MediaType.MOVIE || filterCategory == MediaType.TV_SHOW || filterCategory == MediaType.GAME) {
                fetchItunesMedia(encoded, filterCategory, apiResults)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Search local curated catalog as well
        val catalogMatches = catalog.filter { item ->
            val matchesCategory = filterCategory == null || item.category == filterCategory
            val matchesQuery = item.title.lowercase().contains(trimmed.lowercase()) ||
                    (item.creator?.lowercase()?.contains(trimmed.lowercase()) == true) ||
                    (item.genres?.lowercase()?.contains(trimmed.lowercase()) == true)
            matchesCategory && matchesQuery
        }

        // Combine API results and Catalog matches (removing duplicates by title)
        val combined = (apiResults + catalogMatches).distinctBy { it.title.lowercase() }

        if (combined.isNotEmpty()) {
            return@withContext combined
        }

        // Fallback custom entry candidate if nothing found online/offline
        val generatedCategory = filterCategory ?: MediaType.MOVIE
        return@withContext listOf(
            SearchResultItem(
                id = "custom-${UUID.randomUUID().toString().take(8)}",
                title = trimmed.replaceFirstChar { it.uppercase() },
                category = generatedCategory,
                releaseYear = "2026",
                creator = "Custom Entry",
                genres = "General",
                synopsis = "User-created tracker entry for $trimmed.",
                totalProgress = when (generatedCategory) {
                    MediaType.MOVIE -> 120
                    MediaType.TV_SHOW -> 12
                    MediaType.GAME -> 40
                    MediaType.BOOK -> 350
                    MediaType.COMIC -> 6
                    MediaType.MANGA -> 50
                    MediaType.ANIME -> 24
                },
                thumbnailUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=500&auto=format&fit=crop",
                backdropUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=1000&auto=format&fit=crop",
                defaultRating = 4.0f
            )
        )
    }

    private fun fetchJikanAnime(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://api.jikan.moe/v4/anime?q=$encodedQuery&limit=5"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val data = root.optJSONArray("data") ?: return
        for (i in 0 until data.length()) {
            val item = data.getJSONObject(i)
            val title = item.optString("title")
            val malId = item.optLong("mal_id")
            val score = item.optDouble("score", 8.5) / 2.0 // Map 10pt scale to 5pt
            val episodes = item.optInt("episodes", 24)
            val synopsis = item.optString("synopsis", "No synopsis available.").take(250) + "..."
            val images = item.optJSONObject("images")?.optJSONObject("jpg")
            val poster = images?.optString("large_image_url") ?: images?.optString("image_url")
            val year = item.optInt("year", 2023).toString()

            results.add(
                SearchResultItem(
                    id = "jikan-ani-$malId",
                    title = title,
                    category = MediaType.ANIME,
                    releaseYear = if (year != "0") year else "2023",
                    creator = "MyAnimeList / Studio",
                    genres = "Anime, Fantasy, Action",
                    synopsis = synopsis,
                    totalProgress = if (episodes > 0) episodes else 24,
                    thumbnailUrl = poster ?: "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=500&auto=format&fit=crop",
                    backdropUrl = poster ?: "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1000&auto=format&fit=crop",
                    defaultRating = score.toFloat().coerceIn(1.0f, 5.0f)
                )
            )
        }
    }

    private fun fetchJikanManga(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://api.jikan.moe/v4/manga?q=$encodedQuery&limit=5"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val data = root.optJSONArray("data") ?: return
        for (i in 0 until data.length()) {
            val item = data.getJSONObject(i)
            val title = item.optString("title")
            val malId = item.optLong("mal_id")
            val score = item.optDouble("score", 8.2) / 2.0
            val chapters = item.optInt("chapters", 100)
            val synopsis = item.optString("synopsis", "No synopsis available.").take(250) + "..."
            val images = item.optJSONObject("images")?.optJSONObject("jpg")
            val poster = images?.optString("large_image_url") ?: images?.optString("image_url")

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
                    thumbnailUrl = poster ?: "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=500&auto=format&fit=crop",
                    backdropUrl = poster ?: "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=1000&auto=format&fit=crop",
                    defaultRating = score.toFloat().coerceIn(1.0f, 5.0f)
                )
            )
        }
    }

    private fun fetchOpenLibraryBooks(encodedQuery: String, results: MutableList<SearchResultItem>) {
        val urlStr = "https://openlibrary.org/search.json?q=$encodedQuery&limit=5"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val docs = root.optJSONArray("docs") ?: return
        for (i in 0 until docs.length()) {
            val doc = docs.getJSONObject(i)
            val title = doc.optString("title")
            val key = doc.optString("key", UUID.randomUUID().toString()).replace("/", "-")
            val authors = doc.optJSONArray("author_name")
            val authorStr = if (authors != null && authors.length() > 0) authors.getString(0) else "Unknown Author"
            val year = doc.optInt("first_publish_year", 2021).toString()
            val coverI = doc.optInt("cover_i", 0)
            val pages = doc.optInt("number_of_pages_median", 350)

            val coverUrl = if (coverI > 0) {
                "https://covers.openlibrary.org/b/id/$coverI-L.jpg"
            } else {
                "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=500&auto=format&fit=crop"
            }

            results.add(
                SearchResultItem(
                    id = "openlib-$key",
                    title = title,
                    category = MediaType.BOOK,
                    releaseYear = year,
                    creator = authorStr,
                    genres = "Literature, Fiction",
                    synopsis = "A compelling work by $authorStr, published in $year.",
                    totalProgress = if (pages > 0) pages else 350,
                    thumbnailUrl = coverUrl,
                    backdropUrl = coverUrl,
                    defaultRating = 4.5f
                )
            )
        }
    }

    private fun fetchItunesMedia(encodedQuery: String, filterCategory: MediaType?, results: MutableList<SearchResultItem>) {
        val mediaTypeParam = when (filterCategory) {
            MediaType.MOVIE -> "movie"
            MediaType.TV_SHOW -> "tvShow"
            MediaType.GAME -> "software"
            else -> "all"
        }
        val urlStr = "https://itunes.apple.com/search?term=$encodedQuery&media=$mediaTypeParam&limit=6"
        val jsonStr = httpGet(urlStr) ?: return
        val root = JSONObject(jsonStr)
        val array = root.optJSONArray("results") ?: return

        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val kind = item.optString("kind", item.optString("wrapperType", ""))
            val trackName = item.optString("trackName", item.optString("collectionName", ""))
            if (trackName.isBlank()) continue

            val artistName = item.optString("artistName", "Creator")
            val artwork = item.optString("artworkUrl100", "").replace("100x100bb", "600x600bb")
            val genre = item.optString("primaryGenreName", "General")
            val releaseDate = item.optString("releaseDate", "2023").take(4)
            val description = item.optString("longDescription", item.optString("description", "Media track item."))

            val (category, totalProg) = when {
                kind.contains("feature-movie") || filterCategory == MediaType.MOVIE -> Pair(MediaType.MOVIE, 120)
                kind.contains("tv") || filterCategory == MediaType.TV_SHOW -> Pair(MediaType.TV_SHOW, 12)
                kind.contains("software") || filterCategory == MediaType.GAME -> Pair(MediaType.GAME, 40)
                else -> Pair(MediaType.MOVIE, 120)
            }

            results.add(
                SearchResultItem(
                    id = "itunes-${item.optLong("trackId", item.optLong("collectionId", UUID.randomUUID().hashCode().toLong()))}",
                    title = trackName,
                    category = category,
                    releaseYear = if (releaseDate.isNotBlank()) releaseDate else "2023",
                    creator = artistName,
                    genres = genre,
                    synopsis = description.take(220) + "...",
                    totalProgress = totalProg,
                    thumbnailUrl = if (artwork.isNotBlank()) artwork else "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=500&auto=format&fit=crop",
                    backdropUrl = if (artwork.isNotBlank()) artwork else "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=1000&auto=format&fit=crop",
                    defaultRating = 4.6f
                )
            )
        }
    }

    private fun httpGet(urlStr: String): String? {
        return try {
            val url = URL(urlStr)
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 4000
            conn.readTimeout = 4000
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Android Media Tracker)")
            if (conn.responseCode == 200) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    fun getPopularRecommendations(): List<SearchResultItem> {
        return catalog.shuffled().take(6)
    }
}
