package com.mahesh.lyricsync.screens

import android.content.ContentUris
import android.provider.MediaStore
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.navigation.NavHostController
import com.mahesh.lyricsync.audioViewModel.AudioViewModel
import com.mahesh.lyricsync.components.LyricItemUi
import com.mahesh.lyricsync.components.ManualLyricsEditor
import com.mahesh.lyricsync.components.PlayerUI
import com.mahesh.lyricsync.lyricViewModel.LyricIntent
import com.mahesh.lyricsync.lyricViewModel.LyricViewModel
import kotlinx.coroutines.launch
import java.util.UUID
import androidx.media3.common.Player as MusicPlayer

data class LyricItem(
    val id: UUID,
    val text: String,
    val timestamp: Long,
    val positionLabel: String
)

@Composable
fun Player(
    lyricViewModel: LyricViewModel,
    id: Long,
    audioViewModel: AudioViewModel,
    navController: NavHostController,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val player = remember {
        ExoPlayer.Builder(context).setSeekForwardIncrementMs(5_000).setSeekBackIncrementMs(5_000)
            .build()
    }
    val uiState = audioViewModel.uiState
    val audio = uiState.collectAsState().value.audiFiles.find { it.id == id }
    val lyrics = remember { mutableStateListOf<LyricItem>() }
    val plainLyrics = remember { mutableStateOf("") }
    val enterLyricsManually = remember { mutableStateOf(false) }
    val isPlaying = remember { mutableStateOf(false) }
    val clipboard = LocalClipboard.current

    DisposableEffect(Unit) {
        onDispose {
            player.release()
        }
    }
    LaunchedEffect(Unit) {
        val uri =
            ContentUris.withAppendedId(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                id
            )
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        player.addListener(object : MusicPlayer.Listener {
            override fun onIsPlayingChanged(isSongPlaying: Boolean) {
                isPlaying.value = isSongPlaying
            }

        })
    }

    val closeManualEditor = {
        enterLyricsManually.value = false
    }

    val updateLyrics = { lyricsList: List<LyricItem> ->
        lyrics.addAll(lyricsList)

    }

    fun toLrcTimestamp(milliseconds: Long): String {
        val time = milliseconds.coerceAtLeast(0)
        val minutes = time / 60_000
        val seconds = (time % 60_000) / 1_000
        val centiseconds = (time % 1_000) / 10

        return "[%02d:%02d.%02d]".format(minutes, seconds, centiseconds)
    }

    val getTimeStamp = { id: UUID ->
        val currentPos = player.currentPosition
        val updated = lyrics.map { it ->
            if (id == it.id) it.copy(
                timestamp = currentPos,
                positionLabel = toLrcTimestamp(currentPos)
            ) else it
        }
        lyrics.clear()
        lyrics.addAll(updated)

    }

    val onClickNextBtn = {
        lyricViewModel.onIntent(LyricIntent.saveSyncedLyrics(lyrics, id))
        navController.navigate("/summary")
    }

    suspend fun onClipboardPress() {
        val text = clipboard.getClipEntry()?.clipData?.getItemAt(0)?.text?.toString()
        if (text?.isNotBlank() == true) {

            val list = text
                .lineSequence()
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .map { LyricItem(UUID.randomUUID(), it, 0, positionLabel = "[00:00.00]") }
                .toList()
            updateLyrics(list)
        }
    }

//    val enableNextBtn = lyrics.isNotEmpty() && lyrics.all { it -> it.timestamp > 0 }
    val enableNextBtn = true

    val deleteLyric = { id: UUID ->
        lyrics.removeIf { it.id == id }
    }

    Scaffold(
        bottomBar = {
            PlayerUI(Modifier, audio, player, isPlaying.value)
        },
        topBar = {
            if (!enterLyricsManually.value) {

                Row(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(12.dp, 0.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(onClick = {
                        navController.popBackStack()
                    }) {
                        Text("Back")
                    }
                    Button(
                        onClick = {
                            onClickNextBtn()
                        },
                        enabled = enableNextBtn
                    ) {
                        Text("Next")
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {

            if (enterLyricsManually.value) {
                ManualLyricsEditor(closeManualEditor, updateLyrics)
            } else if (lyrics.isNotEmpty()) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(12.dp, 12.dp)
                ) {
                    items(lyrics) { item ->
                        LyricItemUi(item, getTimeStamp, deleteLyric)
                    }
                }
            } else {

                Button(
                    onClick = {
                        scope.launch {

                            onClipboardPress()
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .align(Alignment.CenterHorizontally)
                ) {
                    Text("Paste lyrics from clipboard")
                }
                Button(
                    onClick = { enterLyricsManually.value = true },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .align(Alignment.CenterHorizontally)
                ) {
                    Text("Enter lyrics manually")
                }
            }
        }
    }

}

