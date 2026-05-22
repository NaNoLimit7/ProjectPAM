package com.example.projectpam.navigation

sealed class Screen(val route: String) {
    /*
         * Route untuk halaman login.
         */
    object Login : Screen("login")

    /*
     * Route untuk halaman register.
     */
    object Register : Screen("register")

    /*
     * Route untuk halaman dashboard.
     */
    object Dashboard : Screen("dashboard")

}