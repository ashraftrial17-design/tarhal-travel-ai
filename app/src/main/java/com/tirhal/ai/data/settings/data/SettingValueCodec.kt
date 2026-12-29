package com.tirhal.ai.data.settings.data

import com.tirhal.ai.data.settings.domain.SettingDataType
import com.tirhal.ai.data.settings.domain.SettingValue
import java.math.BigDecimal

/** Versioned encoding; the stored type must match the code-owned definition. */
internal object SettingValueCodec {
    private const val VERSION = "v1"

    fun encode(value: SettingValue): String = when (value) {
        is SettingValue.BooleanValue -> "$VERSION|bool|${value.value}"
        is SettingValue.IntegerValue -> "$VERSION|int|${value.value}"
        is SettingValue.DecimalValue -> "$VERSION|decimal|${value.value.toPlainString()}"
        is SettingValue.StringValue -> "$VERSION|string|${value.value}"
        is SettingValue.EnumValue -> "$VERSION|enum|${value.value}"
        is SettingValue.ColorValue -> "$VERSION|color|${value.value}"
    }

    fun decode(encoded: String, expectedType: SettingDataType): SettingValue? {
        val firstSeparator = encoded.indexOf('|')
        if (firstSeparator < 0 || encoded.substring(0, firstSeparator) != VERSION) return null
        val secondSeparator = encoded.indexOf('|', firstSeparator + 1)
        if (secondSeparator < 0) return null
        val storedType = encoded.substring(firstSeparator + 1, secondSeparator)
        val payload = encoded.substring(secondSeparator + 1)
        return runCatching {
            when (storedType) {
                "bool" -> SettingValue.BooleanValue(payload.toBooleanStrict())
                "int" -> SettingValue.IntegerValue(payload.toInt())
                "decimal" -> SettingValue.DecimalValue(BigDecimal(payload))
                "string" -> SettingValue.StringValue(payload)
                "enum" -> SettingValue.EnumValue(payload)
                "color" -> SettingValue.ColorValue(payload)
                else -> null
            }
        }.getOrNull()?.takeIf { it.dataType == expectedType }
    }
}
