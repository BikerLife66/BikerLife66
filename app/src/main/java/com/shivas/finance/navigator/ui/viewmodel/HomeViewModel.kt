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
class HomeViewModel @Inject constructor(
    private val predictionRepository: PredictionRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                // Load active predictions and win/loss record in parallel
                val activePredictionsFlow = predictionRepository.getActivePredictions()
                val winLossRecordFlow = predictionRepository.getWinLossRecord()
                
                // Combine flows
                combine(
                    activePredictionsFlow,
                    winLossRecordFlow
                ) { predictions, record ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        activePredictions = predictions,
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
                loadData() // Refresh data after execution
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Failed to execute prediction"
                )
            }
        }
    }
}

data class HomeUiState(
    val isLoading: Boolean = false,
    val activePredictions: List<StockPrediction> = emptyList(),
    val winLossRecord: WinLossRecord? = null,
    val error: String? = null
)