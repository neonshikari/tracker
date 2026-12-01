package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.MediaStatus
import com.example.data.MediaType
import com.example.data.SearchResultItem
import com.example.network.VisualSearchResult
import com.example.ui.theme.*
import com.example.viewmodel.MediaViewModel

@Composable
fun VisualSearchDialog(
    viewModel: MediaViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val visualSearchState by viewModel.visualSearchUiState.collectAsStateWithLifecycle()
    val allMedia by viewModel.allMedia.collectAsStateWithLifecycle()
    val activeSearchCategory by viewModel.internetSearchCategory.collectAsStateWithLifecycle()
    val libraryIds = remember(allMedia) { allMedia.map { it.id }.toSet() }
    var selectedCategory by remember { mutableStateOf(activeSearchCategory) }

    // Launcher for Real-Time Camera Photo
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.startVisualSearch(bitmap, selectedCategory)
        }
    }

    // Launcher for Uploaded Poster/Thumbnail from Gallery
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val bitmap = loadBitmapFromUri(context, uri)
            if (bitmap != null) {
                viewModel.startVisualSearch(bitmap, selectedCategory)
            } else {
                Toast.makeText(context, "Could not load selected image.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Dialog(
        onDismissRequest = {
            viewModel.clearVisualSearch()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, DarkCardBorder, RoundedCornerShape(24.dp)),
            color = DarkSurface
        ) {
            when (val state = visualSearchState) {
                is MediaViewModel.VisualSearchUiState.Idle -> {
                    VisualSearchOptionPicker(
                        selectedCategory = selectedCategory,
                        onCategorySelected = { selectedCategory = it },
                        onScanCamera = { cameraLauncher.launch(null) },
                        onUploadGallery = { galleryLauncher.launch("image/*") },
                        onClose = onDismiss
                    )
                }
                is MediaViewModel.VisualSearchUiState.Analyzing -> {
                    VisualSearchAnalyzingView(
                        bitmap = state.bitmap,
                        onCancel = {
                            viewModel.clearVisualSearch()
                            onDismiss()
                        }
                    )
                }
                is MediaViewModel.VisualSearchUiState.Result -> {
                    VisualSearchResultWindow(
                        result = state.result,
                        libraryIds = libraryIds,
                        onAdd = { item, status ->
                            viewModel.addFromSearchResult(item, status)
                            Toast.makeText(context, "Added '${item.title}' to library!", Toast.LENGTH_SHORT).show()
                            viewModel.clearVisualSearch()
                            onDismiss()
                        },
                        onRefineQuery = { newQuery, newCategory ->
                            selectedCategory = newCategory
                            viewModel.reSearchVisualQuery(newQuery, state.result.bitmap, newCategory)
                        },
                        onClose = {
                            viewModel.clearVisualSearch()
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun VisualSearchOptionPicker(
    selectedCategory: MediaType,
    onCategorySelected: (MediaType) -> Unit,
    onScanCamera: () -> Unit,
    onUploadGallery: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PurplePrimary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CenterFocusWeak,
                        contentDescription = null,
                        tint = PurplePrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Visual Search",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnDarkTextPrimary
                    )
                    Text(
                        text = "Search media by camera photo or poster",
                        fontSize = 12.sp,
                        color = OnDarkTextMuted
                    )
                }
            }

            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = OnDarkTextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Target Category Picker (single-category enforced)
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Search In Category",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = OnDarkTextSecondary,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            CategoryFilterRow(
                selectedCategory = selectedCategory,
                onCategorySelected = { picked ->
                    if (picked != null) onCategorySelected(picked)
                },
                showAllOption = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("visual_search_category_picker")
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Option 1: Camera Photo
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, PurplePrimary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .clickable { onScanCamera() }
                .testTag("visual_search_camera_button"),
            color = DarkSurfaceVariant
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(PurplePrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = null,
                        tint = OnDarkTextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Scan with Camera",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnDarkTextPrimary
                    )
                    Text(
                        text = "Take a real-time photo of a poster, cover art, or text",
                        fontSize = 12.sp,
                        color = OnDarkTextMuted
                    )
                }

                Icon(
                    imageVector = Icons.Default.ArrowForwardIos,
                    contentDescription = null,
                    tint = PurplePrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Option 2: Gallery Poster Upload
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, DarkCardBorder, RoundedCornerShape(16.dp))
                .clickable { onUploadGallery() }
                .testTag("visual_search_gallery_button"),
            color = DarkSurfaceVariant
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(DarkBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = PurplePrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Upload Poster / Thumbnail",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnDarkTextPrimary
                    )
                    Text(
                        text = "Choose an image file from your device gallery",
                        fontSize = 12.sp,
                        color = OnDarkTextMuted
                    )
                }

                Icon(
                    imageVector = Icons.Default.ArrowForwardIos,
                    contentDescription = null,
                    tint = OnDarkTextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun VisualSearchAnalyzingView(
    bitmap: Bitmap,
    onCancel: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition()
    val scanOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recognizing Content...",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = OnDarkTextPrimary
            )

            IconButton(onClick = onCancel) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Cancel", tint = OnDarkTextMuted)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Image Canvas with Scanning Laser Line
        Box(
            modifier = Modifier
                .size(160.dp, 220.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(2.dp, PurplePrimary, RoundedCornerShape(16.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Scanning",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Laser scan overlay line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .align(Alignment.TopCenter)
                    .offset(y = (scanOffset * 216).dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, PurplePrimary, Color.Cyan, PurplePrimary, Color.Transparent)
                        )
                    )
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        CircularProgressIndicator(
            modifier = Modifier.size(28.dp),
            color = PurplePrimary,
            strokeWidth = 3.dp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Analyzing image text & features with ML Kit...",
            fontSize = 13.sp,
            color = OnDarkTextPrimary,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = "Fast, on-device recognition without external AI API",
            fontSize = 11.sp,
            color = OnDarkTextMuted
        )
    }
}

@Composable
private fun VisualSearchResultWindow(
    result: VisualSearchResult,
    libraryIds: Set<String>,
    onAdd: (SearchResultItem, MediaStatus) -> Unit,
    onRefineQuery: (String, MediaType) -> Unit,
    onClose: () -> Unit
) {
    var selectedIndex by remember(result.matchedItems) { mutableIntStateOf(0) }
    var isEditingQuery by remember { mutableStateOf(false) }
    var queryInput by remember(result.extractedQuery) { mutableStateOf(result.extractedQuery) }
    var resultCategory by remember(result.category) { mutableStateOf(result.category) }
    var showStatusDropdown by remember { mutableStateOf(false) }

    val matchedItem = result.matchedItems.getOrNull(selectedIndex)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PurplePrimary.copy(alpha = 0.2f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Recognized!", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PurplePrimary)
                    }
                }
            }

            IconButton(onClick = onClose) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = OnDarkTextMuted)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Captured Thumbnail + Recognized Query Header
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, DarkCardBorder, RoundedCornerShape(12.dp)),
            color = DarkSurfaceVariant
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Uploaded/Captured Thumbnail Preview
                Image(
                    bitmap = result.bitmap.asImageBitmap(),
                    contentDescription = "Uploaded",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp, 60.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .border(1.dp, PurplePrimary, RoundedCornerShape(6.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text("Detected from Poster:", fontSize = 10.sp, color = OnDarkTextMuted)

                    if (isEditingQuery) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = queryInput,
                                onValueChange = { queryInput = it },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, color = OnDarkTextPrimary),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PurplePrimary,
                                    unfocusedBorderColor = DarkCardBorder
                                )
                            )
                            IconButton(onClick = {
                                isEditingQuery = false
                                onRefineQuery(queryInput, resultCategory)
                            }) {
                                Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = PurplePrimary)
                            }
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (result.extractedQuery.isBlank()) "No printed title text detected" else "\"${result.extractedQuery}\"",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnDarkTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { isEditingQuery = true },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Query", tint = PurplePrimary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Switch Category directly from Visual Search Results
        CategoryFilterRow(
            selectedCategory = resultCategory,
            onCategorySelected = { picked ->
                if (picked != null && picked != resultCategory) {
                    resultCategory = picked
                    onRefineQuery(queryInput.ifBlank { result.extractedQuery }, picked)
                }
            },
            showAllOption = false,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("visual_search_result_category_picker")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Content Match Card or No Match State
        if (result.matchedItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(DarkSurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                    Icon(imageVector = Icons.Default.SearchOff, contentDescription = null, tint = OnDarkTextMuted, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No exact internet media match found for this poster.",
                        fontSize = 13.sp,
                        color = OnDarkTextMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = { isEditingQuery = true }) {
                        Text("Tap to edit search title", color = PurplePrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // Multiple Matches Selector Tabs (if more than 1 result)
            if (result.matchedItems.size > 1) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(result.matchedItems, key = { _, item -> item.id }) { idx, item ->
                        val isSel = idx == selectedIndex
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSel) PurplePrimary else DarkSurfaceVariant,
                            modifier = Modifier.clickable { selectedIndex = idx }
                        ) {
                            Text(
                                text = "${idx + 1}. ${item.title}",
                                fontSize = 11.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSel) Color.White else OnDarkTextSecondary,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Primary Content Card Preview Window
            if (matchedItem != null) {
                val isAlreadyAdded = libraryIds.contains(matchedItem.id)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.5.dp, PurplePrimary.copy(alpha = 0.6f), RoundedCornerShape(18.dp)),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            // Media Poster Image
                            Box(
                                modifier = Modifier
                                    .width(72.dp)
                                    .height(104.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(DarkBackground),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!matchedItem.thumbnailUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(matchedItem.thumbnailUrl)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = matchedItem.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = matchedItem.category.getIcon(),
                                        contentDescription = matchedItem.category.displayName,
                                        tint = matchedItem.category.color,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = matchedItem.category.color.copy(alpha = 0.2f),
                                        modifier = Modifier.padding(end = 6.dp)
                                    ) {
                                        Text(
                                            text = matchedItem.category.displayName,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = matchedItem.category.color,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }

                                    if (!matchedItem.releaseYear.isNullOrEmpty()) {
                                        Text(
                                            text = matchedItem.releaseYear!!,
                                            fontSize = 11.sp,
                                            color = OnDarkTextSecondary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = matchedItem.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OnDarkTextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                if (!matchedItem.creator.isNullOrEmpty()) {
                                    Text(
                                        text = matchedItem.creator!!,
                                        fontSize = 11.sp,
                                        color = OnDarkTextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (!matchedItem.synopsis.isNullOrEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = matchedItem.synopsis!!,
                                        fontSize = 11.sp,
                                        color = OnDarkTextSecondary,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Actions: Add to Library or Don't Add / Cancel
        if (matchedItem != null) {
            val isAlreadyAdded = libraryIds.contains(matchedItem.id)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // "Don't Add" / "Cancel" Button
                OutlinedButton(
                    onClick = onClose,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = OnDarkTextSecondary),
                    border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.horizontalGradient(listOf(DarkCardBorder, DarkCardBorder)))
                ) {
                    Text("Don't Add", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                // "Add to Library" Button
                if (isAlreadyAdded) {
                    Button(
                        onClick = onClose,
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StatusCompleted.copy(alpha = 0.3f))
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = StatusCompleted, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("In Library", color = StatusCompleted, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Box(modifier = Modifier.weight(1.2f)) {
                        Button(
                            onClick = { showStatusDropdown = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = OnDarkTextPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add to Library", color = OnDarkTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        DropdownMenu(
                            expanded = showStatusDropdown,
                            onDismissRequest = { showStatusDropdown = false },
                            modifier = Modifier.background(DarkSurfaceVariant)
                        ) {
                            Text(
                                text = "Select status:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnDarkTextMuted,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                            MediaStatus.entries.forEach { status ->
                                DropdownMenuItem(
                                    text = { Text(status.displayName, color = status.color, fontSize = 13.sp) },
                                    onClick = {
                                        showStatusDropdown = false
                                        onAdd(matchedItem, status)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Button(
                onClick = onClose,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant)
            ) {
                Text("Close Window", color = OnDarkTextPrimary, fontSize = 13.sp)
            }
        }
    }
}

private fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, _, _ ->
                decoder.isMutableRequired = true
            }
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    } catch (e: Exception) {
        null
    }
}
