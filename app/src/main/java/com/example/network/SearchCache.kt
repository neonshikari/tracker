package com.example.network

import com.example.data.MediaType
import com.example.data.MusicSearchOption
import com.example.data.SearchResultItem

internal data class SearchCacheKey(
    val category: MediaType,
    val normalizedQuery: String,
    val musicOption: MusicSearchOption
)

/**
 * Thread-safe bounded in-memory LRU cache with TTL expiration for media search results.
 */
internal class SearchCache(
    private val maxEntries: Int = 50,
    private val ttlMillis: Long = 5 * 60 * 1000L,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    private data class CacheEntry(
        val results: List<SearchResultItem>,
        val timestampMillis: Long
    )

    private val map = object : LinkedHashMap<SearchCacheKey, CacheEntry>(maxEntries + 1, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<SearchCacheKey, CacheEntry>?): Boolean {
            return size > maxEntries
        }
    }

    @Synchronized
    fun get(key: SearchCacheKey): List<SearchResultItem>? {
        val entry = map[key] ?: return null
        if (clock() - entry.timestampMillis > ttlMillis) {
            map.remove(key)
            return null
        }
        return entry.results
    }

    @Synchronized
    fun put(key: SearchCacheKey, results: List<SearchResultItem>) {
        map[key] = CacheEntry(results = results, timestampMillis = clock())
    }

    @Synchronized
    fun clear() {
        map.clear()
    }
}

/**
 * Shared pre-compiled regexes and relevancy/tier ranking engine for search results.
 */
internal object SearchRanking {
    val YEAR_REGEX = "\\b(19[89]\\d|20[0-2]\\d)\\b".toRegex()
    val HTML_TAG_REGEX = "<[^>]*>".toRegex()
    val WHITESPACE_REGEX = "\\s+".toRegex()
    val WIKI_DEV_REGEX =
        "(?:developed by|developed and published by|created by)\\s+([A-Za-z0-9\\s&]+?)(?:\\s+and|\\s+for|\\s+in|\\.|,)"
            .toRegex(RegexOption.IGNORE_CASE)

    fun stripHtml(input: String): String = input.replace(HTML_TAG_REGEX, "")

    fun deduplicateAndRank(items: List<SearchResultItem>, query: String): List<SearchResultItem> {
        val trimmed = query.trim()
        val combined = items.distinctBy { "${it.category}-${it.title.lowercase().trim()}" }

        return combined.sortedWith(
            Comparator { item1, item2 ->
                val isMusic1 = item1.category == MediaType.MUSIC
                val isMusic2 = item2.category == MediaType.MUSIC

                if (isMusic1 && isMusic2) {
                    val tier1 = getMusicReleaseTier(item1)
                    val tier2 = getMusicReleaseTier(item2)

                    val exact1 = item1.title.equals(trimmed, ignoreCase = true)
                    val exact2 = item2.title.equals(trimmed, ignoreCase = true)
                    if (exact1 != exact2) {
                        return@Comparator if (exact1) -1 else 1
                    }

                    // Sort by Release Tier: LPs (0) -> EPs (1) -> Singles/Mixtapes/Collections/Remixes (2)
                    if (tier1 != tier2) {
                        return@Comparator tier1.compareTo(tier2)
                    }
                }

                val score1 = calculateRelevancyAndPopularityScore(item1, trimmed)
                val score2 = calculateRelevancyAndPopularityScore(item2, trimmed)
                score2.compareTo(score1)
            }
        )
    }

    /**
     * Classifies music release into tier:
     * 0 -> LPs (Full Studio Albums)
     * 1 -> EPs
     * 2 -> Singles, Mixtapes, Collections/Compilations, Remixes, Live Albums
     */
    fun getMusicReleaseTier(item: SearchResultItem): Int {
        if (item.category != MediaType.MUSIC) return 0

        val titleLower = item.title.lowercase().trim()
        val synopsisLower = item.synopsis?.lowercase() ?: ""
        val genresLower = item.genres?.lowercase() ?: ""
        val tracks = item.totalProgress

        val isEpExplicit = titleLower.contains(" ep") ||
            titleLower.contains("(ep)") ||
            titleLower.contains("[ep]") ||
            titleLower.endsWith(" ep") ||
            synopsisLower.contains("ep by") ||
            synopsisLower.contains("extended play") ||
            genresLower.equals("ep", ignoreCase = true) ||
            genresLower.contains("ep,") ||
            genresLower.contains("ep")

        val isTier2 = titleLower.contains("single") ||
            titleLower.contains("remix") ||
            titleLower.contains(" mix") ||
            titleLower.contains("mixtape") ||
            titleLower.contains("collection") ||
            titleLower.contains("compilation") ||
            titleLower.contains("greatest hits") ||
            titleLower.contains("best of") ||
            titleLower.contains("live at") ||
            titleLower.contains("live in") ||
            titleLower.contains("anthology") ||
            synopsisLower.contains("single") ||
            synopsisLower.contains("remix") ||
            synopsisLower.contains("mixtape") ||
            synopsisLower.contains("compilation") ||
            genresLower.contains("single") ||
            genresLower.contains("remix") ||
            genresLower.contains("mixtape") ||
            genresLower.contains("collection") ||
            tracks <= 2

        if (isTier2 && !isEpExplicit) return 2
        if (isEpExplicit || tracks in 3..6) return 1
        return 0
    }

    fun calculateRelevancyAndPopularityScore(item: SearchResultItem, query: String): Double {
        val q = query.lowercase().trim()
        val titleLower = item.title.lowercase().trim()
        var score = 0.0

        when {
            titleLower == q -> score += 2000.0
            titleLower.startsWith(q) -> score += 1000.0
            titleLower.contains(q) -> score += 500.0
        }

        val qWords = q.split(WHITESPACE_REGEX).filter { it.isNotBlank() }
        var wordsMatched = 0
        for (word in qWords) {
            if (word.length >= 2 && titleLower.contains(word)) {
                wordsMatched++
                score += 80.0
            }
        }
        if (qWords.isNotEmpty() && wordsMatched == qWords.size) {
            score += 250.0
        }

        val creatorLower = item.creator?.lowercase()?.trim() ?: ""
        when {
            creatorLower == q -> score += 2000.0
            creatorLower.startsWith(q) -> score += 1000.0
            creatorLower.contains(q) -> score += 600.0
            else -> {
                var creatorWordsMatched = 0
                for (word in qWords) {
                    if (word.length >= 2 && creatorLower.contains(word)) {
                        creatorWordsMatched++
                        score += 60.0
                    }
                }
                if (qWords.isNotEmpty() && creatorWordsMatched == qWords.size) {
                    score += 300.0
                }
            }
        }

        val genreLower = item.genres?.lowercase()?.trim() ?: ""
        if (genreLower.contains(q)) {
            score += 150.0
        }

        val synopsisLower = item.synopsis?.lowercase()?.trim() ?: ""
        if (synopsisLower.contains(q)) {
            score += 40.0
        }

        score += (item.defaultRating ?: 4.0f) * 20.0

        val year = item.releaseYear?.toIntOrNull() ?: 2000
        if (year in 1900..2028) {
            score += (year - 1900) * 0.1
        }

        if (!item.thumbnailUrl.isNullOrBlank()) {
            score += 50.0
        }

        return score
    }
}
