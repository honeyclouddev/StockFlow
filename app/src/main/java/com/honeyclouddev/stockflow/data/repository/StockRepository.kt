package com.honeyclouddev.stockflow.data.repository

import com.honeyclouddev.stockflow.data.api.YahooFinanceApi
import com.honeyclouddev.stockflow.domain.model.PricePoint
import com.honeyclouddev.stockflow.domain.model.Stock
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Demonstrates multiple coroutine patterns for fetching stock data:
 * - [getStockFlow]: Cold Flow that emits stock data on each poll interval
 * - [stockEventChannel]: Channel for sending one-off stock lookup requests
 * - [fetchStock]: Simple suspend function for a single fetch
 */
class StockRepository(
    private val api: YahooFinanceApi = YahooFinanceApi()
) {

    // --- CHANNEL PATTERN ---
    // A Channel acts as a hot, producer-consumer queue for stock lookup events.
    // Send a symbol into the channel, and a consumer coroutine will process it.
    val stockEventChannel = Channel<String>(Channel.BUFFERED)

    // --- FLOW PATTERN ---
    // A cold Flow that polls stock data at a given interval.
    // Each collector gets its own independent stream.
    fun getStockFlow(symbol: String, intervalMs: Long = 15_000L): Flow<Result<Stock>> = flow {
        while (true) {
            val result = runCatching { fetchStock(symbol) }
            emit(result)
            delay(intervalMs)
        }
    }

    // --- SUSPEND FUNCTION ---
    suspend fun fetchStock(symbol: String): Stock {
        val response = api.getChart(symbol)
        val chartData = response.chart.result?.firstOrNull()
            ?: throw IllegalStateException(
                response.chart.error?.description ?: "No data for $symbol"
            )

        val meta = chartData.meta
        val timestamps = chartData.timestamp ?: emptyList()
        val quotes = chartData.indicators.quote?.firstOrNull()

        val priceHistory = timestamps.mapIndexedNotNull { i, ts ->
            val close = quotes?.close?.getOrNull(i) ?: return@mapIndexedNotNull null
            val open = quotes.open?.getOrNull(i) ?: close
            val high = quotes.high?.getOrNull(i) ?: close
            val low = quotes.low?.getOrNull(i) ?: close
            val volume = quotes.volume?.getOrNull(i) ?: 0L
            PricePoint(ts, close, open, high, low, volume)
        }

        return Stock(
            symbol = meta.symbol,
            name = meta.shortName ?: meta.symbol,
            price = meta.regularMarketPrice,
            previousClose = meta.previousClose,
            currency = meta.currency,
            priceHistory = priceHistory
        )
    }
}
