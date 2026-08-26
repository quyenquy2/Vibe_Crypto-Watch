package com.example.cryptowatch.presentation.portfolio

import com.example.cryptowatch.domain.model.Coin
import com.example.cryptowatch.domain.model.PortfolioCategory
import com.example.cryptowatch.domain.model.PortfolioHolding
import com.example.cryptowatch.domain.model.PricePoint

sealed interface PortfolioIntent {
    data object LoadPortfolio : PortfolioIntent
    data class SelectTimeframe(val timeframe: String) : PortfolioIntent
    data class SelectChartPoint(val point: PricePoint?) : PortfolioIntent
    data object ToggleExpandAllocation : PortfolioIntent
}

data class PortfolioUiState(
    val isLoading: Boolean = false,
    val totalAssets: Double = 24983.00,
    val changePercent: Double = 8.7,
    val selectedTimeframe: String = "Weekly",
    val chartPoints: List<PricePoint> = emptyList(),
    val selectedPoint: PricePoint? = null,
    val isAllocationExpanded: Boolean = false,
    val categories: List<PortfolioCategory> = emptyList(),
    val holdings: List<PortfolioHolding> = emptyList(),
    val error: String? = null
)
