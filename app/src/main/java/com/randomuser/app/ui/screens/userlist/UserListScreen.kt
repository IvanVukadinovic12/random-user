@file:OptIn(ExperimentalMaterial3Api::class)

package com.randomuser.app.ui.screens.userlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.randomuser.app.core.constants.StringConstants
import com.randomuser.app.domain.models.UserDomain
import com.randomuser.app.ui.components.EmptyMessage
import com.randomuser.app.ui.components.ErrorMessage
import com.randomuser.app.ui.components.FavoriteButton
import com.randomuser.app.ui.components.LoadingIndicator
import com.randomuser.app.ui.components.UserAvatar
import com.randomuser.app.ui.utils.fullName
import com.randomuser.app.ui.utils.locationText
import com.randomuser.app.ui.utils.shouldLoadMore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserListScreen(
    onUserClick: (UserDomain) -> Unit,
    viewModel: UserListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val pullToRefreshState = rememberPullToRefreshState()

    LaunchedEffect(Unit) {
        viewModel.refreshFavoriteStatuses()
    }

    HandlePullToRefresh(pullToRefreshState, uiState, viewModel)
    HandleInfiniteScroll(listState, uiState, viewModel)

    Scaffold(
        topBar = { UserListTopBar() }
    ) { paddingValues ->
        UserListContent(
            uiState = uiState,
            pullToRefreshState = pullToRefreshState,
            listState = listState,
            paddingValues = paddingValues,
            onUserClick = onUserClick,
            onFavoriteClick = viewModel::toggleFavorite
        )
    }
}

@Composable
private fun UserListTopBar() {
    TopAppBar(
        title = {
            Text(
                text = stringResource(StringConstants.TITLE_RANDOM_USERS),
                fontWeight = FontWeight.Bold
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.primary
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HandlePullToRefresh(
    pullToRefreshState: PullToRefreshState,
    uiState: UserListUiState,
    viewModel: UserListViewModel
) {
    LaunchedEffect(pullToRefreshState.isRefreshing) {
        if (pullToRefreshState.isRefreshing) {
            viewModel.refresh()
        }
    }

    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading && pullToRefreshState.isRefreshing) {
            pullToRefreshState.endRefresh()
        }
    }
}

@Composable
private fun HandleInfiniteScroll(
    listState: LazyListState,
    uiState: UserListUiState,
    viewModel: UserListViewModel
) {
    val shouldLoadMore = remember {
        derivedStateOf {
            listState.shouldLoadMore()
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && uiState.canLoadMore && !uiState.isLoading) {
            viewModel.loadMoreUsers()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UserListContent(
    uiState: UserListUiState,
    pullToRefreshState: PullToRefreshState,
    listState: LazyListState,
    paddingValues: PaddingValues,
    onUserClick: (UserDomain) -> Unit,
    onFavoriteClick: (UserDomain) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .nestedScroll(pullToRefreshState.nestedScrollConnection)
    ) {
        when {
            uiState.isInitialLoading() -> LoadingIndicator()
            uiState.isErrorState() -> ErrorMessage(uiState.error!!)
            uiState.isEmptyState() -> EmptyMessage(stringResource(StringConstants.MESSAGE_NO_USERS_FOUND))
            else -> UsersList(uiState, listState, onUserClick, onFavoriteClick)
        }

        PullToRefreshContainer(
            state = pullToRefreshState,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Composable
private fun UsersList(
    uiState: UserListUiState,
    listState: LazyListState,
    onUserClick: (UserDomain) -> Unit,
    onFavoriteClick: (UserDomain) -> Unit
) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(
            items = uiState.users,
            key = { it.id }
        ) { user ->
            UserItem(
                user = user,
                onUserClick = { onUserClick(user) },
                onFavoriteClick = { onFavoriteClick(user) }
            )
        }

        if (uiState.isPaginationLoading()) {
            item {
                LoadingIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun UserItem(
    user: UserDomain,
    onUserClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onUserClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserAvatar(
                imageUrl = user.thumbnailImageUrl,
                size = 56
            )

            Spacer(modifier = Modifier.width(16.dp))

            UserInfo(
                user = user,
                modifier = Modifier.weight(1f)
            )

            FavoriteButton(
                isFavorite = user.isFavorite,
                onFavoriteClick = onFavoriteClick
            )
        }
    }
}

@Composable
private fun UserInfo(
    user: UserDomain,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = user.fullName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = user.email,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = user.locationText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun UserListUiState.isInitialLoading(): Boolean =
    users.isEmpty() && isLoading

private fun UserListUiState.isErrorState(): Boolean =
    users.isEmpty() && !isLoading && error != null

private fun UserListUiState.isEmptyState(): Boolean =
    users.isEmpty() && !isLoading && error == null

private fun UserListUiState.isPaginationLoading(): Boolean =
    isLoading && users.isNotEmpty()
