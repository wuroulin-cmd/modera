@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.modera.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import kotlinx.coroutines.launch

@Composable
fun UserProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    navigationManager: NavigationManager = hiltViewModel(),
    onNavigateToAuth: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(scrollState)
    ) {
        // Header with Profile Avatar
        ProfileHeader(
            user = uiState.user,
            onLoginClick = onNavigateToAuth,
            isLoading = uiState.isLoading
        )

        // Show user data if logged in, otherwise show login prompt
        if (uiState.user.id.isNotBlank()) {
            // My Order Section
            OrderStatusSection(
                orderCounts = uiState.orderCounts,
                onViewAllOrders = {
                    coroutineScope.launch {
                        navigationManager.navigateTo("orders")
                    }
                },
                onOrderStatusClick = { status ->
                    coroutineScope.launch {
                        navigationManager.navigateTo("orders/$status")
                    }
                }
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 24.dp),
                color = Color.Gray.copy(alpha = 0.3f)
            )

            // Profile Menu Items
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
                        }
                    }
                }
            )
        } else {
            // Show login prompt if not logged in
            LoginPromptSection(onLoginClick = onNavigateToAuth)
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    // Handle loading state
    if (uiState.isLoading) {
        CircularProgressIndicator(
            modifier = Modifier
                .size(48.dp)
                .align(Alignment.Center)
        )
    }

    // Handle errors
    uiState.error?.let { error ->
        // You can show a snackbar or error dialog here
        LaunchedEffect(error) {
            // Show error message
        }
    }
}

@Composable
private fun ProfileHeader(
    user: User,
    onLoginClick: () -> Unit,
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
            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
        } else {
            ProfileAvatar(
                user = user,
                onLoginClick = onLoginClick
            )
        }
    }
}

@Composable
private fun ProfileAvatar(
    user: User,
    onLoginClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable { onLoginClick() }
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
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = Color.Gray,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = if (user.id.isNotBlank()) user.name else "Login / Sign Up",
            fontSize = 14.sp,
            color = Color.Black,
            fontWeight = if (user.id.isNotBlank()) FontWeight.Medium else FontWeight.Normal
        )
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

        // Order Status Icons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            OrderStatusItem(
                icon = Icons.Default.Payment,
                label = Constants.OrderStatus.TO_PAY,
                count = orderCounts.toPay,
                onClick = { onOrderStatusClick("to_pay") }
            )

            OrderStatusItem(
                icon = Icons.Default.LocalShipping,
                label = Constants.OrderStatus.TO_SHIP,
                count = orderCounts.toShip,
                onClick = { onOrderStatusClick("to_ship") }
            )

            OrderStatusItem(
                icon = Icons.Default.Inventory,
                label = Constants.OrderStatus.TO_RECEIVE,
                count = orderCounts.toReceive,
                onClick = { onOrderStatusClick("to_receive") }
            )

            OrderStatusItem(
                icon = Icons.Default.Star,
                label = Constants.OrderStatus.TO_RATE,
                count = orderCounts.toRate,
                onClick = { onOrderStatusClick("to_rate") }
            )
        }
    }
}

@Composable
private fun OrderStatusItem(
    icon: ImageVector,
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
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.Black,
                modifier = Modifier.size(24.dp)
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
    onMenuItemClick: (String) -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ProfileMenuItem(
            icon = Icons.Default.Preview,
            title = Constants.ProfileMenu.FIT_PREVIEW,
            subtitle = "Still guessing your fit? Stop. Start matching",
            onClick = { onMenuItemClick(Constants.ProfileMenu.FIT_PREVIEW) }
        )

        ProfileMenuItem(
            icon = Icons.Default.Favorite,
            title = Constants.ProfileMenu.WISHLIST,
            onClick = { onMenuItemClick(Constants.ProfileMenu.WISHLIST) }
        )

        ProfileMenuItem(
            icon = Icons.Default.Assignment,
            title = Constants.ProfileMenu.RETURN_REFUND,
            onClick = { onMenuItemClick(Constants.ProfileMenu.RETURN_REFUND) }
        )

        ProfileMenuItem(
            icon = Icons.Default.Help,
            title = Constants.ProfileMenu.HELP_CENTER,
            onClick = { onMenuItemClick(Constants.ProfileMenu.HELP_CENTER) }
        )

        ProfileMenuItem(
            icon = Icons.Default.Settings,
            title = Constants.ProfileMenu.SETTINGS,
            onClick = { onMenuItemClick(Constants.ProfileMenu.SETTINGS) }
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
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = "Login",
            modifier = Modifier.size(64.dp),
            tint = Color.Gray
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
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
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
                tint = Color.Black,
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
                    color = Color.Black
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
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Navigate",
                tint = Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}