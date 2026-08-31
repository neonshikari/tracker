import re

with open("app/src/main/java/com/example/viewmodel/MediaViewModel.kt", "r") as f:
    content = f.read()

func = """
    fun fetchTracksForSearchItem(itemId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val items = _searchResults.value.toMutableList()
            val index = items.indexOfFirst { it.id == itemId }
            if (index != -1) {
                val item = items[index]
                if (item.category == MediaType.MUSIC && item.tracksData == null) {
                    val tracksData = repository.fetchAlbumTracks(item)
                    if (tracksData != null) {
                        items[index] = item.copy(tracksData = tracksData)
                        _searchResults.value = items
                    }
                }
            }
        }
    }
"""
content = content.replace("    fun addToLibrary(searchItem: SearchResultItem, initialProgress: Int = 0) {", func + "\n    fun addToLibrary(searchItem: SearchResultItem, initialProgress: Int = 0) {")

with open("app/src/main/java/com/example/viewmodel/MediaViewModel.kt", "w") as f:
    f.write(content)
