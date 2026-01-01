package com.iampopovich.travelcost.navigation

/**
 * Навигационные маршруты приложения
 */
sealed class NavDestinations(val route: String) {
    data object Converter : NavDestinations("converter")
    data object Settings : NavDestinations("settings")
}
