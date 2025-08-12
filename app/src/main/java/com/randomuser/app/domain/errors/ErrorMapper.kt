package com.randomuser.app.domain.errors

import com.randomuser.app.core.constants.ErrorMessages
import com.randomuser.app.domain.errors.AppError.ConnectivityError
import com.randomuser.app.domain.errors.AppError.TimeoutError
import com.randomuser.app.domain.errors.AppError.UnknownError
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.net.SocketTimeoutException

private val json = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}

fun Throwable.toAppError(): AppError {

    return when (this) {

        is SocketTimeoutException  -> TimeoutError(ErrorMessages.TIMEOUT_ERROR_MESSAGE)
        is NoConnectivityException -> ConnectivityError(message ?: ErrorMessages.CONNECTIVITY_ERROR_MESSAGE)
        is HttpException           -> toAppError()
        else                       -> UnknownError(message ?: ErrorMessages.UNKNOWN_ERROR_MESSAGE)
    }
}

private fun HttpException.toAppError(): AppError {

    val errorBody = response()?.errorBody()?.string()
    val code = code()

    if (errorBody == null) {

        return AppError.HttpError(
            code = code,
            message = ErrorMessages.HTTP_ERROR_FORMAT.format(code, message())
        )
    }

    return try {

        val errorResponse = json.decodeFromString<HttpErrorResponse>(errorBody)
        AppError.HttpError(
            code = code,
            message = errorResponse.error,
            documentationUrl = null
        )

    } catch (e: Exception) {

        AppError.HttpError(
            code = code,
            message = ErrorMessages.HTTP_ERROR_FORMAT.format(code, message())
        )
    }
}
