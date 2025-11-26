package com.example.expensetracker.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.expensetracker.ui.theme.screen.AddEditScreen
import com.example.expensetracker.ui.theme.screen.HomeScreen
import com.example.expensetracker.ui.theme.screen.LoginScreen
import com.example.expensetracker.ui.theme.screen.RegisterScreen
import com.example.expensetracker.ui.theme.viewmodel.ExpenseViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AppNavHost(navController: NavHostController){
    val viewModel : ExpenseViewModel = hiltViewModel()
    // onBack onAddClick onLoginSuccess
    NavHost(
        navController = navController,
        startDestination = if (FirebaseAuth.getInstance().currentUser != null) {
            AppRoute.Home.route
        } else {
            AppRoute.Login.route
        }
    ){
        composable(AppRoute.Home.route){
            HomeScreen(
                viewModel = viewModel,
                onAddClick = {navController.navigate(AppRoute.AddEdit.route)}
            )
        }

        composable(AppRoute.AddEdit.route){
            AddEditScreen(
                viewModel = viewModel,
                onBack = {navController.popBackStack()}
            )
        }

        composable(AppRoute.Login.route) {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate(AppRoute.Home.route) {
                        popUpTo(0)
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(AppRoute.Register.route)
                }
            )
        }

        composable(AppRoute.Register.route) {
            RegisterScreen(
                viewModel = viewModel,
                onRegisterSuccess = {
                    navController.navigate(AppRoute.Home.route) {
                        popUpTo(0)
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

    }
}