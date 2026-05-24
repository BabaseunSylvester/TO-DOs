package com.example.to_dos.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val detail: String,
    val date: String,
    val zeroTime: String,
    val scheduleTime: String,
    val remind: Boolean,
    val completed: Boolean
)
