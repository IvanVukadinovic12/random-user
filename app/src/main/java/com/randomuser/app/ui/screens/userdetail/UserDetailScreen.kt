package com.randomuser.app.ui.screens.userdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.randomuser.app.core.constants.StringConstants
import com.randomuser.app.domain.models.UserDomain
import com.randomuser.app.ui.components.ErrorMessage
import com.randomuser.app.ui.components.FavoriteButton
import com.randomuser.app.ui.components.InfoItem
import com.randomuser.app.ui.components.LoadingIndicator
import com.randomuser.app.ui.components.UserAvatar
import com.randomuser.app.ui.utils.ageAndGenderText
import com.randomuser.app.ui.utils.fullAddress
import com.randomuser.app.ui.utils.fullName
import com.randomuser.app.ui.utils.personalInfo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDetailScreen(
    userId: String,
    onBackClick: () -> Unit,
    viewModel: UserDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(userId) {
        viewModel.loadUser(userId)
    }

    Scaffold(
        topBar = {
            UserDetailTopBar(
                onBackClick = onBackClick,
                isFavorite = uiState.user?.isFavorite == true,
                onFavoriteClick = viewModel::toggleFavorite
            )
        }
    ) { paddingValues ->
        UserDetailContent(
            uiState = uiState,
            paddingValues = paddingValues
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UserDetailTopBar(
    onBackClick: () -> Unit,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(StringConstants.TITLE_USER_DETAILS),
                fontWeight = FontWeight.Bold
            )
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null
                )
            }
        },
        actions = {
            FavoriteButton(
                isFavorite = isFavorite,
                onFavoriteClick = onFavoriteClick
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
private fun UserDetailContent(
    uiState: UserDetailUiState,
    paddingValues: PaddingValues
) {
    when {
        uiState.isLoading -> LoadingIndicator(
            modifier = Modifier.padding(paddingValues)
        )
        uiState.error != null -> ErrorMessage(
            message = uiState.error,
            modifier = Modifier.padding(paddingValues)
        )
        uiState.user != null -> UserDetailInfo(uiState.user, paddingValues)
    }
}

@Composable
private fun UserDetailInfo(
    user: UserDomain,
    paddingValues: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
    ) {
        UserHeroSection(user)

        UserContentSection(user)
    }
}

@Composable
private fun UserHeroSection(user: UserDomain) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        UserAvatar(
            imageUrl = user.profileImageUrl,
            size = 120
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = user.fullName,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = user.ageAndGenderText,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun UserContentSection(user: UserDomain) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        InfoItem(
            icon = Icons.Default.Email,
            title = stringResource(StringConstants.LABEL_EMAIL),
            content = user.email
        )

        InfoItem(
            icon = Icons.Default.Phone,
            title = stringResource(StringConstants.LABEL_PHONE),
            content = user.phone
        )

        InfoItem(
            icon = Icons.Default.Phone,
            title = stringResource(StringConstants.LABEL_CELL),
            content = user.cell
        )

        InfoItem(
            icon = Icons.Default.LocationOn,
            title = stringResource(StringConstants.LABEL_ADDRESS),
            content = user.fullAddress
        )

        InfoItem(
            icon = Icons.Default.Person,
            title = stringResource(StringConstants.LABEL_PERSONAL_INFO),
            content = user.personalInfo
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}
