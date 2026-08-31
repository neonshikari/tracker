import re

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    content = f.read()

# 1. AniList sort
content = content.replace("media(search: ${'$'}search, type: ${'$'}type) {", "media(search: ${'$'}search, type: ${'$'}type, sort: [SEARCH_MATCH, POPULARITY_DESC]) {")

# 2. OpenLibrary sort
content = content.replace("https://openlibrary.org/search.json?q=$encodedQuery&limit=12", "https://openlibrary.org/search.json?q=$encodedQuery&limit=12&sort=editions")
content = content.replace("https://openlibrary.org/search.json?q=$encodedQuery&limit=6", "https://openlibrary.org/search.json?q=$encodedQuery&limit=6&sort=editions")

# 3. Jikan Anime & Manga sort
content = content.replace("https://api.jikan.moe/v4/anime?q=$encodedQuery&limit=8", "https://api.jikan.moe/v4/anime?q=$encodedQuery&limit=8&order_by=popularity&sort=asc")
content = content.replace("https://api.jikan.moe/v4/manga?q=$encodedQuery&limit=8", "https://api.jikan.moe/v4/manga?q=$encodedQuery&limit=8&order_by=popularity&sort=asc")

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "w") as f:
    f.write(content)
