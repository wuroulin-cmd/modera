package com.example.modera.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.modera.data.CommunityTryOn
import com.example.modera.data.FitPrediction
import com.example.modera.data.Product
import com.example.modera.domain.FitPreviewUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FitPreviewViewModel @Inject constructor(
    private val fitPreviewUseCases: FitPreviewUseCases
) : ViewModel() {

    data class FitPreviewUiState(
        val isLoading: Boolean = false,
        val product: Product? = null,
        val fitPrediction: FitPrediction? = null,
        val communityTryOns: List<CommunityTryOn> = emptyList(),
        val error: AppError? = null,
        val isFilteredBySimilar: Boolean = false,
        val isLikingInProgress: Set<String> = emptySet(),
        val isUploadingTryOn: Boolean = false,
        val uploadSuccess: Boolean = false,
        val retryCount: Int = 0,
        val isOfflineMode: Boolean = false,
        val lastUpdated: Long = 0L
    )

    sealed class AppError(val message: String, val isRetryable: Boolean = true) {
        data class NetworkError(val msg: String) : AppError(msg, true)
        data class AuthError(val msg: String) : AppError(msg, false)
        data class NotFoundError(val msg: String) : AppError(msg, true)
        data class ValidationError(val msg: String) : AppError(msg, false)
        data class ServerError(val msg: String) : AppError(msg, true)
        data class UnknownError(val msg: String) : AppError(msg, true)

        companion object {
            fun from(throwable: Throwable): AppError {
                return UnknownError(throwable.message ?: "Unknown error")
            }
        }
    }

    private val _uiState = MutableStateFlow(FitPreviewUiState())
    val uiState: StateFlow<FitPreviewUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var filterJob: Job? = null
    private var likeJobs = mutableMapOf<String, Job>()

    private companion object {
        const val MAX_RETRY_ATTEMPTS = 3
        const val INITIAL_RETRY_DELAY = 1000L
        const val FILTER_DEBOUNCE_DELAY = 300L
        const val CACHE_VALIDITY_DURATION = 5 * 60 * 1000L
    }

    // ---------------------- Load Fit Data ----------------------
    fun loadFitData(productId: String, forceRefresh: Boolean = false) {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            val currentState = _uiState.value
            val isCacheValid = !forceRefresh &&
                    currentState.product?.id == productId &&
                    (System.currentTimeMillis() - currentState.lastUpdated) < CACHE_VALIDITY_DURATION

            if (isCacheValid && currentState.error == null) return@launch

            _uiState.update { it.copy(isLoading = true, error = null, retryCount = if (forceRefresh) 0 else it.retryCount) }

            try {
                val results: Triple<Result<Product>, Result<FitPrediction>, Result<List<CommunityTryOn>>> =
                    retryWithExponentialBackoff(
                        maxRetries = MAX_RETRY_ATTEMPTS,
                        initialDelay = INITIAL_RETRY_DELAY
                    ) {
                        coroutineScope {
                            val productDeferred: Deferred<Result<Product>> =
                                async { fitPreviewUseCases.getProductDetails(productId) }
                            val predictionDeferred =
                                async { fitPreviewUseCases.getFitPrediction(productId) }
                            val tryOnsDeferred = async {
                                fitPreviewUseCases.getCommunityTryOns(
                                    productId,
                                    currentState.isFilteredBySimilar
                                )
                            }

                            Triple(
                                productDeferred.await(),
                                predictionDeferred.await(),
                                tryOnsDeferred.await()
                            )
                        }
                    }

                val (productResult, predictionResult, tryOnsResult) = results

                productResult.onSuccess { product ->
                    _uiState.update { it.copy(product = product, lastUpdated = System.currentTimeMillis()) }
                }.onFailure { throw it }

                predictionResult.onFailure { logNonCriticalError("Failed to load fit prediction", it) }
                tryOnsResult.onFailure { logNonCriticalError("Failed to load community try-ons", it) }

                predictionResult.onSuccess { prediction -> _uiState.update { it.copy(fitPrediction = prediction) } }
                tryOnsResult.onSuccess { tryOns -> _uiState.update { it.copy(communityTryOns = tryOns) } }

                _uiState.update { it.copy(isLoading = false, retryCount = 0) }

            } catch (e: Exception) {
                val appError = AppError.from(e)
                _uiState.update { it.copy(error = appError, isLoading = false, retryCount = it.retryCount + 1) }
            }
        }
    }

    // ---------------------- Toggle Similar Filter ----------------------
    fun toggleSimilarFilter(productId: String, filterBySimilar: Boolean) {
        if (_uiState.value.isFilteredBySimilar == filterBySimilar) return

        filterJob?.cancel()
        _uiState.update { it.copy(isFilteredBySimilar = filterBySimilar) }

        filterJob = viewModelScope.launch {
            delay(FILTER_DEBOUNCE_DELAY)
            try {
                _uiState.update { it.copy(isLoading = true) }

                val result: Result<List<CommunityTryOn>> = retryWithExponentialBackoff(
                    maxRetries = 2,
                    initialDelay = 500L
                ) { fitPreviewUseCases.getCommunityTryOns(productId, filterBySimilar) }

                result.onSuccess { tryOns -> _uiState.update { it.copy(communityTryOns = tryOns, isLoading = false) } }
                result.onFailure { error -> _uiState.update { it.copy(error = AppError.from(error), isLoading = false) } }

            } catch (e: Exception) {
                _uiState.update { it.copy(error = AppError.from(e), isLoading = false) }
            }
        }
    }

    // ---------------------- Like Try-On ----------------------
    fun likeTryOn(tryOnId: String) {
        val currentState = _uiState.value
        if (currentState.isLikingInProgress.contains(tryOnId) || likeJobs.containsKey(tryOnId)) return

        val tryOnToUpdate = currentState.communityTryOns.find { it.id == tryOnId }
        if (tryOnToUpdate == null) {
            _uiState.update { it.copy(error = AppError.ValidationError("Try-on not found")) }
            return
        }

        val updatedTryOns = currentState.communityTryOns.map {
            if (it.id == tryOnId) it.copy(likes = it.likes + 1) else it
        }

        _uiState.update {
            it.copy(communityTryOns = updatedTryOns, isLikingInProgress = it.isLikingInProgress + tryOnId)
        }

        val likeJob = viewModelScope.launch {
            try {
                val result: Result<Unit> = retryWithExponentialBackoff(maxRetries = 2, initialDelay = 500L) {
                    fitPreviewUseCases.likeTryOn(tryOnId)
                }

                result.onSuccess {
                    _uiState.update { it.copy(isLikingInProgress = it.isLikingInProgress - tryOnId) }
                }.onFailure { error ->
                    revertLikeOptimisticUpdate(tryOnId)
                    _uiState.update { it.copy(error = AppError.from(error), isLikingInProgress = it.isLikingInProgress - tryOnId) }
                }

            } catch (e: Exception) {
                revertLikeOptimisticUpdate(tryOnId)
                _uiState.update { it.copy(error = AppError.from(e), isLikingInProgress = it.isLikingInProgress - tryOnId) }
            } finally {
                likeJobs.remove(tryOnId)
            }
        }

        likeJobs[tryOnId] = likeJob
    }

    // ---------------------- Upload Try-On ----------------------
    fun uploadTryOn(productId: String, rating: Int, comment: String, size: String, imageUrls: List<String>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingTryOn = true, error = null, uploadSuccess = false) }

            try {
                require(rating in 1..5) { "Rating must be between 1 and 5" }
                require(imageUrls.isNotEmpty()) { "At least one image is required" }

                val result: Result<String> = retryWithExponentialBackoff(maxRetries = 2, initialDelay = 1000L) {
                    fitPreviewUseCases.uploadTryOn(productId, rating, comment, size, imageUrls)
                }

                result.onSuccess { _uiState.update { it.copy(isUploadingTryOn = false, uploadSuccess = true) }
                    delay(1000)
                    loadCommunityTryOns(productId, _uiState.value.isFilteredBySimilar)
                }.onFailure { error -> _uiState.update { it.copy(error = AppError.from(error), isUploadingTryOn = false) } }

            } catch (e: Exception) {
                _uiState.update { it.copy(error = AppError.from(e), isUploadingTryOn = false) }
            }
        }
    }

    // ---------------------- Report Try-On ----------------------
    fun reportTryOn(tryOnId: String, reason: String) {
        viewModelScope.launch {
            try {
                val result: Result<Unit> = fitPreviewUseCases.reportTryOn(tryOnId, reason)
                result.onFailure { error -> _uiState.update { it.copy(error = AppError.from(error)) } }
                result.onSuccess {
                    val updatedTryOns = _uiState.value.communityTryOns.filter { it.id != tryOnId }
                    _uiState.update { it.copy(communityTryOns = updatedTryOns) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = AppError.from(e)) }
            }
        }
    }

    // ---------------------- Helper Functions ----------------------
    private suspend fun loadCommunityTryOns(productId: String, filterBySimilar: Boolean) {
        try {
            val result: Result<List<CommunityTryOn>> = fitPreviewUseCases.getCommunityTryOns(productId, filterBySimilar)
            result.onSuccess { tryOns -> _uiState.update { it.copy(communityTryOns = tryOns) } }
            result.onFailure { logNonCriticalError("Failed to refresh community try-ons", it) }
        } catch (e: Exception) {
            logNonCriticalError("Failed to refresh community try-ons", e)
        }
    }

    private fun revertLikeOptimisticUpdate(tryOnId: String) {
        val revertedTryOns = _uiState.value.communityTryOns.map {
            if (it.id == tryOnId) it.copy(likes = (it.likes - 1).coerceAtLeast(0)) else it
        }
        _uiState.update { it.copy(communityTryOns = revertedTryOns) }
    }

    private fun logNonCriticalError(message: String, error: Throwable) {
        println("Non-critical error: $message - ${error.message}")
    }

    private suspend fun <T> retryWithExponentialBackoff(
        maxRetries: Int,
        initialDelay: Long,
        multiplier: Double = 2.0,
        operation: suspend () -> T
    ): T {
        var currentDelay = initialDelay
        var lastException: Exception? = null
        repeat(maxRetries) { attempt ->
            try { return operation() } catch (e: Exception) {
                lastException = e
                if (attempt == maxRetries - 1) throw e
                delay(currentDelay)
                currentDelay = (currentDelay * multiplier).toLong()
            }
        }
        throw lastException ?: IllegalStateException("Retry loop should not reach here")
    }

    // ---------------------- Utility ----------------------
    fun retry(productId: String) {
        val currentRetryCount = _uiState.value.retryCount
        val currentError = _uiState.value.error
        if (currentRetryCount >= MAX_RETRY_ATTEMPTS) {
            _uiState.update {
                it.copy(error = AppError.UnknownError("Maximum retry attempts reached. Please check your connection and try again later."))
            }
            return
        }
        if (currentError?.isRetryable == false) return
        loadFitData(productId, forceRefresh = true)
    }

    fun clearError() { _uiState.update { it.copy(error = null) } }
    fun clearUploadSuccess() { _uiState.update { it.copy(uploadSuccess = false) } }
    fun isTryOnBeingLiked(tryOnId: String) = _uiState.value.isLikingInProgress.contains(tryOnId)
    fun refreshData(productId: String) = loadFitData(productId, forceRefresh = true)
    fun setOfflineMode(isOffline: Boolean) = _uiState.update { it.copy(isOfflineMode = isOffline) }

    override fun onCleared() {
        super.onCleared()
        loadJob?.cancel()
        filterJob?.cancel()
        likeJobs.values.forEach { it.cancel() }
        likeJobs.clear()
    }
}