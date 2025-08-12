package com.randomuser.app.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.randomuser.app.core.constants.DatabaseConstants.TABLE_USERS

@Entity(tableName = TABLE_USERS)
data class UserEntity(
    @PrimaryKey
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
    val street: String,
    val city: String,
    val state: String,
    val country: String,
    val postcode: String,
    val dateOfBirth: String,
    val registeredDate: String,
    val isFavorite: Boolean = true
)
