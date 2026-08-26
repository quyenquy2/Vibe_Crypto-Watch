package com.example.cryptowatch.presentation.market

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cryptowatch.presentation.components.CoinListItem
import com.example.cryptowatch.presentation.components.FilterChipsRow
import com.example.cryptowatch.presentation.components.TopMoversSection
import com.example.cryptowatch.presentation.theme.BitFundsBorder
import com.example.cryptowatch.presentation.theme.BitFundsCanvas
import com.example.cryptowatch.presentation.theme.BitFundsDark
import com.example.cryptowatch.presentation.theme.BitFundsMuted
import com.example.cryptowatch.presentation.theme.HeaderGradient

@Composable
fun MarketScreen(
    uiState: MarketUiState,
    onIntent: (MarketIntent) -> Unit,
    onNavigateToDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedSortMenu by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BitFundsCanvas,
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            // Header Gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(brush = HeaderGradient)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                // Top App Bar with Market Title & 3-dots
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Market",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = BitFundsDark
                        )
                        IconButton(onClick = {}) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Market Options",
                                tint = BitFundsDark
                            )
                        }
                    }
                }

                // Search Bar with Filter Icon
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    MarketSearchBar(
                        query = uiState.searchQuery,
                        onQueryChanged = { onIntent(MarketIntent.Search(it)) },
                        onFilterClick = { expandedSortMenu = true },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                // Filter Category Chips
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    FilterChipsRow(
                        selectedCategory = uiState.selectedCategory,
                        onCategorySelected = { onIntent(MarketIntent.SelectCategory(it)) }
                    )
                }

                // Top Movers Carousel
                if (uiState.topMovers.isNotEmpty() && uiState.searchQuery.isEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(20.dp))
                        TopMoversSection(
                            topCoins = uiState.topMovers,
                            onCoinClick = { onNavigateToDetail(it.symbol) }
                        )
                    }
                }

                // Token Section Header with Sort Selector
                item {
                    Spacer(modifier = Modifier.height(22.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Token",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = BitFundsDark
                        )

                        Box {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { expandedSortMenu = true }
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = uiState.sortType,
                                    fontSize = 13.sp,
                                    color = BitFundsMuted,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.SwapVert,
                                    contentDescription = "Sort Tokens",
                                    tint = BitFundsMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = expandedSortMenu,
                                onDismissRequest = { expandedSortMenu = false }
                            ) {
                                listOf(
                                    "Market Cap",
                                    "Price: High to Low",
                                    "Price: Low to High",
                                    "24h Change"
                                ).forEach { sortOption ->
                                    DropdownMenuItem(
                                        text = { Text(sortOption) },
                                        onClick = {
                                            onIntent(MarketIntent.SortBy(sortOption))
                                            expandedSortMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Token List Items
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
                } else {
                    items(
                        items = uiState.filteredCoins,
                        key = { "market_${it.symbol}" }
                    ) { coin ->
                        CoinListItem(
                            coin = coin,
                            onClick = { onNavigateToDetail(coin.symbol) },
                            onToggleFavorite = { onIntent(MarketIntent.ToggleFavorite(coin.id)) }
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

@Composable
fun MarketSearchBar(
    query: String,
    onQueryChanged: (String) -> Unit,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, BitFundsBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = BitFundsMuted,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search",
                        color = BitFundsMuted.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChanged,
                    textStyle = TextStyle(
                        color = BitFundsDark,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("market_search_input")
                )
            }

            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChanged("") },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear Search",
                        tint = BitFundsMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            IconButton(
                onClick = onFilterClick,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Filter Options",
                    tint = BitFundsDark,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
