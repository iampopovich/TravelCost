package com.iampopovich.travelcost.features.converter.data

import com.iampopovich.travelcost.core.di.IoDispatcher
import com.iampopovich.travelcost.features.converter.data.local.ExchangeRatesCache
import com.iampopovich.travelcost.features.converter.data.local.ExchangeRatesCacheImpl
import com.iampopovich.travelcost.features.converter.data.local.ExchangeRatesDao
import com.iampopovich.travelcost.features.converter.data.remote.ExchangeRatesApi
import com.iampopovich.travelcost.features.converter.data.remote.ExchangeRatesRemoteDataSource
import com.iampopovich.travelcost.features.converter.data.repository.ExchangeRatesRepositoryImpl
import com.iampopovich.travelcost.features.converter.domain.ExchangeRatesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.serialization.json.Json
import javax.inject.Singleton

/**
 * DI модуль для data layer конвертера валют
 */
@Module
@InstallIn(SingletonComponent::class)
object ConverterDataModule {
    
    @Provides
    @Singleton
    fun provideExchangeRatesRemoteDataSource(
        httpClient: HttpClient
    ): ExchangeRatesRemoteDataSource = ExchangeRatesApi(httpClient)
    
    @Provides
    @Singleton
    fun provideExchangeRatesCache(
        dao: ExchangeRatesDao,
        json: Json
    ): ExchangeRatesCache = ExchangeRatesCacheImpl(dao, json)
    
    @Provides
    @Singleton
    fun provideExchangeRatesRepository(
        remoteDataSource: ExchangeRatesRemoteDataSource,
        cache: ExchangeRatesCache,
        @IoDispatcher ioDispatcher: CoroutineDispatcher
    ): ExchangeRatesRepository = ExchangeRatesRepositoryImpl(
        remoteDataSource = remoteDataSource,
        cache = cache,
        ioDispatcher = ioDispatcher
    )
}

