package com.honeyclouddev.stockflow.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.honeyclouddev.stockflow.presentation.main.MainViewModel

@Composable
fun StockFlowApp(viewModel: MainViewModel = viewModel()) {
    // collectAsState() bridges StateFlow -> Compose State.
    // Recomposition happens automatically when the StateFlow emits.
    val uiState by viewModel.uiState.collectAsState()

    Scaffold { innerPadding ->
        if (uiState.selectedStock != null) {
            StockDetailScreen(
                stock = uiState.selectedStock!!,
                onBack = { viewModel.selectStock(null) },
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            StockListScreen(
                uiState = uiState,
                onSearch = viewModel::searchStock,
                onAddToWatchlist = viewModel::addToWatchlist,
                onRemoveFromWatchlist = viewModel::removeFromWatchlist,
                onStockClick = viewModel::selectStock,
                onClearSearch = viewModel::clearSearch,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
