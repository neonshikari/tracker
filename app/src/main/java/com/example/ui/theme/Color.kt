package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// Sleek Editorial Dark Palette (Mutable for ThemeManager)
var DarkBackground by mutableStateOf(Color(0xFF090A0F))
var DarkSurface by mutableStateOf(Color(0xFF13151C))
var DarkSurfaceVariant by mutableStateOf(Color(0xFF1B1E28))
var DarkCardBorder by mutableStateOf(Color(0xFF282C3A))
var PurplePrimary by mutableStateOf(Color(0xFFA855F7))
var CyanPrimary by mutableStateOf(Color(0xFFA855F7))
var VioletSecondary by mutableStateOf(Color(0xFFC084FC))
var AmberTertiary by mutableStateOf(Color(0xFFF59E0B))
var OnDarkTextPrimary by mutableStateOf(Color(0xFFF1F5F9))
var OnDarkTextSecondary by mutableStateOf(Color(0xFFA0AEC0))
var OnDarkTextMuted by mutableStateOf(Color(0xFF6B7280))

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
