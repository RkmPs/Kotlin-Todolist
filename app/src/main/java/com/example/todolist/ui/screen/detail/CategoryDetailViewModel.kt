package com.example.todolist.ui.screen.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.ResultWrapper
import com.example.todolist.data.local.entity.Category
import com.example.todolist.data.local.entity.Task
import com.example.todolist.data.repository.CategoryRepository
import com.example.todolist.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryDetailViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository,
    private val taskRepository: TaskRepository
) : ViewModel() {

    // detail category
    private val _categoryState = MutableStateFlow<ResultWrapper<Category?>?>(null)
    val categoryState: StateFlow<ResultWrapper<Category?>?> = _categoryState

    // tasks pada kategori
    private val _tasksState = MutableStateFlow<ResultWrapper<List<Task>>?>(null)
    val tasksState: StateFlow<ResultWrapper<List<Task>>?> = _tasksState

    private val _pendingTasksState = MutableStateFlow<ResultWrapper<List<Task>>?>(null)
    val pendingTasksState: StateFlow<ResultWrapper<List<Task>>?> = _pendingTasksState

    private val _completedTasksState = MutableStateFlow<ResultWrapper<List<Task>>?>(null)
    val completedTasksState: StateFlow<ResultWrapper<List<Task>>?> = _completedTasksState

    private val _overdueTasks = MutableStateFlow<List<Task>>(emptyList())
    val overdueTasks: StateFlow<List<Task>> = _overdueTasks.asStateFlow()

    // delete semua task dalam kategori
    private val _deleteState = MutableStateFlow<ResultWrapper<Unit>?>(null)
    val deleteState: StateFlow<ResultWrapper<Unit>?> = _deleteState


    fun loadCategory(categoryId: Int) {
        viewModelScope.launch {
            categoryRepository.getCategoryById(categoryId).collectLatest { result ->
                _categoryState.value = result
            }
        }
    }

    fun loadTasks(categoryId: Int) {
        viewModelScope.launch {
            taskRepository.getTasksByCategory(categoryId).collectLatest { tasks ->
                _tasksState.value = ResultWrapper.Success(tasks)
            }
        }
    }

    fun loadPendingTasks(categoryId: Int) {
        viewModelScope.launch {
            taskRepository.getPendingTasksByCategory(categoryId).collectLatest { tasks ->
                _pendingTasksState.value = ResultWrapper.Success(tasks)
            }
        }
    }

    fun loadCompletedTasks(categoryId: Int) {
        viewModelScope.launch {
            taskRepository.getCompletedTasksByCategory(categoryId).collectLatest { tasks ->
                _completedTasksState.value = ResultWrapper.Success(tasks)
            }
        }
    }

    fun loadOverdueTasks(categoryId: Int) {
        viewModelScope.launch {
            val currentTime = System.currentTimeMillis()
            taskRepository.getOverdueCategoryTasks(currentTime, categoryId).collect { tasks ->
                _overdueTasks.value = tasks
            }
        }
    }

    fun deleteTasksByCategory(categoryId: Int) {
        viewModelScope.launch {
            taskRepository.deleteTasksByCategory(categoryId).collectLatest { result ->
                _deleteState.value = result
            }
        }
    }

    fun clearDeleteState() {
        _deleteState.value = null
    }
}
