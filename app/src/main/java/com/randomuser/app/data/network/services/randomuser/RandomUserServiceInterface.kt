package com.randomuser.app.data.network.services.randomuser

import com.randomuser.app.domain.models.UserListResponse

interface RandomUserServiceInterface {
    suspend fun getUsers(page: Int, pageSize: Int = 25): Result<UserListResponse>
}
