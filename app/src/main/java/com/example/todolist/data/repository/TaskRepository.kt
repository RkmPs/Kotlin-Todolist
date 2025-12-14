package com.example.todolist.data.repository

import android.util.Log
import com.example.todolist.data.ResultWrapper
import com.example.todolist.data.local.dao.TaskDao
import com.example.todolist.data.local.entity.Priority
import com.example.todolist.data.local.entity.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class TaskRepository @Inject constructor(
    private val taskDao: TaskDao
) {

    fun getAllTasks(): Flow<List<Task>> = taskDao.getAllTasks()

    suspend fun getTaskById(id: Int): Flow<ResultWrapper<Task?>> = flow {
        emit(ResultWrapper.Loading)
        try {
            val task = taskDao.getTaskById(id)
            emit(ResultWrapper.Success(task))
        } catch (e: Exception) {
            Log.e("TaskRepository", "getTaskById: ${e.message}")
            emit(ResultWrapper.Error(e.message.toString()))
        }
    }

    fun getTasksByPriority(priority: Priority): Flow<List<Task>> =
        taskDao.getTasksByPriority(priority)

    fun getPendingTasks(): Flow<List<Task>> =
        taskDao.getPendingTasks()

    fun getCompletedTasks(): Flow<List<Task>> =
        taskDao.getCompletedTasks()

    fun getOverdueTasks(currentTime: Long): Flow<List<Task>> =
        taskDao.getOverdueTasks(currentTime)

    /**
     * =========================
     * CATEGORY BASED QUERIES ⬇
     * =========================
     */
    fun getTasksByCategory(categoryId: Int): Flow<List<Task>> =
        taskDao.getTasksByCategory(categoryId)

    fun getPendingTasksByCategory(categoryId: Int): Flow<List<Task>> =
        taskDao.getPendingTasksByCategory(categoryId)

    fun getCompletedTasksByCategory(categoryId: Int): Flow<List<Task>> =
        taskDao.getCompletedTasksByCategory(categoryId)

    fun getOverdueCategoryTasks(currentTime: Long, categoryId: Int): Flow<List<Task>> =
        taskDao.getOverdueCategoryTasks(currentTime, categoryId)

    suspend fun deleteTasksByCategory(categoryId: Int): Flow<ResultWrapper<Unit>> = flow {
        emit(ResultWrapper.Loading)
        try {
            taskDao.deleteTasksByCategory(categoryId)
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            Log.e("TaskRepository", "deleteTasksByCategory: ${e.message}")
            emit(ResultWrapper.Error(e.message.toString()))
        }
    }

    /**
     * =========================
     * CRUD TASK ⬇
     * =========================
     */
    suspend fun insertTask(task: Task): Flow<ResultWrapper<Long>> = flow {
        emit(ResultWrapper.Loading)
        try {
            val id = taskDao.insertTask(task)
            emit(ResultWrapper.Success(id))
        } catch (e: Exception) {
            Log.e("TaskRepository", "insertTask: ${e.message}")
            emit(ResultWrapper.Error(e.message.toString()))
        }
    }

    suspend fun updateTask(task: Task): Flow<ResultWrapper<Unit>> = flow {
        emit(ResultWrapper.Loading)
        try {
            taskDao.updateTask(task)
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            Log.e("TaskRepository", "updateTask: ${e.message}")
            emit(ResultWrapper.Error(e.message.toString()))
        }
    }

    suspend fun deleteTask(task: Task): Flow<ResultWrapper<Unit>> = flow {
        emit(ResultWrapper.Loading)
        try {
            taskDao.deleteTask(task)
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            Log.e("TaskRepository", "deleteTask: ${e.message}")
            emit(ResultWrapper.Error(e.message.toString()))
        }
    }
}
