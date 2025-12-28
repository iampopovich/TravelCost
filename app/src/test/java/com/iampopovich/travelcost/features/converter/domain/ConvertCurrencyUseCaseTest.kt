package com.iampopovich.travelcost.features.converter.domain

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ConvertCurrencyUseCaseTest {
    
    private lateinit var mockRepository: ExchangeRatesRepository
    private lateinit var useCase: ConvertCurrencyUseCase
    
    @Before
    fun setup() {
        mockRepository = mockk()
        useCase = ConvertCurrencyUseCase(mockRepository)
    }
    
    @Test
    fun `when converting 100 RUB to THB should return correct amount`() = runTest {
        // Given
        val rates = mapOf(Currency.THB to 1.15)
        coEvery { mockRepository.getExchangeRates(Currency.RUB) } returns rates
        
        // When
        val result = useCase(
            amount = 100.0,
            baseCurrency = Currency.RUB,
            targetCurrencies = listOf(Currency.THB)
        )
        
        // Then
        assertTrue(result.isSuccess)
        val convertedAmounts = result.getOrNull()
        assertNotNull(convertedAmounts)
        assertEquals(115.0, convertedAmounts!![Currency.THB]!!, 0.01)
        coVerify(exactly = 1) { mockRepository.getExchangeRates(Currency.RUB) }
    }
    
    @Test
    fun `when converting to multiple currencies should return all results`() = runTest {
        // Given
        val rates = mapOf(
            Currency.THB to 1.15,
            Currency.AMD to 4.8,
            Currency.GEL to 0.035
        )
        coEvery { mockRepository.getExchangeRates(Currency.RUB) } returns rates
        
        // When
        val result = useCase(
            amount = 100.0,
            baseCurrency = Currency.RUB,
            targetCurrencies = listOf(Currency.THB, Currency.AMD, Currency.GEL)
        )
        
        // Then
        assertTrue(result.isSuccess)
        val convertedAmounts = result.getOrNull()
        assertNotNull(convertedAmounts)
        assertEquals(3, convertedAmounts!!.size)
        assertEquals(115.0, convertedAmounts[Currency.THB]!!, 0.01)
        assertEquals(480.0, convertedAmounts[Currency.AMD]!!, 0.01)
        assertEquals(3.5, convertedAmounts[Currency.GEL]!!, 0.01)
    }
    
    @Test
    fun `when converting zero amount should return zero results`() = runTest {
        // Given
        val rates = mapOf(Currency.THB to 1.15)
        coEvery { mockRepository.getExchangeRates(Currency.RUB) } returns rates
        
        // When
        val result = useCase(
            amount = 0.0,
            baseCurrency = Currency.RUB,
            targetCurrencies = listOf(Currency.THB)
        )
        
        // Then
        assertTrue(result.isSuccess)
        val convertedAmounts = result.getOrNull()
        assertNotNull(convertedAmounts)
        assertEquals(0.0, convertedAmounts!![Currency.THB]!!, 0.01)
    }
    
    @Test
    fun `when repository throws exception should return failure result`() = runTest {
        // Given
        val exception = RuntimeException("Network error")
        coEvery { mockRepository.getExchangeRates(Currency.RUB) } throws exception
        
        // When
        val result = useCase(
            amount = 100.0,
            baseCurrency = Currency.RUB,
            targetCurrencies = listOf(Currency.THB)
        )
        
        // Then
        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }
    
    @Test
    fun `when rate not available for target currency should use default rate of 1`() = runTest {
        // Given - rates map doesn't contain GEL
        val rates = mapOf(Currency.THB to 1.15)
        coEvery { mockRepository.getExchangeRates(Currency.RUB) } returns rates
        
        // When
        val result = useCase(
            amount = 100.0,
            baseCurrency = Currency.RUB,
            targetCurrencies = listOf(Currency.THB, Currency.GEL)
        )
        
        // Then
        assertTrue(result.isSuccess)
        val convertedAmounts = result.getOrNull()
        assertNotNull(convertedAmounts)
        assertEquals(115.0, convertedAmounts!![Currency.THB]!!, 0.01)
        assertEquals(100.0, convertedAmounts[Currency.GEL]!!, 0.01) // Uses default rate of 1.0
    }
    
    @Test
    fun `when converting from THB to AMD should use correct base currency`() = runTest {
        // Given
        val rates = mapOf(Currency.AMD to 4.17)
        coEvery { mockRepository.getExchangeRates(Currency.THB) } returns rates
        
        // When
        val result = useCase(
            amount = 200.0,
            baseCurrency = Currency.THB,
            targetCurrencies = listOf(Currency.AMD)
        )
        
        // Then
        assertTrue(result.isSuccess)
        val convertedAmounts = result.getOrNull()
        assertNotNull(convertedAmounts)
        assertEquals(834.0, convertedAmounts!![Currency.AMD]!!, 0.01)
        coVerify(exactly = 1) { mockRepository.getExchangeRates(Currency.THB) }
    }
}
