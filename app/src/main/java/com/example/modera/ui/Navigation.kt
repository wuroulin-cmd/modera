// Updated Navigation.kt
package com.example.modera.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.modera.ui.BottomNavigationBar
import com.example.modera.ui.LoginSignUpScreen
import com.example.modera.ui.FitPreviewScreen
import com.example.modera.ui.profile.UserProfileScreen
import com.example.modera.ui.SettingsScreen

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object Home : Screen("home")
    object Categories : Screen("categories")
    object Cart : Screen("cart")
    object Profile : Screen("profile")
    object Settings : Screen("settings")
    object FitPreview : Screen("fit_preview")
    object Wishlist : Screen("wishlist")
    object ReturnsRefunds : Screen("returns_refunds")
    object HelpCenter : Screen("help_center")
}

@Composable
fun ModerApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Routes that should show bottom navigation
    val bottomNavRoutes = listOf(
        Screen.Home.route,
        Screen.Categories.route,
        Screen.Cart.route,
        Screen.Profile.route
    )

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomNavRoutes) {
                BottomNavigationBar(
                    currentRoute = currentRoute ?: Screen.Home.route,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Profile.route, // Start with profile for demo
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Auth.route) {
                LoginSignUpScreen(
                    onNavigateToProfile = {
                        navController.navigate(Screen.Profile.route) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToFitPreview = {
                        navController.navigate(Screen.FitPreview.route)
                    }
                )
            }

            composable(Screen.Categories.route) {
                CategoriesScreen()
            }

            composable(Screen.Cart.route) {
                CartScreen()
            }

            composable(Screen.Profile.route) {
                UserProfileScreen(
                    onNavigateToSettings = {
                        navController.navigate(Screen.Settings.route)
                    },
                    onNavigateToAuth = {
                        navController.navigate(Screen.Auth.route){
                            popUpTo(Screen.Profile.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Wishlist.route) {
                WishlistScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToLogin = {
                        navController.navigate(Screen.Auth.route) {
                            popUpTo(Screen.Profile.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.ReturnsRefunds.route) {
                ReturnsRefundsScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.HelpCenter.route) {
                HelpCenterScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.FitPreview.route) {
                FitPreviewScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onUploadTryOn = {
                        // TODO: Handle try-on upload
                    }
                )
            }
        }
    }
}

// Placeholder screens
@Composable
fun HomeScreen(onNavigateToFitPreview: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Home Screen")
        Button(onClick = onNavigateToFitPreview) {
            Text("Go to Fit Preview")
        }
    }
}

@Composable
fun CategoriesScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Categories Screen")
    }
}

@Composable
fun CartScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Cart Screen")
    }
}