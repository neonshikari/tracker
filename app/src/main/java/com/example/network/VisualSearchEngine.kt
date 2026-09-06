package com.example.network

import android.graphics.Bitmap
import com.example.data.MediaType
import com.example.data.SearchResultItem
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

data class VisualSearchResult(
    val bitmap: Bitmap,
    val recognizedText: String,
    val extractedQuery: String,
    val matchedItems: List<SearchResultItem>
)

class VisualSearchEngine(private val mediaSearchEngine: MediaSearchEngine) {

    private val textRecognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    suspend fun analyzeAndSearch(
        bitmap: Bitmap,
        filterCategory: MediaType? = null
    ): VisualSearchResult = withContext(Dispatchers.IO) {
        val recognizedText = extractTextFromBitmap(bitmap)
        val extractedQuery = deriveBestQueryFromText(recognizedText)

        val searchResults = if (extractedQuery.isNotBlank()) {
            mediaSearchEngine.search(extractedQuery, filterCategory)
        } else {
            emptyList()
        }

        return@withContext VisualSearchResult(
            bitmap = bitmap,
            recognizedText = recognizedText,
            extractedQuery = extractedQuery,
            matchedItems = searchResults
        )
    }

    private suspend fun extractTextFromBitmap(bitmap: Bitmap): String = suspendCancellableCoroutine { continuation ->
        try {
            val inputImage = InputImage.fromBitmap(bitmap, 0)
            textRecognizer.process(inputImage)
                .addOnSuccessListener { visionText ->
                    if (continuation.isActive) {
                        continuation.resume(visionText.text)
                    }
                }
                .addOnFailureListener {
                    if (continuation.isActive) {
                        continuation.resume("")
                    }
                }
        } catch (e: Exception) {
            if (continuation.isActive) {
                continuation.resume("")
            }
        }
    }

    companion object {
        private val WHITESPACE_REGEX = "\\s+".toRegex()
        private val CLEANUP_REGEX = Regex("[^a-zA-Z0-9 ':!?-]")
    }

    fun deriveBestQueryFromText(rawText: String): String {
        if (rawText.isBlank()) return ""

        val noiseWords = setOf(
            "4k", "ultra", "hd", "blu-ray", "dvd", "netflix", "hbo", "max", "disney+", "apple", "tv+",
            "season", "episodes", "episode", "volume", "vol", "chapter", "part", "rated", "pg-13", "pg",
            "r", "g", "tv-ma", "original", "soundtrack", "ost", "directed", "by", "a", "film", "written",
            "starring", "presents", "edition", "deluxe", "remastered", "special", "collector's", "uncut",
            "widescreen", "full screen", "dolby", "atmos", "digital", "cinema", "official", "trailer"
        )

        val lines = rawText.split("\n", "\r")
            .map { it.trim() }
            .filter { it.length >= 2 }

        if (lines.isEmpty()) return ""

        val candidates = lines.mapNotNull { line ->
            val words = line.split(WHITESPACE_REGEX).filter { it.isNotBlank() }
            val cleanWords = words.filterNot { noiseWords.contains(it.lowercase()) }
            val cleanedLine = cleanWords.joinToString(" ").replace(CLEANING_REGEX, "").trim()

            if (cleanedLine.length >= 2) {
                cleanedLine
            } else null
        }

        if (candidates.isEmpty()) {
            return lines.firstOrNull()?.replace(CLEANING_REGEX, "")?.trim() ?: ""
        }

        val bestCandidate = candidates.maxByOrNull { line ->
            var score = line.length
            if (line == line.uppercase()) score += 10
            if (!line.contains("http", ignoreCase = true)) score += 5
            score
        } ?: candidates.first()

        return bestCandidate
    }

    companion object {
        private val CLEANING_REGEX = Regex("[^a-zA-Z0-9 ':!?-]")
        private val WHITESPACE_REGEX = "\\s+".toRegex()
    }
}
