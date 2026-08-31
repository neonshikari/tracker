import re

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "r") as f:
    content = f.read()

content = content.replace("        } catch (e: Exception) {\n            // Ignore\n        }\n        }", 
                          "        } catch (e: Exception) {\n            // Ignore\n        }")

content = content.replace("        } catch (e: Exception) {\n        }\n        }",
                          "        } catch (e: Exception) {\n        }")

with open("app/src/main/java/com/example/network/MediaSearchEngine.kt", "w") as f:
    f.write(content)
