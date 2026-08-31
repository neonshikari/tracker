sed -i 's/fetchItunesAlbums(encoded, trimmed, apiResults)$/fetchItunesAlbums(encoded, trimmed, apiResults, musicOption)/' app/src/main/java/com/example/network/MediaSearchEngine.kt
sed -i 's/fetchDeezerAlbums(encoded, apiResults)$/fetchDeezerAlbums(encoded, apiResults, musicOption)/' app/src/main/java/com/example/network/MediaSearchEngine.kt
sed -i 's/fetchMusicBrainzAlbums(encoded, trimmed, apiResults)$/fetchMusicBrainzAlbums(encoded, trimmed, apiResults, musicOption)/' app/src/main/java/com/example/network/MediaSearchEngine.kt
