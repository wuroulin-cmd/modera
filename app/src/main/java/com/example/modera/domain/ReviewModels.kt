package com.example.modera.domain

import androidx.compose.ui.graphics.Color

// --- Fit Rating Enum ---
enum class FitRating {
    TOO_SMALL,
    SLIGHTLY_SMALL,
    PERFECT_FIT,
    SLIGHTLY_LARGE,
    TOO_LARGE
}

// --- Review Data Class ---
data class BodyTaggedReview(
    val id: String,
    val userId: String,
    val userName: String,
    val rating: Int,
    val title: String = "",
    val comment: String = "",
    val height: String? = null,
    val weight: String? = null,
    val bodyShape: String? = null,
    val age: String? = null,
    val purchasedSize: String,
    val fitRating: FitRating = FitRating.PERFECT_FIT,
    val photos: List<String> = emptyList(),
    val isVerifiedPurchase: Boolean = false,
    val helpfulCount: Int = 0,
    val timestamp: String,
    val tags: List<String> = emptyList()
)

// --- Filters ---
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
    fun hasActiveFilters(): Boolean =
        listOf(rating, height, weight, bodyShape, size, fitRating).any { it != null }
                || hasPhotos || verifiedOnly
}

// --- Utility Functions ---
fun getFitRatingText(fitRating: FitRating) = when (fitRating) {
    FitRating.TOO_SMALL -> "Too Small"
    FitRating.SLIGHTLY_SMALL -> "Runs Small"
    FitRating.PERFECT_FIT -> "Perfect Fit"
    FitRating.SLIGHTLY_LARGE -> "Runs Large"
    FitRating.TOO_LARGE -> "Too Large"
}

fun getFitRatingColor(fitRating: FitRating) = when (fitRating) {
    FitRating.TOO_SMALL, FitRating.TOO_LARGE -> Color.Red
    FitRating.SLIGHTLY_SMALL, FitRating.SLIGHTLY_LARGE -> Color(0xFFFF9800)
    FitRating.PERFECT_FIT -> Color(0xFF4CAF50)
}

// --- Conversion Functions ---
fun mapFitIntToEnum(fit: Int) = when (fit) {
    1 -> FitRating.TOO_SMALL
    2 -> FitRating.SLIGHTLY_SMALL
    3 -> FitRating.PERFECT_FIT
    4 -> FitRating.SLIGHTLY_LARGE
    5 -> FitRating.TOO_LARGE
    else -> FitRating.PERFECT_FIT
}

fun convertFitIntToRating(fit: Int) = when (fit) {
    1 -> 1
    2 -> 2
    3 -> 5
    4 -> 4
    5 -> 0
    else -> 3
}

// --- Form Data Class for Submitting Reviews ---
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
    val photos: List<String> = emptyList(),
    val isVerifiedPurchase: Boolean = false
)
