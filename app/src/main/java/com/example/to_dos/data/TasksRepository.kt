package com.example.to_dos.data

import kotlinx.coroutines.flow.Flow

interface TasksRepository {
    fun getAllTasks(date: Long?): Flow<List<Task>>

    suspend fun addTask(name: String, detail: String, date: Long)

    suspend fun removeTask(id: Int)

    suspend fun updateTask(id: Int, completed: Boolean)

    suspend fun editTask(id: Int, name: String, detail: String, date: Long)

    fun getCheckedTasksCount(date: Long?): Flow<Int>

    fun getAllTasksCount(date: Long?): Flow<Int>
}