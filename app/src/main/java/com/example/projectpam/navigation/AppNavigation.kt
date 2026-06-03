package com.example.projectpam.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.projectpam.ui.DetailScreen
import com.example.projectpam.ui.FormScreen
import com.example.projectpam.ui.HomeScreen
import com.example.projectpam.ui.LoginScreen
import com.example.projectpam.ui.ProfileScreen
import com.example.projectpam.ui.RegisterScreen
import com.example.projectpam.viewmodel.auth.AuthCheckState
import com.example.projectpam.viewmodel.auth.AuthViewModel
import com.example.projectpam.viewmodel.PetViewModel
import com.example.projectpam.viewmodel.PelangganViewModel

// Struktur data bantuan untuk menu Bottom Navigation
data class NavigationItem(
    val title: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val screen: Screen
)

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val authCheckState by authViewModel.authCheckState.collectAsState()

    val email = authViewModel.email.collectAsState()
    val password = authViewModel.password.collectAsState()
    val uiState = authViewModel.uiState.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val petViewModel: PetViewModel = viewModel()
    val pelangganViewModel: PelangganViewModel = viewModel()

    LaunchedEffect(authCheckState) {
        when (authCheckState) {
            is AuthCheckState.Authenticated -> {
                if (currentRoute == Screen.Login.route || currentRoute == Screen.Register.route) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            }
            is AuthCheckState.NotAuthenticated -> {
                if (currentRoute != Screen.Login.route && currentRoute != Screen.Register.route) {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
            is AuthCheckState.Checking -> {
            }
        }
    }

    val bottomNavigationItems = listOf(
        NavigationItem(
            title = "Home",
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home,
            screen = Screen.Home
        ),
        NavigationItem(
            title = "Profil",
            selectedIcon = Icons.Filled.Person,
            unselectedIcon = Icons.Outlined.Person,
            screen = Screen.Profile
        )
    )

    val showBottomBar = currentRoute == Screen.Home.route || currentRoute == Screen.Profile.route

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    bottomNavigationItems.forEach { item ->
                        val isSelected = currentRoute == item.screen.route
                        NavigationBarItem(
                            selected = isSelected,
                            label = { Text(item.title) },
                            icon = { Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title
                                )
                            },
                            onClick = {
                                if (!isSelected) {
                                    navController.navigate(item.screen.route) {
                                        popUpTo(Screen.Home.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Login.route,
            modifier = modifier.padding(innerPadding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    email = email.value,
                    password = password.value,
                    uiState = uiState.value,
                    onEmailChange = authViewModel::onEmailChange,
                    onPasswordChange = authViewModel::onPasswordChange,
                    onLoginClick = {
                        authViewModel.login()
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    email = email.value,
                    password = password.value,
                    uiState = uiState.value,
                    onEmailChange = authViewModel::onEmailChange,
                    onPasswordChange = authViewModel::onPasswordChange,
                    onRegisterClick = {
                        authViewModel.register()
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            // 3. Halaman Home
            composable(Screen.Home.route) {
                HomeScreen(
                    petViewModel = petViewModel,
                    onNavigateToDetail = { petId ->
                        navController.navigate(Screen.Detail.createRoute(petId))
                    },
                    onNavigateToForm = {
                        navController.navigate(Screen.Form.createRoute(null))
                    }
                )
            }

            // 4. Halaman Detail
            composable(
                route = Screen.Detail.route,
                arguments = listOf(navArgument("petId") { type = NavType.StringType })
            ) { backStackEntry ->
                val petId = backStackEntry.arguments?.getString("petId") ?: ""

                DetailScreen(
                    petId = petId,
                    petViewModel = petViewModel,
                    pelangganViewModel = pelangganViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToEdit = { id ->
                        navController.navigate(Screen.Form.createRoute(id))
                    }
                )
            }

            // 5. Halaman Form
            composable(
                route = Screen.Form.route,
                arguments = listOf(navArgument("petId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { backStackEntry ->
                val petId = backStackEntry.arguments?.getString("petId")

                FormScreen(
                    petId = petId,
                    petViewModel = petViewModel,
                    pelangganViewModel = pelangganViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            // 6. Halaman Profile
            composable(Screen.Profile.route) {
                ProfileScreen(authViewModel = authViewModel)
            }
        }
    }
}