package com.randomuser.app.data.network.services.randomuser

import com.randomuser.app.data.network.services.randomuser.models.UserResponse
import com.randomuser.app.domain.errors.safeApiCall
import com.randomuser.app.domain.models.AddressDomain
import com.randomuser.app.domain.models.UserDomain
import com.randomuser.app.domain.models.UserListResponse
import javax.inject.Inject

class RandomUserService @Inject constructor(
    private val api: RandomUserApi
) : RandomUserServiceInterface {

    override suspend fun getUsers(page: Int, pageSize: Int): Result<UserListResponse> {
        return safeApiCall {
            val response = api.getUsers(results = pageSize, page = page)
            val users = response.results.map { it.toDomain() }
            UserListResponse(
                users = users,
                page = response.info.page,
                totalResults = response.info.results
            )
        }
    }

    private fun UserResponse.toDomain(): UserDomain {
        return UserDomain(
            id = login.uuid,
            firstName = name.first,
            lastName = name.last,
            email = email,
            phone = phone,
            cell = cell,
            gender = gender,
            age = dob.age,
            nationality = nat,
            profileImageUrl = picture.large,
            thumbnailImageUrl = picture.thumbnail,
            address = AddressDomain(
                street = "${location.street.number} ${location.street.name}",
                city = location.city,
                state = location.state,
                country = location.country,
                postcode = location.postcode
            ),
            dateOfBirth = dob.date,
            registeredDate = registered.date
        )
    }
}
