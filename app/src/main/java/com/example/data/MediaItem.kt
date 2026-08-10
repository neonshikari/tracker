package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "media_items")
data class MediaItem(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val originalTitle: String? = null,
    val category: MediaType,
    val status: MediaStatus = MediaStatus.PLAN_TO_WATCH,
    val rating: Float = 0.0f, // 0.0 to 5.0 rating scale
    val progress: Int = 0, // Current episode / chapter / page / hour
    val totalProgress: Int = 0, // Total episodes / chapters / pages / hours (0 if unknown/ongoing)
    val thumbnailUrl: String? = null,
    val backdropUrl: String? = null,
    val releaseYear: String? = null,
    val creator: String? = null, // Author / Director / Studio / Developer
    val genres: String? = null, // Comma separated genres
    val synopsis: String? = null,
    val isFavorite: Boolean = false,
    val notes: String? = null,
    val addedDate: Long = System.currentTimeMillis(),
    val lastUpdated: Long = System.currentTimeMillis()
) {
    val progressPercentage: Float
        get() = if (totalProgress > 0) (progress.toFloat() / totalProgress.toFloat()).coerceIn(0f, 1f) else 0f
}
