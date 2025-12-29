package com.iampopovich.travelcost.features.converter.data.remote

sealed class NetworkException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class ConnectionError(message: String, cause: Throwable? = null) : NetworkException(message, cause)
    class TimeoutError(message: String) : NetworkException(message)
    class ApiError(message: String) : NetworkException(message)
    class RateLimitError(message: String) : NetworkException(message)
    class UnknownError(message: String, cause: Throwable? = null) : NetworkException(message, cause)
}
