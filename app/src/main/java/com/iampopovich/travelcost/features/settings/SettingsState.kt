package com.iampopovich.travelcost.features.settings

import com.iampopovich.travelcost.features.converter.domain.Currency

/**
 * Состояние экрана настроек
 * 
 * @property selectedCurrencies Набор валют, выбранных пользователем
 */
data class SettingsState(
    val selectedCurrencies: Set<Currency> = emptySet()
)
