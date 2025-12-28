# TravelCost Comparator - MVP (Этап 1)

Android-приложение для конвертации валют с чистой архитектурой и Jetpack Compose.

## 🏗️ Архитектура

Проект следует принципам **Clean Architecture** с разделением на слои:

### Структура пакетов

```
com.iampopovich.travelcost/
├── core/                          # Базовые компоненты
│   └── di/                        # Hilt DI модули
│       └── CoreModule.kt          # Coroutines scopes
│
├── features/                      # Feature-модули
│   └── converter/                 # Фича конвертации валют
│       ├── data/                  # Data Layer
│       │   ├── StaticExchangeRatesRepository.kt
│       │   └── ConverterDataModule.kt
│       ├── domain/                # Domain Layer
│       │   ├── Currency.kt        # Enum валют
│       │   ├── ExchangeRatesRepository.kt
│       │   └── ConvertCurrencyUseCase.kt
│       └── presentation/          # Presentation Layer
│           ├── ConverterState.kt
│           ├── ConverterViewModel.kt
│           ├── ConverterScreen.kt
│           └── components/
│               ├── CurrencyInputField.kt
│               └── ConversionResults.kt
│
└── TravelCostApp.kt              # Application класс
```

## ✅ Реализованные функции (Этап 1)

### Основной функционал
- ✅ Конвертация валюты с поддержкой 5 валют (RUB, THB, AMD, GEL, MYR)
- ✅ Выбор базовой валюты из dropdown списка
- ✅ Автоматический пересчет при изменении суммы
- ✅ Отображение результатов в красивых карточках
- ✅ Работает без интернета (статические курсы)

### Технический стек
- **Язык**: Kotlin 2.0.21
- **UI**: Jetpack Compose (Material 3)
- **DI**: Hilt 2.50
- **Архитектура**: Clean Architecture + MVVM
- **Async**: Coroutines + Flow
- **Тестирование**: JUnit 4 + MockK + Coroutines Test

### Архитектурные решения

#### 1. Clean Architecture
- **Domain Layer**: Чистый Kotlin без Android зависимостей
- **Data Layer**: Реализация репозиториев и источников данных
- **Presentation Layer**: ViewModel + Composable UI

#### 2. Dependency Injection (Hilt)
```kotlin
@HiltAndroidApp
class TravelCostApp : Application()

@HiltViewModel
class ConverterViewModel @Inject constructor(
    private val convertCurrencyUseCase: ConvertCurrencyUseCase
)
```

#### 3. State Management
```kotlin
data class ConverterState(
    val amount: String = "",
    val baseCurrency: Currency = Currency.RUB,
    val targetCurrencies: List<Currency> = listOf(...),
    val conversionResults: Map<Currency, Double> = emptyMap(),
    val isLoading: Boolean = false,
    val error: String? = null
)
```

#### 4. Use Case Pattern
```kotlin
class ConvertCurrencyUseCase @Inject constructor(
    private val ratesRepository: ExchangeRatesRepository
) {
    suspend operator fun invoke(
        amount: Double,
        baseCurrency: Currency,
        targetCurrencies: List<Currency>
    ): Result<Map<Currency, Double>>
}
```

## 🧪 Тестирование

### Unit тесты
Файл: `ConvertCurrencyUseCaseTest.kt`

Покрытие:
- ✅ Успешная конвертация одной валюты
- ✅ Конвертация нескольких валют одновременно
- ✅ Обработка нулевой суммы
- ✅ Обработка ошибок репозитория
- ✅ Использование дефолтного курса (1.0) при отсутствии данных
- ✅ Корректная работа с разными базовыми валютами

Запуск тестов:
```bash
./gradlew test
```

## 🚀 Сборка и запуск

### Требования
- Android Studio Hedgehog (2023.1.1) или новее
- JDK 11 или выше
- Android SDK API 24+ (Android 7.0)

### Команды сборки

```bash
# Debug сборка
./gradlew assembleDebug

# Release сборка
./gradlew assembleRelease

# Запуск тестов
./gradlew test

# Установка на устройство
./gradlew installDebug
```

## 📊 Статические обменные курсы (на 28.12.2024)

Курсы заданы в `StaticExchangeRatesRepository`:

| Базовая → Целевая | Курс     |
|-------------------|----------|
| RUB → THB         | 1.15     |
| RUB → AMD         | 4.8      |
| RUB → GEL         | 0.035    |
| RUB → MYR         | 0.055    |
| THB → RUB         | 0.87     |
| ... и т.д.        | ...      |

## 🔮 Подготовка к Этапу 2

### Заложенные абстракции для расширения:

1. **Repository интерфейс** - легко заменить на API
```kotlin
interface ExchangeRatesRepository {
    suspend fun getExchangeRates(baseCurrency: Currency): Map<Currency, Double>
}

// Будущая реализация:
class RemoteExchangeRatesRepository @Inject constructor(
    private val apiService: ExchangeRatesApiService
) : ExchangeRatesRepository
```

2. **Hilt модули** - легкое переключение реализаций
```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class ConverterDataModule {
    @Binds
    @Singleton
    abstract fun bindExchangeRatesRepository(
        impl: StaticExchangeRatesRepository  // Заменить на RemoteExchangeRatesRepository
    ): ExchangeRatesRepository
}
```

3. **Feature-first структура** - добавление новых фич изолированно

4. **Use Case слой** - бизнес-логика не зависит от источника данных

## 📱 UI/UX

### Компоненты

1. **CurrencyInputField** - поле ввода с dropdown выбором валюты
2. **ConversionResults** - LazyColumn с карточками результатов
3. **ConverterScreen** - главный экран с Scaffold

### Material 3 Design
- Использует Theme.TravelCost
- Адаптивные цвета и типографика
- Карточки с elevation для результатов

## 🎯 Критерии готовности Этапа 1

- [x] Приложение запускается без интернета
- [x] Можно ввести сумму в RUB и увидеть конвертацию в 4 другие валюты
- [x] Можно изменить базовую валюту
- [x] Все компоненты покрыты unit-тестами
- [x] Сборка компилируется без ошибок
- [x] Используется Hilt для DI
- [x] Чистая архитектура с разделением слоев

## 📝 Технический долг (осознанный для MVP)

- Статические курсы валют (требуют ручного обновления)
- Нет сохранения настроек между сессиями
- Минимальный UI без анимаций
- Нет виджета для домашнего экрана
- Нет поддержки ландшафтной ориентации

---

**Следующий этап**: Интеграция с API обменных курсов, сохранение настроек, улучшение UI
