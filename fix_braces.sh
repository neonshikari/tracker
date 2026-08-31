sed -i 's/fetchWikipedia(encoded, MediaType.MOVIE, apiResults)/fetchWikipedia(encoded, MediaType.MOVIE, apiResults)\n                }/' app/src/main/java/com/example/network/MediaSearchEngine.kt

sed -i 's/fetchItunesAlbums(encoded, trimmed, apiResults, musicOption)/fetchItunesAlbums(encoded, trimmed, apiResults, musicOption)\n            }/' app/src/main/java/com/example/network/MediaSearchEngine.kt

sed -i 's/fetchAniList(trimmed, "MANGA", apiResults)/fetchAniList(trimmed, "MANGA", apiResults)\n                fetchGoogleBooks(encoded, isComicSearch = false, targetCategory = MediaType.BOOK, results = apiResults)\n                fetchMusicBrainzAlbums(encoded, trimmed, apiResults, musicOption)\n                fetchItunesAlbums(encoded, trimmed, apiResults, musicOption)\n            }\n        }/' app/src/main/java/com/example/network/MediaSearchEngine.kt
