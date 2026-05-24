package com.example.to_dos.data

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TasksDao {
    /**
     * Gets all tasks for the particular date @param
     */
    @Query("SELECT * FROM tasks WHERE date LIKE :dateQuery || '%'")
    fun getAllTasks(dateQuery: String?): Flow<List<Task>>

    /**
     * Adds a new task with the @params to the tasks table
     */
    @Query("INSERT INTO tasks (name, detail, date, zeroTime, scheduleTime, remind, completed) VALUES (:name, :detail, :date, :zeroTime, :scheduleTime, :remind, :completed)")
    suspend fun addTask(name: String, detail: String, date: String, zeroTime: String, scheduleTime: String, remind: Boolean, completed: Boolean): Long

    /**
     * Deletes the task with the particular name @param
     */
    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun removeTask(id: Int)

    /**
     * Updates the task details with the completed @param
     */
    @Query ("UPDATE tasks SET completed = :completed WHERE id = :id ")
    suspend fun toggleTask(id: Int, completed: Boolean)


    @Query ("UPDATE tasks SET name = :name, detail = :detail, date = :date, zeroTime = :zeroTime, scheduleTime = :scheduleTime, remind = :remind WHERE id = :id")
    suspend fun editTask(id: Int, name: String, detail: String, date: String, zeroTime: String, scheduleTime: String, remind: Boolean)


    @Query ("SELECT COUNT() FROM tasks WHERE date LIKE :dateQuery || '%' AND completed = 1")
    fun getCheckedTasksCount(dateQuery: String?): Flow<Int>


    @Query ("SELECT COUNT() FROM tasks WHERE date LIKE :dateQuery || '%'")
    fun getAllTasksCount(dateQuery: String?): Flow<Int>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTask(id: Int): Task?
}