package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.example.data.MediaStatus
import com.example.data.SearchResultItem
import androidx.compose.material.icons.filled.PhotoCamera
import com.example.ui.components.CategoryFilterRow
import com.example.ui.components.VisualSearchDialog
import com.example.ui.theme.*
import com.example.viewmodel.MediaViewModel

@Composable
fun SearchScreen(
    viewModel: MediaViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (String) -> Unit = {},
    onOpenAddCustomDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val searchQuery by viewModel.internetSearchQuery.collectAsStateWithLifecycle()
    val searchCategory by viewModel.internetSearchCategory.collectAsStateWithLifecycle()
    val musicSearchOption by viewModel.internetSearchMusicOption.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()
    val userLibrary by viewModel.allMedia.collectAsStateWithLifecycle()
    val visualSearchUiState by viewModel.visualSearchUiState.collectAsStateWithLifecycle()

    var showVisualSearchDialog by remember { mutableStateOf(false) }

    val isVisualSearchActive = showVisualSearchDialog || visualSearchUiState !is MediaViewModel.VisualSearchUiState.Idle

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBackground)
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(48.dp)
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
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = OnDarkTextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Discover & Add Media",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = OnDarkTextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateInternetSearchQuery(it) },
                    placeholder = { Text("Search movies, TV, games, books, music...", fontSize = 13.sp, color = OnDarkTextMuted) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = PurplePrimary)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateInternetSearchQuery("") }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = OnDarkTextMuted
                                )
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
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

                CategoryFilterRow(
                    selectedCategory = searchCategory,
                    onCategorySelected = { selected ->
                        if (selected != null) {
                            viewModel.selectInternetSearchCategory(selected)
                        }
                    },
                    showAllOption = false
                )

                if (searchCategory == com.example.data.MediaType.MUSIC) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        com.example.data.MusicSearchOption.entries.forEach { option ->
                            val isSelected = option == musicSearchOption
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.selectInternetSearchMusicOption(option) },
                                label = { Text(option.displayName, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PurplePrimary,
                                    selectedLabelColor = Color.Black,
                                    containerColor = DarkSurface,
                                    labelColor = OnDarkTextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    borderColor = if (isSelected) PurplePrimary else DarkCardBorder,
                                    enabled = true,
                                    selected = isSelected
                                )
                            )
                        }
                    }
                }
            }
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Visual Search Action Card Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, PurplePrimary.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                color = DarkSurface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(PurplePrimary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = null,
                                tint = PurplePrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Visual Camera Search",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnDarkTextPrimary
                            )
                            Text(
                                text = "Scan poster, thumbnail, photo or printed title",
                                fontSize = 11.sp,
                                color = OnDarkTextMuted
                            )
                        }
                    }

                    Button(
                        onClick = { showVisualSearchDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                    ) {
                        Text("Scan", fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Custom Add Entry Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, DarkCardBorder, RoundedCornerShape(12.dp)),
                color = DarkSurface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Can't find what you're looking for?",
                            fontSize = 12.sp,
                            color = OnDarkTextMuted
                        )
                        Text(
                            text = "+ Create Custom Media Entry",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PurplePrimary
                        )
                    }

                    Button(
                        onClick = onOpenAddCustomDialog,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant)
                    ) {
                        Text("Custom", fontSize = 12.sp, color = OnDarkTextPrimary)
                    }
                }
            }


            Spacer(modifier = Modifier.height(8.dp))

            if (isSearching) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PurplePrimary)
                }
            } else if (searchResults.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isBlank()) "Type in search bar to discover media" else "No media results found for '$searchQuery'",
                        color = OnDarkTextMuted,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 30.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(searchResults, key = { it.id }) { item ->
                        val trackedItem = userLibrary.find { it.id == item.id }

                        SearchResultCard(
                            item = item,
                            trackedItem = trackedItem,
                            onAdd = { status ->
                                viewModel.addFromSearchResult(item, status = status)
                            },
                            onClick = {
                                onNavigateToDetail(item.id)
                            },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }

    if (isVisualSearchActive) {
        VisualSearchDialog(
            viewModel = viewModel,
            onDismiss = { showVisualSearchDialog = false }
        )
    }
}


@Composable
fun SearchResultCard(
    item: SearchResultItem,
    trackedItem: MediaItem?,
    onAdd: (MediaStatus) -> Unit,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showStatusPicker by remember { mutableStateOf(false) }
    
    val borderColor = trackedItem?.status?.color?.copy(alpha = 0.65f) ?: DarkCardBorder

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Image Cover (Uncropped via ContentScale.Fit, empty space matches app theme background)
            Box(
                modifier = Modifier
                    .width(62.dp)
                    .height(90.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkBackground)
                    .border(1.dp, DarkCardBorder, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (!item.thumbnailUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(item.thumbnailUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = item.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = item.category.getIcon(),
                        contentDescription = item.category.displayName,
                        tint = item.category.color,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = item.category.color.copy(alpha = 0.2f),
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Text(
                            text = item.category.displayName,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = item.category.color,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    if (!item.releaseYear.isNullOrEmpty()) {
                        Text(text = item.releaseYear!!, fontSize = 11.sp, color = OnDarkTextSecondary)
                    }
                }
                val displayTitle = if (item.category == com.example.data.MediaType.MUSIC && !item.creator.isNullOrEmpty()) {
                    "${item.creator} - ${item.title}"
                } else {
                    item.title
                }
                Text(
                    text = displayTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnDarkTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (!item.synopsis.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.synopsis!!,
                        fontSize = 11.sp,
                        color = OnDarkTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Action Button
            if (trackedItem != null) {
                Surface(
                    shape = CircleShape,
                    color = trackedItem.status.color.copy(alpha = 0.2f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Added",
                        tint = trackedItem.status.color,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
            } else {
                Box {
                    Button(
                        onClick = { showStatusPicker = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Track", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    DropdownMenu(
                        expanded = showStatusPicker,
                        onDismissRequest = { showStatusPicker = false },
                        modifier = Modifier.background(DarkSurfaceVariant)
                    ) {
                        Text(
                            text = "Add to status:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnDarkTextMuted,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                        MediaStatus.entries.forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status.displayName, color = status.color, fontSize = 13.sp) },
                                onClick = {
                                    onAdd(status)
                                    showStatusPicker = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
