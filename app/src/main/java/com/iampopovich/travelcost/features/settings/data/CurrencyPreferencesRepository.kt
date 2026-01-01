package com.iampopovich.travelcost.features.settings.data

import android.content.Context
import com.iampopovich.travelcost.features.converter.domain.Currency
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Репозиторий для хранения настроек выбранных валют
 */
@Singleton
class CurrencyPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val PREFS_NAME = "currency_preferences"
        private const val KEY_SELECTED_CURRENCIES = "selected_currencies"
        
        /**
         * Базовые валюты, которые выбраны по умолчанию
         */
        private val DEFAULT_CURRENCIES = setOf(
            Currency.USD,
            Currency.EUR,
            Currency.CNY,
            Currency.JPY
        )
    }
    
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    private val _selectedCurrencies = MutableStateFlow(loadSelectedCurrencies())
    val selectedCurrencies: Flow<Set<Currency>> = _selectedCurrencies.asStateFlow()
    
    /**
     * Загрузить выбранные валюты из SharedPreferences
     */
    private fun loadSelectedCurrencies(): Set<Currency> {
        val savedCodes = prefs.getStringSet(KEY_SELECTED_CURRENCIES, null)
        
        // Если сохраненных данных нет, возвращаем базовые валюты по умолчанию
        if (savedCodes == null) {
            return DEFAULT_CURRENCIES
        }
        
        // Конвертируем сохраненные коды обратно в Currency
        return savedCodes.mapNotNull { code ->
            Currency.entries.find { it.code == code }
        }.toSet()
    }
    
    /**
     * Сохранить выбранные валюты
     */
    fun saveSelectedCurrencies(currencies: Set<Currency>) {
        val codes = currencies.map { it.code }.toSet()
        prefs.edit().putStringSet(KEY_SELECTED_CURRENCIES, codes).apply()
        _selectedCurrencies.value = currencies
    }
    
    /**
     * Получить текущие выбранные валюты (синхронно)
     */
    fun getSelectedCurrenciesSync(): Set<Currency> {
        return _selectedCurrencies.value
    }
}
