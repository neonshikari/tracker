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
            val lowerTitle = albumTitle.lowercase().trim()

            // Famous album tracklists lookup
            when {
                lowerTitle.contains("meteora") -> {
                    val names = listOf("Foreword", "Don't Stay", "Somewhere I Belong", "Lying from You", "Hit the Floor", "Easier to Run", "Faint", "Figure.09", "Breaking the Habit", "From the Inside", "Nobody's Listening", "Session", "Numb")
                    val times = listOf("0:13", "3:07", "3:33", "2:55", "2:44", "3:24", "2:42", "3:17", "3:16", "2:55", "2:58", "2:24", "3:07")
                    return names.mapIndexed { idx, name -> AlbumTrack(idx + 1, name, times.getOrElse(idx) { "3:10" }) }
                }
                lowerTitle.contains("hybrid theory") -> {
                    val names = listOf("Papercut", "One Step Closer", "With You", "Points of Authority", "Crawling", "Runaway", "By Myself", "In the End", "A Place for My Head", "Forgotten", "Cure for the Itch", "Pushing Me Away")
                    val times = listOf("3:04", "2:35", "3:23", "3:20", "3:29", "3:04", "3:09", "3:36", "3:04", "3:14", "2:37", "3:11")
                    return names.mapIndexed { idx, name -> AlbumTrack(idx + 1, name, times.getOrElse(idx) { "3:10" }) }
                }
                lowerTitle.contains("dark side of the moon") -> {
                    val names = listOf("Speak to Me", "Breathe (In the Air)", "On the Run", "Time", "The Great Gig in the Sky", "Money", "Us and Them", "Any Colour You Like", "Brain Damage", "Eclipse")
                    val times = listOf("1:05", "2:43", "3:45", "6:53", "4:44", "6:22", "7:49", "3:25", "3:46", "2:10")
                    return names.mapIndexed { idx, name -> AlbumTrack(idx + 1, name, times.getOrElse(idx) { "3:30" }) }
                }
                lowerTitle.contains("abbey road") -> {
                    val names = listOf("Come Together", "Something", "Maxwell's Silver Hammer", "Oh! Darling", "Octopus's Garden", "I Want You (She's So Heavy)", "Here Comes the Sun", "Because", "You Never Give Me Your Money", "Sun King", "Mean Mr. Mustard", "Polythene Pam", "She Came In Through the Bathroom Window", "Golden Slumbers", "Carry That Weight", "The End", "Her Majesty")
                    val times = listOf("4:20", "3:03", "3:27", "3:26", "2:51", "7:47", "3:05", "2:45", "4:02", "2:26", "1:06", "1:12", "1:57", "1:31", "1:36", "2:19", "0:23")
                    return names.mapIndexed { idx, name -> AlbumTrack(idx + 1, name, times.getOrElse(idx) { "3:00" }) }
                }
                lowerTitle.contains("thriller") -> {
                    val names = listOf("Wanna Be Startin' Somethin'", "Baby Be Mine", "The Girl Is Mine", "Thriller", "Beat It", "Billie Jean", "Human Nature", "P.Y.T. (Pretty Young Thing)", "The Lady in My Life")
                    val times = listOf("6:03", "4:20", "3:42", "5:57", "4:18", "4:54", "4:06", "3:59", "4:59")
                    return names.mapIndexed { idx, name -> AlbumTrack(idx + 1, name, times.getOrElse(idx) { "4:30" }) }
                }
                lowerTitle.contains("random access memories") -> {
                    val names = listOf("Give Life Back to Music", "The Game of Love", "Giorgio by Moroder", "Within", "Instant Crush (feat. Julian Casablancas)", "Lose Yourself to Dance (feat. Pharrell Williams)", "Touch (feat. Paul Williams)", "Get Lucky (feat. Pharrell Williams)", "Beyond", "Motherboard", "Fragments of Time", "Doin' It Right", "Contact")
                    val times = listOf("4:35", "5:22", "9:04", "3:48", "5:37", "5:53", "8:18", "6:09", "4:50", "5:41", "4:39", "4:11", "6:21")
                    return names.mapIndexed { idx, name -> AlbumTrack(idx + 1, name, times.getOrElse(idx) { "5:00" }) }
                }
                lowerTitle.contains("rumours") -> {
                    val names = listOf("Second Hand News", "Dreams", "Never Going Back Again", "Don't Stop", "Go Your Own Way", "Songbird", "The Chain", "You Make Loving Fun", "I Don't Want to Know", "Oh Daddy", "Gold Dust Woman")
                    val times = listOf("2:43", "4:14", "2:14", "3:13", "3:38", "3:20", "4:30", "3:31", "3:11", "3:58", "4:51")
                    return names.mapIndexed { idx, name -> AlbumTrack(idx + 1, name, times.getOrElse(idx) { "3:30" }) }
                }
                lowerTitle.contains("nevermind") -> {
                    val names = listOf("Smells Like Teen Spirit", "In Bloom", "Come as You Are", "Breed", "Lithium", "Polly", "Territorial Pissings", "Drain You", "Lounge Act", "Stay Away", "On a Plain", "Something in the Way")
                    val times = listOf("5:01", "4:14", "3:39", "3:03", "4:17", "2:57", "2:22", "3:43", "2:36", "3:32", "3:16", "3:52")
                    return names.mapIndexed { idx, name -> AlbumTrack(idx + 1, name, times.getOrElse(idx) { "3:30" }) }
                }
                lowerTitle.contains("ok computer") -> {
                    val names = listOf("Airbag", "Paranoid Android", "Subterranean Homesick Alien", "Exit Music (For a Film)", "Let Down", "Karma Police", "Fitter Happier", "Electioneering", "Climbing Up the Walls", "No Surprises", "Lucky", "The Tourist")
                    val times = listOf("4:44", "6:23", "4:27", "4:24", "4:59", "4:21", "1:57", "3:50", "4:45", "3:48", "4:19", "5:24")
                    return names.mapIndexed { idx, name -> AlbumTrack(idx + 1, name, times.getOrElse(idx) { "4:00" }) }
                }
                lowerTitle.contains("blonde") -> {
                    val names = listOf("Nikes", "Ivy", "Pink + White", "Be Yourself", "Solo", "Skyline To", "Self Control", "Good Guy", "Nights", "Solo (Reprise)", "Pretty Sweet", "Facebook Story", "Close to You", "White Ferrari", "Seigfried", "Godspeed", "Futura Free")
                    val times = listOf("5:14", "4:09", "3:04", "1:26", "4:17", "3:04", "4:09", "1:06", "5:07", "1:18", "2:37", "1:08", "1:25", "4:08", "5:34", "2:57", "9:24")
                    return names.mapIndexed { idx, name -> AlbumTrack(idx + 1, name, times.getOrElse(idx) { "3:30" }) }
                }
                lowerTitle.contains("channel orange") -> {
                    val names = listOf("Start", "Thinkin Bout You", "Fertilizer", "Sierra Leone", "Sweet Life", "Not Just Money", "Super Rich Kids", "Pilot Jones", "Crack Rock", "Pyramids", "Lost", "White", "Monks", "Bad Religion", "Pink Matter", "Forrest Gump", "End")
                    val times = listOf("0:45", "3:20", "0:39", "2:28", "4:22", "0:59", "5:04", "3:04", "3:44", "9:52", "3:54", "1:16", "3:20", "2:55", "4:28", "3:14", "2:14")
                    return names.mapIndexed { idx, name -> AlbumTrack(idx + 1, name, times.getOrElse(idx) { "3:30" }) }
                }
            }

            // Clean fallback track names: Track 1, Track 2, etc. (no album name in track title)
            val count = if (totalTracks in 1..40) totalTracks else 10
            return (1..count).map { i ->
                val minutes = (2..5).random()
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
