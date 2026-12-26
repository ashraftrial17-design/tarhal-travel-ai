package com.tirhal.ai.data.settings.data

import com.tirhal.ai.data.settings.domain.SettingDataType
import com.tirhal.ai.data.settings.domain.SettingValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class SettingValueCodecTest {
    @Test
    fun roundTripsEverySupportedValueType() {
        val values = listOf(
            SettingValue.BooleanValue(true),
            SettingValue.IntegerValue(42),
            SettingValue.DecimalValue(BigDecimal("1.250")),
            SettingValue.StringValue("text|with|separators"),
            SettingValue.EnumValue("dark"),
            SettingValue.ColorValue("#6A3FA0")
        )
        values.forEach { value ->
            assertEquals(value, SettingValueCodec.decode(SettingValueCodec.encode(value), value.dataType))
        }
    }

    @Test
    fun rejectsUnknownVersionsMalformedPayloadsAndTypeMismatches() {
        assertNull(SettingValueCodec.decode("v2|bool|true", SettingDataType.BOOLEAN))
        assertNull(SettingValueCodec.decode("v1|bool", SettingDataType.BOOLEAN))
        assertNull(SettingValueCodec.decode("v1|int|not-a-number", SettingDataType.INTEGER))
        assertNull(SettingValueCodec.decode("v1|bool|true", SettingDataType.STRING))
    }
}
