package com.iampopovich.travelcost.features.converter.data.remote

import android.util.Log
import com.iampopovich.travelcost.features.converter.domain.Currency
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.http.HttpStatusCode
import javax.inject.Inject

class ExchangeRatesApi @Inject constructor(
    private val httpClient: HttpClient
) : ExchangeRatesRemoteDataSource {
    
    companion object {
        private const val BASE_URL = "https://open.er-api.com/v6/latest/"
        private const val TAG = "ExchangeRatesApi"
    }
    
    override suspend fun getLatestRates(baseCurrency: Currency): Result<ExchangeRatesResponse> = 
        try {
            Log.d(TAG, "Fetching rates for ${baseCurrency.code}")
            val response = httpClient.get("$BASE_URL${baseCurrency.code}")
            val body = response.body<ExchangeRatesResponse>()
            
            if (body.result != "success") {
                Result.failure(
                    NetworkException.ApiError("API error: ${body.errorType ?: "Unknown error"}")
                )
            } else {
                Log.d(TAG, "Successfully fetched rates for ${baseCurrency.code}")
                Result.success(body)
            }
        } catch (e: ClientRequestException) {
            Log.e(TAG, "Client error: ${e.response.status}", e)
            when (e.response.status) {
                HttpStatusCode.TooManyRequests -> {
                    Result.failure(
                        NetworkException.RateLimitError(
                            "Rate limit exceeded. Please try again in 20 minutes."
                        )
                    )
                }
                else -> {
                    Result.failure(
                        NetworkException.ApiError("Client error: ${e.response.status}")
                    )
                }
            }
        } catch (e: ServerResponseException) {
            Log.e(TAG, "Server error: ${e.response.status}", e)
            Result.failure(
                NetworkException.ApiError("Server error: ${e.response.status}")
            )
        } catch (e: HttpRequestTimeoutException) {
            Log.e(TAG, "Request timeout", e)
            Result.failure(
                NetworkException.TimeoutError("Request timed out. Please check your internet connection.")
            )
        } catch (e: Exception) {
            Log.e(TAG, "Unknown error", e)
            Result.failure(
                NetworkException.UnknownError("Failed to fetch rates: ${e.message}", e)
            )
        }
}
