package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.OnDarkTextMuted

@Composable
fun RatingStars(
    rating: Float, // 0.0 to 5.0
    modifier: Modifier = Modifier,
    maxStars: Int = 5,
    starSize: Dp = 16.dp,
    isEditable: Boolean = false,
    onRatingChanged: ((Float) -> Unit)? = null
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..maxStars) {
            val starValue = i.toFloat()
            val icon = when {
                rating >= starValue -> Icons.Default.Star
                rating >= starValue - 0.5f -> Icons.AutoMirrored.Filled.StarHalf
                else -> Icons.Outlined.Star
            }

            Icon(
                imageVector = icon,
                contentDescription = "Rating Star $i",
                tint = if (rating >= starValue - 0.5f) AmberTertiary else OnDarkTextMuted,
                modifier = Modifier
                    .size(starSize)
                    .then(
                        if (onRatingChanged != null) {
                            Modifier
                                .clickable {
                                    // If user taps the current full star, allow resetting to 0 or setting that rating
                                    onRatingChanged(starValue)
                                }
                        } else Modifier
                    )
            )
        }
    }
}
