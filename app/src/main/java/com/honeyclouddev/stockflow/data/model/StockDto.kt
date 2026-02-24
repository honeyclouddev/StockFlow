package com.honeyclouddev.stockflow.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class YahooChartResponse(
    val chart: ChartResult
)

@Serializable
data class ChartResult(
    val result: List<ChartData>? = null,
    val error: ChartError? = null
)

@Serializable
data class ChartError(
    val code: String,
    val description: String
)

@Serializable
data class ChartData(
    val meta: MetaInfo,
    val timestamp: List<Long>? = null,
    val indicators: Indicators
)

@Serializable
data class MetaInfo(
    val symbol: String,
    val currency: String = "USD",
    val regularMarketPrice: Double = 0.0,
    val previousClose: Double = 0.0,
    @SerialName("shortName") val shortName: String? = null
)

@Serializable
data class Indicators(
    val quote: List<QuoteData>? = null
)

@Serializable
data class QuoteData(
    val close: List<Double?>? = null,
    val open: List<Double?>? = null,
    val high: List<Double?>? = null,
    val low: List<Double?>? = null,
    val volume: List<Long?>? = null
)
