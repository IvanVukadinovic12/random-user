package com.randomuser.app.domain.models

data class UserDomain(
    val id: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String,
    val cell: String,
    val gender: String,
    val age: Int,
    val nationality: String,
    val profileImageUrl: String,
    val thumbnailImageUrl: String,
    val address: AddressDomain,
    val dateOfBirth: String,
    val registeredDate: String,
    val isFavorite: Boolean = false
)

data class AddressDomain(
    val street: String,
    val city: String,
    val state: String,
    val country: String,
    val postcode: String
)

data class UserListResponse(
    val users: List<UserDomain>,
    val page: Int,
    val totalResults: Int
)
