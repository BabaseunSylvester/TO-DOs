package com.example.to_dos.data

import com.example.to_dos.extras.toFormattedDateString
import kotlinx.coroutines.flow.Flow

class ToDoTasksRepository(private val tasksDao: TasksDao) : TasksRepository {

    override fun getAllTasks(date: Long?): Flow<List<Task>> {
        val dateX = date.toFormattedDateString()
        return tasksDao.getAllTasks(dateX)
    }

    override suspend fun addTask(name: String, detail: String, date: Long) {
        val dateX = date.toFormattedDateString()
        tasksDao.addTask(name = name, detail = detail, date = dateX, completed = false)
    }

    override suspend fun removeTask(id: Int) {
        tasksDao.removeTask(id)
    }

    override suspend fun updateTask(id: Int, completed: Boolean) {
        tasksDao.toggleTask(id = id, completed = completed)
    }

    override suspend fun editTask(id: Int, name: String, detail: String, date: Long) {
        val dateX = date.toFormattedDateString()
        tasksDao.editTask(id = id, name = name, detail = detail, date = dateX)
    }

    override fun getCheckedTasksCount(date: Long?): Flow<Int> {
        val dateX = date.toFormattedDateString()
        return tasksDao.getCheckedTasksCount(dateX)
    }

    override fun getAllTasksCount(date: Long?): Flow<Int> {
        val dateX = date.toFormattedDateString()
        return tasksDao.getAllTasksCount(dateX)
    }
}