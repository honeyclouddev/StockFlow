package com.honeyclouddev.stockflow.domain.usecase

import com.honeyclouddev.stockflow.data.repository.StockRepository
import com.honeyclouddev.stockflow.domain.model.Stock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/**
 * Combines multiple stock Flows into a single stream using Flow operators.
 * Demonstrates: combine, map, catch patterns.
 */
class WatchStocksUseCase(
    private val repository: StockRepository = StockRepository()
) {

    fun watchMultiple(symbols: List<String>, intervalMs: Long = 15_000L): Flow<List<Stock>> {
        val flows = symbols.map { symbol ->
            repository.getStockFlow(symbol, intervalMs).map { result ->
                result.getOrNull()
            }
        }

        return combine(flows) { stocks ->
            stocks.filterNotNull().toList()
        }
    }

    suspend fun fetchOnce(symbol: String): Stock = repository.fetchStock(symbol)

    val repository_ get() = repository
}
