package com.example.to_dos.data

import com.example.to_dos.extras.toCurrentTimeZoneString
import com.example.to_dos.extras.toFormattedDateString
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

class ToDoTasksRepository(private val tasksDao: TasksDao) : TasksRepository {

    override fun getAllTasks(date: LocalDateTime?): Flow<List<Task>> {
        val dateX = date.toCurrentTimeZoneString().substring(0, 10)
        return tasksDao.getAllTasks(dateX)
    }

    override suspend fun addTask(name: String, detail: String, date: LocalDateTime, scheduleTime: String, remind: Boolean) {
        val dateX = date.toCurrentTimeZoneString()
        val zeroTime = date.toCurrentTimeZoneString().substring(11, 19)
        tasksDao.addTask(name = name, detail = detail, date = dateX, zeroTime = zeroTime, scheduleTime = scheduleTime, remind = remind, completed = false)
    }

    override suspend fun removeTask(id: Int) {
        tasksDao.removeTask(id)
    }

    override suspend fun updateTask(id: Int, completed: Boolean) {
        tasksDao.toggleTask(id = id, completed = completed)
    }

    override suspend fun editTask(id: Int, name: String, detail: String, date: LocalDateTime, scheduleTime: String, remind: Boolean) {
        val dateX = date.toCurrentTimeZoneString()
        val zeroTime = date.toCurrentTimeZoneString().substring(11, 19)
        tasksDao.editTask(id = id, name = name, detail = detail, date = dateX, zeroTime = zeroTime, scheduleTime = scheduleTime, remind = remind)
    }

    override fun getCheckedTasksCount(date: LocalDateTime?): Flow<Int> {
        val dateX = date.toCurrentTimeZoneString().substring(0, 10)
        return tasksDao.getCheckedTasksCount(dateX)
    }

    override fun getAllTasksCount(date: LocalDateTime?): Flow<Int> {
        val dateX = date.toCurrentTimeZoneString().substring(0, 10)
        return tasksDao.getAllTasksCount(dateX)
    }
}