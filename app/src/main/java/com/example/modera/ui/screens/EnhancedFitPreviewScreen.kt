@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.modera.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.modera.data.CommunityTryOn
import com.example.modera.data.FitPrediction
import com.example.modera.data.Product
import com.example.modera.ui.viewmodels.FitPreviewViewModel
import kotlinx.coroutines.delay

@Composable
fun EnhancedFitPreviewScreen(
    productId: String,
    viewModel: FitPreviewViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onUploadTryOn: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableStateOf(FitPreviewTab.PREDICTION) }

    LaunchedEffect(productId) { viewModel.loadFitData(productId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        FitPreviewHeader(
            productName = uiState.product?.name ?: "Loading...",
            onNavigateBack = onNavigateBack
        )
val currentError = uiState.error
        when {
            uiState.isLoading && uiState.product == null -> LoadingState()
            uiState.error != null -> ErrorState(
                error = currentError!!,
                onRetry = { viewModel.retry(productId) },
                onDismiss = { viewModel.clearError() },
                retryCount = uiState.retryCount
            )
            else -> {
                TabRow(selectedTab = selectedTab, onTabSelected = { selectedTab = it })

                when (selectedTab) {
                    FitPreviewTab.PREDICTION -> FitPredictionContent(
                        product = uiState.product,
                        fitPrediction = uiState.fitPrediction,
                        onUploadTryOn = onUploadTryOn,
                        isLoading = uiState.isLoading,
                        isUploadingTryOn = uiState.isUploadingTryOn
                    )
                    FitPreviewTab.COMMUNITY -> CommunityTryOnsContent(
                        communityTryOns = uiState.communityTryOns,
                        isFilteredBySimilar = uiState.isFilteredBySimilar,
                        onFilterToggle = { filterBySimilar -> viewModel.toggleSimilarFilter(productId, filterBySimilar) },
                        onLikeTryOn = { tryOnId -> viewModel.likeTryOn(tryOnId) },
                        isTryOnBeingLiked = { tryOnId -> viewModel.isTryOnBeingLiked(tryOnId) },
                        isLoading = uiState.isLoading,
                        onUploadTryOn = onUploadTryOn
                    )
                }
            }
        }
    }

    LaunchedEffect(uiState.uploadSuccess) {
        if (uiState.uploadSuccess) {
            delay(2000)
            viewModel.clearUploadSuccess()
        }
    }
}

enum class FitPreviewTab(val title: String) {
    PREDICTION("Fit Prediction"),
    COMMUNITY("Community Try-Ons")
}

// Header
@Composable
private fun FitPreviewHeader(productName: String, onNavigateBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "←", fontSize = 24.sp, modifier = Modifier
                .clickable { onNavigateBack() }
                .padding(8.dp),
            color = Color.Black
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = "MODERA", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray, letterSpacing = 1.sp)
            Text(text = productName, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        }
    }
}

// Tab Row
@Composable
private fun TabRow(selectedTab: FitPreviewTab, onTabSelected: (FitPreviewTab) -> Unit) {
    val tabs = remember { FitPreviewTab.entries }
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tabs.forEach { tab ->
            TabButton(text = tab.title, isSelected = selectedTab == tab, onClick = remember { { onTabSelected(tab) } }, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun TabButton(text: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick, modifier = modifier.height(40.dp),
        colors = if (isSelected) ButtonDefaults.buttonColors(containerColor = Color.Black, contentColor = Color.White)
        else ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.Gray),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = if (isSelected) 2.dp else 0.dp),
        shape = RoundedCornerShape(20.dp)
    ) { Text(text = text, fontSize = 14.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) }
}

// Fit Prediction Content
@Composable
private fun FitPredictionContent(
    product: Product?, fitPrediction: FitPrediction?, onUploadTryOn: () -> Unit,
    isLoading: Boolean, isUploadingTryOn: Boolean
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        product?.let { ProductInfoCard(it) }
        when {
            fitPrediction != null -> FitPredictionCard(fitPrediction)
            isLoading -> FitPredictionLoadingCard()
            else -> FitPredictionEmptyCard()
        }
        ModelPreviewSection(fitPrediction)
        Button(
            onClick = onUploadTryOn,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            enabled = !isUploadingTryOn,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White,
                disabledContainerColor = Color.Gray,
                disabledContentColor = Color.White
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            if (isUploadingTryOn) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Uploading...", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            } else {
                Text(text = "📸 Upload Your Try-On", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ProductInfoCard(product: Product) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Product Image Placeholder
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Gray.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🖼️",
                    fontSize = 32.sp
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = product.brand,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = product.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "$${product.price}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
                Text(
                    text = "Available sizes: ${product.sizes.joinToString(", ")}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
private fun FitPredictionCard(fitPrediction: FitPrediction) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Your Fit Prediction",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            // Recommended Size
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Recommended Size:",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Text(
                    text = fitPrediction.recommendedSize,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            // Fit Rating
            Text(
                text = fitPrediction.fitRating,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )

            // Confidence Score
            LinearProgressIndicator(
                progress = { fitPrediction.confidenceScore.toFloat() },
                modifier = Modifier.fillMaxWidth(),
                color = Color.Black,
            )
            Text(
                text = "${(fitPrediction.confidenceScore * 100).toInt()}% confidence",
                fontSize = 12.sp,
                color = Color.Gray
            )

            // User Info
            val userInfoText = remember(fitPrediction.userHeight, fitPrediction.userWeight, fitPrediction.userBodyType) {
                buildString {
                    append("Based on: ")
                    val parts = mutableListOf<String>()
                    if (fitPrediction.userHeight.isNotBlank()) parts.add(fitPrediction.userHeight)
                    if (fitPrediction.userWeight.isNotBlank()) parts.add(fitPrediction.userWeight)
                    if (fitPrediction.userBodyType.isNotBlank()) parts.add(fitPrediction.userBodyType)
                    append(parts.joinToString(" • "))
                    if (parts.isEmpty()) append("your profile")
                }
            }

            Text(
                text = userInfoText,
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FitPredictionLoadingCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = Color.Black,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun FitPredictionEmptyCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "🧠",
                fontSize = 48.sp
            )
            Text(
                text = "Complete your profile to get fit predictions",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ModelPreviewSection(fitPrediction: FitPrediction?) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Model Preview",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )

        // Model Image Placeholder
        Card(
            modifier = Modifier
                .width(160.dp)
                .height(220.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Gray.copy(alpha = 0.1f)
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "👤",
                        fontSize = 48.sp
                    )
                    Text(
                        text = "Model Preview",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // User measurements
        if (fitPrediction != null) {
            val measurementText = remember(fitPrediction.userHeight, fitPrediction.userWeight, fitPrediction.userBodyType) {
                buildString {
                    if (fitPrediction.userHeight.isNotBlank()) append(fitPrediction.userHeight)
                    if (fitPrediction.userWeight.isNotBlank()) {
                        if (isNotEmpty()) append(" / ")
                        append(fitPrediction.userWeight)
                    }
                    if (fitPrediction.userBodyType.isNotBlank()) {
                        if (isNotEmpty()) append(" / ")
                        append(fitPrediction.userBodyType)
                    }
                }
            }

            if (measurementText.isNotEmpty()) {
                Text(
                    text = measurementText,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun CommunityTryOnsContent(
    communityTryOns: List<CommunityTryOn>,
    isFilteredBySimilar: Boolean,
    onFilterToggle: (Boolean) -> Unit,
    onLikeTryOn: (String) -> Unit,
    isTryOnBeingLiked: (String) -> Boolean,
    isLoading: Boolean,
    onUploadTryOn: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        // Filter Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Community Try-Ons (${communityTryOns.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Similar to me",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Switch(
                    checked = isFilteredBySimilar,
                    onCheckedChange = onFilterToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color.Black,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color.Gray
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Try-Ons List
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Color.Black,
                    modifier = Modifier.padding(32.dp)
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(
                    items = communityTryOns,
                    key = { it.id }
                ) { tryOn ->
                    CommunityTryOnCard(
                        tryOn = tryOn,
                        onLike = { onLikeTryOn(tryOn.id) },
                        isLiking = isTryOnBeingLiked(tryOn.id)
                    )
                }

                if (communityTryOns.isEmpty()) {
                    item {
                        EmptyTryOnsState(
                            filterByBodyType = isFilteredBySimilar,
                            onUploadTryOn = onUploadTryOn
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunityTryOnCard(
    tryOn: CommunityTryOn,
    onLike: () -> Unit,
    isLiking: Boolean
) {
    val userInitial = remember(tryOn.userName) {
        tryOn.userName.firstOrNull()?.toString()?.uppercase() ?: "?"
    }

    val userStats = remember(tryOn.userHeight, tryOn.userWeight, tryOn.bodyShape) {
        buildString {
            if (!tryOn.userHeight.isNullOrBlank()) append(tryOn.userHeight)
            if (!tryOn.userWeight.isNullOrBlank()) {
                if (isNotEmpty()) append(" • ")
                append(tryOn.userWeight)
            }
            if (!tryOn.bodyShape.isNullOrBlank()) {
                if (isNotEmpty()) append(" • ")
                append(tryOn.bodyShape)
            }
            if (isEmpty()) append("No measurements provided")
        }
    }

    val ratingStars = remember(tryOn.fitRating) {
        "⭐".repeat(tryOn.fitRating.coerceIn(0, 5))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // User Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // User Avatar
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userInitial,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = tryOn.userName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Black
                            )
                            if (tryOn.isVerifiedPurchase) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "✅",
                                    fontSize = 16.sp
                                )
                            }
                        }

                        Text(
                            text = userStats,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                // Like button
                Text(
                    text = if (isLiking) "⏳" else "❤️",
                    fontSize = 20.sp,
                    modifier = Modifier
                        .clickable { if (!isLiking) onLike() }
                        .padding(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Try-on images placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Gray.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🖼️",
                    fontSize = 48.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Review content
            Text(
                text = "Size: ${tryOn.sizePurchased} • Rating: $ratingStars",
                fontSize = 12.sp,
                color = Color.Gray
            )

            if (tryOn.comment.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tryOn.comment,
                    fontSize = 14.sp,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Like count
            Text(
                text = "${tryOn.likes} likes",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun ErrorState(
    error: FitPreviewViewModel.AppError,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    retryCount: Int = 0
) {
    val (emoji, title) = when (error) {
        is FitPreviewViewModel.AppError.NetworkError -> "📶" to "Connection Problem"
        is FitPreviewViewModel.AppError.AuthError -> "🔒" to "Authentication Required"
        is FitPreviewViewModel.AppError.NotFoundError -> "🔍" to "Content Not Found"
        is FitPreviewViewModel.AppError.ValidationError -> "⚠️" to "Validation Error"
        else -> "❌" to "Something went wrong"
    }


    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3F3)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = emoji,
                fontSize = 48.sp
            )

            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center
            )

            Text(
                text = error.message,
                fontSize = 14.sp,
                color = Color(0xFF666666),
                textAlign = TextAlign.Center
            )

            if (retryCount > 0) {
                Text(
                    text = "Retry attempt: $retryCount",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.Gray
                    )
                ) {
                    Text("Dismiss")
                }

                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White
                    )
                ) {
                    Text("🔄 Retry")
                }
            }
        }
    }
}

@Composable
private fun LoadingState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ShimmerCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
        )

        ShimmerCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShimmerBox(
                modifier = Modifier
                    .width(160.dp)
                    .height(220.dp)
            )
            ShimmerBox(
                modifier = Modifier
                    .width(120.dp)
                    .height(16.dp)
            )
        }
    }
}

@Composable
private fun ShimmerCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shimmerEffect()
        )
    }
}

@Composable
private fun ShimmerBox(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .shimmerEffect()
    )
}

fun Modifier.shimmerEffect(): Modifier = composed {
    var size by remember { mutableStateOf(IntSize.Zero) }
    val transition = rememberInfiniteTransition(label = "shimmer")
    val startOffsetX by transition.animateFloat(
        initialValue = -2 * size.width.toFloat(),
        targetValue = 2 * size.width.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1000)
        ),
        label = "shimmer"
    )

    background(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFE0E0E0),
                Color(0xFFF5F5F5),
                Color(0xFFE0E0E0),
            ),
            start = Offset(startOffsetX, 0f),
            end = Offset(startOffsetX + size.width.toFloat(), size.height.toFloat())
        )
    ).onGloballyPositioned { size = it.size }
}

@Composable
private fun EmptyTryOnsState(
    filterByBodyType: Boolean,
    onUploadTryOn: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (filterByBodyType) "🔍" else "📷",
            fontSize = 64.sp
        )

        Text(
            text = if (filterByBodyType) {
                "No similar body types found"
            } else {
                "No community try-ons yet"
            },
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            textAlign = TextAlign.Center
        )

        Text(
            text = if (filterByBodyType) {
                "Try turning off the 'Similar to me' filter to see all try-ons"
            } else {
                "Be the first to share your try-on experience!"
            },
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        if (!filterByBodyType) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onUploadTryOn,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.Black
                ),
                border = BorderStroke(1.dp, Color.Black)
            ) {
                Text("📸 Share Your Try-On")
            }
        }
    }
}