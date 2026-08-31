import re

with open("app/src/main/java/com/example/viewmodel/MediaViewModel.kt", "r") as f:
    content = f.read()

content = content.replace("""    fun selectInternetSearchCategory(category: MediaType?) {
    fun selectInternetSearchMusicOption(option: com.example.data.MusicSearchOption) {
        internetSearchMusicOption.value = option
    }
        internetSearchCategory.value = category
    }""", """    fun selectInternetSearchCategory(category: MediaType?) {
        internetSearchCategory.value = category
    }

    fun selectInternetSearchMusicOption(option: com.example.data.MusicSearchOption) {
        internetSearchMusicOption.value = option
    }""")

with open("app/src/main/java/com/example/viewmodel/MediaViewModel.kt", "w") as f:
    f.write(content)
