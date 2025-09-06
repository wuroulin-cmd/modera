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
class ReviewViewModel @Inject constructor(
    // Add review use cases when implemented
) : ViewModel() {

    data class ReviewUiState(
        val isLoading: Boolean = false,
        val reviews: List<BodyTaggedReview> = emptyList(),
        val filteredReviews: List<BodyTaggedReview> = emptyList(),
        val filters: ReviewFilters = ReviewFilters(),
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    fun updateFilters(newFilters: ReviewFilters) {
        _uiState.update {
            val filtered = applyFilters(_uiState.value.reviews, newFilters)
            it.copy(
                filters = newFilters,
                filteredReviews = filtered
            )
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


    private fun applyFilters(reviews: List<BodyTaggedReview>, filters: ReviewFilters): List<BodyTaggedReview> {
        return reviews.filter { review ->
            (filters.rating == null || review.rating >= filters.rating) &&
                    (filters.height == null || review.height == filters.height) &&
                    (filters.bodyShape == null || review.bodyShape == filters.bodyShape) &&
                    (filters.fitRating == null || review.fitRating == filters.fitRating) &&
                    (!filters.hasPhotos || review.photos.isNotEmpty()) &&
                    (!filters.verifiedOnly || review.isVerifiedPurchase)
        }
    }
}
