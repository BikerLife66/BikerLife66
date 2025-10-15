package com.shivas.finance.navigator.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shivas.finance.navigator.data.model.PredictionAction
import com.shivas.finance.navigator.data.model.StockPrediction
import com.shivas.finance.navigator.ui.theme.SuccessGreen
import com.shivas.finance.navigator.ui.theme.ErrorRed
import com.shivas.finance.navigator.ui.theme.WarningOrange

@Composable
fun StockPredictionCard(
    prediction: StockPrediction,
    modifier: Modifier = Modifier,
    onExecuteClick: (Long) -> Unit = {}
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header with symbol and action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = prediction.symbol,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                
                ActionChip(
                    action = prediction.action,
                    confidence = prediction.confidence
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Company name
            Text(
                text = prediction.companyName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // News headline
            Text(
                text = prediction.newsHeadline,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Reasoning
            Text(
                text = prediction.reasoning,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Action button
            if (!prediction.isExecuted) {
                Button(
                    onClick = { onExecuteClick(prediction.id) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Execute Prediction")
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Executed",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    if (prediction.actualGainLoss != null) {
                        Text(
                            text = "${if (prediction.actualGainLoss >= 0) "+" else ""}${String.format("%.2f", prediction.actualGainLoss)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (prediction.actualGainLoss >= 0) SuccessGreen else ErrorRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionChip(
    action: PredictionAction,
    confidence: Float
) {
    val (backgroundColor, contentColor, icon) = when (action) {
        PredictionAction.BUY -> Triple(SuccessGreen, Color.White, Icons.Default.ArrowUpward)
        PredictionAction.SELL -> Triple(ErrorRed, Color.White, Icons.Default.ArrowDownward)
        PredictionAction.HOLD -> Triple(WarningOrange, Color.White, Icons.Default.HorizontalRule)
    }
    
    Surface(
        modifier = Modifier,
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = action.name,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "${action.name} ${(confidence * 100).toInt()}%",
                color = contentColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}