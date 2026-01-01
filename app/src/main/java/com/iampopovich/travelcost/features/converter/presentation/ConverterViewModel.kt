package com.iampopovich.travelcost.features.converter.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iampopovich.travelcost.features.converter.domain.Currency
import com.iampopovich.travelcost.features.converter.domain.ExchangeRatesRepository
import com.iampopovich.travelcost.features.settings.data.CurrencyPreferencesRepository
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
 * Выполняет конвертацию валют используя предзагруженные курсы из кеша.
 * Все вычисления выполняются на клиенте без сетевых запросов.
 */
@HiltViewModel
class ConverterViewModel @Inject constructor(
    private val repository: ExchangeRatesRepository,
    private val preferencesRepository: CurrencyPreferencesRepository
) : ViewModel() {
    
    companion object {
        private const val TAG = "ConverterViewModel"
    }
    
    private val _uiState = MutableStateFlow(ConverterState())
    val uiState: StateFlow<ConverterState> = _uiState.asStateFlow()
    
    // Кеш загруженных курсов для текущей базовой валюты
    private var cachedRates: Map<Currency, Double> = emptyMap()
    
    init {
        // Подписываемся на изменения выбранных валют
        viewModelScope.launch {
            preferencesRepository.selectedCurrencies.collect { selectedCurrencies ->
                _uiState.update { 
                    it.copy(selectedCurrencies = selectedCurrencies)
                }
                // Пересчитываем конвертацию при изменении списка валют
                performClientSideConversion()
            }
        }
        
        // Загружаем курсы для начальной валюты (RUB) при создании ViewModel
        loadRatesForCurrentCurrency()
    }
    
    /**
     * Обработчик изменения введенной суммы
     */
    fun onAmountChanged(amount: String) {
        // Разрешаем только числа и точку
        val filteredAmount = amount.filter { it.isDigit() || it == '.' }
        
        // Проверяем, что не более одной точки
        if (filteredAmount.count { it == '.' } <= 1) {
            _uiState.update { it.copy(amount = filteredAmount, error = null) }
            // Выполняем конвертацию КЛИЕНТСКУЮ (без сетевых запросов)
            performClientSideConversion()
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
        // Загружаем курсы для новой валюты из кеша
        loadRatesForCurrentCurrency()
    }
    
    /**
     * Загрузить курсы для текущей базовой валюты из кеша
     */
    private fun loadRatesForCurrentCurrency() {
        viewModelScope.launch {
            try {
                val baseCurrency = _uiState.value.baseCurrency
                Log.d(TAG, "Loading cached rates for ${baseCurrency.code}")
                
                // Получаем курсы из кеша (без сетевого запроса)
                cachedRates = repository.getExchangeRates(baseCurrency)
                
                Log.d(TAG, "Loaded ${cachedRates.size} rates from cache")
                
                // Обновляем время последнего обновления
                _uiState.update { it.copy(lastUpdateTime = System.currentTimeMillis()) }
                
                // Сразу конвертируем, если есть сумма
                performClientSideConversion()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load rates from cache", e)
                _uiState.update { 
                    it.copy(error = "Курсы валют недоступны. Перезапустите приложение.")
                }
            }
        }
    }
    
    /**
     * Выполнить клиентскую конвертацию используя закешированные курсы
     * БЕЗ сетевых запросов - только математика
     */
    private fun performClientSideConversion() {
        val currentState = _uiState.value
        val amount = currentState.amount.toDoubleOrNull() ?: 0.0
        
        if (amount <= 0 || cachedRates.isEmpty()) {
            _uiState.update { it.copy(conversionResults = emptyMap()) }
            return
        }
        
        // Клиентская конвертация - просто умножаем на закешированные курсы
        val results = currentState.targetCurrencies.associateWith { targetCurrency ->
            val rate = cachedRates[targetCurrency] ?: 0.0
            amount * rate
        }
        
        _uiState.update { 
            it.copy(
                conversionResults = results,
                error = null
            )
        }
        
        Log.d(TAG, "Client-side conversion completed for amount $amount")
    }
}
