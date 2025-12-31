package com.iampopovich.travelcost

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.iampopovich.travelcost.ui.theme.TravelCostTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * Splash Screen Activity
 * 
 * Отображается при запуске приложения и выполняет предзагрузку курсов валют.
 * После завершения загрузки автоматически переходит на главный экран.
 */
@SuppressLint("CustomSplashScreen")
@AndroidEntryPoint
class SplashActivity : ComponentActivity() {
    
    private val viewModel: SplashViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            TravelCostTheme {
                SplashScreen(
                    state = viewModel.state.collectAsState().value,
                    onRetry = { viewModel.retry() },
                    onSkip = { navigateToMain() }
                )
            }
        }
        
        // Наблюдаем за состоянием и переходим на главный экран после загрузки
        lifecycleScope.launch {
            viewModel.state.collect { state ->
                if (state.isCompleted) {
                    navigateToMain()
                }
            }
        }
        
        // Запускаем предзагрузку
        viewModel.preloadRates()
    }
    
    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}

@Composable
private fun SplashScreen(
    state: SplashState,
    onRetry: () -> Unit,
    onSkip: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Название приложения
            Text(
                text = "Travel Cost",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            // Индикатор состояния
            when {
                state.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Загрузка курсов валют...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                state.error != null -> {
                    Text(
                        text = state.error,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    
                    Button(
                        onClick = onRetry,
                        modifier = Modifier.padding(top = 16.dp)
                    ) {
                        Text("Повторить")
                    }
                    
                    TextButton(
                        onClick = onSkip,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text("Продолжить с кешем")
                    }
                }
            }
        }
    }
}
