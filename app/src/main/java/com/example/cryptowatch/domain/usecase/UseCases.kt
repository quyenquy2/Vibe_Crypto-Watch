package com.example.cryptowatch.domain.usecase

import com.example.cryptowatch.domain.model.Coin
import com.example.cryptowatch.domain.model.CoinDetail
import com.example.cryptowatch.domain.model.PricePoint
import com.example.cryptowatch.domain.model.PriceUpdate
import com.example.cryptowatch.domain.model.WebSocketConnectionState
import com.example.cryptowatch.domain.repository.CryptoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class GetCoinsUseCase(private val repository: CryptoRepository) {
    suspend operator fun invoke(): Result<List<Coin>> = repository.getCoins()
}

class GetCoinDetailUseCase(private val repository: CryptoRepository) {
    suspend operator fun invoke(coinId: String): Result<CoinDetail> = repository.getCoinDetail(coinId)
}

class GetHistoricalPricesUseCase(private val repository: CryptoRepository) {
    suspend operator fun invoke(symbol: String, timeframe: String): Result<List<PricePoint>> =
        repository.getHistoricalPrices(symbol, timeframe)
}

class ObserveRealtimePricesUseCase(private val repository: CryptoRepository) {
    operator fun invoke(): Flow<PriceUpdate> = repository.observeRealtimePrices()
}

class ObserveConnectionStateUseCase(private val repository: CryptoRepository) {
    operator fun invoke(): Flow<WebSocketConnectionState> = repository.observeConnectionState()
}

class ToggleFavoriteUseCase(private val repository: CryptoRepository) {
    suspend operator fun invoke(coinId: String) = repository.toggleFavorite(coinId)
}

class GetFavoritesUseCase(private val repository: CryptoRepository) {
    fun getFavoriteIds(): Flow<Set<String>> = repository.getFavoriteCoinIds()
}
