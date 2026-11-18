package com.mahesh.lyricsync.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mahesh.lyricsync.audioViewModel.AudioViewModel
import com.mahesh.lyricsync.screens.HomeScreen
import com.mahesh.lyricsync.screens.TodoDetails
import com.mahesh.lyricsync.viewModel.TodoViewModel

@Composable
fun NavigationSetup(viewModel: TodoViewModel){
    val navController = rememberNavController()
//    val todos = remember {
//
//        mutableStateListOf(
//            Todo("1", "learn kotlin", false),
//            Todo("2", "learn compose", false),
//        )
//    }
//    val viewModel: TodoViewModel = viewModel()
    val audioViewModel: AudioViewModel = viewModel()
    NavHost(
        navController = navController,
        startDestination = "todoList"

    ) {
        composable("todoList") {
            HomeScreen (viewModel, audioViewModel,navController)

        }
        composable("todoDetails/{todoId}", arguments = listOf(
            navArgument("todoId"){
                type = NavType.StringType
            }
        )) { backStackEntry->
            val todoId = backStackEntry.arguments?.getString("todoId")
            TodoDetails(todoId)

        }
    }
}