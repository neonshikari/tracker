with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    content = f.read()

# 1. 533 Movie filter
content = content.replace(
"""                if (apiResults.isEmpty()) {
                    fetchWikipedia(encoded, MediaType.MOVIE, apiResults)
                }
            MediaType.TV_SHOW -> {""",
"""                if (apiResults.isEmpty()) {
                    fetchWikipedia(encoded, MediaType.MOVIE, apiResults)
                }
            }
            MediaType.TV_SHOW -> {""")

# 2. 588 End of when
content = content.replace(
"""                fetchMusicBrainzAlbums(encoded, trimmed, apiResults, musicOption)
                fetchItunesAlbums(encoded, trimmed, apiResults, musicOption)
            }
        // Search local curated catalog matches""",
"""                fetchMusicBrainzAlbums(encoded, trimmed, apiResults, musicOption)
                fetchItunesAlbums(encoded, trimmed, apiResults, musicOption)
            }
        }
        
        // Search local curated catalog matches""")

# 3. 729 Title word match
content = content.replace(
"""            if (qWords.any { titleWords.contains(it) }) {
                wordsMatched++
                score += 80.0
            }
        if (qWords.isNotEmpty() && wordsMatched == qWords.size) {""",
"""            if (qWords.any { titleWords.contains(it) }) {
                wordsMatched++
                score += 80.0
            }
        }
        if (qWords.isNotEmpty() && wordsMatched == qWords.size) {""")

# 4. 753 Creator word match
content = content.replace(
"""            if (qWords.any { creatorWords.contains(it) }) {
                wordsMatched++
                score += 80.0
            }
        // 6. Genre Match""",
"""            if (qWords.any { creatorWords.contains(it) }) {
                wordsMatched++
                score += 80.0
            }
        }
        // 6. Genre Match""")

# 5. iTunes search artist
content = content.replace(
"""                                parseItunesAlbums(lookupUrl, seenIds, results)
                            }
                        }
                    }
                } catch (e: Exception) {""",
"""                                parseItunesAlbums(lookupUrl, seenIds, results)
                            }
                        }
                    }
                }
            } catch (e: Exception) {""")

content = content.replace(
"""            } catch (e: Exception) {
                // Ignore
            }
    }

    private fun parseItunesAlbums""",
"""            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    private fun parseItunesAlbums""")

# Let's write it and compile to see what's left.
with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "w") as f:
    f.write(content)
