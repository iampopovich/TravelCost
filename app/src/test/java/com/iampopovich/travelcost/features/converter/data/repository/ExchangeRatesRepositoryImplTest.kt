package com.iampopovich.travelcost.features.converter.data.repository

import com.iampopovich.travelcost.features.converter.data.local.CachedRatesData
import com.iampopovich.travelcost.features.converter.data.local.ExchangeRatesCache
import com.iampopovich.travelcost.features.converter.data.remote.ExchangeRatesRemoteDataSource
import com.iampopovich.travelcost.features.converter.data.remote.ExchangeRatesResponse
import com.iampopovich.travelcost.features.converter.data.remote.NetworkException
import com.iampopovich.travelcost.features.converter.domain.Currency
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ExchangeRatesRepositoryImplTest {
    
    private lateinit var remoteDataSource: ExchangeRatesRemoteDataSource
    private lateinit var cache: ExchangeRatesCache
    private lateinit var repository: ExchangeRatesRepositoryImpl
    
    @Before
    fun setup() {
        remoteDataSource = mockk()
        cache = mockk(relaxed = true)
        repository = ExchangeRatesRepositoryImpl(
            remoteDataSource = remoteDataSource,
            cache = cache,
            ioDispatcher = Dispatchers.Unconfined
        )
    }
    
    @Test
    fun `when cache has fresh data should return cached rates`() = runTest {
        // Given
        val baseCurrency = Currency.RUB
        val cachedData = CachedRatesData(
            baseCurrency = "RUB",
            rates = mapOf("THB" to 1.15, "AMD" to 4.8, "USD" to 0.011),
            timestamp = System.currentTimeMillis() / 1000,
            nextUpdateUnix = System.currentTimeMillis() / 1000 + 24 * 3600
        )
        
        coEvery { cache.getRates(baseCurrency) } returns cachedData
        coEvery { cache.isDataFresh(cachedData.nextUpdateUnix) } returns true
        
        // When
        val result = repository.getExchangeRates(baseCurrency)
        
        // Then
        assertEquals(3, result.size)
        assertTrue(result.containsKey(Currency.THB))
        assertTrue(result.containsKey(Currency.AMD))
        assertTrue(result.containsKey(Currency.USD))
        assertEquals(1.15, result[Currency.THB]!!, 0.001)
        
        coVerify(exactly = 1) { cache.getRates(baseCurrency) }
        coVerify(exactly = 0) { remoteDataSource.getLatestRates(any()) }
    }
    
    @Test
    fun `when cache is stale should fetch from network and cache result`() = runTest {
        // Given
        val baseCurrency = Currency.RUB
        val networkResponse = ExchangeRatesResponse(
            result = "success",
            timeNextUpdateUnix = System.currentTimeMillis() / 1000 + 24 * 3600,
            baseCode = "RUB",
            rates = mapOf("THB" to 1.16, "AMD" to 4.9, "USD" to 0.012),
            errorType = null
        )
        
        coEvery { cache.getRates(baseCurrency) } returns null
        coEvery { remoteDataSource.getLatestRates(baseCurrency) } returns Result.success(networkResponse)
        
        // When
        val result = repository.getExchangeRates(baseCurrency)
        
        // Then
        assertEquals(3, result.size)
        assertEquals(1.16, result[Currency.THB]!!, 0.001)
        assertEquals(4.9, result[Currency.AMD]!!, 0.001)
        
        coVerify(exactly = 1) { remoteDataSource.getLatestRates(baseCurrency) }
        coVerify(exactly = 1) { 
            cache.saveRates(
                baseCurrency = baseCurrency,
                rates = networkResponse.rates,
                nextUpdateUnix = networkResponse.timeNextUpdateUnix
            ) 
        }
    }
    
    @Test
    fun `when network fails but cache has data should return cached rates`() = runTest {
        // Given
        val baseCurrency = Currency.RUB
        val cachedData = CachedRatesData(
            baseCurrency = "RUB",
            rates = mapOf("THB" to 1.15),
            timestamp = System.currentTimeMillis() / 1000 - 48 * 3600, // Stale cache
            nextUpdateUnix = System.currentTimeMillis() / 1000 - 24 * 3600
        )
        
        coEvery { cache.getRates(baseCurrency) } returns cachedData
        coEvery { cache.isDataFresh(cachedData.nextUpdateUnix) } returns false
        coEvery { remoteDataSource.getLatestRates(baseCurrency) } returns 
            Result.failure(NetworkException.ConnectionError("Network error"))
        
        // When
        val result = repository.getExchangeRates(baseCurrency)
        
        // Then
        assertEquals(1, result.size)
        assertEquals(1.15, result[Currency.THB]!!, 0.001)
        
        coVerify(exactly = 1) { remoteDataSource.getLatestRates(baseCurrency) }
        coVerify(exactly = 2) { cache.getRates(baseCurrency) } // Once for fresh check, once for fallback
    }
    
    @Test
    fun `when network fails and no cache should throw exception`() = runTest {
        // Given
        val baseCurrency = Currency.RUB
        
        coEvery { cache.getRates(baseCurrency) } returns null
        coEvery { remoteDataSource.getLatestRates(baseCurrency) } returns 
            Result.failure(NetworkException.ConnectionError("Network error"))
        
        // When/Then
        try {
            repository.getExchangeRates(baseCurrency)
            fail("Expected exception to be thrown")
        } catch (e: Exception) {
            assertTrue(e is NetworkException.ConnectionError)
        }
    }
    
    @Test
    fun `should filter out base currency from results`() = runTest {
        // Given
        val baseCurrency = Currency.RUB
        val networkResponse = ExchangeRatesResponse(
            result = "success",
            timeNextUpdateUnix = System.currentTimeMillis() / 1000 + 24 * 3600,
            baseCode = "RUB",
            rates = mapOf(
                "RUB" to 1.0,
                "THB" to 1.16,
                "USD" to 0.012
            ),
            errorType = null
        )
        
        coEvery { cache.getRates(baseCurrency) } returns null
        coEvery { remoteDataSource.getLatestRates(baseCurrency) } returns Result.success(networkResponse)
        
        // When
        val result = repository.getExchangeRates(baseCurrency)
        
        // Then
        assertFalse(result.containsKey(Currency.RUB))
        assertTrue(result.containsKey(Currency.THB))
        assertTrue(result.containsKey(Currency.USD))
    }
}
