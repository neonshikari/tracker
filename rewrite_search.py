import re

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    content = f.read()

# I will find the start of `suspend fun search` and the start of `private fun getMusicReleaseTier`
# and replace everything in between.
start_idx = content.find("suspend fun search(query: String, filterCategory: MediaType? = null")
end_idx = content.find("    private fun getMusicReleaseTier(item: SearchResultItem): Int {")

if start_idx == -1 or end_idx == -1:
    print("Could not find boundaries!")
    exit(1)

# Back up to the comment `/**` before getMusicReleaseTier
end_idx = content.rfind("    /**", start_idx, end_idx)

new_search = """    suspend fun search(query: String, filterCategory: MediaType? = null, musicOption: com.example.data.MusicSearchOption = com.example.data.MusicSearchOption.ANY): List<SearchResultItem> = withContext(Dispatchers.IO) {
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
                fetchItunesAlbums(encoded, trimmed, apiResults, musicOption)
                fetchDeezerAlbums(encoded, apiResults, musicOption)
                fetchMusicBrainzAlbums(encoded, trimmed, apiResults, musicOption)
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
                fetchMusicBrainzAlbums(encoded, trimmed, apiResults, musicOption)
                fetchItunesAlbums(encoded, trimmed, apiResults, musicOption)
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

        val combined = (filteredApi + catalogMatches)
            .distinctBy { "${it.category}-${it.title.lowercase().trim()}" }

        // Sort results by artist release tier & relevancy across all media types
        val sortedResults = combined.sortedWith(
            Comparator { item1, item2 ->
                val isMusic1 = item1.category == MediaType.MUSIC
                val isMusic2 = item2.category == MediaType.MUSIC

                if (isMusic1 && isMusic2) {
                    val tier1 = getMusicReleaseTier(item1)
                    val tier2 = getMusicReleaseTier(item2)

                    // Check exact title match first if user typed a specific album title
                    val exact1 = item1.title.equals(trimmed, ignoreCase = true)
                    val exact2 = item2.title.equals(trimmed, ignoreCase = true)

                    if (exact1 != exact2) {
                        return@Comparator if (exact1) -1 else 1
                    }

                    // Sort by Release Tier: LPs (0) -> EPs (1) -> Singles, Mixtapes, Collections, Remixes (2)
                    if (tier1 != tier2) {
                        return@Comparator tier1.compareTo(tier2)
                    }
                }

                val score1 = calculateRelevancyAndPopularityScore(item1, trimmed)
                val score2 = calculateRelevancyAndPopularityScore(item2, trimmed)
                score2.compareTo(score1)
            }
        )

        return@withContext sortedResults
    }

"""

content = content[:start_idx] + new_search + content[end_idx:]

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "w") as f:
    f.write(content)
