package com.iampopovich.travelcost.features.converter.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [CachedRatesEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun exchangeRatesDao(): ExchangeRatesDao
}
