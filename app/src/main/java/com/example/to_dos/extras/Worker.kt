package com.example.to_dos.extras

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.to_dos.data.TasksDatabase

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val taskId = inputData.getInt("TASK_ID", -1)
        if (taskId == -1) return Result.failure()

        val dao = TasksDatabase.getDatabase(applicationContext).tasksDao()
        val task = dao.getTask(taskId)

        if (task != null && task.remind && !task.completed) {
            makeReminderNotification(task, applicationContext)
        }
        
        return Result.success()
    }
}
