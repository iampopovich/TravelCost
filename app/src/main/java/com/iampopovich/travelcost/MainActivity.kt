package com.iampopovich.travelcost

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.iampopovich.travelcost.features.converter.presentation.ConverterScreen
import com.iampopovich.travelcost.ui.theme.TravelCostTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TravelCostTheme {
                ConverterScreen()
            }
        }
    }
}