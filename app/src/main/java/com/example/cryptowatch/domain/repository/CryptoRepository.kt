package com.example.cryptowatch.domain.repository

import com.example.cryptowatch.domain.model.Coin
import com.example.cryptowatch.domain.model.CoinDetail
import com.example.cryptowatch.domain.model.PricePoint
import com.example.cryptowatch.domain.model.PriceUpdate
import com.example.cryptowatch.domain.model.WebSocketConnectionState
import kotlinx.coroutines.flow.Flow

interface CryptoRepository {
    suspend fun getCoins(): Result<List<Coin>>
    suspend fun getCoinDetail(coinId: String): Result<CoinDetail>
    suspend fun getHistoricalPrices(symbol: String, timeframe: String): Result<List<PricePoint>>
    fun observeRealtimePrices(): Flow<PriceUpdate>
    fun observeConnectionState(): Flow<WebSocketConnectionState>
    fun getFavoriteCoinIds(): Flow<Set<String>>
    suspend fun toggleFavorite(coinId: String)
    suspend fun reconnectWebSocket()
}
