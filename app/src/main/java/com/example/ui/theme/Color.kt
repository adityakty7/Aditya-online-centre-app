package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Refined Dark surfaces and accents. Existing screens share these palette tokens.
val ObsidianBlack = Color(0xFF0C1527)
val MidnightNavy = Color(0xFF101C30)
val CharcoalSurface = Color(0xFF162339)
val CharcoalElevated = Color(0xFF203149)
val CharcoalCardBorder = Color(0xFF435870)

val ElectricBlue = Color(0xFF295575)
val ElectricBlueBright = Color(0xFF83BBDA)
val ElectricBlueGlow = Color(0xFFB0D3E7)
val VividViolet = Color(0xFF445F7E)
val VividPurple = Color(0xFF54718C)
val LuminousPurple = Color(0xFFACC2DB)
val LuminousCyan = Color(0xFF77C4CB)
val ElectricCyan = Color(0xFF9ADDE1)

val RoyalBlueAccent = ElectricBlueBright
val RoyalBlueBright = ElectricBlueBright
val RoyalBlueDeep = Color(0xFF233D56)
val NeonOrange = LuminousPurple
val NeonOrangeBright = Color(0xFFC2D2E1)
val NeonOrangeContainer = Color(0xFF304257)

val CrispWhite = Color(0xFFF3F6FA)
val BrushedSilver = Color(0xFFCBD5E1)
val MutedSlate = Color(0xFFABBBCC)

val StatusVerifiedGreen = Color(0xFF63CEA3)
val StatusPendingAmber = Color(0xFFE6B761)
val StatusProcessingBlue = Color(0xFF79C3E7)
val StatusErrorRed = Color(0xFFF58D99)

// Light Mode Fallback Tokens (Futuristic Ice-Blue & Royal Indigo)
val LightBackground = Color(0xFFF1F5F9)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE2E8F0)
val LightPrimaryBlue = Color(0xFF1D4ED8)
val LightSecondaryViolet = Color(0xFF6D28D9)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF475569)
val LightOutline = Color(0xFFCBD5E1)

// Directional shading on filled actions stays dark enough for white labels.
val BlueToPurpleGradientBrush = Brush.horizontalGradient(listOf(ElectricBlue, RoyalBlueDeep))
val PurpleToCyanGradientBrush = Brush.horizontalGradient(listOf(VividViolet, ElectricBlue))
val CyanToBlueGradientBrush = Brush.horizontalGradient(listOf(LuminousCyan, ElectricBlueBright))
val FuturisticCardBorderBrush = Brush.linearGradient(listOf(CharcoalCardBorder, CharcoalElevated))
val SubtleBlueBorderBrush = Brush.linearGradient(listOf(CharcoalElevated, CharcoalCardBorder))
