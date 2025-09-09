package com.example.modera.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.modera.domain.BodyTaggedReview
import com.example.modera.ui.viewmodels.ReviewViewModel

@Composable
fun ReviewScreen(
    productId: String,
    viewModel: ReviewViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onNavigateToBodyTagged: () -> Unit,
    onReviewSubmitted: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(productId) {
        viewModel.loadReviews(productId)
    }

    if (uiState.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.filteredReviews) { review ->
                ReviewCard(
                    review = review,
                    onHelpfulClicked = { viewModel.markReviewHelpful(review.id) }
                )
            }
        }
    }
}

@Composable
fun ReviewCard(
    review: BodyTaggedReview,
    onHelpfulClicked: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = review.userName, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = review.comment)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Rating: ${review.rating}")
                Text(
                    text = "Helpful: ${review.helpfulCount}",
                    modifier = Modifier.clickable { onHelpfulClicked() }
                )
            }
        }
    }
}
