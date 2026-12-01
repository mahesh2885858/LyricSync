package com.mahesh.lyricsync.screens

import android.content.ContentUris
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableLongStateOf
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
import com.mahesh.lyricsync.lyricViewModel.LyricViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.time.Duration.Companion.milliseconds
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

    val lyricsState = lyricViewModel.uiState.collectAsState().value
    val lyrics = lyricsState.syncedLyrics
    val enterLyricsManually = remember { mutableStateOf(false) }
    val isPlaying = remember { mutableStateOf(false) }
    val clipboard = LocalClipboard.current
    val currentPos = remember { mutableLongStateOf(0L) }
    val isActive = remember { mutableStateOf(false) }
    var positionJob: Job? = null
    val lazyListState = rememberLazyListState()
    val errorLyricId =remember { mutableStateOf<UUID>(UUID.randomUUID()) }

    fun startPositionUpdates() {
        if (positionJob?.isActive == true) return
        positionJob = scope.launch {
            while (isActive.value) {
                currentPos.longValue = player.currentPosition
                delay(250.milliseconds)
            }
        }
    }

    fun stopPositionUpdates() {
        positionJob?.cancel()
        positionJob = null
    }

    BackHandler {
        navController.popBackStack()
        lyricViewModel.resetLyrics()
    }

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
                if (isSongPlaying) {
                    startPositionUpdates()
                    isActive.value = true
                } else {
                    stopPositionUpdates()
                    currentPos.longValue = player.currentPosition
                    isActive.value = false
                }
            }


        })
    }

    val closeManualEditor = {
        enterLyricsManually.value = false
    }

    val updateLyrics = { lyricsList: List<LyricItem> ->
        lyricViewModel.saveLyrics(lyricsList)

    }

    val getTimeStamp = { id: UUID ->
        val currentPos = player.currentPosition

        lyricViewModel.updateTimeStamp(id, currentPos)

    }

    val findAndScrollToIndex = { id: UUID ->
        val index = lyrics.indexOfFirst { it.id == id }
        if (index >= 0) {
            scope.launch {
                lazyListState.animateScrollToItem(
                    index
                )
            }
        }

    }

    val onClickNextBtn = {
        var prev: Long = 0
        var stop = false
        for ((index, item) in lyrics.withIndex()) {
            prev = if (index == 0) {
                item.timestamp
            } else if (prev < item.timestamp) {
                item.timestamp
            } else {
                findAndScrollToIndex(item.id)
                stop = true
                errorLyricId.value = item.id

                break
            }

        }
        if (!stop) {
            lyricViewModel.saveSongId(id)
            navController.navigate("summary")
        }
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

    val enableNextBtn = lyrics.isNotEmpty()
//    val enableNextBtn = true

    val deleteLyric = { id: UUID ->
        lyricViewModel.deleteSingleItem(id)
    }

    Scaffold(
        bottomBar = {
            PlayerUI(Modifier, audio, player, isPlaying.value, currentPos.longValue)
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
                        lyricViewModel.resetLyrics()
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
                    modifier = Modifier.padding(12.dp, 12.dp),
                    state = lazyListState
                ) {
                    items(lyrics) { item ->
                        LyricItemUi(item, getTimeStamp, deleteLyric,errorLyricId==item.id)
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

