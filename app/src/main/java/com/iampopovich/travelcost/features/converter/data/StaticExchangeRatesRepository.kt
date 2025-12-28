package com.iampopovich.travelcost.features.converter.data

import com.iampopovich.travelcost.features.converter.domain.Currency
import com.iampopovich.travelcost.features.converter.domain.ExchangeRatesRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Реализация репозитория со статическими курсами валют (для MVP)
 * 
 * Содержит актуальные курсы валют на основе данных ЦБ РФ от 27.12.2025.
 * В будущем заменяется на RemoteExchangeRatesRepository с API
 */
@Singleton
class StaticExchangeRatesRepository @Inject constructor() : ExchangeRatesRepository {
    
    /**
     * Статические курсы обмена (ЦБ РФ на 27.12.2025)
     * Источник: https://www.cbr.ru/currency_base/daily/
     * 
     * Базовые курсы к рублю:
     * - 10 THB = 25.0080 RUB → 1 THB = 2.5008 RUB
     * - 100 AMD = 20.3666 RUB → 1 AMD = 0.203666 RUB  
     * - 1 GEL = 28.8112 RUB
     * - 1 MYR ≈ 17.50 RUB (расчетный, через USD)
     * - 1 USD = 77.6923 RUB
     * - 1 EUR = 91.2066 RUB
     * - 1 GBP = 104.7603 RUB
     */
    private val staticRates = mapOf(
        Currency.RUB to mapOf(
            Currency.THB to 0.3999,   // 1 RUB = 0.3999 THB (1 / 2.5008)
            Currency.AMD to 4.9100,   // 1 RUB = 4.91 AMD (1 / 0.203666)
            Currency.GEL to 0.0347,   // 1 RUB = 0.0347 GEL (1 / 28.8112)
            Currency.MYR to 0.0571,   // 1 RUB = 0.0571 MYR (1 / 17.5)
            Currency.USD to 0.0129,   // 1 RUB = 0.0129 USD (1 / 77.6923)
            Currency.EUR to 0.0110,   // 1 RUB = 0.0110 EUR (1 / 91.2066)
            Currency.GBP to 0.0095    // 1 RUB = 0.0095 GBP (1 / 104.7603) 
        ),
        Currency.THB to mapOf(
            Currency.RUB to 2.5008,   // 1 THB = 2.5008 RUB
            Currency.AMD to 12.2783,  // 1 THB = 12.28 AMD (2.5008 / 0.203666)
            Currency.GEL to 0.0868,   // 1 THB = 0.0868 GEL (2.5008 / 28.8112)
            Currency.MYR to 0.1429,   // 1 THB = 0.1429 MYR (2.5008 / 17.5)
            Currency.USD to 0.0322,   // 1 THB = 0.0322 USD (2.5008 / 77.6923)
            Currency.EUR to 0.0274,   // 1 THB = 0.0274 EUR (2.5008 / 91.2066)
            Currency.GBP to 0.0239    // 1 THB = 0.0239 GBP (2.5008 / 104.7603)
        ),
        Currency.AMD to mapOf(
            Currency.RUB to 0.2037,   // 1 AMD = 0.2037 RUB
            Currency.THB to 0.0815,   // 1 AMD = 0.0815 THB (0.203666 / 2.5008)
            Currency.GEL to 0.0071,   // 1 AMD = 0.0071 GEL (0.203666 / 28.8112)
            Currency.MYR to 0.0116,   // 1 AMD = 0.0116 MYR (0.203666 / 17.5)
            Currency.USD to 0.0026,   // 1 AMD = 0.0026 USD (0.203666 / 77.6923)
            Currency.EUR to 0.0022,   // 1 AMD = 0.0022 EUR (0.203666 / 91.2066)
            Currency.GBP to 0.0019    // 1 AMD = 0.0019 GBP (0.203666 / 104.7603)
        ),
        Currency.GEL to mapOf(
            Currency.RUB to 28.8112,  // 1 GEL = 28.8112 RUB
            Currency.THB to 11.5216,  // 1 GEL = 11.52 THB (28.8112 / 2.5008)
            Currency.AMD to 141.4617, // 1 GEL = 141.46 AMD (28.8112 / 0.203666)
            Currency.MYR to 1.6464,   // 1 GEL = 1.6464 MYR (28.8112 / 17.5)
            Currency.USD to 0.3709,   // 1 GEL = 0.3709 USD (28.8112 / 77.6923)
            Currency.EUR to 0.3159,   // 1 GEL = 0.3159 EUR (28.8112 / 91.2066)
            Currency.GBP to 0.2750    // 1 GEL = 0.2750 GBP (28.8112 / 104.7603)
        ),
        Currency.MYR to mapOf(
            Currency.RUB to 17.5000,  // 1 MYR = 17.5 RUB (расчетный)
            Currency.THB to 6.9972,   // 1 MYR = 6.9972 THB (17.5 / 2.5008)
            Currency.AMD to 85.9252,  // 1 MYR = 85.93 AMD (17.5 / 0.203666)
            Currency.GEL to 0.6074,   // 1 MYR = 0.6074 GEL (17.5 / 28.8112)
            Currency.USD to 0.2253,   // 1 MYR = 0.2253 USD (17.5 / 77.6923)
            Currency.EUR to 0.1919,   // 1 MYR = 0.1919 EUR (17.5 / 91.2066)
            Currency.GBP to 0.1670    // 1 MYR = 0.1670 GBP (17.5 / 104.7603)
        ),
        Currency.USD to mapOf(
            Currency.RUB to 77.6923,  // 1 USD = 77.6923 RUB
            Currency.THB to 31.0746,  // 1 USD = 31.07 THB (77.6923 / 2.5008)
            Currency.AMD to 381.4633, // 1 USD = 381.46 AMD (77.6923 / 0.203666)
            Currency.GEL to 2.6966,   // 1 USD = 2.6966 GEL (77.6923 / 28.8112)
            Currency.MYR to 4.4395,   // 1 USD = 4.4395 MYR (77.6923 / 17.5)
            Currency.EUR to 0.8518,   // 1 USD = 0.8518 EUR (77.6923 / 91.2066)
            Currency.GBP to 0.7416    // 1 USD = 0.7416 GBP (77.6923 / 104.7603)
        ),
        Currency.EUR to mapOf(
            Currency.RUB to 91.2066,  // 1 EUR = 91.2066 RUB
            Currency.THB to 36.4693,  // 1 EUR = 36.47 THB (91.2066 / 2.5008)
            Currency.AMD to 447.8378, // 1 EUR = 447.84 AMD (91.2066 / 0.203666)
            Currency.GEL to 3.1656,   // 1 EUR = 3.1656 GEL (91.2066 / 28.8112)
            Currency.MYR to 5.2118,   // 1 EUR = 5.2118 MYR (91.2066 / 17.5)
            Currency.USD to 1.1739,   // 1 EUR = 1.1739 USD (91.2066 / 77.6923)
            Currency.GBP to 0.8704    // 1 EUR = 0.8704 GBP (91.2066 / 104.7603)
        ),
        Currency.GBP to mapOf(
            Currency.RUB to 104.7603, // 1 GBP = 104.7603 RUB
            Currency.THB to 41.8932,  // 1 GBP = 41.89 THB (104.7603 / 2.5008)
            Currency.AMD to 514.3523, // 1 GBP = 514.35 AMD (104.7603 / 0.203666)
            Currency.GEL to 3.6364,   // 1 GBP = 3.6364 GEL (104.7603 / 28.8112)
            Currency.MYR to 5.9863,   // 1 GBP = 5.9863 MYR (104.7603 / 17.5)
            Currency.USD to 1.3486,   // 1 GBP = 1.3486 USD (104.7603 / 77.6923)
            Currency.EUR to 1.1488    // 1 GBP = 1.1488 EUR (104.7603 / 91.2066)
        )
    )
    
    override suspend fun getExchangeRates(baseCurrency: Currency): Map<Currency, Double> {
        return staticRates[baseCurrency] ?: emptyMap()
    }
}
