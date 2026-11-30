package com.mahesh.lyricsync.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.mahesh.lyricsync.R
import com.mahesh.lyricsync.audioViewModel.AudioFileModel
import com.mahesh.lyricsync.audioViewModel.AudioViewModel


@Composable
fun HomeScreen(
    audioVM: AudioViewModel,
    navController: NavHostController
) {
    val audioFilesState by audioVM.uiState.collectAsStateWithLifecycle()
    val audioFiles = audioFilesState.audiFiles

    val permissionGiven = remember { mutableStateOf(false) }
    val context = LocalContext.current
    val permissionString = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    val shouldShowRational = remember { mutableStateOf(false) }


    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { result ->
            Log.d("init", result.toString())
            if (!result) {
                shouldShowRational.value = (context as? Activity)?.let {
                    ActivityCompat.shouldShowRequestPermissionRationale(it, permissionString)
                } ?: false
            } else {
                permissionGiven.value = true
                audioVM.onInitialLoad(context)
            }
        }


    LaunchedEffect(Unit) {
        Log.d("init", "$permissionGiven")
        val result =
            ContextCompat.checkSelfPermission(context, permissionString)
        permissionGiven.value = result == PackageManager.PERMISSION_GRANTED
        if (permissionGiven.value) {
            Log.d("init", "Permission is given")
            audioVM.onInitialLoad(context)
        } else {
            Log.d("init", "Permission is not given")
            launcher.launch(permissionString)
        }
    }



    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.Black)
            .padding(top = 12.dp)
    ) {

        Header(
            modifier = Modifier.padding(12.dp),
            isLoading = audioFilesState.isLoading,
            refresh = { audioVM.loadAudiFiles(context) },
            navController
        )
        if (audioFilesState.isLoading) {
            CircularProgressIndicator()
        } else {

            AudioList(modifier = Modifier, audioFiles, navController)
        }
    }
}

@Composable
fun Header(modifier: Modifier, isLoading: Boolean = false, refresh: () -> Unit,navController: NavHostController) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, start = 12.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Box(
            modifier=Modifier.clickable(onClick = {
                navController.navigate("jobs")
            })
        ) {

            Text("Tasks ", color = Color.White)
        }
        Box(

        ) {
            if (isLoading) {
                CircularProgressIndicator()

            } else {

                Button(onClick = {
                    refresh()
                }) {
                    Text("Refresh")
                }
            }
        }
    }
}

@Composable
fun AudioList(
    modifier: Modifier,
    todos: List<AudioFileModel>,
    navController: NavHostController,
) {
    LazyColumn(
        modifier = modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(todos, { it.uri.toString() }) { todo ->

            Card(
                modifier = modifier.fillMaxWidth(),
                onClick = {
                    Log.d("Todos: ", todo.name)
                    navController.navigate("player/${todo.id}")

                }
            ) {
                Row(
                    modifier = modifier
                        .fillMaxWidth()
                        .height(75.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically


                ) {
                    if (todo.albumCover !== null) {

                        AsyncImage(
                            model = todo.albumCover,
                            contentDescription = "Image album cover",
                            modifier = Modifier.size(70.dp)
                        )
                    }

                    Text(
                        todo.name,
                        modifier = modifier
                            .padding(12.dp)
                            .weight(1f),
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(
                        onClick = {

                        }
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_delete),
                            contentDescription = "Delete todo",
                            tint = Color.Red
                        )
                    }
                }
            }
        }
    }
}


