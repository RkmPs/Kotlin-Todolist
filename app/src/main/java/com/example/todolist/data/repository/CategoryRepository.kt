package com.example.todolist.data.repository

import android.util.Log
import com.example.todolist.data.ResultWrapper
import com.example.todolist.data.local.dao.CategoryDao
import com.example.todolist.data.local.entity.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class CategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao
) {

    fun getAllCategories(): Flow<List<Category>> =
        categoryDao.getAllCategories()

    suspend fun getCategoryById(id: Int): Flow<ResultWrapper<Category?>> = flow {
        emit(ResultWrapper.Loading)
        try {
            val category = categoryDao.getCategoryById(id)
            emit(ResultWrapper.Success(category))
        } catch (e: Exception) {
            Log.e("CategoryRepository", "getCategoryById: ${e.message}")
            emit(ResultWrapper.Error(e.message.toString()))
        }
    }

    suspend fun insertCategory(category: Category): Flow<ResultWrapper<Long>> = flow {
        emit(ResultWrapper.Loading)
        try {
            val id = categoryDao.insertCategory(category)
            emit(ResultWrapper.Success(id))
        } catch (e: Exception) {
            Log.e("CategoryRepository", "insertCategory: ${e.message}")
            emit(ResultWrapper.Error(e.message.toString()))
        }
    }

    suspend fun updateCategory(category: Category): Flow<ResultWrapper<Unit>> = flow {
        emit(ResultWrapper.Loading)
        try {
            categoryDao.updateCategory(category)
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            Log.e("CategoryRepository", "updateCategory: ${e.message}")
            emit(ResultWrapper.Error(e.message.toString()))
        }
    }

    suspend fun deleteCategory(id: Int): Flow<ResultWrapper<Unit>> = flow {
        emit(ResultWrapper.Loading)
        try {
            categoryDao.deleteCategory(id)
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            Log.e("CategoryRepository", "deleteCategory: ${e.message}")
            emit(ResultWrapper.Error(e.message.toString()))
        }
    }
}
