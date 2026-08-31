package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// Sophisticated Dark Palette (Now mutable for theming)
var DarkBackground by mutableStateOf(Color(0xFF0A0A0A))
var DarkSurface by mutableStateOf(Color(0xFF16181D))
var DarkSurfaceVariant by mutableStateOf(Color(0xFF20232C))
var DarkCardBorder by mutableStateOf(Color(0xFF2B2F3A))
var PurplePrimary by mutableStateOf(Color(0xFFA855F7))
var CyanPrimary by mutableStateOf(Color(0xFFA855F7))
var VioletSecondary by mutableStateOf(Color(0xFFC084FC))
var AmberTertiary by mutableStateOf(Color(0xFFF59E0B))
var OnDarkTextPrimary by mutableStateOf(Color(0xFFE2E2E2))
var OnDarkTextSecondary by mutableStateOf(Color(0xFF94A3B8))
var OnDarkTextMuted by mutableStateOf(Color(0xFF64748B))

// Media Category Accent Colors
val ColorMovies = Color(0xFFA855F7)    // Sophisticated Purple
val ColorTvShows = Color(0xFF818CF8)   // Indigo
val ColorGames = Color(0xFF34D399)     // Emerald
val ColorBooks = Color(0xFF60A5FA)     // Soft Blue
val ColorComics = Color(0xFFFACC15)    // Yellow
val ColorManga = Color(0xFF14B8A6)     // Teal
val ColorAnime = Color(0xFFF472B6)     // Pink
val ColorMusic = Color(0xFFF59E0B)     // Vinyl Gold / Warm Amber

// Status Colors
val StatusInProgress = Color(0xFFA855F7)
val StatusCompleted = Color(0xFF34D399)
val StatusPlanToWatch = Color(0xFFF59E0B)
val StatusOnHold = Color(0xFF64748B)
val StatusDropped = Color(0xFFF43F5E)
