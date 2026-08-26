package com.example.cryptowatch.presentation.favorites

import com.example.cryptowatch.domain.model.Coin

sealed interface FavoritesIntent {
    data object LoadFavorites : FavoritesIntent
    data class Search(val query: String) : FavoritesIntent
    data class ToggleFavorite(val coinId: String) : FavoritesIntent
}

data class FavoritesUiState(
    val isLoading: Boolean = false,
    val favorites: List<Coin> = emptyList(),
    val filteredFavorites: List<Coin> = emptyList(),
    val searchQuery: String = ""
)
