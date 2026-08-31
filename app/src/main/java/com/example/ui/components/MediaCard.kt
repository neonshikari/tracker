package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.ui.theme.*

@Composable
fun MediaCard(
    media: MediaItem,
    onClick: () -> Unit,
    onIncrementProgress: () -> Unit,
    onToggleFavorite: () -> Unit,
    onIncrementTimesWatched: () -> Unit = {},
    onToggleTrackFavorite: (trackNumber: Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val statusColor = media.status.color
    var isPlaylistExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.5.dp, statusColor.copy(alpha = 0.9f), RoundedCornerShape(16.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Thumbnail Poster Image
                Box(
                    modifier = Modifier
                        .width(72.dp)
                        .height(108.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSurfaceVariant)
                ) {
                    if (!media.thumbnailUrl.isNull_or_empty()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(media.thumbnailUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = media.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = media.category.getIcon(),
                                contentDescription = null,
                                tint = media.category.color,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    // Category Tag overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(media.category.color.copy(alpha = 0.9f))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = media.category.getIcon(),
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Main Info Column
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Title and Favorite
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = media.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnDarkTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            // Metadata row: Release Date, Seasons/Tracks, Creator
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                if (!media.releaseYear.isNull_or_empty()) {
                                    Text(
                                        text = "Rel: ${media.releaseYear}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = OnDarkTextSecondary
                                    )
                                }
                                if (media.category == MediaType.TV_SHOW || media.category == MediaType.ANIME) {
                                    val seasons = media.getSeasons()
                                    if (seasons.isNotEmpty()) {
                                        Text(
                                            text = "• ${seasons.size} ${if (seasons.size == 1) "Season" else "Seasons"}",
                                            fontSize = 11.sp,
                                            color = media.category.color,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                } else if (media.category == MediaType.MUSIC) {
                                    val tracks = media.getTracks()
                                    if (tracks.isNotEmpty()) {
                                        Text(
                                            text = "• ${tracks.size} Songs",
                                            fontSize = 11.sp,
                                            color = media.category.color,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                if (!media.creator.isNull_or_empty()) {
                                    Text(
                                        text = "• ${media.creator}",
                                        fontSize = 11.sp,
                                        color = OnDarkTextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Added Date in Tracker
                            val addedStr = remember(media.addedDate) {
                                val sdf = java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.getDefault())
                                sdf.format(java.util.Date(media.addedDate))
                            }
                            Text(
                                text = "Added to tracker: $addedStr",
                                fontSize = 10.sp,
                                color = OnDarkTextMuted,
                                modifier = Modifier.padding(top = 1.dp)
                            )
                        }

                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = if (media.isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (media.isFavorite) Color(0xFFEF4444) else OnDarkTextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Rating & Status Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Status Badge with glowing state color
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = media.status.color.copy(alpha = 0.18f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, media.status.color.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = media.status.displayName,
                                color = media.status.color,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }

                        // Rating display: Empty/Unrated by default if rating <= 0f
                        if (media.rating > 0f) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RatingStars(rating = media.rating, starSize = 11.dp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = String.format(java.util.Locale.US, "%.1f", media.rating),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AmberTertiary
                                )
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RatingStars(rating = 0f, starSize = 11.dp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Unrated",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = OnDarkTextMuted
                                )
                            }
                        }
                    }

                    if (media.category.hasProgressTracking) {
                        Spacer(modifier = Modifier.height(8.dp))

                        // Progress Bar & Quick +1 Increment Button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    val seasons = if (media.category == MediaType.TV_SHOW || media.category == MediaType.ANIME) media.getSeasons() else emptyList()
                                    val seasonProg = if (seasons.isNotEmpty()) media.getSeasonProgress() else null
                                    val progressLabel = if (seasonProg != null && seasons.isNotEmpty()) {
                                        if (media.progress == 0) "Not Started • ${seasons.size} ${if (seasons.size == 1) "Season" else "Seasons"} (${media.totalProgress} Ep)"
                                        else if (media.progress >= media.totalProgress && media.totalProgress > 0) "All ${seasons.size} Seasons Completed"
                                        else "Season ${seasonProg.currentSeasonNumber} of ${seasons.size} • ${seasonProg.currentFormatted} (${media.progress}/${media.totalProgress} Ep)"
                                    } else if (media.totalProgress > 0) {
                                        "${media.progress} / ${media.totalProgress} ${media.category.unitLabel}"
                                    } else {
                                        "${media.progress} ${media.category.unitLabel}"
                                    }

                                    Text(
                                        text = progressLabel,
                                        fontSize = 11.sp,
                                        color = OnDarkTextSecondary,
                                        fontWeight = FontWeight.Medium
                                    )

                                    if (media.totalProgress > 0) {
                                        Text(
                                            text = "${(media.progressPercentage * 100).toInt()}%",
                                            fontSize = 11.sp,
                                            color = media.category.color,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                LinearProgressIndicator(
                                    progress = { if (media.totalProgress > 0) media.progressPercentage else if (media.progress > 0) 1f else 0f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(CircleShape),
                                    color = media.category.color,
                                    trackColor = DarkSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Quick +1 progress button
                            IconButton(
                                onClick = onIncrementProgress,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(media.category.color.copy(alpha = 0.2f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Increment progress",
                                    tint = media.category.color,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // Multi-season horizontal quick strip for TV Shows / multi-season Anime
                        val cardSeasons = if (media.category == MediaType.TV_SHOW || media.category == MediaType.ANIME) media.getSeasons() else emptyList()
                        if (cardSeasons.isNotEmpty()) {
                            val cardSeasonProg = media.getSeasonProgress()
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(cardSeasons, key = { it.seasonNumber }) { season ->
                                    val (watchedInSeason, isSeasonCompleted) = season.getWatchedCount(cardSeasons, media.progress)
                                    val isCurrentSeason = (cardSeasonProg.currentSeasonNumber == season.seasonNumber) && !isSeasonCompleted && (media.progress < media.totalProgress)

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = when {
                                            isSeasonCompleted -> StatusCompleted.copy(alpha = 0.18f)
                                            isCurrentSeason -> media.category.color.copy(alpha = 0.2f)
                                            else -> DarkSurfaceVariant
                                        },
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            when {
                                                isSeasonCompleted -> StatusCompleted.copy(alpha = 0.4f)
                                                isCurrentSeason -> media.category.color
                                                else -> DarkCardBorder
                                            }
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            if (isSeasonCompleted) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = StatusCompleted,
                                                    modifier = Modifier.size(10.dp)
                                                )
                                            }
                                            Text(
                                                text = if (isSeasonCompleted) "S${season.seasonNumber}"
                                                else if (isCurrentSeason) "S${season.seasonNumber}: $watchedInSeason/${season.episodeCount}"
                                                else "S${season.seasonNumber} (${season.episodeCount})",
                                                fontSize = 9.sp,
                                                fontWeight = if (isCurrentSeason || isSeasonCompleted) FontWeight.Bold else FontWeight.Normal,
                                                color = when {
                                                    isSeasonCompleted -> StatusCompleted
                                                    isCurrentSeason -> media.category.color
                                                    else -> OnDarkTextMuted
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Times consumed row for series/games/books/music
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Repeat,
                                    contentDescription = "Times completed",
                                    tint = if (media.timesWatched > 0) media.category.color else OnDarkTextMuted,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "${media.timesWatched}x ${media.category.getTimesConsumedVerb()}",
                                    fontSize = 10.sp,
                                    color = if (media.timesWatched > 0) OnDarkTextSecondary else OnDarkTextMuted
                                )
                            }

                            Surface(
                                onClick = onIncrementTimesWatched,
                                shape = RoundedCornerShape(6.dp),
                                color = DarkSurfaceVariant,
                                modifier = Modifier.height(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add ${media.category.getActionLabel()}",
                                        tint = media.category.color,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "+1",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = media.category.color
                                    )
                                }
                            }
                        }
                    } else {
                        // For Movies and categories without progress bar: prominent Times Watched controls
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Repeat,
                                    contentDescription = "Times watched",
                                    tint = if (media.timesWatched > 0) media.category.color else OnDarkTextMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (media.timesWatched > 0) "${media.timesWatched}x ${media.category.getTimesConsumedVerb()}" else "0x ${media.category.getTimesConsumedVerb()}",
                                    fontSize = 11.sp,
                                    color = if (media.timesWatched > 0) OnDarkTextPrimary else OnDarkTextSecondary,
                                    fontWeight = if (media.timesWatched > 0) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }

                            Surface(
                                onClick = onIncrementTimesWatched,
                                shape = RoundedCornerShape(8.dp),
                                color = media.category.color.copy(alpha = 0.15f),
                                modifier = Modifier.height(26.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add watch",
                                        tint = media.category.color,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (media.timesWatched > 0) "+1 ${media.category.getActionLabel()}" else "+ ${media.category.getTimesConsumedVerb().replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = media.category.color
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // MUSIC ALBUM PLAYLIST TRACKLIST SECTION
            if (media.category == MediaType.MUSIC) {
                val tracks = media.getTracks()
                if (tracks.isNotEmpty()) {
                    val favoriteCount = tracks.count { it.isFavorite }
                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DarkSurfaceVariant.copy(alpha = 0.6f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { isPlaylistExpanded = !isPlaylistExpanded }
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MusicNote,
                                        contentDescription = null,
                                        tint = media.category.color,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Album Playlist (${tracks.size} Songs)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = OnDarkTextPrimary
                                    )
                                    if (favoriteCount > 0) {
                                        Text(
                                            text = "• ♥ $favoriteCount Fav",
                                            fontSize = 11.sp,
                                            color = Color(0xFFEF4444),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                Text(
                                    text = if (isPlaylistExpanded) "Hide ▲" else "Show Playlist ▼",
                                    fontSize = 11.sp,
                                    color = media.category.color,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (isPlaylistExpanded) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    tracks.forEach { track ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (track.isFavorite) Color(0xFFEF4444).copy(alpha = 0.12f) else DarkSurface)
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = "${if (track.trackNumber < 10) "0" else ""}${track.trackNumber}",
                                                    fontSize = 11.sp,
                                                    color = if (track.isFavorite) Color(0xFFEF4444) else OnDarkTextMuted,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Text(
                                                    text = track.title,
                                                    fontSize = 12.sp,
                                                    color = if (track.isFavorite) OnDarkTextPrimary else OnDarkTextSecondary,
                                                    fontWeight = if (track.isFavorite) FontWeight.SemiBold else FontWeight.Normal,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (!track.duration.isNull_or_empty()) {
                                                    Text(
                                                        text = "(${track.duration})",
                                                        fontSize = 10.sp,
                                                        color = OnDarkTextMuted
                                                    )
                                                }
                                            }

                                            IconButton(
                                                onClick = { onToggleTrackFavorite(track.trackNumber) },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (track.isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                                    contentDescription = if (track.isFavorite) "Unfavorite ${track.title}" else "Favorite ${track.title}",
                                                    tint = if (track.isFavorite) Color(0xFFEF4444) else OnDarkTextMuted,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun String?.isNull_or_empty(): Boolean = this == null || this.trim().isEmpty()


