sed -i '/\$(cat patch_file.kt)/d' app/src/main/java/com/example/network/MediaSearchEngine.kt
sed -i '/\/\/ MusicBrainz Album and Artist Integration/a \
    private fun fetchMusicBrainzAlbums(encodedQuery: String, rawQuery: String, results: MutableList<SearchResultItem>, musicOption: com.example.data.MusicSearchOption) {\
        val seenMbids = mutableSetOf<String>()\
\
        val prefix = when (musicOption) {\
            com.example.data.MusicSearchOption.ARTIST -> "artist:"\
            com.example.data.MusicSearchOption.ALBUM -> "releasegroup:"\
            else -> ""\
        }\
\
        val rgUrl = "https://musicbrainz.org/ws/2/release-group/?query=${prefix}${encodedQuery}%20AND%20(primarytype:album%20OR%20primarytype:ep)&fmt=json&limit=20"\
        parseMusicBrainzReleaseGroups(rgUrl, seenMbids, results)\
    }' app/src/main/java/com/example/network/MediaSearchEngine.kt
