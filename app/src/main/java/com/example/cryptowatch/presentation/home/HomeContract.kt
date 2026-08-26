package com.example.cryptowatch.presentation.home

import com.example.cryptowatch.domain.model.Coin
import com.example.cryptowatch.domain.model.WebSocketConnectionState

sealed interface HomeIntent {
    data object LoadCoins : HomeIntent
    data class Search(val query: String) : HomeIntent
    data class SelectCategory(val category: String) : HomeIntent
    data class ToggleFavorite(val coinId: String) : HomeIntent
    data object ToggleBalanceVisibility : HomeIntent
    data object Refresh : HomeIntent
    data object ReconnectWebSocket : HomeIntent
}

data class HomeUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val coins: List<Coin> = emptyList(),
    val filteredCoins: List<Coin> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val isBalanceVisible: Boolean = true,
    val totalBalance: Double = 24983.00,
    val balanceChange24hPercent: Double = 12.7,
    val connectionState: WebSocketConnectionState = WebSocketConnectionState.CONNECTED,
    val error: String? = null
)
