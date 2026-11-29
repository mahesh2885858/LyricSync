package com.mahesh.lyricsync.audioViewModel

import android.net.Uri

data class AudioFileModel(
    val uri: Uri,
    val name: String,
    val artist: String,
    val duration: Long,
    val albumCover: Uri?,
    val id:Long,
    val album:String?
)
