package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaStatus
import com.example.data.SortDirection
import com.example.data.SortOption
import com.example.ui.theme.*

@Composable
fun FilterControlsBar(
    selectedStatus: MediaStatus?,
    onStatusSelected: (MediaStatus?) -> Unit,
    selectedSortOption: SortOption,
    sortDirection: SortDirection,
    onSortOptionSelected: (SortOption) -> Unit,
    onToggleDirection: () -> Unit,
    modifier: Modifier = Modifier
) {
    var statusExpanded by remember { mutableStateOf(false) }
    var sortExpanded by remember { mutableStateOf(false) }

    val statusArrowRotation by animateFloatAsState(
        targetValue = if (statusExpanded) 180f else 0f,
        label = "statusArrowRotation"
    )
    val sortArrowRotation by animateFloatAsState(
        targetValue = if (sortExpanded) 180f else 0f,
        label = "sortArrowRotation"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Status Dropdown Pill
        Box(modifier = Modifier.weight(1f)) {
            val statusAccent = selectedStatus?.color ?: PurplePrimary
            val statusBorder = if (selectedStatus != null) statusAccent.copy(alpha = 0.6f) else DarkCardBorder

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { statusExpanded = true }
                    .testTag("status_dropdown_button"),
                shape = RoundedCornerShape(14.dp),
                color = DarkSurface,
                border = BorderStroke(1.dp, statusBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(selectedStatus?.color ?: OnDarkTextMuted)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "STATUS",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = OnDarkTextMuted,
                                maxLines = 1
                            )
                            Text(
                                text = selectedStatus?.displayName ?: "All Statuses",
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = selectedStatus?.color ?: OnDarkTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Select status filter",
                        tint = OnDarkTextSecondary,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(statusArrowRotation)
                    )
                }
            }

            DropdownMenu(
                expanded = statusExpanded,
                onDismissRequest = { statusExpanded = false },
                modifier = Modifier
                    .background(DarkSurfaceVariant)
                    .border(1.dp, DarkCardBorder, RoundedCornerShape(12.dp))
            ) {
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(OnDarkTextMuted)
                            )
                            Text(
                                text = "All Statuses",
                                color = OnDarkTextPrimary,
                                fontWeight = if (selectedStatus == null) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                    },
                    trailingIcon = if (selectedStatus == null) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = PurplePrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else null,
                    modifier = Modifier.testTag("status_dropdown_item_all"),
                    onClick = {
                        onStatusSelected(null)
                        statusExpanded = false
                    }
                )

                HorizontalDivider(color = DarkCardBorder, modifier = Modifier.padding(vertical = 2.dp))

                MediaStatus.entries.forEach { status ->
                    val isSelected = selectedStatus == status
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(status.color)
                                )
                                Text(
                                    text = status.displayName,
                                    color = if (isSelected) status.color else OnDarkTextPrimary,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp
                                )
                            }
                        },
                        trailingIcon = if (isSelected) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = status.color,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        modifier = Modifier.testTag("status_dropdown_item_${status.name.lowercase()}"),
                        onClick = {
                            onStatusSelected(status)
                            statusExpanded = false
                        }
                    )
                }
            }
        }

        // Sort By Dropdown Pill + Integrated Direction Toggle
        Box(modifier = Modifier.weight(1.15f)) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                shape = RoundedCornerShape(14.dp),
                color = DarkSurface,
                border = BorderStroke(1.dp, DarkCardBorder)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp))
                            .clickable { sortExpanded = true }
                            .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp)
                            .testTag("sort_dropdown_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Sort,
                                contentDescription = null,
                                tint = PurplePrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "SORT BY",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = OnDarkTextMuted,
                                    maxLines = 1
                                )
                                Text(
                                    text = selectedSortOption.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnDarkTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Select sort option",
                            tint = OnDarkTextSecondary,
                            modifier = Modifier
                                .size(18.dp)
                                .rotate(sortArrowRotation)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(26.dp)
                            .background(DarkCardBorder)
                    )

                    Box(
                        modifier = Modifier
                            .size(width = 48.dp, height = 48.dp)
                            .clip(RoundedCornerShape(topEnd = 14.dp, bottomEnd = 14.dp))
                            .clickable { onToggleDirection() }
                            .testTag("sort_direction_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (sortDirection == SortDirection.DESCENDING) {
                                Icons.Default.ArrowDownward
                            } else {
                                Icons.Default.ArrowUpward
                            },
                            contentDescription = if (sortDirection == SortDirection.DESCENDING) {
                                "Sort descending"
                            } else {
                                "Sort ascending"
                            },
                            tint = PurplePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            DropdownMenu(
                expanded = sortExpanded,
                onDismissRequest = { sortExpanded = false },
                modifier = Modifier
                    .background(DarkSurfaceVariant)
                    .border(1.dp, DarkCardBorder, RoundedCornerShape(12.dp))
            ) {
                SortOption.entries.forEach { option ->
                    val isSelected = selectedSortOption == option
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option.displayName,
                                color = if (isSelected) PurplePrimary else OnDarkTextPrimary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        },
                        trailingIcon = if (isSelected) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = PurplePrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        modifier = Modifier.testTag("sort_dropdown_item_${option.name.lowercase()}"),
                        onClick = {
                            onSortOptionSelected(option)
                            sortExpanded = false
                        }
                    )
                }
            }
        }
    }
}
