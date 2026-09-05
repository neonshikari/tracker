package com.example.data

enum class SortOption(val displayName: String) {
    DATE_ADDED("Date Added"),
    DATE_UPDATED("Recently Updated"),
    RELEASE_DATE("Release Year"),
    TITLE("Title"),
    RATING("Rating"),
    PROGRESS("Progress");
}

enum class SortDirection {
    ASCENDING,
    DESCENDING;

    fun toggle(): SortDirection = if (this == ASCENDING) DESCENDING else ASCENDING
}
