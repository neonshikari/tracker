package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaItem
import com.example.data.MediaStatus
import com.example.data.MediaType
import com.example.ui.theme.*

@Composable
fun VerticalCollectionsList(
    allMedia: List<MediaItem>,
    onOpenAllCollection: () -> Unit,
    onSelectCategory: (MediaType) -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryStats = remember(allMedia) {
        MediaType.entries.associateWith { type ->
            val items = allMedia.filter { it.category == type }
            val active = items.count { it.status == MediaStatus.IN_PROGRESS }
            val completed = items.count { it.status == MediaStatus.COMPLETED }
            Triple(items.size, active, completed)
        }
    }

    val totalActive = remember(allMedia) {
        allMedia.count { it.status == MediaStatus.IN_PROGRESS }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "COLLECTIONS",
                style = MaterialTheme.typography.labelSmall,
                color = OnDarkTextMuted,
                letterSpacing = 1.6.sp
            )
            Text(
                text = "${MediaType.entries.size} SHELVES",
                style = MaterialTheme.typography.labelSmall,
                color = OnDarkTextMuted,
                letterSpacing = 1.2.sp
            )
        }

        // All Library Entry Row
        CollectionDirectoryRow(
            title = "All Library",
            subtitle = if (totalActive > 0) "$totalActive active across all categories" else "Browse your entire shelf",
            count = allMedia.size,
            icon = Icons.Default.GridView,
            accentColor = PurplePrimary,
            onClick = onOpenAllCollection,
            testTag = "collection_row_all"
        )

        // Category Rows (Vertical List)
        MediaType.entries.forEach { category ->
            val (count, active, completed) = categoryStats[category] ?: Triple(0, 0, 0)
            val subtitle = when {
                count == 0 -> "Empty shelf"
                active > 0 && completed > 0 -> "$active active • $completed finished"
                active > 0 -> "$active in progress"
                completed > 0 -> "$completed completed"
                else -> "$count saved"
            }

            CollectionDirectoryRow(
                title = category.displayName,
                subtitle = subtitle,
                count = count,
                icon = category.getIcon(),
                accentColor = category.color,
                onClick = { onSelectCategory(category) },
                testTag = "collection_row_${category.name.lowercase()}"
            )
        }
    }
}

@Composable
private fun CollectionDirectoryRow(
    title: String,
    subtitle: String,
    count: Int,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 58.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, DarkCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(28.dp)
                    .clip(CircleShape)
                    .background(if (count > 0) accentColor else DarkCardBorder)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(12.dp),
                color = accentColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = OnDarkTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = OnDarkTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (count > 0) accentColor.copy(alpha = 0.15f) else DarkSurfaceVariant,
                border = BorderStroke(
                    1.dp,
                    if (count > 0) accentColor.copy(alpha = 0.35f) else DarkCardBorder
                )
            ) {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (count > 0) accentColor else OnDarkTextMuted,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open $title",
                tint = OnDarkTextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun CollectionBreadcrumbHeader(
    selectedCategory: MediaType?,
    itemCount: Int,
    onBackToCollections: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = selectedCategory?.color ?: PurplePrimary
    val title = selectedCategory?.displayName ?: "All Library"
    val icon = selectedCategory?.getIcon() ?: Icons.Default.GridView

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onBackToCollections() }
                .testTag("back_to_collections_button"),
            shape = RoundedCornerShape(12.dp),
            color = DarkSurface,
            border = BorderStroke(1.dp, DarkCardBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Collections",
                    tint = OnDarkTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Collections",
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 12.sp,
                    color = OnDarkTextSecondary
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = accentColor.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "$title • $itemCount",
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }
        }
    }
}
