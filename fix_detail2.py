import re

with open("app/src/main/java/com/example/ui/screens/DetailScreen.kt", "r") as f:
    content = f.read()

pattern = r"    LaunchedEffect\(searchItem\) \{.*?    \}\n"
replacement = """    val currentSearchItem = remember(searchResults, mediaId) { searchResults.find { it.id == mediaId } }
    LaunchedEffect(currentSearchItem) {
        if (currentSearchItem != null && currentSearchItem.category == com.example.data.MediaType.MUSIC && currentSearchItem.tracksData == null) {
            viewModel.fetchTracksForSearchItem(currentSearchItem.id)
        }
    }
"""
content = re.sub(pattern, replacement, content, flags=re.DOTALL)

with open("app/src/main/java/com/example/ui/screens/DetailScreen.kt", "w") as f:
    f.write(content)
