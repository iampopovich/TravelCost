package com.iampopovich.travelcost.features.converter.presentation

import com.iampopovich.travelcost.features.converter.domain.Currency

/**
 * Состояние UI экрана конвертера валют
 * 
 * @property amount Введенная сумма для конвертации
 * @property baseCurrency Базовая валюта
 * @property selectedCurrencies Валюты, выбранные пользователем в настройках
 * @property conversionResults Результаты конвертации (валюта -> сконвертированная сумма)
 * @property isLoading Индикатор загрузки
 * @property error Сообщение об ошибке (null если ошибок нет)
 * @property lastUpdateTime Время последнего обновления курсов (в миллисекундах)
 */
data class ConverterState(
    val amount: String = "",
    val baseCurrency: Currency = Currency.RUB,
    val selectedCurrencies: Set<Currency> = Currency.entries.toSet(),
    val conversionResults: Map<Currency, Double> = emptyMap(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val lastUpdateTime: Long? = null
) {
    /**
     * Список целевых валют для конвертации
     * Фильтруется по выбранным пользователем валютам (исключая базовую)
     */
    val targetCurrencies: List<Currency>
        get() = selectedCurrencies.filter { it != baseCurrency }
    
    /**
     * Список валют для выбора базовой валюты
     * Включает только выбранные пользователем валюты
     */
    val availableCurrencies: List<Currency>
        get() = selectedCurrencies.toList().sortedBy { it.code }
}
