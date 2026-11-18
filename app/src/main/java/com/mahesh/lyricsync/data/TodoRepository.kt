package com.mahesh.lyricsync.data

import com.mahesh.lyricsync.data.remote.TodoApi
import com.mahesh.lyricsync.data.remote.TodoDto
import com.mahesh.lyricsync.models.Todo

class TodoRepository(
    private val todoDao: TodoDao,
    private  val todoApi: TodoApi
) {
    suspend fun getAllTodos(): List<Todo> {
        return todoDao.getAllTodos()
    }

    suspend fun createItem(todo: Todo) {
        return todoDao.insertTodo(todo)
    }

    suspend fun deleteItem(todo: Todo) {
        return todoDao.removeTodo(todo)
    }

    suspend fun updateItem(todo: Todo) {
        return todoDao.updateTodo(todo)
    }

    suspend fun fetchTodosFromApi():
        Result<List<TodoDto>>{
            return try {
                val todos = todoApi.getTodos()
                Result.success(todos)
            }catch (e: Exception){
                Result.failure(e)
            }

    }

}