package com.mahesh.lyricsync.lyricViewModel

import com.mahesh.lyricsync.screens.LyricItem

data class LyricModel(
    val syncedLyrics: List<LyricItem> =emptyList(),
    val songId:Long?=null,

)
