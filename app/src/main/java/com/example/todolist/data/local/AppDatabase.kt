package com.example.todolist.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.todolist.data.local.dao.CategoryDao
import com.example.todolist.data.local.dao.TaskDao
import com.example.todolist.data.local.entity.Category
import com.example.todolist.data.local.entity.ColorConverter
import com.example.todolist.data.local.entity.PriorityConverter
import com.example.todolist.data.local.entity.Task

@Database(entities = [Task::class, Category::class], version = 2, exportSchema = false)
@TypeConverters(PriorityConverter::class, ColorConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun categoryDao(): CategoryDao
}