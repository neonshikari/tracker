import re

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    content = f.read()

content = content.replace("} catch (e: Exception) { trimmed }\n        }", "} catch (e: Exception) { trimmed }")

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "w") as f:
    f.write(content)
