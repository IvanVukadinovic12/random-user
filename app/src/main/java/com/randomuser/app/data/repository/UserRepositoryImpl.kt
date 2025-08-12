package com.randomuser.app.data.repository

import com.randomuser.app.data.database.dao.UserDao
import com.randomuser.app.data.database.entities.UserEntity
import com.randomuser.app.data.network.services.randomuser.RandomUserServiceInterface
import com.randomuser.app.domain.errors.AppErrorException
import com.randomuser.app.domain.errors.toAppError
import com.randomuser.app.domain.models.AddressDomain
import com.randomuser.app.domain.models.UserDomain
import com.randomuser.app.domain.models.UserListResponse
import com.randomuser.app.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val randomUserService: RandomUserServiceInterface,
    private val userDao: UserDao
) : UserRepository {

    private val userCache = mutableMapOf<String, UserDomain>()

    override suspend fun getUsers(page: Int, pageSize: Int): Result<UserListResponse> {
        return try {
            val result = randomUserService.getUsers(page, pageSize)
            result.fold(
                onSuccess = { response ->
                    val usersWithFavoriteStatus = response.users.map { user ->
                        val isFavorite = try {
                            userDao.isFavorite(user.id)
                        } catch (e: Exception) {
                            false
                        }
                        val userWithFavorite = user.copy(isFavorite = isFavorite)
                        userCache[user.id] = userWithFavorite
                        userWithFavorite
                    }
                    Result.success(response.copy(users = usersWithFavoriteStatus))
                },
                onFailure = { exception ->
                    Result.failure(exception)
                }
            )
        } catch (e: Exception) {
            val appError = e.toAppError()
            Result.failure(AppErrorException(appError))
        }
    }

    override suspend fun getUserById(userId: String): UserDomain? {
        userCache[userId]?.let { return it }

        return try {
            userDao.getUserById(userId)?.toDomain()
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun toggleFavorite(user: UserDomain) {
        val isFavorite = userDao.isFavorite(user.id)
        if (isFavorite) {
            userDao.deleteUserById(user.id)
        } else {
            userDao.insertUser(user.toEntity())
        }

        val updatedUser = user.copy(isFavorite = !isFavorite)
        userCache[user.id] = updatedUser
    }

    override suspend fun isFavorite(userId: String): Boolean {
        return userDao.isFavorite(userId)
    }

    override fun getFavoriteUsers(): Flow<List<UserDomain>> {
        return userDao.getFavoriteUsers().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    private fun UserDomain.toEntity(): UserEntity {
        return UserEntity(
            id = id,
            firstName = firstName,
            lastName = lastName,
            email = email,
            phone = phone,
            cell = cell,
            gender = gender,
            age = age,
            nationality = nationality,
            profileImageUrl = profileImageUrl,
            thumbnailImageUrl = thumbnailImageUrl,
            street = address.street,
            city = address.city,
            state = address.state,
            country = address.country,
            postcode = address.postcode,
            dateOfBirth = dateOfBirth,
            registeredDate = registeredDate,
            isFavorite = true
        )
    }

    private fun UserEntity.toDomain(): UserDomain {
        return UserDomain(
            id = id,
            firstName = firstName,
            lastName = lastName,
            email = email,
            phone = phone,
            cell = cell,
            gender = gender,
            age = age,
            nationality = nationality,
            profileImageUrl = profileImageUrl,
            thumbnailImageUrl = thumbnailImageUrl,
            address = AddressDomain(
                street = street,
                city = city,
                state = state,
                country = country,
                postcode = postcode
            ),
            dateOfBirth = dateOfBirth,
            registeredDate = registeredDate,
            isFavorite = isFavorite
        )
    }
}
