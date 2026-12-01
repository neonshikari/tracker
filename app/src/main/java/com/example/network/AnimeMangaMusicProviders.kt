package com.example.network

import com.example.data.AlbumTrack
import com.example.data.MediaType
import com.example.data.MusicSearchOption
import com.example.data.SearchResultItem
import com.example.data.TvSeason
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.supervisorScope
import org.json.JSONObject
import java.net.URLEncoder
import java.util.UUID

internal object AnimeMangaMusicProviders {

    // ========================
    // ANIME & MANGA PROVIDERS
    // ========================

    suspend fun fetchAniList(rawQuery: String, type: String): List<SearchResultItem> {
        val graphql = JSONObject().apply {
            put(
                "query",
                """
                query (${'$'}search: String, ${'$'}type: MediaType) {
                  Page(perPage: 8) {
                    media(search: ${'$'}search, type: ${'$'}type, sort: [SEARCH_MATCH, POPULARITY_DESC]) {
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
                """.trimIndent()
            )
            put(
                "variables",
                JSONObject().apply {
                    put("search", rawQuery)
                    put("type", type)
                }
            )
        }

        val jsonStr = MediaHttpClient.postJson("https://graphql.anilist.co", graphql.toString()) ?: return emptyList()
        return try {
            val mediaArray = JSONObject(jsonStr)
                .optJSONObject("data")
                ?.optJSONObject("Page")
                ?.optJSONArray("media")
                ?: return emptyList()

            val targetCategory = if (type == "ANIME") MediaType.ANIME else MediaType.MANGA
            val results = ArrayList<SearchResultItem>(mediaArray.length())

            for (i in 0 until mediaArray.length()) {
                val item = mediaArray.getJSONObject(i)
                val titleObj = item.optJSONObject("title")
                val title = titleObj?.optString("english", "")
                    ?.takeIf { it.isNotBlank() && it != "null" }
                    ?: titleObj?.optString("romaji", "")
                        ?.takeIf { it.isNotBlank() && it != "null" }
                    ?: titleObj?.optString("native", "").orEmpty()
                if (title.isBlank()) continue

                val id = item.optLong("id")
                val desc = SearchRanking.stripHtml(item.optString("description", ""))
                val score = item.optDouble("averageScore", 80.0) / 20.0
                val year = item.optJSONObject("startDate")?.optInt("year", 2022)?.toString() ?: "2022"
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

                val epTotal = if (type == "ANIME") (if (episodes > 0) episodes else 24) else (if (chapters > 0) chapters else 100)
                val animeSeasons = if (type == "ANIME") TvSeason.toJsonArray(TvSeason.generateDefaultSeasons(epTotal)) else null

                results.add(
                    SearchResultItem(
                        id = "anilist-${type.lowercase()}-$id",
                        title = title,
                        category = targetCategory,
                        releaseYear = if (year != "0" && year.isNotBlank()) year else "2022",
                        creator = creatorName,
                        genres = genreStr,
                        synopsis = if (desc.isNotBlank()) desc.take(250) + if (desc.length > 250) "..." else "" else "AniList $type entry.",
                        totalProgress = epTotal,
                        thumbnailUrl = coverUrl.ifBlank { null },
                        backdropUrl = if (bannerUrl.isNotBlank() && bannerUrl != "null") bannerUrl else coverUrl.ifBlank { null },
                        defaultRating = score.toFloat().coerceIn(1.0f, 5.0f),
                        seasonsData = animeSeasons
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun fetchKitsuManga(encodedQuery: String): List<SearchResultItem> {
        val urlStr = "https://kitsu.io/api/edge/manga?filter%5Btext%5D=$encodedQuery&page%5Blimit%5D=8"
        val jsonStr = MediaHttpClient.get(urlStr) ?: return emptyList()

        return try {
            val data = JSONObject(jsonStr).optJSONArray("data") ?: return emptyList()
            val results = ArrayList<SearchResultItem>(data.length())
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
                        releaseYear = startDate.ifBlank { "2020" },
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
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun fetchKitsuAnime(encodedQuery: String): List<SearchResultItem> {
        val urlStr = "https://kitsu.io/api/edge/anime?filter%5Btext%5D=$encodedQuery&page%5Blimit%5D=8"
        val jsonStr = MediaHttpClient.get(urlStr) ?: return emptyList()

        return try {
            val data = JSONObject(jsonStr).optJSONArray("data") ?: return emptyList()
            val results = ArrayList<SearchResultItem>(data.length())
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

                val epTotal = if (episodeCount > 0) episodeCount else 24
                val animeSeasons = TvSeason.toJsonArray(TvSeason.generateDefaultSeasons(epTotal))

                results.add(
                    SearchResultItem(
                        id = "kitsu-ani-${item.optString("id")}",
                        title = title,
                        category = MediaType.ANIME,
                        releaseYear = startDate.ifBlank { "2021" },
                        creator = "Anime Studio",
                        genres = "Anime, Fantasy, Sci-Fi",
                        synopsis = synopsis + if (synopsis.length >= 250) "..." else "",
                        totalProgress = epTotal,
                        thumbnailUrl = posterUrl.ifBlank { null },
                        backdropUrl = posterUrl.ifBlank { null },
                        defaultRating = (ratingRaw / 20.0).toFloat().coerceIn(1.0f, 5.0f),
                        seasonsData = animeSeasons
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun fetchJikanAnime(encodedQuery: String): List<SearchResultItem> {
        val urlStr = "https://api.jikan.moe/v4/anime?q=$encodedQuery&limit=6"
        val jsonStr = MediaHttpClient.get(urlStr) ?: return emptyList()

        return try {
            val data = JSONObject(jsonStr).optJSONArray("data") ?: return emptyList()
            val results = ArrayList<SearchResultItem>(data.length())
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
                val epTotal = if (episodes > 0) episodes else 24
                val animeSeasons = TvSeason.toJsonArray(TvSeason.generateDefaultSeasons(epTotal))

                results.add(
                    SearchResultItem(
                        id = "jikan-ani-$malId",
                        title = title,
                        category = MediaType.ANIME,
                        releaseYear = if (year != "0") year else "2023",
                        creator = "MyAnimeList Studio",
                        genres = "Anime, Fantasy, Action",
                        synopsis = synopsis,
                        totalProgress = epTotal,
                        thumbnailUrl = poster.ifBlank { null },
                        backdropUrl = poster.ifBlank { null },
                        defaultRating = score.toFloat().coerceIn(1.0f, 5.0f),
                        seasonsData = animeSeasons
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun fetchJikanManga(encodedQuery: String): List<SearchResultItem> {
        val urlStr = "https://api.jikan.moe/v4/manga?q=$encodedQuery&limit=6"
        val jsonStr = MediaHttpClient.get(urlStr) ?: return emptyList()

        return try {
            val data = JSONObject(jsonStr).optJSONArray("data") ?: return emptyList()
            val results = ArrayList<SearchResultItem>(data.length())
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
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    // ========================
    // MUSIC PROVIDERS
    // ========================

    suspend fun fetchItunesAlbums(
        encodedQuery: String,
        musicOption: MusicSearchOption
    ): List<SearchResultItem> = supervisorScope {
        val seenIds = mutableSetOf<String>()
        val results = mutableListOf<SearchResultItem>()

        if (musicOption == MusicSearchOption.ALBUM) {
            val albumJson = MediaHttpClient.get("https://itunes.apple.com/search?term=$encodedQuery&entity=album&limit=25")
            if (albumJson != null) {
                parseItunesAlbums(albumJson, seenIds, results)
            }
        } else {
            val artistJson = MediaHttpClient.get("https://itunes.apple.com/search?term=$encodedQuery&entity=musicArtist&limit=3")
            if (artistJson != null) {
                val artistIds = mutableListOf<Long>()
                try {
                    val artistResults = JSONObject(artistJson).optJSONArray("results")
                    if (artistResults != null) {
                        for (i in 0 until artistResults.length()) {
                            val id = artistResults.getJSONObject(i).optLong("artistId", 0L)
                            if (id > 0L) artistIds.add(id)
                        }
                    }
                } catch (_: Exception) {
                    // Ignore malformed artist search
                }

                // Parallel artist discography lookups
                val discographies = artistIds.map { artistId ->
                    async(Dispatchers.IO) {
                        MediaHttpClient.get("https://itunes.apple.com/lookup?id=$artistId&entity=album&limit=25")
                    }
                }.awaitAll()

                discographies.forEach { json ->
                    if (json != null) parseItunesAlbums(json, seenIds, results)
                }
            }
        }

        results
    }

    private fun parseItunesAlbums(
        jsonStr: String,
        seenIds: MutableSet<String>,
        results: MutableList<SearchResultItem>
    ) {
        try {
            val items = JSONObject(jsonStr).optJSONArray("results") ?: return
            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i)
                val wrapperType = item.optString("wrapperType")
                if (wrapperType.isNotEmpty() && wrapperType != "collection") continue

                val collectionType = item.optString("collectionType", "")
                val albumName = item.optString("collectionName", item.optString("trackName", ""))
                if (albumName.isBlank()) continue

                val trackCount = item.optInt("trackCount", 10)
                val collectionId = item.optLong("collectionId", 0L)
                val collectionIdStr = if (collectionId > 0) "$collectionId" else UUID.randomUUID().toString()
                if (!seenIds.add(collectionIdStr)) continue

                val artistName = item.optString("artistName", "Artist")
                val artwork = item.optString("artworkUrl100", "").replace("100x100bb", "600x600bb")
                val genre = item.optString("primaryGenreName", "Music")
                val releaseDate = item.optString("releaseDate", "2023").take(4)
                val copyright = item.optString("copyright", "")

                val titleLower = albumName.lowercase().trim()
                val isSingle = collectionType.equals("Single", ignoreCase = true) ||
                    titleLower.endsWith(" - single") || titleLower.contains("(single)") || trackCount <= 2
                val isEp = collectionType.equals("EP", ignoreCase = true) ||
                    titleLower.contains(" - ep") || titleLower.contains("(ep)") || titleLower.contains("[ep]") ||
                    (trackCount in 3..6 && !isSingle)
                val releaseTypeBadge = when {
                    isEp -> "EP"
                    isSingle -> "Single"
                    titleLower.contains("mixtape") -> "Mixtape"
                    titleLower.contains("collection") || titleLower.contains("compilation") ||
                        titleLower.contains("greatest hits") || titleLower.contains("best of") -> "Collection"
                    titleLower.contains("remix") -> "Remix"
                    else -> "Studio Album (LP)"
                }

                results.add(
                    SearchResultItem(
                        id = "itunes-album-$collectionIdStr",
                        title = albumName,
                        category = MediaType.MUSIC,
                        releaseYear = releaseDate.ifBlank { "2023" },
                        creator = artistName,
                        genres = "$genre, $releaseTypeBadge",
                        synopsis = if (copyright.isNotBlank()) {
                            "$albumName ($releaseTypeBadge) by $artistName. $copyright"
                        } else {
                            "$releaseTypeBadge by $artistName ($releaseDate) containing $trackCount tracks."
                        },
                        totalProgress = if (trackCount > 0) trackCount else if (isEp) 5 else 10,
                        thumbnailUrl = artwork.ifBlank { null },
                        backdropUrl = artwork.ifBlank { null },
                        defaultRating = 4.8f,
                        tracksData = null
                    )
                )
            }
        } catch (_: Exception) {
            // Ignore
        }
    }

    suspend fun fetchDeezerAlbums(
        encodedQuery: String,
        @Suppress("UNUSED_PARAMETER") musicOption: MusicSearchOption
    ): List<SearchResultItem> = supervisorScope {
        val seenIds = mutableSetOf<String>()
        val results = mutableListOf<SearchResultItem>()

        // Run direct album search and artist search concurrently
        val albumSearchDeferred = async(Dispatchers.IO) {
            MediaHttpClient.get("https://api.deezer.com/search/album?q=$encodedQuery&limit=25")
        }
        val artistSearchDeferred = async(Dispatchers.IO) {
            MediaHttpClient.get("https://api.deezer.com/search/artist?q=$encodedQuery&limit=2")
        }

        val albumJson = albumSearchDeferred.await()
        if (albumJson != null) {
            parseDeezerAlbumJson(albumJson, seenIds, results)
        }

        val artistJson = artistSearchDeferred.await()
        if (artistJson != null) {
            val artistIds = mutableListOf<String>()
            try {
                val data = JSONObject(artistJson).optJSONArray("data")
                if (data != null) {
                    for (i in 0 until data.length()) {
                        val artistId = data.getJSONObject(i).optString("id", "")
                        if (artistId.isNotBlank()) artistIds.add(artistId)
                    }
                }
            } catch (_: Exception) {
                // Ignore
            }

            if (artistIds.isNotEmpty()) {
                val deferredAlbums = artistIds.map { artistId ->
                    async(Dispatchers.IO) {
                        MediaHttpClient.get("https://api.deezer.com/artist/$artistId/albums?limit=25")
                    }
                }.awaitAll()

                deferredAlbums.forEach { discJson ->
                    if (discJson != null) parseDeezerAlbumJson(discJson, seenIds, results)
                }
            }
        }

        results
    }

    private fun parseDeezerAlbumJson(
        jsonStr: String,
        seenIds: MutableSet<String>,
        results: MutableList<SearchResultItem>
    ) {
        try {
            val data = JSONObject(jsonStr).optJSONArray("data") ?: return
            for (i in 0 until data.length()) {
                val albumObj = data.getJSONObject(i)
                val recordType = albumObj.optString("record_type", "").lowercase()
                val idStr = albumObj.optString("id", "")
                if (idStr.isBlank() || !seenIds.add(idStr)) continue

                val title = albumObj.optString("title", "")
                if (title.isBlank()) continue

                val nbTracks = albumObj.optInt("nb_tracks", 10)
                val artistName = albumObj.optJSONObject("artist")?.optString("name", "Artist") ?: "Artist"
                val coverUrl = albumObj.optString("cover_big", albumObj.optString("cover_medium", ""))

                val titleLower = title.lowercase().trim()
                val isSingle = recordType == "single" || titleLower.endsWith(" - single") ||
                    titleLower.contains("(single)") || nbTracks <= 2
                val isEp = recordType == "ep" || titleLower.contains(" - ep") ||
                    titleLower.contains("(ep)") || titleLower.contains("[ep]") || (nbTracks in 3..6 && !isSingle)
                val releaseTypeBadge = when {
                    isEp -> "EP"
                    isSingle -> "Single"
                    titleLower.contains("mixtape") -> "Mixtape"
                    recordType == "compile" || titleLower.contains("collection") ||
                        titleLower.contains("compilation") || titleLower.contains("greatest hits") ||
                        titleLower.contains("best of") -> "Collection"
                    titleLower.contains("remix") -> "Remix"
                    else -> "Studio Album (LP)"
                }

                results.add(
                    SearchResultItem(
                        id = "deezer-album-$idStr",
                        title = title,
                        category = MediaType.MUSIC,
                        releaseYear = "2022",
                        creator = artistName,
                        genres = "Music, $releaseTypeBadge",
                        synopsis = "$releaseTypeBadge by $artistName.",
                        totalProgress = if (nbTracks > 0) nbTracks else if (isEp) 5 else 10,
                        thumbnailUrl = coverUrl.ifBlank { null },
                        backdropUrl = coverUrl.ifBlank { null },
                        defaultRating = 4.8f,
                        tracksData = null
                    )
                )
            }
        } catch (_: Exception) {
            // Ignore
        }
    }

    suspend fun fetchMusicBrainzAlbums(
        encodedQuery: String,
        musicOption: MusicSearchOption
    ): List<SearchResultItem> {
        val prefix = when (musicOption) {
            MusicSearchOption.ARTIST -> "artist:"
            MusicSearchOption.ALBUM -> "releasegroup:"
        }
        val rgUrl =
            "https://musicbrainz.org/ws/2/release-group/?query=${prefix}${encodedQuery}%20AND%20(primarytype:album%20OR%20primarytype:ep)&fmt=json&limit=20"
        val jsonStr = MediaHttpClient.get(rgUrl) ?: return emptyList()

        return try {
            val releaseGroups = JSONObject(jsonStr).optJSONArray("release-groups") ?: return emptyList()
            val seenMbids = mutableSetOf<String>()
            val results = ArrayList<SearchResultItem>(releaseGroups.length())

            for (i in 0 until releaseGroups.length()) {
                val rg = releaseGroups.getJSONObject(i)
                val mbid = rg.optString("id")
                if (mbid.isBlank() || !seenMbids.add(mbid)) continue

                val title = rg.optString("title")
                if (title.isBlank()) continue

                val primaryType = rg.optString("primary-type", "Album")
                val firstReleaseDate = rg.optString("first-release-date", "2020").take(4)
                var artistName = "Music Artist"
                val artistCredits = rg.optJSONArray("artist-credit")
                if (artistCredits != null && artistCredits.length() > 0) {
                    val firstCredit = artistCredits.opt(0)
                    artistName = when (firstCredit) {
                        is JSONObject -> firstCredit.optString("name", "Music Artist")
                        is String -> firstCredit
                        else -> "Music Artist"
                    }
                }

                val titleLower = title.lowercase().trim()
                val isSingle = primaryType.equals("Single", ignoreCase = true) ||
                    titleLower.endsWith(" - single") || titleLower.contains("(single)")
                val isEp = primaryType.equals("EP", ignoreCase = true) ||
                    titleLower.contains(" ep") || titleLower.contains("(ep)") || titleLower.contains("[ep]")
                val releaseTypeBadge = when {
                    isEp -> "EP"
                    isSingle -> "Single"
                    titleLower.contains("mixtape") -> "Mixtape"
                    titleLower.contains("compilation") || titleLower.contains("collection") ||
                        titleLower.contains("greatest hits") -> "Collection"
                    titleLower.contains("remix") -> "Remix"
                    else -> "Studio Album (LP)"
                }
                val trackCount = if (isSingle) 1 else if (isEp) 5 else 10
                val coverUrl = "https://coverartarchive.org/release-group/$mbid/front-500"

                results.add(
                    SearchResultItem(
                        id = "mb-$mbid",
                        title = title,
                        category = MediaType.MUSIC,
                        releaseYear = firstReleaseDate.ifBlank { "2020" },
                        creator = artistName,
                        genres = releaseTypeBadge,
                        synopsis = "$releaseTypeBadge by $artistName ($firstReleaseDate).",
                        totalProgress = trackCount,
                        thumbnailUrl = coverUrl,
                        backdropUrl = coverUrl,
                        defaultRating = 4.8f,
                        tracksData = null
                    )
                )
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    // ========================
    // LAZY ALBUM TRACKLISTS
    // ========================

    suspend fun fetchAlbumTracks(item: SearchResultItem): String? {
        val id = item.id
        if (id.startsWith("mb-")) {
            val mbid = id.substringAfter("mb-")
            return fetchMusicBrainzReleaseGroupTracks(mbid, item.title, item.creator ?: "")
        }
        if (id.startsWith("itunes-album-")) {
            val collectionId = id.substringAfter("itunes-album-").toLongOrNull() ?: return null
            return fetchItunesAlbumTracks(collectionId)
        }
        if (id.startsWith("deezer-album-")) {
            val albumId = id.substringAfter("deezer-album-")
            return fetchDeezerAlbumTracks(albumId)
        }
        return null
    }

    suspend fun fetchItunesAlbumTracks(collectionId: Long): String? {
        if (collectionId <= 0L) return null
        return try {
            val jsonStr = MediaHttpClient.get("https://itunes.apple.com/lookup?id=$collectionId&entity=song") ?: return null
            val results = JSONObject(jsonStr).optJSONArray("results") ?: return null
            val tracks = mutableListOf<AlbumTrack>()
            for (i in 0 until results.length()) {
                val item = results.getJSONObject(i)
                if (item.optString("wrapperType") == "track") {
                    val tName = item.optString("trackName")
                    if (tName.isNotBlank()) {
                        val tNum = item.optInt("trackNumber", tracks.size + 1)
                        val millis = item.optLong("trackTimeMillis", 0L)
                        val durationStr = formatMillis(millis)
                        val previewUrl = item.optString("previewUrl", "").ifBlank { null }
                        tracks.add(AlbumTrack(trackNumber = tNum, title = tName, duration = durationStr, previewUrl = previewUrl))
                    }
                }
            }
            if (tracks.isNotEmpty()) AlbumTrack.toJsonArray(tracks) else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchDeezerAlbumTracks(albumId: String): String? {
        if (albumId.isBlank()) return null
        return try {
            val jsonStr = MediaHttpClient.get("https://api.deezer.com/album/$albumId/tracks") ?: return null
            val data = JSONObject(jsonStr).optJSONArray("data") ?: return null
            val tracks = mutableListOf<AlbumTrack>()
            for (i in 0 until data.length()) {
                val item = data.getJSONObject(i)
                val tName = item.optString("title")
                if (tName.isNotBlank()) {
                    val tNum = item.optInt("track_position", i + 1)
                    val secsTotal = item.optInt("duration", 0)
                    val durationStr = if (secsTotal > 0) {
                        val mins = secsTotal / 60
                        val secs = secsTotal % 60
                        "$mins:${if (secs < 10) "0$secs" else "$secs"}"
                    } else null
                    tracks.add(AlbumTrack(trackNumber = tNum, title = tName, duration = durationStr))
                }
            }
            if (tracks.isNotEmpty()) AlbumTrack.toJsonArray(tracks) else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchMusicBrainzReleaseGroupTracks(
        mbid: String,
        albumTitle: String,
        artistName: String
    ): String? {
        if (mbid.isBlank()) return null
        try {
            val urlStr = "https://musicbrainz.org/ws/2/release?release-group=$mbid&inc=recordings&fmt=json&limit=1"
            val jsonStr = MediaHttpClient.get(urlStr)
            if (jsonStr != null) {
                val releases = JSONObject(jsonStr).optJSONArray("releases")
                if (releases != null && releases.length() > 0) {
                    val media = releases.getJSONObject(0).optJSONArray("media")
                    if (media != null && media.length() > 0) {
                        val tracksList = mutableListOf<AlbumTrack>()
                        for (mIdx in 0 until media.length()) {
                            val tracks = media.getJSONObject(mIdx).optJSONArray("tracks") ?: continue
                            for (tIdx in 0 until tracks.length()) {
                                val tObj = tracks.getJSONObject(tIdx)
                                val tTitle = tObj.optString("title")
                                if (tTitle.isNotBlank()) {
                                    val tNum = tObj.optString("number").toIntOrNull() ?: (tracksList.size + 1)
                                    val durationStr = formatMillis(tObj.optLong("length", 0L))
                                    tracksList.add(AlbumTrack(trackNumber = tNum, title = tTitle, duration = durationStr))
                                }
                            }
                        }
                        if (tracksList.isNotEmpty()) return AlbumTrack.toJsonArray(tracksList)
                    }
                }
            }
        } catch (_: Exception) {
            // Fall back to iTunes
        }

        return try {
            val searchQuery = URLEncoder.encode("$artistName $albumTitle", "UTF-8")
            val itunesJson = MediaHttpClient.get("https://itunes.apple.com/search?term=$searchQuery&entity=album&limit=1")
                ?: return null
            val results = JSONObject(itunesJson).optJSONArray("results")
            if (results != null && results.length() > 0) {
                val collectionId = results.getJSONObject(0).optLong("collectionId", 0L)
                if (collectionId > 0L) fetchItunesAlbumTracks(collectionId) else null
            } else null
        } catch (_: Exception) {
            null
        }
    }

    private fun formatMillis(millis: Long): String? {
        if (millis <= 0L) return null
        val secs = (millis / 1000) % 60
        val mins = (millis / 1000) / 60
        return "$mins:${if (secs < 10) "0$secs" else "$secs"}"
    }
}
