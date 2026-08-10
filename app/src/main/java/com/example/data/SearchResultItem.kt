package com.example.data

// Search Result data class representing items returned by internet database queries
data class SearchResultItem(
    val id: String,
    val title: String,
    val originalTitle: String? = null,
    val category: MediaType,
    val releaseYear: String? = null,
    val creator: String? = null,
    val genres: String? = null,
    val synopsis: String? = null,
    val totalProgress: Int = 0,
    val thumbnailUrl: String? = null,
    val backdropUrl: String? = null,
    val defaultRating: Float = 4.5f
)
