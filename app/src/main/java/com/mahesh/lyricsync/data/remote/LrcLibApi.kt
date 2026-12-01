package com.mahesh.lyricsync.data.remote

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

data class PublishLyricsRequest(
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
    suspend fun postLyrics(@Header("X-Publish-Token") publishToken: String, @Body publishLyricsRequest: PublishLyricsRequest): String

    @POST("api/request-challenge")
    suspend fun requestChallenge(): LrcLibChallenge
}