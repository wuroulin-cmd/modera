package com.example.modera.domain

import androidx.compose.ui.graphics.Color

data class BodyTaggedReview(
    val id: String,
    val userId: String,
    val userName: String,
    val rating: Int,
    val title: String,
    val comment: String,
    val height: String? = null,
    val weight: String? = null,
    val bodyShape: String? = null,
    val age: String? = null,
    val purchasedSize: String,
    val fitRating: FitRating,
    val photos: List<String> = emptyList(),
    val isVerifiedPurchase: Boolean = false,
    val helpfulCount: Int = 0,
    val timestamp: String,
    val tags: List<String> = emptyList()
)

enum class FitRating { TOO_SMALL, SLIGHTLY_SMALL, PERFECT_FIT, SLIGHTLY_LARGE, TOO_LARGE }

data class ReviewFilters(
    val rating: Int? = null,
    val height: String? = null,
    val weight: String? = null,
    val bodyShape: String? = null,
    val size: String? = null,
    val fitRating: FitRating? = null,
    val hasPhotos: Boolean = false,
    val verifiedOnly: Boolean = false
) {
    fun hasActiveFilters(): Boolean {
        return rating != null || height != null || weight != null ||
                bodyShape != null || size != null || fitRating != null ||
                hasPhotos || verifiedOnly
    }
}

// Utility functions in the same file
fun getFitRatingText(fitRating: FitRating): String {
    return when (fitRating) {
        FitRating.TOO_SMALL -> "Too Small"
        FitRating.SLIGHTLY_SMALL -> "Runs Small"
        FitRating.PERFECT_FIT -> "Perfect Fit"
        FitRating.SLIGHTLY_LARGE -> "Runs Large"
        FitRating.TOO_LARGE -> "Too Large"
    }
}

fun ReviewFilters.hasActiveFilters(): Boolean {
    return rating != null || height != null || weight != null ||
            bodyShape != null || size != null || fitRating != null ||
            hasPhotos || verifiedOnly
}

fun getFitRatingColor(fitRating: FitRating): Color {
    return when (fitRating) {
        FitRating.TOO_SMALL, FitRating.TOO_LARGE -> Color.Red
        FitRating.SLIGHTLY_SMALL, FitRating.SLIGHTLY_LARGE -> Color(0xFFFF9800)
        FitRating.PERFECT_FIT -> Color(0xFF4CAF50)
    }
}