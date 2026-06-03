package com.example.projectpam.navigation

sealed class Screen(val route: String) {

    // Auth Screen
    object Login : Screen("login")
    object Register : Screen("register")

    // Home Screen
    object Home : Screen("home")

    // Detail Screen
    object Detail : Screen("detail/{petId}") {
        fun createRoute(petId : String) = "detail/${petId}"
    }

    // Form Screen
    object Form : Screen("form?petId={petId}"){
        fun createRoute(petId: String? = null): String {
            return if (petId != null) "form?petId=${petId}" else "form"
        }
    }

    // Profile Screen
    object Profile : Screen("profile")

}