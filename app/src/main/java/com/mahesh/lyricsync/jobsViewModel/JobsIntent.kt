package com.mahesh.lyricsync.jobsViewModel

import com.mahesh.lyricsync.lyricViewModel.Status

sealed interface JobsIntent {
    data class addJob(val job: JobModel) : JobsIntent
    data class updateJob(val id:Long,val status: Status) : JobsIntent
}