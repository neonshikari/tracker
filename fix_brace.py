import re

with open("app/src/main/java/com/example/ui/screens/DetailScreen.kt", "r") as f:
    content = f.read()

pattern = """    LaunchedEffect(currentSearchItem) {
        if (currentSearchItem != null && currentSearchItem.category == com.example.data.MediaType.MUSIC && currentSearchItem.tracksData == null) {
            viewModel.fetchTracksForSearchItem(currentSearchItem.id)
        }
    }
    }"""

replacement = """    LaunchedEffect(currentSearchItem) {
        if (currentSearchItem != null && currentSearchItem.category == com.example.data.MediaType.MUSIC && currentSearchItem.tracksData == null) {
            viewModel.fetchTracksForSearchItem(currentSearchItem.id)
        }
    }"""

content = content.replace(pattern, replacement)

with open("app/src/main/java/com/example/ui/screens/DetailScreen.kt", "w") as f:
    f.write(content)
