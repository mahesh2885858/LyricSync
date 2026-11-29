package com.mahesh.lyricsync.lyricViewModel

import com.mahesh.lyricsync.screens.LyricItem

sealed interface LyricIntent {
    data class saveSyncedLyrics(val syncedLyrics: List<LyricItem>,val songId:Long) : LyricIntent
}