package com.tirhal.ai.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BrandColorContrastTest {
    @Test
    fun selectedContentColorMeetsWcagAaForBrandPalette() {
        val palette = listOf(
            Color(0xFF6A3FA0),
            Color(0xFF00897B),
            Color(0xFF1565C0),
            Color(0xFFAD1457),
            Color(0xFF455A64),
            Color(0xFF8D6E00),
            Color(0xFFFFB300),
            Color(0xFFFFFFFF),
            Color(0xFF000000)
        )

        palette.forEach { background ->
            assertTrue(
                "No accessible black/white foreground for $background",
                hasAccessibleBrandContrast(background)
            )
        }
    }

    @Test
    fun statusBarIconBrightnessFollowsActualBackgroundLuminance() {
        assertFalse(shouldUseDarkStatusBarIcons(Color(0xFF6A3FA0)))
        assertTrue(shouldUseDarkStatusBarIcons(Color(0xFFFFB300)))
        assertTrue(shouldUseDarkStatusBarIcons(Color(0xFFFFFFFF)))
    }

    @Test
    fun contentColorChoosesBlackForBrightBrandColors() {
        assertTrue(contrastingContentColor(Color(0xFFFFB300)) == Color.Black)
        assertTrue(contrastingContentColor(Color(0xFF6A3FA0)) == Color.White)
    }

    @Test
    fun primaryContainersTrackSelectedBrandAndKeepAccessibleContent() {
        val brandColors = listOf(
            Color(0xFF6A3FA0),
            Color(0xFF00897B),
            Color(0xFF1565C0),
            Color(0xFFAD1457),
            Color(0xFF455A64)
        )

        brandColors.forEach { brand ->
            val lightContainer = brandPrimaryContainer(brand, darkTheme = false)
            val darkContainer = brandPrimaryContainer(brand, darkTheme = true)

            assertTrue(hasAccessibleBrandContrast(lightContainer))
            assertTrue(hasAccessibleBrandContrast(darkContainer))
            assertTrue(lightContainer != darkContainer)
        }
    }
}
