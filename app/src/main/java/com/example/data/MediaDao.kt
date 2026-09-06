package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDao {
    @Query("SELECT * FROM media_items ORDER BY lastUpdated DESC")
    fun getAllMedia(): Flow<List<MediaItem>>

    @Query("SELECT * FROM media_items WHERE category = :category ORDER BY lastUpdated DESC")
    fun getMediaByCategory(category: MediaType): Flow<List<MediaItem>>

    @Query("SELECT * FROM media_items WHERE status = :status ORDER BY lastUpdated DESC")
    fun getMediaByStatus(status: MediaStatus): Flow<List<MediaItem>>

    @Query("SELECT * FROM media_items WHERE category = :category AND status = :status ORDER BY lastUpdated DESC")
    fun getMediaByCategoryAndStatus(category: MediaType, status: MediaStatus): Flow<List<MediaItem>>

    @Query("SELECT * FROM media_items WHERE isFavorite = 1 ORDER BY lastUpdated DESC")
    fun getFavoriteMedia(): Flow<List<MediaItem>>

    @Query("SELECT * FROM media_items WHERE status = 'IN_PROGRESS' ORDER BY lastUpdated DESC")
    fun getInProgressMedia(): Flow<List<MediaItem>>

    @Query("SELECT * FROM media_items WHERE id = :id LIMIT 1")
    fun getMediaById(id: String): Flow<MediaItem?>

    @Query("SELECT * FROM media_items WHERE id = :id LIMIT 1")
    suspend fun getMediaByIdDirect(id: String): MediaItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(item: MediaItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMediaList(items: List<MediaItem>)

    @Update
    suspend fun updateMedia(item: MediaItem)

    @Query("DELETE FROM media_items WHERE id = :id")
    suspend fun deleteMediaById(id: String)

    @Query("DELETE FROM media_items")
    suspend fun deleteAllMedia()

    @Query("SELECT * FROM media_items WHERE title LIKE :searchQuery OR creator LIKE :searchQuery ORDER BY lastUpdated DESC")
    fun searchLocalMediaInternal(searchQuery: String): Flow<List<MediaItem>>

    fun searchLocalMedia(query: String): Flow<List<MediaItem>> {
        return searchLocalMediaInternal("%$query%")
    }
}
