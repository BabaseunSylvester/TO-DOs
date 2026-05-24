package com.example.to_dos.data

import android.content.Context

class ToDoAppContainer(private val context: Context) : AppContainer {
    override val repository: TasksRepository by lazy {
        ToDoTasksRepository(TasksDatabase.getDatabase(context).tasksDao(), context)
    }
}