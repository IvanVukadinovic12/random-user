package com.randomuser.app.domain.errors

sealed class AppError {

    abstract val message: String

    companion object {
        private const val DEFAULT_UNKNOWN_ERROR_MESSAGE = "An unexpected error occurred"
    }

    data class ConnectivityError(
        override val message: String
    ) : AppError()

    data class TimeoutError(
        override val message: String
    ) : AppError()

    data class HttpError(
        val code: Int,
        override val message: String,
        val documentationUrl: String? = null
    ) : AppError()

    data class UnknownError(
        override val message: String = DEFAULT_UNKNOWN_ERROR_MESSAGE
    ) : AppError()
}
