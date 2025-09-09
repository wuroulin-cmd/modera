package com.example.modera.data

data class CommunityTryOn(
    val id: String = "",
    val productId: String,
    val userId: String,
    val userName: String,
    val userHeight: String?,
    val userWeight: String?,
    val bodyShape: String?,
    val sizePurchased: String,
    val fitRating: Int,
    val comment: String = "",
    val photos: List<String> = emptyList(),
    val likes: Int = 0,
    val timestamp: String = "",
    val isVerifiedPurchase: Boolean = false
)