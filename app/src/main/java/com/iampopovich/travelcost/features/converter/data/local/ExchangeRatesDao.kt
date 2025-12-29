package com.iampopovich.travelcost.features.converter.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ExchangeRatesDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cachedRates: CachedRatesEntity)
    
    @Query("SELECT * FROM exchange_rates WHERE baseCurrency = :baseCurrency")
    suspend fun getRates(baseCurrency: String): CachedRatesEntity?
    
    @Query("SELECT * FROM exchange_rates WHERE timestamp > :minTimestamp")
    suspend fun getFreshRates(minTimestamp: Long): List<CachedRatesEntity>
    
    @Query("DELETE FROM exchange_rates WHERE timestamp < :maxAge")
    suspend fun deleteOldRates(maxAge: Long)
}
