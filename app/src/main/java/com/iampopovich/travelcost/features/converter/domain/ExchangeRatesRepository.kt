package com.iampopovich.travelcost.features.converter.domain

/**
 * Репозиторий для получения обменных курсов валют
 */
interface ExchangeRatesRepository {
    /**
     * Получить обменные курсы для базовой валюты
     * 
     * @param baseCurrency Базовая валюта для конвертации
     * @return Map с курсами для целевых валют
     */
    suspend fun getExchangeRates(baseCurrency: Currency): Map<Currency, Double>
}
