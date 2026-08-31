with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    lines = f.readlines()

balance = 0
for i, line in enumerate(lines):
    balance += line.count('{')
    balance -= line.count('}')
    if "class MediaSearchEngine" in line:
        break

start_i = i
print(f"Balance before class: {balance}")

for i in range(start_i, len(lines)):
    line = lines[i]
    balance += line.count('{')
    balance -= line.count('}')
    # print top level functions
    if line.strip().startswith("private fun") or line.strip().startswith("suspend fun") or line.strip().startswith("fun "):
        print(f"Function starts at line {i+1} with balance {balance-1}")

print(f"Final balance: {balance}")
