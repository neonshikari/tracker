with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    content = f.read()

import re
matches = re.findall(r'(\}\n\s+\})', content)
print(f"Found {len(matches)} double braces")
