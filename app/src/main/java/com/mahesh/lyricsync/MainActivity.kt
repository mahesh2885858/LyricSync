package com.mahesh.lyricsync

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mahesh.lyricsync.data.TodoDatabase
import com.mahesh.lyricsync.data.TodoRepository
import com.mahesh.lyricsync.data.remote.RetroFitClient
import com.mahesh.lyricsync.lyricViewModel.LyricViewModel
import com.mahesh.lyricsync.navigation.NavigationSetup
import com.mahesh.lyricsync.ui.theme.LyricSyncTheme
import com.mahesh.lyricsync.viewModel.TodoViewModel
import com.mahesh.lyricsync.viewModel.TodoViewModelFactory


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


        setContent {
        val context = LocalContext.current
            val factory= remember{
            val database = TodoDatabase.getDatabase(context)
            val repository = TodoRepository(database.todoDao(), todoApi = RetroFitClient.todoApi)
                TodoViewModelFactory(repository)
            }
            val viewmodel: TodoViewModel = viewModel(factory = factory)
            LyricSyncTheme {
                NavigationSetup(viewModel = viewmodel)
            }
        }
    }
}




