package com.iampopovich.travelcost.core.di

import android.content.Context
import androidx.room.Room
import com.iampopovich.travelcost.features.converter.data.local.AppDatabase
import com.iampopovich.travelcost.features.converter.data.local.ExchangeRatesDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "travel_cost_db"
        ).build()
    }
    
    @Provides
    @Singleton
    fun provideExchangeRatesDao(database: AppDatabase): ExchangeRatesDao {
        return database.exchangeRatesDao()
    }
}
