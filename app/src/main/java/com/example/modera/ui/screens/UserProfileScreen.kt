@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.modera.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.modera.domain.Constants
import com.example.modera.data.User
import com.example.modera.ui.NavigationEvent
import com.example.modera.ui.NavigationManager
import com.example.modera.ui.viewmodels.OrderCounts
import com.example.modera.ui.viewmodels.ProfileViewModel
import kotlinx.coroutines.launch

@Composable
fun UserProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    navigationManager: NavigationManager = hiltViewModel(),
    onNavigateToSettings: () -> Unit,
    onNavigateToWishlist: () -> Unit,
    onNavigateToReturns: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onNavigateToAuth: () -> Unit,
    onAccountDeleted: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Handle navigation events
    LaunchedEffect(Unit) {
        navigationManager.navigationEvents.collect { event ->
            when (event) {
                is NavigationEvent.NavigateTo -> { /* handle navigation */ }
                is NavigationEvent.NavigateBack -> { /* handle back */ }
                is NavigationEvent.NavigateAndClear -> {
                    if (event.route == Constants.Routes.AUTH) onNavigateToAuth()
                }
            }
        }
    }

    // Handle errors with Snackbar
    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(message = error, actionLabel = "Dismiss")
            viewModel.clearError()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .verticalScroll(scrollState)
        ) {
            ProfileHeader(
                user = uiState.user,
                onLoginClick = onNavigateToAuth,
                onEditProfileClick = { viewModel.toggleEditProfile() },
                isLoading = uiState.isLoading
            )

            if (uiState.user.id.isNotBlank()) {
                OrderStatusSection(
                    orderCounts = uiState.orderCounts,
                    onViewAllOrders = {
                        coroutineScope.launch { navigationManager.navigateTo("orders") }
                    },
                    onOrderStatusClick = { status ->
                        coroutineScope.launch { navigationManager.navigateTo("orders/$status") }
                    }
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    color = Color.Gray.copy(alpha = 0.3f)
                )

                ProfileMenuSection(
                    onMenuItemClick = { menuItem ->
                        coroutineScope.launch {
                            when (menuItem) {
                                Constants.ProfileMenu.FIT_PREVIEW ->
                                    navigationManager.navigateTo(Constants.Routes.FIT_PREVIEW)
                                Constants.ProfileMenu.WISHLIST ->
                                    navigationManager.navigateTo(Constants.Routes.WISHLIST)
                                Constants.ProfileMenu.RETURN_REFUND ->
                                    navigationManager.navigateTo(Constants.Routes.RETURNS_REFUNDS)
                                Constants.ProfileMenu.HELP_CENTER ->
                                    navigationManager.navigateTo(Constants.Routes.HELP_CENTER)
                                Constants.ProfileMenu.SETTINGS ->
                                    navigationManager.navigateTo(Constants.Routes.SETTINGS)
                                Constants.ProfileMenu.LOGOUT -> {
                                    viewModel.logout() // suspend 函数
                                    navigationManager.navigateAndClearStack(Constants.Routes.AUTH)
                                }
                            }
                        }
                    },
                    onDeleteAccount = {
                        coroutineScope.launch { viewModel.toggleDeleteConfirmation() }
                    }
                )
            } else {
                LoginPromptSection(onLoginClick = onNavigateToAuth)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (uiState.showDeleteConfirmation) {
        DeleteAccountDialog(
            onConfirm = {
                coroutineScope.launch { viewModel.deleteAccount() }
                onAccountDeleted()
                viewModel.toggleDeleteConfirmation()
            },
            onDismiss = { viewModel.toggleDeleteConfirmation() }
        )
    }
}

@Composable
private fun ProfileHeader(
    user: User,
    onLoginClick: () -> Unit,
    onEditProfileClick: () -> Unit = {},
    isLoading: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "MODERA",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            letterSpacing = 1.sp
        )

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp
            )
        } else {
            ProfileAvatar(
                user = user,
                onLoginClick = onLoginClick,
                onEditClick = if (user.id.isNotBlank()) onEditProfileClick else null
            )
        }
    }
}

@Composable
private fun ProfileAvatar(
    user: User,
    onLoginClick: () -> Unit,
    onEditClick: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable {
            if (user.id.isNotBlank()) onEditClick?.invoke() else onLoginClick()
        }
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                    if (user.id.isNotBlank()) Color(0xFFE3F2FD)
                    else Color.Gray.copy(alpha = 0.3f)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (user.id.isNotBlank()) {
                // Show user avatar or initials
                Text(
                    text = user.name.take(1).uppercase(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1976D2)
                )
            } else {
                Text(
                    text = "👤",
                    fontSize = 24.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column {
            Text(
                text = if (user.id.isNotBlank()) user.name else "Login / Sign Up",
                fontSize = 14.sp,
                color = Color.Black,
                fontWeight = if (user.id.isNotBlank()) FontWeight.Medium else FontWeight.Normal
            )

            if (user.id.isNotBlank()) {
                Text(
                    text = "Tap to edit profile",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
private fun OrderStatusSection(
    orderCounts: OrderCounts,
    onViewAllOrders: () -> Unit,
    onOrderStatusClick: (String) -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "My Order",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            TextButton(onClick = onViewAllOrders) {
                Text(
                    text = "View All >",
                    fontSize = 14.sp,
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Order Status Icons with Emojis
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            OrderStatusItemEmoji(
                emoji = "💳",
                label = Constants.OrderStatus.TO_PAY,
                count = orderCounts.toPay,
                onClick = { onOrderStatusClick("to_pay") }
            )

            OrderStatusItemEmoji(
                emoji = "🚚",
                label = Constants.OrderStatus.TO_SHIP,
                count = orderCounts.toShip,
                onClick = { onOrderStatusClick("to_ship") }
            )

            OrderStatusItemEmoji(
                emoji = "📦",
                label = Constants.OrderStatus.TO_RECEIVE,
                count = orderCounts.toReceive,
                onClick = { onOrderStatusClick("to_receive") }
            )

            OrderStatusItemEmoji(
                emoji = "⭐",
                label = Constants.OrderStatus.TO_RATE,
                count = orderCounts.toRate,
                onClick = { onOrderStatusClick("to_rate") }
            )
        }
    }
}

@Composable
private fun OrderStatusItemEmoji(
    emoji: String,
    label: String,
    count: Int,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    Color.Gray.copy(alpha = 0.1f),
                    RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emoji,
                fontSize = 20.sp
            )

            if (count > 0) {
                Badge(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 8.dp, y = (-8).dp)
                ) {
                    Text(text = count.toString())
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Black,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ProfileMenuSection(
    onMenuItemClick: (String) -> Unit,
    onDeleteAccount: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ProfileMenuItemEmoji(
            emoji = "👀",
            title = Constants.ProfileMenu.FIT_PREVIEW,
            subtitle = "Still guessing your fit? Stop. Start matching",
            onClick = { onMenuItemClick(Constants.ProfileMenu.FIT_PREVIEW) }
        )

        ProfileMenuItemEmoji(
            emoji = "❤️",
            title = Constants.ProfileMenu.WISHLIST,
            onClick = { onMenuItemClick(Constants.ProfileMenu.WISHLIST) }
        )

        ProfileMenuItemEmoji(
            emoji = "📋",
            title = Constants.ProfileMenu.RETURN_REFUND,
            onClick = { onMenuItemClick(Constants.ProfileMenu.RETURN_REFUND) }
        )

        ProfileMenuItemEmoji(
            emoji = "❓",
            title = Constants.ProfileMenu.HELP_CENTER,
            onClick = { onMenuItemClick(Constants.ProfileMenu.HELP_CENTER) }
        )

        ProfileMenuItem(
            icon = Icons.Default.Settings,
            title = Constants.ProfileMenu.SETTINGS,
            onClick = { onMenuItemClick(Constants.ProfileMenu.SETTINGS) }
        )

        HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f))

        ProfileMenuItem(
            icon = Icons.AutoMirrored.Filled.ExitToApp,
            title = Constants.ProfileMenu.LOGOUT,
            onClick = { onMenuItemClick(Constants.ProfileMenu.LOGOUT) },
            textColor = Color.Red
        )

        ProfileMenuItem(
            icon = Icons.Default.Delete,
            title = "Delete Account",
            onClick = onDeleteAccount,
            textColor = Color.Red
        )
    }
}

@Composable
private fun LoginPromptSection(
    onLoginClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "👤",
            fontSize = 64.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Welcome to MODERA",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Text(
            text = "Sign in to view your orders and preferences",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Button(
            onClick = onLoginClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text("Sign In / Register")
        }
    }
}

@Composable
private fun ProfileMenuItemEmoji(
    emoji: String,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    textColor: Color = Color.Black
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = Color.White
    ) {
        Row(
            modifier = Modifier.padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = emoji,
                fontSize = 20.sp,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = textColor
                )

                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Navigate",
                tint = Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    textColor: Color = Color.Black
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = Color.White
    ) {
        Row(
            modifier = Modifier.padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = textColor
                )

                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Navigate",
                tint = Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun DeleteAccountDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Delete Account")
        },
        text = {
            Text("Are you sure you want to delete your account? This action cannot be undone.")
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm()
                    onDismiss()
                }
            ) {
                Text("Delete", color = Color.Red)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}