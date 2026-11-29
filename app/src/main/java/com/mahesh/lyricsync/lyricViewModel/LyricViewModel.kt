package com.mahesh.lyricsync.lyricViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahesh.lyricsync.data.remote.LyricObject
import com.mahesh.lyricsync.data.remote.RetroFitClient
import com.mahesh.lyricsync.screens.LyricItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okio.IOException
import java.util.UUID

class LyricViewModel() : ViewModel() {
    private val _state = MutableStateFlow(LyricModel())
    val uiState = _state.asStateFlow()
    private fun toLrcTimestamp(milliseconds: Long): String {
        val time = milliseconds.coerceAtLeast(0)
        val minutes = time / 60_000
        val seconds = (time % 60_000) / 1_000
        val centiseconds = (time % 1_000) / 10

        return "[%02d:%02d.%02d]".format(minutes, seconds, centiseconds)
    }

    fun onIntent(intent: LyricIntent) {
        when (intent) {
            is LyricIntent.SaveSyncedLyrics -> {
                _state.value = _state.value.copy(
                    syncedLyrics = intent.syncedLyrics,
                )
            }

            is LyricIntent.SaveSongId -> {
                _state.value = _state.value.copy(
                    songId = intent.id

                )
            }

            is LyricIntent.UpdateTimeStamp -> {
                _state.value = _state.value.copy(
                    syncedLyrics = _state.value.syncedLyrics.map { it ->

                        if (intent.id == it.id) it.copy(
                            timestamp = intent.timeStamp,
                            positionLabel = toLrcTimestamp(intent.timeStamp)
                        ) else it
                    }
                )
            }

            is LyricIntent.DeleteSingleItem -> {
                _state.value = _state.value.copy(
                    syncedLyrics = _state.value.syncedLyrics.filterNot { it -> it.id == intent.id }
                )
            }

            is LyricIntent.ClearState -> {
                _state.value = _state.value.copy(
                    syncedLyrics = emptyList(),
                    songId = null
                )
            }
        }
    }

    fun saveLyrics(lyrics: List<LyricItem>) {
        onIntent(LyricIntent.SaveSyncedLyrics(lyrics))
    }

    fun saveSongId(id: Long) {
        onIntent(LyricIntent.SaveSongId(id))
    }

    fun updateTimeStamp(id: UUID, timestamp: Long) {
        onIntent(LyricIntent.UpdateTimeStamp(id, timestamp))
    }

    fun deleteSingleItem(id: UUID) {
        onIntent(LyricIntent.DeleteSingleItem(id))
    }

    fun resetLyrics() {
        onIntent(LyricIntent.ClearState)
    }

    val publishLyrics= {
        viewModelScope.launch {
            try {

                val result =
                    RetroFitClient.lrcLibApi.postLyrics(LyricObject("", "", 123456, "", "", ""))
            } catch (e: IOException) {
                Log.d("Mahesh-app", e.toString())
            }
        }
    }
}
