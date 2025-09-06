package com.example.modera.domain

import com.example.modera.data.Product
import com.example.modera.data.FitPrediction
import com.example.modera.ui.CommunityTryOn
import javax.inject.Inject

// You'll need these data classes if they don't exist
data class User(
    val id: String,
    val name: String,
    val height: Int,
    val weight: Int,
    val bodyShape: String
)

// Updated CommunityTryOn to match what's needed
data class CommunityTryOn(
    val id: String = "",
    val productId: String,
    val userId: String,
    val userName: String,
    val height: String?,
    val weight: String?,
    val bodyShape: String?,
    val size: String,
    val rating: Int,
    val comment: String = "",
    val imageUrls: List<String>,
    val likes: Int = 0,
    val timestamp: String = "",
    val isVerified: Boolean = false
)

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
            height = "${currentUser.height} cm",
            weight = "${currentUser.weight} kg",
            bodyShape = currentUser.bodyShape,
            size = size,
            rating = rating,
            comment = comment,
            imageUrls = imageUrls
        )

        return fitPreviewRepository.uploadTryOn(tryOn)
    }
}

// You'll also need these interfaces/classes:

interface FitPreviewRepository {
    suspend fun getProduct(productId: String): Result<Product>
    suspend fun getFitPrediction(productId: String, user: User): Result<FitPrediction>
    suspend fun getCommunityTryOns(productId: String): Result<List<CommunityTryOn>>
    suspend fun getCommunityTryOnsFiltered(
        productId: String,
        height: String,
        bodyShape: String
    ): Result<List<CommunityTryOn>>
    suspend fun likeTryOn(tryOnId: String, userId: String): Result<Unit>
    suspend fun uploadTryOn(tryOn: CommunityTryOn): Result<String>
}

interface AuthenticationUseCases {
    suspend fun getCurrentUser(): User?
}