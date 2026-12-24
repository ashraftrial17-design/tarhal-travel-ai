package com.tirhal.ai.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.tirhal.ai.R

// IBM Plex Sans Arabic assets are bundled from the official IBM/plex repository.
private val TarhalSans = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold)
)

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

// Define every Material 3 typography role with consistent Arabic-capable font metrics.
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
