package com.mahesh.lyricsync.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.toRoute
import com.mahesh.lyricsync.audioViewModel.AudioViewModel
import com.mahesh.lyricsync.jobsViewModel.JobsViewModel
import com.mahesh.lyricsync.lyricViewModel.LyricViewModel
import com.mahesh.lyricsync.lyricViewModel.Status
import com.mahesh.lyricsync.screens.HomeScreen
import com.mahesh.lyricsync.screens.Jobs
import com.mahesh.lyricsync.screens.Player
import com.mahesh.lyricsync.screens.Summary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlin.time.Duration.Companion.milliseconds


@Serializable
data class PlayerScreen(val id: Long)

@Composable
fun NavigationSetup() {
    val navController = rememberNavController()

    val audioViewModel: AudioViewModel = viewModel()
    val lyricViewModel: LyricViewModel = viewModel()
    val jobsViewModel: JobsViewModel = viewModel()
    val uiState = lyricViewModel.uiState.collectAsState().value
    val audioFiles = audioViewModel.uiState.collectAsState().value.audiFiles
    val jobsList = jobsViewModel.state.collectAsState().value.jobs
    val inProgressCount = jobsList.count { it -> it.status == Status.Loading }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val openSnack = {
        scope.launch {
            val job = launch {
                snackbarHostState.showSnackbar(
                    message = "Job is queued",
                    duration = SnackbarDuration.Indefinite
                )

            }
            delay(2_000.milliseconds)

            snackbarHostState.currentSnackbarData?.dismiss()
            job.cancel()
        }
    }
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(audioViewModel, navController, inProgressCount)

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
            composable(route = "summary") {
                Summary(
                    audioFiles,
                    uiState.syncedLyrics,
                    uiState.songId ?: 1234546,
                    navController,
                    jobsViewModel::addJob,
                    lyricViewModel::resetLyrics,
                    openSnack
                )
            }
            composable(route = "jobs") {
                Jobs(jobsList)
            }
        }
    }
}