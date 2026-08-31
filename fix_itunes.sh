cat << 'INNEREOF' > itunes_body.txt
    // iTunes Music Album & Artist Integration
    private fun fetchItunesAlbums(encodedQuery: String, rawQuery: String, results: MutableList<SearchResultItem>, musicOption: com.example.data.MusicSearchOption) {
        val seenIds = mutableSetOf<String>()

        // 1. Search by album title or keyword
        if (musicOption == com.example.data.MusicSearchOption.ANY || musicOption == com.example.data.MusicSearchOption.ALBUM) {
            val albumUrl = "https://itunes.apple.com/search?term=$encodedQuery&entity=album&limit=25"
            parseItunesAlbums(albumUrl, seenIds, results)
        }

        // 2. Search by artist name to fetch full artist discography
        if (musicOption == com.example.data.MusicSearchOption.ANY || musicOption == com.example.data.MusicSearchOption.ARTIST) {
            val artistSearchUrl = "https://itunes.apple.com/search?term=$encodedQuery&entity=musicArtist&limit=3"
            val artistJson = httpGet(artistSearchUrl)
            if (artistJson != null) {
                try {
                    val root = JSONObject(artistJson)
                    val artistResults = root.optJSONArray("results")
                    if (artistResults != null) {
                        for (i in 0 until artistResults.length()) {
                            val artistObj = artistResults.getJSONObject(i)
                            val artistId = artistObj.optLong("artistId", 0L)
                            if (artistId > 0) {
                                val lookupUrl = "https://itunes.apple.com/lookup?id=$artistId&entity=album&limit=25"
                                parseItunesAlbums(lookupUrl, seenIds, results)
                            }
                        }
                    }
                } catch (e: Exception) {
                    // Ignore
                }
            }
        }
    }

    private fun parseItunesAlbums(urlStr: String, seenIds: MutableSet<String>, results: MutableList<SearchResultItem>) {
INNEREOF

sed -i -e '/\/\/ iTunes Music Album & Artist Integration/,/private fun parseItunesAlbums(urlStr: String, seenIds: MutableSet<String>, results: MutableList<SearchResultItem>) {/c\' -e '$(cat itunes_body.txt)' app/src/main/java/com/example/network/MediaSearchEngine.kt
