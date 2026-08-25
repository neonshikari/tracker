package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.AlbumTrack
import com.example.data.MediaStatus
import com.example.data.MediaType
import com.example.data.TvSeason
import com.example.ui.components.RatingStars
import com.example.ui.theme.*
import com.example.viewmodel.MediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    mediaId: String,
    viewModel: MediaViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mediaState by viewModel.getMediaByIdFlow(mediaId).collectAsState(initial = null)

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var notesText by remember { mutableStateOf("") }
    var statusDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(mediaState?.notes) {
        notesText = mediaState?.notes ?: ""
    }

    if (mediaState == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = CyanPrimary)
        }
        return
    }

    val media = mediaState!!

    Scaffold(
        containerColor = DarkBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Hero Backdrop Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(DarkSurfaceVariant)
            ) {
                if (!media.backdropUrl.isNull_or_empty() || !media.thumbnailUrl.isNull_or_empty()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(media.backdropUrl ?: media.thumbnailUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = media.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Top Gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.7f),
                                    Color.Transparent,
                                    DarkBackground
                                )
                            )
                        )
                )

                // Top Bar Action Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { viewModel.toggleFavorite(media.id) },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = if (media.isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (media.isFavorite) Color(0xFFEF4444) else Color.White
                            )
                        }

                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = StatusDropped
                            )
                        }
                    }
                }
            }

            // Main Details Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-30).dp)
                    .padding(horizontal = 20.dp)
            ) {
                // Header Poster + Title
                Row(
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Poster Thumbnail
                    Surface(
                        modifier = Modifier
                            .width(96.dp)
                            .height(138.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(2.dp, DarkCardBorder, RoundedCornerShape(12.dp)),
                        color = DarkSurfaceVariant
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
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(imageVector = media.category.getIcon(), contentDescription = null, tint = media.category.color)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = media.category.color
                        ) {
                            Text(
                                text = media.category.displayName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = media.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = OnDarkTextPrimary
                        )

                        if (!media.creator.isNull_or_empty()) {
                            Text(
                                text = media.creator!!,
                                fontSize = 13.sp,
                                color = OnDarkTextMuted
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 3.dp)
                        ) {
                            if (!media.releaseYear.isNull_or_empty()) {
                                Text(
                                    text = "Released: ${media.releaseYear}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = OnDarkTextSecondary
                                )
                            }
                            val addedStr = remember(media.addedDate) {
                                val sdf = java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.getDefault())
                                sdf.format(java.util.Date(media.addedDate))
                            }
                            Text(
                                text = "• Added to tracker: $addedStr",
                                fontSize = 12.sp,
                                color = OnDarkTextMuted
                            )
                        }
                    }
                }

                if (media.category.hasProgressTracking) {
                    Spacer(modifier = Modifier.height(24.dp))

                    // Interactive Progress Tracking Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, DarkCardBorder, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Track Progress",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnDarkTextPrimary
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (media.totalProgress > 0)
                                        "${media.progress} of ${media.totalProgress} ${media.category.unitLabel}"
                                    else
                                        "${media.progress} ${media.category.unitLabel}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = media.category.color
                                )

                                // -1 and +1 stepper buttons
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { viewModel.decrementProgress(media.id) },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(DarkSurfaceVariant)
                                    ) {
                                        Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrement", tint = OnDarkTextPrimary)
                                    }

                                    IconButton(
                                        onClick = { viewModel.incrementProgress(media.id) },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(media.category.color)
                                    ) {
                                        Icon(imageVector = Icons.Default.Add, contentDescription = "Increment", tint = Color.Black)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Interactive Progress Slider
                            if (media.totalProgress > 0) {
                                Slider(
                                    value = media.progress.toFloat(),
                                    onValueChange = { viewModel.updateProgressDirect(media.id, it.toInt()) },
                                    valueRange = 0f..media.totalProgress.toFloat(),
                                    steps = if (media.totalProgress in 2..50) media.totalProgress - 1 else 0,
                                    colors = SliderDefaults.colors(
                                        thumbColor = media.category.color,
                                        activeTrackColor = media.category.color,
                                        inactiveTrackColor = DarkSurfaceVariant
                                    )
                                )
                            }
                        }
                    }

                    // TV SHOW / ANIME SEASONS BREAKDOWN SECTION
                    val seasons = media.getSeasons()
                    if (seasons.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        SeasonEpisodeTrackerCard(
                            media = media,
                            seasons = seasons,
                            onEpisodeClick = { seasonNum, epInSeason ->
                                viewModel.updateSeasonEpisode(media.id, seasonNum, epInSeason)
                            },
                            onCompleteSeason = { seasonNum ->
                                viewModel.completeSeason(media.id, seasonNum)
                            },
                            onResetSeason = { seasonNum ->
                                viewModel.resetSeason(media.id, seasonNum)
                            }
                        )
                    }

                    // MUSIC ALBUM PLAYLIST TRACKS SECTION
                    if (media.category == MediaType.MUSIC) {
                        val tracks = media.getTracks()
                        if (tracks.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            MusicAlbumPlaylistCard(
                                media = media,
                                tracks = tracks,
                                onToggleTrackFavorite = { trackNumber ->
                                    viewModel.toggleTrackFavorite(media.id, trackNumber)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Status & Rating Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Status", fontSize = 13.sp, color = OnDarkTextMuted)

                            Box {
                                Button(
                                    onClick = { statusDropdownExpanded = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = media.status.color.copy(alpha = 0.2f))
                                ) {
                                    Text(
                                        text = media.status.displayName,
                                        color = media.status.color,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }

                                DropdownMenu(
                                    expanded = statusDropdownExpanded,
                                    onDismissRequest = { statusDropdownExpanded = false },
                                    modifier = Modifier.background(DarkSurfaceVariant)
                                ) {
                                    MediaStatus.entries.forEach { status ->
                                        DropdownMenuItem(
                                            text = { Text(status.displayName, color = status.color) },
                                            onClick = {
                                                viewModel.updateStatus(media.id, status)
                                                statusDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = DarkCardBorder
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (media.rating > 0f) "Your Rating (${String.format(java.util.Locale.US, "%.1f", media.rating)})" else "Your Rating (Unrated)",
                                    fontSize = 13.sp,
                                    color = if (media.rating > 0f) AmberTertiary else OnDarkTextMuted,
                                    fontWeight = if (media.rating > 0f) FontWeight.SemiBold else FontWeight.Normal
                                )
                                if (media.rating > 0f) {
                                    Text(
                                        text = "Tap star to change",
                                        fontSize = 10.sp,
                                        color = OnDarkTextMuted
                                    )
                                } else {
                                    Text(
                                        text = "Tap star to rate",
                                        fontSize = 10.sp,
                                        color = OnDarkTextMuted
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RatingStars(
                                    rating = media.rating,
                                    starSize = 22.dp,
                                    isEditable = true,
                                    onRatingChanged = { newRating ->
                                        viewModel.updateRating(media.id, newRating)
                                    }
                                )

                                if (media.rating > 0f) {
                                    IconButton(
                                        onClick = { viewModel.updateRating(media.id, 0.0f) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear Rating",
                                            tint = OnDarkTextMuted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Times Watched / Consumed Tracking Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Times ${media.category.getTimesConsumedVerb().replaceFirstChar { it.uppercase() }}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OnDarkTextPrimary
                                )
                                Text(
                                    text = "Track total watches & rewatches",
                                    fontSize = 11.sp,
                                    color = OnDarkTextMuted
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { viewModel.decrementTimesWatched(media.id) },
                                    enabled = media.timesWatched > 0,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (media.timesWatched > 0) DarkSurfaceVariant else DarkSurfaceVariant.copy(alpha = 0.4f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Decrement Times Watched",
                                        tint = if (media.timesWatched > 0) OnDarkTextPrimary else OnDarkTextMuted
                                    )
                                }

                                Text(
                                    text = "${media.timesWatched}x",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (media.timesWatched > 0) media.category.color else OnDarkTextMuted,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )

                                IconButton(
                                    onClick = { viewModel.incrementTimesWatched(media.id) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(media.category.color)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Increment Times Watched",
                                        tint = Color.Black
                                    )
                                }
                            }
                        }
                    }
                }

                if (!media.synopsis.isNull_or_empty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, DarkCardBorder, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Synopsis",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnDarkTextPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = media.synopsis!!,
                                fontSize = 13.sp,
                                color = OnDarkTextSecondary,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                // Personal Notes Section
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Personal Notes & Reviews",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnDarkTextPrimary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = notesText,
                            onValueChange = {
                                notesText = it
                                viewModel.updateNotes(media.id, it)
                            },
                            placeholder = { Text("Write your thoughts, favorite quotes, or review...", fontSize = 13.sp, color = OnDarkTextMuted) },
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanPrimary,
                                unfocusedBorderColor = DarkCardBorder,
                                focusedTextColor = OnDarkTextPrimary,
                                unfocusedTextColor = OnDarkTextPrimary
                            )
                        )
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Remove from Library?", color = OnDarkTextPrimary) },
            text = { Text("Are you sure you want to remove '${media.title}' from your tracker?", color = OnDarkTextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteMedia(media.id)
                        showDeleteConfirm = false
                        onNavigateBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDropped)
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = OnDarkTextMuted)
                }
            },
            containerColor = DarkSurface
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeasonEpisodeTrackerCard(
    media: com.example.data.MediaItem,
    seasons: List<TvSeason>,
    onEpisodeClick: (seasonNumber: Int, episodeInSeason: Int) -> Unit,
    onCompleteSeason: (seasonNumber: Int) -> Unit,
    onResetSeason: (seasonNumber: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val seasonProgress = media.getSeasonProgress()
    var expandedSeasonNumber by remember { mutableIntStateOf(seasonProgress?.currentSeasonNumber ?: 1) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, DarkCardBorder, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tv,
                        contentDescription = null,
                        tint = media.category.color,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Seasons & Episodes",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnDarkTextPrimary
                    )
                }

                if (seasonProgress != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = media.category.color.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, media.category.color.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = if (media.progress >= media.totalProgress && media.totalProgress > 0) "All Watched"
                            else if (media.progress == 0) "Start S01E01"
                            else "Now on ${seasonProgress.currentFormatted}",
                            color = media.category.color,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Seasons List
            seasons.forEachIndexed { index, season ->
                val (watchedInSeason, isCompleted) = season.getWatchedCount(seasons, media.progress)
                val isExpanded = expandedSeasonNumber == season.seasonNumber

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            1.dp,
                            if (isExpanded) media.category.color.copy(alpha = 0.5f) else DarkCardBorder,
                            RoundedCornerShape(12.dp)
                        ),
                    color = if (isExpanded) DarkSurfaceVariant else DarkBackground
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        // Season Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedSeasonNumber = if (isExpanded) -1 else season.seasonNumber
                                },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = season.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = OnDarkTextPrimary
                                    )

                                    if (isCompleted) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = StatusCompleted.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = "Completed",
                                                color = StatusCompleted,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${season.episodeCount} Episodes",
                                        fontSize = 11.sp,
                                        color = OnDarkTextMuted
                                    )
                                    if (!season.airYear.isNull_or_empty()) {
                                        Text(text = "• ${season.airYear}", fontSize = 11.sp, color = OnDarkTextMuted)
                                    }
                                    Text(
                                        text = "• Watched $watchedInSeason/${season.episodeCount}",
                                        fontSize = 11.sp,
                                        color = if (isCompleted) StatusCompleted else media.category.color,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            // Season Quick Actions
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!isCompleted) {
                                    IconButton(
                                        onClick = { onCompleteSeason(season.seasonNumber) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Mark season completed",
                                            tint = StatusCompleted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                if (watchedInSeason > 0) {
                                    IconButton(
                                        onClick = { onResetSeason(season.seasonNumber) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Reset season progress",
                                            tint = OnDarkTextMuted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Expanded Episode Grid / Chips
                        if (isExpanded) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Tap episode to set progress:",
                                fontSize = 11.sp,
                                color = OnDarkTextMuted,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )

                            // Flow row of episode pills
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (ep in 1..season.episodeCount) {
                                    val isEpWatched = ep <= watchedInSeason
                                    val isCurrentEp = (seasonProgress?.currentSeasonNumber == season.seasonNumber) &&
                                            (seasonProgress.currentEpisodeInSeason == ep)

                                    Surface(
                                        onClick = { onEpisodeClick(season.seasonNumber, ep) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = when {
                                            isEpWatched -> media.category.color.copy(alpha = 0.85f)
                                            isCurrentEp -> media.category.color.copy(alpha = 0.2f)
                                            else -> DarkSurface
                                        },
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            if (isCurrentEp) media.category.color else DarkCardBorder
                                        ),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (isEpWatched) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = Color.Black,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                            Text(
                                                text = "Ep $ep",
                                                fontSize = 11.sp,
                                                fontWeight = if (isEpWatched || isCurrentEp) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isEpWatched) Color.Black else OnDarkTextPrimary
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

@Composable
fun MusicAlbumPlaylistCard(
    media: com.example.data.MediaItem,
    tracks: List<AlbumTrack>,
    onToggleTrackFavorite: (trackNumber: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val favoriteCount = tracks.count { it.isFavorite }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, DarkCardBorder, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = media.category.color,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Album Tracklist & Songs",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnDarkTextPrimary
                        )
                        Text(
                            text = "${tracks.size} tracks total",
                            fontSize = 11.sp,
                            color = OnDarkTextMuted
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (favoriteCount > 0) Color(0xFFEF4444).copy(alpha = 0.15f) else DarkSurfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (favoriteCount > 0) Color(0xFFEF4444).copy(alpha = 0.4f) else DarkCardBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = if (favoriteCount > 0) Color(0xFFEF4444) else OnDarkTextMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "$favoriteCount / ${tracks.size} Fav",
                            color = if (favoriteCount > 0) Color(0xFFEF4444) else OnDarkTextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                tracks.forEach { track ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                1.dp,
                                if (track.isFavorite) Color(0xFFEF4444).copy(alpha = 0.3f) else DarkCardBorder,
                                RoundedCornerShape(10.dp)
                            ),
                        color = if (track.isFavorite) Color(0xFFEF4444).copy(alpha = 0.08f) else DarkSurfaceVariant
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (track.isFavorite) Color(0xFFEF4444).copy(alpha = 0.2f) else DarkSurface,
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${track.trackNumber}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (track.isFavorite) Color(0xFFEF4444) else OnDarkTextSecondary
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        fontSize = 13.sp,
                                        fontWeight = if (track.isFavorite) FontWeight.Bold else FontWeight.Medium,
                                        color = if (track.isFavorite) OnDarkTextPrimary else OnDarkTextPrimary.copy(alpha = 0.9f)
                                    )
                                    if (!track.duration.isNull_or_empty()) {
                                        Text(
                                            text = track.duration!!,
                                            fontSize = 11.sp,
                                            color = OnDarkTextMuted
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = { onToggleTrackFavorite(track.trackNumber) },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (track.isFavorite) Color(0xFFEF4444).copy(alpha = 0.15f) else DarkSurface)
                            ) {
                                Icon(
                                    imageVector = if (track.isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = if (track.isFavorite) "Unfavorite track" else "Favorite track",
                                    tint = if (track.isFavorite) Color(0xFFEF4444) else OnDarkTextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun String?.isNull_or_empty(): Boolean = this == null || this.trim().isEmpty()
