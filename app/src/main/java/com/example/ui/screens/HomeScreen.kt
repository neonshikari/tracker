package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.MediaItem
import com.example.data.MediaStatus
import com.example.data.MediaType
import com.example.ui.components.AuthDialog
import com.example.ui.components.CategoryFilterRow
import com.example.ui.components.ImportExportDialog
import com.example.ui.components.MediaCard
import com.example.ui.components.StatusFilterRow
import com.example.ui.components.VisualSearchDialog
import com.example.ui.components.SettingsDialog
import com.example.ui.theme.*
import com.example.viewmodel.MediaViewModel

@Composable
fun HomeScreen(
    viewModel: MediaViewModel,
    onNavigateToSearch: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToStats: () -> Unit,
    onOpenAddCustomDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allMedia by viewModel.allMedia.collectAsStateWithLifecycle()
    val inProgressMedia by viewModel.inProgressMedia.collectAsStateWithLifecycle()
    val filteredMedia by viewModel.filteredMedia.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedStatus by viewModel.selectedStatus.collectAsStateWithLifecycle()
    val selectedSortOption by viewModel.selectedSortOption.collectAsStateWithLifecycle()
    val sortDirection by viewModel.sortDirection.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val visualSearchUiState by viewModel.visualSearchUiState.collectAsStateWithLifecycle()

    var showSearchBar by remember { mutableStateOf(false) }
    var showAuthDialog by remember { mutableStateOf(false) }
    var showImportExportDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showVisualSearchDialog by remember { mutableStateOf(false) }
    var importExportTargetCategory by remember { mutableStateOf<MediaType?>(null) }
    var importExportInitialTab by remember { mutableIntStateOf(0) }

    val isVisualSearchActive = showVisualSearchDialog || visualSearchUiState !is MediaViewModel.VisualSearchUiState.Idle

    Scaffold(
        modifier = modifier,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBackground)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "tracker",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.ExtraLight,
                                color = OnDarkTextPrimary,
                                letterSpacing = (-1).sp
                            )
                            Text(
                                text = ".",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = PurplePrimary
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                importExportTargetCategory = selectedCategory
                                importExportInitialTab = 0
                                showImportExportDialog = true
                            },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(DarkSurface)
                                .border(1.dp, DarkCardBorder, CircleShape)
                                .testTag("home_import_export_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapVert,
                                contentDescription = "Import and Export CSV",
                                tint = OnDarkTextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = onNavigateToStats,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(DarkSurface)
                                .border(1.dp, DarkCardBorder, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BarChart,
                                contentDescription = "Analytics",
                                tint = OnDarkTextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = { showSettingsDialog = true },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(DarkSurface)
                                .border(1.dp, DarkCardBorder, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = OnDarkTextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Account / Profile Button
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(DarkSurface)
                                .border(1.5.dp, if (currentUser != null) PurplePrimary else DarkCardBorder, CircleShape)
                                .clickable { showAuthDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            if (currentUser?.avatarUrl != null) {
                                AsyncImage(
                                    model = currentUser?.avatarUrl,
                                    contentDescription = "User Account",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Account",
                                    tint = OnDarkTextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }


            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToSearch,
                containerColor = PurplePrimary,
                contentColor = Color.Black,
                icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                text = { Text("Search", fontWeight = FontWeight.Bold) }
            )
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 120.dp)
        ) {
            // Quick Stat Overview Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatBox(
                        title = "Total",
                        value = "${allMedia.size}",
                        icon = Icons.Default.Bookmark,
                        accentColor = PurplePrimary,
                        modifier = Modifier.weight(1f)
                    )
                    StatBox(
                        title = "Active",
                        value = "${inProgressMedia.size}",
                        icon = Icons.Default.PlayArrow,
                        accentColor = VioletSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    StatBox(
                        title = "Done",
                        value = "${allMedia.count { it.status == MediaStatus.COMPLETED }}",
                        icon = Icons.Default.CheckCircle,
                        accentColor = StatusCompleted,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Active Track Section Header and Quick Carousel
            if (inProgressMedia.isNotEmpty() && selectedStatus == null && selectedCategory == null) {
                item {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ACTIVE TRACK",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnDarkTextMuted,
                                letterSpacing = 1.5.sp
                            )
                            Text(
                                text = "IN PROGRESS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = PurplePrimary,
                                letterSpacing = 1.sp
                            )
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(inProgressMedia, key = { it.id }) { item ->
                                InProgressCarouselCard(
                                    media = item,
                                    onClick = { onNavigateToDetail(item.id) },
                                    onIncrement = { viewModel.incrementProgress(item.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Category & Status Filters and Sorting Options
            item {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(
                        text = "COLLECTIONS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnDarkTextMuted,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )

                    CategoryFilterRow(
                        selectedCategory = selectedCategory,
                        onCategorySelected = { viewModel.selectCategory(it) }
                    )

                    if (selectedCategory != null) {
                        StatusFilterRow(
                            selectedStatus = selectedStatus,
                            onStatusSelected = { viewModel.selectStatus(it) }
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    com.example.ui.components.SortControlRow(
                        selectedSortOption = selectedSortOption,
                        sortDirection = sortDirection,
                        onSortOptionSelected = { viewModel.selectSortOption(it) },
                        onToggleDirection = { viewModel.toggleSortDirection() }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showSearchBar = !showSearchBar }
                            .border(1.dp, DarkCardBorder, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = OnDarkTextSecondary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Search Tracked Media", color = OnDarkTextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }

                    AnimatedVisibility(visible = showSearchBar) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.updateSearchQuery(it) },
                            placeholder = { Text("Search your tracked media...", fontSize = 13.sp, color = OnDarkTextMuted) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PurplePrimary,
                                unfocusedBorderColor = DarkCardBorder,
                                focusedContainerColor = DarkSurface,
                                unfocusedContainerColor = DarkSurface
                            )
                        )
                    }
                }
            }

            // Main Media Cards List
            if (filteredMedia.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp, bottom = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = OnDarkTextMuted,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (allMedia.isEmpty()) "Your media collection is empty!" else "No items match your selected filters.",
                                style = MaterialTheme.typography.titleSmall,
                                color = OnDarkTextSecondary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        importExportTargetCategory = selectedCategory
                                        importExportInitialTab = 1
                                        showImportExportDialog = true
                                    },
                                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = DarkSurface)
                                ) {
                                    Text(
                                        text = "Import",
                                        color = OnDarkTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                items(filteredMedia, key = { it.id }) { item ->
                    MediaCard(
                        media = item,
                        onClick = { onNavigateToDetail(item.id) },
                        onIncrementProgress = { viewModel.incrementProgress(item.id) },
                        onToggleFavorite = { viewModel.toggleFavorite(item.id) },
                        onRatingChanged = { rating -> viewModel.updateRating(item.id, rating) },
                        onIncrementTimesWatched = { viewModel.incrementTimesWatched(item.id) },
                        onToggleTrackFavorite = { trackNum -> viewModel.toggleTrackFavorite(item.id, trackNum) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }

    if (showAuthDialog) {
        AuthDialog(
            viewModel = viewModel,
            onDismiss = { showAuthDialog = false }
        )
    }

    if (showImportExportDialog) {
        ImportExportDialog(
            viewModel = viewModel,
            initialTargetCategory = importExportTargetCategory,
            initialTab = importExportInitialTab,
            onDismiss = { showImportExportDialog = false }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            viewModel = viewModel,
            onOpenImportExport = {
                importExportTargetCategory = null
                importExportInitialTab = 0
                showImportExportDialog = true
            },
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (isVisualSearchActive) {
        VisualSearchDialog(
            viewModel = viewModel,
            onDismiss = { showVisualSearchDialog = false }
        )
    }
}


@Composable
fun StatBox(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, DarkCardBorder, RoundedCornerShape(12.dp)),
        color = DarkSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = title, fontSize = 11.sp, color = OnDarkTextMuted)
                Text(
                    text = value,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = OnDarkTextPrimary
                )
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun InProgressCarouselCard(
    media: MediaItem,
    onClick: () -> Unit,
    onIncrement: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(4.dp, media.status.color, RoundedCornerShape(14.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(DarkBackground)
            ) {
                if (!media.backdropUrl.isNullOrBlank() || !media.thumbnailUrl.isNullOrBlank()) {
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

                // Category tag
                Box(
                    modifier = Modifier
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(media.category.color)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = media.category.displayName,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                val carouselDisplayTitle = if (media.category == MediaType.MUSIC && !media.creator.isNullOrEmpty()) {
                    "${media.creator} - ${media.title}"
                } else {
                    media.title
                }
                Text(
                    text = carouselDisplayTitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnDarkTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (!media.releaseYear.isNullOrEmpty()) {
                    Text(
                        text = media.releaseYear!!,
                        fontSize = 10.sp,
                        color = OnDarkTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (media.category.hasProgressTracking) {
                    val seasons = if (media.category == MediaType.TV_SHOW || media.category == MediaType.ANIME) media.getSeasons() else emptyList()
                    val seasonProg = if (seasons.isNotEmpty()) media.getSeasonProgress() else null
                    val progressDisplay = if (seasonProg != null) {
                        "${seasonProg.currentFormatted} (${media.progress}/${media.totalProgress})"
                    } else if (media.totalProgress > 0) {
                        "${media.progress}/${media.totalProgress}"
                    } else {
                        "${media.progress}"
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = progressDisplay,
                            fontSize = 10.sp,
                            color = OnDarkTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = onIncrement,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(media.category.color.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Increment",
                                tint = media.category.color,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (media.timesWatched > 0) "${media.timesWatched}x ${media.category.getTimesConsumedVerb()}" else "${media.category.getActionLabel()}ing",
                            fontSize = 11.sp,
                            color = media.category.color,
                            fontWeight = FontWeight.Medium
                        )

                        IconButton(
                            onClick = onIncrement,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(media.category.color.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add watch",
                                tint = media.category.color,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
