import re

with open("app/src/main/java/com/example/viewmodel/MediaViewModel.kt", "r") as f:
    content = f.read()

# I will just find `fun selectInternetSearchCategory(category: MediaType?) {` and whatever follows it
pattern = r"    fun selectInternetSearchCategory\(category: MediaType\?\) \{.*?    fun selectInternetSearchMusicOption\(option: com\.example\.data\.MusicSearchOption\) \{\n        internetSearchMusicOption\.value = option\n    \}\n        internetSearchCategory\.value = category\n    \}"

replacement = """    fun selectInternetSearchCategory(category: MediaType?) {
        internetSearchCategory.value = category
    }

    fun selectInternetSearchMusicOption(option: com.example.data.MusicSearchOption) {
        internetSearchMusicOption.value = option
    }"""

content = re.sub(pattern, replacement, content, flags=re.DOTALL)

with open("app/src/main/java/com/example/viewmodel/MediaViewModel.kt", "w") as f:
    f.write(content)
