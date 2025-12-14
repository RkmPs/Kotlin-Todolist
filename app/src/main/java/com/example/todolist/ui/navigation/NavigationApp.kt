package com.example.todolist.ui.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSavedStateNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.todolist.ui.screen.SplashScreen
import androidx.navigation3.runtime.entry
import com.example.todolist.ui.screen.detail.CategoryDetailScreen
import com.example.todolist.ui.screen.detail.DetailTaskScreen
import com.example.todolist.ui.screen.navbar.add.AddCategoryScreen
import com.example.todolist.ui.screen.navbar.add.AddTaskScreen

@Composable
fun NavigationApp() {
    val backStack = rememberNavBackStack(Screen.Main)

    Log.e("BackStack", "NavigationApp: $backStack", )
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull()
        },
        entryDecorators = listOf(
            rememberSavedStateNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<Screen.Splash> {
                SplashScreen(onNavigate = {
                    backStack.add(it)
                })
            }

            entry<Screen.Main> {
                MainScreen(
                    onNavigate = {screens ->
                        backStack.add(screens)
                    },
                )
            }

            entry<Screen.AddTask>{
                AddTaskScreen(
                    categoryId = it.categoryId,
                    navigateTo = { nextScreen -> backStack.add(nextScreen) },
                    navigateBack = { backStack.removeLastOrNull() },
                )
            }
            entry<Screen.DetailTask>{
                DetailTaskScreen(
                    id = it.id,
                    navigateBack = { backStack.removeLastOrNull() },
                )
            }
            entry<Screen.AddCategory> {
                AddCategoryScreen(
                    navigateBack = { backStack.removeLastOrNull() },
                    categoryId = it.categoryId,
                    removeBackstack = {
                        while (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    }
                )
            }
            entry<Screen.CategoryDetail> {
                CategoryDetailScreen(
                    categoryId = it.id,
                    navigateBack = { backStack.removeLastOrNull() },
                    navigateTo = { nextScreen -> backStack.add(nextScreen) }
                )
            }

        }
    )
}