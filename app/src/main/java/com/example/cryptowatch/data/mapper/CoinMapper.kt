package com.example.cryptowatch.data.mapper

import com.example.cryptowatch.data.remote.dto.BinanceTickerDto
import com.example.cryptowatch.data.remote.dto.CoinCapAssetDto
import com.example.cryptowatch.data.remote.dto.CoinCapHistoryPointDto
import com.example.cryptowatch.domain.model.Coin
import com.example.cryptowatch.domain.model.CoinDetail
import com.example.cryptowatch.domain.model.PricePoint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CoinMapper {

    private val coinNames = mapOf(
        "BTC" to "Bitcoin",
        "ETH" to "Ethereum",
        "SOL" to "Solana",
        "BNB" to "BNB",
        "ADA" to "Cardano",
        "XRP" to "Ripple",
        "DOGE" to "Dogecoin",
        "DOT" to "Polkadot",
        "AVAX" to "Avalanche",
        "LINK" to "Chainlink",
        "MATIC" to "Polygon",
        "NEAR" to "NEAR Protocol",
        "SUI" to "Sui",
        "UNI" to "Uniswap",
        "ATOM" to "Cosmos",
        "LTC" to "Litecoin",
        "SHIB" to "Shiba Inu",
        "PEPE" to "Pepe",
        "USDT" to "Tether",
        "USDC" to "USD Coin"
    )

    private val coinCategories = mapOf(
        "BTC" to "Layer 1",
        "ETH" to "Layer 1",
        "SOL" to "Layer 1",
        "BNB" to "Layer 1",
        "ADA" to "Layer 1",
        "XRP" to "Payment",
        "DOGE" to "Meme",
        "DOT" to "Infrastructure",
        "AVAX" to "Layer 1",
        "LINK" to "DeFi",
        "MATIC" to "Layer 2",
        "NEAR" to "Layer 1",
        "SUI" to "Layer 1",
        "UNI" to "DeFi",
        "USDT" to "Stablecoin",
        "USDC" to "Stablecoin"
    )

    fun mapBinanceTickerToCoin(dto: BinanceTickerDto, rank: Int = 1): Coin? {
        val symbol = dto.symbol
        if (!symbol.endsWith("USDT")) return null
        val cleanSymbol = symbol.removeSuffix("USDT")
        val name = coinNames[cleanSymbol] ?: cleanSymbol

        val price = dto.lastPrice?.toDoubleOrNull() ?: return null
        val change = dto.priceChangePercent?.toDoubleOrNull() ?: 0.0
        val high = dto.highPrice?.toDoubleOrNull() ?: price
        val low = dto.lowPrice?.toDoubleOrNull() ?: price
        val volume = dto.quoteVolume?.toDoubleOrNull() ?: 0.0
        val category = coinCategories[cleanSymbol] ?: "Crypto"

        return Coin(
            id = cleanSymbol.lowercase(),
            name = name,
            symbol = cleanSymbol,
            price = price,
            priceChange24h = change,
            high24h = high,
            low24h = low,
            volume24h = volume,
            marketCap = price * 19_000_000, // estimated or standard
            category = category,
            rank = rank,
            isFavorite = false
        )
    }

    fun mapCoinCapAssetToCoin(dto: CoinCapAssetDto): Coin {
        val symbol = dto.symbol.uppercase()
        val name = dto.name
        val price = dto.priceUsd?.toDoubleOrNull() ?: 0.0
        val change = dto.changePercent24Hr?.toDoubleOrNull() ?: 0.0
        val volume = dto.volumeUsd24Hr?.toDoubleOrNull() ?: 0.0
        val marketCap = dto.marketCapUsd?.toDoubleOrNull() ?: 0.0
        val rank = dto.rank?.toIntOrNull() ?: 1
        val category = coinCategories[symbol] ?: "Layer 1"

        return Coin(
            id = dto.id,
            name = name,
            symbol = symbol,
            price = price,
            priceChange24h = change,
            high24h = price * (1 + (change.coerceAtLeast(0.0) / 100) * 0.5),
            low24h = price * (1 - ((-change).coerceAtLeast(0.0) / 100) * 0.5),
            volume24h = volume,
            marketCap = marketCap,
            category = category,
            rank = rank,
            isFavorite = false
        )
    }

    fun mapCoinToDetail(coin: Coin): CoinDetail {
        val description = when (coin.symbol) {
            "BTC" -> "Bitcoin is a decentralized digital currency, without a central bank or single administrator, that can be sent from user to user on the peer-to-peer bitcoin network."
            "ETH" -> "Ethereum is a decentralized, open-source blockchain with smart contract functionality. Ether is the native cryptocurrency of the platform."
            "SOL" -> "Solana is a public blockchain platform with smart contract functionality designed for high throughput and scalability."
            "BNB" -> "BNB powers the BNB Chain ecosystem and is used for gas fees, staking, and participation in decentralized applications."
            "ADA" -> "Cardano is a proof-of-stake blockchain platform that says its goal is to allow changemakers, innovators and visionaries to bring about positive global change."
            "XRP" -> "XRP is the native cryptocurrency of the XRP Ledger, an open-source, public blockchain designed to facilitate faster and cheaper payments."
            else -> "${coin.name} (${coin.symbol}) is a prominent digital asset operating on blockchain technology with active trading volume and market utility."
        }

        return CoinDetail(
            id = coin.id,
            name = coin.name,
            symbol = coin.symbol,
            price = coin.price,
            priceChange24h = coin.priceChange24h,
            high24h = if (coin.high24h > 0) coin.high24h else coin.price * 1.03,
            low24h = if (coin.low24h > 0) coin.low24h else coin.price * 0.97,
            volume24h = coin.volume24h,
            marketCap = if (coin.marketCap > 0) coin.marketCap else coin.price * 20_000_000,
            rank = coin.rank,
            description = description,
            circulatingSupply = if (coin.price > 0) coin.marketCap / coin.price else 0.0,
            allTimeHigh = coin.price * 1.35,
            isFavorite = coin.isFavorite
        )
    }

    fun mapCoinCapHistoryToPricePoints(data: List<CoinCapHistoryPointDto>): List<PricePoint> {
        val formatter = SimpleDateFormat("MMM d", Locale.getDefault())
        return data.mapNotNull { point ->
            val price = point.priceUsd?.toDoubleOrNull() ?: return@mapNotNull null
            val time = point.time ?: System.currentTimeMillis()
            PricePoint(
                timestamp = time,
                price = price,
                label = formatter.format(Date(time))
            )
        }
    }
}
