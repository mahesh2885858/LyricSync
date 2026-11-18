package com.mahesh.lyricsync.audioViewModel

data class AudioUiState(
    val audiFiles: List<AudioFileModel> = emptyList(),
    val isLoading: Boolean =false,
    val error:String?=null
)
