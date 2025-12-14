package com.example.todolist.data

sealed class ResultWrapper<out T> {

    // Representasi data berhasil diterima
    data class Success<out T>(val data: T) : ResultWrapper<T>()

    // Representasi error dari sistem (misalnya jaringan, parsing, dsb.)
    data class Error<out T>(val error: String) : ResultWrapper<T>()

    // Representasi proses yang sedang berjalan
    object Loading : ResultWrapper<Nothing>()

}