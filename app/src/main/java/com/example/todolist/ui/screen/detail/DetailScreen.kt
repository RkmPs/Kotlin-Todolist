package com.example.todolist.ui.screen.detail

import android.widget.Toast
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.todolist.data.ResultWrapper
import com.example.todolist.data.local.entity.Priority
import com.example.todolist.data.local.entity.Task
import com.example.todolist.ui.component.PriorityItem
import com.example.todolist.ui.component.TwoLineText
import com.example.todolist.ui.navigation.Screen
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailTaskScreen(
    id: Int,
    navigateBack: () -> Unit,
    viewModel: DetailTaskViewModel = hiltViewModel(),
) {
    val taskState by viewModel.taskState.collectAsState()
    var isEditing by remember { mutableStateOf(false) }

    // Load task pertama kali
    LaunchedEffect(id) {
        viewModel.loadTask(id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditing) {
                            "Edit Task"
                        } else
                            "Task Detail"
                    )
                },
                actions = {
                    if (taskState is ResultWrapper.Success) {
                        val task = (taskState as ResultWrapper.Success).data
                        if (task != null) {

                            // Tombol edit
                            if (!isEditing) {
                                IconButton(onClick = { isEditing = true }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Task")
                                }
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick =
                            {
                                if (isEditing) {
                                    isEditing = false
                                } else {
                                    navigateBack()
                                }
                            }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        when (val state = taskState) {
            is ResultWrapper.Loading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            is ResultWrapper.Success -> {
                val task = state.data
                if (task != null) {
                    TaskDetailContent(
                        task = task,
                        isEditing = isEditing,
                        onSave = { updatedTask ->
                            viewModel.updateTask(updatedTask)
                            isEditing = false
                        },
                        navigateBack = navigateBack,
                        modifier = Modifier.padding(padding)
                    )
                }
            }

            is ResultWrapper.Error -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Error loading task", color = MaterialTheme.colorScheme.error)
            }

            else -> {}
        }
    }
}


@Composable
fun TaskDetailContent(
    task: Task,
    isEditing: Boolean,
    navigateBack: () -> Unit,
    viewModel: DetailTaskViewModel = hiltViewModel(),
    onSave: (Task) -> Unit,
    modifier: Modifier = Modifier,
) {
    var title by remember { mutableStateOf(TextFieldValue(task.title ?: "Title")) }
    var description by remember { mutableStateOf(TextFieldValue(task.description ?: "")) }
    var selectedPriority by remember { mutableStateOf(task.priority) }
    var dueDate by remember { mutableStateOf(task.dueDate) }

    var showDeleteDialog by remember { mutableStateOf(false) }


    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = dueDate ?: System.currentTimeMillis()

    val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())

    val datePickerDialog = android.app.DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            calendar.set(year, month, dayOfMonth)

            // Setelah pilih tanggal → buka time picker
            android.app.TimePickerDialog(
                context,
                { _, hourOfDay, minute ->
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                    calendar.set(Calendar.MINUTE, minute)
                    calendar.set(Calendar.SECOND, 0)

                    val selected = calendar.timeInMillis
                    val now = System.currentTimeMillis()

                    if (selected < now) {
                        Toast.makeText(
                            context,
                            "You cannot select a past time.",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@TimePickerDialog
                    }

                    dueDate = selected
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            ).show()
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (isEditing) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth()
            )

            // Priority dropdown
            var expanded by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Priority: ${selectedPriority.name}")
                }

                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    Priority.entries.forEach { priority ->
                        DropdownMenuItem(
                            text = { Text(priority.name) },
                            onClick = {
                                selectedPriority = priority
                                expanded = false
                            }
                        )
                    }
                }
            }

            // Date + Time picker
            OutlinedButton(
                onClick = { datePickerDialog.show() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (dueDate != null)
                        "Due: ${dateFormat.format(Date(dueDate!!))}"
                    else
                        "Pick Due Date & Time"
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // DELETE BUTTON
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text("Delete")
                }

                // SAVE BUTTON
                Button(
                    onClick = {
                        onSave(
                            task.copy(
                                title = title.text,
                                description = description.text,
                                priority = selectedPriority,
                                dueDate = dueDate
                            )
                        )
                        Toast.makeText(
                            context,
                            "Task successfully updated",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                ) {
                    Text("Save")
                }
            }

        } else {
            Text(
                task.title ?: "Title",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            TwoLineText("Description", task.description ?: "-")
            PriorityItem("Priority", task.priority)
            TwoLineText(
                "Due Date",
                if (dueDate != null) dateFormat.format(Date(dueDate!!)) else "No Due Date"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                AssistChip(
                    onClick = { onSave(task.copy(isDone = !task.isDone)) },
                    label = {
                        Text(if (task.isDone) "✓ Done" else "Mark as Done")
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (task.isDone)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surface,
                    )
                )
            }

        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Task") },
            text = { Text("Are you sure you want to delete this task?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteTask(task)
                        showDeleteDialog = false
                        Toast.makeText(
                            context,
                            "Task successfully deleted",
                            Toast.LENGTH_LONG
                        ).show()
                        navigateBack()
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

}



