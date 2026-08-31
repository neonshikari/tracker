import re

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    content = f.read()

# Replace ANY default with ALBUM
content = content.replace(
    "musicOption: com.example.data.MusicSearchOption = com.example.data.MusicSearchOption.ANY",
    "musicOption: com.example.data.MusicSearchOption = com.example.data.MusicSearchOption.ALBUM"
)

# Replace fetchMusicBrainzAlbums when
content = content.replace(
"""        val prefix = when (musicOption) {
            com.example.data.MusicSearchOption.ARTIST -> "artist:"
            com.example.data.MusicSearchOption.ALBUM -> "releasegroup:"
            else -> ""
        }""",
"""        val prefix = when (musicOption) {
            com.example.data.MusicSearchOption.ARTIST -> "artist:"
            com.example.data.MusicSearchOption.ALBUM -> "releasegroup:"
        }"""
)

# Replace iTunes ANY checks
content = content.replace(
"""        if (musicOption == com.example.data.MusicSearchOption.ANY || musicOption == com.example.data.MusicSearchOption.ALBUM) {""",
"""        if (musicOption == com.example.data.MusicSearchOption.ALBUM) {"""
)
content = content.replace(
"""        if (musicOption == com.example.data.MusicSearchOption.ANY || musicOption == com.example.data.MusicSearchOption.ARTIST) {""",
"""        if (musicOption == com.example.data.MusicSearchOption.ARTIST) {"""
)

# Replace Deezer ANY checks
content = content.replace(
"""        if (musicOption == com.example.data.MusicSearchOption.ANY || musicOption == com.example.data.MusicSearchOption.ALBUM) {""",
"""        if (musicOption == com.example.data.MusicSearchOption.ALBUM) {"""
)
content = content.replace(
"""        if (musicOption == com.example.data.MusicSearchOption.ANY || musicOption == com.example.data.MusicSearchOption.ARTIST) {""",
"""        if (musicOption == com.example.data.MusicSearchOption.ARTIST) {"""
)

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "w") as f:
    f.write(content)
