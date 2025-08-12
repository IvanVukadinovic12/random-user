package com.randomuser.app.domain.errors

suspend fun <T> safeApiCall(
    apiCall: suspend () -> T
): Result<T> {
    return try {
        Result.success(apiCall())
    } catch (e: Exception) {
        val appError = e.toAppError()
        Result.failure(AppErrorException(appError))
    }
}

class AppErrorException(val appError: AppError) : Exception(appError.message)
