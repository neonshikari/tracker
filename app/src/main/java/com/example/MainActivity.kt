package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.AddCustomMediaDialog
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.MediaTrackerTheme
import com.example.viewmodel.MediaViewModel

import com.example.ui.theme.ThemeManager

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    ThemeManager.init(this)
    enableEdgeToEdge()
    setContent {
      MediaTrackerTheme {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = DarkBackground
        ) {
          MediaTrackerApp()
        }
      }
    }
  }
}

@Composable
fun MediaTrackerApp() {
  val navController = rememberNavController()
  val viewModel: MediaViewModel = viewModel()
  var showAddCustomDialog by remember { mutableStateOf(false) }

  NavHost(
    navController = navController,
    startDestination = "home"
  ) {
    composable("home") {
      HomeScreen(
        viewModel = viewModel,
        onNavigateToSearch = { navController.navigate("search") },
        onNavigateToDetail = { mediaId -> navController.navigate("detail/$mediaId?fromSearch=false") },
        onNavigateToStats = { navController.navigate("stats") },
        onOpenAddCustomDialog = { showAddCustomDialog = true }
      )
    }

    composable("search") {
      SearchScreen(
        viewModel = viewModel,
        onNavigateBack = { navController.popBackStack() },
        onNavigateToDetail = { mediaId -> navController.navigate("detail/$mediaId?fromSearch=true") },
        onOpenAddCustomDialog = { showAddCustomDialog = true }
      )
    }

    composable(
      route = "detail/{mediaId}?fromSearch={fromSearch}",
      arguments = listOf(
          navArgument("mediaId") { type = NavType.StringType },
          navArgument("fromSearch") { type = NavType.BoolType; defaultValue = false }
      )
    ) { backStackEntry ->
      val mediaId = backStackEntry.arguments?.getString("mediaId") ?: ""
      val fromSearch = backStackEntry.arguments?.getBoolean("fromSearch") ?: false
      DetailScreen(
        mediaId = mediaId,
        fromSearch = fromSearch,
        viewModel = viewModel,
        onNavigateBack = { navController.popBackStack() }
      )
    }

    composable("stats") {
      StatsScreen(
        viewModel = viewModel,
        onNavigateBack = { navController.popBackStack() }
      )
    }
  }

  if (showAddCustomDialog) {
    AddCustomMediaDialog(
      onDismiss = { showAddCustomDialog = false },
      onConfirm = { title, category, status, totalProgress, initialProgress, rating, creator, releaseYear, synopsis, notes, timesWatched ->
        viewModel.addCustomMedia(
          title = title,
          category = category,
          status = status,
          totalProgress = totalProgress,
          initialProgress = initialProgress,
          rating = rating,
          creator = creator,
          releaseYear = releaseYear,
          synopsis = synopsis,
          notes = notes,
          timesWatched = timesWatched
        )
        showAddCustomDialog = false
      }
    )
  }
}
