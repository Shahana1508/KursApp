# 💱 KursApp

**KursApp** is a modern Android currency converter and exchange rate history application built with **Kotlin**, **Jetpack Compose**, and **Clean Architecture**. It allows users to perform real-time currency conversions and track 30-day historical exchange rate trends through interactive charts.

---

## ✨ Features

### 1. 🔄 Converter Screen
* **Real-Time Currency Conversion:** Enter any amount and select `From` and `To` currencies to view instant conversion results.
* **Comprehensive Currency Picker:** Browse and select from a wide list of global currencies (e.g., AZN, USD, AED, EUR, etc.).
* **One-Tap Swap:** Quickly swap the selected `From` and `To` currencies with a single button click.
* **Exchange Rate Date:** Displays the date of the active exchange rate used for the calculation.

### 2. 📈 Rate History Screen
* **30-Day Historical Rates:** View exchange rate performance over the past 30 days for the selected currency pair (e.g., `AZN / USD`).
* **Key Metrics:**
  * **Current Exchange Rate**
  * **30-Day Minimum & Maximum** rates
  * **Percentage Change** over the 30-day period (e.g., `0.01%`)
* **Interactive Line Chart:** Visualizes daily rate fluctuations across the 30-day timeline.

---
## Screenshots
<img width="1080" height="2400" alt="Screenshot_20261215_103323" src="https://github.com/user-attachments/assets/b06af5df-5224-42e6-bff4-36e9bcda1999" />
<img width="1080" height="2400" alt="Screenshot_20261215_103311" src="https://github.com/user-attachments/assets/5a64c5fe-1f76-4c04-80e2-da7eb1208d1e" />
<img width="1080" height="2400" alt="Screenshot_20261215_103250" src="https://github.com/user-attachments/assets/917ee645-0f34-4a05-b747-35c1c4f6c702" />
<img width="1080" height="2400" alt="Screenshot_20261215_103135" src="https://github.com/user-attachments/assets/8d26d8f7-c866-4c29-bfc3-1ef1e1f749d0" />


## 🏗️ Architecture & Project Structure

The project follows **Clean Architecture** and **Unidirectional Data Flow (MVI / MVVM)** principles, separating data, domain, and presentation layers:

```text
az.example.kurs
├── data
│   ├── local           # In-memory and persistent local caching
│   ├── mapper          # Data-to-Domain mappers (CurrencyMapper)
│   ├── model           # Network DTOs and API wrappers (ApiResult, CurrencyDto, RateDto)
│   ├── remote          # Remote API services and networking
│   └── repository      # Repository implementations
├── di                  # Dependency Injection (AppContainer - Manual DI)
├── domain
│   ├── model           # Core business models (Currency, CurrencyPair, ExchangeRate, RateTrend, etc.)
│   ├── repository      # Repository interfaces (CurrencyRepository, RateRepository, PreferencesRepository)
│   └── usecase         # Business logic use cases:
│                       # - ConvertAmountUseCase
│                       # - GetCurrenciesUseCase
│                       # - GetRateTrendUseCase
│                       # - ParseAmountUseCase
└── ui
    ├── converter       # Converter screen (Screen, ViewModel, State, Action, Effect)
    ├── currency_picker # Currency selection components
    ├── navigation      # Jetpack Compose Navigation (KursNavHost, KursRoutes)
    ├── rate_history    # Rate history and chart screen
    └── theme           # Material 3 colors, typography, and app theme
