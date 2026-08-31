    private fun fetchMusicBrainzAlbums(encodedQuery: String, rawQuery: String, results: MutableList<SearchResultItem>, musicOption: com.example.data.MusicSearchOption) {
        val seenMbids = mutableSetOf<String>()

        val prefix = when (musicOption) {
            com.example.data.MusicSearchOption.ARTIST -> "artist:"
            com.example.data.MusicSearchOption.ALBUM -> "releasegroup:"
            else -> ""
        }

        // 1. Direct release-group search
        val rgUrl = "https://musicbrainz.org/ws/2/release-group/?query=${prefix}${encodedQuery}%20AND%20(primarytype:album%20OR%20primarytype:ep)&fmt=json&limit=20"
        parseMusicBrainzReleaseGroups(rgUrl, seenMbids, results)
    }
