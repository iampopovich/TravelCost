package com.iampopovich.travelcost.features.converter.data.repository

import com.iampopovich.travelcost.features.converter.data.local.ExchangeRatesCache
import com.iampopovich.travelcost.features.converter.data.remote.ExchangeRatesRemoteDataSource
import com.iampopovich.travelcost.features.converter.domain.Currency
import com.iampopovich.travelcost.features.converter.domain.ExchangeRatesRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ExchangeRatesRepositoryImpl @Inject constructor(
    private val remoteDataSource: ExchangeRatesRemoteDataSource,
    private val cache: ExchangeRatesCache,
    private val ioDispatcher: CoroutineDispatcher
) : ExchangeRatesRepository {
    
    companion object {
        private const val TAG = "ExchangeRatesRepository"
    }
    
    override suspend fun getExchangeRates(baseCurrency: Currency): Map<Currency, Double> {
        return withContext(ioDispatcher) {
            // Step 1: Try to get from cache
            val cachedData = cache.getRates(baseCurrency)
            if (cachedData != null && cache.isDataFresh(cachedData.nextUpdateUnix)) {
                return@withContext mapApiResponseToCurrencies(cachedData.rates, baseCurrency)
            }
            
            // Step 2: If cache is stale or absent - fetch from network
            return@withContext fetchAndCacheRates(baseCurrency)
        }
    }
    
    private suspend fun fetchAndCacheRates(baseCurrency: Currency): Map<Currency, Double> {
        val result = remoteDataSource.getLatestRates(baseCurrency)
        
        return result.fold(
            onSuccess = { response ->
                // Save to cache
                cache.saveRates(
                    baseCurrency = baseCurrency,
                    rates = response.rates,
                    nextUpdateUnix = response.timeNextUpdateUnix
                )
                
                mapApiResponseToCurrencies(response.rates, baseCurrency)
            },
            onFailure = { exception ->
                // Step 3: If network unavailable - try to use stale cache
                val cachedData = cache.getRates(baseCurrency)
                if (cachedData != null) {
                    mapApiResponseToCurrencies(cachedData.rates, baseCurrency)
                } else {
                    throw exception
                }
            }
        )
    }
    
    private fun mapApiResponseToCurrencies(
        rates: Map<String, Double>,
        baseCurrency: Currency
    ): Map<Currency, Double> {
        return Currency.entries.mapNotNull { targetCurrency ->
            if (targetCurrency == baseCurrency) {
                null // Skip base currency
            } else {
                val rate = rates[targetCurrency.code]
                if (rate != null) {
                    targetCurrency to rate
                } else {
                    null
                }
            }
        }.toMap()
    }
}
