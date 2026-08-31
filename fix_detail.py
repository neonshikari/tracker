import re

with open("app/src/main/java/com/example/ui/screens/DetailScreen.kt", "r") as f:
    content = f.read()

# Add LaunchedEffect after `val isSearchResultDeck = ...`
pattern = r"    val isSearchResultDeck = remember\(fromSearch, searchResultsMediaList, mediaId\) \{.*?    \}\n"
replacement = """    val isSearchResultDeck = remember(fromSearch, searchResultsMediaList, mediaId) {
        fromSearch && searchResultsMediaList.isNotEmpty()
    }

    LaunchedEffect(searchItem) {
        if (searchItem != null && searchItem.category == com.example.data.MediaType.MUSIC && searchItem.tracksData == null) {
            viewModel.fetchTracksForSearchItem(searchItem.id)
        }
    }
"""
content = re.sub(r"    val isSearchResultDeck = remember\(fromSearch, searchResultsMediaList, mediaId\) \{[\s\S]*?    \}\n", replacement, content)

with open("app/src/main/java/com/example/ui/screens/DetailScreen.kt", "w") as f:
    f.write(content)
