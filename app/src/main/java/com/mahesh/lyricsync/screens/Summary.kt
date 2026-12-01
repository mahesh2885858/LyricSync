package com.mahesh.lyricsync.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mahesh.lyricsync.R
import com.mahesh.lyricsync.audioViewModel.AudioFileModel
import com.mahesh.lyricsync.jobsViewModel.JobModel
import com.mahesh.lyricsync.lyricViewModel.Status
import kotlinx.coroutines.Job

@Composable
fun Summary(
    audioFiles: List<AudioFileModel>, syncedLyrics: List<LyricItem>, id: Long,
    navController: NavHostController,
    publishLyrics: (job: JobModel) -> Unit,
    resetLyrics: () -> Unit,
    openSnack: () -> Job
) {


    val songFile = audioFiles.find { it.id == id }
    var songTitle by remember { mutableStateOf(songFile?.name?.substringBeforeLast(".") ?: "") }
    var album by remember { mutableStateOf(songFile?.album ?: "") }
    var artist by remember { mutableStateOf(songFile?.artist ?: "") }
    var duration by remember { mutableLongStateOf(songFile?.duration ?: 0) }
    var expandSyncedLyrics by remember { mutableStateOf(false) }
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    publishLyrics(
                        JobModel(
                            id = id,
                            track = songTitle,
                            album = album,
                            artist = artist,
                            syncedLyrics = syncedLyrics.joinToString("\n") { "${it.positionLabel} ${it.text}" },
                            duration = duration,
                            status = Status.Loading,
                            plainLyrics = syncedLyrics.joinToString("\n") { it.text }
                        ))
                    navController.navigate("jobs") {
                        popUpTo("home") {
                            inclusive = false
                        }
                        resetLyrics()
                        openSnack()
                    }
                },

                ) {
                Icon(
                    painter = painterResource(R.drawable.check),
                    contentDescription = "Save"
                )
            }
        },
        floatingActionButtonPosition = FabPosition.End,


        ) { innerPadding ->

        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {

            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextField(
                    value = songTitle,
                    onValueChange = { songTitle = it },
                    label = { Text("Song Title") },
                    modifier = Modifier.fillMaxWidth()
                )

                TextField(
                    value = album,
                    onValueChange = { album = it },
                    label = { Text("Album") },

                    modifier = Modifier.fillMaxWidth()

                )
                TextField(
                    value = artist,
                    label = { Text("Artist") },

                    onValueChange = { artist = it },
                    modifier = Modifier.fillMaxWidth()

                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(8.dp, 0.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandSyncedLyrics = !expandSyncedLyrics }
                            .padding(0.dp, 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Synced lyrics")
                        Icon(
                            painter = painterResource(R.drawable.chevron_forward),
                            contentDescription = "Expand/Collapse"
                        )
                    }
                    AnimatedVisibility(
                        visible = expandSyncedLyrics,
                        modifier = Modifier.fillMaxWidth(),
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .navigationBarsPadding()
                                .verticalScroll(
                                    rememberScrollState()
                                ),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            syncedLyrics.forEach {
                                Text(it.positionLabel + " " + it.text)
                            }
                        }
                    }
                }
            }

        }
    }
}