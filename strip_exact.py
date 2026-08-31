import re

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    lines = f.readlines()

for idx in [533, 588, 729, 753, 1987, 2090, 2091, 2178, 2198, 2221]:
    if lines[idx].strip() == "}":
        lines[idx] = "" # remove it completely

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "w") as f:
    f.writelines(lines)
