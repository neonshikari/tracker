package com.example.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromMediaType(value: MediaType): String = value.name

    @TypeConverter
    fun fromMediaStatus(value: MediaStatus): String = value.name
}
