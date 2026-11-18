package com.mahesh.lyricsync.viewModel

import com.mahesh.lyricsync.data.remote.TodoDto
import com.mahesh.lyricsync.models.Todo

data class TodoUiState(
    val todos:List<Todo> = emptyList(),
    val isLoading:Boolean = false,
    val error:String?=null,
    val remoteTodos:List<TodoDto> = emptyList()

)
