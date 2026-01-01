package com.iampopovich.travelcost.features.converter.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iampopovich.travelcost.features.converter.domain.Currency
import java.text.DecimalFormat

/**
 * Список результатов конвертации
 */
@Composable
fun ConversionResults(
    results: Map<Currency, Double>,
    targetCurrencies: List<Currency>,
    modifier: Modifier = Modifier
) {
    if (results.isEmpty()) {
        Text(
            text = "Введите сумму для конвертации",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(16.dp)
        )
        return
    }
    
    Column(modifier = modifier) {
        Text(
            text = "Результаты конвертации",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(targetCurrencies) { currency ->
                val amount = results[currency] ?: 0.0
                ConversionResultCard(
                    currency = currency,
                    amount = amount
                )
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun ConversionResultsPreview() {
    MaterialTheme {
        ConversionResults(
            results = mapOf(
                Currency.THB to 1150.0,
                Currency.AMD to 4800.0,
                Currency.GEL to 35.0,
                Currency.MYR to 55.0
            ),
            targetCurrencies = listOf(
                Currency.THB,
                Currency.AMD,
                Currency.GEL,
                Currency.MYR
            ),
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ConversionResultsEmptyPreview() {
    MaterialTheme {
        ConversionResults(
            results = emptyMap(),
            targetCurrencies = listOf(
                Currency.THB,
                Currency.AMD,
                Currency.GEL,
                Currency.MYR
            ),
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ConversionResultCardPreview() {
    MaterialTheme {
        ConversionResultCard(
            currency = Currency.THB,
            amount = 11500.50,
            modifier = Modifier.padding(16.dp)
        )
    }
}
/**
 * Карточка с результатом конвертации для одной валюты
 */
@Composable
private fun ConversionResultCard(
    currency: Currency,
    amount: Double,
    modifier: Modifier = Modifier
) {
    val decimalFormat = DecimalFormat("#,##0.00")
    
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = currency.country,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = currency.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.End
            ) {
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = decimalFormat.format(amount),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = currency.code,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
