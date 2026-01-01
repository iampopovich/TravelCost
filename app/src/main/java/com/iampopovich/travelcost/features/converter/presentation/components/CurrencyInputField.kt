package com.iampopovich.travelcost.features.converter.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iampopovich.travelcost.features.converter.domain.Currency

/**
 * Поле ввода суммы и выбора валюты
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyInputField(
    amount: String,
    onAmountChange: (String) -> Unit,
    baseCurrency: Currency,
    availableCurrencies: List<Currency>,
    onCurrencyChange: (Currency) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    
    Column(modifier = modifier) {
        Text(
            text = "Сумма для конвертации",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Поле ввода суммы
            OutlinedTextField(
                value = amount,
                onValueChange = onAmountChange,
                label = { Text("Введите сумму") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            
            // Dropdown для выбора валюты
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it },
                modifier = Modifier.width(120.dp)
            ) {
                OutlinedTextField(
                    value = baseCurrency.code,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Валюта") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    availableCurrencies.forEach { currency ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        text = currency.code,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = currency.country,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = {
                                onCurrencyChange(currency)
                                expanded = false
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                        )
                    }
                }
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun CurrencyInputFieldPreview() {
    MaterialTheme {
        CurrencyInputField(
            amount = "1000",
            onAmountChange = {},
            baseCurrency = Currency.RUB,
            availableCurrencies = listOf(Currency.RUB, Currency.USD, Currency.EUR, Currency.THB),
            onCurrencyChange = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CurrencyInputFieldEmptyPreview() {
    MaterialTheme {
        CurrencyInputField(
            amount = "",
            onAmountChange = {},
            baseCurrency = Currency.THB,
            availableCurrencies = listOf(Currency.RUB, Currency.USD, Currency.EUR, Currency.THB),
            onCurrencyChange = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}