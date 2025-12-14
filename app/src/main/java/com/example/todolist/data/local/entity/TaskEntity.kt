package com.example.todolist.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter


@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String? = "Title",
    val categoryId: Int, // FK ke kategori

    val description: String? = null,

    val priority: Priority = Priority.MEDIUM,

    val isDone: Boolean = false,

    val createdAt: Long = System.currentTimeMillis(),

    val dueDate: Long? = null,

    val doneDate: Long? = null
)

class PriorityConverter {
    @TypeConverter
    fun fromPriority(priority: Priority): Int = priority.value

    @TypeConverter
    fun toPriority(value: Int): Priority = Priority.fromValue(value)
}

enum class Priority(val value: Int) {
    HIGH(1),
    MEDIUM(2),
    LOW(3);

    companion object {
        fun fromValue(value: Int): Priority {
            return entries.find { it.value == value } ?: MEDIUM
        }
    }
}
