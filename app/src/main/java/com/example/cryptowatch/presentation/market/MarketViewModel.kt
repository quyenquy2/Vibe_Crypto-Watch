package com.example.cryptowatch.presentation.market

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

class MarketViewModel(
    private val getCoinsUseCase: GetCoinsUseCase,
    private val observeRealtimePricesUseCase: ObserveRealtimePricesUseCase,
    private val observeConnectionStateUseCase: ObserveConnectionStateUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MarketUiState(isLoading = true))
    val uiState: StateFlow<MarketUiState> = _uiState.asStateFlow()

    init {
        loadMarket()
        observeWebSocketPrices()
        observeWebSocketConnection()
    }

    fun processIntent(intent: MarketIntent) {
        when (intent) {
            is MarketIntent.LoadMarket -> loadMarket()
            is MarketIntent.Refresh -> refreshMarket()
            is MarketIntent.Search -> onSearchQueryChanged(intent.query)
            is MarketIntent.SelectCategory -> onCategorySelected(intent.category)
            is MarketIntent.SortBy -> onSortSelected(intent.sortType)
            is MarketIntent.ToggleFavorite -> toggleFavorite(intent.coinId)
        }
    }

    private fun loadMarket() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = getCoinsUseCase()
            result.onSuccess { coins ->
                _uiState.update { current ->
                    val filtered = applyFilterAndSort(coins, current.selectedCategory, current.searchQuery, current.sortType)
                    val topMovers = coins.sortedByDescending { kotlin.math.abs(it.priceChange24h) }
                    current.copy(
                        isLoading = false,
                        coins = coins,
                        filteredCoins = filtered,
                        topMovers = topMovers
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, error = err.message) }
            }
        }
    }

    private fun refreshMarket() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            val result = getCoinsUseCase()
            result.onSuccess { coins ->
                _uiState.update { current ->
                    val filtered = applyFilterAndSort(coins, current.selectedCategory, current.searchQuery, current.sortType)
                    val topMovers = coins.sortedByDescending { kotlin.math.abs(it.priceChange24h) }
                    current.copy(
                        isRefreshing = false,
                        coins = coins,
                        filteredCoins = filtered,
                        topMovers = topMovers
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
                    val filtered = applyFilterAndSort(updatedCoins, current.selectedCategory, current.searchQuery, current.sortType)
                    val topMovers = updatedCoins.sortedByDescending { kotlin.math.abs(it.priceChange24h) }
                    current.copy(
                        coins = updatedCoins,
                        filteredCoins = filtered,
                        topMovers = topMovers
                    )
                }
            }
            .catch { }
            .launchIn(viewModelScope)
    }

    private fun observeWebSocketConnection() {
        observeConnectionStateUseCase()
            .onEach { state ->
                _uiState.update { it.copy(connectionState = state) }
            }
            .launchIn(viewModelScope)
    }

    private fun onSearchQueryChanged(query: String) {
        _uiState.update { current ->
            val filtered = applyFilterAndSort(current.coins, current.selectedCategory, query, current.sortType)
            current.copy(
                searchQuery = query,
                filteredCoins = filtered
            )
        }
    }

    private fun onCategorySelected(category: String) {
        _uiState.update { current ->
            val filtered = applyFilterAndSort(current.coins, category, current.searchQuery, current.sortType)
            current.copy(
                selectedCategory = category,
                filteredCoins = filtered
            )
        }
    }

    private fun onSortSelected(sortType: String) {
        _uiState.update { current ->
            val filtered = applyFilterAndSort(current.coins, current.selectedCategory, current.searchQuery, sortType)
            current.copy(
                sortType = sortType,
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
                val filtered = applyFilterAndSort(updatedCoins, current.selectedCategory, current.searchQuery, current.sortType)
                current.copy(
                    coins = updatedCoins,
                    filteredCoins = filtered
                )
            }
        }
    }

    private fun applyFilterAndSort(
        coins: List<Coin>,
        category: String,
        query: String,
        sortType: String
    ): List<Coin> {
        val searched = if (query.isBlank()) {
            coins
        } else {
            coins.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.symbol.contains(query, ignoreCase = true)
            }
        }

        val categorized = when (category.lowercase()) {
            "all" -> searched
            "top gainers" -> searched.filter { it.priceChange24h > 0 }.sortedByDescending { it.priceChange24h }
            "favorite" -> searched.filter { it.isFavorite }
            "new listing" -> searched.filter { it.category in listOf("Layer 1", "Layer 2", "DeFi") }
            "24h volume" -> searched.sortedByDescending { it.volume24h }
            else -> searched
        }

        return when (sortType) {
            "Market Cap" -> categorized.sortedByDescending { it.marketCap }
            "Price: High to Low" -> categorized.sortedByDescending { it.price }
            "Price: Low to High" -> categorized.sortedBy { it.price }
            "24h Change" -> categorized.sortedByDescending { it.priceChange24h }
            else -> categorized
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
            return MarketViewModel(
                getCoinsUseCase,
                observeRealtimePricesUseCase,
                observeConnectionStateUseCase,
                toggleFavoriteUseCase
            ) as T
        }
    }
}
