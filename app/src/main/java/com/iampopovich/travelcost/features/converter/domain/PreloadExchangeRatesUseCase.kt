package com.iampopovich.travelcost.features.converter.domain

import android.util.Log
import javax.inject.Inject

/**
 * Use case для предзагрузки курсов валют при старте приложения
 * 
 * Загружает курсы для всех основных валют и кеширует их.
 * Это позволяет делать конвертацию без сетевых запросов во время использования приложения.
 */
class PreloadExchangeRatesUseCase @Inject constructor(
    private val repository: ExchangeRatesRepository
) {
    companion object {
        private const val TAG = "PreloadExchangeRates"
        
        /**
         * Основные валюты для предзагрузки
         * Загружаем курсы для наиболее часто используемых валют
         */
        private val CURRENCIES_TO_PRELOAD = listOf(
            Currency.RUB,
            Currency.USD,
            Currency.EUR,
            Currency.THB,
            Currency.GEL
        )
    }
    
    /**
     * Предзагрузить курсы валют
     * 
     * @return Result с количеством успешно загруженных валют
     */
    suspend operator fun invoke(): Result<Int> = try {
        Log.d(TAG, "Starting exchange rates preload...")
        
        var successCount = 0
        val errors = mutableListOf<String>()
        
        CURRENCIES_TO_PRELOAD.forEach { currency ->
            try {
                val rates = repository.getExchangeRates(currency)
                if (rates.isNotEmpty()) {
                    successCount++
                    Log.d(TAG, "Preloaded rates for ${currency.code}: ${rates.size} currencies")
                }
            } catch (e: Exception) {
                val errorMsg = "Failed to preload ${currency.code}: ${e.message}"
                Log.e(TAG, errorMsg, e)
                errors.add(errorMsg)
            }
        }
        
        if (successCount > 0) {
            Log.d(TAG, "Preload completed: $successCount/${CURRENCIES_TO_PRELOAD.size} currencies loaded")
            Result.success(successCount)
        } else {
            val errorMessage = "Failed to preload any currencies. Errors: ${errors.joinToString("; ")}"
            Log.e(TAG, errorMessage)
            Result.failure(Exception(errorMessage))
        }
    } catch (e: Exception) {
        Log.e(TAG, "Preload failed with exception", e)
        Result.failure(e)
    }
}
