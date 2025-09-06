package com.example.modera.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.modera.data.FitPrediction
import com.example.modera.data.Product
import com.example.modera.domain.FitPreviewUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.modera.domain.CommunityTryOn

@HiltViewModel
class EnhancedFitPreviewViewModel @Inject constructor(
    private val fitPreviewUseCases: FitPreviewUseCases
) : ViewModel() {

    data class EnhancedFitPreviewUiState(
        val isLoading: Boolean = false,
        val product: Product? = null,
        val fitPrediction: FitPrediction? = null,
        val communityTryOns: List<CommunityTryOn> = emptyList(),
        val filteredTryOns: List<CommunityTryOn> = emptyList(),
        val error: String? = null,
        val isFilteredBySimilar: Boolean = false
    )

    private val _uiState = MutableStateFlow(EnhancedFitPreviewUiState())
    val uiState: StateFlow<EnhancedFitPreviewUiState> = _uiState.asStateFlow()

    fun loadFitData(productId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                // Load product details
                val productResult = fitPreviewUseCases.getProductDetails(productId)
                productResult.onSuccess { product ->
                    _uiState.update { it.copy(product = product) }
                }.onFailure { error ->
                    _uiState.update {
                        it.copy(error = error.message ?: "Failed to load product details")
                    }
                }

                // Load fit prediction
                val predictionResult = fitPreviewUseCases.getFitPrediction(productId)
                predictionResult.onSuccess { prediction ->
                    _uiState.update { it.copy(fitPrediction = prediction) }
                }.onFailure { error ->
                    _uiState.update {
                        it.copy(error = error.message ?: "Failed to load fit prediction")
                    }
                }

                // Load community try-ons
                loadCommunityTryOns(productId, _uiState.value.isFilteredBySimilar)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = e.message ?: "An unexpected error occurred",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun toggleSimilarFilter(productId: String, filterBySimilar: Boolean) {
        _uiState.update { it.copy(isFilteredBySimilar = filterBySimilar) }
        loadCommunityTryOns(productId, filterBySimilar)
    }

    private fun loadCommunityTryOns(productId: String, filterBySimilar: Boolean) {
        viewModelScope.launch {
            try {
                val result = fitPreviewUseCases.getCommunityTryOns(productId, filterBySimilar)
                result.onSuccess { tryOns ->
                    _uiState.update {
                        it.copy(
                            communityTryOns = tryOns,
                            filteredTryOns = tryOns,
                            isLoading = false
                        )
                    }
                }.onFailure { error ->
                    _uiState.update {
                        it.copy(
                            error = error.message ?: "Failed to load community try-ons",
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = e.message ?: "Failed to load community try-ons",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun likeTryOn(tryOnId: String) {
        viewModelScope.launch {
            try {
                val result = fitPreviewUseCases.likeTryOn(tryOnId)
                result.onSuccess {
                    // Update the try-on in the current list to reflect the like
                    _uiState.update { state ->
                        val updatedTryOns = state.communityTryOns.map { tryOn ->
                            if (tryOn.id == tryOnId) {
                                tryOn.copy(likes = tryOn.likes + 1)
                            } else {
                                tryOn
                            }
                        }
                        state.copy(
                            communityTryOns = updatedTryOns,
                            filteredTryOns = updatedTryOns
                        )
                    }
                }.onFailure { error ->
                    _uiState.update {
                        it.copy(error = error.message ?: "Failed to like try-on")
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = e.message ?: "Failed to like try-on")
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}