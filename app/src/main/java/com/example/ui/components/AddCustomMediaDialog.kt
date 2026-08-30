package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.MediaStatus
import com.example.data.MediaType
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCustomMediaDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        category: MediaType,
        status: MediaStatus,
        totalProgress: Int,
        initialProgress: Int,
        rating: Float,
        creator: String?,
        releaseYear: String?,
        synopsis: String?,
        notes: String?,
        timesWatched: Int
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(MediaType.MOVIE) }
    var selectedStatus by remember { mutableStateOf(MediaStatus.IN_PROGRESS) }
    var totalProgressText by remember { mutableStateOf("12") }
    var currentProgressText by remember { mutableStateOf("0") }
    var timesWatchedText by remember { mutableStateOf("0") }
    var rating by remember { mutableFloatStateOf(0.0f) }
    var creator by remember { mutableStateOf("") }
    var releaseYear by remember { mutableStateOf("2026") }
    var synopsis by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var categoryExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, DarkCardBorder, RoundedCornerShape(20.dp)),
            color = DarkSurface
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Add Custom Media",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = OnDarkTextPrimary
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = OnDarkTextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanPrimary,
                        unfocusedBorderColor = DarkCardBorder,
                        focusedLabelColor = CyanPrimary,
                        unfocusedLabelColor = OnDarkTextMuted,
                        focusedTextColor = OnDarkTextPrimary,
                        unfocusedTextColor = OnDarkTextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Category Selector Dropdown
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedCategory.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, true)
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanPrimary,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = OnDarkTextPrimary,
                            unfocusedTextColor = OnDarkTextPrimary
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false },
                        modifier = Modifier.background(DarkSurfaceVariant)
                    ) {
                        MediaType.entries.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.displayName, color = OnDarkTextPrimary) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = category.getIcon(),
                                        contentDescription = null,
                                        tint = category.color,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    selectedCategory = category
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Status Selector Dropdown
                ExposedDropdownMenuBox(
                    expanded = statusExpanded,
                    onExpandedChange = { statusExpanded = !statusExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedStatus.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Status") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, true)
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanPrimary,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = OnDarkTextPrimary,
                            unfocusedTextColor = OnDarkTextPrimary
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = statusExpanded,
                        onDismissRequest = { statusExpanded = false },
                        modifier = Modifier.background(DarkSurfaceVariant)
                    ) {
                        MediaStatus.entries.forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status.displayName, color = status.color) },
                                onClick = {
                                    selectedStatus = status
                                    statusExpanded = false
                                }
                            )
                        }
                    }
                }

                // Progress Inputs (Hidden for Movie category)
                if (selectedCategory.hasProgressTracking) {
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = currentProgressText,
                            onValueChange = { currentProgressText = it },
                            label = { Text("Current Progress") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanPrimary,
                                unfocusedBorderColor = DarkCardBorder,
                                focusedTextColor = OnDarkTextPrimary,
                                unfocusedTextColor = OnDarkTextPrimary
                            )
                        )

                        OutlinedTextField(
                            value = totalProgressText,
                            onValueChange = { totalProgressText = it },
                            label = { Text("Total (${selectedCategory.unitLabel})") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanPrimary,
                                unfocusedBorderColor = DarkCardBorder,
                                focusedTextColor = OnDarkTextPrimary,
                                unfocusedTextColor = OnDarkTextPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Creator & Release Year
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = creator,
                        onValueChange = { creator = it },
                        label = { Text("Author / Studio") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanPrimary,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = OnDarkTextPrimary,
                            unfocusedTextColor = OnDarkTextPrimary
                        )
                    )

                    OutlinedTextField(
                        value = releaseYear,
                        onValueChange = { releaseYear = it },
                        label = { Text("Year") },
                        singleLine = true,
                        modifier = Modifier.weight(0.6f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanPrimary,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = OnDarkTextPrimary,
                            unfocusedTextColor = OnDarkTextPrimary
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Times Watched / Consumed
                OutlinedTextField(
                    value = timesWatchedText,
                    onValueChange = { timesWatchedText = it },
                    label = { Text("Times ${selectedCategory.getTimesConsumedVerb().replaceFirstChar { it.uppercase() }}") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanPrimary,
                        unfocusedBorderColor = DarkCardBorder,
                        focusedTextColor = OnDarkTextPrimary,
                        unfocusedTextColor = OnDarkTextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Rating Picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (rating > 0f) "Rating: ${String.format(java.util.Locale.US, "%.1f", rating)} / 5.0" else "Rating: Unrated (Optional)",
                        fontSize = 13.sp,
                        color = if (rating > 0f) AmberTertiary else OnDarkTextSecondary
                    )

                    if (rating > 0f) {
                        TextButton(onClick = { rating = 0.0f }) {
                            Text("Clear", fontSize = 12.sp, color = OnDarkTextMuted)
                        }
                    }
                }
                RatingStars(
                    rating = rating,
                    starSize = 24.dp,
                    isEditable = true,
                    onRatingChanged = { rating = it },
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Synopsis
                OutlinedTextField(
                    value = synopsis,
                    onValueChange = { synopsis = it },
                    label = { Text("Synopsis / Summary") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanPrimary,
                        unfocusedBorderColor = DarkCardBorder,
                        focusedTextColor = OnDarkTextPrimary,
                        unfocusedTextColor = OnDarkTextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            val total = if (selectedCategory.hasProgressTracking) (totalProgressText.toIntOrNull() ?: 0) else 0
                            val current = if (selectedCategory.hasProgressTracking) (currentProgressText.toIntOrNull() ?: 0) else 0
                            val timesWatched = timesWatchedText.toIntOrNull() ?: (if (selectedStatus == MediaStatus.COMPLETED) 1 else 0)
                            onConfirm(
                                title.trim(),
                                selectedCategory,
                                selectedStatus,
                                total,
                                current,
                                rating,
                                creator.ifBlank { null },
                                releaseYear.ifBlank { null },
                                synopsis.ifBlank { null },
                                notes.ifBlank { null },
                                timesWatched
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary)
                ) {
                    Text("Save to Library", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
