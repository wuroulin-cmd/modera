@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.modera.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.modera.domain.BodyTaggedReview
import com.example.modera.domain.ReviewFilters
import com.example.modera.domain.getFitRatingText
import com.example.modera.domain.getFitRatingColor
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.foundation.BorderStroke
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.modera.ui.ReviewViewModel
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Edit

@Composable
fun BodyTaggedReviewScreen(
    productId: String,
    viewModel: ReviewViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onWriteReview: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showFilters by remember { mutableStateOf(false) }

    val filteredReviews = uiState.filteredReviews
    val filters = uiState.filters

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "MODERA",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                letterSpacing = 1.sp
            )
        }

        // Reviews Header with Filters
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Reviews & Fit Info",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Text(
                    text = "${filteredReviews.size} reviews",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { showFilters = true },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Filter",
                        tint = Color.Black
                    )
                }

                Button(
                    onClick = onWriteReview,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.height(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Write",
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Active Filters Display - FIXED: Use filters.hasActiveFilters()
        if (filters.hasActiveFilters()) {
            ActiveFiltersRow(
                filters = filters,
                onClearAll = { viewModel.updateFilters(ReviewFilters()) }

            )
        }

        // Reviews List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(filteredReviews) { review ->
                BodyTaggedReviewCard(
                    review = review,
                    onMarkHelpful = { viewModel.markReviewHelpful(review.id) },
                    onReportReview = { viewModel.reportReview(review.id) }
                )
            }

            if (filteredReviews.isEmpty()) {
                item {
                    EmptyReviewsState(
                        hasFilters = filters.hasActiveFilters(), // FIXED
                        onClearFilters = { viewModel.updateFilters(ReviewFilters()) } // FIXED
                    )
                }
            }
        }
    }

    // Filter Dialog - CORRECTLY PLACED
    if (showFilters) {
        ReviewFilterDialog(
            filters = uiState.filters,
            onFiltersChanged = { viewModel.updateFilters(it) },
            onDismiss = { showFilters = false }
        )
    }
}

@Composable
private fun BodyTaggedReviewCard(
    review: BodyTaggedReview,
    onMarkHelpful: () -> Unit,
    onReportReview: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // User Info Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.Gray.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = review.userName.first().toString(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = review.userName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Black
                            )

                            if (review.isVerifiedPurchase) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "✓ Verified",
                                    fontSize = 10.sp,
                                    color = Color(0xFF4CAF50),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Text(
                            text = review.timestamp,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                // Rating
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(5) { index ->
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (index < review.rating) Color(0xFFFFC107) else Color.Gray.copy(alpha = 0.3f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Body Measurements Tags
            if (review.height != null || review.weight != null || review.bodyShape != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    review.height?.let { height ->
                        BodyInfoChip(text = height)
                    }
                    review.weight?.let { weight ->
                        BodyInfoChip(text = weight)
                    }
                    review.bodyShape?.let { bodyShape ->
                        BodyInfoChip(text = bodyShape)
                    }
                }
            }

            // Size and Fit Info
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Column {
                    Text(
                        text = "Size Purchased",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = review.purchasedSize,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                }

                Column {
                    Text(
                        text = "Fit",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = getFitRatingText(review.fitRating),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = getFitRatingColor(review.fitRating)
                    )
                }
            }

            // Review Title and Comment
            Text(
                text = review.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = review.comment,
                fontSize = 14.sp,
                color = Color.Black,
                lineHeight = 20.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Tags
            if (review.tags.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    review.tags.take(3).forEach { tag ->
                        TagChip(text = tag)
                    }
                }
            }

            // Photos
            if (review.photos.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    review.photos.take(3).forEach { _ ->
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Gray.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = Color.Gray.copy(alpha = 0.2f))

            // Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onMarkHelpful() }
                ) {
                    Icon(
                        imageVector = Icons.Default.ThumbUp,
                        contentDescription = "Helpful",
                        tint = Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = "Helpful (${review.helpfulCount})",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                TextButton(
                    onClick = onReportReview,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color.Gray
                    )
                ) {
                    Text(
                        text = "Report",
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun BodyInfoChip(text: String) {
    Surface(
        color = Color(0xFFF5F5F5),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            color = Color.Black,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun TagChip(text: String) {
    Surface(
        color = Color.Black,
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}


@Composable
private fun ActiveFiltersRow(
    filters: ReviewFilters,
    onClearAll: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Active filters:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Gray
            )

            // Show active filters
            if (filters.rating != null) {
                FilterChip(text = "${filters.rating} stars", onClick = {
                    onClearFilter(filters.copy(rating = null))
                })
            }
            if (filters.height != null) {
                FilterChip(text = filters.height, onClick = {
                    onClearFilter(filters.copy(height = null))
                })
            }
            if (filters.bodyShape != null) {
                FilterChip(text = filters.bodyShape, onClick = {
                    onClearFilter(filters.copy(bodyShape = null))
                })
            }
            if (filters.fitRating != null) {
                FilterChip(text = getFitRatingText(filters.fitRating), onClick = {
                    onClearFilter(filters.copy(fitRating = null))
                })
            }
            if (filters.hasPhotos) {
                FilterChip(text = "With photos", onClick = {
                    onClearFilter(filters.copy(hasPhotos = false))
                })
            }
        }

        // Clear all button
        TextButton(
            onClick = onClearAll,
            modifier = Modifier.padding(start = 8.dp)
        ) {
            Text(
                text = "Clear all",
                fontSize = 12.sp,
                color = Color.Black
            )
        }
    }
}

@Composable
private fun FilterChip(
    text: String,
    onClick: () -> Unit
) {
    Surface(
        color = Color.Black,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = text,
                fontSize = 11.sp,
                color = Color.White,
                modifier = Modifier.padding(end = 4.dp)
            )
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove",
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
private fun ReviewFilterDialog(
    filters: ReviewFilters,
    onFiltersChanged: (ReviewFilters) -> Unit,
    onDismiss: () -> Unit
) {
    var currentFilters by remember { mutableStateOf(filters) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filter Reviews",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Rating Filter
                Text(
                    text = "Rating",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    listOf(1, 2, 3, 4, 5).forEach { rating ->
                        SimpleFilterChip(
                            selected = currentFilters.rating == rating,
                            onClick = {
                                currentFilters = currentFilters.copy(
                                    rating = if (currentFilters.rating == rating) null else rating
                                )
                            },
                            text = "$rating+"
                        )
                    }
                }

                // Body Shape Filter
                Text(
                    text = "Body Shape",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    listOf("Apple", "Pear", "Hourglass", "Rectangle").forEach { shape ->
                        SimpleFilterChip(
                            selected = currentFilters.bodyShape == shape,
                            onClick = {
                                currentFilters = currentFilters.copy(
                                    bodyShape = if (currentFilters.bodyShape == shape) null else shape
                                )
                            },
                            text = shape
                        )
                    }
                }

                // Additional Filters
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Only with photos",
                            fontSize = 14.sp,
                            color = Color.Black
                        )
                        Switch(
                            checked = currentFilters.hasPhotos,
                            onCheckedChange = { currentFilters = currentFilters.copy(hasPhotos = it) }
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Verified only",
                            fontSize = 14.sp,
                            color = Color.Black
                        )
                        Switch(
                            checked = currentFilters.verifiedOnly,
                            onCheckedChange = { currentFilters = currentFilters.copy(verifiedOnly = it) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.Gray
                        )
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            onFiltersChanged(currentFilters)
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Apply Filters")
                    }
                }
            }
        }
    }
}

@Composable
private fun SimpleFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    text: String
) {
    Surface(
        color = if (selected) Color.Black else Color.Transparent,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .clickable { onClick() }
            .border(
                width = 1.dp,
                color = if (selected) Color.Black else Color.Gray,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Text(
            text = text,
            color = if (selected) Color.White else Color.Black,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
@Composable
private fun EmptyReviewsState(
    hasFilters: Boolean,
    onClearFilters: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Star, // Changed from RateReview to Star
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.size(48.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (hasFilters) "No reviews match your filters" else "No reviews yet",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            textAlign = TextAlign.Center
        )

        if (hasFilters) {
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onClearFilters) {
                Text("Clear filters")
            }
        }
    }
}