with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    lines = f.readlines()

def add_brace(idx):
    lines[idx] = "}\n"

add_brace(533)
add_brace(588)
add_brace(729)
add_brace(753)
add_brace(1987)
add_brace(2090)
add_brace(2091)
add_brace(2178)
add_brace(2198)
add_brace(2221)

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "w") as f:
    f.writelines(lines)
