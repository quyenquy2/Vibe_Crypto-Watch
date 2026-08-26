package com.example.cryptowatch.presentation.market

import com.example.cryptowatch.domain.model.Coin
import com.example.cryptowatch.domain.model.WebSocketConnectionState

sealed interface MarketIntent {
    data object LoadMarket : MarketIntent
    data class Search(val query: String) : MarketIntent
    data class SelectCategory(val category: String) : MarketIntent
    data class SortBy(val sortType: String) : MarketIntent
    data class ToggleFavorite(val coinId: String) : MarketIntent
    data object Refresh : MarketIntent
}

data class MarketUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val coins: List<Coin> = emptyList(),
    val filteredCoins: List<Coin> = emptyList(),
    val topMovers: List<Coin> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val sortType: String = "Market Cap",
    val connectionState: WebSocketConnectionState = WebSocketConnectionState.CONNECTED,
    val error: String? = null
)
