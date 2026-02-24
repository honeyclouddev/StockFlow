package com.honeyclouddev.stockflow.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.honeyclouddev.stockflow.domain.model.Stock
import com.honeyclouddev.stockflow.domain.usecase.WatchStocksUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Demonstrates:
 * - StateFlow: UI state holder that survives recomposition
 * - Flow collect: subscribing to a cold Flow from the repository
 * - Channel consumeAsFlow: processing one-off search events via Channel
 */
class MainViewModel(
    private val watchStocksUseCase: WatchStocksUseCase = WatchStocksUseCase()
) : ViewModel() {

    // --- STATEFLOW ---
    // MutableStateFlow holds the UI state. The UI collects the read-only StateFlow.
    // StateFlow always has a value (no null), replays the latest to new collectors,
    // and conflates — if the UI is slow, it skips intermediate values.
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private var watchJob: Job? = null

    init {
        startWatching()
        processChannelEvents()
    }

    // --- FLOW COLLECT ---
    // Launch a coroutine that collects from the combined stock Flow.
    // Each emission updates the StateFlow, triggering recomposition.
    private fun startWatching() {
        watchJob?.cancel()
        watchJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            watchStocksUseCase.watchMultiple(_uiState.value.watchedSymbols).collect { stocks ->
                _uiState.update { state ->
                    state.copy(
                        stocks = stocks,
                        isLoading = false,
                        error = null
                    )
                }
            }
        }
    }

    // --- CHANNEL CONSUME ---
    // The Channel receives symbol strings from the search bar.
    // consumeAsFlow() bridges Channel -> Flow so we can collect it.
    // Unlike Flow, Channel is hot: events are buffered even without a collector.
    private fun processChannelEvents() {
        val channel = watchStocksUseCase.repository_.stockEventChannel

        viewModelScope.launch {
            channel.consumeAsFlow().collect { symbol ->
                _uiState.update { it.copy(isSearching = true) }
                try {
                    val stock = watchStocksUseCase.fetchOnce(symbol)
                    _uiState.update { state ->
                        state.copy(
                            searchResult = stock,
                            isSearching = false,
                            searchError = null
                        )
                    }
                } catch (e: Exception) {
                    _uiState.update { state ->
                        state.copy(
                            searchResult = null,
                            isSearching = false,
                            searchError = e.message ?: "Unknown error"
                        )
                    }
                }
            }
        }
    }

    fun searchStock(symbol: String) {
        val trimmed = symbol.trim().uppercase()
        if (trimmed.isBlank()) return

        viewModelScope.launch {
            watchStocksUseCase.repository_.stockEventChannel.send(trimmed)
        }
    }

    fun addToWatchlist(symbol: String) {
        val trimmed = symbol.trim().uppercase()
        if (trimmed.isBlank()) return

        _uiState.update { state ->
            if (trimmed in state.watchedSymbols) return
            state.copy(watchedSymbols = state.watchedSymbols + trimmed)
        }
        startWatching()
    }

    fun removeFromWatchlist(symbol: String) {
        _uiState.update { state ->
            state.copy(watchedSymbols = state.watchedSymbols - symbol)
        }
        startWatching()
    }

    fun selectStock(stock: Stock?) {
        _uiState.update { it.copy(selectedStock = stock) }
    }

    fun clearSearch() {
        _uiState.update { it.copy(searchResult = null, searchError = null) }
    }
}

data class UiState(
    val stocks: List<Stock> = emptyList(),
    val watchedSymbols: List<String> = listOf("AAPL", "GOOGL", "MSFT", "AMZN", "TSLA"),
    val selectedStock: Stock? = null,
    val searchResult: Stock? = null,
    val isLoading: Boolean = false,
    val isSearching: Boolean = false,
    val error: String? = null,
    val searchError: String? = null
)
