package com.example.data

enum class SortOption(val displayName: String) {
    DATE_ADDED("Date Added"),
    DATE_UPDATED("Recently Updated"),
    RELEASE_DATE("Release Year"),
    TITLE("Title"),
    RATING("Rating"),
    PROGRESS("Progress");

    fun getSortLabel(direction: SortDirection): String {
        return when (this) {
            DATE_ADDED -> if (direction == SortDirection.DESCENDING) "Newest Added" else "Oldest Added"
            DATE_UPDATED -> if (direction == SortDirection.DESCENDING) "Recently Activity" else "Least Recent"
            RELEASE_DATE -> if (direction == SortDirection.DESCENDING) "Newest Release" else "Oldest Release"
            TITLE -> if (direction == SortDirection.DESCENDING) "Title (Z-A)" else "Title (A-Z)"
            RATING -> if (direction == SortDirection.DESCENDING) "Highest Rating" else "Lowest Rating"
            PROGRESS -> if (direction == SortDirection.DESCENDING) "Highest Progress" else "Lowest Progress"
        }
    }
}

enum class SortDirection {
    ASCENDING,
    DESCENDING;

    fun toggle(): SortDirection = if (this == ASCENDING) DESCENDING else ASCENDING
}
