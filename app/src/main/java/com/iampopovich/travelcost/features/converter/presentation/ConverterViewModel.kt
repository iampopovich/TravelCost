package com.iampopovich.travelcost.features.converter.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iampopovich.travelcost.features.converter.domain.ConvertCurrencyUseCase
import com.iampopovich.travelcost.features.converter.domain.Currency
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel для экрана конвертера валют
 * 
 * Управляет состоянием UI и выполняет конвертацию валют через use case
 */
@HiltViewModel
class ConverterViewModel @Inject constructor(
    private val convertCurrencyUseCase: ConvertCurrencyUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ConverterState())
    val uiState: StateFlow<ConverterState> = _uiState.asStateFlow()
    
    /**
     * Обработчик изменения введенной суммы
     */
    fun onAmountChanged(amount: String) {
        // Разрешаем только числа и точку
        val filteredAmount = amount.filter { it.isDigit() || it == '.' }
        
        // Проверяем, что не более одной точки
        if (filteredAmount.count { it == '.' } <= 1) {
            _uiState.update { it.copy(amount = filteredAmount, error = null) }
            convertIfValid()
        }
    }
    
    /**
     * Обработчик изменения базовой валюты
     */
    fun onBaseCurrencyChanged(currency: Currency) {
        _uiState.update { 
            it.copy(
                baseCurrency = currency,
                conversionResults = emptyMap()
            )
        }
        convertIfValid()
    }
    
    /**
     * Выполнить конвертацию, если данные валидны
     */
    private fun convertIfValid() {
        val currentState = uiState.value
        val amount = currentState.amount.toDoubleOrNull() ?: 0.0
        
        if (amount > 0 && currentState.targetCurrencies.isNotEmpty()) {
            performConversion(amount)
        } else {
            _uiState.update { it.copy(conversionResults = emptyMap()) }
        }
    }
    
    /**
     * Выполнить конвертацию валюты
     */
    private fun performConversion(amount: Double) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            convertCurrencyUseCase(
                amount = amount,
                baseCurrency = uiState.value.baseCurrency,
                targetCurrencies = uiState.value.targetCurrencies
            ).onSuccess { results ->
                _uiState.update { 
                    it.copy(
                        conversionResults = results,
                        isLoading = false,
                        error = null,
                        lastUpdateTime = System.currentTimeMillis()
                    )
                }
            }.onFailure { error ->
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = error.message ?: "Ошибка конвертации"
                    )
                }
            }
        }
    }
}
