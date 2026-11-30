package com.mahesh.lyricsync.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

data class LyricObject(
    val albumName: String,
    val artistName: String,
    val duration: Long,
    val plainLyrics: String,
    val trackName: String,
    val syncLyrics: String
)

data class LrcLibChallenge(
    val prefix: String,
    val target: String
)

interface LrcLibApi {
    @POST("api/publish")
    suspend fun postLyrics(@Body lyricObject: LyricObject): String

    @POST("api/request-challenge")
    suspend fun requestChallenge(): LrcLibChallenge
}