package com.shivas.finance.navigator.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shivas.finance.navigator.data.model.StockPrediction
import com.shivas.finance.navigator.data.repository.PredictionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PredictionsViewModel @Inject constructor(
    private val predictionRepository: PredictionRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(PredictionsUiState())
    val uiState: StateFlow<PredictionsUiState> = _uiState.asStateFlow()
    
    fun loadPredictions() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                predictionRepository.getAllPredictions().collect { predictions ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        predictions = predictions
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unknown error occurred"
                )
            }
        }
    }
    
    fun executePrediction(predictionId: Long, actualPrice: Double) {
        viewModelScope.launch {
            try {
                predictionRepository.executePrediction(predictionId, actualPrice)
                loadPredictions() // Refresh data after execution
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Failed to execute prediction"
                )
            }
        }
    }
}

data class PredictionsUiState(
    val isLoading: Boolean = false,
    val predictions: List<StockPrediction> = emptyList(),
    val error: String? = null
)