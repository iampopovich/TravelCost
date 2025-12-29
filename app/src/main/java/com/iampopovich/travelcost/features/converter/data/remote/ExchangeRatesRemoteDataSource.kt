package com.iampopovich.travelcost.features.converter.data.remote

import com.iampopovich.travelcost.features.converter.domain.Currency

interface ExchangeRatesRemoteDataSource {
    suspend fun getLatestRates(baseCurrency: Currency): Result<ExchangeRatesResponse>
}
