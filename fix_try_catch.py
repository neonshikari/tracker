import re

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    content = f.read()

content = content.replace(
"""                    if (artistResults != null) {
                        for (i in 0 until artistResults.length()) {
                            val artistObj = artistResults.getJSONObject(i)
                            val artistId = artistObj.optLong("artistId", 0L)
                            if (artistId > 0) {
                                val lookupUrl = "https://itunes.apple.com/lookup?id=$artistId&entity=album&limit=25"
                                parseItunesAlbums(lookupUrl, seenIds, results)
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                    // Ignore
                }
            }
        }
    }""",
"""                    if (artistResults != null) {
                        for (i in 0 until artistResults.length()) {
                            val artistObj = artistResults.getJSONObject(i)
                            val artistId = artistObj.optLong("artistId", 0L)
                            if (artistId > 0) {
                                val lookupUrl = "https://itunes.apple.com/lookup?id=$artistId&entity=album&limit=25"
                                parseItunesAlbums(lookupUrl, seenIds, results)
                            }
                        }
                    }
                } catch (e: Exception) {
                    // Ignore
                }
            }
        }
    }""")

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "w") as f:
    f.write(content)
