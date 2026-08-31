package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MovieFilter
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tv
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.*

enum class MediaType(
    val displayName: String,
    val unitLabel: String,
    val color: Color
) {
    MOVIE("Movies", "", ColorMovies),
    TV_SHOW("TV Shows", "Episodes", ColorTvShows),
    GAME("Games", "Hours", ColorGames),
    BOOK("Books", "Pages", ColorBooks),
    COMIC("Comics", "Issues", ColorComics),
    MANGA("Manga", "Chapters", ColorManga),
    ANIME("Anime", "Episodes", ColorAnime),
    MUSIC("Music", "Tracks", ColorMusic);

    val hasProgressTracking: Boolean
        get() = this != MOVIE && this != MUSIC

    fun getTimesConsumedVerb(): String {
        return when (this) {
            MOVIE, TV_SHOW, ANIME -> "watched"
            GAME -> "played"
            BOOK, MANGA, COMIC -> "read"
            MUSIC -> "listened"
        }
    }

    fun getActionLabel(): String {
        return when (this) {
            MOVIE, TV_SHOW, ANIME -> "Watch"
            GAME -> "Play"
            BOOK, MANGA, COMIC -> "Read"
            MUSIC -> "Listen"
        }
    }

    fun getIcon(): ImageVector {
        return when (this) {
            MOVIE -> Icons.Default.Movie
            TV_SHOW -> Icons.Default.Tv
            GAME -> Icons.Default.SportsEsports
            BOOK -> Icons.Default.Book
            COMIC -> Icons.Default.Collections
            MANGA -> Icons.Default.AutoStories
            ANIME -> Icons.Default.MovieFilter
            MUSIC -> Icons.Default.Album
        }
    }
}
