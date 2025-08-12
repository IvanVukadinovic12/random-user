package com.randomuser.app.domain.errors

import kotlinx.serialization.Serializable

@Serializable
data class HttpErrorResponse(
    val error: String
)
