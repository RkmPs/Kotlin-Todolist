package com.example.todolist.ui.screen.navbar.category


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.ResultWrapper
import com.example.todolist.data.local.entity.Category
import com.example.todolist.data.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    val categories = categoryRepository.getAllCategories()

    // For single category info (detail/edit)
    private val _categoryState = MutableStateFlow<ResultWrapper<Category?>>(ResultWrapper.Loading)
    val categoryState: StateFlow<ResultWrapper<Category?>> = _categoryState.asStateFlow()

    // Insert/update/delete State
    private val _operationState = MutableStateFlow<ResultWrapper<Unit>>(ResultWrapper.Loading)
    val operationState: StateFlow<ResultWrapper<Unit>> = _operationState.asStateFlow()

    fun getCategoryById(id: Int) {
        viewModelScope.launch {
            categoryRepository.getCategoryById(id).collect {
                _categoryState.value = it
            }
        }
    }

    fun insertCategory(category: Category) {
        viewModelScope.launch {
            _operationState.value = ResultWrapper.Loading
            categoryRepository.insertCategory(category).collect { result ->
                // convert Long result to Unit for consistency
                when (result) {
                    is ResultWrapper.Success -> _operationState.value = ResultWrapper.Success(Unit)
                    is ResultWrapper.Error -> _operationState.value = ResultWrapper.Error(result.error)
                    is ResultWrapper.Loading -> _operationState.value = ResultWrapper.Loading
                }
            }
        }
    }

    fun updateCategory(category: Category) {
        viewModelScope.launch {
            categoryRepository.updateCategory(category).collect {
                _operationState.value = it
            }
        }
    }

    fun deleteCategory(id: Int) {
        viewModelScope.launch {
            categoryRepository.deleteCategory(id).collect {
                _operationState.value = it
            }
        }
    }

    fun resetOperationState() {
        _operationState.value = ResultWrapper.Success(Unit)
    }
}
