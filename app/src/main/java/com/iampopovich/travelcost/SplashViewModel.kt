package com.iampopovich.travelcost

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iampopovich.travelcost.features.converter.domain.PreloadExchangeRatesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel для Splash Screen
 * 
 * Управляет предзагрузкой курсов валют и переходом на главный экран
 */
@HiltViewModel
class SplashViewModel @Inject constructor(
    private val preloadExchangeRatesUseCase: PreloadExchangeRatesUseCase
) : ViewModel() {
    
    companion object {
        private const val TAG = "SplashViewModel"
        private const val MIN_SPLASH_DURATION_MS = 1000L // Минимальное время показа splash
    }
    
    private val _state = MutableStateFlow(SplashState())
    val state: StateFlow<SplashState> = _state.asStateFlow()
    
    /**
     * Запустить предзагрузку курсов валют
     */
    fun preloadRates() {
        viewModelScope.launch {
            _state.value = SplashState(isLoading = true)
            
            val startTime = System.currentTimeMillis()
            
            preloadExchangeRatesUseCase()
                .onSuccess { loadedCount ->
                    Log.d(TAG, "Successfully preloaded $loadedCount currencies")
                    
                    // Убедимся, что splash показывается минимальное время
                    val elapsed = System.currentTimeMillis() - startTime
                    if (elapsed < MIN_SPLASH_DURATION_MS) {
                        delay(MIN_SPLASH_DURATION_MS - elapsed)
                    }
                    
                    _state.value = SplashState(isCompleted = true)
                }
                .onFailure { error ->
                    Log.e(TAG, "Failed to preload rates", error)
                    _state.value = SplashState(
                        isLoading = false,
                        error = "Не удалось загрузить курсы валют. Проверьте подключение к интернету."
                    )
                }
        }
    }
    
    /**
     * Повторить попытку загрузки
     */
    fun retry() {
        preloadRates()
    }
}

/**
 * Состояние Splash Screen
 */
data class SplashState(
    val isLoading: Boolean = false,
    val isCompleted: Boolean = false,
    val error: String? = null
)
