package com.example.todolist.ui.screen.navbar.add


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.ResultWrapper
import com.example.todolist.data.local.entity.Task
import com.example.todolist.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddTaskViewModel @Inject constructor(
    private val repository: TaskRepository
) : ViewModel() {

    private val _insertState = MutableStateFlow<ResultWrapper<Long>?>(null)
    val insertState: StateFlow<ResultWrapper<Long>?> = _insertState

    fun resetInsertState(){
        _insertState.value = null
    }
    fun addTask(task: Task) {
        viewModelScope.launch {
            repository.insertTask(task).collect {
                _insertState.value = it
            }
        }
    }
}
