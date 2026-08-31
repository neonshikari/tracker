package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaStatus
import com.example.data.MediaType
import com.example.ui.components.ImportExportDialog
import com.example.ui.theme.*
import com.example.viewmodel.MediaViewModel

@Composable
fun StatsScreen(
    viewModel: MediaViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allMedia by viewModel.allMedia.collectAsStateWithLifecycle()
    val favorites by viewModel.favoriteMedia.collectAsStateWithLifecycle()

    val totalItems = allMedia.size
    val completedCount = allMedia.count { it.status == MediaStatus.COMPLETED }
    val inProgressCount = allMedia.count { it.status == MediaStatus.IN_PROGRESS }
    val wishlistCount = allMedia.count { it.status == MediaStatus.PLAN_TO_WATCH }

    val avgRating = if (allMedia.isNotEmpty()) {
        allMedia.map { it.rating }.filter { it > 0 }.let { ratings ->
            if (ratings.isNotEmpty()) ratings.average().toFloat() else 0f
        }
    } else 0f

    val totalEpisodes = allMedia.filter { it.category == MediaType.TV_SHOW || it.category == MediaType.ANIME }.sumOf { it.progress }
    val totalMoviesWatched = allMedia.filter { it.category == MediaType.MOVIE }.sumOf { if (it.timesWatched > 0) it.timesWatched else if (it.status == MediaStatus.COMPLETED) 1 else 0 }
    val totalPages = allMedia.filter { it.category == MediaType.BOOK || it.category == MediaType.MANGA || it.category == MediaType.COMIC }.sumOf { it.progress }
    val totalGameHours = allMedia.filter { it.category == MediaType.GAME }.sumOf { it.progress }
    val totalTracks = allMedia.filter { it.category == MediaType.MUSIC }.sumOf { it.progress }

    Scaffold(
        modifier = modifier,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBackground)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = OnDarkTextPrimary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Collection Insights",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = OnDarkTextPrimary
                    )
                }
            }
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Highlights Overview Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard(
                    label = "Completion Rate",
                    value = if (totalItems > 0) "${((completedCount.toFloat() / totalItems) * 100).toInt()}%" else "0%",
                    accentColor = StatusCompleted,
                    modifier = Modifier.weight(1f)
                )

                MetricCard(
                    label = "Avg Score",
                    value = String.format("%.1f ★", avgRating),
                    accentColor = AmberTertiary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard(
                    label = "Movies Watched",
                    value = "$totalMoviesWatched",
                    accentColor = ColorMovies,
                    modifier = Modifier.weight(1f)
                )

                MetricCard(
                    label = "Episodes Watched",
                    value = "$totalEpisodes",
                    accentColor = ColorAnime,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard(
                    label = "Pages Read",
                    value = "$totalPages",
                    accentColor = ColorBooks,
                    modifier = Modifier.weight(1f)
                )

                MetricCard(
                    label = "Game Hours",
                    value = "${totalGameHours}h",
                    accentColor = ColorGames,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard(
                    label = "Tracks Listened",
                    value = "$totalTracks",
                    accentColor = ColorMusic,
                    modifier = Modifier.weight(1f)
                )

                MetricCard(
                    label = "Planning Items",
                    value = "$wishlistCount",
                    accentColor = StatusPlanToWatch,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Category Breakdown Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DarkCardBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Category Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnDarkTextPrimary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    MediaType.entries.forEach { category ->
                        val count = allMedia.count { it.category == category }
                        val pct = if (totalItems > 0) count.toFloat() / totalItems else 0f

                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = category.getIcon(),
                                        contentDescription = null,
                                        tint = category.color,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = category.displayName,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = OnDarkTextPrimary
                                    )
                                }

                                Text(
                                    text = "$count (${(pct * 100).toInt()}%)",
                                    fontSize = 12.sp,
                                    color = OnDarkTextMuted
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            LinearProgressIndicator(
                                progress = { pct },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = category.color,
                                trackColor = DarkSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Status Distribution Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DarkCardBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Status Distribution",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnDarkTextPrimary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    MediaStatus.entries.forEach { status ->
                        val count = allMedia.count { it.status == status }
                        val pct = if (totalItems > 0) count.toFloat() / totalItems else 0f

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = status.displayName, color = status.color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(text = "$count items", color = OnDarkTextMuted, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun MetricCard(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, DarkCardBorder, RoundedCornerShape(14.dp)),
        color = DarkSurface
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = label, fontSize = 11.sp, color = OnDarkTextMuted)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor
            )
        }
    }
}
