package com.example.network

import org.junit.Test
import kotlin.system.measureTimeMillis

class MediaSearchEngineRegexBenchmarkTest {

    @Test
    fun benchmarkRegex() {
        val extract = "This is a test string containing the year 2022 and some other text."

        // Baseline: compiling regex inside the loop
        val baselineTime = measureTimeMillis {
            for (i in 1..100_000) {
                val yearMatch = "\\b(19[89]\\d|20[0-2]\\d)\\b".toRegex().find(extract)
                val releaseYear = yearMatch?.value ?: "2022"
            }
        }

        // Optimized: compiling regex outside the loop
        val yearRegex = "\\b(19[89]\\d|20[0-2]\\d)\\b".toRegex()
        val optimizedTime = measureTimeMillis {
            for (i in 1..100_000) {
                val yearMatch = yearRegex.find(extract)
                val releaseYear = yearMatch?.value ?: "2022"
            }
        }

        println("Baseline time (ms): $baselineTime")
        println("Optimized time (ms): $optimizedTime")
    }

    @Test
    fun benchmarkDevRegex() {
        val extract = "Developed by FromSoftware, this game is an action RPG masterpiece."

        // Baseline: compiling regex inside the loop
        val baselineTime = measureTimeMillis {
            for (i in 1..100_000) {
                val devMatch = "(?:developed by|developed and published by|created by)\\s+([A-Za-z0-9\\s&]+?)(?:\\s+and|\\s+for|\\s+in|\\.|,)".toRegex(RegexOption.IGNORE_CASE).find(extract)
                val developer = devMatch?.groupValues?.get(1)?.trim() ?: "Video Game"
            }
        }

        // Optimized: compiling regex outside the loop
        val devRegex = "(?:developed by|developed and published by|created by)\\s+([A-Za-z0-9\\s&]+?)(?:\\s+and|\\s+for|\\s+in|\\.|,)".toRegex(RegexOption.IGNORE_CASE)
        val optimizedTime = measureTimeMillis {
            for (i in 1..100_000) {
                val devMatch = devRegex.find(extract)
                val developer = devMatch?.groupValues?.get(1)?.trim() ?: "Video Game"
            }
        }

        println("Dev Baseline time (ms): $baselineTime")
        println("Dev Optimized time (ms): $optimizedTime")
    }
}
