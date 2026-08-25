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

    suspend fun updateStatus(id: String, newStatus: MediaStatus) {
        val current = mediaDao.getMediaByIdDirect(id) ?: return
        var newProgress = current.progress
        if (newStatus == MediaStatus.COMPLETED && current.totalProgress > 0) {
            newProgress = current.totalProgress
        }
        mediaDao.updateMedia(
            current.copy(
                status = newStatus,
                progress = newProgress,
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

    suspend fun searchInternetCatalog(query: String, category: MediaType? = null): List<SearchResultItem> {
        return searchEngine.search(query, category)
    }

    fun getPopularRecommendations(): List<SearchResultItem> {
        return searchEngine.getPopularRecommendations()
    }
}
