package com.example.todolist.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed class Screen: NavKey {
    @Serializable
    data object Main : Screen()

    @Serializable
    data object Splash : Screen()

    @Serializable
    data class AddTask(val categoryId: Int) : Screen()

    @Serializable
    data class DetailTask(val id: Int) : Screen()

    @Serializable
    data class EditTask(val id: Int) : Screen()

    @Serializable
    data class AddCategory(val categoryId: Int ?= null) : Screen()

    @Serializable
    data class CategoryDetail(val id: Int) : Screen()
}