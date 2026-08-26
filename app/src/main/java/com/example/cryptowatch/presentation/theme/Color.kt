package com.example.cryptowatch.presentation.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val BitFundsSkyBlue = Color(0xFFC7E6FD)
val BitFundsSoftSky = Color(0xFFE8F4FE)
val BitFundsCanvas = Color(0xFFF8FAFC)
val BitFundsCard = Color(0xFFFFFFFF)

val BitFundsDark = Color(0xFF0F172A)
val BitFundsDarkSurface = Color(0xFF1E293B)
val BitFundsMuted = Color(0xFF64748B)
val BitFundsBorder = Color(0xFFE2E8F0)

val CryptoGreen = Color(0xFF16A34A)
val CryptoGreenLight = Color(0xFFDCFCE7)
val CryptoRed = Color(0xFFDC2626)
val CryptoRedLight = Color(0xFFFEE2E2)

val AccentBlue = Color(0xFF2563EB)
val AccentOrange = Color(0xFFF59E0B)
val AccentPurple = Color(0xFF8B5CF6)
val AccentTeal = Color(0xFF10B981)
val AccentPink = Color(0xFFEC4899)

val HeaderGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFBFE3FC),
        Color(0xFFE2F1FD),
        Color(0xFFF8FAFC)
    )
)

val ChartLineGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF3B82F6).copy(alpha = 0.35f),
        Color(0xFF3B82F6).copy(alpha = 0.05f),
        Color.Transparent
    )
)
