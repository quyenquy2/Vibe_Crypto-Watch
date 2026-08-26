package com.example.cryptowatch.presentation.detail

import com.example.cryptowatch.domain.model.CoinDetail
import com.example.cryptowatch.domain.model.PricePoint
import com.example.cryptowatch.domain.model.WebSocketConnectionState

sealed interface CoinDetailIntent {
    data class LoadDetail(val coinId: String) : CoinDetailIntent
    data class SelectTimeframe(val timeframe: String) : CoinDetailIntent
    data class SelectChartPoint(val point: PricePoint?) : CoinDetailIntent
    data object ToggleFavorite : CoinDetailIntent
}

data class CoinDetailUiState(
    val isLoading: Boolean = false,
    val coin: CoinDetail? = null,
    val selectedTimeframe: String = "24H",
    val historicalPrices: List<PricePoint> = emptyList(),
    val selectedPricePoint: PricePoint? = null,
    val livePrice: Double? = null,
    val connectionState: WebSocketConnectionState = WebSocketConnectionState.CONNECTED,
    val error: String? = null
)
