package com.mahesh.lyricsync.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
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
import com.mahesh.lyricsync.viewModel.TodoIntent
import com.mahesh.lyricsync.viewModel.TodoViewModel


@Composable
fun HomeScreen(
    viewModel: TodoViewModel,
    audioVM: AudioViewModel,
    navController: NavHostController
) {
    val openModal = remember { mutableStateOf(false) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val audioFilesState by audioVM.uiState.collectAsStateWithLifecycle()
    val audioFiles = audioFilesState.audiFiles
    val addTodo = { title: String ->

        viewModel.onIntent(TodoIntent.AddTodo(title))
    }

    val deleteTodo = { id: String ->
        viewModel.onIntent(TodoIntent.DeleteTodo(id))

    }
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
            Log.d("init", "Can we show rational ${shouldShowRational.toString()}")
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
            openModal = openModal,
            isLoading = audioFilesState.isLoading,
            refresh= { audioVM.loadAudiFiles(context) }
        )
        if (audioFilesState.isLoading) {
            CircularProgressIndicator()
        } else if (uiState.error != null) {

            Text("Something rendering here", color = Color.White)
        } else {

            TodoList(modifier = Modifier, audioFiles, navController, deleteTodo)
        }
        if (openModal.value) TodoModal(openModal, addTodo)
    }
}

@Composable
fun Header(modifier: Modifier, openModal: MutableState<Boolean>,isLoading: Boolean=false,refresh:()->Unit) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, start = 12.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Box(
        ) {

            Text("Tasks ", color = Color.White)
        }
        Box(

        ) {
            if(isLoading){
                CircularProgressIndicator()

            }else{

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
fun TodoList(
    modifier: Modifier,
    todos: List<AudioFileModel>,
    navController: NavHostController,
    deleteTodo: (String) -> Unit
) {
    LazyColumn(
        modifier = modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(todos,{it.uri.toString()}) { todo ->

            Card(
                modifier = modifier.fillMaxWidth(),
                onClick = {
                    Log.d("Todos: ", todo.name)
                    navController.navigate("todoDetails/${todo.name}")

                }
            ) {
                Row(
                    modifier = modifier.fillMaxWidth().height(75.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically


                ) {
                    if(todo.albumCover!==null){

                        AsyncImage(
                        model = todo.albumCover,
                        contentDescription = "Image album cover",
                            modifier = Modifier.size(70.dp)
                        )
                    }

                    Text(todo.name, modifier = modifier.padding(12.dp).weight(1f), overflow = TextOverflow.Ellipsis)
                    IconButton(
                        onClick = {
                            deleteTodo(todo.duration.toString())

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

@Composable
fun TodoModal(openModal: MutableState<Boolean>, addTodo: (String) -> Unit) {
    val todoText = remember { mutableStateOf("") }
    AlertDialog(

        onDismissRequest = {
            openModal.value = false
        },
        title = { Text(text = "Enter task") },
        text = {
            OutlinedTextField(
                value = todoText.value,
                placeholder = { Text("Enter todo name") },
                onValueChange = { text: String ->
                    todoText.value = text
                },
                singleLine = true
            )

        },
        confirmButton = {
            TextButton(onClick = {
                addTodo(todoText.value)
                openModal.value = false
            }) { Text("Add Todo") }
        },
        dismissButton = {
            TextButton(onClick = { openModal.value = false }) { Text("Cancel") }
        },


        )
}


