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

@HiltViewModel
class FitPreviewViewModel @Inject constructor(
    private val fitPreviewUseCases: FitPreviewUseCases
) : ViewModel() {
    data class FitPreviewUiState(
        val isLoading: Boolean = false,
        val product: Product? = null,
        val fitPrediction: FitPrediction? = null,
        val error: String? = null,
        val isUploadingTryOn: Boolean = false,
        val uploadSuccess: Boolean = false
    )

    private val _uiState = MutableStateFlow(FitPreviewUiState())
    val uiState: StateFlow<FitPreviewUiState> = _uiState.asStateFlow()

    fun loadFitData(productId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            // Load product details
            fitPreviewUseCases.getProductDetails(productId)
                .onSuccess { product ->
                    _uiState.update { it.copy(product = product) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            error = error.message ?: "Failed to load product details",
                            isLoading = false
                        )
                    }
                    return@launch
                }

            // Load fit prediction
            fitPreviewUseCases.getFitPrediction(productId)
                .onSuccess { prediction ->
                    _uiState.update {
                        it.copy(
                            fitPrediction = prediction,
                            isLoading = false
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            error = error.message ?: "Failed to load fit prediction",
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun uploadTryOn(
        productId: String,
        rating: Int,
        comment: String,
        size: String,
        imageUrls: List<String>
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingTryOn = true) }

            fitPreviewUseCases.uploadTryOn(productId, rating, comment, size, imageUrls)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isUploadingTryOn = false,
                            uploadSuccess = true
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isUploadingTryOn = false,
                            error = error.message ?: "Failed to upload try-on"
                        )
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun clearUploadSuccess() {
        _uiState.update { it.copy(uploadSuccess = false) }
    }
}