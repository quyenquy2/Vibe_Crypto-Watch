package com.example.cryptowatch.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cryptowatch.domain.model.CoinDetail
import com.example.cryptowatch.domain.model.PricePoint
import com.example.cryptowatch.domain.usecase.GetCoinDetailUseCase
import com.example.cryptowatch.domain.usecase.GetHistoricalPricesUseCase
import com.example.cryptowatch.domain.usecase.ObserveConnectionStateUseCase
import com.example.cryptowatch.domain.usecase.ObserveRealtimePricesUseCase
import com.example.cryptowatch.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CoinDetailViewModel(
    private val coinSymbol: String,
    private val getCoinDetailUseCase: GetCoinDetailUseCase,
    private val getHistoricalPricesUseCase: GetHistoricalPricesUseCase,
    private val observeRealtimePricesUseCase: ObserveRealtimePricesUseCase,
    private val observeConnectionStateUseCase: ObserveConnectionStateUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CoinDetailUiState(isLoading = true))
    val uiState: StateFlow<CoinDetailUiState> = _uiState.asStateFlow()

    init {
        loadCoinDetail(coinSymbol)
        observeLivePrices()
        observeConnection()
    }

    fun processIntent(intent: CoinDetailIntent) {
        when (intent) {
            is CoinDetailIntent.LoadDetail -> loadCoinDetail(intent.coinId)
            is CoinDetailIntent.SelectTimeframe -> selectTimeframe(intent.timeframe)
            is CoinDetailIntent.SelectChartPoint -> selectPoint(intent.point)
            is CoinDetailIntent.ToggleFavorite -> toggleFavorite()
        }
    }

    private fun loadCoinDetail(symbol: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val detailResult = getCoinDetailUseCase(symbol)
            val historyResult = getHistoricalPricesUseCase(symbol, _uiState.value.selectedTimeframe)

            detailResult.onSuccess { detail ->
                val history = historyResult.getOrDefault(emptyList())
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        coin = detail,
                        historicalPrices = history,
                        livePrice = detail.price
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, error = err.message) }
            }
        }
    }

    private fun selectTimeframe(timeframe: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(selectedTimeframe = timeframe) }
            val symbol = _uiState.value.coin?.symbol ?: coinSymbol
            val result = getHistoricalPricesUseCase(symbol, timeframe)
            result.onSuccess { points ->
                _uiState.update { it.copy(historicalPrices = points) }
            }
        }
    }

    private fun selectPoint(point: PricePoint?) {
        _uiState.update { it.copy(selectedPricePoint = point) }
    }

    private fun toggleFavorite() {
        val currentCoin = _uiState.value.coin ?: return
        viewModelScope.launch {
            toggleFavoriteUseCase(currentCoin.id)
            _uiState.update { current ->
                current.copy(
                    coin = current.coin?.copy(isFavorite = !current.coin.isFavorite)
                )
            }
        }
    }

    private fun observeLivePrices() {
        observeRealtimePricesUseCase()
            .onEach { update ->
                val currentCoin = _uiState.value.coin
                if (currentCoin != null && currentCoin.symbol.equals(update.symbol, ignoreCase = true)) {
                    _uiState.update { current ->
                        current.copy(
                            livePrice = update.price,
                            coin = current.coin?.copy(
                                price = update.price,
                                priceChange24h = update.priceChange24h ?: current.coin.priceChange24h,
                                high24h = update.high24h ?: current.coin.high24h,
                                low24h = update.low24h ?: current.coin.low24h
                            )
                        )
                    }
                }
            }
            .catch { }
            .launchIn(viewModelScope)
    }

    private fun observeConnection() {
        observeConnectionStateUseCase()
            .onEach { state ->
                _uiState.update { it.copy(connectionState = state) }
            }
            .launchIn(viewModelScope)
    }

    class Factory(
        private val coinSymbol: String,
        private val getCoinDetailUseCase: GetCoinDetailUseCase,
        private val getHistoricalPricesUseCase: GetHistoricalPricesUseCase,
        private val observeRealtimePricesUseCase: ObserveRealtimePricesUseCase,
        private val observeConnectionStateUseCase: ObserveConnectionStateUseCase,
        private val toggleFavoriteUseCase: ToggleFavoriteUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CoinDetailViewModel(
                coinSymbol,
                getCoinDetailUseCase,
                getHistoricalPricesUseCase,
                observeRealtimePricesUseCase,
                observeConnectionStateUseCase,
                toggleFavoriteUseCase
            ) as T
        }
    }
}
