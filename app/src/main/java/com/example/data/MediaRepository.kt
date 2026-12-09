package com.example.data

import com.example.network.MediaSearchEngine
import kotlinx.coroutines.flow.Flow

class MediaRepository(
    private val mediaDao: MediaDao,
    private val searchEngine: MediaSearchEngine = MediaSearchEngine()
) {

    val allMedia: Flow<List<MediaItem>> = mediaDao.getAllMedia()
    val inProgressMedia: Flow<List<MediaItem>> = mediaDao.getInProgressMedia()
    val favoriteMedia: Flow<List<MediaItem>> = mediaDao.getFavoriteMedia()

    fun getMediaById(id: String): Flow<MediaItem?> {
        return mediaDao.getMediaById(id)
    }

    suspend fun insertMedia(item: MediaItem) {
        mediaDao.insertMedia(item.copy(lastUpdated = System.currentTimeMillis()))
    }

    suspend fun insertMediaList(items: List<MediaItem>) {
        val now = System.currentTimeMillis()
        val updated = items.map { it.copy(lastUpdated = now) }
        mediaDao.insertMediaList(updated)
    }

    /**
     * Merges imported items with existing library entries (matching by ID first,
     * then by normalized category + title), returning Pair(addedCount, updatedCount).
     */
    suspend fun upsertImportedMedia(items: List<MediaItem>): Pair<Int, Int> {
        if (items.isEmpty()) return 0 to 0
        val existing = mediaDao.getAllMediaDirect()
        val (resolved, counts) = mergeImportedItems(items, existing)
        mediaDao.insertMediaList(resolved)
        return counts
    }

    companion object {
        fun previewUpsertCounts(
            incoming: List<MediaItem>,
            existing: List<MediaItem>
        ): Pair<Int, Int> {
            return mergeImportedItems(incoming, existing).second
        }

        fun mergeImportedItems(
            incoming: List<MediaItem>,
            existing: List<MediaItem>,
            now: Long = System.currentTimeMillis()
        ): Pair<List<MediaItem>, Pair<Int, Int>> {
            val byId = existing.associateBy { it.id }.toMutableMap()
            val byTitleCat = existing.associateBy {
                CsvHelper.normalizedTitleCategoryKey(it.category, it.title)
            }.toMutableMap()
            val originalExistingIds = existing.mapTo(HashSet()) { it.id }
            val updatedExistingIds = HashSet<String>()
            val addedBatchIds = HashSet<String>()
            val resolvedMap = LinkedHashMap<String, MediaItem>()

            for (item in incoming) {
                val titleCatKey = CsvHelper.normalizedTitleCategoryKey(item.category, item.title)
                val match = byId[item.id] ?: byTitleCat[titleCatKey]
                val finalItem = if (match != null) {
                    val preservedAddedDate = if (match.addedDate > 0L) match.addedDate else item.addedDate
                    item.copy(
                        id = match.id,
                        addedDate = preservedAddedDate,
                        lastUpdated = now
                    )
                } else {
                    item.copy(lastUpdated = now)
                }

                if (finalItem.id in originalExistingIds) {
                    updatedExistingIds.add(finalItem.id)
                } else {
                    addedBatchIds.add(finalItem.id)
                }

                byId[finalItem.id] = finalItem
                byTitleCat[CsvHelper.normalizedTitleCategoryKey(finalItem.category, finalItem.title)] = finalItem
                resolvedMap[finalItem.id] = finalItem
            }

            return resolvedMap.values.toList() to (addedBatchIds.size to updatedExistingIds.size)
        }
    }

    suspend fun updateMedia(item: MediaItem) {
        mediaDao.updateMedia(item.copy(lastUpdated = System.currentTimeMillis()))
    }

    suspend fun deleteMedia(id: String) {
        mediaDao.deleteMediaById(id)
    }

    suspend fun deleteAllMedia() {
        mediaDao.deleteAllMedia()
    }

    suspend fun toggleFavorite(id: String) {
        val current = mediaDao.getMediaByIdDirect(id) ?: return
        mediaDao.updateMedia(
            current.copy(
                isFavorite = !current.isFavorite,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun incrementProgress(id: String, amount: Int = 1) {
        val current = mediaDao.getMediaByIdDirect(id) ?: return
        val newProgress = (current.progress + amount).let {
            if (current.totalProgress > 0) it.coerceAtMost(current.totalProgress) else it.coerceAtLeast(0)
        }
        val autoStatus = if (current.totalProgress > 0 && newProgress >= current.totalProgress) {
            MediaStatus.COMPLETED
        } else if (newProgress > 0 && current.status == MediaStatus.PLAN_TO_WATCH) {
            MediaStatus.IN_PROGRESS
        } else {
            current.status
        }

        mediaDao.updateMedia(
            current.copy(
                progress = newProgress,
                status = autoStatus,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun decrementProgress(id: String, amount: Int = 1) {
        val current = mediaDao.getMediaByIdDirect(id) ?: return
        val newProgress = (current.progress - amount).coerceAtLeast(0)
        mediaDao.updateMedia(
            current.copy(
                progress = newProgress,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateSeasonEpisodeProgress(id: String, targetSeasonNumber: Int, targetEpisodeInSeason: Int) {
        val current = mediaDao.getMediaByIdDirect(id) ?: return
        val seasons = current.getSeasons()
        val calculatedProgress = TvSeason.calculateProgressFor(seasons, targetSeasonNumber, targetEpisodeInSeason)
        val maxEpisodes = if (current.totalProgress > 0) current.totalProgress else seasons.sumOf { it.episodeCount }
        val newProgress = calculatedProgress.coerceAtMost(if (maxEpisodes > 0) maxEpisodes else calculatedProgress)

        val autoStatus = if (maxEpisodes > 0 && newProgress >= maxEpisodes) {
            MediaStatus.COMPLETED
        } else if (newProgress > 0 && current.status == MediaStatus.PLAN_TO_WATCH) {
            MediaStatus.IN_PROGRESS
        } else {
            current.status
        }

        mediaDao.updateMedia(
            current.copy(
                progress = newProgress,
                status = autoStatus,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun completeSeason(id: String, seasonNumber: Int) {
        val current = mediaDao.getMediaByIdDirect(id) ?: return
        val seasons = current.getSeasons()
        val targetSeason = seasons.find { it.seasonNumber == seasonNumber } ?: return
        // Mark all episodes up through this season as completed
        val calculatedProgress = TvSeason.calculateProgressFor(seasons, seasonNumber, targetSeason.episodeCount)
        val maxEpisodes = if (current.totalProgress > 0) current.totalProgress else seasons.sumOf { it.episodeCount }
        val newProgress = calculatedProgress.coerceAtMost(if (maxEpisodes > 0) maxEpisodes else calculatedProgress)

        val autoStatus = if (maxEpisodes > 0 && newProgress >= maxEpisodes) {
            MediaStatus.COMPLETED
        } else if (newProgress > 0 && current.status == MediaStatus.PLAN_TO_WATCH) {
            MediaStatus.IN_PROGRESS
        } else {
            current.status
        }

        mediaDao.updateMedia(
            current.copy(
                progress = newProgress,
                status = autoStatus,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun resetSeason(id: String, seasonNumber: Int) {
        val current = mediaDao.getMediaByIdDirect(id) ?: return
        val seasons = current.getSeasons()
        // Reset progress to the start of this season (end of previous season)
        val prevSeasonNumber = seasonNumber - 1
        val prevSeason = seasons.find { it.seasonNumber == prevSeasonNumber }
        val calculatedProgress = if (prevSeasonNumber > 0 && prevSeason != null) {
            TvSeason.calculateProgressFor(seasons, prevSeasonNumber, prevSeason.episodeCount)
        } else {
            0
        }

        mediaDao.updateMedia(
            current.copy(
                progress = calculatedProgress,
                status = if (calculatedProgress == 0) MediaStatus.PLAN_TO_WATCH else MediaStatus.IN_PROGRESS,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateStatus(id: String, newStatus: MediaStatus) {
        val current = mediaDao.getMediaByIdDirect(id) ?: return
        var newProgress = current.progress
        var newTotalProgress = current.totalProgress
        var newTimesWatched = current.timesWatched
        if (newStatus == MediaStatus.COMPLETED) {
            val seasons = current.getSeasons()
            val seasonTotalEps = if (seasons.isNotEmpty()) seasons.sumOf { it.episodeCount } else 0
            val effectiveTotal = if (seasonTotalEps > 0) seasonTotalEps else current.totalProgress
            if (effectiveTotal > 0) {
                newProgress = effectiveTotal
                newTotalProgress = effectiveTotal
            }
            if (newTimesWatched == 0) {
                newTimesWatched = 1
            }
        }
        mediaDao.updateMedia(
            current.copy(
                status = newStatus,
                progress = newProgress,
                totalProgress = newTotalProgress,
                timesWatched = newTimesWatched,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun incrementTimesWatched(id: String, amount: Int = 1) {
        val current = mediaDao.getMediaByIdDirect(id) ?: return
        val newCount = (current.timesWatched + amount).coerceAtLeast(0)
        val newStatus = if (newCount > 0 && current.status == MediaStatus.PLAN_TO_WATCH) {
            MediaStatus.COMPLETED
        } else {
            current.status
        }
        mediaDao.updateMedia(
            current.copy(
                timesWatched = newCount,
                status = newStatus,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun decrementTimesWatched(id: String, amount: Int = 1) {
        val current = mediaDao.getMediaByIdDirect(id) ?: return
        val newCount = (current.timesWatched - amount).coerceAtLeast(0)
        mediaDao.updateMedia(
            current.copy(
                timesWatched = newCount,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateTimesWatched(id: String, count: Int) {
        val current = mediaDao.getMediaByIdDirect(id) ?: return
        val newCount = count.coerceAtLeast(0)
        mediaDao.updateMedia(
            current.copy(
                timesWatched = newCount,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateRating(id: String, newRating: Float) {
        val current = mediaDao.getMediaByIdDirect(id) ?: return
        mediaDao.updateMedia(
            current.copy(
                rating = newRating,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateNotes(id: String, notes: String) {
        val current = mediaDao.getMediaByIdDirect(id) ?: return
        mediaDao.updateMedia(
            current.copy(
                notes = notes,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleTrackFavorite(id: String, trackNumber: Int) {
        val current = mediaDao.getMediaByIdDirect(id) ?: return
        val tracks = current.getTracks().toMutableList()
        val index = tracks.indexOfFirst { it.trackNumber == trackNumber }
        if (index != -1) {
            val track = tracks[index]
            tracks[index] = track.copy(isFavorite = !track.isFavorite)
            val updatedJson = AlbumTrack.toJsonArray(tracks)
            mediaDao.updateMedia(
                current.copy(
                    tracksData = updatedJson,
                    lastUpdated = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun updateAlbumTracks(id: String, tracks: List<AlbumTrack>) {
        val current = mediaDao.getMediaByIdDirect(id) ?: return
        val updatedJson = AlbumTrack.toJsonArray(tracks)
        val total = tracks.size
        mediaDao.updateMedia(
            current.copy(
                tracksData = updatedJson,
                totalProgress = if (total > 0) total else current.totalProgress,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun fetchAlbumTracks(item: SearchResultItem): String? {
        return searchEngine.fetchAlbumTracks(item)
    }

    suspend fun fetchTvSeasons(item: SearchResultItem): Pair<Int, String?>? {
        return searchEngine.fetchTvSeasons(item)
    }

    suspend fun searchInternetCatalog(
        query: String,
        category: MediaType,
        musicOption: MusicSearchOption = MusicSearchOption.ALBUM
    ): List<SearchResultItem> {
        return searchEngine.search(query, category, musicOption)
    }
}
