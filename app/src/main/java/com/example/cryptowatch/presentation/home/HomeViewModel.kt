package com.example.cryptowatch.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cryptowatch.domain.model.Coin
import com.example.cryptowatch.domain.model.PriceUpdate
import com.example.cryptowatch.domain.usecase.GetCoinsUseCase
import com.example.cryptowatch.domain.usecase.ObserveConnectionStateUseCase
import com.example.cryptowatch.domain.usecase.ObserveRealtimePricesUseCase
import com.example.cryptowatch.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getCoinsUseCase: GetCoinsUseCase,
    private val observeRealtimePricesUseCase: ObserveRealtimePricesUseCase,
    private val observeConnectionStateUseCase: ObserveConnectionStateUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadCoins()
        observeWebSocketPrices()
        observeWebSocketConnection()
    }

    fun processIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.LoadCoins -> loadCoins()
            is HomeIntent.Refresh -> refreshCoins()
            is HomeIntent.Search -> onSearchQueryChanged(intent.query)
            is HomeIntent.SelectCategory -> onCategorySelected(intent.category)
            is HomeIntent.ToggleFavorite -> toggleFavorite(intent.coinId)
            is HomeIntent.ToggleBalanceVisibility -> toggleBalanceVisibility()
            is HomeIntent.ReconnectWebSocket -> reconnectWebSocket()
        }
    }

    private fun loadCoins() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = getCoinsUseCase()
            result.onSuccess { coins ->
                _uiState.update { current ->
                    val filtered = applyFilter(coins, current.selectedCategory, current.searchQuery)
                    current.copy(
                        isLoading = false,
                        coins = coins,
                        filteredCoins = filtered
                    )
                }
            }.onFailure { error ->
                _uiState.update { it.copy(isLoading = false, error = error.message ?: "Failed to load crypto assets") }
            }
        }
    }

    private fun refreshCoins() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            val result = getCoinsUseCase()
            result.onSuccess { coins ->
                _uiState.update { current ->
                    val filtered = applyFilter(coins, current.selectedCategory, current.searchQuery)
                    current.copy(
                        isRefreshing = false,
                        coins = coins,
                        filteredCoins = filtered
                    )
                }
            }.onFailure {
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    private fun observeWebSocketPrices() {
        observeRealtimePricesUseCase()
            .onEach { update ->
                handlePriceUpdate(update)
            }
            .catch { /* ignore or reconnect */ }
            .launchIn(viewModelScope)
    }

    private fun observeWebSocketConnection() {
        observeConnectionStateUseCase()
            .onEach { state ->
                _uiState.update { it.copy(connectionState = state) }
            }
            .launchIn(viewModelScope)
    }

    private fun handlePriceUpdate(update: PriceUpdate) {
        _uiState.update { current ->
            val updatedCoins = current.coins.map { coin ->
                if (coin.symbol.equals(update.symbol, ignoreCase = true)) {
                    coin.copy(
                        price = update.price,
                        priceChange24h = update.priceChange24h ?: coin.priceChange24h,
                        high24h = update.high24h ?: coin.high24h,
                        low24h = update.low24h ?: coin.low24h,
                        volume24h = update.volume24h ?: coin.volume24h
                    )
                } else {
                    coin
                }
            }
            val filtered = applyFilter(updatedCoins, current.selectedCategory, current.searchQuery)
            current.copy(
                coins = updatedCoins,
                filteredCoins = filtered
            )
        }
    }

    private fun onSearchQueryChanged(query: String) {
        _uiState.update { current ->
            val filtered = applyFilter(current.coins, current.selectedCategory, query)
            current.copy(
                searchQuery = query,
                filteredCoins = filtered
            )
        }
    }

    private fun onCategorySelected(category: String) {
        _uiState.update { current ->
            val filtered = applyFilter(current.coins, category, current.searchQuery)
            current.copy(
                selectedCategory = category,
                filteredCoins = filtered
            )
        }
    }

    private fun toggleFavorite(coinId: String) {
        viewModelScope.launch {
            toggleFavoriteUseCase(coinId)
            _uiState.update { current ->
                val updatedCoins = current.coins.map { coin ->
                    if (coin.id.equals(coinId, ignoreCase = true) || coin.symbol.equals(coinId, ignoreCase = true)) {
                        coin.copy(isFavorite = !coin.isFavorite)
                    } else {
                        coin
                    }
                }
                val filtered = applyFilter(updatedCoins, current.selectedCategory, current.searchQuery)
                current.copy(
                    coins = updatedCoins,
                    filteredCoins = filtered
                )
            }
        }
    }

    private fun toggleBalanceVisibility() {
        _uiState.update { it.copy(isBalanceVisible = !it.isBalanceVisible) }
    }

    private fun reconnectWebSocket() {
        // Triggers reconnection
        observeWebSocketPrices()
    }

    private fun applyFilter(coins: List<Coin>, category: String, query: String): List<Coin> {
        val searched = if (query.isBlank()) {
            coins
        } else {
            coins.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.symbol.contains(query, ignoreCase = true)
            }
        }

        return when (category.lowercase()) {
            "all" -> searched
            "top gainers" -> searched.sortedByDescending { it.priceChange24h }
            "favorite" -> searched.filter { it.isFavorite }
            "new listing" -> searched.filter { it.category in listOf("Layer 1", "Layer 2", "DeFi") }
            "24h volume" -> searched.sortedByDescending { it.volume24h }
            else -> searched
        }
    }

    class Factory(
        private val getCoinsUseCase: GetCoinsUseCase,
        private val observeRealtimePricesUseCase: ObserveRealtimePricesUseCase,
        private val observeConnectionStateUseCase: ObserveConnectionStateUseCase,
        private val toggleFavoriteUseCase: ToggleFavoriteUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(
                getCoinsUseCase,
                observeRealtimePricesUseCase,
                observeConnectionStateUseCase,
                toggleFavoriteUseCase
            ) as T
        }
    }
}
