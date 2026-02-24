package com.honeyclouddev.stockflow.data.api

import com.honeyclouddev.stockflow.data.model.YahooChartResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class YahooFinanceApi {

    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    suspend fun getChart(
        symbol: String,
        range: String = "1d",
        interval: String = "5m"
    ): YahooChartResponse {
        return client.get("https://query1.finance.yahoo.com/v8/finance/chart/$symbol") {
            parameter("range", range)
            parameter("interval", interval)
            parameter("includePrePost", false)
        }.body()
    }

    fun close() {
        client.close()
    }
}
