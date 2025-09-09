package com.example.modera.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.modera.data.User
import com.example.modera.domain.BodyTaggedReview
import com.example.modera.domain.FitRating
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// --- UI State for Reviews + Form ---
data class ReviewUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    val reviews: List<BodyTaggedReview> = emptyList(),
    val filteredReviews: List<BodyTaggedReview> = emptyList(),
    val user: User? = null
)

data class ReviewFormData(
    val rating: Int = 0,
    val title: String = "",
    val comment: String = "",
    val height: String = "",
    val weight: String = "",
    val bodyShape: String = "",
    val age: String = "",
    val purchasedSize: String = "",
    val fitRating: FitRating = FitRating.PERFECT_FIT,
    val includeBodyData: Boolean = false,
    val tags: List<String> = emptyList(),
    val photos: List<String> = emptyList()
)

class WriteReviewViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    private val _formData = MutableStateFlow(ReviewFormData())
    val formData: StateFlow<ReviewFormData> = _formData.asStateFlow()

    // --- Update form data ---
    fun updateFormData(update: ReviewFormData.() -> ReviewFormData) {
        _formData.value = _formData.value.update()
    }

    // --- Submit review ---
    fun submitReview(productId: String) {
        val data = _formData.value
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                // simulate API call
                delay(1000)

                // Add new review locally
                val newReview = BodyTaggedReview(
                    id = System.currentTimeMillis().toString(),
                    userId = _uiState.value.user?.id ?: "u-temp",
                    userName = _uiState.value.user?.name ?: "Guest",
                    rating = data.rating,
                    title = data.title,
                    comment = data.comment,
                    purchasedSize = data.purchasedSize,
                    fitRating = data.fitRating,
                    height = data.height,
                    weight = data.weight,
                    bodyShape = data.bodyShape,
                    tags = data.tags,
                    photos = data.photos,
                    helpfulCount = 0,
                    isVerifiedPurchase = true,
                    timestamp = "Just now"
                )

                val updatedReviews = _uiState.value.reviews + newReview

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSuccess = true,
                    reviews = updatedReviews,
                    filteredReviews = updatedReviews
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    // --- Clear error ---
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    // --- Load reviews (simulate API) ---
    fun loadReviews(productId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                delay(1000) // simulate API
                val mockReviews = listOf(
                    BodyTaggedReview(
                        id = "1",
                        userId = "u1",
                        userName = "Alice",
                        rating = 4,
                        comment = "Pretty good",
                        helpfulCount = 10,
                        purchasedSize = "M",
                        fitRating = FitRating.PERFECT_FIT,
                        height = "165cm",
                        weight = "55kg",
                        bodyShape = "Pear",
                        isVerifiedPurchase = true,
                        timestamp = "2 days ago"
                    ),
                    BodyTaggedReview(
                        id = "2",
                        userId = "u2",
                        userName = "Bob",
                        rating = 5,
                        comment = "Great product!",
                        helpfulCount = 20,
                        purchasedSize = "L",
                        fitRating = FitRating.SLIGHTLY_SMALL,
                        height = "180cm",
                        weight = "75kg",
                        bodyShape = "Rectangle",
                        isVerifiedPurchase = false,
                        timestamp = "1 week ago"
                    )
                )
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    reviews = mockReviews,
                    filteredReviews = mockReviews
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    // --- Mark review as helpful ---
    fun markReviewHelpful(reviewId: String) {
        val updated = _uiState.value.reviews.map {
            if (it.id == reviewId) it.copy(helpfulCount = it.helpfulCount + 1) else it
        }
        _uiState.value = _uiState.value.copy(
            reviews = updated,
            filteredReviews = updated
        )
    }
}
