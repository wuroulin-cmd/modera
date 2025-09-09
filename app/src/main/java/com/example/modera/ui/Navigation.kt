// Navigation.kt
package com.example.modera.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.modera.ui.screens.AccountDeletionScreen
import com.example.modera.ui.screens.BodyTaggedReviewScreen
import com.example.modera.ui.screens.EnhancedFitPreviewScreen
import com.example.modera.ui.screens.HelpCenterScreen
import com.example.modera.ui.screens.LoginSignUpScreen
import com.example.modera.ui.screens.ReturnsRefundsScreen
import com.example.modera.ui.screens.ReviewScreen
import com.example.modera.ui.screens.SettingsScreen
import com.example.modera.ui.screens.UserProfileScreen
import com.example.modera.ui.screens.WishlistScreen
import com.example.modera.ui.viewmodels.AccountDeletionViewModel
import com.example.modera.ui.viewmodels.AuthViewModel
import com.example.modera.ui.viewmodels.FitPreviewViewModel
import com.example.modera.ui.viewmodels.ProfileViewModel
import com.example.modera.ui.viewmodels.SettingsViewModel

// Define all routes here
sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object Home : Screen("home")
    object Categories : Screen("categories")
    object Cart : Screen("cart")
    object Profile : Screen("profile")
    object Settings : Screen("settings")
    object Wishlist : Screen("wishlist")
    object ReturnsRefunds : Screen("returns_refunds")
    object HelpCenter : Screen("help_center")
    object AccountDeletion : Screen("account_deletion")

    object FitPreview : Screen("fit_preview/{productId}") {
        fun createRoute(productId: String) = "fit_preview/$productId"
    }

    object WriteReview : Screen("write_review/{productId}") {
        fun createRoute(productId: String) = "write_review/$productId"
    }

    object BodyTaggedReview : Screen("body_tagged_review/{productId}") {
        fun createRoute(productId: String) = "body_tagged_review/$productId"
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier:Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = Screen.Auth.route,
        modifier = Modifier
    ) {
        // Auth
        composable(Screen.Auth.route) {
            LoginSignUpScreen(
                viewModel = hiltViewModel<AuthViewModel>(),
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Auth.route) // or another login screen if you have one
                }
            )
        }

        // Home
        composable(Screen.Home.route) {
            PlaceholderScreen("Home Screen")
        }

        // Categories
        composable(Screen.Categories.route) {
            PlaceholderScreen("Categories Screen")
        }

        // Cart
        composable(Screen.Cart.route) {
            PlaceholderScreen("Cart Screen")
        }

        // Profile
        composable(Screen.Profile.route) {
            UserProfileScreen(
                viewModel = hiltViewModel<ProfileViewModel>(),
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToWishlist = { navController.navigate(Screen.Wishlist.route) },
                onNavigateToReturns = { navController.navigate(Screen.ReturnsRefunds.route) },
                onNavigateToHelp = { navController.navigate(Screen.HelpCenter.route) },
                onNavigateToAuth = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        // Settings
        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = hiltViewModel<SettingsViewModel>(),
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAccountDeletion = {
                    navController.navigate(Screen.AccountDeletion.route)
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(Screen.Profile.route) { inclusive = true }
                    }
                },
                onNavigateToAuth = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        // Account Deletion
        composable(
            route = Screen.AccountDeletion.route,
            arguments = listOf(navArgument("userId") { defaultValue = "" })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            AccountDeletionScreen(
                userId = userId,
                viewModel = hiltViewModel<AccountDeletionViewModel>(),
                onNavigateBack = { navController.popBackStack() },
                onAccountDeleted = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }



        // Wishlist
        composable(Screen.Wishlist.route) {
            WishlistScreen(onNavigateBack = { navController.popBackStack() })
        }

        // Returns & Refunds
        composable(Screen.ReturnsRefunds.route) {
            ReturnsRefundsScreen(onNavigateBack = { navController.popBackStack() })
        }

        // Help Center
        composable(Screen.HelpCenter.route) {
            HelpCenterScreen(onNavigateBack = { navController.popBackStack() })
        }

        // Fit Preview
        composable(
            route = Screen.FitPreview.route,
            arguments = listOf(navArgument("productId") { defaultValue = "" })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            EnhancedFitPreviewScreen(
                productId = productId,
                viewModel = hiltViewModel<FitPreviewViewModel>(),
                onNavigateBack = { navController.popBackStack() },
                onUploadTryOn = { /* TODO */ }
            )
        }

        // Write Review
        composable(
            route = Screen.WriteReview.route,
            arguments = listOf(navArgument("productId") { defaultValue = "" })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            ReviewScreen(
                productId = productId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToBodyTagged = {
                    navController.navigate(
                        Screen.BodyTaggedReview.createRoute(
                            productId
                        )
                    )
                },
                onReviewSubmitted = { navController.popBackStack() }
            )
        }


        // Body Tagged Reviews
        composable(
            route = Screen.BodyTaggedReview.route,
            arguments = listOf(navArgument("productId") { defaultValue = "" })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            BodyTaggedReviewScreen(
                productId = productId,
                onNavigateBack = { navController.popBackStack() },
                onWriteReview = { navController.navigate(Screen.WriteReview.createRoute(productId)) },
                onReviewComplete = { navController.popBackStack() }
            )
        }
    }
}
@Composable
fun PlaceholderScreen(text: String) {
    androidx.compose.material3.Text(
        text = text,
        modifier = Modifier
            .fillMaxSize()
            .wrapContentSize(Alignment.Center)
    )
}
