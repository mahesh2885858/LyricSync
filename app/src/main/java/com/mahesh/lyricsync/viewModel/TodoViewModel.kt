package com.mahesh.lyricsync.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahesh.lyricsync.data.TodoRepository
import com.mahesh.lyricsync.models.Todo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class TodoViewModel(
    private  val repository: TodoRepository
): ViewModel() {
    private val _uiState = MutableStateFlow(TodoUiState())
    val uiState: StateFlow<TodoUiState> = _uiState.asStateFlow()

    init {
        onIntent(TodoIntent.LoadTodos)
    }

    fun onIntent(intent: TodoIntent){
        when(intent){
            is TodoIntent.AddTodo->{
                viewModelScope.launch {

                val newTodo = Todo(
                    id= UUID.randomUUID().toString(),
                    title=intent.title,
                    completed = false
                )
                    repository.createItem(newTodo)
                _uiState.update { currentState->
                    currentState.copy(todos = currentState.todos+newTodo)
                }
                }
            }
            is TodoIntent.DeleteTodo->{
                viewModelScope.launch {
                    val todo = uiState.value.todos.first { it.id==intent.id }
                 repository.deleteItem(todo)
                _uiState.update { currentState->
                    currentState.copy(todos = currentState.todos.filterNot { it.id==intent.id })
                }
                }
            }
            is TodoIntent.LoadTodos->{
                loadTodos()
            }
            is TodoIntent.FetchTodosFromApi -> {
                fetchTodosFromApi()

            }
        }
    }

    private fun loadTodos(){
        viewModelScope.launch {
            val todos = repository.getAllTodos()
            _uiState.update {currentState->
                currentState.copy(todos = todos)

            }
        }
    }
    private fun fetchTodosFromApi(){
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true)
            }
            val result = repository.fetchTodosFromApi()
            result.onSuccess { todos->
                _uiState.update {
                    it.copy(isLoading = false, remoteTodos = todos)
                }
            }.onFailure { exception ->
                _uiState.update {
                    it.copy(isLoading = false, error = exception.message?:"Something went wrong")
                }
            }
        }
    }
}