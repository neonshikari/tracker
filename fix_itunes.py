import re

with open("itunes_body.txt", "r") as f:
    body = f.read()

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    content = f.read()

# Replace the literal $(cat itunes_body.txt)
content = content.replace("$(cat itunes_body.txt)", body)

# Also fix the weird extra brace and catch block that was left over from my previous mistake (around line 1955-1965)
# Wait, let's just make sure it compiles by checking the file
with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "w") as f:
    f.write(content)
