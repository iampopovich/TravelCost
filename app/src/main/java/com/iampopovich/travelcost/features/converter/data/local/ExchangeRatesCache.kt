package com.iampopovich.travelcost.features.converter.data.local

import com.iampopovich.travelcost.features.converter.domain.Currency

interface ExchangeRatesCache {
    suspend fun getRates(baseCurrency: Currency): CachedRatesData?
    suspend fun saveRates(baseCurrency: Currency, rates: Map<String, Double>, nextUpdateUnix: Long)
    fun isDataFresh(nextUpdateUnix: Long): Boolean
}

data class CachedRatesData(
    val baseCurrency: String,
    val rates: Map<String, Double>,
    val timestamp: Long,
    val nextUpdateUnix: Long
)
