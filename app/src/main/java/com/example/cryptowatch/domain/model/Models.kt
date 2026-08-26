package com.example.cryptowatch.domain.model

data class Coin(
    val id: String,
    val name: String,
    val symbol: String,
    val price: Double,
    val priceChange24h: Double,
    val high24h: Double = 0.0,
    val low24h: Double = 0.0,
    val volume24h: Double = 0.0,
    val marketCap: Double = 0.0,
    val sparkline: List<Double> = emptyList(),
    val iconUrl: String = "",
    val isFavorite: Boolean = false,
    val category: String = "Layer 1",
    val rank: Int = 1
)

data class CoinDetail(
    val id: String,
    val name: String,
    val symbol: String,
    val price: Double,
    val priceChange24h: Double,
    val high24h: Double,
    val low24h: Double,
    val volume24h: Double,
    val marketCap: Double,
    val rank: Int,
    val description: String = "",
    val circulatingSupply: Double = 0.0,
    val allTimeHigh: Double = 0.0,
    val isFavorite: Boolean = false
)

data class PricePoint(
    val timestamp: Long,
    val price: Double,
    val label: String
)

data class PriceUpdate(
    val symbol: String,
    val price: Double,
    val priceChange24h: Double? = null,
    val high24h: Double? = null,
    val low24h: Double? = null,
    val volume24h: Double? = null,
    val timestamp: Long = System.currentTimeMillis()
)

enum class WebSocketConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    RECONNECTING,
    ERROR
}

data class PortfolioCategory(
    val name: String,
    val assetCount: Int,
    val percentage: Double,
    val colorHex: Long
)

data class PortfolioHolding(
    val coin: Coin,
    val amount: Double,
    val currentValue: Double,
    val allocationPercentage: Double,
    val category: String
)
