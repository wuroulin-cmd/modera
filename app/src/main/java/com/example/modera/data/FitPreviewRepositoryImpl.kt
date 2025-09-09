package com.example.modera.data

import com.example.modera.domain.FitPreviewRepository
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FitPreviewRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : FitPreviewRepository {

    override suspend fun getProductDetails(productId: String): Result<Product> {
        return try {
            val document = firestore.collection("products")
                .document(productId)
                .get()
                .await()

            if (document.exists()) {
                val product = document.toObject(Product::class.java)
                if (product != null) Result.success(product)
                else Result.failure(Exception("Product data is null"))
            } else {
                Result.failure(Exception("Product not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    override suspend fun getFitPrediction(productId: String, userProfile: User): Result<FitPrediction> {
        return try {
            val similarUsers = getSimilarUsers(productId, userProfile)
            val prediction = calculateFitPrediction(productId, userProfile, similarUsers)
            Result.success(prediction)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCommunityTryOns(productId: String): Result<List<CommunityTryOn>> {
        return try {
            val documents = firestore.collection("community_try_ons")
                .whereEqualTo("productId", productId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .await()
            val tryOns = documents.toObjects(CommunityTryOn::class.java)
            Result.success(tryOns)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCommunityTryOnsFiltered(
        productId: String,
        height: String?,
        bodyShape: String?
    ): Result<List<CommunityTryOn>> {
        return try {
            var query: Query = firestore.collection("community_try_ons")
                .whereEqualTo("productId", productId)

            height?.let { query = query.whereEqualTo("userHeight", it) }
            bodyShape?.let { query = query.whereEqualTo("bodyShape", it) }

            query = query.orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(25)

            val documents = query.get().await()
            val tryOns = documents.toObjects(CommunityTryOn::class.java)
            Result.success(tryOns)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun likeTryOn(tryOnId: String, userId: String): Result<Unit> {
        return try {
            firestore.runTransaction { transaction ->
                val tryOnRef = firestore.collection("community_try_ons").document(tryOnId)
                val tryOnDoc = transaction.get(tryOnRef)

                if (tryOnDoc.exists()) {
                    val currentLikes = tryOnDoc.getLong("likes") ?: 0
                    transaction.update(tryOnRef, "likes", currentLikes + 1)

                    val likeRef = firestore.collection("try_on_likes")
                        .document("${tryOnId}_$userId")
                    transaction.set(
                        likeRef,
                        mapOf(
                            "tryOnId" to tryOnId,
                            "userId" to userId,
                            "timestamp" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun uploadTryOn(tryOn: CommunityTryOn): Result<String> {
        return try {
            val document = firestore.collection("community_try_ons")
                .add(tryOn)
                .await()
            Result.success(document.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun reportTryOn(tryOnId: String, userId: String, reason: String): Result<Unit> {
        return try {
            val reportData = mapOf(
                "tryOnId" to tryOnId,
                "userId" to userId,
                "reason" to reason,
                "timestamp" to FieldValue.serverTimestamp()
            )
            firestore.collection("try_on_reports").add(reportData).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserTryOns(userId: String): Result<List<CommunityTryOn>> {
        return try {
            val documents = firestore.collection("community_try_ons")
                .whereEqualTo("userId", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()
            val tryOns = documents.toObjects(CommunityTryOn::class.java)
            Result.success(tryOns)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun getSimilarUsers(productId: String, userProfile: User): List<SimilarUser> {
        return try {
            val documents = firestore.collection("community_try_ons")
                .whereEqualTo("productId", productId)
                .whereEqualTo("bodyShape", userProfile.bodyShape)
                .limit(10)
                .get()
                .await()

            documents.mapNotNull { doc ->
                val tryOn = doc.toObject(CommunityTryOn::class.java)
                val heightDiff = calculateHeightDifference(userProfile.height, tryOn.userHeight)
                val weightDiff = calculateWeightDifference(userProfile.weight, tryOn.userWeight)

                if (heightDiff <= 10 && weightDiff <= 15) {
                    SimilarUser(
                        userId = tryOn.userId,
                        userName = tryOn.userName,
                        height = tryOn.userHeight ?: "",
                        weight = tryOn.userWeight ?: "",
                        bodyShape = tryOn.bodyShape ?: "",
                        purchasedSize = tryOn.sizePurchased,
                        fitRating = convertRatingToFitString(tryOn.fitRating),
                        review = tryOn.comment
                    )
                } else null
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun calculateFitPrediction(
        productId: String,
        userProfile: User,
        similarUsers: List<SimilarUser>
    ): FitPrediction {
        if (similarUsers.isEmpty()) {
            return FitPrediction(
                productId = productId,
                userBodyType = userProfile.bodyShape,
                userHeight = "${userProfile.height} cm",
                userWeight = "${userProfile.weight} kg",
                recommendedSize = "M",
                confidenceScore = 0.3,
                fitRating = "Estimated Fit",
                similarUsers = emptyList()
            )
        }

        val sizeFrequency = similarUsers.groupingBy { it.purchasedSize }.eachCount()
        val recommendedSize = sizeFrequency.maxByOrNull { it.value }?.key ?: "M"

        val avgRating = similarUsers.map { convertFitStringToRating(it.fitRating) }.average()
        val confidenceScore = minOf(1.0, similarUsers.size / 10.0)

        val fitRating = when {
            avgRating >= 4.0 -> "Perfect Fit"
            avgRating >= 3.5 -> "Good Fit"
            avgRating >= 3.0 -> "Adequate Fit"
            else -> "May Not Fit Well"
        }

        return FitPrediction(
            productId = productId,
            userBodyType = userProfile.bodyShape,
            userHeight = "${userProfile.height} cm",
            userWeight = "${userProfile.weight} kg",
            recommendedSize = recommendedSize,
            confidenceScore = confidenceScore,
            fitRating = fitRating,
            similarUsers = similarUsers.take(5)
        )
    }

    private fun calculateHeightDifference(height1: Int, height2: String?): Int {
        return try {
            val h2 = height2?.replace(" cm", "")?.toInt() ?: return Int.MAX_VALUE
            kotlin.math.abs(height1 - h2)
        } catch (e: Exception) {
            Int.MAX_VALUE
        }
    }

    private fun calculateWeightDifference(weight1: Int, weight2: String?): Int {
        return try {
            val w2 = weight2?.replace(" kg", "")?.toInt() ?: return Int.MAX_VALUE
            kotlin.math.abs(weight1 - w2)
        } catch (e: Exception) {
            Int.MAX_VALUE
        }
    }

    private fun convertRatingToFitString(rating: Int): String = when (rating) {
        5 -> "Perfect Fit"
        4 -> "Good Fit"
        3 -> "Adequate Fit"
        2 -> "Poor Fit"
        1 -> "Very Poor Fit"
        else -> "Unknown Fit"
    }

    private fun convertFitStringToRating(fitString: String): Double = when (fitString) {
        "Perfect Fit" -> 5.0
        "Good Fit" -> 4.0
        "Adequate Fit" -> 3.0
        "Poor Fit" -> 2.0
        "Very Poor Fit" -> 1.0
        else -> 3.0
    }
}
