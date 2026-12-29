package com.tirhal.ai.data.settings.domain

import java.math.BigDecimal

/** Typed values prevent unvalidated, unstructured settings from leaking into the UI layer. */
sealed interface SettingValue {
    val dataType: SettingDataType

    data class BooleanValue(val value: Boolean) : SettingValue {
        override val dataType = SettingDataType.BOOLEAN
    }

    data class IntegerValue(val value: Int) : SettingValue {
        override val dataType = SettingDataType.INTEGER
    }

    data class DecimalValue(val value: BigDecimal) : SettingValue {
        override val dataType = SettingDataType.DECIMAL
    }

    data class StringValue(val value: String) : SettingValue {
        override val dataType = SettingDataType.STRING
    }

    data class EnumValue(val value: String) : SettingValue {
        override val dataType = SettingDataType.ENUM
    }

    /** RGB (#RRGGBB) and ARGB (#AARRGGBB) are accepted by the validator. */
    data class ColorValue(val value: String) : SettingValue {
        override val dataType = SettingDataType.COLOR
    }
}
