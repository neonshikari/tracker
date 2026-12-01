package com.example.network

import com.example.data.MediaType
import com.example.data.MusicSearchOption
import com.example.data.SearchResultItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.net.URLEncoder

/**
 * Enterprise-grade concurrent media search engine.
 * - Executes all category providers in parallel with supervisorScope fault isolation & per-provider timeouts.
 * - Uses shared connection-pooled OkHttpClient with cooperative coroutine cancellation.
 * - Caches ranked results in a bounded LRU TTL cache.
 * - Enforces single-category search (All-Categories search removed).
 * - Lazy-loads heavy sub-resources (TV seasons & Music tracklists) on demand.
 */
class MediaSearchEngine {

    private val searchCache = SearchCache(maxEntries = 50, ttlMillis = 5 * 60 * 1000L)

    companion object {
        private const val PROVIDER_TIMEOUT_MS = 5_500L
    }

    suspend fun search(
        query: String,
        category: MediaType,
        musicOption: MusicSearchOption = MusicSearchOption.ALBUM
    ): List<SearchResultItem> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return@withContext emptyList()
        }

        val effectiveMusicOption = if (category == MediaType.MUSIC) musicOption else MusicSearchOption.ALBUM
        val cacheKey = SearchCacheKey(
            category = category,
            normalizedQuery = trimmed.lowercase(),
            musicOption = effectiveMusicOption
        )
        searchCache.get(cacheKey)?.let { cached ->
            return@withContext cached
        }

        val encoded = try {
            URLEncoder.encode(trimmed, "UTF-8")
        } catch (_: Exception) {
            trimmed
        }

        val apiResults = when (category) {
            MediaType.MOVIE -> {
                val primary = runProvidersConcurrently(
                    { MovieTvProviders.fetchTmdbMovies(encoded) },
                    { MovieTvProviders.fetchOmdbMovies(encoded) },
                    { MovieTvProviders.fetchItunesMovies(encoded) }
                )
                primary.ifEmpty {
                    runProviderSafely { MovieTvProviders.fetchWikipediaMoviesFallback(encoded) }
                }
            }
            MediaType.TV_SHOW -> runProvidersConcurrently(
                { MovieTvProviders.fetchTmdbTvShows(encoded) },
                { MovieTvProviders.fetchTVMazeShows(encoded) },
                { MovieTvProviders.fetchItunesTvShows(encoded) }
            )
            MediaType.GAME -> runProvidersConcurrently(
                { GameComicBookProviders.fetchWikipediaGames(encoded) },
                { GameComicBookProviders.fetchSteamGames(encoded) },
                { GameComicBookProviders.fetchIgdbGames(trimmed) },
                { GameComicBookProviders.fetchCheapSharkGames(encoded) }
            )
            MediaType.BOOK -> runProvidersConcurrently(
                { GameComicBookProviders.fetchGoogleBooks(encoded) },
                { GameComicBookProviders.fetchOpenLibraryBooks(encoded) },
                { GameComicBookProviders.fetchHardcoverBooks(trimmed) }
            )
            MediaType.COMIC -> runProvidersConcurrently(
                { GameComicBookProviders.fetchComicVineComics(encoded) },
                { GameComicBookProviders.fetchGoogleBooksComics(encoded) },
                { GameComicBookProviders.fetchOpenLibraryComics(encoded) }
            )
            MediaType.MANGA -> runProvidersConcurrently(
                { AnimeMangaMusicProviders.fetchAniList(trimmed, "MANGA") },
                { AnimeMangaMusicProviders.fetchKitsuManga(encoded) },
                { AnimeMangaMusicProviders.fetchJikanManga(encoded) }
            )
            MediaType.ANIME -> runProvidersConcurrently(
                { AnimeMangaMusicProviders.fetchAniList(trimmed, "ANIME") },
                { AnimeMangaMusicProviders.fetchKitsuAnime(encoded) },
                { AnimeMangaMusicProviders.fetchJikanAnime(encoded) }
            )
            MediaType.MUSIC -> runProvidersConcurrently(
                { AnimeMangaMusicProviders.fetchItunesAlbums(encoded, effectiveMusicOption) },
                { AnimeMangaMusicProviders.fetchDeezerAlbums(encoded, effectiveMusicOption) },
                { AnimeMangaMusicProviders.fetchMusicBrainzAlbums(encoded, effectiveMusicOption) }
            )
        }

        val catalogMatches = MediaCatalog.search(trimmed, category)
        val filteredApi = apiResults.filter { it.category == category }
        val ranked = SearchRanking.deduplicateAndRank(filteredApi + catalogMatches, trimmed)

        if (ranked.isNotEmpty()) {
            searchCache.put(cacheKey, ranked)
        }
        ranked
    }

    private suspend fun runProvidersConcurrently(
        vararg providers: suspend () -> List<SearchResultItem>
    ): List<SearchResultItem> = supervisorScope {
        providers.map { provider ->
            async(Dispatchers.IO) {
                runProviderSafely(provider)
            }
        }.awaitAll().flatten()
    }

    private suspend fun runProviderSafely(
        provider: suspend () -> List<SearchResultItem>
    ): List<SearchResultItem> {
        return try {
            withTimeoutOrNull(PROVIDER_TIMEOUT_MS) {
                provider()
            } ?: emptyList()
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun fetchAlbumTracks(item: SearchResultItem): String? = withContext(Dispatchers.IO) {
        AnimeMangaMusicProviders.fetchAlbumTracks(item)
    }

    suspend fun fetchTvSeasons(item: SearchResultItem): Pair<Int, String?>? = withContext(Dispatchers.IO) {
        MovieTvProviders.fetchTvSeasons(item)
    }
}
