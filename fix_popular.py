import re

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    content = f.read()

popular_func = """
    fun getPopularRecommendations(): List<SearchResultItem> {
        val results = mutableListOf<SearchResultItem>()
        // Local catalog
        results.addAll(catalog)
        return results
    }"""
content = content.replace(popular_func, "")

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "w") as f:
    f.write(content)
