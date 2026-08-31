package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.AlbumTrack
import com.example.data.MediaItem
import com.example.data.MediaStatus
import com.example.data.MediaType
import com.example.data.TvSeason
import com.example.ui.components.RatingStars
import com.example.ui.theme.*
import com.example.viewmodel.MediaViewModel
import kotlinx.coroutines.launch
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    mediaId: String,
    fromSearch: Boolean = false,
    viewModel: MediaViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allMedia by viewModel.allMedia.collectAsStateWithLifecycle()
    val filteredMedia by viewModel.filteredMedia.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()

    // Map search results to MediaItems, preserving any already in library
    val searchResultsMediaList = remember(searchResults, allMedia) {
        searchResults.map { searchItem ->
            allMedia.find { it.id == searchItem.id } ?: MediaItem(
                id = searchItem.id,
                title = searchItem.title,
                originalTitle = searchItem.originalTitle,
                category = searchItem.category,
                status = MediaStatus.UNTRACKED,
                totalProgress = searchItem.totalProgress,
                thumbnailUrl = searchItem.thumbnailUrl,
                backdropUrl = searchItem.backdropUrl,
                releaseYear = searchItem.releaseYear,
                creator = searchItem.creator,
                genres = searchItem.genres,
                synopsis = searchItem.synopsis,
                seasonsData = searchItem.seasonsData,
                tracksData = searchItem.tracksData
            )
        }
    }

    val isSearchResultDeck = remember(fromSearch, searchResultsMediaList, mediaId) {
        fromSearch && searchResultsMediaList.isNotEmpty()
    }

    val currentSearchItem = remember(searchResults, mediaId) { searchResults.find { it.id == mediaId } }
    LaunchedEffect(currentSearchItem) {
        if (currentSearchItem != null && currentSearchItem.category == com.example.data.MediaType.MUSIC && currentSearchItem.tracksData == null) {
            viewModel.fetchTracksForSearchItem(currentSearchItem.id)
        }
    }

    // Determine active category media list to swipe across
    val categoryMediaList = remember(isSearchResultDeck, searchResultsMediaList, filteredMedia, allMedia, mediaId) {
        if (isSearchResultDeck) {
            searchResultsMediaList
        } else if (filteredMedia.any { it.id == mediaId }) {
            filteredMedia
        } else if (allMedia.any { it.id == mediaId }) {
            allMedia
        } else {
            emptyList()
        }
    }

    if (categoryMediaList.isEmpty()) {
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

    val initialIndex = remember(categoryMediaList, mediaId) {
        categoryMediaList.indexOfFirst { it.id == mediaId }.coerceAtLeast(0)
    }

    val pagerState = rememberPagerState(
        initialPage = initialIndex,
        pageCount = { categoryMediaList.size }
    )

    val currentMedia = categoryMediaList.getOrNull(pagerState.currentPage) ?: categoryMediaList[0]

    val coroutineScope = rememberCoroutineScope()
    var showVaultInfoSheet by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var notesText by remember { mutableStateOf("") }
    var statusDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(currentMedia.notes) {
        notesText = currentMedia.notes ?: ""
    }

    Scaffold(
        containerColor = Color(0xFF07080D)
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Cyberpunk Radial Background Ambient Glow (Brighter)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                currentMedia.status.color.copy(alpha = 0.45f),
                                currentMedia.category.color.copy(alpha = 0.25f),
                                Color(0xFF07080D)
                            ),
                            radius = 1400f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // HUD Top Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceVariant)
                            .border(1.dp, DarkCardBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = OnDarkTextPrimary
                        )
                    }

                    // Active Deck Position Indicator
                    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
                    val deckLabel = remember(selectedCategory, searchQuery, isSearchResultDeck) {
                        if (isSearchResultDeck || searchQuery.isNotBlank()) "SEARCH RESULTS"
                        else selectedCategory?.displayName?.uppercase() ?: "COLLECTION"
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DarkSurface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, currentMedia.category.color.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "$deckLabel • ${pagerState.currentPage + 1}/${categoryMediaList.size}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = currentMedia.category.color,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = { viewModel.toggleFavorite(currentMedia.id) },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(DarkSurfaceVariant)
                                .border(1.dp, DarkCardBorder, CircleShape)
                        ) {
                            Icon(
                                imageVector = if (currentMedia.isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (currentMedia.isFavorite) Color(0xFFEF4444) else OnDarkTextMuted
                            )
                        }

                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(DarkSurfaceVariant)
                                .border(1.dp, DarkCardBorder, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = OnDarkTextMuted
                            )
                        }
                    }
                }

                // 3D Swappable Pager across Category Items
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { page ->
                    val pageMedia = categoryMediaList[page]
                    val pageOffset = (pagerState.currentPage - page + pagerState.currentPageOffsetFraction)
                    val rotationY = pageOffset * -22f
                    val scale = 1f - (abs(pageOffset) * 0.08f)
                    val alpha = 1f - (abs(pageOffset) * 0.4f)

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                this.rotationY = rotationY
                                this.scaleX = scale
                                this.scaleY = scale
                                this.alpha = alpha.coerceIn(0f, 1f)
                                this.cameraDistance = 14f * density
                            }
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // SLEEK MINIMALIST SWAPPABLE CARD (LIGHT EDGES, FULL UNBROKEN POSTER)
                        Card(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(24.dp))
                                .border(
                                    width = 1.5.dp,
                                    color = pageMedia.status.color.copy(alpha = 0.9f),
                                    shape = RoundedCornerShape(24.dp)
                                )
                                .shadow(14.dp, RoundedCornerShape(24.dp), spotColor = pageMedia.status.color),
                            colors = CardDefaults.cardColors(containerColor = DarkSurface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // 1. WHOLE UNBROKEN POSTER ARTWORK (NO BADGES OVERLAPPING THE POSTER)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .wrapContentHeight()
                                        .clip(RoundedCornerShape(18.dp))
                                        .border(
                                            width = 1.dp,
                                            color = DarkCardBorder,
                                            shape = RoundedCornerShape(18.dp)
                                        )
                                        .background(DarkSurfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!pageMedia.thumbnailUrl.isNull_or_empty() || !pageMedia.backdropUrl.isNull_or_empty()) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(LocalContext.current)
                                                .data(pageMedia.thumbnailUrl ?: pageMedia.backdropUrl)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = pageMedia.title,
                                            contentScale = ContentScale.FillWidth,
                                            modifier = Modifier.fillMaxWidth().wrapContentHeight()
                                        )
                                    } else {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = pageMedia.category.getIcon(),
                                                contentDescription = null,
                                                tint = pageMedia.category.color,
                                                modifier = Modifier.size(72.dp)
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = pageMedia.category.displayName,
                                                color = OnDarkTextMuted,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // 2. HUD INFO ROW (REPLACED OUTSIDE POSTER FOR OPTIMAL UX & CLEAR VISIBILITY)
                                val isPageMediaInLibrary = remember(allMedia, pageMedia.id) {
                                    allMedia.any { it.id == pageMedia.id }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Category Tag
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = pageMedia.category.color.copy(alpha = 0.2f),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, pageMedia.category.color)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = pageMedia.category.getIcon(),
                                                contentDescription = null,
                                                tint = pageMedia.category.color,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = pageMedia.category.displayName.uppercase(),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = pageMedia.category.color,
                                                letterSpacing = 1.sp
                                            )
                                        }
                                    }

                                    // Status Tag (Clickable Dropdown)
                                    Box {
                                        var cardStatusExpanded by remember { mutableStateOf(false) }
                                        Surface(
                                            onClick = { if (isPageMediaInLibrary) cardStatusExpanded = true },
                                            shape = RoundedCornerShape(10.dp),
                                            color = pageMedia.status.color.copy(alpha = 0.2f),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, pageMedia.status.color)
                                        ) {
                                            Text(
                                                text = pageMedia.status.displayName.uppercase(),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = pageMedia.status.color,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }

                                        DropdownMenu(
                                            expanded = cardStatusExpanded,
                                            onDismissRequest = { cardStatusExpanded = false },
                                            modifier = Modifier.background(DarkSurfaceVariant)
                                        ) {
                                            MediaStatus.entries.forEach { status ->
                                                DropdownMenuItem(
                                                    text = { Text(status.displayName, color = status.color) },
                                                    onClick = {
                                                        viewModel.updateStatus(pageMedia.id, status)
                                                        cardStatusExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // 3. TITLE & CREATOR
                                Text(
                                    text = pageMedia.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = OnDarkTextPrimary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                if (!pageMedia.creator.isNull_or_empty() || !pageMedia.releaseYear.isNull_or_empty()) {
                                    Text(
                                        text = listOfNotNull(pageMedia.creator, pageMedia.releaseYear).joinToString(" • "),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = OnDarkTextSecondary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                if (!isPageMediaInLibrary) {
                                    Button(
                                        onClick = { viewModel.addMedia(pageMedia.copy(status = MediaStatus.PLAN_TO_WATCH)) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(42.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            tint = Color.Black,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "ADD TO LIBRARY",
                                            color = Color.Black,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                }

                                // 4. ACTION BUTTON TO REVEAL FULL MAIN INFO & TRACKING
                                Button(
                                    onClick = { showVaultInfoSheet = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = currentMedia.category.color,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text(
                                        text = "View details",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Swappable Swipe Helper Control Bar (Prev / Next Buttons)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            if (pagerState.currentPage > 0) {
                                coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                            }
                        },
                        enabled = pagerState.currentPage > 0
                    ) {
                        Text(
                            text = "◀ PREVIOUS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (pagerState.currentPage > 0) CyanPrimary else OnDarkTextMuted.copy(alpha = 0.3f)
                        )
                    }

                    Text(
                        text = "SWIPE OR USE BUTTONS TO SWAP",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OnDarkTextMuted,
                        letterSpacing = 1.sp
                    )

                    TextButton(
                        onClick = {
                            if (pagerState.currentPage < categoryMediaList.size - 1) {
                                coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            }
                        },
                        enabled = pagerState.currentPage < categoryMediaList.size - 1
                    ) {
                        Text(
                            text = "NEXT ▶",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (pagerState.currentPage < categoryMediaList.size - 1) CyanPrimary else OnDarkTextMuted.copy(alpha = 0.3f)
                        )
                    }
                }
            }
        }
    }

    // MODAL BOTTOM SHEET: MAIN INFO & DETAILED TRACKER CONTROLS
    if (showVaultInfoSheet) {
        ModalBottomSheet(
            onDismissRequest = { showVaultInfoSheet = false },
            containerColor = DarkSurface,
            scrimColor = Color.Black.copy(alpha = 0.75f),
            dragHandle = { BottomSheetDefaults.DragHandle(color = currentMedia.category.color) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header with Compact Poster & Status Dropdown
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        modifier = Modifier
                            .size(54.dp, 76.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, currentMedia.category.color, RoundedCornerShape(10.dp)),
                        color = DarkSurfaceVariant
                    ) {
                        if (!currentMedia.thumbnailUrl.isNull_or_empty()) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(currentMedia.thumbnailUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = currentMedia.title,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(imageVector = currentMedia.category.getIcon(), contentDescription = null, tint = currentMedia.category.color)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = currentMedia.category.color
                        ) {
                            Text(
                                text = currentMedia.category.displayName.uppercase(),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = currentMedia.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnDarkTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (!currentMedia.creator.isNull_or_empty()) {
                            Text(
                                text = currentMedia.creator!!,
                                fontSize = 11.sp,
                                color = OnDarkTextMuted
                            )
                        }
                    }

                    IconButton(
                        onClick = { showVaultInfoSheet = false },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceVariant)
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = OnDarkTextPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Progress Tracking Card
                if (currentMedia.category.hasProgressTracking) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, DarkCardBorder, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = DarkBackground)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "TRACK PROGRESS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnDarkTextMuted,
                                letterSpacing = 1.5.sp
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (currentMedia.totalProgress > 0)
                                        "${currentMedia.progress} / ${currentMedia.totalProgress} ${currentMedia.category.unitLabel}"
                                    else
                                        "${currentMedia.progress} ${currentMedia.category.unitLabel}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = currentMedia.category.color
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { viewModel.decrementProgress(currentMedia.id) },
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(DarkSurfaceVariant)
                                    ) {
                                        Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrement", tint = OnDarkTextPrimary)
                                    }

                                    IconButton(
                                        onClick = { viewModel.incrementProgress(currentMedia.id) },
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(currentMedia.category.color)
                                    ) {
                                        Icon(imageVector = Icons.Default.Add, contentDescription = "Increment", tint = Color.Black)
                                    }
                                }
                            }

                            if (currentMedia.totalProgress > 0) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Slider(
                                    value = currentMedia.progress.toFloat(),
                                    onValueChange = { viewModel.updateProgressDirect(currentMedia.id, it.toInt()) },
                                    valueRange = 0f..currentMedia.totalProgress.toFloat(),
                                    steps = if (currentMedia.totalProgress in 2..50) currentMedia.totalProgress - 1 else 0,
                                    colors = SliderDefaults.colors(
                                        thumbColor = currentMedia.category.color,
                                        activeTrackColor = currentMedia.category.color,
                                        inactiveTrackColor = DarkSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                }

                // TV / Anime Seasons Section
                val seasons = currentMedia.getSeasons()
                if (seasons.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    SeasonEpisodeTrackerCard(
                        media = currentMedia,
                        seasons = seasons,
                        onEpisodeClick = { seasonNum, epInSeason ->
                            viewModel.updateSeasonEpisode(currentMedia.id, seasonNum, epInSeason)
                        },
                        onCompleteSeason = { seasonNum ->
                            viewModel.completeSeason(currentMedia.id, seasonNum)
                        },
                        onResetSeason = { seasonNum ->
                            viewModel.resetSeason(currentMedia.id, seasonNum)
                        }
                    )
                }

                // Music Album Playlist Section
                if (currentMedia.category == MediaType.MUSIC) {
                    val tracks = currentMedia.getTracks()
                    if (tracks.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        MusicAlbumPlaylistCard(
                            media = currentMedia,
                            tracks = tracks,
                            onToggleTrackFavorite = { trackNumber ->
                                viewModel.toggleTrackFavorite(currentMedia.id, trackNumber)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Status & Star Rating Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = DarkBackground)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "STATUS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OnDarkTextMuted)

                            Box {
                                Button(
                                    onClick = { statusDropdownExpanded = true },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = currentMedia.status.color.copy(alpha = 0.2f))
                                ) {
                                    Text(
                                        text = currentMedia.status.displayName,
                                        color = currentMedia.status.color,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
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
                                                viewModel.updateStatus(currentMedia.id, status)
                                                statusDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = DarkCardBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "YOUR RATING", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OnDarkTextMuted)

                            RatingStars(
                                rating = currentMedia.rating,
                                onRatingChanged = { newRating -> viewModel.updateRating(currentMedia.id, newRating) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Times Watched / Listened Stepper Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = DarkBackground)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "TIMES ${currentMedia.category.getTimesConsumedVerb().uppercase()}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnDarkTextMuted
                            )
                            Text(
                                text = "${currentMedia.timesWatched}x ${currentMedia.category.getTimesConsumedVerb().replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyanPrimary
                            )
                        }

                        Button(
                            onClick = { viewModel.incrementTimesWatched(currentMedia.id) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant)
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "+1 ${currentMedia.category.getActionLabel().uppercase()}", color = CyanPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Notes Card
                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = DarkBackground)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "PERSONAL NOTES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnDarkTextMuted
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = notesText,
                            onValueChange = { notesText = it },
                            placeholder = { Text("Write personal thoughts, review notes, favorite quotes...", color = OnDarkTextMuted, fontSize = 12.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PurplePrimary,
                                unfocusedBorderColor = DarkCardBorder,
                                focusedContainerColor = DarkSurface,
                                unfocusedContainerColor = DarkSurface,
                                focusedTextColor = OnDarkTextPrimary,
                                unfocusedTextColor = OnDarkTextPrimary
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = { viewModel.updateNotes(currentMedia.id, notesText) },
                            modifier = Modifier.align(Alignment.End),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant)
                        ) {
                            Text(text = "SAVE NOTES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PurplePrimary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Delete Confirmation Dialog
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Item", color = OnDarkTextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete '${currentMedia.title}' from your library?", color = OnDarkTextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        viewModel.deleteMedia(currentMedia.id)
                        onNavigateBack()
                    }
                ) {
                    Text("Delete", color = StatusDropped, fontWeight = FontWeight.Bold)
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
    media: MediaItem,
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
    media: MediaItem,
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
