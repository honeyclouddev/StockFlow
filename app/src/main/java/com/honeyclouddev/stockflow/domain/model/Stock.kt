package com.honeyclouddev.stockflow.domain.model

data class Stock(
    val symbol: String,
    val name: String,
    val price: Double,
    val previousClose: Double,
    val currency: String,
    val priceHistory: List<PricePoint> = emptyList()
) {
    val change: Double get() = price - previousClose
    val changePercent: Double get() = if (previousClose != 0.0) (change / previousClose) * 100 else 0.0
    val isPositive: Boolean get() = change >= 0
}

data class PricePoint(
    val timestamp: Long,
    val close: Double,
    val open: Double,
    val high: Double,
    val low: Double,
    val volume: Long
)
