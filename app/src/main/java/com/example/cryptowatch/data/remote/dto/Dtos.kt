package com.example.cryptowatch.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BinanceTickerDto(
    @Json(name = "symbol") val symbol: String,
    @Json(name = "lastPrice") val lastPrice: String?,
    @Json(name = "priceChangePercent") val priceChangePercent: String?,
    @Json(name = "highPrice") val highPrice: String?,
    @Json(name = "lowPrice") val lowPrice: String?,
    @Json(name = "volume") val volume: String?,
    @Json(name = "quoteVolume") val quoteVolume: String?
)

@JsonClass(generateAdapter = true)
data class BinanceMiniTickerWsDto(
    @Json(name = "s") val symbol: String?,
    @Json(name = "c") val closePrice: String?,
    @Json(name = "h") val highPrice: String?,
    @Json(name = "l") val lowPrice: String?,
    @Json(name = "v") val volume: String?,
    @Json(name = "q") val quoteVolume: String?
)

@JsonClass(generateAdapter = true)
data class BinanceKlineDto(
    val openTime: Long,
    val open: String,
    val high: String,
    val low: String,
    val close: String,
    val volume: String,
    val closeTime: Long
)

@JsonClass(generateAdapter = true)
data class CoinCapAssetDto(
    @Json(name = "id") val id: String,
    @Json(name = "rank") val rank: String?,
    @Json(name = "symbol") val symbol: String,
    @Json(name = "name") val name: String,
    @Json(name = "supply") val supply: String?,
    @Json(name = "marketCapUsd") val marketCapUsd: String?,
    @Json(name = "volumeUsd24Hr") val volumeUsd24Hr: String?,
    @Json(name = "priceUsd") val priceUsd: String?,
    @Json(name = "changePercent24Hr") val changePercent24Hr: String?,
    @Json(name = "vwap24Hr") val vwap24Hr: String?
)

@JsonClass(generateAdapter = true)
data class CoinCapResponse(
    @Json(name = "data") val data: List<CoinCapAssetDto>?,
    @Json(name = "timestamp") val timestamp: Long?
)

@JsonClass(generateAdapter = true)
data class CoinCapSingleResponse(
    @Json(name = "data") val data: CoinCapAssetDto?,
    @Json(name = "timestamp") val timestamp: Long?
)

@JsonClass(generateAdapter = true)
data class CoinCapHistoryPointDto(
    @Json(name = "priceUsd") val priceUsd: String?,
    @Json(name = "time") val time: Long?,
    @Json(name = "date") val date: String?
)

@JsonClass(generateAdapter = true)
data class CoinCapHistoryResponse(
    @Json(name = "data") val data: List<CoinCapHistoryPointDto>?,
    @Json(name = "timestamp") val timestamp: Long?
)
