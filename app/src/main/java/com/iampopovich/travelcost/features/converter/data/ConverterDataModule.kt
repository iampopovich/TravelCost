package com.iampopovich.travelcost.features.converter.data

import com.iampopovich.travelcost.features.converter.domain.ExchangeRatesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * DI модуль для data layer конвертера валют
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class ConverterDataModule {
    
    @Binds
    @Singleton
    abstract fun bindExchangeRatesRepository(
        impl: StaticExchangeRatesRepository
    ): ExchangeRatesRepository
}
