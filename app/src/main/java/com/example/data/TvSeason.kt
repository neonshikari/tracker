package com.example.data

import org.json.JSONArray
import org.json.JSONObject

data class TvSeason(
    val seasonNumber: Int,
    val name: String = "Season $seasonNumber",
    val episodeCount: Int = 10,
    val airYear: String? = null,
    val overview: String? = null
) {
    fun getWatchedCount(seasons: List<TvSeason>, totalWatchedEpisodes: Int): Pair<Int, Boolean> {
        var episodesBefore = 0
        for (s in seasons) {
            if (s.seasonNumber < this.seasonNumber) {
                episodesBefore += s.episodeCount
            }
        }
        val watched = (totalWatchedEpisodes - episodesBefore).coerceIn(0, this.episodeCount)
        return Pair(watched, watched >= this.episodeCount && this.episodeCount > 0)
    }

    fun toJson(): JSONObject {
        val obj = JSONObject()
        obj.put("seasonNumber", seasonNumber)
        obj.put("name", name)
        obj.put("episodeCount", episodeCount)
        if (airYear != null) obj.put("airYear", airYear)
        if (overview != null) obj.put("overview", overview)
        return obj
    }

    companion object {
        fun fromJson(obj: JSONObject): TvSeason {
            val num = obj.optInt("seasonNumber", 1)
            val name = obj.optString("name", "Season $num")
            val epCount = obj.optInt("episodeCount", 10)
            val year = obj.optString("airYear", "").ifBlank { null }
            val overview = obj.optString("overview", "").ifBlank { null }
            return TvSeason(num, name, epCount, year, overview)
        }

        fun parseList(jsonString: String?): List<TvSeason> {
            if (jsonString.isNull_or_empty()) return emptyList()
            val list = mutableListOf<TvSeason>()
            try {
                val array = JSONArray(jsonString)
                for (i in 0 until array.length()) {
                    list.add(fromJson(array.getJSONObject(i)))
                }
            } catch (e: Exception) {
                // If in simple format e.g. "1:10,2:12", parse
                val parts = (jsonString ?: "").split(",")
                for (part in parts) {
                    val p = part.trim().split(":")
                    if (p.isNotEmpty()) {
                        val sNum = p[0].toIntOrNull() ?: 1
                        val epCount = if (p.size > 1) p[1].toIntOrNull() ?: 10 else 10
                        list.add(TvSeason(seasonNumber = sNum, name = "Season $sNum", episodeCount = epCount))
                    }
                }
            }
            return list
        }

        fun toJsonArray(seasons: List<TvSeason>): String {
            val array = JSONArray()
            seasons.forEach { array.put(it.toJson()) }
            return array.toString()
        }

        /**
         * Fallback generator: creates realistic structured seasons based on total episodes.
         */
        fun generateDefaultSeasons(totalEpisodes: Int): List<TvSeason> {
            if (totalEpisodes <= 0) return listOf(TvSeason(1, "Season 1", 10))
            if (totalEpisodes <= 16) return listOf(TvSeason(1, "Season 1", totalEpisodes))

            val list = mutableListOf<TvSeason>()
            var remaining = totalEpisodes
            var s = 1
            val epPerSeason = when {
                totalEpisodes <= 26 -> (totalEpisodes + 1) / 2
                totalEpisodes <= 50 -> 10
                totalEpisodes <= 80 -> 12
                else -> 20
            }
            while (remaining > 0) {
                val currentEps = minOf(remaining, epPerSeason)
                list.add(TvSeason(seasonNumber = s, name = "Season $s", episodeCount = currentEps))
                remaining -= currentEps
                s++
            }
            return list
        }

        /**
         * Calculates the season-by-season progress breakdown given total watched episodes.
         */
        fun getSeasonProgressBreakdown(
            seasons: List<TvSeason>,
            totalWatchedEpisodes: Int
        ): SeasonProgressResult {
            if (seasons.isEmpty()) {
                return SeasonProgressResult(
                    currentSeasonNumber = 1,
                    currentEpisodeInSeason = totalWatchedEpisodes,
                    seasonDetails = emptyList(),
                    isAllWatched = false
                )
            }

            var episodesLeftToDistribute = totalWatchedEpisodes
            val seasonDetails = mutableListOf<SeasonProgressItem>()
            var activeSeasonNum = seasons.first().seasonNumber
            var activeEpNum = 0
            var foundActive = false

            for (season in seasons) {
                val watchedInThisSeason = minOf(episodesLeftToDistribute, season.episodeCount).coerceAtLeast(0)
                val isCompleted = watchedInThisSeason >= season.episodeCount
                seasonDetails.add(
                    SeasonProgressItem(
                        season = season,
                        watchedEpisodes = watchedInThisSeason,
                        isCompleted = isCompleted
                    )
                )

                if (!foundActive) {
                    if (watchedInThisSeason < season.episodeCount) {
                        activeSeasonNum = season.seasonNumber
                        activeEpNum = watchedInThisSeason
                        foundActive = true
                    }
                }
                episodesLeftToDistribute -= watchedInThisSeason
            }

            if (!foundActive) {
                val last = seasons.last()
                activeSeasonNum = last.seasonNumber
                activeEpNum = last.episodeCount
            }

            val totalPossibleEpisodes = seasons.sumOf { it.episodeCount }
            val isAllWatched = totalWatchedEpisodes >= totalPossibleEpisodes && totalPossibleEpisodes > 0

            return SeasonProgressResult(
                currentSeasonNumber = activeSeasonNum,
                currentEpisodeInSeason = activeEpNum,
                seasonDetails = seasonDetails,
                isAllWatched = isAllWatched
            )
        }

        /**
         * Calculate total episode count up to a given season and episode.
         */
        fun calculateProgressFor(
            seasons: List<TvSeason>,
            targetSeasonNumber: Int,
            targetEpisodeInSeason: Int
        ): Int {
            var total = 0
            for (season in seasons) {
                if (season.seasonNumber < targetSeasonNumber) {
                    total += season.episodeCount
                } else if (season.seasonNumber == targetSeasonNumber) {
                    total += targetEpisodeInSeason.coerceIn(0, season.episodeCount)
                    break
                }
            }
            return total
        }
    }
}

data class SeasonProgressItem(
    val season: TvSeason,
    val watchedEpisodes: Int,
    val isCompleted: Boolean
) {
    val progressFraction: Float
        get() = if (season.episodeCount > 0) (watchedEpisodes.toFloat() / season.episodeCount.toFloat()).coerceIn(0f, 1f) else 0f
}

data class SeasonProgressResult(
    val currentSeasonNumber: Int,
    val currentEpisodeInSeason: Int,
    val seasonDetails: List<SeasonProgressItem>,
    val isAllWatched: Boolean
) {
    val currentFormatted: String
        get() = "S${currentSeasonNumber.toString().padStart(2, '0')}E${(currentEpisodeInSeason + (if (isAllWatched) 0 else 1)).coerceAtMost(
            seasonDetails.find { it.season.seasonNumber == currentSeasonNumber }?.season?.episodeCount ?: currentEpisodeInSeason
        ).toString().padStart(2, '0')}"
}

private fun String?.isNull_or_empty(): Boolean = this == null || this.trim().isEmpty()
