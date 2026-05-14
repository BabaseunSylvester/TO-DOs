package com.example.to_dos

import android.app.Application
import com.example.to_dos.data.AppContainer
import com.example.to_dos.data.ToDoAppContainer

class ToDoApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()

        container = ToDoAppContainer(this)
    }
}