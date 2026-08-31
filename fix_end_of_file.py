import re

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    content = f.read()

pattern = r"        parseMusicBrainzReleaseGroups\(rgUrl, seenMbids, results\)\n\s*\}\n\s*\}\n\s*val jsonStr = httpGet\(urlStr\) \?: return"
replacement = """        parseMusicBrainzReleaseGroups(rgUrl, seenMbids, results)
    }

    private fun parseMusicBrainzReleaseGroups(urlStr: String, seenMbids: MutableSet<String>, results: MutableList<SearchResultItem>) {
        val jsonStr = httpGet(urlStr) ?: return"""

content = re.sub(pattern, replacement, content)

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "w") as f:
    f.write(content)
