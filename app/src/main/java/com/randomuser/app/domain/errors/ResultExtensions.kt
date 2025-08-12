package com.randomuser.app.domain.errors

fun <T> Result<T>.getErrorMessage(): String {
    return when (val exception = exceptionOrNull()) {
        is AppErrorException -> exception.appError.message
        else -> exception?.message ?: "An unexpected error occurred"
    }
}
