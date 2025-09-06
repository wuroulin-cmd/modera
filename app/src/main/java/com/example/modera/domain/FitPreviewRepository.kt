package com.example.modera.domain

import com.example.modera.data.FitPrediction
import com.example.modera.data.Product
import com.example.modera.data.User
import javax.inject.Inject

// Move CommunityTryOn to domain layer for better architecture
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

interface FitPreviewRepository {
    suspend fun getProduct(productId: String): Result<Product>

    suspend fun getFitPrediction(productId: String, userProfile: User): Result<FitPrediction>

    suspend fun getCommunityTryOns(productId: String): Result<List<CommunityTryOn>>

    suspend fun getCommunityTryOnsFiltered(
        productId: String,
        height: String?,
        bodyShape: String?
    ): Result<List<CommunityTryOn>>

    suspend fun likeTryOn(tryOnId: String, userId: String): Result<Unit>

    suspend fun uploadTryOn(tryOn: CommunityTryOn): Result<String>

    // Additional methods that might be useful
    suspend fun reportTryOn(tryOnId: String, userId: String, reason: String): Result<Unit>

    suspend fun getUserTryOns(userId: String): Result<List<CommunityTryOn>>
}

// You'll also need to update your UseCases to use the domain layer CommunityTryOn
class FitPreviewUseCases @Inject constructor(
    private val fitPreviewRepository: FitPreviewRepository,
    private val authUseCases: AuthenticationUseCases
) {

    suspend fun getProductDetails(productId: String): Result<Product> {
        return fitPreviewRepository.getProduct(productId)
    }

    suspend fun getFitPrediction(productId: String): Result<FitPrediction> {
        val currentUser = authUseCases.getCurrentUser()
            ?: return Result.failure(Exception("User not logged in"))

        return fitPreviewRepository.getFitPrediction(productId, currentUser)
    }

    suspend fun getCommunityTryOns(productId: String, filterBySimilar: Boolean = false): Result<List<CommunityTryOn>> {
        return if (filterBySimilar) {
            val currentUser = authUseCases.getCurrentUser()
            if (currentUser != null) {
                fitPreviewRepository.getCommunityTryOnsFiltered(
                    productId,
                    "${currentUser.height} cm",
                    currentUser.bodyShape
                )
            } else {
                fitPreviewRepository.getCommunityTryOns(productId)
            }
        } else {
            fitPreviewRepository.getCommunityTryOns(productId)
        }
    }

    suspend fun likeTryOn(tryOnId: String): Result<Unit> {
        val currentUser = authUseCases.getCurrentUser()
            ?: return Result.failure(Exception("User not logged in"))

        return fitPreviewRepository.likeTryOn(tryOnId, currentUser.id)
    }

    suspend fun uploadTryOn(
        productId: String,
        rating: Int,
        comment: String,
        size: String,
        imageUrls: List<String>
    ): Result<String> {
        val currentUser = authUseCases.getCurrentUser()
            ?: return Result.failure(Exception("User not logged in"))

        val tryOn = CommunityTryOn(
            productId = productId,
            userId = currentUser.id,
            userName = currentUser.name,
            userHeight = "${currentUser.height} cm",
            userWeight = "${currentUser.weight} kg",
            bodyShape = currentUser.bodyShape,
            sizePurchased = size,
            fitRating = rating,
            comment = comment,
            photos = imageUrls,
            timestamp = System.currentTimeMillis().toString()
        )

        return fitPreviewRepository.uploadTryOn(tryOn)
    }

    suspend fun reportTryOn(tryOnId: String, reason: String): Result<Unit> {
        val currentUser = authUseCases.getCurrentUser()
            ?: return Result.failure(Exception("User not logged in"))

        return fitPreviewRepository.reportTryOn(tryOnId, currentUser.id, reason)
    }
}

interface AuthenticationUseCases {
    suspend fun getCurrentUser(): User?
}