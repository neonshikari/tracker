package com.example.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromMediaType(value: MediaType): String = value.name

    @TypeConverter
    fun toMediaType(value: String): MediaType = try {
        MediaType.valueOf(value)
    } catch (e: Exception) {
        MediaType.MOVIE
    }

    @TypeConverter
    fun fromMediaStatus(value: MediaStatus): String = value.name

    @TypeConverter
    fun toMediaStatus(value: String): MediaStatus = try {
        MediaStatus.valueOf(value)
    } catch (e: Exception) {
        MediaStatus.PLAN_TO_WATCH
    }
}
