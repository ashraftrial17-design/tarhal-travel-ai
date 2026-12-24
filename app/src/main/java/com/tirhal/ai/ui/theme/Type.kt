package com.tirhal.ai.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Keep one predictable family with the platform's native Arabic fallback.
// IBM Plex Sans Arabic remains a separate asset-integration task until its
// licensed font files can be bundled and checked on real Android devices.
private val TarhalSans = FontFamily.SansSerif

private fun tarhalTextStyle(
    weight: FontWeight,
    size: Int,
    lineHeight: Int
) = TextStyle(
    fontFamily = TarhalSans,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp
)

// Define every Material 3 typography role so individual components do not
// silently fall back to a different family or inconsistent line metrics.
val Typography = Typography(
    displayLarge = tarhalTextStyle(FontWeight.Normal, 57, 64),
    displayMedium = tarhalTextStyle(FontWeight.Normal, 45, 52),
    displaySmall = tarhalTextStyle(FontWeight.Normal, 36, 44),
    headlineLarge = tarhalTextStyle(FontWeight.Bold, 28, 36),
    headlineMedium = tarhalTextStyle(FontWeight.Bold, 22, 30),
    headlineSmall = tarhalTextStyle(FontWeight.SemiBold, 20, 28),
    titleLarge = tarhalTextStyle(FontWeight.SemiBold, 18, 26),
    titleMedium = tarhalTextStyle(FontWeight.Medium, 16, 24),
    titleSmall = tarhalTextStyle(FontWeight.Medium, 14, 22),
    bodyLarge = tarhalTextStyle(FontWeight.Normal, 16, 26),
    bodyMedium = tarhalTextStyle(FontWeight.Normal, 14, 22),
    bodySmall = tarhalTextStyle(FontWeight.Normal, 12, 18),
    labelLarge = tarhalTextStyle(FontWeight.Medium, 14, 20),
    labelMedium = tarhalTextStyle(FontWeight.Medium, 12, 18),
    labelSmall = tarhalTextStyle(FontWeight.Medium, 11, 16)
)
