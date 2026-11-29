package com.mahesh.lyricsync.audioViewModel

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AudioViewModel() : ViewModel() {
    private val _uiState = MutableStateFlow(AudioUiState())
    val uiState: StateFlow<AudioUiState> = _uiState.asStateFlow()
    private var hasFetchedInitialData = false;
    fun onIntent(intent: AudioFileIntent) {
        when (intent) {
            is AudioFileIntent.SaveAudioFiles -> {
                _uiState.update {
                    it.copy(audiFiles = intent.files)
                }

            }
        }
    }

    fun onInitialLoad(context: Context) {
        if (!hasFetchedInitialData) {
            loadAudiFiles(context)
            hasFetchedInitialData = true;
        }
    }

    fun loadAudiFiles(context: Context) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true)
            }
            try {

                val files = withContext(Dispatchers.IO) {
                    context.contentResolver.query(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        arrayOf(
                            MediaStore.Audio.Media._ID,
                            MediaStore.Audio.Media.DURATION,
                            MediaStore.Audio.Media.DISPLAY_NAME,
                            MediaStore.Audio.Media.ARTIST,
                            MediaStore.Audio.Media.ALBUM_ID,
                            MediaStore.Audio.Media.ALBUM,
                        ),
                        "${MediaStore.Audio.Media.IS_MUSIC} != 0",
                        null,
                        null
                    )?.use { cursor ->
                        val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                        val durationCol =
                            cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                        val displayNameCol =
                            cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
                        val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                        val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                        val albumNameCol =
                            cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                        val tempAudioFiles = mutableListOf<AudioFileModel>()
                        var count = 0;
                        val limit = 150;
                        while (cursor.moveToNext() && count < limit) {
                            val id = cursor.getLong(idCol)
                            val uri =
                                ContentUris.withAppendedId(
                                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                                    id
                                )
                            val albumId = cursor.getLong(albumCol)
                            val albumName = cursor.getString(albumNameCol)
                            val albumUri = ContentUris.withAppendedId(
                                MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
                                albumId
                            )
                            val artist = cursor.getString(artistCol)
                            val duration = cursor.getLong(durationCol)
                            val name = cursor.getString(displayNameCol)
                            tempAudioFiles.add(
                                AudioFileModel(
                                    uri,
                                    name,
                                    artist,
                                    duration,
                                    albumCover = albumUri,
                                    id,
                                    albumName
                                )
                            )
                            count++
                        }
                        tempAudioFiles
                    }
                }
                if (files !== null) {

                    onIntent(AudioFileIntent.SaveAudioFiles(files))
                }

            } catch (e: Throwable) {
                Log.d("mahesh-app-ww", e.toString())
            } finally {


                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }


}