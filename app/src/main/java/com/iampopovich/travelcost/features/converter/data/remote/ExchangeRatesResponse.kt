package com.iampopovich.travelcost.features.converter.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExchangeRatesResponse(
    @SerialName("result")
    val result: String,
    @SerialName("time_next_update_unix")
    val timeNextUpdateUnix: Long,
    @SerialName("base_code")
    val baseCode: String,
    @SerialName("rates")
    val rates: Map<String, Double>,
    @SerialName("error-type")
    val errorType: String? = null
)
