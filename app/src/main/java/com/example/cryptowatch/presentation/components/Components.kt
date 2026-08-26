package com.example.cryptowatch.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cryptowatch.domain.model.Coin
import com.example.cryptowatch.domain.model.PricePoint
import com.example.cryptowatch.domain.model.WebSocketConnectionState
import com.example.cryptowatch.presentation.theme.AccentBlue
import com.example.cryptowatch.presentation.theme.AccentOrange
import com.example.cryptowatch.presentation.theme.AccentPink
import com.example.cryptowatch.presentation.theme.AccentPurple
import com.example.cryptowatch.presentation.theme.AccentTeal
import com.example.cryptowatch.presentation.theme.BitFundsBorder
import com.example.cryptowatch.presentation.theme.BitFundsDark
import com.example.cryptowatch.presentation.theme.BitFundsMuted
import com.example.cryptowatch.presentation.theme.CryptoGreen
import com.example.cryptowatch.presentation.theme.CryptoGreenLight
import com.example.cryptowatch.presentation.theme.CryptoRed
import com.example.cryptowatch.presentation.theme.CryptoRedLight
import java.text.NumberFormat
import java.util.Locale

@Composable
fun BitFundsTopBar(
    title: String,
    modifier: Modifier = Modifier,
    isBalanceVisible: Boolean = true,
    onToggleBalanceVisibility: () -> Unit = {},
    showActionIcons: Boolean = true,
    connectionState: WebSocketConnectionState = WebSocketConnectionState.CONNECTED,
    onReconnectWebSocket: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = BitFundsDark
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable { onReconnectWebSocket() }
                    .padding(top = 2.dp)
            ) {
                val (dotColor, statusText) = when (connectionState) {
                    WebSocketConnectionState.CONNECTED -> Pair(CryptoGreen, "Live WebSocket")
                    WebSocketConnectionState.CONNECTING -> Pair(AccentOrange, "Connecting...")
                    WebSocketConnectionState.RECONNECTING -> Pair(AccentOrange, "Reconnecting...")
                    WebSocketConnectionState.DISCONNECTED -> Pair(BitFundsMuted, "Offline (tap)")
                    WebSocketConnectionState.ERROR -> Pair(CryptoRed, "Error (tap to retry)")
                }
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(dotColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = statusText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = BitFundsMuted
                )
            }
        }

        if (showActionIcons) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.8f), CircleShape)
                        .clip(CircleShape)
                        .clickable { },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications",
                        tint = BitFundsDark,
                        modifier = Modifier.size(20.dp)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 8.dp, end = 8.dp)
                            .size(6.dp)
                            .background(CryptoRed, CircleShape)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.8f), CircleShape)
                        .clip(CircleShape)
                        .clickable { onToggleBalanceVisibility() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isBalanceVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Toggle Balance",
                        tint = BitFundsDark,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            brush = Brush.linearGradient(
                                listOf(Color(0xFF6366F1), Color(0xFFEC4899))
                            ),
                            shape = CircleShape
                        )
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "RQ",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "More Options",
                    tint = BitFundsDark
                )
            }
        }
    }
}

@Composable
fun BalanceSection(
    balance: Double,
    changePercent: Double,
    isBalanceVisible: Boolean,
    modifier: Modifier = Modifier,
    label: String = "Total Assets"
) {
    val formatter = remember { NumberFormat.getCurrencyInstance(Locale.US) }
    var selectedCurrency by remember { mutableStateOf("USD") }
    var expandedCurrencyMenu by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = if (isBalanceVisible) formatter.format(balance) else "••••••••",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = BitFundsDark,
                letterSpacing = (-0.5).sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isPositive = changePercent >= 0
                val color = if (isPositive) CryptoGreen else CryptoRed
                Text(
                    text = "${if (isPositive) "+" else ""}${String.format(Locale.US, "%.1f", changePercent)}%",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Last 24 hours",
                    fontSize = 14.sp,
                    color = BitFundsMuted
                )
            }
        }

        Box {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, BitFundsBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { expandedCurrencyMenu = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🇺🇸",
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = selectedCurrency,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BitFundsDark
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Select Currency",
                        tint = BitFundsMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = expandedCurrencyMenu,
                onDismissRequest = { expandedCurrencyMenu = false }
            ) {
                listOf("USD", "EUR", "GBP", "JPY", "VND").forEach { curr ->
                    DropdownMenuItem(
                        text = { Text(curr) },
                        onClick = {
                            selectedCurrency = curr
                            expandedCurrencyMenu = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun QuickActionRow(
    onDeposit: () -> Unit = {},
    onSend: () -> Unit = {},
    onSwap: () -> Unit = {},
    onMore: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        QuickActionButton(
            label = "Deposit",
            icon = Icons.Default.ArrowDownward,
            isPrimary = true,
            onClick = onDeposit,
            testTag = "deposit_action_btn"
        )
        QuickActionButton(
            label = "Send",
            icon = Icons.Default.ArrowUpward,
            isPrimary = false,
            onClick = onSend,
            testTag = "send_action_btn"
        )
        QuickActionButton(
            label = "Swap",
            icon = Icons.Default.SwapHoriz,
            isPrimary = false,
            onClick = onSwap,
            testTag = "swap_action_btn"
        )
        QuickActionButton(
            label = "More",
            icon = Icons.Default.MoreHoriz,
            isPrimary = false,
            onClick = onMore,
            testTag = "more_action_btn"
        )
    }
}

@Composable
fun QuickActionButton(
    label: String,
    icon: ImageVector,
    isPrimary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .testTag(testTag)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(
                    color = if (isPrimary) BitFundsDark else Color.White,
                    shape = CircleShape
                )
                .border(
                    width = if (isPrimary) 0.dp else 1.dp,
                    color = if (isPrimary) Color.Transparent else BitFundsBorder,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isPrimary) Color.White else BitFundsDark,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = BitFundsDark
        )
    }
}

@Composable
fun AccountSection(
    modifier: Modifier = Modifier,
    onViewAll: () -> Unit = {}
) {
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onViewAll() },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Account",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = BitFundsDark
            )
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "View Accounts",
                tint = BitFundsMuted,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AccountCard(
                title = "Main Wallet",
                amount = "$269,847.09",
                icon = Icons.Default.AccountBalanceWallet,
                iconBgColor = Color(0xFFE2E8F0),
                iconTint = BitFundsDark,
                modifier = Modifier.weight(1f)
            )

            AccountCard(
                title = "DeFi Vault",
                amount = "$12,732.09",
                icon = Icons.Default.Shield,
                iconBgColor = Color(0xFFDBEAFE),
                iconTint = AccentBlue,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun AccountCard(
    title: String,
    amount: String,
    icon: ImageVector,
    iconBgColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BitFundsBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(iconBgColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                color = BitFundsMuted,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = amount,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = BitFundsDark
            )
        }
    }
}

@Composable
fun FilterChipsRow(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    categories: List<String> = listOf("All", "Top Gainers", "Favorite", "New Listing", "24h Volume")
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { category ->
            val isSelected = category.equals(selectedCategory, ignoreCase = true)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isSelected) BitFundsDark else Color.White)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) BitFundsDark else BitFundsBorder,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable { onCategorySelected(category) }
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text(
                    text = category,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isSelected) Color.White else BitFundsMuted
                )
            }
        }
    }
}

@Composable
fun CoinListItem(
    coin: Coin,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "coin_item_${coin.symbol}"
) {
    var previousPrice by remember { mutableDoubleStateOf(coin.price) }
    var flashColor by remember { mutableStateOf(Color.Transparent) }

    LaunchedEffect(coin.price) {
        if (coin.price != previousPrice && previousPrice > 0.0) {
            flashColor = if (coin.price > previousPrice) CryptoGreenLight else CryptoRedLight
            previousPrice = coin.price
            kotlinx.coroutines.delay(600)
            flashColor = Color.Transparent
        } else {
            previousPrice = coin.price
        }
    }

    val animatedBg by animateColorAsState(
        targetValue = flashColor,
        animationSpec = tween(durationMillis = 300),
        label = "price_flash"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
            .background(animatedBg, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            CoinIconBadge(symbol = coin.symbol)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = coin.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BitFundsDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = coin.symbol,
                    fontSize = 12.sp,
                    color = BitFundsMuted,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatCoinPrice(coin.price),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = BitFundsDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                val isPositive = coin.priceChange24h >= 0
                val color = if (isPositive) CryptoGreen else CryptoRed
                Text(
                    text = "${if (isPositive) "+" else ""}${String.format(Locale.US, "%.1f", coin.priceChange24h)}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = color
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = { onToggleFavorite() },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = if (coin.isFavorite) Icons.Default.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Toggle Favorite",
                    tint = if (coin.isFavorite) AccentOrange else BitFundsMuted.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun CoinIconBadge(symbol: String, modifier: Modifier = Modifier, size: Int = 40) {
    val (bgColor, letter, iconTint) = when (symbol.uppercase()) {
        "BTC" -> Triple(Color(0xFFFFF7ED), "₿", Color(0xFFEA580C))
        "ETH" -> Triple(Color(0xFFEFF6FF), "Ξ", Color(0xFF2563EB))
        "SOL" -> Triple(Color(0xFFF5F3FF), "◎", Color(0xFF7C3AED))
        "BNB" -> Triple(Color(0xFFFEFCE8), "◆", Color(0xFFCA8A04))
        "ADA" -> Triple(Color(0xFFE0F2FE), "₳", Color(0xFF0284C7))
        "XRP" -> Triple(Color(0xFFF1F5F9), "✕", Color(0xFF334155))
        "DOGE" -> Triple(Color(0xFFFEF3C7), "Ð", Color(0xFFD97706))
        "USDT" -> Triple(Color(0xFFECFDF5), "₮", Color(0xFF059669))
        "AVAX" -> Triple(Color(0xFFFEE2E2), "▲", Color(0xFFDC2626))
        "LINK" -> Triple(Color(0xFFEFF6FF), "⬡", Color(0xFF1D4ED8))
        else -> Triple(Color(0xFFF1F5F9), symbol.take(1), BitFundsDark)
    }

    Box(
        modifier = modifier
            .size(size.dp)
            .background(bgColor, CircleShape)
            .border(1.dp, iconTint.copy(alpha = 0.2f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            color = iconTint,
            fontWeight = FontWeight.Bold,
            fontSize = (size * 0.45).sp
        )
    }
}

@Composable
fun InteractivePriceChart(
    pricePoints: List<PricePoint>,
    modifier: Modifier = Modifier,
    onPointSelected: (PricePoint?) -> Unit = {},
    selectedPoint: PricePoint? = null
) {
    if (pricePoints.isEmpty()) {
        Box(
            modifier = modifier.height(180.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Loading chart...", color = BitFundsMuted, fontSize = 13.sp)
        }
        return
    }

    var touchX by remember { mutableFloatStateOf(-1f) }
    val points = pricePoints

    val minPrice = remember(points) { points.minOf { it.price } }
    val maxPrice = remember(points) { points.maxOf { it.price } }
    val priceRange = if (maxPrice - minPrice > 0) maxPrice - minPrice else 1.0

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .pointerInput(points) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            touchX = offset.x
                            val idx = ((offset.x / size.width) * (points.size - 1))
                                .toInt()
                                .coerceIn(0, points.lastIndex)
                            onPointSelected(points[idx])
                        },
                        onDrag = { change, _ ->
                            touchX = change.position.x
                            val idx = ((change.position.x / size.width) * (points.size - 1))
                                .toInt()
                                .coerceIn(0, points.lastIndex)
                            onPointSelected(points[idx])
                        },
                        onDragEnd = {
                            touchX = -1f
                            onPointSelected(null)
                        },
                        onDragCancel = {
                            touchX = -1f
                            onPointSelected(null)
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val paddingBottom = 20.dp.toPx()
                val availableHeight = height - paddingBottom

                val coords = points.mapIndexed { index, point ->
                    val x = if (points.size > 1) (index.toFloat() / (points.size - 1)) * width else width / 2
                    val normalizedY = ((point.price - minPrice) / priceRange).toFloat()
                    val y = availableHeight - (normalizedY * (availableHeight * 0.75f)) - (availableHeight * 0.1f)
                    Offset(x, y)
                }

                val midY = availableHeight / 2
                drawLine(
                    color = AccentBlue.copy(alpha = 0.3f),
                    start = Offset(0f, midY),
                    end = Offset(width, midY),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )

                val strokePath = Path()
                val fillPath = Path()

                if (coords.isNotEmpty()) {
                    strokePath.moveTo(coords.first().x, coords.first().y)
                    fillPath.moveTo(coords.first().x, height)
                    fillPath.lineTo(coords.first().x, coords.first().y)

                    for (i in 0 until coords.size - 1) {
                        val p0 = coords[i]
                        val p1 = coords[i + 1]
                        val controlPoint1 = Offset(p0.x + (p1.x - p0.x) / 2, p0.y)
                        val controlPoint2 = Offset(p0.x + (p1.x - p0.x) / 2, p1.y)
                        strokePath.cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, p1.x, p1.y)
                        fillPath.cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, p1.x, p1.y)
                    }

                    fillPath.lineTo(coords.last().x, height)
                    fillPath.close()

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                AccentBlue.copy(alpha = 0.25f),
                                AccentBlue.copy(alpha = 0.05f),
                                Color.Transparent
                            )
                        )
                    )

                    drawPath(
                        path = strokePath,
                        color = AccentBlue,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                val activeIdx = if (touchX >= 0) {
                    ((touchX / width) * (coords.size - 1)).toInt().coerceIn(0, coords.lastIndex)
                } else {
                    (coords.size * 0.65).toInt().coerceIn(0, coords.lastIndex)
                }

                if (coords.isNotEmpty()) {
                    val activePoint = coords[activeIdx]

                    drawLine(
                        color = AccentBlue.copy(alpha = 0.4f),
                        start = Offset(activePoint.x, 0f),
                        end = Offset(activePoint.x, height),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    )

                    drawCircle(
                        color = Color.White,
                        radius = 7.dp.toPx(),
                        center = activePoint
                    )
                    drawCircle(
                        color = AccentBlue,
                        radius = 5.dp.toPx(),
                        center = activePoint
                    )
                }
            }

            val activePoint = selectedPoint ?: points.getOrNull((points.size * 0.65).toInt())
            if (activePoint != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 16.dp)
                        .background(AccentBlue, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = formatCoinPrice(activePoint.price),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val displayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            displayLabels.forEachIndexed { idx, label ->
                val isHighlighted = idx == 3
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
                    color = if (isHighlighted) AccentBlue else BitFundsMuted
                )
            }
        }
    }
}

@Composable
fun AllocationSection(
    modifier: Modifier = Modifier,
    onViewMore: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BitFundsBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Allocation",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = BitFundsDark
                    )
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Allocation Details",
                        tint = BitFundsMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp)),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(modifier = Modifier.weight(0.35f).fillMaxHeight().background(AccentBlue, RoundedCornerShape(4.dp)))
                    Box(modifier = Modifier.weight(0.25f).fillMaxHeight().background(AccentOrange, RoundedCornerShape(4.dp)))
                    Box(modifier = Modifier.weight(0.20f).fillMaxHeight().background(AccentPurple, RoundedCornerShape(4.dp)))
                    Box(modifier = Modifier.weight(0.12f).fillMaxHeight().background(AccentTeal, RoundedCornerShape(4.dp)))
                    Box(modifier = Modifier.weight(0.08f).fillMaxHeight().background(AccentPink, RoundedCornerShape(4.dp)))
                }

                Spacer(modifier = Modifier.height(16.dp))

                AllocationLegendItem(color = AccentBlue, title = "Crypto", count = "12 Assets")
                Spacer(modifier = Modifier.height(10.dp))
                AllocationLegendItem(color = AccentOrange, title = "Staked", count = "6 Assets")
                Spacer(modifier = Modifier.height(10.dp))
                AllocationLegendItem(color = AccentPurple, title = "DeFi", count = "4 Assets")

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onViewMore() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "More",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AccentBlue
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Expand More",
                            tint = AccentBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AllocationLegendItem(
    color: Color,
    title: String,
    count: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(color, RoundedCornerShape(3.dp))
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = BitFundsDark
            )
        }
        Text(
            text = count,
            fontSize = 13.sp,
            color = BitFundsMuted
        )
    }
}

@Composable
fun TopMoversSection(
    topCoins: List<Coin>,
    onCoinClick: (Coin) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Top Mover",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = BitFundsDark
            )
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "View Top Movers",
                tint = BitFundsMuted,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(topCoins.take(6)) { coin ->
                TopMoverCard(coin = coin, onClick = { onCoinClick(coin) })
            }
        }
    }
}

@Composable
fun TopMoverCard(
    coin: Coin,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(125.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BitFundsBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            CoinIconBadge(symbol = coin.symbol, size = 36)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = coin.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = BitFundsDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatCoinPrice(coin.price),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = BitFundsDark
            )
            Spacer(modifier = Modifier.height(2.dp))
            val isPositive = coin.priceChange24h >= 0
            Text(
                text = "${if (isPositive) "+" else ""}${String.format(Locale.US, "%.1f", coin.priceChange24h)}%",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isPositive) CryptoGreen else CryptoRed
            )
        }
    }
}

fun formatCoinPrice(price: Double): String {
    return when {
        price >= 1000 -> "$%,.2f".format(Locale.US, price)
        price >= 1 -> "$%,.2f".format(Locale.US, price)
        price >= 0.01 -> "$%,.4f".format(Locale.US, price)
        else -> "$%,.6f".format(Locale.US, price)
    }
}
