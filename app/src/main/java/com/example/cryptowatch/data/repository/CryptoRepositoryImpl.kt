package com.example.cryptowatch.data.repository

import android.util.Log
import com.example.cryptowatch.data.mapper.CoinMapper
import com.example.cryptowatch.data.remote.api.BinanceApiService
import com.example.cryptowatch.data.remote.api.CoinCapApiService
import com.example.cryptowatch.data.remote.websocket.CryptoWebSocketDataSource
import com.example.cryptowatch.domain.model.Coin
import com.example.cryptowatch.domain.model.CoinDetail
import com.example.cryptowatch.domain.model.PricePoint
import com.example.cryptowatch.domain.model.PriceUpdate
import com.example.cryptowatch.domain.model.WebSocketConnectionState
import com.example.cryptowatch.domain.repository.CryptoRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class CryptoRepositoryImpl(
    private val binanceApi: BinanceApiService,
    private val coinCapApi: CoinCapApiService,
    private val webSocketDataSource: CryptoWebSocketDataSource,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : CryptoRepository {

    private val tag = "CryptoRepository"

    // In-memory cache of current coins
    private val cachedCoins = MutableStateFlow<List<Coin>>(getDefaultCoins())

    // In-memory favorite coins IDs
    private val favoriteCoinIds = MutableStateFlow<Set<String>>(setOf("btc", "eth", "sol"))

    override suspend fun getCoins(): Result<List<Coin>> = withContext(ioDispatcher) {
        try {
            // Attempt 1: Binance REST API
            val binanceTickers = try {
                binanceApi.get24hrTickers()
            } catch (e: Exception) {
                Log.w(tag, "Binance API failed: ${e.message}, trying CoinCap...")
                null
            }

            if (!binanceTickers.isNullOrEmpty()) {
                val prioritySymbols = listOf(
                    "BTCUSDT", "ETHUSDT", "SOLUSDT", "BNBUSDT", "ADAUSDT",
                    "XRPUSDT", "DOGEUSDT", "AVAXUSDT", "LINKUSDT", "DOTUSDT",
                    "NEARUSDT", "SUIUSDT", "MATICUSDT", "UNIUSDT", "ATOMUSDT",
                    "LTCUSDT", "SHIBUSDT", "PEPEUSDT", "USDTUSDT"
                )

                val coinsMap = mutableMapOf<String, Coin>()
                var rank = 1
                for (dto in binanceTickers) {
                    if (dto.symbol in prioritySymbols) {
                        val coin = CoinMapper.mapBinanceTickerToCoin(dto, rank++)
                        if (coin != null) {
                            coinsMap[coin.symbol] = coin
                        }
                    }
                }

                // Fill from priority ordered list
                val resultList = prioritySymbols.mapNotNull { symbol ->
                    val clean = symbol.removeSuffix("USDT")
                    coinsMap[clean]
                }

                if (resultList.isNotEmpty()) {
                    val favorites = favoriteCoinIds.value
                    val finalCoins = resultList.map { it.copy(isFavorite = it.id in favorites || it.symbol.lowercase() in favorites) }
                    cachedCoins.value = finalCoins
                    return@withContext Result.success(finalCoins)
                }
            }

            // Attempt 2: CoinCap REST API
            val coinCapResponse = try {
                coinCapApi.getAssets(30)
            } catch (e: Exception) {
                Log.w(tag, "CoinCap API failed: ${e.message}")
                null
            }

            if (coinCapResponse?.data != null && coinCapResponse.data.isNotEmpty()) {
                val favorites = favoriteCoinIds.value
                val coins = coinCapResponse.data.map { dto ->
                    val coin = CoinMapper.mapCoinCapAssetToCoin(dto)
                    coin.copy(isFavorite = coin.id in favorites || coin.symbol.lowercase() in favorites)
                }
                cachedCoins.value = coins
                return@withContext Result.success(coins)
            }

            // Fallback: Default curated coins
            val favorites = favoriteCoinIds.value
            val fallback = getDefaultCoins().map { it.copy(isFavorite = it.id in favorites || it.symbol.lowercase() in favorites) }
            cachedCoins.value = fallback
            Result.success(fallback)
        } catch (e: Exception) {
            Log.e(tag, "Error fetching coins: ${e.message}")
            val favorites = favoriteCoinIds.value
            val fallback = getDefaultCoins().map { it.copy(isFavorite = it.id in favorites || it.symbol.lowercase() in favorites) }
            Result.success(fallback)
        }
    }

    override suspend fun getCoinDetail(coinId: String): Result<CoinDetail> = withContext(ioDispatcher) {
        val currentCoins = cachedCoins.value
        val foundCoin = currentCoins.find { it.id.equals(coinId, ignoreCase = true) || it.symbol.equals(coinId, ignoreCase = true) }
            ?: getDefaultCoins().find { it.id.equals(coinId, ignoreCase = true) || it.symbol.equals(coinId, ignoreCase = true) }
            ?: getDefaultCoins().first()

        val favorites = favoriteCoinIds.value
        val isFav = foundCoin.id in favorites || foundCoin.symbol.lowercase() in favorites
        val detail = CoinMapper.mapCoinToDetail(foundCoin).copy(isFavorite = isFav)
        Result.success(detail)
    }

    override suspend fun getHistoricalPrices(symbol: String, timeframe: String): Result<List<PricePoint>> = withContext(ioDispatcher) {
        try {
            val pairSymbol = if (symbol.endsWith("USDT")) symbol else "${symbol.uppercase()}USDT"
            val (interval, limit) = when (timeframe.uppercase()) {
                "24H", "DAILY" -> Pair("1h", 24)
                "WEEKLY", "7D" -> Pair("4h", 28)
                "MONTHLY", "1M" -> Pair("1d", 30)
                "YEARLY", "1Y" -> Pair("1w", 52)
                else -> Pair("1h", 24)
            }

            val klines = try {
                binanceApi.getKlines(pairSymbol, interval, limit)
            } catch (e: Exception) {
                null
            }

            if (!klines.isNullOrEmpty()) {
                val formatter = SimpleDateFormat(if (timeframe.contains("24") || timeframe.contains("H")) "HH:mm" else "EEE", Locale.getDefault())
                val points = klines.mapNotNull { row ->
                    try {
                        val time = (row[0] as? Number)?.toLong() ?: return@mapNotNull null
                        val close = (row[4] as? String)?.toDoubleOrNull() ?: return@mapNotNull null
                        PricePoint(
                            timestamp = time,
                            price = close,
                            label = formatter.format(Date(time))
                        )
                    } catch (e: Exception) {
                        null
                    }
                }
                if (points.isNotEmpty()) {
                    return@withContext Result.success(points)
                }
            }

            // Generate realistic curve based on current coin price
            val coin = cachedCoins.value.find { it.symbol.equals(symbol, ignoreCase = true) }
            val basePrice = coin?.price ?: 106861.0
            val generated = generateSimulatedHistory(basePrice, timeframe)
            Result.success(generated)
        } catch (e: Exception) {
            val coin = cachedCoins.value.find { it.symbol.equals(symbol, ignoreCase = true) }
            val basePrice = coin?.price ?: 106861.0
            Result.success(generateSimulatedHistory(basePrice, timeframe))
        }
    }

    override fun observeRealtimePrices(): Flow<PriceUpdate> {
        return webSocketDataSource.observePriceUpdates()
    }

    override fun observeConnectionState(): Flow<WebSocketConnectionState> {
        return webSocketDataSource.connectionState
    }

    override fun getFavoriteCoinIds(): Flow<Set<String>> {
        return favoriteCoinIds.asStateFlow()
    }

    override suspend fun toggleFavorite(coinId: String) {
        val cleanId = coinId.lowercase()
        val current = favoriteCoinIds.value.toMutableSet()
        if (cleanId in current) {
            current.remove(cleanId)
        } else {
            current.add(cleanId)
        }
        favoriteCoinIds.value = current

        // Update cached coins state
        cachedCoins.value = cachedCoins.value.map { coin ->
            coin.copy(isFavorite = coin.id in current || coin.symbol.lowercase() in current)
        }
    }

    override suspend fun reconnectWebSocket() {
        webSocketDataSource.reconnect()
    }

    private fun generateSimulatedHistory(basePrice: Double, timeframe: String): List<PricePoint> {
        val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val pointCount = if (timeframe.equals("Weekly", ignoreCase = true) || timeframe == "7D") 7 else 12
        val list = mutableListOf<PricePoint>()
        var current = basePrice * 0.94

        val random = Random(symbolHash(basePrice))
        for (i in 0 until pointCount) {
            val deltaPercent = (random.nextDouble() - 0.46) * 0.04
            current = (current * (1 + deltaPercent)).coerceAtLeast(basePrice * 0.7)
            val label = if (pointCount == 7) days[i % 7] else "Pt ${i + 1}"
            list.add(
                PricePoint(
                    timestamp = System.currentTimeMillis() - (pointCount - i) * 86400000L,
                    price = current,
                    label = label
                )
            )
        }
        // Ensure last point matches current price
        list[list.lastIndex] = list.last().copy(price = basePrice)
        return list
    }

    private fun symbolHash(price: Double): Int = (price * 100).toInt()

    private fun getDefaultCoins(): List<Coin> = listOf(
        Coin(
            id = "bitcoin",
            name = "Bitcoin",
            symbol = "BTC",
            price = 106861.00,
            priceChange24h = 2.70,
            high24h = 108250.00,
            low24h = 104100.00,
            volume24h = 34_500_000_000.0,
            marketCap = 2_100_000_000_000.0,
            sparkline = listOf(102000.0, 103500.0, 104200.0, 105100.0, 106861.0),
            rank = 1,
            isFavorite = true,
            category = "Layer 1"
        ),
        Coin(
            id = "ethereum",
            name = "Ethereum",
            symbol = "ETH",
            price = 44828.13,
            priceChange24h = 1.90,
            high24h = 45200.00,
            low24h = 43900.00,
            volume24h = 18_200_000_000.0,
            marketCap = 540_000_000_000.0,
            sparkline = listOf(42000.0, 43100.0, 44200.0, 44828.13),
            rank = 2,
            isFavorite = true,
            category = "Layer 1"
        ),
        Coin(
            id = "cardano",
            name = "Cardano",
            symbol = "ADA",
            price = 9833.02,
            priceChange24h = -0.70,
            high24h = 10100.00,
            low24h = 9650.00,
            volume24h = 1_200_000_000.0,
            marketCap = 35_000_000_000.0,
            sparkline = listOf(10100.0, 9950.0, 9880.0, 9833.02),
            rank = 3,
            isFavorite = false,
            category = "Layer 1"
        ),
        Coin(
            id = "tether",
            name = "Tether",
            symbol = "USDT",
            price = 1.00,
            priceChange24h = 0.01,
            high24h = 1.001,
            low24h = 0.999,
            volume24h = 58_000_000_000.0,
            marketCap = 115_000_000_000.0,
            rank = 4,
            isFavorite = false,
            category = "Stablecoin"
        ),
        Coin(
            id = "solana",
            name = "Solana",
            symbol = "SOL",
            price = 214.50,
            priceChange24h = 5.42,
            high24h = 218.00,
            low24h = 198.50,
            volume24h = 8_500_000_000.0,
            marketCap = 98_000_000_000.0,
            sparkline = listOf(195.0, 202.0, 208.0, 214.5),
            rank = 5,
            isFavorite = true,
            category = "Layer 1"
        ),
        Coin(
            id = "binancecoin",
            name = "BNB",
            symbol = "BNB",
            price = 685.20,
            priceChange24h = 1.15,
            high24h = 692.00,
            low24h = 674.00,
            volume24h = 1_800_000_000.0,
            marketCap = 99_000_000_000.0,
            rank = 6,
            isFavorite = false,
            category = "Layer 1"
        ),
        Coin(
            id = "ripple",
            name = "XRP",
            symbol = "XRP",
            price = 2.45,
            priceChange24h = 8.60,
            high24h = 2.55,
            low24h = 2.22,
            volume24h = 6_400_000_000.0,
            marketCap = 138_000_000_000.0,
            rank = 7,
            isFavorite = false,
            category = "Payment"
        ),
        Coin(
            id = "dogecoin",
            name = "Dogecoin",
            symbol = "DOGE",
            price = 0.285,
            priceChange24h = -3.20,
            high24h = 0.305,
            low24h = 0.278,
            volume24h = 2_900_000_000.0,
            marketCap = 41_000_000_000.0,
            rank = 8,
            isFavorite = false,
            category = "Meme"
        ),
        Coin(
            id = "avalanche-2",
            name = "Avalanche",
            symbol = "AVAX",
            price = 32.80,
            priceChange24h = 4.10,
            high24h = 33.50,
            low24h = 31.20,
            volume24h = 650_000_000.0,
            marketCap = 13_000_000_000.0,
            rank = 9,
            isFavorite = false,
            category = "Layer 1"
        ),
        Coin(
            id = "chainlink",
            name = "Chainlink",
            symbol = "LINK",
            price = 18.75,
            priceChange24h = 3.85,
            high24h = 19.10,
            low24h = 17.90,
            volume24h = 720_000_000.0,
            marketCap = 11_200_000_000.0,
            rank = 10,
            isFavorite = false,
            category = "DeFi"
        ),
        Coin(
            id = "polkadot",
            name = "Polkadot",
            symbol = "DOT",
            price = 7.82,
            priceChange24h = -1.15,
            high24h = 8.10,
            low24h = 7.70,
            volume24h = 320_000_000.0,
            marketCap = 11_000_000_000.0,
            rank = 11,
            isFavorite = false,
            category = "Infrastructure"
        ),
        Coin(
            id = "near",
            name = "NEAR Protocol",
            symbol = "NEAR",
            price = 5.64,
            priceChange24h = 6.70,
            high24h = 5.80,
            low24h = 5.25,
            volume24h = 480_000_000.0,
            marketCap = 6_800_000_000.0,
            rank = 12,
            isFavorite = false,
            category = "Layer 1"
        )
    )
}
