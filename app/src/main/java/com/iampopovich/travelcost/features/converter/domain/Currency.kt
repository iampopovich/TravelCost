package com.iampopovich.travelcost.features.converter.domain

/**
 * Валюты для конвертации
 * 
 * @property code Код валюты (ISO 4217)
 * @property symbol Символ валюты
 * @property displayName Полное название валюты
 * @property country Страна использования
 */
enum class Currency(
    val code: String,
    val symbol: String,
    val displayName: String,
    val country: String
) {
    RUB("RUB", "₽", "Российский рубль", "🇷🇺 Россия"),
    THB("THB", "฿", "Тайский бат", "🇹🇭 Таиланд"),
    AMD("AMD", "֏", "Армянский драм", "🇦🇲 Армения"),
    GEL("GEL", "₾", "Грузинский лари", "🇬🇪 Грузия"),
    MYR("MYR", "RM", "Малайзийский ринггит", "🇲🇾 Малайзия"),
    USD("USD", "$", "Доллар США", "🇺🇸 США"),
    EUR("EUR", "€", "Евро", "🇪🇺 Европа"),
    GBP("GBP", "£", "Фунт стерлингов", "🇬🇧 Великобритания"),
    JPY("JPY", "¥", "Японская йена", "🇯🇵 Япония")
}
