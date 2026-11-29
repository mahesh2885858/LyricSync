package com.mahesh.lyricsync.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.toRoute
import com.mahesh.lyricsync.audioViewModel.AudioViewModel
import com.mahesh.lyricsync.lyricViewModel.LyricViewModel
import com.mahesh.lyricsync.screens.HomeScreen
import com.mahesh.lyricsync.screens.Player
import com.mahesh.lyricsync.screens.Summary
import com.mahesh.lyricsync.screens.TodoDetails
import com.mahesh.lyricsync.viewModel.TodoViewModel
import kotlinx.serialization.Serializable


@Serializable
data class PlayerScreen(val id: Long)

@Composable
fun NavigationSetup(viewModel: TodoViewModel) {
    val navController = rememberNavController()

    val audioViewModel: AudioViewModel = viewModel()
    val lyricViewModel: LyricViewModel = viewModel()
    val uiState = lyricViewModel.uiState.collectAsState().value
    val audioFiles = audioViewModel.uiState.collectAsState().value.audiFiles
    NavHost(
        navController = navController,
        startDestination = "todoList"

    ) {
        composable("todoList") {
            HomeScreen(viewModel, audioViewModel, navController)

        }
        composable(
            "todoDetails/{todoId}", arguments = listOf(
                navArgument("todoId") {
                    type = NavType.StringType
                }
            )) { backStackEntry ->
            val todoId = backStackEntry.arguments?.getString("todoId")
            TodoDetails(todoId)

        }
        composable(
            "player/{id}", arguments = listOf(
                navArgument("id") {
                    type = NavType.LongType
                }
            )) { backstackEntry ->
            val uuu = backstackEntry.toRoute<PlayerScreen>()
            Player(lyricViewModel, uuu.id, audioViewModel, navController)
        }
        composable(route = "/summary") {
            Summary(audioFiles,uiState.syncedLyrics, uiState.songId ?: 1234546, navController)
        }
    }
}