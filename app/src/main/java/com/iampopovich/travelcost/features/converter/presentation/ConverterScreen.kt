package com.iampopovich.travelcost.features.converter.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.iampopovich.travelcost.features.converter.domain.Currency
import com.iampopovich.travelcost.features.converter.presentation.components.ApiAttribution
import com.iampopovich.travelcost.features.converter.presentation.components.ConversionResults
import com.iampopovich.travelcost.features.converter.presentation.components.CurrencyInputField

/**
 * Главный экран конвертера валют
 */
@Composable
fun ConverterScreen(
    viewModel: ConverterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    ConverterScreenContent(
        uiState = uiState,
        onAmountChanged = viewModel::onAmountChanged,
        onBaseCurrencyChanged = viewModel::onBaseCurrencyChanged
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ConverterScreenPreview() {
    MaterialTheme {
        ConverterScreenContent(
            uiState = ConverterState(
                amount = "1000",
                baseCurrency = Currency.RUB,
                conversionResults = mapOf(
                    Currency.THB to 399.9,
                    Currency.AMD to 4910.0,
                    Currency.GEL to 34.7,
                    Currency.MYR to 57.1,
                    Currency.USD to 12.9,
                    Currency.EUR to 11.0,
                    Currency.GBP to 9.5,
                    Currency.JPY to 165.8
                )
            ),
            onAmountChanged = {},
            onBaseCurrencyChanged = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ConverterScreenEmptyPreview() {
    MaterialTheme {
        ConverterScreenContent(
            uiState = ConverterState(),
            onAmountChanged = {},
            onBaseCurrencyChanged = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ConverterScreenLoadingPreview() {
    MaterialTheme {
        ConverterScreenContent(
            uiState = ConverterState(
                amount = "1000",
                isLoading = true
            ),
            onAmountChanged = {},
            onBaseCurrencyChanged = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ConverterScreenErrorPreview() {
    MaterialTheme {
        ConverterScreenContent(
            uiState = ConverterState(
                amount = "1000",
                error = "Ошибка загрузки курсов валют"
            ),
            onAmountChanged = {},
            onBaseCurrencyChanged = {}
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConverterScreenContent(
    uiState: ConverterState,
    onAmountChanged: (String) -> Unit,
    onBaseCurrencyChanged: (Currency) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TravelCost Converter") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(start = 16.dp, end = 16.dp, top = 16.dp)
        ) {
            // Поле ввода суммы и выбора базовой валюты
            CurrencyInputField(
                amount = uiState.amount,
                onAmountChange = onAmountChanged,
                baseCurrency = uiState.baseCurrency,
                availableCurrencies = uiState.availableCurrencies,
                onCurrencyChange = onBaseCurrencyChanged
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Индикатор загрузки
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
            
            // Сообщение об ошибке
            uiState.error?.let { errorMessage ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
            
            // Результаты конвертации
            ConversionResults(
                results = uiState.conversionResults,
                targetCurrencies = uiState.targetCurrencies,
                modifier = Modifier.weight(1f)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Атрибуция API
            ApiAttribution(
                lastUpdate = uiState.lastUpdateTime
            )
        }
    }
}