package com.randomuser.app.domain.repository

import com.randomuser.app.domain.models.UserDomain
import com.randomuser.app.domain.models.UserListResponse
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getUsers(page: Int, pageSize: Int = 25): Result<UserListResponse>
    suspend fun getUserById(userId: String): UserDomain?
    suspend fun toggleFavorite(user: UserDomain)
    suspend fun isFavorite(userId: String): Boolean
    fun getFavoriteUsers(): Flow<List<UserDomain>>
}
