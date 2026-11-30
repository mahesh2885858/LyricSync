package com.mahesh.lyricsync.lyricViewModel

import com.mahesh.lyricsync.screens.LyricItem
import java.util.UUID

sealed interface LyricIntent {
    data class SaveSyncedLyrics(val syncedLyrics: List<LyricItem>) : LyricIntent
    data class SaveSongId(val id: Long) : LyricIntent
    data class UpdateTimeStamp(val id: UUID, val timeStamp: Long) : LyricIntent
    data class DeleteSingleItem(val id: UUID) : LyricIntent
    data object ClearState : LyricIntent

    data class UpdateSyncStatus(val id:Long,val status: Status): LyricIntent
}