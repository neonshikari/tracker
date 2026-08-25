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
    val defaultRating: Float = 4.5f,
    val seasonsData: String? = null,
    val tracksData: String? = null
) {
    fun getSeasons(): List<TvSeason> {
        val parsed = TvSeason.parseList(seasonsData)
        if (parsed.isNotEmpty()) return parsed
        if (category == MediaType.TV_SHOW || category == MediaType.ANIME) {
            return TvSeason.generateDefaultSeasons(totalProgress)
        }
        return emptyList()
    }

    fun getTracks(): List<AlbumTrack> {
        val parsed = AlbumTrack.parseList(tracksData)
        if (parsed.isNotEmpty()) return parsed
        if (category == MediaType.MUSIC) {
            return AlbumTrack.generateDefaultTracks(totalProgress, title)
        }
        return emptyList()
    }
}
