    package com.example.todolist.ui.screen.navbar.add

    import android.app.DatePickerDialog
    import android.app.TimePickerDialog
    import android.widget.Toast
    import androidx.compose.foundation.BorderStroke
    import androidx.compose.foundation.layout.*
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.automirrored.filled.ArrowBack
    import androidx.compose.material.icons.filled.ArrowBack
    import androidx.compose.material3.*
    import androidx.compose.runtime.*
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.text.input.TextFieldValue
    import androidx.compose.ui.unit.dp
    import androidx.hilt.navigation.compose.hiltViewModel
    import com.example.todolist.data.ResultWrapper
    import com.example.todolist.data.local.entity.Category
    import com.example.todolist.data.local.entity.Priority
    import com.example.todolist.data.local.entity.Task
    import com.example.todolist.ui.navigation.Screen
    import com.example.todolist.ui.screen.navbar.category.CategoryViewModel
    import java.text.SimpleDateFormat
    import java.util.*

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun AddTaskScreen(
        modifier: Modifier = Modifier,
        viewModel: AddTaskViewModel = hiltViewModel(),
        navigateBack: () -> Unit,
        navigateTo: (Screen) -> Unit,
        categoryId: Int? = null
    ) {
        val insertState by viewModel.insertState.collectAsState()

        var title by remember { mutableStateOf(TextFieldValue("")) }
        var description by remember { mutableStateOf(TextFieldValue("")) }
        var selectedPriority by remember { mutableStateOf(Priority.MEDIUM) }
        var dueDate by remember { mutableStateOf<Long?>(null) }

        val context = LocalContext.current
        val calendar = Calendar.getInstance()

        var categoryError by remember { mutableStateOf(true) }

        val datePickerDialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)

                TimePickerDialog(
                    context,
                    { _, hourOfDay, minute ->
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                        calendar.set(Calendar.MINUTE, minute)
                        calendar.set(Calendar.SECOND, 0)

                        val selected = calendar.timeInMillis
                        val now = System.currentTimeMillis()

                        if (selected < now) {
                            dueDate = null
                            Toast.makeText(context, "You cannot select a past time.", Toast.LENGTH_SHORT).show()
                        } else {
                            dueDate = selected
                        }
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    false
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        val categoryViewModel: CategoryViewModel = hiltViewModel()
        val categories by categoryViewModel.categories.collectAsState(initial = emptyList())
        var selectedCategory by remember { mutableStateOf<Category?>(null) }
        var categoryMenuExpanded by remember { mutableStateOf(false) }

        LaunchedEffect(categoryId, categories) {
            if (categoryId != null && categories.isNotEmpty()) {
                val found = categories.find { it.id == categoryId }
                if (found != null) {
                    selectedCategory = found
                    categoryError = false
                }
            }
        }

        // -----------------------------
        //           SCAFFOLD
        // -----------------------------
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Add New Task") },
                    navigationIcon = {
                        IconButton(onClick = { navigateBack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { innerPadding ->

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // Title
                var titleError by remember { mutableStateOf(true) }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = it.text.isBlank()
                    },
                    label = { Text("Title") },
                    isError = titleError,
                    modifier = Modifier.fillMaxWidth()
                )

                if (titleError) {
                    Text(
                        text = "Title can't be empty",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Category Dropdown
                Box {
                    OutlinedButton(
                        onClick = { categoryMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        border = if (categoryError)
                            BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                        else
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = selectedCategory?.let { "Category: ${it.name}" } ?: "Select Category",
                            color = if (categoryError) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary
                        )
                    }

                    DropdownMenu(
                        expanded = categoryMenuExpanded,
                        onDismissRequest = { categoryMenuExpanded = false }
                    ) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    categoryError = false
                                    selectedCategory = category
                                    categoryMenuExpanded = false
                                }
                            )
                        }

                        Divider()

                        DropdownMenuItem(
                            text = { Text("➕ Add Category") },
                            onClick = {
                                categoryMenuExpanded = false
                                navigateTo(Screen.AddCategory())
                            }
                        )
                    }
                }

                if (categoryError) {
                    Text(
                        text = "Category can't be empty",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                // Priority dropdown
                var expanded by remember { mutableStateOf(false) }
                Box {
                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Priority: ${selectedPriority.name}")
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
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

                // Date & Time Picker
                OutlinedButton(
                    onClick = { datePickerDialog.show() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (dueDate != null)
                            "Due: ${
                                SimpleDateFormat("dd MMM yyyy, hh:mma", Locale.getDefault())
                                    .format(Date(dueDate!!))
                            }"
                        else
                            "Pick Due Date & Time"
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Save Button
                Button(
                    onClick = {
                        if (title.text.isNotBlank() && selectedCategory != null) {
                            val task = Task(
                                title = title.text,
                                description = description.text,
                                priority = selectedPriority,
                                dueDate = dueDate,
                                categoryId = selectedCategory!!.id
                            )
                            viewModel.addTask(task)
                        }
                    },
                    enabled = title.text.isNotBlank() && selectedCategory != null,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Save Task")
                }

                // State handling
                when (val state = insertState) {
                    is ResultWrapper.Loading ->
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))

                    is ResultWrapper.Success -> {
                        LaunchedEffect(state.data) {
                            navigateBack()
                            navigateTo(Screen.DetailTask(state.data.toInt()))
                            viewModel.resetInsertState()
                        }
                    }

                    is ResultWrapper.Error -> {
                        Text("Failed to save task", color = MaterialTheme.colorScheme.error)
                    }

                    else -> {}
                }
            }
        }
    }
