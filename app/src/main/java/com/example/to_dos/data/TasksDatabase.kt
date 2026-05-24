package com.example.to_dos.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Task::class], version = 4, exportSchema = false)
abstract class TasksDatabase : RoomDatabase() {

    abstract fun tasksDao(): TasksDao

    companion object {
        @Volatile
        private var Instance: TasksDatabase? = null

        fun getDatabase(context: Context): TasksDatabase {
            return Instance ?: synchronized(this){
                Room.databaseBuilder(context, TasksDatabase::class.java, "tasks-database")
                    .fallbackToDestructiveMigration(dropAllTables = false)
                    .build()
                    .also { Instance = it }
            }
        }
    }

}