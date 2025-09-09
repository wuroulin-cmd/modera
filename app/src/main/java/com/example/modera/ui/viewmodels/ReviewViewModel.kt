package com.example.modera.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.modera.domain.BodyTaggedReview
import com.example.modera.domain.FitPreviewUseCases
import com.example.modera.domain.ReviewFilters
import com.example.modera.domain.convertFitIntToRating
import com.example.modera.domain.mapFitIntToEnum
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReviewViewModel @Inject constructor(
    private val fitPreviewUseCases: FitPreviewUseCases
) : ViewModel() {

    // --- UI State ---
    data class ReviewUiState(
        val isLoading: Boolean = false,
        val reviews: List<BodyTaggedReview> = emptyList(),
        val filteredReviews: List<BodyTaggedReview> = emptyList(),
        val filters: ReviewFilters = ReviewFilters(),
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    // --- Load Reviews ---
    fun loadReviews(productId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val reviewsList = fitPreviewUseCases.getCommunityTryOns(productId)
                .getOrElse { emptyList() }
                .map { tryOn ->
                    BodyTaggedReview(
                        id = tryOn.id,
                        userId = tryOn.userId,
                        userName = tryOn.userName,
                        rating = convertFitIntToRating(tryOn.fitRating),
                        title = "",
                        comment = tryOn.comment,
                        height = tryOn.userHeight,
                        weight = tryOn.userWeight,
                        bodyShape = tryOn.bodyShape,
                        purchasedSize = tryOn.sizePurchased,
                        fitRating = mapFitIntToEnum(tryOn.fitRating),
                        photos = tryOn.photos.ifEmpty { emptyList() },
                        isVerifiedPurchase = tryOn.isVerifiedPurchase,
                        helpfulCount = 0,
                        timestamp = tryOn.timestamp,
                        tags = emptyList()
                    )
                }

            _uiState.update { state ->
                state.copy(
                    reviews = reviewsList,
                    filteredReviews = applyFilters(reviewsList, state.filters),
                    isLoading = false
                )
            }
        }
    }

    // --- Update Filters ---
    fun updateFilters(newFilters: ReviewFilters) {
        _uiState.update {
            it.copy(
                filters = newFilters,
                filteredReviews = applyFilters(it.reviews, newFilters)
            )
        }
    }

    // --- Mark Review Helpful ---
    fun markReviewHelpful(reviewId: String) {
        _uiState.update { state ->
            val updatedReviews = state.reviews.map { review ->
                if (review.id == reviewId) review.copy(helpfulCount = review.helpfulCount + 1)
                else review
            }
            state.copy(
                reviews = updatedReviews,
                filteredReviews = applyFilters(updatedReviews, state.filters)
            )
        }
    }

    // --- Report Review ---
    fun reportReview(reviewId: String) {
        println("Reported review $reviewId")
        // Can later integrate backend call
    }

    // --- Filtering Logic ---
    private fun applyFilters(reviews: List<BodyTaggedReview>, filters: ReviewFilters) =
        reviews.filter { review ->
            (filters.rating == null || review.rating >= filters.rating) &&
                    (filters.height == null || review.height == filters.height) &&
                    (filters.weight == null || review.weight == filters.weight) &&
                    (filters.bodyShape == null || review.bodyShape == filters.bodyShape) &&
                    (filters.size == null || review.purchasedSize == filters.size) &&
                    (filters.fitRating == null || review.fitRating == filters.fitRating) &&
                    (!filters.hasPhotos || review.photos.isNotEmpty()) &&
                    (!filters.verifiedOnly || review.isVerifiedPurchase)
        }
}