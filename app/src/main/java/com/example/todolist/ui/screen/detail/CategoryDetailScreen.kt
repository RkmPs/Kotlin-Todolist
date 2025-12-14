package com.example.todolist.ui.screen.detail

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.todolist.data.ResultWrapper
import com.example.todolist.data.local.entity.Category
import com.example.todolist.data.local.entity.Task
import com.example.todolist.ui.component.TaskItem
import com.example.todolist.ui.navigation.BottomBarScreen
import com.example.todolist.ui.navigation.Screen
import com.example.todolist.ui.screen.navbar.category.CategoryViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailScreen(
    categoryId: Int,
    navigateBack: () -> Unit,
    navigateTo: (Screen) -> Unit,
    viewModel: CategoryDetailViewModel = hiltViewModel(),
) {
    val categoryState by viewModel.categoryState.collectAsState()
    val tasksState by viewModel.tasksState.collectAsState()
    val overdueTasks by viewModel.overdueTasks.collectAsState()
    val todoTasks by viewModel.pendingTasksState.collectAsState()
    val completedTasks by viewModel.completedTasksState.collectAsState()

    LaunchedEffect(categoryId) {
        viewModel.loadCategory(categoryId)
        viewModel.loadTasks(categoryId)
        viewModel.loadOverdueTasks(categoryId)
        viewModel.loadPendingTasks(categoryId)
        viewModel.loadCompletedTasks(categoryId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Category Detail") },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { navigateTo(Screen.AddCategory(categoryId)) }) {
                        Icon(Icons.Default.Edit, "Edit Category")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navigateTo(Screen.AddTask(categoryId)) }) {
                Icon(Icons.Default.Add, "Add Task")
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {


            // ---------------- CATEGORY CARD ----------------
            when (categoryState) {
                null, is ResultWrapper.Loading -> {
                    LoadingCategoryCard()
                }

                is ResultWrapper.Error -> {
                    ErrorCategoryMessage()
                }

                is ResultWrapper.Success -> {
                    val category = (categoryState as ResultWrapper.Success<Category?>).data
                    if (category != null) {
                        CategoryCard(category)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))


            // ---------------- TASK LIST ----------------
            when (tasksState) {
                null, is ResultWrapper.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), Alignment.Center) {
                        Text("Loading tasks...")
                    }
                }

                is ResultWrapper.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), Alignment.Center) {
                        Text(
                            "Failed to load tasks",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                is ResultWrapper.Success -> {

                    Log.d("TASK_DEBUG", "Overdue: ${overdueTasks.size}")
                    Log.d(
                        "TASK_DEBUG",
                        "TodoTasks wrapper: $todoTasks | list: ${(todoTasks as? ResultWrapper.Success)?.data?.size}"
                    )
                    Log.d(
                        "TASK_DEBUG",
                        "CompletedTasks wrapper: $completedTasks | list: ${(completedTasks as? ResultWrapper.Success)?.data?.size}"
                    )

                    val todoList = (todoTasks as? ResultWrapper.Success)?.data.orEmpty()
                    val completedList = (completedTasks as? ResultWrapper.Success)?.data.orEmpty()

                    Log.d("TASK_DEBUG", "todoList final: ${todoList.size}")
                    Log.d("TASK_DEBUG", "completedList final: ${completedList.size}")

                    if (overdueTasks.isEmpty() &&
                        todoList.isEmpty() &&
                        completedList.isEmpty()
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), Alignment.Center) {
                            Text("No tasks in this category")
                        }
                    } else {
                        TaskSectionList(
                            overdueTasks = overdueTasks,
                            todoTasks = todoList,
                            completedTasks = completedList,
                            navigateTo = navigateTo
                        )
                    }
                }


            }
        }
    }
}


@Composable
fun LoadingCategoryCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text("Loading category...")
        }
    }
}

@Composable
fun ErrorCategoryMessage() {
    Text(
        text = "Failed to load category",
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.padding(vertical = 12.dp)
    )
}

@Composable
fun CategoryCard(category: Category) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(category.color.hex)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = category.name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
fun TaskSectionList(
    overdueTasks: List<Task>,
    todoTasks: List<Task>,
    completedTasks: List<Task>,
    navigateTo: (Screen) -> Unit
) {
    LazyColumn(
        modifier = Modifier.padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        if (overdueTasks.isNotEmpty()) {
            item {
                Text(
                    text = "Overdue Tasks",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Spacer(Modifier.height(4.dp))
            }

            items(overdueTasks, key = { "overdue_${it.id}" }) { task ->
                TaskItem(
                    task = task,
                    onClick = { navigateTo(Screen.DetailTask(task.id)) }
                )
            }
        }

        if (todoTasks.isNotEmpty()) {
            item {
                Text(
                    text = "Task To Do",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Spacer(Modifier.height(4.dp))
            }

            items(todoTasks, key = { "todo_${it.id}" }) { task ->
                TaskItem(
                    task = task,
                    onClick = { navigateTo(Screen.DetailTask(task.id)) }
                )
            }
        }

        if (completedTasks.isNotEmpty()) {
            item {
                Text(
                    text = "Completed Task",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Spacer(Modifier.height(4.dp))
            }

            items(completedTasks, key = { "done_${it.id}" }) { task ->
                TaskItem(
                    task = task,
                    onClick = { navigateTo(Screen.DetailTask(task.id)) }
                )
            }
        }
    }
}


@Composable
fun LazyListScope.sectionTitle(text: String, color: Color = MaterialTheme.colorScheme.onBackground) {
    item {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            modifier = Modifier.padding(top = 8.dp)
        )
        Spacer(Modifier.height(4.dp))
    }
}


