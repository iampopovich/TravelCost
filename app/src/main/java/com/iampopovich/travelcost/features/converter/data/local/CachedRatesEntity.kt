package com.iampopovich.travelcost.features.converter.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exchange_rates")
data class CachedRatesEntity(
    @PrimaryKey 
    val baseCurrency: String,
    val ratesJson: String,
    val timestamp: Long,
    val nextUpdateUnix: Long
)
