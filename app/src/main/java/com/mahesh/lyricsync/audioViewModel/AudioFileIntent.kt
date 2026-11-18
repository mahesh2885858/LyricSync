package com.mahesh.lyricsync.audioViewModel

sealed interface AudioFileIntent {
    data class  SaveAudioFiles(val files: List<AudioFileModel>): AudioFileIntent
}