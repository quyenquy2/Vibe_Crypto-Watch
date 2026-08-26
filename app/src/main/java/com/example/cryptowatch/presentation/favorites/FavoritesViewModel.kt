package com.example.cryptowatch.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cryptowatch.domain.model.Coin
import com.example.cryptowatch.domain.usecase.GetCoinsUseCase
import com.example.cryptowatch.domain.usecase.GetFavoritesUseCase
import com.example.cryptowatch.domain.usecase.ObserveRealtimePricesUseCase
import com.example.cryptowatch.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val getCoinsUseCase: GetCoinsUseCase,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val observeRealtimePricesUseCase: ObserveRealtimePricesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState(isLoading = true))
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    private var allCoins: List<Coin> = emptyList()

    init {
        loadFavorites()
        observeLivePrices()
    }

    fun processIntent(intent: FavoritesIntent) {
        when (intent) {
            is FavoritesIntent.LoadFavorites -> loadFavorites()
            is FavoritesIntent.Search -> onSearchQueryChanged(intent.query)
            is FavoritesIntent.ToggleFavorite -> toggleFavorite(intent.coinId)
        }
    }

    private fun loadFavorites() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = getCoinsUseCase()
            result.onSuccess { coins ->
                allCoins = coins
                getFavoritesUseCase.getFavoriteIds()
                    .onEach { favIds ->
                        val favCoins = allCoins
                            .filter { it.id in favIds || it.symbol.lowercase() in favIds }
                            .map { it.copy(isFavorite = true) }
                        val filtered = if (_uiState.value.searchQuery.isBlank()) {
                            favCoins
                        } else {
                            favCoins.filter {
                                it.name.contains(_uiState.value.searchQuery, ignoreCase = true) ||
                                it.symbol.contains(_uiState.value.searchQuery, ignoreCase = true)
                            }
                        }
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                favorites = favCoins,
                                filteredFavorites = filtered
                            )
                        }
                    }
                    .launchIn(viewModelScope)
            }
        }
    }

    private fun onSearchQueryChanged(query: String) {
        _uiState.update { current ->
            val filtered = if (query.isBlank()) {
                current.favorites
            } else {
                current.favorites.filter {
                    it.name.contains(query, ignoreCase = true) ||
                    it.symbol.contains(query, ignoreCase = true)
                }
            }
            current.copy(searchQuery = query, filteredFavorites = filtered)
        }
    }

    private fun toggleFavorite(coinId: String) {
        viewModelScope.launch {
            toggleFavoriteUseCase(coinId)
        }
    }

    private fun observeLivePrices() {
        observeRealtimePricesUseCase()
            .onEach { update ->
                _uiState.update { current ->
                    val updatedFavorites = current.favorites.map { coin ->
                        if (coin.symbol.equals(update.symbol, ignoreCase = true)) {
                            coin.copy(
                                price = update.price,
                                priceChange24h = update.priceChange24h ?: coin.priceChange24h
                            )
                        } else {
                            coin
                        }
                    }
                    val filtered = if (current.searchQuery.isBlank()) {
                        updatedFavorites
                    } else {
                        updatedFavorites.filter {
                            it.name.contains(current.searchQuery, ignoreCase = true) ||
                            it.symbol.contains(current.searchQuery, ignoreCase = true)
                        }
                    }
                    current.copy(favorites = updatedFavorites, filteredFavorites = filtered)
                }
            }
            .catch { }
            .launchIn(viewModelScope)
    }

    class Factory(
        private val getCoinsUseCase: GetCoinsUseCase,
        private val getFavoritesUseCase: GetFavoritesUseCase,
        private val observeRealtimePricesUseCase: ObserveRealtimePricesUseCase,
        private val toggleFavoriteUseCase: ToggleFavoriteUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FavoritesViewModel(
                getCoinsUseCase,
                getFavoritesUseCase,
                observeRealtimePricesUseCase,
                toggleFavoriteUseCase
            ) as T
        }
    }
}
