package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SortDirection
import com.example.data.SortOption
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.OnDarkTextMuted
import com.example.ui.theme.OnDarkTextPrimary
import com.example.ui.theme.OnDarkTextSecondary
import com.example.ui.theme.PurplePrimary

@Composable
fun SortControlRow(
    selectedSortOption: SortOption,
    sortDirection: SortDirection,
    onSortOptionSelected: (SortOption) -> Unit,
    onToggleDirection: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Sort,
                contentDescription = "Sort library",
                tint = PurplePrimary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "SORT BY",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = OnDarkTextMuted,
                letterSpacing = 1.5.sp
            )
        }

        // Horizontal Quick Chips for Sort Options
        Row(
            modifier = Modifier
                .horizontalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SortOption.entries.forEach { option ->
                val isSelected = selectedSortOption == option
                FilterChip(
                    selected = isSelected,
                    onClick = { onSortOptionSelected(option) },
                    label = {
                        Text(
                            text = if (isSelected) "${option.displayName} ${if (sortDirection == SortDirection.DESCENDING) "↓" else "↑"}" else option.displayName,
                            fontSize = 11.sp
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = DarkSurfaceVariant,
                        labelColor = OnDarkTextMuted,
                        selectedContainerColor = PurplePrimary,
                        selectedLabelColor = Color.Black
                    )
                )
            }
        }
    }
}
