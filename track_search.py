with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    lines = f.readlines()

balance = 1
for i in range(514, 646):
    line = lines[i]
    balance += line.count('{')
    balance -= line.count('}')
    print(f"{i+1} ({balance}): {line.strip()}")
