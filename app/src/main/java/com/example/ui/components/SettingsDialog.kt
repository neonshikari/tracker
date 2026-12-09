package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.imageLoader
import com.example.ui.theme.*
import com.example.viewmodel.MediaViewModel

@Composable
fun SettingsDialog(
    viewModel: MediaViewModel,
    onOpenImportExport: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val currentTheme by ThemeManager.currentTheme.collectAsState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkBackground),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.85f)
                .border(1.dp, DarkCardBorder, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkSurface)
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Settings",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnDarkTextPrimary
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .background(DarkBackground, RoundedCornerShape(16.dp))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = OnDarkTextSecondary, modifier = Modifier.size(16.dp))
                    }
                }
                
                HorizontalDivider(color = DarkCardBorder)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(20.dp)
                ) {
                    item {
                        SettingsSectionTitle("APPEARANCE")
                        AppTheme.entries.forEach { theme ->
                            val isSelected = currentTheme == theme
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) PurplePrimary.copy(alpha = 0.15f) else DarkSurface)
                                    .clickable { ThemeManager.setTheme(context, theme) }
                                    .border(1.dp, if (isSelected) PurplePrimary else DarkCardBorder, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { ThemeManager.setTheme(context, theme) },
                                    colors = RadioButtonDefaults.colors(selectedColor = PurplePrimary, unselectedColor = OnDarkTextMuted)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = theme.displayName,
                                    color = if (isSelected) PurplePrimary else OnDarkTextPrimary,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 15.sp
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                    
                    item {
                        SettingsSectionTitle("DATA & STORAGE")
                        SettingsItem(
                            icon = Icons.Default.SwapVert,
                            title = "Import & Export",
                            subtitle = "Export or import full library & categories as .csv",
                            onClick = onOpenImportExport
                        )
                        SettingsItem(
                            icon = Icons.Default.Cached,
                            title = "Clear Image Cache",
                            subtitle = "Free up device storage",
                            onClick = {
                                context.imageLoader.diskCache?.clear()
                                context.imageLoader.memoryCache?.clear()
                                Toast.makeText(context, "Image cache cleared", Toast.LENGTH_SHORT).show()
                            }
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                    
                    item {
                        SettingsSectionTitle("ABOUT & ATTRIBUTIONS")
                        SettingsItem(
                            icon = Icons.Default.Info,
                            title = "App Version",
                            subtitle = "1.0.0-beta",
                            onClick = {}
                        )
                        SettingsItem(
                            icon = Icons.Default.Movie,
                            title = "TMDB API",
                            subtitle = "Movie & TV Show metadata provided by The Movie Database",
                            onClick = {}
                        )
                        SettingsItem(
                            icon = Icons.Default.SportsEsports,
                            title = "SteamDB & IGDB API",
                            subtitle = "Video Game catalog and metadata powered by Steam, SteamDB & IGDB",
                            onClick = {}
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = OnDarkTextMuted,
        letterSpacing = 1.5.sp,
        modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
    )
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    titleColor: Color = OnDarkTextPrimary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(DarkSurface)
            .clickable { onClick() }
            .border(1.dp, DarkCardBorder, RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = titleColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = titleColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            Text(
                text = subtitle,
                color = OnDarkTextMuted,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = OnDarkTextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}
