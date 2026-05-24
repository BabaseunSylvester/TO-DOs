package com.example.to_dos.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

interface TasksRepository {
    fun getAllTasks(date: LocalDateTime?): Flow<List<Task>>

    suspend fun addTask(name: String, detail: String, date: LocalDateTime, scheduleTime: String, remind: Boolean)

    suspend fun removeTask(id: Int)

    suspend fun updateTask(id: Int, completed: Boolean)

    suspend fun editTask(id: Int, name: String, detail: String, date: LocalDateTime, scheduleTime: String, remind: Boolean)

    fun getCheckedTasksCount(date: LocalDateTime?): Flow<Int>

    fun getAllTasksCount(date: LocalDateTime?): Flow<Int>
}