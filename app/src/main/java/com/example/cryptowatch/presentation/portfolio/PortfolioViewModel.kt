package com.example.cryptowatch.presentation.portfolio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cryptowatch.domain.model.Coin
import com.example.cryptowatch.domain.model.PortfolioCategory
import com.example.cryptowatch.domain.model.PortfolioHolding
import com.example.cryptowatch.domain.model.PricePoint
import com.example.cryptowatch.domain.usecase.GetCoinsUseCase
import com.example.cryptowatch.domain.usecase.GetHistoricalPricesUseCase
import com.example.cryptowatch.domain.usecase.ObserveRealtimePricesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PortfolioViewModel(
    private val getCoinsUseCase: GetCoinsUseCase,
    private val getHistoricalPricesUseCase: GetHistoricalPricesUseCase,
    private val observeRealtimePricesUseCase: ObserveRealtimePricesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PortfolioUiState(isLoading = true))
    val uiState: StateFlow<PortfolioUiState> = _uiState.asStateFlow()

    init {
        loadPortfolio()
        observeLivePrices()
    }

    fun processIntent(intent: PortfolioIntent) {
        when (intent) {
            is PortfolioIntent.LoadPortfolio -> loadPortfolio()
            is PortfolioIntent.SelectTimeframe -> selectTimeframe(intent.timeframe)
            is PortfolioIntent.SelectChartPoint -> selectChartPoint(intent.point)
            is PortfolioIntent.ToggleExpandAllocation -> toggleExpandAllocation()
        }
    }

    private fun loadPortfolio() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val coinsResult = getCoinsUseCase()
            val historyResult = getHistoricalPricesUseCase("BTC", _uiState.value.selectedTimeframe)

            val coins = coinsResult.getOrDefault(emptyList())
            val points = historyResult.getOrDefault(generateDefaultChartPoints(_uiState.value.selectedTimeframe))

            val holdings = buildHoldings(coins)
            val categories = buildCategories()

            _uiState.update { current ->
                current.copy(
                    isLoading = false,
                    chartPoints = points,
                    holdings = holdings,
                    categories = categories
                )
            }
        }
    }

    private fun selectTimeframe(timeframe: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(selectedTimeframe = timeframe) }
            val result = getHistoricalPricesUseCase("BTC", timeframe)
            val points = result.getOrDefault(generateDefaultChartPoints(timeframe))
            _uiState.update { it.copy(chartPoints = points) }
        }
    }

    private fun selectChartPoint(point: PricePoint?) {
        _uiState.update { it.copy(selectedPoint = point) }
    }

    private fun toggleExpandAllocation() {
        _uiState.update { it.copy(isAllocationExpanded = !it.isAllocationExpanded) }
    }

    private fun observeLivePrices() {
        observeRealtimePricesUseCase()
            .onEach { update ->
                _uiState.update { current ->
                    val updatedHoldings = current.holdings.map { holding ->
                        if (holding.coin.symbol.equals(update.symbol, ignoreCase = true)) {
                            val updatedCoin = holding.coin.copy(
                                price = update.price,
                                priceChange24h = update.priceChange24h ?: holding.coin.priceChange24h
                            )
                            val newHoldingValue = holding.amount * update.price
                            holding.copy(coin = updatedCoin, currentValue = newHoldingValue)
                        } else {
                            holding
                        }
                    }
                    val total = updatedHoldings.sumOf { it.currentValue }
                    current.copy(
                        holdings = updatedHoldings,
                        totalAssets = if (total > 0) total else current.totalAssets
                    )
                }
            }
            .catch { }
            .launchIn(viewModelScope)
    }

    private fun buildHoldings(coins: List<Coin>): List<PortfolioHolding> {
        val btc = coins.find { it.symbol == "BTC" } ?: Coin(id = "btc", name = "Bitcoin", symbol = "BTC", price = 106861.0, priceChange24h = 2.7)
        val eth = coins.find { it.symbol == "ETH" } ?: Coin(id = "eth", name = "Ethereum", symbol = "ETH", price = 44828.13, priceChange24h = 1.9)
        val ada = coins.find { it.symbol == "ADA" } ?: Coin(id = "ada", name = "Cardano", symbol = "ADA", price = 9833.02, priceChange24h = -0.7)
        val sol = coins.find { it.symbol == "SOL" } ?: Coin(id = "sol", name = "Solana", symbol = "SOL", price = 214.50, priceChange24h = 5.4)

        return listOf(
            PortfolioHolding(btc, amount = 0.14, currentValue = 0.14 * btc.price, allocationPercentage = 45.0, category = "Crypto"),
            PortfolioHolding(eth, amount = 1.85, currentValue = 1.85 * eth.price, allocationPercentage = 30.0, category = "Crypto"),
            PortfolioHolding(sol, amount = 12.0, currentValue = 12.0 * sol.price, allocationPercentage = 15.0, category = "Staked"),
            PortfolioHolding(ada, amount = 250.0, currentValue = 250.0 * ada.price, allocationPercentage = 10.0, category = "DeFi")
        )
    }

    private fun buildCategories(): List<PortfolioCategory> = listOf(
        PortfolioCategory(name = "Crypto", assetCount = 12, percentage = 45.0, colorHex = 0xFF3B82F6),
        PortfolioCategory(name = "Staked", assetCount = 6, percentage = 30.0, colorHex = 0xFFF59E0B),
        PortfolioCategory(name = "DeFi", assetCount = 4, percentage = 25.0, colorHex = 0xFF8B5CF6)
    )

    private fun generateDefaultChartPoints(timeframe: String): List<PricePoint> {
        val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val base = 829.0
        val sampleOffsets = listOf(-45.0, 30.0, -10.0, 95.0, -20.0, 40.0, 70.0)
        return days.mapIndexed { idx, day ->
            PricePoint(
                timestamp = System.currentTimeMillis() - (7 - idx) * 86400000L,
                price = base + sampleOffsets[idx],
                label = day
            )
        }
    }

    class Factory(
        private val getCoinsUseCase: GetCoinsUseCase,
        private val getHistoricalPricesUseCase: GetHistoricalPricesUseCase,
        private val observeRealtimePricesUseCase: ObserveRealtimePricesUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PortfolioViewModel(
                getCoinsUseCase,
                getHistoricalPricesUseCase,
                observeRealtimePricesUseCase
            ) as T
        }
    }
}
