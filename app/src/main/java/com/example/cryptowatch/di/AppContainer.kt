package com.example.cryptowatch.di

import com.example.cryptowatch.data.remote.api.BinanceApiService
import com.example.cryptowatch.data.remote.api.CoinCapApiService
import com.example.cryptowatch.data.remote.websocket.CryptoWebSocketDataSource
import com.example.cryptowatch.data.repository.CryptoRepositoryImpl
import com.example.cryptowatch.domain.repository.CryptoRepository
import com.example.cryptowatch.domain.usecase.GetCoinDetailUseCase
import com.example.cryptowatch.domain.usecase.GetCoinsUseCase
import com.example.cryptowatch.domain.usecase.GetFavoritesUseCase
import com.example.cryptowatch.domain.usecase.GetHistoricalPricesUseCase
import com.example.cryptowatch.domain.usecase.ObserveConnectionStateUseCase
import com.example.cryptowatch.domain.usecase.ObserveRealtimePricesUseCase
import com.example.cryptowatch.domain.usecase.ToggleFavoriteUseCase
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

interface AppContainer {
    val cryptoRepository: CryptoRepository
    val getCoinsUseCase: GetCoinsUseCase
    val getCoinDetailUseCase: GetCoinDetailUseCase
    val getHistoricalPricesUseCase: GetHistoricalPricesUseCase
    val observeRealtimePricesUseCase: ObserveRealtimePricesUseCase
    val observeConnectionStateUseCase: ObserveConnectionStateUseCase
    val toggleFavoriteUseCase: ToggleFavoriteUseCase
    val getFavoritesUseCase: GetFavoritesUseCase
}

class DefaultAppContainer : AppContainer {

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    private val binanceRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.binance.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    private val coinCapRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.coincap.io/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    private val binanceApiService: BinanceApiService by lazy {
        binanceRetrofit.create(BinanceApiService::class.java)
    }

    private val coinCapApiService: CoinCapApiService by lazy {
        coinCapRetrofit.create(CoinCapApiService::class.java)
    }

    private val webSocketDataSource: CryptoWebSocketDataSource by lazy {
        CryptoWebSocketDataSource(okHttpClient)
    }

    override val cryptoRepository: CryptoRepository by lazy {
        CryptoRepositoryImpl(
            binanceApi = binanceApiService,
            coinCapApi = coinCapApiService,
            webSocketDataSource = webSocketDataSource
        )
    }

    override val getCoinsUseCase: GetCoinsUseCase by lazy {
        GetCoinsUseCase(cryptoRepository)
    }

    override val getCoinDetailUseCase: GetCoinDetailUseCase by lazy {
        GetCoinDetailUseCase(cryptoRepository)
    }

    override val getHistoricalPricesUseCase: GetHistoricalPricesUseCase by lazy {
        GetHistoricalPricesUseCase(cryptoRepository)
    }

    override val observeRealtimePricesUseCase: ObserveRealtimePricesUseCase by lazy {
        ObserveRealtimePricesUseCase(cryptoRepository)
    }

    override val observeConnectionStateUseCase: ObserveConnectionStateUseCase by lazy {
        ObserveConnectionStateUseCase(cryptoRepository)
    }

    override val toggleFavoriteUseCase: ToggleFavoriteUseCase by lazy {
        ToggleFavoriteUseCase(cryptoRepository)
    }

    override val getFavoritesUseCase: GetFavoritesUseCase by lazy {
        GetFavoritesUseCase(cryptoRepository)
    }
}
