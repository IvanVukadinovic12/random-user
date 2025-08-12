package com.randomuser.app.ui.screens.userlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.randomuser.app.core.constants.ApiConstants
import com.randomuser.app.domain.errors.getErrorMessage
import com.randomuser.app.domain.models.UserDomain
import com.randomuser.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserListViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserListUiState())
    val uiState: StateFlow<UserListUiState> = _uiState.asStateFlow()

    private var currentPage = ApiConstants.INITIAL_PAGE
    private val pageSize = ApiConstants.DEFAULT_PAGE_SIZE

    init {
        loadUsers()
    }

    fun loadUsers() {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            setLoadingState()
            val result = userRepository.getUsers(page = currentPage, pageSize = pageSize)
            handleUserResult(result)
        }
    }

    fun loadMoreUsers() {
        if (shouldLoadMore()) {
            currentPage++
            loadUsers()
        }
    }

    fun refresh() {
        resetPagination()
        loadUsers()
    }

    fun toggleFavorite(user: UserDomain) {
        viewModelScope.launch {
            userRepository.toggleFavorite(user)
            updateUserInList(user)
        }
    }

    fun refreshFavoriteStatuses() {
        viewModelScope.launch {
            val currentUsers = _uiState.value.users
            val updatedUsers = currentUsers.map { user ->
                val currentFavoriteStatus = userRepository.isFavorite(user.id)
                user.copy(isFavorite = currentFavoriteStatus)
            }
            _uiState.value = _uiState.value.copy(users = updatedUsers)
        }
    }

    private fun setLoadingState() {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            error = null
        )
    }

    private fun handleUserResult(result: Result<com.randomuser.app.domain.models.UserListResponse>) {
        result
            .onSuccess { response -> handleSuccessfulLoad(response) }
            .onFailure { handleFailedLoad(result) }
    }

    private fun handleSuccessfulLoad(response: com.randomuser.app.domain.models.UserListResponse) {
        val updatedUsers = mergeUsersForPagination(response.users)
        _uiState.value = _uiState.value.copy(
            users = updatedUsers,
            isLoading = false,
            canLoadMore = response.users.size == pageSize,
            error = null
        )
    }

    private fun handleFailedLoad(result: Result<com.randomuser.app.domain.models.UserListResponse>) {
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            error = result.getErrorMessage()
        )
    }

    private fun mergeUsersForPagination(newUsers: List<UserDomain>): List<UserDomain> {
        return if (currentPage == 1) {
            newUsers
        } else {
            _uiState.value.users + newUsers
        }
    }

    private fun shouldLoadMore(): Boolean {
        return _uiState.value.canLoadMore && !_uiState.value.isLoading
    }

    private fun resetPagination() {
        currentPage = ApiConstants.INITIAL_PAGE
        _uiState.value = _uiState.value.copy(users = emptyList())
    }

    private fun updateUserInList(user: UserDomain) {
        val updatedUsers = _uiState.value.users.map { existingUser ->
            if (existingUser.id == user.id) {
                existingUser.copy(isFavorite = !existingUser.isFavorite)
            } else {
                existingUser
            }
        }
        _uiState.value = _uiState.value.copy(users = updatedUsers)
    }
}

data class UserListUiState(
    val users: List<UserDomain> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val canLoadMore: Boolean = true
)
