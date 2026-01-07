package com.example.letsdoit_tugasbesar.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.letsdoit_tugasbesar.ui.screen.*
import com.example.letsdoit_tugasbesar.ui.viewmodel.LoginViewModel
import com.example.letsdoit_tugasbesar.ui.viewmodel.TaskViewModel

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Home : Screen("home")
    object AddTask : Screen("add_task")
    object EditTask : Screen("edit_task/{taskId}") {
        fun createRoute(taskId: String) = "edit_task/$taskId"
    }
    object DetailTask : Screen("detail_task/{taskId}") {
        fun createRoute(taskId: String) = "detail_task/$taskId"
    }
    object Profile : Screen("profile")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    loginViewModel: LoginViewModel,
    taskViewModel: TaskViewModel,
    preferencesHelper: com.example.letsdoit_tugasbesar.util.PreferencesHelper,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                isLoggedIn = preferencesHelper.isLoggedIn()
            )
        }
        
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Home.route) {
            val userName = preferencesHelper.getUserName() ?: "Mahasiswa"
            HomeScreen(
                viewModel = taskViewModel,
                onNavigateToAddTask = {
                    navController.navigate(Screen.AddTask.route)
                },
                onNavigateToDetail = { taskId ->
                    navController.navigate(Screen.DetailTask.createRoute(taskId))
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                },
                userName = userName
            )
        }
        
        composable(Screen.AddTask.route) {
            AddEditTaskScreen(
                viewModel = taskViewModel,
                taskId = null,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.EditTask.route) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
            AddEditTaskScreen(
                viewModel = taskViewModel,
                taskId = taskId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.DetailTask.route) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
            DetailTaskScreen(
                viewModel = taskViewModel,
                taskId = taskId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToEdit = {
                    navController.navigate(Screen.EditTask.createRoute(taskId))
                }
            )
        }
        
        composable(Screen.Profile.route) {
            val userName = preferencesHelper.getUserName() ?: "Mahasiswa"
            val username = preferencesHelper.getUsername() ?: "student"
            ProfileScreen(
                userName = userName,
                username = username,
                viewModel = loginViewModel,
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Profile.route) { inclusive = true }
                    }
                }
            )
        }
    }
}

