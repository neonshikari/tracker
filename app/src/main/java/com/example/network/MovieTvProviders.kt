package com.example.network

import com.example.data.MediaType
import com.example.data.SearchResultItem
import com.example.data.TvSeason
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

internal object MovieTvProviders {

    private suspend fun getTmdbJsonResults(urlStr: String): JSONArray? {
        val jsonStr = MediaHttpClient.get(urlStr) ?: return null
        return try {
            JSONObject(jsonStr).optJSONArray("results")
        } catch (_: Exception) {
            null
        }
    }

    private fun parseTmdbImageUrl(path: String, width: String): String? {
        return if (path.isNotBlank() && path != "null") {
            "https://image.tmdb.org/t/p/$width$path"
        } else null
    }

    suspend fun fetchTmdbMovies(encodedQuery: String): List<SearchResultItem> {
        val apiKey = SecretsConfig.tmdbApiKey ?: return emptyList()
        val urlStr =
            "https://api.themoviedb.org/3/search/movie?api_key=$apiKey&query=$encodedQuery&include_adult=false&language=en-US"
        val items = getTmdbJsonResults(urlStr) ?: return emptyList()

        val results = ArrayList<SearchResultItem>(minOf(items.length(), 10))
        for (i in 0 until minOf(items.length(), 10)) {
            val item = items.getJSONObject(i)
            val title = item.optString("title", item.optString("original_title", ""))
            if (title.isBlank()) continue

            val id = item.optLong("id")
            val releaseDate = item.optString("release_date", "2023").take(4)
            val overview = item.optString("overview", "Movie entry.")
            val voteAvg = item.optDouble("vote_average", 7.5)
            val posterUrl = parseTmdbImageUrl(item.optString("poster_path", ""), "w500")
            val backdropUrl = parseTmdbImageUrl(item.optString("backdrop_path", ""), "w780") ?: posterUrl

            results.add(
                SearchResultItem(
                    id = "tmdb-mov-$id",
                    title = title,
                    category = MediaType.MOVIE,
                    releaseYear = releaseDate.ifBlank { "2023" },
                    creator = null,
                    genres = "Movie, Cinema",
                    synopsis = overview.ifBlank { "TMDb Movie Result" },
                    totalProgress = 0,
                    thumbnailUrl = posterUrl,
                    backdropUrl = backdropUrl,
                    defaultRating = (voteAvg / 2.0).toFloat().coerceIn(1.0f, 5.0f)
                )
            )
        }
        return results
    }

    suspend fun fetchOmdbMovies(encodedQuery: String): List<SearchResultItem> {
        val apiKey = SecretsConfig.omdbApiKey ?: return emptyList()
        val urlStr = "https://www.omdbapi.com/?s=$encodedQuery&type=movie&apikey=$apiKey"
        val jsonStr = MediaHttpClient.get(urlStr) ?: return emptyList()

        return try {
            val root = JSONObject(jsonStr)
            if (root.optString("Response", "False").equals("False", ignoreCase = true)) {
                return emptyList()
            }
            val searchArray = root.optJSONArray("Search") ?: return emptyList()
            val results = ArrayList<SearchResultItem>(searchArray.length())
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
                        releaseYear = year.ifBlank { "2022" },
                        creator = null,
                        genres = "Movie, Cinema",
                        synopsis = "Feature film '$title' ($year).",
                        totalProgress = 0,
                        thumbnailUrl = poster.ifBlank { null },
                        backdropUrl = poster.ifBlank { null },
                        defaultRating = 4.7f
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun fetchItunesMovies(encodedQuery: String): List<SearchResultItem> {
        return fetchItunesVideo(encodedQuery, MediaType.MOVIE, "movie")
    }

    suspend fun fetchItunesTvShows(encodedQuery: String): List<SearchResultItem> {
        return fetchItunesVideo(encodedQuery, MediaType.TV_SHOW, "tvShow")
    }

    private suspend fun fetchItunesVideo(
        encodedQuery: String,
        targetCategory: MediaType,
        mediaParam: String
    ): List<SearchResultItem> {
        val urlStr = "https://itunes.apple.com/search?term=$encodedQuery&media=$mediaParam&limit=8"
        val jsonStr = MediaHttpClient.get(urlStr) ?: return emptyList()

        return try {
            val array = JSONObject(jsonStr).optJSONArray("results") ?: return emptyList()
            val results = ArrayList<SearchResultItem>(array.length())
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
                        category = targetCategory,
                        releaseYear = releaseDate.ifBlank { "2023" },
                        creator = artistName,
                        genres = genre,
                        synopsis = description.take(220) + if (description.length > 220) "..." else "",
                        totalProgress = if (targetCategory == MediaType.MOVIE) 0 else 12,
                        thumbnailUrl = artwork.ifBlank { null },
                        backdropUrl = artwork.ifBlank { null },
                        defaultRating = 4.6f
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun fetchWikipediaMoviesFallback(encodedQuery: String): List<SearchResultItem> {
        val urlStr =
            "https://en.wikipedia.org/w/api.php?action=opensearch&search=$encodedQuery&limit=4&format=json"
        val jsonStr = MediaHttpClient.get(urlStr) ?: return emptyList()

        return try {
            val array = JSONArray(jsonStr)
            if (array.length() < 4) return emptyList()
            val titles = array.getJSONArray(1)
            val descriptions = array.getJSONArray(2)
            val results = ArrayList<SearchResultItem>(titles.length())
            for (i in 0 until titles.length()) {
                val title = titles.getString(i)
                val desc = if (i < descriptions.length()) descriptions.getString(i) else "Media entry"
                results.add(
                    SearchResultItem(
                        id = "wiki-${UUID.randomUUID().toString().take(8)}",
                        title = title,
                        category = MediaType.MOVIE,
                        releaseYear = "2023",
                        creator = null,
                        genres = "General",
                        synopsis = desc.ifBlank { "Media result for $title." },
                        totalProgress = 0,
                        thumbnailUrl = null,
                        backdropUrl = null,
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
     * Fast single-request TMDb TV search. Real season/episode details are lazy-loaded on open or add.
     */
    suspend fun fetchTmdbTvShows(encodedQuery: String): List<SearchResultItem> {
        val apiKey = SecretsConfig.tmdbApiKey ?: return emptyList()
        val urlStr =
            "https://api.themoviedb.org/3/search/tv?api_key=$apiKey&query=$encodedQuery&include_adult=false&language=en-US"
        val items = getTmdbJsonResults(urlStr) ?: return emptyList()

        val results = ArrayList<SearchResultItem>(minOf(items.length(), 10))
        for (i in 0 until minOf(items.length(), 10)) {
            val item = items.getJSONObject(i)
            val name = item.optString("name", item.optString("original_name", ""))
            if (name.isBlank()) continue

            val id = item.optLong("id")
            val firstAirDate = item.optString("first_air_date", "2022").take(4)
            val overview = item.optString("overview", "TV Series.")
            val voteAvg = item.optDouble("vote_average", 8.0)
            val posterUrl = parseTmdbImageUrl(item.optString("poster_path", ""), "w500")
            val backdropUrl = parseTmdbImageUrl(item.optString("backdrop_path", ""), "w780") ?: posterUrl

            results.add(
                SearchResultItem(
                    id = "tmdb-tv-$id",
                    title = name,
                    category = MediaType.TV_SHOW,
                    releaseYear = firstAirDate.ifBlank { "2022" },
                    creator = "TV Network",
                    genres = "TV Series, Drama",
                    synopsis = overview.ifBlank { "TMDb TV Series Result" },
                    totalProgress = 12,
                    thumbnailUrl = posterUrl,
                    backdropUrl = backdropUrl,
                    defaultRating = (voteAvg / 2.0).toFloat().coerceIn(1.0f, 5.0f),
                    seasonsData = null
                )
            )
        }
        return results
    }

    /**
     * Fast single-request TVMaze search. Real season/episode details are lazy-loaded on open or add.
     */
    suspend fun fetchTVMazeShows(encodedQuery: String): List<SearchResultItem> {
        val urlStr = "https://api.tvmaze.com/search/shows?q=$encodedQuery"
        val jsonStr = MediaHttpClient.get(urlStr) ?: return emptyList()

        return try {
            val array = JSONArray(jsonStr)
            val results = ArrayList<SearchResultItem>(minOf(array.length(), 8))
            for (i in 0 until minOf(array.length(), 8)) {
                val show = array.getJSONObject(i).optJSONObject("show") ?: continue
                val name = show.optString("name")
                if (name.isBlank()) continue

                val id = show.optLong("id")
                val premiered = show.optString("premiered", "2022").take(4)
                val summaryRaw = SearchRanking.stripHtml(show.optString("summary", "TV series."))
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
                        releaseYear = premiered.ifBlank { "2022" },
                        creator = "TV Network",
                        genres = genreStr,
                        synopsis = summaryRaw.take(240) + if (summaryRaw.length > 240) "..." else "",
                        totalProgress = 12,
                        thumbnailUrl = poster.ifBlank { null },
                        backdropUrl = poster.ifBlank { null },
                        defaultRating = (rating / 2.0).toFloat().coerceIn(1.0f, 5.0f),
                        seasonsData = null
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Lazy-loads full season & episode breakdowns on demand when opening a TV show or adding it.
     */
    suspend fun fetchTvSeasons(item: SearchResultItem): Pair<Int, String?>? {
        val id = item.id
        if (id.startsWith("tmdb-tv-")) {
            val tmdbId = id.substringAfter("tmdb-tv-").toLongOrNull() ?: return null
            return fetchTmdbTvShowDetails(tmdbId)
        }
        if (id.startsWith("tvmaze-")) {
            val showId = id.substringAfter("tvmaze-").toLongOrNull() ?: return null
            return fetchTvMazeSeasons(showId)
        }
        return null
    }

    private suspend fun fetchTmdbTvShowDetails(tmdbId: Long): Pair<Int, String?>? {
        val apiKey = SecretsConfig.tmdbApiKey ?: return null
        return try {
            val urlStr = "https://api.themoviedb.org/3/tv/$tmdbId?api_key=$apiKey&language=en-US"
            val jsonStr = MediaHttpClient.get(urlStr) ?: return null
            val seasonsArr = JSONObject(jsonStr).optJSONArray("seasons") ?: return null
            val list = mutableListOf<TvSeason>()
            for (i in 0 until seasonsArr.length()) {
                val s = seasonsArr.getJSONObject(i)
                val sNum = s.optInt("season_number", -1)
                if (sNum <= 0) continue // Skip specials (Season 0)
                val sName = s.optString("name", "Season $sNum")
                val epCount = s.optInt("episode_count", 10).let { if (it <= 0) 10 else it }
                val airDate = s.optString("air_date", "").take(4).ifBlank { null }
                val sOverview = s.optString("overview", "").ifBlank { null }
                list.add(
                    TvSeason(
                        seasonNumber = sNum,
                        name = sName,
                        episodeCount = epCount,
                        airYear = airDate,
                        overview = sOverview
                    )
                )
            }
            if (list.isNotEmpty()) {
                Pair(list.sumOf { it.episodeCount }, TvSeason.toJsonArray(list))
            } else null
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun fetchTvMazeSeasons(showId: Long): Pair<Int, String?>? {
        return try {
            val urlStr = "https://api.tvmaze.com/shows/$showId/seasons"
            val jsonStr = MediaHttpClient.get(urlStr) ?: return null
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<TvSeason>()
            for (i in 0 until arr.length()) {
                val s = arr.getJSONObject(i)
                val sNum = s.optInt("number", i + 1)
                val name = s.optString("name", "Season $sNum").ifBlank { "Season $sNum" }
                val epCount = s.optInt("episodeOrder", 10).let { if (it <= 0) 10 else it }
                val premiere = s.optString("premiereDate", "").take(4).ifBlank { null }
                val summary = SearchRanking.stripHtml(s.optString("summary", "")).ifBlank { null }
                list.add(
                    TvSeason(
                        seasonNumber = sNum,
                        name = name,
                        episodeCount = epCount,
                        airYear = premiere,
                        overview = summary
                    )
                )
            }
            if (list.isNotEmpty()) {
                Pair(list.sumOf { it.episodeCount }, TvSeason.toJsonArray(list))
            } else null
        } catch (_: Exception) {
            null
        }
    }
}
