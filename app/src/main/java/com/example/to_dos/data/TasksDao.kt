package com.example.to_dos.data

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TasksDao {
    /**
     * Gets all tasks for the particular date @param
     */
    @Query("SELECT * FROM tasks WHERE date = :date")
    fun getAllTasks(date: String?): Flow<List<Task>>

    /**
     * Adds a new task with the @params to the tasks table
     */
    @Query("INSERT INTO tasks (name, detail, date, completed) VALUES (:name, :detail, :date, :completed)")
    suspend fun addTask(name: String, detail: String, date: String, completed: Boolean)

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


    @Query ("UPDATE tasks SET name = :name, detail = :detail, date = :date WHERE id = :id")
    suspend fun editTask(id: Int, name: String, detail: String, date: String)


    @Query ("SELECT COUNT() FROM tasks WHERE date = :date AND completed = 1")
    fun getCheckedTasksCount(date: String?): Flow<Int>


    @Query ("SELECT COUNT() FROM tasks WHERE date = :date")
    fun getAllTasksCount(date: String?): Flow<Int>
}