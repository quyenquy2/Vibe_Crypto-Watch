package com.example.cryptowatch.presentation.detail

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cryptowatch.domain.model.WebSocketConnectionState
import com.example.cryptowatch.presentation.components.CoinIconBadge
import com.example.cryptowatch.presentation.components.InteractivePriceChart
import com.example.cryptowatch.presentation.components.formatCoinPrice
import com.example.cryptowatch.presentation.theme.AccentBlue
import com.example.cryptowatch.presentation.theme.BitFundsBorder
import com.example.cryptowatch.presentation.theme.BitFundsCanvas
import com.example.cryptowatch.presentation.theme.BitFundsDark
import com.example.cryptowatch.presentation.theme.BitFundsMuted
import com.example.cryptowatch.presentation.theme.CryptoGreen
import com.example.cryptowatch.presentation.theme.CryptoGreenLight
import com.example.cryptowatch.presentation.theme.CryptoRed
import com.example.cryptowatch.presentation.theme.CryptoRedLight
import com.example.cryptowatch.presentation.theme.HeaderGradient
import java.util.Locale

@Composable
fun CoinDetailScreen(
    uiState: CoinDetailUiState,
    onIntent: (CoinDetailIntent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coin = uiState.coin
    val currentPrice = uiState.livePrice ?: coin?.price ?: 0.0

    var previousPrice by remember { mutableDoubleStateOf(currentPrice) }
    var flashColor by remember { mutableStateOf(Color.Transparent) }

    LaunchedEffect(currentPrice) {
        if (currentPrice != previousPrice && previousPrice > 0.0) {
            flashColor = if (currentPrice > previousPrice) CryptoGreenLight else CryptoRedLight
            previousPrice = currentPrice
            kotlinx.coroutines.delay(600)
            flashColor = Color.Transparent
        } else {
            previousPrice = currentPrice
        }
    }

    val animatedBg by animateColorAsState(
        targetValue = flashColor,
        animationSpec = tween(300),
        label = "detail_flash"
    )

    Scaffold(
        containerColor = BitFundsCanvas,
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (coin != null) {
                SurfaceBottomBar(coinSymbol = coin.symbol)
            }
        }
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

            if (uiState.isLoading && coin == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = BitFundsDark)
                }
            } else if (coin != null) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Top App Bar
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onNavigateBack) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Back",
                                    tint = BitFundsDark
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CoinIconBadge(symbol = coin.symbol, size = 28)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = coin.name,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BitFundsDark
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = coin.symbol,
                                    fontSize = 14.sp,
                                    color = BitFundsMuted,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            IconButton(onClick = { onIntent(CoinDetailIntent.ToggleFavorite) }) {
                                Icon(
                                    imageVector = if (coin.isFavorite) Icons.Default.Star else Icons.Outlined.StarBorder,
                                    contentDescription = "Toggle Favorite",
                                    tint = if (coin.isFavorite) Color(0xFFF59E0B) else BitFundsDark
                                )
                            }
                        }
                    }

                    // Price Hero Section with Live Badge
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp)
                                .background(animatedBg, RoundedCornerShape(16.dp))
                                .padding(vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatCoinPrice(currentPrice),
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BitFundsDark,
                                    letterSpacing = (-0.5).sp
                                )

                                // Live WebSocket Pulse Indicator
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .background(
                                            color = if (uiState.connectionState == WebSocketConnectionState.CONNECTED) CryptoGreenLight else Color(0xFFF1F5F9),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .background(
                                                color = if (uiState.connectionState == WebSocketConnectionState.CONNECTED) CryptoGreen else BitFundsMuted,
                                                shape = CircleShape
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (uiState.connectionState == WebSocketConnectionState.CONNECTED) "LIVE" else "WS",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (uiState.connectionState == WebSocketConnectionState.CONNECTED) CryptoGreen else BitFundsMuted
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val isPositive = coin.priceChange24h >= 0
                                val color = if (isPositive) CryptoGreen else CryptoRed
                                Text(
                                    text = "${if (isPositive) "+" else ""}${String.format(Locale.US, "%.2f", coin.priceChange24h)}%",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = color
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "24h High: ${formatCoinPrice(coin.high24h)}",
                                    fontSize = 12.sp,
                                    color = BitFundsMuted
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Low: ${formatCoinPrice(coin.low24h)}",
                                    fontSize = 12.sp,
                                    color = BitFundsMuted
                                )
                            }
                        }
                    }

                    // Timeframe Chips (24H, 7D, 1M, 1Y, ALL)
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("24H", "7D", "1M", "1Y").forEach { tf ->
                                val isSelected = tf.equals(uiState.selectedTimeframe, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isSelected) BitFundsDark else Color.White)
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) BitFundsDark else BitFundsBorder,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable { onIntent(CoinDetailIntent.SelectTimeframe(tf)) }
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = tf,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else BitFundsMuted
                                    )
                                }
                            }
                        }
                    }

                    // Chart
                    item {
                        Spacer(modifier = Modifier.height(14.dp))
                        InteractivePriceChart(
                            pricePoints = uiState.historicalPrices,
                            selectedPoint = uiState.selectedPricePoint,
                            onPointSelected = { pt ->
                                onIntent(CoinDetailIntent.SelectChartPoint(pt))
                            },
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }

                    // Statistics Card
                    item {
                        Spacer(modifier = Modifier.height(20.dp))
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BitFundsBorder)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = "Market Statistics",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BitFundsDark
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                StatRow(label = "Market Cap", value = formatLargeNumber(coin.marketCap))
                                StatRow(label = "24h Trading Volume", value = formatLargeNumber(coin.volume24h))
                                StatRow(label = "24h High", value = formatCoinPrice(coin.high24h))
                                StatRow(label = "24h Low", value = formatCoinPrice(coin.low24h))
                                StatRow(label = "All Time High", value = formatCoinPrice(coin.allTimeHigh))
                                StatRow(label = "Circulating Supply", value = "${formatLargeNumber(coin.circulatingSupply)} ${coin.symbol}")
                            }
                        }
                    }

                    // About Coin Card
                    item {
                        Spacer(modifier = Modifier.height(14.dp))
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BitFundsBorder)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = "About ${coin.name}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BitFundsDark
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = coin.description,
                                    fontSize = 13.sp,
                                    color = BitFundsMuted,
                                    lineHeight = 20.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = BitFundsMuted
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = BitFundsDark
        )
    }
}

@Composable
private fun SurfaceBottomBar(coinSymbol: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {},
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BitFundsBorder)
            ) {
                Text(
                    text = "Sell $coinSymbol",
                    fontWeight = FontWeight.Bold,
                    color = CryptoRed,
                    fontSize = 14.sp
                )
            }

            Button(
                onClick = {},
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BitFundsDark)
            ) {
                Text(
                    text = "Buy $coinSymbol",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }
    }
}

private fun formatLargeNumber(number: Double): String {
    return when {
        number >= 1_000_000_000_000 -> "$%.2f T".format(Locale.US, number / 1_000_000_000_000)
        number >= 1_000_000_000 -> "$%.2f B".format(Locale.US, number / 1_000_000_000)
        number >= 1_000_000 -> "$%.2f M".format(Locale.US, number / 1_000_000)
        number >= 1_000 -> "$%.2f K".format(Locale.US, number / 1_000)
        else -> "$%.2f".format(Locale.US, number)
    }
}
