import re

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    content = f.read()

content = content.replace(
"""        parseMusicBrainzReleaseGroups(rgUrl, seenMbids, results)
    }
    }
        val jsonStr = httpGet(urlStr) ?: return""",
"""        parseMusicBrainzReleaseGroups(rgUrl, seenMbids, results)
    }

    private fun parseMusicBrainzReleaseGroups(urlStr: String, seenMbids: MutableSet<String>, results: MutableList<SearchResultItem>) {
        val jsonStr = httpGet(urlStr) ?: return""")

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "w") as f:
    f.write(content)
