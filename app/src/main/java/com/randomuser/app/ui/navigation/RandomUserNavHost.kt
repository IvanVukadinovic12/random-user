package com.randomuser.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.randomuser.app.ui.screens.userdetail.UserDetailScreen
import com.randomuser.app.ui.screens.userlist.UserListScreen

@Composable
fun RandomUserNavHost(
    navController: NavHostController,
    startDestination: String = "user_list"
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("user_list") {
            UserListScreen(
                onUserClick = { user ->
                    navController.navigate("user_detail/${user.id}")
                }
            )
        }

        composable(
            route = "user_detail/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: return@composable
            UserDetailScreen(
                userId = userId,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
