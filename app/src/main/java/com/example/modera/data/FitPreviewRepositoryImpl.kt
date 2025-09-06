package com.example.modera.data

import com.example.modera.domain.FitPreviewRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FitPreviewRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : FitPreviewRepository {

    override suspend fun getProduct(productId: String): Result<Product> {
        return try {
            val document = firestore.collection("products")
                .document(productId)
                .get()
                .await()

            if (document.exists()) {
                val product = document.toObject(Product::class.java)
                    ?: throw Exception("Failed to parse product data")
                Result.success(product)
            } else {
                throw Exception("Product not found")
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getFitPrediction(productId: String, userProfile: User): Result<FitPrediction> {
        return try {
            // Get similar users based on body measurements
            val similarUsers = getSimilarUsers(productId, userProfile)

            // Calculate fit prediction based on similar users' data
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
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .await()

            val tryOns = documents.mapNotNull { doc ->
                doc.toObject(CommunityTryOn::class.java)
            }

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
            var query = firestore.collection("community_try_ons")
                .whereEqualTo("productId", productId)

            height?.let { query = query.whereEqualTo("height", it) }
            bodyShape?.let { query = query.whereEqualTo("bodyShape", it) }

            val documents = query
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(25)
                .get()
                .await()

            val tryOns = documents.mapNotNull { doc ->
                doc.toObject(CommunityTryOn::class.java)
            }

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

                    // Also track user likes to prevent duplicate likes
                    val likeRef = firestore.collection("try_on_likes").document("${tryOnId}_$userId")
                    transaction.set(likeRef, mapOf(
                        "tryOnId" to tryOnId,
                        "userId" to userId,
                        "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                    ))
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

    private suspend fun getSimilarUsers(productId: String, userProfile: User): List<SimilarUser> {
        return try {
            // Query for users with similar body measurements who bought this product
            val documents = firestore.collection("community_try_ons")
                .whereEqualTo("productId", productId)
                .whereEqualTo("bodyShape", userProfile.bodyShape)
                .limit(10)
                .get()
                .await()

            documents.mapNotNull { doc ->
                val tryOn = doc.toObject(CommunityTryOn::class.java)

                // Calculate similarity score based on height and weight
                val heightDiff = calculateHeightDifference(userProfile.height.toString(), tryOn.height)
                val weightDiff = calculateWeightDifference(userProfile.weight.toString(), tryOn.weight)

                // Only include users within reasonable range
                if (heightDiff <= 10 && weightDiff <= 15) { // 10cm height, 15kg weight difference
                    SimilarUser(
                        userId = tryOn.userId,
                        userName = tryOn.userName,
                        height = tryOn.height,
                        weight = tryOn.weight,
                        bodyShape = tryOn.bodyShape,
                        purchasedSize = tryOn.size,
                        fitRating = convertRatingToFitString(tryOn.rating),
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
                recommendedSize = "M", // Default fallback
                confidenceScore = 0.3,
                fitRating = "Estimated Fit",
                similarUsers = emptyList()
            )
        }

        // Calculate most common size among similar users
        val sizeFrequency = similarUsers.groupingBy { it.purchasedSize }.eachCount()
        val recommendedSize = sizeFrequency.maxByOrNull { it.value }?.key ?: "M"

        // Calculate average fit satisfaction
        val avgRating = similarUsers.map { convertFitStringToRating(it.fitRating) }.average()
        val confidenceScore = minOf(1.0, similarUsers.size / 10.0) // Higher confidence with more similar users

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
            similarUsers = similarUsers.take(5) // Top 5 most similar users
        )
    }

    private fun calculateHeightDifference(height1: String, height2: String): Int {
        return try {
            val h1 = height1.replace(" cm", "").toInt()
            val h2 = height2.replace(" cm", "").toInt()
            kotlin.math.abs(h1 - h2)
        } catch (e: Exception) {
            Int.MAX_VALUE
        }
    }

    private fun calculateWeightDifference(weight1: String, weight2: String): Int {
        return try {
            val w1 = weight1.replace(" kg", "").toInt()
            val w2 = weight2.replace(" kg", "").toInt()
            kotlin.math.abs(w1 - w2)
        } catch (e: Exception) {
            Int.MAX_VALUE
        }
    }

    private fun convertRatingToFitString(rating: Int): String {
        return when (rating) {
            5 -> "Perfect Fit"
            4 -> "Good Fit"
            3 -> "Adequate Fit"
            2 -> "Poor Fit"
            1 -> "Very Poor Fit"
            else -> "Unknown Fit"
        }
    }

    private fun convertFitStringToRating(fitString: String): Double {
        return when (fitString) {
            "Perfect Fit" -> 5.0
            "Good Fit" -> 4.0
            "Adequate Fit" -> 3.0
            "Poor Fit" -> 2.0
            "Very Poor Fit" -> 1.0
            else -> 3.0
        }
    }
}
