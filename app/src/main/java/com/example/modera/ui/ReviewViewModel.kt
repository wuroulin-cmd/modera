package com.example.modera.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.modera.domain.BodyTaggedReview
import com.example.modera.domain.ReviewFilters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.modera.domain.FitRating
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject

@HiltViewModel
class ReviewViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    init {
        loadSampleReviews()
    }

    private fun loadSampleReviews() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Simulate network delay
            kotlinx.coroutines.delay(1000)

            _uiState.update {
                it.copy(
                    reviews = sampleReviews,
                    filteredReviews = applyFilters(sampleReviews, it.filters),
                    isLoading = false
                )
            }
        }
    }

    fun updateFilters(filters: ReviewFilters) {
        _uiState.update {
            it.copy(
                filters = filters,
                filteredReviews = applyFilters(it.reviews, filters)
            )
        }
    }

    private fun applyFilters(reviews: List<BodyTaggedReview>, filters: ReviewFilters): List<BodyTaggedReview> {
        return reviews.filter { review ->
            (filters.rating == null || review.rating == filters.rating) &&
                    (filters.height == null || review.height == filters.height) &&
                    (filters.weight == null || review.weight == filters.weight) &&
                    (filters.bodyShape == null || review.bodyShape == filters.bodyShape) &&
                    (filters.size == null || review.purchasedSize == filters.size) &&
                    (filters.fitRating == null || review.fitRating == filters.fitRating) &&
                    (!filters.hasPhotos || review.photos.isNotEmpty()) &&
                    (!filters.verifiedOnly || review.isVerifiedPurchase)
        }
    }

    fun markReviewHelpful(reviewId: String) {
        // Simple implementation
        _uiState.update { state ->
            val updatedReviews = state.reviews.map { review ->
                if (review.id == reviewId) {
                    review.copy(helpfulCount = review.helpfulCount + 1)
                } else {
                    review
                }
            }
            state.copy(
                reviews = updatedReviews,
                filteredReviews = applyFilters(updatedReviews, state.filters)
            )
        }
    }

    fun reportReview(reviewId: String) {
        // Simple implementation
        println("Review $reviewId reported")
    }

    fun ReviewFilters.hasActiveFilters(): Boolean {
        return rating != null || height != null || weight != null ||
                bodyShape != null || size != null || fitRating != null ||
                hasPhotos || verifiedOnly
    }
}

data class ReviewUiState(
    val reviews: List<BodyTaggedReview> = emptyList(),
    val filteredReviews: List<BodyTaggedReview> = emptyList(),
    val filters: ReviewFilters = ReviewFilters(),
    val isLoading: Boolean = false,
    val error: String? = null
)

// Sample data in the same file for simplicity
private val sampleReviews = listOf(
    BodyTaggedReview(
        id = "1", userName = "Sarah K.", rating = 5,
        title = "Perfect fit!", comment = "This dress fits perfectly...",
        height = "160 cm", weight = "50 kg", bodyShape = "Apple",
        purchasedSize = "M", fitRating = FitRating.PERFECT_FIT,
        isVerifiedPurchase = true, helpfulCount = 24, timestamp = "2 weeks ago",
        tags = listOf("comfortable", "true-to-size")
    ),
    BodyTaggedReview(
        id = "2", userName = "Emma L.", rating = 4,
        title = "Great dress!", comment = "Beautiful dress but runs small...",
        height = "165 cm", weight = "55 kg", bodyShape = "Hourglass",
        purchasedSize = "M", fitRating = FitRating.SLIGHTLY_SMALL,
        isVerifiedPurchase = true, helpfulCount = 18, timestamp = "1 week ago",
        tags = listOf("size-up")
    )
)