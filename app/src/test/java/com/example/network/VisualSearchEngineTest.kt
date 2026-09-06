package com.example.network

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class VisualSearchEngineTest {

    private lateinit var visualSearchEngine: VisualSearchEngine

    @Before
    fun setUp() {
        val mediaSearchEngine = MediaSearchEngine()
        visualSearchEngine = VisualSearchEngine(mediaSearchEngine)
    }

    @Test
    fun testEmptyString() {
        val result = visualSearchEngine.deriveBestQueryFromText("")
        assertEquals("", result)
    }

    @Test
    fun testBlankString() {
        val result = visualSearchEngine.deriveBestQueryFromText("   \n \t ")
        assertEquals("", result)
    }

    @Test
    fun testOnlyNoiseWords() {
        // "4k", "ultra", "hd", "blu-ray", "dvd", "netflix", "hbo", "max", "disney+", "apple", "tv+",
        val result = visualSearchEngine.deriveBestQueryFromText("4k ultra hd\nblu-ray dvd netflix\n")
        assertEquals("", result)
    }

    @Test
    fun testHappyPath() {
        val result = visualSearchEngine.deriveBestQueryFromText("4k ultra hd\nThe Matrix\nblu-ray dvd")
        assertEquals("The Matrix", result)
    }

    @Test
    fun testSpecialCharacters() {
        val result = visualSearchEngine.deriveBestQueryFromText("  Hello @ World # \$ % ^ & * ( ) _ + = { } [ ] | \\ ; \" < > , . / ? ! - ' : \n")
        // "[^a-zA-Z0-9 ':!?-]" is removed
        assertEquals("Hello  World           - ' :!", result)
    }
}
