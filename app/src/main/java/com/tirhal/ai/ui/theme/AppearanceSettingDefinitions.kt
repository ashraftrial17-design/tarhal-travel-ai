package com.tirhal.ai.ui.theme

import com.tirhal.ai.data.settings.domain.SettingDataType
import com.tirhal.ai.data.settings.domain.SettingDefinition
import com.tirhal.ai.data.settings.domain.SettingScope
import com.tirhal.ai.data.settings.domain.SettingValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import java.math.BigDecimal

internal val AppearanceThemeModeDefinition = SettingDefinition(
    key = "appearance.theme_mode",
    scope = SettingScope.DEVICE,
    dataType = SettingDataType.ENUM,
    defaultValue = SettingValue.EnumValue("system"),
    allowedValues = setOf(
        SettingValue.EnumValue("light"),
        SettingValue.EnumValue("dark"),
        SettingValue.EnumValue("system")
    )
)

internal val AppearancePrimaryColorDefinition = SettingDefinition(
    key = "appearance.primary_color",
    scope = SettingScope.DEVICE,
    dataType = SettingDataType.COLOR,
    defaultValue = SettingValue.ColorValue("#6A3FA0")
)

internal val AppearanceFontScaleDefinition = SettingDefinition(
    key = "typography.font_scale",
    scope = SettingScope.DEVICE,
    dataType = SettingDataType.DECIMAL,
    defaultValue = SettingValue.DecimalValue(BigDecimal("1.0")),
    minDecimal = BigDecimal("0.85"),
    maxDecimal = BigDecimal("1.30")
)


internal val AppearanceButtonScaleDefinition = SettingDefinition(
    key = "interaction.button_scale",
    scope = SettingScope.DEVICE,
    dataType = SettingDataType.DECIMAL,
    defaultValue = SettingValue.DecimalValue(BigDecimal("1.0")),
    minDecimal = BigDecimal("0.85"),
    maxDecimal = BigDecimal("1.25")
)

/** Selects black or white text according to the stronger WCAG contrast against a brand color. */
internal fun contrastingContentColor(background: Color): Color {
    val white = Color.White
    val black = Color.Black
    return if (contrastRatio(white, background) >= contrastRatio(black, background)) white else black
}

internal fun hasAccessibleBrandContrast(background: Color, minimumRatio: Float = 4.5f): Boolean =
    contrastRatio(contrastingContentColor(background), background) >= minimumRatio

/** Keeps the Material primary container visually related to the selected brand color. */
internal fun brandPrimaryContainer(brandPrimary: Color, darkTheme: Boolean): Color =
    if (darkTheme) lerp(brandPrimary, Color.Black, 0.55f)
    else lerp(brandPrimary, Color.White, 0.88f)

private fun contrastRatio(first: Color, second: Color): Float {
    val firstLuminance = first.luminance()
    val secondLuminance = second.luminance()
    val lighter = maxOf(firstLuminance, secondLuminance)
    val darker = minOf(firstLuminance, secondLuminance)
    return (lighter + 0.05f) / (darker + 0.05f)
}


internal fun shouldUseDarkStatusBarIcons(statusBarColor: Color): Boolean =
    statusBarColor.luminance() > 0.5f
