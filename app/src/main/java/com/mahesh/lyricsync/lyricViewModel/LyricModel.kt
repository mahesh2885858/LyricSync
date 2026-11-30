package com.mahesh.lyricsync.lyricViewModel

import com.mahesh.lyricsync.screens.LyricItem

sealed interface Status {
    data object Idle : Status
    data object Loading : Status
    data object Success : Status
    data object Done : Status
}

data class LyricModel(
    val syncedLyrics: List<LyricItem> = emptyList(),
    val songId: Long? = null,
    val syncStatus: Status = Status.Idle

)
