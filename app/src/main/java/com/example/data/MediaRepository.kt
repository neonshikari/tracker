package com.example.data

import com.example.network.MediaSearchEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class MediaRepository(private val mediaDao: MediaDao) {

    private val searchEngine = MediaSearchEngine()

    val allMedia: Flow<List<MediaItem>> = mediaDao.getAllMedia()
    val inProgressMedia: Flow<List<MediaItem>> = mediaDao.getInProgressMedia()
    val favoriteMedia: Flow<List<MediaItem>> = mediaDao.getFavoriteMedia()

    fun getMediaByCategory(category: MediaType): Flow<List<MediaItem>> {
        return mediaDao.getMediaByCategory(category)
    }

    fun getMediaByStatus(status: MediaStatus): Flow<List<MediaItem>> {
        return mediaDao.getMediaByStatus(status)
    }

    fun getMediaByCategoryAndStatus(category: MediaType, status: MediaStatus): Flow<List<MediaItem>> {
        return mediaDao.getMediaByCategoryAndStatus(category, status)
    }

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

    suspend fun searchInternetCatalog(query: String, category: MediaType? = null, musicOption: MusicSearchOption = MusicSearchOption.ALBUM): List<SearchResultItem> {
        return searchEngine.search(query, category, musicOption)
    }

    fun getPopularRecommendations(): List<SearchResultItem> {
        return searchEngine.getPopularRecommendations()
    }
}
