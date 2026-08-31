with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    lines = f.readlines()

balance = 0
started = False
for i, line in enumerate(lines):
    if "class MediaSearchEngine" in line:
        started = True
    if started:
        balance += line.count('{')
        balance -= line.count('}')
print(f"Final balance: {balance}")
