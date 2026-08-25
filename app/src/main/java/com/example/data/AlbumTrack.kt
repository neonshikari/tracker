package com.example.data

import org.json.JSONArray
import org.json.JSONObject

data class AlbumTrack(
    val trackNumber: Int,
    val title: String,
    val duration: String? = null,
    val isFavorite: Boolean = false,
    val previewUrl: String? = null
) {
    fun toJson(): JSONObject {
        val obj = JSONObject()
        obj.put("trackNumber", trackNumber)
        obj.put("title", title)
        obj.put("duration", duration ?: "")
        obj.put("isFavorite", isFavorite)
        obj.put("previewUrl", previewUrl ?: "")
        return obj
    }

    companion object {
        fun fromJson(json: JSONObject): AlbumTrack {
            return AlbumTrack(
                trackNumber = json.optInt("trackNumber", 1),
                title = json.optString("title", "Track"),
                duration = json.optString("duration", "").ifBlank { null },
                isFavorite = json.optBoolean("isFavorite", false),
                previewUrl = json.optString("previewUrl", "").ifBlank { null }
            )
        }

        fun parseList(jsonString: String?): List<AlbumTrack> {
            if (jsonString.isNullOrBlank()) return emptyList()
            val list = mutableListOf<AlbumTrack>()
            try {
                val array = JSONArray(jsonString)
                for (i in 0 until array.length()) {
                    list.add(fromJson(array.getJSONObject(i)))
                }
            } catch (e: Exception) {
                // If formatted like simple newline or comma list:
                val lines = jsonString.split("\n", ",")
                var num = 1
                for (line in lines) {
                    val clean = line.trim()
                    if (clean.isNotBlank()) {
                        list.add(AlbumTrack(trackNumber = num++, title = clean))
                    }
                }
            }
            return list
        }

        fun toJsonArray(tracks: List<AlbumTrack>): String {
            val array = JSONArray()
            tracks.forEach { array.put(it.toJson()) }
            return array.toString()
        }

        fun generateDefaultTracks(totalTracks: Int, albumTitle: String): List<AlbumTrack> {
            val count = if (totalTracks in 1..40) totalTracks else 10
            return (1..count).map { i ->
                val minutes = (2..4).random()
                val seconds = (10..59).random()
                AlbumTrack(
                    trackNumber = i,
                    title = "Track $i",
                    duration = "$minutes:${if (seconds < 10) "0$seconds" else "$seconds"}",
                    isFavorite = false
                )
            }
        }
    }
}
