package com.shivas.finance.navigator.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shivas.finance.navigator.data.model.StockPrediction
import com.shivas.finance.navigator.data.model.WinLossRecord
import com.shivas.finance.navigator.data.repository.PredictionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val predictionRepository: PredictionRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()
    
    fun loadStats() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                // Load executed predictions and win/loss record in parallel
                val executedPredictionsFlow = predictionRepository.getExecutedPredictions()
                val winLossRecordFlow = predictionRepository.getWinLossRecord()
                
                // Combine flows
                combine(
                    executedPredictionsFlow,
                    winLossRecordFlow
                ) { predictions, record ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        executedPredictions = predictions,
                        winLossRecord = record
                    )
                }.collect { }
                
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
                loadStats() // Refresh data after execution
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Failed to execute prediction"
                )
            }
        }
    }
}

data class StatsUiState(
    val isLoading: Boolean = false,
    val executedPredictions: List<StockPrediction> = emptyList(),
    val winLossRecord: WinLossRecord? = null,
    val error: String? = null
)