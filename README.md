# StockFlow

An Android app for fetching and displaying real-time stock data, built as a playground for exploring Kotlin concurrency primitives.

## What This Demonstrates

| Concept | Where | What It Does |
|---------|-------|-------------|
| **StateFlow** | `MainViewModel` | Holds UI state; the Compose UI collects it via `collectAsState()`. Always has a current value, conflates, and replays the latest to new collectors. |
| **Cold Flow** | `StockRepository.getStockFlow()` | Polls stock data at a fixed interval. Each collector gets its own independent stream. Cancels automatically when the collector's scope ends. |
| **Flow.combine** | `WatchStocksUseCase.watchMultiple()` | Merges multiple independent stock Flows into one stream, emitting whenever any stock updates. |
| **Channel** | `StockRepository.stockEventChannel` | A hot producer-consumer queue for one-off stock search events. The ViewModel sends symbols into it; a consumer coroutine processes them. |
| **consumeAsFlow** | `MainViewModel.processChannelEvents()` | Bridges Channel → Flow so the ViewModel can collect search events in a structured way. |
| **viewModelScope** | `MainViewModel` | All coroutines are scoped to the ViewModel lifecycle — auto-cancelled on ViewModel clear. |

## Architecture

```
data/
  api/           → Ktor HTTP client hitting Yahoo Finance API
  model/         → Serialization DTOs
  repository/    → StockRepository (Flow + Channel patterns)
domain/
  model/         → Clean domain models (Stock, PricePoint)
  usecase/       → WatchStocksUseCase (Flow combining)
presentation/
  main/          → MainActivity, MainViewModel (StateFlow + Channel consumer)
  components/    → Compose UI (list, detail, chart)
  theme/         → Material 3 theming
```

## Tech Stack

- **Kotlin** with **Coroutines**, **Flow**, **StateFlow**, **Channels**
- **Jetpack Compose** with Material 3
- **Ktor** HTTP client with Kotlin Serialization
- **Yahoo Finance API** (no API key required)

## Getting Started

1. Open the project in Android Studio
2. Sync Gradle
3. Run on an emulator or device (API 26+)

The app will start fetching data for a default watchlist (AAPL, GOOGL, MSFT, AMZN, TSLA). Use the search bar to look up any stock symbol and add it to your watchlist.

## Ideas to Explore

- Add `SharedFlow` for one-time events (snackbar, navigation)
- Replace polling with `callbackFlow` wrapping a WebSocket
- Add `Mutex` or `Semaphore` to rate-limit API calls
- Use `select` to race multiple Channels
- Add `flowOn(Dispatchers.IO)` and observe thread switching
- Implement retry with `Flow.retryWhen`
