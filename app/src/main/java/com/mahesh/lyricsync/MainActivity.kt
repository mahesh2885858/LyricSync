package com.mahesh.lyricsync

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mahesh.lyricsync.navigation.NavigationSetup
import com.mahesh.lyricsync.ui.theme.LyricSyncTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


        setContent {

            LyricSyncTheme {
                NavigationSetup()
            }
        }
    }
}




