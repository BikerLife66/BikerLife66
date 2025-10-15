package com.shivas.finance.navigator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.shivas.finance.navigator.data.model.StockPrediction
import com.shivas.finance.navigator.data.model.WinLossRecord
import com.shivas.finance.navigator.ui.components.StockPredictionCard
import com.shivas.finance.navigator.ui.components.WinLossStatsCard
import com.shivas.finance.navigator.ui.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onPredictionClick: (Long) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(Unit) {
        viewModel.loadData()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Shivas Strategic Finance Navigator",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Win/Loss Stats
            item {
                uiState.winLossRecord?.let { record ->
                    WinLossStatsCard(record = record)
                }
            }
            
            // Active Predictions Header
            item {
                Text(
                    text = "Active Predictions",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            
            // Loading state
            if (uiState.isLoading) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            
            // Error state
            uiState.error?.let { error ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = error,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
            
            // Predictions list
            if (uiState.activePredictions.isNotEmpty()) {
                items(uiState.activePredictions) { prediction ->
                    StockPredictionCard(
                        prediction = prediction,
                        onExecuteClick = onPredictionClick
                    )
                }
            } else if (!uiState.isLoading && uiState.error == null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No active predictions available. Check back at scheduled times: 8:15 AM, 8:30 AM, 8:45 AM, 11:00 AM, 11:15 AM, 11:45 AM, 3:00 PM, 3:15 PM, 3:30 PM",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}