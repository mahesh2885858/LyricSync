package com.mahesh.lyricsync.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mahesh.lyricsync.models.Todo

@Dao
interface TodoDao {
    @Insert
    suspend fun insertTodo(todo: Todo)
    @Delete
    suspend fun removeTodo(todo:Todo)
    @Update
    suspend fun updateTodo(todo:Todo)
    @Query("SELECT * FROM todos")
    suspend fun getAllTodos():List<Todo>
}