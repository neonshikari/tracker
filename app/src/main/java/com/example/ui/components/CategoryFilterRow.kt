package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaType
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.OnDarkTextMuted
import com.example.ui.theme.OnDarkTextPrimary

@Composable
fun CategoryFilterRow(
    selectedCategory: MediaType?,
    onCategorySelected: (MediaType?) -> Unit,
    modifier: Modifier = Modifier,
    showAllOption: Boolean = false
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (showAllOption) {
            // "All" chip
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onCategorySelected(null) },
                label = { Text("All Media", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.GridView,
                        contentDescription = "All categories",
                        modifier = Modifier.size(16.dp)
                    )
                },
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.testTag("category_chip_all"),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = DarkSurfaceVariant,
                    labelColor = OnDarkTextMuted,
                    selectedContainerColor = OnDarkTextPrimary,
                    selectedLabelColor = Color.Black,
                    selectedLeadingIconColor = Color.Black
                )
            )
        }

        MediaType.entries.forEach { category ->
            val isSelected = selectedCategory == category
            FilterChip(
                selected = isSelected,
                onClick = {
                    onCategorySelected(if (isSelected && showAllOption) null else category)
                },
                label = { Text(category.displayName, fontSize = 13.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = category.getIcon(),
                        contentDescription = category.displayName,
                        tint = if (isSelected) Color.Black else category.color,
                        modifier = Modifier.size(16.dp)
                    )
                },
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.testTag("category_chip_${category.name.lowercase()}"),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = DarkSurfaceVariant,
                    labelColor = OnDarkTextPrimary,
                    selectedContainerColor = category.color,
                    selectedLabelColor = Color.Black
                )
            )
        }
    }
}
