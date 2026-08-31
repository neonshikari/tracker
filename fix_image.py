import re

with open("app/src/main/java/com/example/ui/screens/DetailScreen.kt", "r") as f:
    content = f.read()

content = content.replace("""                                        AsyncImage(
                                            model = ImageRequest.Builder(LocalContext.current)
                                                .data(pageMedia.thumbnailUrl ?: pageMedia.backdropUrl)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = pageMedia.title,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize()
                                        )""", """                                        AsyncImage(
                                            model = ImageRequest.Builder(LocalContext.current)
                                                .data(pageMedia.thumbnailUrl ?: pageMedia.backdropUrl)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = pageMedia.title,
                                            contentScale = ContentScale.FillWidth,
                                            modifier = Modifier.fillMaxWidth().wrapContentHeight()
                                        )""")

with open("app/src/main/java/com/example/ui/screens/DetailScreen.kt", "w") as f:
    f.write(content)
