package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.MediaItem
import com.example.data.MediaType
import com.example.ui.components.AuthDialog
import com.example.ui.components.CollectionBreadcrumbHeader
import com.example.ui.components.FilterControlsBar
import com.example.ui.components.ImportExportDialog
import com.example.ui.components.MediaCard
import com.example.ui.components.SettingsDialog
import com.example.ui.components.VerticalCollectionsList
import com.example.ui.components.VisualSearchDialog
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
    val isViewingAllCollection by viewModel.isViewingAllCollection.collectAsStateWithLifecycle()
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
    val isInsideCollection = selectedCategory != null || isViewingAllCollection
    val showFilteredFeed = isInsideCollection || selectedStatus != null || searchQuery.isNotBlank()

    BackHandler(enabled = isInsideCollection) {
        viewModel.returnToCollectionsDirectory()
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBackground)
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 16.dp, top = 14.dp, bottom = 10.dp)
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
                                fontWeight = FontWeight.Bold,
                                color = OnDarkTextPrimary,
                                letterSpacing = (-1.2).sp
                            )
                            Text(
                                text = ".",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = PurplePrimary
                            )
                        }
                        Text(
                            text = "PERSONAL MEDIA JOURNAL",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = OnDarkTextMuted,
                            letterSpacing = 1.6.sp
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                importExportTargetCategory = selectedCategory
                                importExportInitialTab = 0
                                showImportExportDialog = true
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_import_export_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(DarkSurface)
                                    .border(1.dp, DarkCardBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SwapVert,
                                    contentDescription = "Import and Export CSV",
                                    tint = OnDarkTextSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onNavigateToStats,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_stats_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(DarkSurface)
                                    .border(1.dp, DarkCardBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BarChart,
                                    contentDescription = "Analytics",
                                    tint = OnDarkTextSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = { showSettingsDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_settings_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(DarkSurface)
                                    .border(1.dp, DarkCardBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Settings",
                                    tint = OnDarkTextSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = { showAuthDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_account_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(DarkSurface)
                                    .border(
                                        width = 1.5.dp,
                                        color = if (currentUser != null) PurplePrimary else DarkCardBorder,
                                        shape = CircleShape
                                    ),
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
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToSearch,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("home_discover_fab"),
                shape = RoundedCornerShape(16.dp),
                containerColor = PurplePrimary,
                contentColor = Color.Black,
                icon = { Icon(Icons.Default.Search, contentDescription = "Discover Media") },
                text = {
                    Text(
                        text = "Discover",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 4.dp, bottom = 128.dp)
        ) {
            // Active Track Section Header and Quick Carousel (Only on Collections Directory when unfiltered)
            if (inProgressMedia.isNotEmpty() && !showFilteredFeed) {
                item {
                    Column(modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ACTIVE TRACK",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnDarkTextMuted,
                                letterSpacing = 1.6.sp
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = PurplePrimary.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, PurplePrimary.copy(alpha = 0.3f))
                            ) {
                                Text(
                                    text = "${inProgressMedia.size} IN PROGRESS",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = PurplePrimary,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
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

            // Always-visible Status & Sort By Dropdowns + Quick Library Search
            item {
                Column(modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)) {
                    FilterControlsBar(
                        selectedStatus = selectedStatus,
                        onStatusSelected = { viewModel.selectStatus(it) },
                        selectedSortOption = selectedSortOption,
                        sortDirection = sortDirection,
                        onSortOptionSelected = { viewModel.selectSortOption(it) },
                        onToggleDirection = { viewModel.toggleSortDirection() }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Editorial Library Filter Search Trigger
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showSearchBar = !showSearchBar }
                            .testTag("home_search_toggle_button"),
                        shape = RoundedCornerShape(14.dp),
                        color = DarkSurface,
                        border = BorderStroke(
                            1.dp,
                            if (showSearchBar || searchQuery.isNotBlank()) PurplePrimary.copy(alpha = 0.55f) else DarkCardBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = if (showSearchBar || searchQuery.isNotBlank()) PurplePrimary else OnDarkTextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (searchQuery.isNotBlank()) "Filtering: \"$searchQuery\"" else "Filter tracked library...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = if (searchQuery.isNotBlank()) OnDarkTextPrimary else OnDarkTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (searchQuery.isNotBlank()) {
                                Text(
                                    text = "${filteredMedia.size} found",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PurplePrimary
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = showSearchBar) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.updateSearchQuery(it) },
                            placeholder = {
                                Text(
                                    text = "Search by title, creator, or genre...",
                                    fontSize = 13.sp,
                                    color = OnDarkTextMuted
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { viewModel.updateSearchQuery("") },
                                        modifier = Modifier.testTag("home_search_clear_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear library filter",
                                            tint = OnDarkTextMuted
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("home_search_input"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PurplePrimary,
                                unfocusedBorderColor = DarkCardBorder,
                                focusedContainerColor = DarkSurface,
                                unfocusedContainerColor = DarkSurface,
                                focusedTextColor = OnDarkTextPrimary,
                                unfocusedTextColor = OnDarkTextPrimary
                            )
                        )
                    }
                }
            }

            if (!showFilteredFeed) {
                // Vertical Collections List
                item {
                    VerticalCollectionsList(
                        allMedia = allMedia,
                        onOpenAllCollection = { viewModel.openAllCollection() },
                        onSelectCategory = { category -> viewModel.selectCategory(category) }
                    )
                }
            } else {
                // Breadcrumb back to Collections when drilled into a category or All Library
                if (isInsideCollection) {
                    item {
                        CollectionBreadcrumbHeader(
                            selectedCategory = selectedCategory,
                            itemCount = filteredMedia.size,
                            onBackToCollections = { viewModel.returnToCollectionsDirectory() },
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }

                // Filtered Media Cards List
                if (filteredMedia.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = DarkSurface,
                            border = BorderStroke(1.dp, DarkCardBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(PurplePrimary.copy(alpha = 0.12f))
                                        .border(1.dp, PurplePrimary.copy(alpha = 0.3f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = selectedCategory?.getIcon() ?: Icons.Default.Search,
                                        contentDescription = null,
                                        tint = selectedCategory?.color ?: PurplePrimary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = if (allMedia.isEmpty()) "Your shelf is empty" else "No matching items",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnDarkTextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (allMedia.isEmpty()) {
                                        "Tap Discover below or import a .csv backup to populate this collection."
                                    } else {
                                        "Try adjusting the status filter or search query."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnDarkTextMuted
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (selectedStatus != null || searchQuery.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = {
                                                viewModel.selectStatus(null)
                                                viewModel.updateSearchQuery("")
                                            },
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, DarkCardBorder),
                                            colors = ButtonDefaults.outlinedButtonColors(containerColor = DarkSurfaceVariant)
                                        ) {
                                            Text("Reset Filters", color = OnDarkTextPrimary)
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            importExportTargetCategory = selectedCategory
                                            importExportInitialTab = 1
                                            showImportExportDialog = true
                                        },
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("empty_state_import_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, PurplePrimary.copy(alpha = 0.5f)),
                                        colors = ButtonDefaults.outlinedButtonColors(containerColor = DarkSurfaceVariant)
                                    ) {
                                        Text("Import .CSV", color = PurplePrimary, fontWeight = FontWeight.SemiBold)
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
fun InProgressCarouselCard(
    media: MediaItem,
    onClick: () -> Unit,
    onIncrement: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(172.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, media.status.color.copy(alpha = 0.5f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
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
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = media.category.getIcon(),
                            contentDescription = null,
                            tint = media.category.color.copy(alpha = 0.6f),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    DarkSurface.copy(alpha = 0.85f)
                                )
                            )
                        )
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    shape = RoundedCornerShape(6.dp),
                    color = media.category.color
                ) {
                    Text(
                        text = media.category.displayName,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                val carouselDisplayTitle = if (media.category == MediaType.MUSIC && !media.creator.isNullOrEmpty()) {
                    "${media.creator} - ${media.title}"
                } else {
                    media.title
                }
                Text(
                    text = carouselDisplayTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnDarkTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (!media.releaseYear.isNullOrEmpty()) {
                    Text(
                        text = media.releaseYear,
                        fontSize = 10.sp,
                        color = OnDarkTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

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
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = OnDarkTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = onIncrement,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(media.category.color.copy(alpha = 0.18f))
                                    .border(1.dp, media.category.color.copy(alpha = 0.4f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Increment",
                                    tint = media.category.color,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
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
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        IconButton(
                            onClick = onIncrement,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(media.category.color.copy(alpha = 0.18f))
                                    .border(1.dp, media.category.color.copy(alpha = 0.4f), CircleShape),
                                contentAlignment = Alignment.Center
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
}
