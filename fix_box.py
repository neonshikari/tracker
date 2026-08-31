import re

with open("app/src/main/java/com/example/ui/screens/DetailScreen.kt", "r") as f:
    content = f.read()

content = content.replace("""                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()""", """                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .wrapContentHeight()""")

with open("app/src/main/java/com/example/ui/screens/DetailScreen.kt", "w") as f:
    f.write(content)
