package com.mahesh.lyricsync.jobsViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahesh.lyricsync.data.remote.PublishLyricsRequest
import com.mahesh.lyricsync.data.remote.RetroFitClient
import com.mahesh.lyricsync.lyricViewModel.Status
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.MessageDigest

class JobsViewModel() : ViewModel() {
    private val _state = MutableStateFlow(JobsModel())
    val state = _state.asStateFlow()
    fun onIntent(intent: JobsIntent) {
        when (intent) {
            is JobsIntent.addJob -> {
                _state.value = _state.value.copy(
                    jobs = _state.value.jobs.plus(intent.job)
                )
            }

            is JobsIntent.updateJob -> {
                _state.value = _state.value.copy(
                    jobs = _state.value.jobs.map {
                        if (it.id == intent.id) {
                            it.copy(status = intent.status)
                        } else {
                            it
                        }
                    }

                )
            }
        }
    }


    private fun verifyNonce(result: ByteArray, target: ByteArray): Boolean {
        if (result.size != target.size) return false

        for (i in result.indices) {
            // Convert to unsigned (0..255) because Kotlin's Byte is signed (-128..127)
            val r = result[i].toUByte()
            val t = target[i].toUByte()
            if (r > t) {
                return false
            } else if (r < t) {
                break
            }
        }

        return true
    }

    private fun hexToBytes(hex: String): ByteArray {
        return ByteArray(hex.length / 2) { i ->
            hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
    }

    suspend fun solveChallenge(prefix: String, targetHex: String): String =
        withContext(Dispatchers.Default) {

            var nonce = 0L
            val target = hexToBytes(targetHex)
            val digest = MessageDigest.getInstance("SHA-256")

            while (true) {
                ensureActive()
                val input = "$prefix$nonce"
                // digest() computes the hash and automatically resets the instance for the next loop
                val hashed = digest.digest(input.toByteArray(Charsets.UTF_8))

                if (verifyNonce(hashed, target)) {
                    break;
                }
                nonce++
            }
            nonce.toString()
        }


    fun addJob(job: JobModel) {

        viewModelScope.launch {
            try {
                onIntent(JobsIntent.addJob(job))
                val challenge = RetroFitClient.lrcLibApi.requestChallenge()
                val nonce = solveChallenge(challenge.prefix, challenge.target)
                val publishToken = "${challenge.prefix}:${nonce}"
                val id = RetroFitClient.lrcLibApi.postLyrics(publishToken, PublishLyricsRequest(
                    trackName = job.track,
                    duration = job.duration,
                    plainLyrics = job.plainLyrics,
                    syncLyrics = job.syncedLyrics,
                    albumName = job.album,
                    artistName = job.artist
                ))
                Log.d("Mahesh-app", "publishToken: $publishToken")
                onIntent(JobsIntent.updateJob(job.id, Status.Success))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.d("Mahesh-app", "addJob: ${e.message}")
            }
        }
    }

    fun updateJob(id: Long, status: Status) {
        onIntent(JobsIntent.updateJob(id, status))
    }
}