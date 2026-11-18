package com.mahesh.lyricsync.viewModel

sealed interface TodoIntent {
    data class AddTodo(
        val title:String
    ): TodoIntent
    data class DeleteTodo(
        val id:String
    ): TodoIntent

    data object LoadTodos:TodoIntent

    data object FetchTodosFromApi: TodoIntent

}