package com.iampopovich.travelcost.features.converter.data.local

import android.util.Log
import com.iampopovich.travelcost.features.converter.domain.Currency
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

class ExchangeRatesCacheImpl @Inject constructor(
    private val dao: ExchangeRatesDao,
    private val json: Json
) : ExchangeRatesCache {
    
    companion object {
        private const val TAG = "ExchangeRatesCache"
        private const val CACHE_VALIDITY_HOURS = 24L
    }
    
    override suspend fun getRates(baseCurrency: Currency): CachedRatesData? {
        return try {
            val cached = dao.getRates(baseCurrency.code) ?: return null
            
            Log.d(TAG, "Found cached rates for ${baseCurrency.code}")
            
            CachedRatesData(
                baseCurrency = cached.baseCurrency,
                rates = json.decodeFromString(cached.ratesJson),
                timestamp = cached.timestamp,
                nextUpdateUnix = cached.nextUpdateUnix
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error reading cached rates", e)
            null
        }
    }
    
    override suspend fun saveRates(
        baseCurrency: Currency,
        rates: Map<String, Double>,
        nextUpdateUnix: Long
    ) {
        try {
            val entity = CachedRatesEntity(
                baseCurrency = baseCurrency.code,
                ratesJson = json.encodeToString(rates),
                timestamp = System.currentTimeMillis() / 1000,
                nextUpdateUnix = nextUpdateUnix
            )
            dao.insert(entity)
            Log.d(TAG, "Saved rates for ${baseCurrency.code}")
        } catch (e: Exception) {
            Log.e(TAG, "Error saving rates to cache", e)
        }
    }
    
    override fun isDataFresh(nextUpdateUnix: Long): Boolean {
        val currentTime = System.currentTimeMillis() / 1000
        return nextUpdateUnix > currentTime
    }
}
