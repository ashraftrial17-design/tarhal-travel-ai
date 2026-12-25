package com.tirhal.ai.ui.theme

import com.tirhal.ai.data.settings.domain.SettingDataType
import com.tirhal.ai.data.settings.domain.SettingDefinition
import com.tirhal.ai.data.settings.domain.SettingScope
import com.tirhal.ai.data.settings.domain.SettingValue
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
