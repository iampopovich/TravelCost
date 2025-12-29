package com.iampopovich.travelcost.features.converter.presentation

import com.iampopovich.travelcost.features.converter.domain.Currency

/**
 * Состояние UI экрана конвертера валют
 * 
 * @property amount Введенная сумма для конвертации
 * @property baseCurrency Базовая валюта
 * @property conversionResults Результаты конвертации (валюта -> сконвертированная сумма)
 * @property isLoading Индикатор загрузки
 * @property error Сообщение об ошибке (null если ошибок нет)
 * @property lastUpdateTime Время последнего обновления курсов (в миллисекундах)
 */
data class ConverterState(
    val amount: String = "",
    val baseCurrency: Currency = Currency.RUB,
    val conversionResults: Map<Currency, Double> = emptyMap(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val lastUpdateTime: Long? = null
) {
    /**
     * Список целевых валют для конвертации (все валюты кроме базовой)
     * Автоматически генерируется из Currency.entries
     */
    val targetCurrencies: List<Currency>
        get() = Currency.entries.filter { it != baseCurrency }
}
