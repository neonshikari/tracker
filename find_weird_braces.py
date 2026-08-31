import re

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    lines = f.readlines()

for i, line in enumerate(lines):
    if line == "        }\n" and i > 0 and lines[i-1].endswith("}\n"):
        print(f"Line {i}: {lines[i-1].strip()} followed by {line.strip()}")
