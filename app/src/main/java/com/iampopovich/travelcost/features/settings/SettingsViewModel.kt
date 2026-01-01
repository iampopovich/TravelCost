package com.iampopovich.travelcost.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iampopovich.travelcost.features.converter.domain.Currency
import com.iampopovich.travelcost.features.settings.data.CurrencyPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel для экрана настроек
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: CurrencyPreferencesRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SettingsState())
    val uiState: StateFlow<SettingsState> = _uiState.asStateFlow()
    
    init {
        // Загружаем сохраненные валюты
        viewModelScope.launch {
            preferencesRepository.selectedCurrencies.collect { selectedCurrencies ->
                _uiState.update { 
                    it.copy(selectedCurrencies = selectedCurrencies)
                }
            }
        }
    }
    
    /**
     * Переключить выбор валюты
     */
    fun toggleCurrency(currency: Currency) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                val newSelection = if (currentState.selectedCurrencies.contains(currency)) {
                    currentState.selectedCurrencies - currency
                } else {
                    currentState.selectedCurrencies + currency
                }
                preferencesRepository.saveSelectedCurrencies(newSelection)
                currentState.copy(selectedCurrencies = newSelection)
            }
        }
    }
    
    /**
     * Выбрать все валюты
     */
    fun selectAll() {
        val allCurrencies = Currency.entries.toSet()
        preferencesRepository.saveSelectedCurrencies(allCurrencies)
        _uiState.update { 
            it.copy(selectedCurrencies = allCurrencies)
        }
    }
    
    /**
     * Снять выбор со всех валют
     */
    fun deselectAll() {
        preferencesRepository.saveSelectedCurrencies(emptySet())
        _uiState.update { 
            it.copy(selectedCurrencies = emptySet())
        }
    }
}
