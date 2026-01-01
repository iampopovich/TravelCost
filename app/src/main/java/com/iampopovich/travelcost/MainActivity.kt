package com.iampopovich.travelcost

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home;
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.iampopovich.travelcost.features.converter.presentation.ConverterScreen
import com.iampopovich.travelcost.features.settings.SettingsScreen
import com.iampopovich.travelcost.navigation.NavDestinations
import com.iampopovich.travelcost.ui.theme.TravelCostTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TravelCostTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    
    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                
                NavigationBarItem(
                    icon = { 
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Конвертер"
                        )
                    },
                    label = { Text("Конвертер") },
                    selected = currentDestination?.hierarchy?.any { it.route == NavDestinations.Converter.route } == true,
                    onClick = {
                        navController.navigate(NavDestinations.Converter.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                
                NavigationBarItem(
                    icon = { 
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Настройки"
                        )
                    },
                    label = { Text("Настройки") },
                    selected = currentDestination?.hierarchy?.any { it.route == NavDestinations.Settings.route } == true,
                    onClick = {
                        navController.navigate(NavDestinations.Settings.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavDestinations.Converter.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavDestinations.Converter.route) {
                ConverterScreen()
            }
            composable(NavDestinations.Settings.route) {
                SettingsScreen()
            }
        }
    }
}