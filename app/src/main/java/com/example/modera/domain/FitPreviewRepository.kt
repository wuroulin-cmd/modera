package com.example.modera.domain

import com.example.modera.data.CommunityTryOn
import com.example.modera.data.FitPrediction
import com.example.modera.data.Product
import com.example.modera.data.User

interface FitPreviewRepository {
    suspend fun getProductDetails(productId: String): Result<Product>
    suspend fun getFitPrediction(productId: String, userProfile: User): Result<FitPrediction>
    suspend fun getCommunityTryOns(productId: String): Result<List<CommunityTryOn>>
    suspend fun getCommunityTryOnsFiltered(
        productId: String,
        height: String?,
        bodyShape: String?
    ): Result<List<CommunityTryOn>>
    suspend fun likeTryOn(tryOnId: String, userId: String): Result<Unit>
    suspend fun uploadTryOn(tryOn: CommunityTryOn): Result<String>
    suspend fun reportTryOn(tryOnId: String, userId: String, reason: String): Result<Unit>
    suspend fun getUserTryOns(userId: String): Result<List<CommunityTryOn>>
}
