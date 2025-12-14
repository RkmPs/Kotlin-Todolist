package com.example.todolist.ui.screen.navbar.add

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.todolist.data.ResultWrapper
import com.example.todolist.data.local.entity.Category
import com.example.todolist.data.local.entity.CategoryColor
import com.example.todolist.ui.screen.navbar.category.CategoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCategoryScreen(
    categoryId: Int? = null,
    navigateBack: () -> Unit,
    removeBackstack: () -> Unit,
    viewModel: CategoryViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val operationState by viewModel.operationState.collectAsState()
    val categoryState by viewModel.categoryState.collectAsState()

    var categoryName by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf<CategoryColor?>(null) }
    var isClicked by remember { mutableStateOf(false) }

    var showDeleteDialog by remember { mutableStateOf(false) }


    // --------- EDIT MODE: Load data dulu ----------
    LaunchedEffect(categoryId) {
        if (categoryId != null) {
            viewModel.getCategoryById(categoryId)
        }
    }

    // Prefill data ketika berhasil load category
    LaunchedEffect(categoryState) {
        if (categoryId != null && categoryState is ResultWrapper.Success) {
            val data = (categoryState as ResultWrapper.Success<Category?>).data
            if (data != null) {
                categoryName = data.name
                selectedColor = data.color
            }
        }
    }

    val isEditMode = categoryId != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Category" else "Add Category") },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->

        // ===== LOADING STATE SAAT EDIT MODE =====
        if (isEditMode && categoryState is ResultWrapper.Loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ---------- INPUT NAMA ----------
            OutlinedTextField(
                value = categoryName,
                onValueChange = { categoryName = it },
                label = { Text("Category Name") },
                modifier = Modifier.fillMaxWidth()
            )

            // ---------- COLOR PICKER ----------
            var expanded by remember { mutableStateOf(false) }

            Box {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(
                        width = 1.dp,
                        color = selectedColor?.let { Color(it.hex) }
                            ?: MaterialTheme.colorScheme.primary
                    )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {

                        selectedColor?.let {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(Color(it.hex), CircleShape)
                            )
                        }

                        Spacer(Modifier.width(8.dp))
                        Text(selectedColor?.name ?: "Pick Color")
                    }
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    CategoryColor.entries.forEach { color ->
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .background(Color(color.hex), CircleShape)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(color.name)
                                }
                            },
                            onClick = {
                                selectedColor = color
                                expanded = false
                            }
                        )
                    }
                }
            }

            // ---------- SAVE / UPDATE BUTTON ----------
// ---------- SAVE / UPDATE & DELETE BUTTON ----------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Tombol Delete hanya tampil saat Edit
                if (isEditMode) {
                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Text("Delete")
                    }
                }

                // Tombol Save / Update
                Button(
                    onClick = {
                        if (categoryName.isBlank() || selectedColor == null) return@Button
                        isClicked = true

                        if (isEditMode) {
                            viewModel.updateCategory(
                                Category(
                                    id = categoryId!!,
                                    name = categoryName,
                                    color = selectedColor!!
                                )
                            )
                        } else {
                            viewModel.insertCategory(
                                Category(
                                    name = categoryName,
                                    color = selectedColor!!
                                )
                            )
                        }
                    },
                    enabled = categoryName.isNotBlank() && selectedColor != null
                ) {
                    Text(if (isEditMode) "Update" else "Save")
                }
            }


            // ---------- OPERATION STATE HANDLING ----------
            if (isClicked) {
                when (operationState) {

                    is ResultWrapper.Loading ->
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )

                    is ResultWrapper.Success -> {
                        LaunchedEffect(Unit) {
                            Toast.makeText(
                                context,
                                if (isEditMode) "Category updated" else "Category saved",
                                Toast.LENGTH_SHORT
                            ).show()
                            navigateBack()
                            viewModel.resetOperationState()
                        }
                    }

                    is ResultWrapper.Error ->
                        Text(
                            text = "Failed to save category",
                            color = MaterialTheme.colorScheme.error
                        )

                    else -> {}
                }
            }
        }
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Category") },
                text = { Text("Are you sure you want to delete this category?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteCategory(categoryId!!)
                            showDeleteDialog = false
                            Toast.makeText(
                                context,
                                "Category successfully deleted",
                                Toast.LENGTH_LONG
                            ).show()
                            removeBackstack()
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
}

