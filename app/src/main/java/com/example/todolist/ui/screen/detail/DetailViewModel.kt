package com.example.todolist.ui.screen.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.ResultWrapper
import com.example.todolist.data.local.entity.Task
import com.example.todolist.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailTaskViewModel @Inject constructor(
    private val repository: TaskRepository
) : ViewModel() {

    private val _taskState = MutableStateFlow<ResultWrapper<Task?>?>(null)
    val taskState: StateFlow<ResultWrapper<Task?>?> = _taskState

    private val _updateState = MutableStateFlow<ResultWrapper<Unit>?>(null)
    val updateState: StateFlow<ResultWrapper<Unit>?> = _updateState

    private val _deleteState = MutableStateFlow<ResultWrapper<Unit>?>(null)
    val deleteState: StateFlow<ResultWrapper<Unit>?> = _deleteState

    private val _isEditing = MutableStateFlow(false)
    val isEditing: StateFlow<Boolean> = _isEditing

    fun loadTask(taskId: Int) {
        viewModelScope.launch {
            repository.getTaskById(taskId).collectLatest { result ->
                _taskState.value = result
            }
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task).collect { result ->
                _updateState.value = result
                if (result is ResultWrapper.Success) {
                    // reload setelah berhasil update
                    loadTask(task.id)
                }
            }
        }
    }


    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task).collectLatest { result ->
                _deleteState.value = result
            }
        }
    }

    fun toggleEditMode() {
        _isEditing.value = !_isEditing.value
    }

    fun setEditMode(enabled: Boolean) {
        _isEditing.value = enabled
    }

    fun clearUpdateState() {
        _updateState.value = null
    }

    fun clearDeleteState() {
        _deleteState.value = null
    }
}

