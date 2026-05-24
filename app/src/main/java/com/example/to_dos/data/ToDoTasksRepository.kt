package com.example.to_dos.data

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.to_dos.extras.ReminderWorker
import com.example.to_dos.extras.toCurrentTimeZoneString
import kotlinx.coroutines.flow.Flow
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.TimeUnit

class ToDoTasksRepository(private val tasksDao: TasksDao, context: Context) : TasksRepository {

    private val workManager = WorkManager.getInstance(context)

    override fun getAllTasks(date: LocalDateTime?): Flow<List<Task>> {
        val dateX = date.toCurrentTimeZoneString().substring(0, 10)
        return tasksDao.getAllTasks(dateX)
    }

    override suspend fun addTask(name: String, detail: String, date: LocalDateTime, scheduleTime: String, remind: Boolean) {
        val dateX = date.toCurrentTimeZoneString()
        val zeroTime = date.toCurrentTimeZoneString().substring(11, 19)
        val id = tasksDao.addTask(name = name, detail = detail, date = dateX, zeroTime = zeroTime, scheduleTime = scheduleTime, remind = remind, completed = false)
        
        if (remind) {
            val task = Task(id.toInt(), name, detail, dateX, zeroTime, scheduleTime, remind, false)
            scheduleReminder(task)
        }
    }

    override suspend fun removeTask(id: Int) {
        tasksDao.removeTask(id)
        cancelReminder(id)
    }

    override suspend fun updateTask(id: Int, completed: Boolean) {
        tasksDao.toggleTask(id = id, completed = completed)
        if (completed) {
            cancelReminder(id)
        } else {
            val task = tasksDao.getTask(id)
            if (task != null && task.remind) {
                scheduleReminder(task)
            }
        }
    }

    override suspend fun editTask(id: Int, name: String, detail: String, date: LocalDateTime, scheduleTime: String, remind: Boolean) {
        val dateX = date.toCurrentTimeZoneString()
        val zeroTime = date.toCurrentTimeZoneString().substring(11, 19)
        tasksDao.editTask(id = id, name = name, detail = detail, date = dateX, zeroTime = zeroTime, scheduleTime = scheduleTime, remind = remind)
        
        if (remind) {
            val task = Task(id, name, detail, dateX, zeroTime, scheduleTime, remind, false)
            scheduleReminder(task)
        } else {
            cancelReminder(id)
        }
    }

    override fun getCheckedTasksCount(date: LocalDateTime?): Flow<Int> {
        val dateX = date.toCurrentTimeZoneString().substring(0, 10)
        return tasksDao.getCheckedTasksCount(dateX)
    }

    override fun getAllTasksCount(date: LocalDateTime?): Flow<Int> {
        val dateX = date.toCurrentTimeZoneString().substring(0, 10)
        return tasksDao.getAllTasksCount(dateX)
    }

    private fun scheduleReminder(task: Task) {
        val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.US)
        val taskDate = try {
            LocalDateTime.parse(task.date, dateTimeFormatter)
        } catch (e: Exception) {
            return
        }

        val timeParts = task.scheduleTime.split(":")
        if (timeParts.size < 2) return
        
        val hour = timeParts[0].toIntOrNull() ?: return
        val min = timeParts[1].toIntOrNull() ?: return
        
        val reminderDateTime = taskDate.withHour(hour).withMinute(min).withSecond(0)
        val now = LocalDateTime.now()
        val delay = Duration.between(now, reminderDateTime).toMillis()

        if (delay > 0) {
            val data = Data.Builder()
                .putInt("TASK_ID", task.id)
                .build()

            val workRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .addTag("task_${task.id}")
                .build()

            workManager.enqueueUniqueWork(
                "task_${task.id}",
                ExistingWorkPolicy.REPLACE,
                workRequest
            )
        }
    }

    private fun cancelReminder(taskId: Int) {
        workManager.cancelUniqueWork("task_$taskId")
    }
}
