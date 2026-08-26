package com.example.cryptowatch.data.remote.api

import com.example.cryptowatch.data.remote.dto.BinanceTickerDto
import com.example.cryptowatch.data.remote.dto.CoinCapHistoryResponse
import com.example.cryptowatch.data.remote.dto.CoinCapResponse
import com.example.cryptowatch.data.remote.dto.CoinCapSingleResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface BinanceApiService {
    @GET("api/v3/ticker/24hr")
    suspend fun get24hrTickers(): List<BinanceTickerDto>

    @GET("api/v3/ticker/24hr")
    suspend fun getTicker(@Query("symbol") symbol: String): BinanceTickerDto

    @GET("api/v3/klines")
    suspend fun getKlines(
        @Query("symbol") symbol: String,
        @Query("interval") interval: String,
        @Query("limit") limit: Int = 30
    ): List<List<Any>>
}

interface CoinCapApiService {
    @GET("v2/assets")
    suspend fun getAssets(@Query("limit") limit: Int = 50): CoinCapResponse

    @GET("v2/assets/{id}")
    suspend fun getAssetById(@Path("id") id: String): CoinCapSingleResponse

    @GET("v2/assets/{id}/history")
    suspend fun getAssetHistory(
        @Path("id") id: String,
        @Query("interval") interval: String
    ): CoinCapHistoryResponse
}
