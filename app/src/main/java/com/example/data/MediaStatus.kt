package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class MediaStatus(
    val displayName: String,
    val color: Color
) {
    IN_PROGRESS("In Progress", StatusInProgress),
    PLAN_TO_WATCH("Wishlist", StatusPlanToWatch),
    COMPLETED("Completed", StatusCompleted),
    ON_HOLD("On Hold", StatusOnHold),
    DROPPED("Dropped", StatusDropped),
    UNTRACKED("Untracked", Color.Transparent)
}
