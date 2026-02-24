package com.honeyclouddev.stockflow.presentation.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.honeyclouddev.stockflow.presentation.components.StockFlowApp
import com.honeyclouddev.stockflow.presentation.theme.StockFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StockFlowTheme {
                StockFlowApp()
            }
        }
    }
}
