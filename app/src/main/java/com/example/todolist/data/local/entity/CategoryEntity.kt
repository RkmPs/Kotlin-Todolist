package com.example.todolist.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val color: CategoryColor = CategoryColor.DeepBlue, // default
    val createdAt: Long = System.currentTimeMillis()
)

class ColorConverter{
    @TypeConverter
    fun fromCategoryColor(color: CategoryColor): String = color.name

    @TypeConverter
    fun toCategoryColor(value: String): CategoryColor = CategoryColor.valueOf(value)
}
enum class CategoryColor(val hex: Long) {
    DeepBlue(0xFF2E628C),
    OliveGreen(0xFF6B8E23),
    Emerald(0xFF4CAF50),
    Amber(0xFFFFC107),
    RoyalPurple(0xFF7E57C2),
    TealCyan(0xFF26A69A),
    SlateGray(0xFF455A64),
    MochaBrown(0xFF8D6E63)
}

