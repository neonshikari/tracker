sed -i 's/val albumUrl = "https:\/\/itunes.apple.com\/search?term=\$encodedQuery\&entity=album\&limit=25"/if (musicOption == com.example.data.MusicSearchOption.ANY || musicOption == com.example.data.MusicSearchOption.ALBUM) {\
            val albumUrl = "https:\/\/itunes.apple.com\/search?term=$encodedQuery\&entity=album\&limit=25"\
            parseItunesAlbums(albumUrl, seenIds, results)\
        }/' app/src/main/java/com/example/network/MediaSearchEngine.kt
sed -i 's/parseItunesAlbums(albumUrl, seenIds, results)//' app/src/main/java/com/example/network/MediaSearchEngine.kt
sed -i 's/\/\/ 2. Search by artist name to fetch full artist discography/if (musicOption == com.example.data.MusicSearchOption.ANY || musicOption == com.example.data.MusicSearchOption.ARTIST) {\
            \/\/ 2. Search by artist name to fetch full artist discography/' app/src/main/java/com/example/network/MediaSearchEngine.kt
sed -i '/} catch (e: Exception) {/,/}/ s/}$/}\n        }/' app/src/main/java/com/example/network/MediaSearchEngine.kt
