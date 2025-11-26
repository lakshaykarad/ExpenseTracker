package com.example.expensetracker.navigation

sealed class AppRoute(val route: String) {

    object Home : AppRoute("home_screen")
    object AddEdit : AppRoute("add_edit_screen")
    object Login : AppRoute("login_screen")
    object Register : AppRoute("register_screen")

}