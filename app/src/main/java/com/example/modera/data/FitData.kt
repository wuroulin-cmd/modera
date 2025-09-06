package com.example.modera.data

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Product(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val brand: String = "",
    val category: String = "",
    val price: Double = 0.0,
    val imageUrls: List<String> = emptyList(),
    val sizes: List<String> = emptyList(),
    val colors: List<String> = emptyList(),
    val description: String = "",
    val fitRecommendations: Map<String, String> = emptyMap(), // body type -> recommended size
    @ServerTimestamp
    val createdAt: Date? = null
)

data class FitPrediction(
    val productId: String = "",
    val userBodyType: String = "",
    val userHeight: String = "",
    val userWeight: String = "",
    val recommendedSize: String = "",
    val confidenceScore: Double = 0.0, // 0.0 to 1.0
    val fitRating: String = "", // "Perfect Fit", "Runs Small", etc.
    val similarUsers: List<SimilarUser> = emptyList()
)

data class SimilarUser(
    val userId: String = "",
    val userName: String = "",
    val height: String = "",
    val weight: String = "",
    val bodyShape: String = "",
    val purchasedSize: String = "",
    val fitRating: String = "",
    val review: String = ""
)

data class CommunityTryOn(
    @DocumentId
    val id: String = "",
    val productId: String = "",
    val userId: String = "",
    val userName: String = "",
    val height: String = "",
    val weight: String = "",
    val bodyShape: String = "",
    val size: String = "",
    val rating: Int = 0,
    val comment: String = "",
    val imageUrls: List<String> = emptyList(),
    val likes: Int = 0,
    val isVerified: Boolean = false,
    @ServerTimestamp
    val timestamp: Date? = null
)
