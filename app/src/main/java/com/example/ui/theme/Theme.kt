package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun MediaTrackerTheme(
    darkTheme: Boolean = true, // Default to sleek dark mode
    content: @Composable () -> Unit
) {
    val dynamicColorScheme = darkColorScheme(
        primary = CyanPrimary,
        onPrimary = Color.Black,
        primaryContainer = Color(0xFF0369A1),
        onPrimaryContainer = Color(0xFFE0F2FE),
        secondary = VioletSecondary,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF6B21A8),
        onSecondaryContainer = Color(0xFFF3E8FF),
        tertiary = AmberTertiary,
        onTertiary = Color.Black,
        background = DarkBackground,
        onBackground = OnDarkTextPrimary,
        surface = DarkSurface,
        onSurface = OnDarkTextPrimary,
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = OnDarkTextSecondary,
        outline = DarkCardBorder,
        outlineVariant = Color(0xFF334155)
    )

    MaterialTheme(
        colorScheme = dynamicColorScheme,
        typography = Typography,
        content = content
    )
}
