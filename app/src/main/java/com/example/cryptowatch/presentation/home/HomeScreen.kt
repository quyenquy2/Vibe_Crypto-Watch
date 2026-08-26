package com.example.cryptowatch.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cryptowatch.domain.model.Coin
import com.example.cryptowatch.presentation.components.AccountSection
import com.example.cryptowatch.presentation.components.BalanceSection
import com.example.cryptowatch.presentation.components.BitFundsTopBar
import com.example.cryptowatch.presentation.components.CoinListItem
import com.example.cryptowatch.presentation.components.FilterChipsRow
import com.example.cryptowatch.presentation.components.QuickActionRow
import com.example.cryptowatch.presentation.theme.BitFundsCanvas
import com.example.cryptowatch.presentation.theme.BitFundsDark
import com.example.cryptowatch.presentation.theme.BitFundsMuted
import com.example.cryptowatch.presentation.theme.HeaderGradient

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onIntent: (HomeIntent) -> Unit,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToAccounts: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = BitFundsCanvas,
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            // Background Header Gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .background(brush = HeaderGradient)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                // Top App Bar
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    BitFundsTopBar(
                        title = "BitFunds",
                        isBalanceVisible = uiState.isBalanceVisible,
                        onToggleBalanceVisibility = { onIntent(HomeIntent.ToggleBalanceVisibility) },
                        connectionState = uiState.connectionState,
                        onReconnectWebSocket = { onIntent(HomeIntent.ReconnectWebSocket) }
                    )
                }

                // Balance Section
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    BalanceSection(
                        balance = uiState.totalBalance,
                        changePercent = uiState.balanceChange24hPercent,
                        isBalanceVisible = uiState.isBalanceVisible
                    )
                }

                // Quick Action Buttons (Deposit, Send, Swap, More)
                item {
                    QuickActionRow(
                        onDeposit = { },
                        onSend = { },
                        onSwap = { },
                        onMore = { }
                    )
                }

                // Account Cards (Main Wallet, DeFi Vault)
                item {
                    AccountSection(
                        onViewAll = onNavigateToAccounts
                    )
                }

                // Watchlist Section Header & Filter Chips
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Watchlist",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = BitFundsDark
                        )
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "View All Watchlist",
                            tint = BitFundsMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    FilterChipsRow(
                        selectedCategory = uiState.selectedCategory,
                        onCategorySelected = { category ->
                            onIntent(HomeIntent.SelectCategory(category))
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Loading / Error / Empty / Coin List Content
                if (uiState.isLoading && uiState.coins.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = BitFundsDark,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                } else if (uiState.error != null && uiState.coins.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Unable to load market data",
                                fontWeight = FontWeight.Bold,
                                color = BitFundsDark,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = uiState.error,
                                color = BitFundsMuted,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { onIntent(HomeIntent.LoadCoins) },
                                colors = ButtonDefaults.buttonColors(containerColor = BitFundsDark)
                            ) {
                                Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Retry")
                            }
                        }
                    }
                } else {
                    items(
                        items = uiState.filteredCoins,
                        key = { it.symbol }
                    ) { coin ->
                        CoinListItem(
                            coin = coin,
                            onClick = { onNavigateToDetail(coin.symbol) },
                            onToggleFavorite = { onIntent(HomeIntent.ToggleFavorite(coin.id)) }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }
}
