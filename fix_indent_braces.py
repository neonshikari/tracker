with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    lines = f.readlines()

new_lines = []
indent_stack = []
in_multiline_string = False

def get_indent(line):
    if not line.strip(): return None
    return len(line) - len(line.lstrip())

for i, line in enumerate(lines):
    if '"""' in line:
        # Toggle multiline string
        # If there are two '"""' on the same line, it toggles twice
        count = line.count('"""')
        if count % 2 != 0:
            in_multiline_string = not in_multiline_string

    if in_multiline_string or line.strip().startswith('"""'):
        new_lines.append(line)
        continue

    indent = get_indent(line)
    if indent is None:
        new_lines.append(line)
        continue
    
    while indent_stack and indent < indent_stack[-1]:
        missing_indent = indent_stack.pop()
        brace_indent = missing_indent - 4
        if line.strip().startswith('}') and indent == brace_indent:
            pass
        else:
            new_lines.append(" " * brace_indent + "}\n")

    new_lines.append(line)
    
    stripped = line.strip()
    if stripped.endswith('{') or stripped.endswith('{ ->') or '{ //' in stripped:
        indent_stack.append(indent + 4)

while indent_stack:
    missing_indent = indent_stack.pop()
    new_lines.append(" " * (missing_indent - 4) + "}\n")

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "w") as f:
    f.writelines(new_lines)
