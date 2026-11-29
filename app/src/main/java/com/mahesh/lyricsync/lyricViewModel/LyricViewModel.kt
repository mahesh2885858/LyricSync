package com.mahesh.lyricsync.lyricViewModel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class LyricViewModel() : ViewModel() {
    private val _state = MutableStateFlow(LyricModel())
    val uiState = _state.asStateFlow()
    fun onIntent(intent: LyricIntent) {
        when (intent) {
            is LyricIntent.saveSyncedLyrics -> {
                _state.value = _state.value.copy(
                    syncedLyrics = intent.syncedLyrics,
                    songId = intent.songId
                )
            }
        }
    }
}
