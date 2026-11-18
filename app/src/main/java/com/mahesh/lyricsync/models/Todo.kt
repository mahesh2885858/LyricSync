package com.mahesh.lyricsync.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todos")
data class Todo(
    @PrimaryKey
    val id: String,
    val title: String,
    val completed: Boolean = false
)

