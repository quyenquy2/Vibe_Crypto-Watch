package com.example.cryptowatch.presentation.portfolio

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cryptowatch.presentation.components.AllocationSection
import com.example.cryptowatch.presentation.components.CoinIconBadge
import com.example.cryptowatch.presentation.components.InteractivePriceChart
import com.example.cryptowatch.presentation.components.formatCoinPrice
import com.example.cryptowatch.presentation.theme.AccentBlue
import com.example.cryptowatch.presentation.theme.BitFundsBorder
import com.example.cryptowatch.presentation.theme.BitFundsCanvas
import com.example.cryptowatch.presentation.theme.BitFundsDark
import com.example.cryptowatch.presentation.theme.BitFundsMuted
import com.example.cryptowatch.presentation.theme.CryptoGreen
import com.example.cryptowatch.presentation.theme.HeaderGradient
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PortfolioScreen(
    uiState: PortfolioUiState,
    onIntent: (PortfolioIntent) -> Unit,
    onNavigateToDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val currencyFormatter = remember { NumberFormat.getCurrencyInstance(Locale.US) }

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
                    .height(260.dp)
                    .background(brush = HeaderGradient)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                // Top App Bar with Portfolio Title and 3-dots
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
                            text = "Portfolio",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = BitFundsDark
                        )
                        IconButton(onClick = {}) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Portfolio Options",
                                tint = BitFundsDark
                            )
                        }
                    }
                }

                // Total Assets Label + Value + Change
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Text(
                            text = "Total Assets",
                            fontSize = 13.sp,
                            color = BitFundsMuted,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = currencyFormatter.format(uiState.totalAssets),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = BitFundsDark,
                                letterSpacing = (-0.5).sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "+${String.format(Locale.US, "%.1f", uiState.changePercent)}%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = CryptoGreen
                            )
                        }
                    }
                }

                // Timeframe Selector Pills (Weekly, Monthly, Yearly)
                item {
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val timeframes = listOf("Weekly", "Monthly", "Yearly")
                        timeframes.forEach { tf ->
                            val isSelected = tf.equals(uiState.selectedTimeframe, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelected) BitFundsDark else Color.White)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) BitFundsDark else BitFundsBorder,
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .clickable { onIntent(PortfolioIntent.SelectTimeframe(tf)) }
                                    .padding(horizontal = 16.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = tf,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else BitFundsMuted
                                )
                            }
                        }
                    }
                }

                // Interactive Historical Line Chart
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    InteractivePriceChart(
                        pricePoints = uiState.chartPoints,
                        selectedPoint = uiState.selectedPoint,
                        onPointSelected = { pt ->
                            onIntent(PortfolioIntent.SelectChartPoint(pt))
                        },
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }

                // Allocation Section
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    AllocationSection(
                        onViewMore = { onIntent(PortfolioIntent.ToggleExpandAllocation) }
                    )
                }

                // Expanded Holdings List
                if (uiState.isAllocationExpanded && uiState.holdings.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "My Holdings",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = BitFundsDark,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }

                    items(uiState.holdings) { holding ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 5.dp)
                                .clickable { onNavigateToDetail(holding.coin.symbol) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BitFundsBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CoinIconBadge(symbol = holding.coin.symbol, size = 38)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = holding.coin.name,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.sp,
                                            color = BitFundsDark
                                        )
                                        Text(
                                            text = "${holding.amount} ${holding.coin.symbol}",
                                            fontSize = 12.sp,
                                            color = BitFundsMuted
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = formatCoinPrice(holding.currentValue),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = BitFundsDark
                                    )
                                    Text(
                                        text = "${holding.allocationPercentage.toInt()}% of portfolio",
                                        fontSize = 12.sp,
                                        color = AccentBlue,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}
