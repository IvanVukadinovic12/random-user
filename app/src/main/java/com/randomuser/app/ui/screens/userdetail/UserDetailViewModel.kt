package com.randomuser.app.ui.screens.userdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.randomuser.app.core.constants.ErrorMessages
import com.randomuser.app.domain.models.UserDomain
import com.randomuser.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserDetailViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserDetailUiState())
    val uiState: StateFlow<UserDetailUiState> = _uiState.asStateFlow()

    fun loadUser(userId: String) {
        viewModelScope.launch {
            setLoadingState()
            val user = fetchUserWithCurrentFavoriteStatus(userId)
            updateUserState(user)
        }
    }

    fun toggleFavorite() {
        val user = _uiState.value.user ?: return
        viewModelScope.launch {
            userRepository.toggleFavorite(user)
            val updatedUser = fetchUserWithCurrentFavoriteStatus(user.id)
            updateUserState(updatedUser)
        }
    }

    private fun setLoadingState() {
        _uiState.value = _uiState.value.copy(isLoading = true)
    }

    private suspend fun fetchUserWithCurrentFavoriteStatus(userId: String): UserDomain? {
        val user = userRepository.getUserById(userId) ?: return null
        val currentFavoriteStatus = userRepository.isFavorite(userId)
        return user.copy(isFavorite = currentFavoriteStatus)
    }

    private fun updateUserState(user: UserDomain?) {
        _uiState.value = if (user != null) {
            _uiState.value.copy(user = user, isLoading = false, error = null)
        } else {
            _uiState.value.copy(user = null, isLoading = false, error = ErrorMessages.USER_NOT_FOUND)
        }
    }
}

data class UserDetailUiState(
    val user: UserDomain? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)
