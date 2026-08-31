import re

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    content = f.read()

# Fix the extra closing braces around the end of fetchItunesAlbums and parseItunesAlbums
# Let's just find `// Deezer Music Album Search Integration` and remove the extra brace before it.
import textwrap

target = """        } catch (e: Exception) {
            // Ignore
        }
        }
    }"""
replacement = """        } catch (e: Exception) {
            // Ignore
        }
    }"""
content = content.replace(target, replacement)

# Wait, there was also an extra `}` before `$(cat itunes_body.txt)` which is now `// iTunes Music Album & Artist Integration`.
target2 = """            // Ignore
        }
        }
    }
    // iTunes Music Album & Artist Integration"""
replacement2 = """            // Ignore
        }
    }

    // iTunes Music Album & Artist Integration"""
content = content.replace(target2, replacement2)

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "w") as f:
    f.write(content)
