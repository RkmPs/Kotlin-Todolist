package com.example.todolist.ui.screen.navbar.dashboard

import androidx.compose.runtime.Composable
import com.example.todolist.ui.navigation.Screen
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.todolist.ui.component.TaskItem

@Composable
fun DashboardScreen(
    navigateTo: (Screen) -> Unit,
    ) {
    TaskListScreen(onTaskClick = { navigateTo(Screen.DetailTask(it)) })
}





@Composable
fun TaskListScreen(
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel(),
    onTaskClick: (Int) -> Unit = {}
) {
    val allTasks by viewModel.allTasks.collectAsState()
    val overdueTasks by viewModel.overdueTasks.collectAsState()

    LazyColumn(modifier = modifier.padding(horizontal = 16.dp)) {
        if (overdueTasks.isNotEmpty()) {
            item {
                Column {
                    Text(
                        text = "Overdue Tasks",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }

            items(overdueTasks, key = { "overdue_${it.id}" }) { task ->
                TaskItem(
                    task = task,
                    onClick = { onTaskClick(task.id) }
                )
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }

        item {
            Text(
                text = "All Tasks",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        items(allTasks, key = { "all_${it.id}" }) { task ->
            TaskItem(
                task = task,
                onClick = { onTaskClick(task.id) }
            )
        }
    }

}
