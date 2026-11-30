package com.mahesh.lyricsync.jobsViewModel

import com.mahesh.lyricsync.lyricViewModel.Status
import com.mahesh.lyricsync.screens.LyricItem


data class JobModel(
    val id: Long,
    val status: Status,
    val artist:String,
    val album:String,
    val track:String,
    val duration:Long,
    val syncedLyrics:List<LyricItem>,
    val plainLyrics:String
)



data class JobsModel(
    val jobs: List<JobModel> = emptyList(),

)
