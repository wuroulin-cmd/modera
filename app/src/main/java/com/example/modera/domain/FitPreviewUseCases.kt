package com.example.modera.domain

import javax.inject.Inject
import com.example.modera.data.*

class FitPreviewUseCases @Inject constructor(
    private val fitPreviewRepository: FitPreviewRepository,
    private val authUseCases: AuthenticationUseCases
) {

    suspend fun getProductDetails(productId: String): Result<Product> {
        return fitPreviewRepository.getProductDetails(productId)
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
            sizePurchased = size,      // ✅ matches your data class
            fitRating = rating,        // ✅ matches your data class
            comment = comment,
            photos = imageUrls,        // ✅ matches your data class
            isVerifiedPurchase = false // ✅ matches your data class
        )

        return fitPreviewRepository.uploadTryOn(tryOn)
    }


    suspend fun reportTryOn(tryOnId: String, reason: String): Result<Unit> {
        val currentUser = authUseCases.getCurrentUser()
            ?: return Result.failure(Exception("User not logged in"))

        return fitPreviewRepository.reportTryOn(tryOnId, currentUser.id, reason)
    }
}
