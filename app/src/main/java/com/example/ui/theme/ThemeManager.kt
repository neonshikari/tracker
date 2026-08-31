package com.example.ui.theme

import android.content.Context
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow

enum class AppTheme(val displayName: String) {
    WHITE("White"),
    DARK("Dark"),
    OLED("OLED (Pitch Black)"),
    SEPIA("Sepia"),
    GREY("Grey"),
    DARK_BLUE("Dark Blue")
}

object ThemeManager {
    private const val PREFS_NAME = "theme_prefs"
    private const val THEME_KEY = "selected_theme"

    val currentTheme = MutableStateFlow(AppTheme.DARK)

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedThemeName = prefs.getString(THEME_KEY, AppTheme.DARK.name) ?: AppTheme.DARK.name
        val theme = runCatching { AppTheme.valueOf(savedThemeName) }.getOrDefault(AppTheme.DARK)
        setTheme(context, theme)
    }

    fun setTheme(context: Context, theme: AppTheme) {
        currentTheme.value = theme
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(THEME_KEY, theme.name).apply()

        when (theme) {
            AppTheme.WHITE -> {
                DarkBackground = Color(0xFFFFFFFF)
                DarkSurface = Color(0xFFF3F4F6)
                DarkSurfaceVariant = Color(0xFFE5E7EB)
                DarkCardBorder = Color(0xFFD1D5DB)
                OnDarkTextPrimary = Color(0xFF111827)
                OnDarkTextSecondary = Color(0xFF4B5563)
                OnDarkTextMuted = Color(0xFF6B7280)
                PurplePrimary = Color(0xFF7E22CE) // Dark Purple for contrast on White
                CyanPrimary = Color(0xFF7E22CE)
            }
            AppTheme.DARK -> {
                DarkBackground = Color(0xFF0A0A0A)
                DarkSurface = Color(0xFF16181D)
                DarkSurfaceVariant = Color(0xFF20232C)
                DarkCardBorder = Color(0xFF2B2F3A)
                OnDarkTextPrimary = Color(0xFFE2E2E2)
                OnDarkTextSecondary = Color(0xFF94A3B8)
                OnDarkTextMuted = Color(0xFF64748B)
                PurplePrimary = Color(0xFFA855F7)
                CyanPrimary = Color(0xFFA855F7)
            }
            AppTheme.OLED -> {
                DarkBackground = Color(0xFF000000)
                DarkSurface = Color(0xFF090909)
                DarkSurfaceVariant = Color(0xFF121212)
                DarkCardBorder = Color(0xFF1E1E1E)
                OnDarkTextPrimary = Color(0xFFE2E2E2)
                OnDarkTextSecondary = Color(0xFF94A3B8)
                OnDarkTextMuted = Color(0xFF64748B)
                PurplePrimary = Color(0xFFA855F7)
                CyanPrimary = Color(0xFFA855F7)
            }
            AppTheme.SEPIA -> {
                DarkBackground = Color(0xFFF4ECD8)
                DarkSurface = Color(0xFFEBE0C8)
                DarkSurfaceVariant = Color(0xFFE0D4B8)
                DarkCardBorder = Color(0xFFD1C3A3)
                OnDarkTextPrimary = Color(0xFF433422)
                OnDarkTextSecondary = Color(0xFF7A6855)
                OnDarkTextMuted = Color(0xFF9C8B78)
                PurplePrimary = Color(0xFF92400E) // Dark Amber/Brown for contrast on Sepia
                CyanPrimary = Color(0xFF92400E)
            }
            AppTheme.GREY -> {
                DarkBackground = Color(0xFF222222)
                DarkSurface = Color(0xFF2A2A2A)
                DarkSurfaceVariant = Color(0xFF333333)
                DarkCardBorder = Color(0xFF444444)
                OnDarkTextPrimary = Color(0xFFF0F0F0)
                OnDarkTextSecondary = Color(0xFFAAAAAA)
                OnDarkTextMuted = Color(0xFF888888)
                PurplePrimary = Color(0xFFA855F7)
                CyanPrimary = Color(0xFFA855F7)
            }
            AppTheme.DARK_BLUE -> {
                DarkBackground = Color(0xFF0F172A)
                DarkSurface = Color(0xFF1E293B)
                DarkSurfaceVariant = Color(0xFF334155)
                DarkCardBorder = Color(0xFF475569)
                OnDarkTextPrimary = Color(0xFFF1F5F9)
                OnDarkTextSecondary = Color(0xFF94A3B8)
                OnDarkTextMuted = Color(0xFF64748B)
                PurplePrimary = Color(0xFF38BDF8)
                CyanPrimary = Color(0xFF38BDF8)
            }
        }
    }
}
