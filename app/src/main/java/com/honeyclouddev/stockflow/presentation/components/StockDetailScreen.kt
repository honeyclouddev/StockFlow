package com.honeyclouddev.stockflow.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.honeyclouddev.stockflow.domain.model.Stock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockDetailScreen(
    stock: Stock,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val changeColor = if (stock.isPositive) Color(0xFF00C853) else Color(0xFFFF1744)

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stock.symbol) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        )

        Column(modifier = Modifier.padding(16.dp)) {
            Text(stock.name, style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "$${String.format("%.2f", stock.price)}",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                "${if (stock.isPositive) "+" else ""}${String.format("%.2f", stock.change)} " +
                    "(${if (stock.isPositive) "+" else ""}${String.format("%.2f", stock.changePercent)}%)",
                color = changeColor,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (stock.priceHistory.isNotEmpty()) {
                Text("Today", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(8.dp))
                PriceChart(
                    prices = stock.priceHistory.mapNotNull { it.close },
                    isPositive = stock.isPositive,
                    modifier = Modifier.fillMaxWidth().height(200.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            InfoRow("Previous Close", "$${String.format("%.2f", stock.previousClose)}")
            InfoRow("Currency", stock.currency)
            if (stock.priceHistory.isNotEmpty()) {
                val highs = stock.priceHistory.map { it.high }
                val lows = stock.priceHistory.map { it.low }
                InfoRow("Day High", "$${String.format("%.2f", highs.max())}")
                InfoRow("Day Low", "$${String.format("%.2f", lows.min())}")
                InfoRow("Volume", stock.priceHistory.sumOf { it.volume }.formatVolume())
            }
        }
    }
}

@Composable
private fun PriceChart(
    prices: List<Double>,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    val lineColor = if (isPositive) Color(0xFF00C853) else Color(0xFFFF1744)

    Canvas(modifier = modifier) {
        if (prices.size < 2) return@Canvas

        val min = prices.min()
        val max = prices.max()
        val range = (max - min).coerceAtLeast(0.01)

        val stepX = size.width / (prices.size - 1)
        val path = Path()

        prices.forEachIndexed { i, price ->
            val x = i * stepX
            val y = size.height - ((price - min) / range * size.height).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(path, lineColor, style = Stroke(width = 3.dp.toPx()))

        val lastX = (prices.size - 1) * stepX
        val lastY = size.height - ((prices.last() - min) / range * size.height).toFloat()
        drawCircle(lineColor, radius = 5.dp.toPx(), center = Offset(lastX, lastY))
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}

private fun Long.formatVolume(): String = when {
    this >= 1_000_000_000 -> "${this / 1_000_000_000.0}B"
    this >= 1_000_000 -> "${String.format("%.1f", this / 1_000_000.0)}M"
    this >= 1_000 -> "${String.format("%.1f", this / 1_000.0)}K"
    else -> toString()
}
