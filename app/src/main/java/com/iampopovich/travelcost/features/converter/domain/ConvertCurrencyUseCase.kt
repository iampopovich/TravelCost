package com.iampopovich.travelcost.features.converter.domain

import javax.inject.Inject

/**
 * Use Case для конвертации валюты
 * 
 * Выполняет конвертацию заданной суммы из базовой валюты в список целевых валют
 */
class ConvertCurrencyUseCase @Inject constructor(
    private val ratesRepository: ExchangeRatesRepository
) {
    /**
     * Конвертировать сумму из базовой валюты в целевые
     * 
     * @param amount Сумма для конвертации
     * @param baseCurrency Базовая валюта
     * @param targetCurrencies Список целевых валют
     * @return Result с результатами конвертации (валюта -> сконвертированная сумма)
     */
    suspend operator fun invoke(
        amount: Double,
        baseCurrency: Currency,
        targetCurrencies: List<Currency>
    ): Result<Map<Currency, Double>> = try {
        val rates = ratesRepository.getExchangeRates(baseCurrency)
        val results = targetCurrencies.associateWith { target ->
            amount * (rates[target] ?: 1.0)
        }
        Result.success(results)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
