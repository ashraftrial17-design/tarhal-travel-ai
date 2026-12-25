package com.tirhal.ai

import com.tirhal.ai.data.settings.domain.SettingDataType
import com.tirhal.ai.data.settings.domain.SettingDefinition
import com.tirhal.ai.data.settings.domain.SettingScope
import com.tirhal.ai.data.settings.domain.SettingValue
import com.tirhal.ai.data.settings.domain.SettingsKeys
import com.tirhal.ai.data.settings.domain.SettingsPolicy
import com.tirhal.ai.data.settings.domain.SettingsResolver
import com.tirhal.ai.data.settings.domain.SettingsValueSource
import com.tirhal.ai.data.settings.domain.SettingsValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class SettingsDomainTest {

    private val themeDefinition = SettingDefinition(
        key = SettingsKeys.THEME_MODE,
        scope = SettingScope.USER,
        dataType = SettingDataType.ENUM,
        defaultValue = SettingValue.EnumValue("system"),
        allowedValues = setOf(
            SettingValue.EnumValue("light"),
            SettingValue.EnumValue("dark"),
            SettingValue.EnumValue("system")
        )
    )

    @Test
    fun enforcedPolicyOverridesUserPreference() {
        val result = SettingsResolver.resolve(
            definition = themeDefinition,
            policy = SettingsPolicy(enforcedValue = SettingValue.EnumValue("dark")),
            userOverride = SettingValue.EnumValue("light")
        )

        assertEquals(SettingValue.EnumValue("dark"), result.value)
        assertEquals(SettingsValueSource.ENFORCED_POLICY, result.source)
        assertFalse(result.customizationAllowed)
    }

    @Test
    fun allowedUserOverrideIsApplied() {
        val result = SettingsResolver.resolve(
            definition = themeDefinition,
            userOverride = SettingValue.EnumValue("light")
        )

        assertEquals(SettingValue.EnumValue("light"), result.value)
        assertEquals(SettingsValueSource.USER_OVERRIDE, result.source)
    }

    @Test
    fun blockedCustomizationFallsBackToPolicyDefault() {
        val result = SettingsResolver.resolve(
            definition = themeDefinition,
            policy = SettingsPolicy(
                defaultValue = SettingValue.EnumValue("dark"),
                allowedToCustomize = false
            ),
            userOverride = SettingValue.EnumValue("light")
        )

        assertEquals(SettingValue.EnumValue("dark"), result.value)
        assertEquals(SettingsValueSource.POLICY_DEFAULT, result.source)
    }

    @Test
    fun deviceOverrideIsOnlyUsedForDeviceScopedSettings() {
        val deviceDefinition = themeDefinition.copy(scope = SettingScope.DEVICE)
        val result = SettingsResolver.resolve(
            definition = deviceDefinition,
            deviceOverride = SettingValue.EnumValue("dark"),
            userOverride = SettingValue.EnumValue("light")
        )

        assertEquals(SettingValue.EnumValue("dark"), result.value)
        assertEquals(SettingsValueSource.DEVICE_OVERRIDE, result.source)
    }

    @Test
    fun userOverrideIsIgnoredForAdministrativeAndGlobalScopes() {
        val nonUserScopes = listOf(
            SettingScope.GLOBAL,
            SettingScope.ORGANIZATION,
            SettingScope.BRANCH
        )

        nonUserScopes.forEach { scope ->
            val result = SettingsResolver.resolve(
                definition = themeDefinition.copy(scope = scope),
                userOverride = SettingValue.EnumValue("dark")
            )
            assertEquals(themeDefinition.defaultValue, result.value)
            assertEquals(SettingsValueSource.DEFINITION_DEFAULT, result.source)
        }
    }

    @Test
    fun invalidUserOverrideIsIgnored() {
        val result = SettingsResolver.resolve(
            definition = themeDefinition,
            userOverride = SettingValue.EnumValue("sepia")
        )

        assertEquals(themeDefinition.defaultValue, result.value)
        assertEquals(SettingsValueSource.DEFINITION_DEFAULT, result.source)
    }

    @Test
    fun numericAndColorConstraintsAreValidated() {
        val fontScale = SettingDefinition(
            key = SettingsKeys.FONT_SCALE,
            scope = SettingScope.USER,
            dataType = SettingDataType.DECIMAL,
            defaultValue = SettingValue.DecimalValue(BigDecimal("1.0")),
            minDecimal = BigDecimal("0.8"),
            maxDecimal = BigDecimal("1.6")
        )
        assertTrue(SettingsValidation.validate(
            fontScale,
            SettingValue.DecimalValue(BigDecimal("1.2"))
        ).isValid)
        assertFalse(SettingsValidation.validate(
            fontScale,
            SettingValue.DecimalValue(BigDecimal("1.8"))
        ).isValid)

        val color = SettingDefinition(
            key = SettingsKeys.PRIMARY_COLOR,
            scope = SettingScope.USER,
            dataType = SettingDataType.COLOR,
            defaultValue = SettingValue.ColorValue("#6A3FA0")
        )
        assertTrue(SettingsValidation.validate(color, SettingValue.ColorValue("#00897B")).isValid)
        assertFalse(SettingsValidation.validate(color, SettingValue.ColorValue("purple")).isValid)
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidDefinitionDefaultIsRejectedAtConstruction() {
        SettingDefinition(
            key = "typography.font_scale",
            scope = SettingScope.USER,
            dataType = SettingDataType.DECIMAL,
            defaultValue = SettingValue.DecimalValue(BigDecimal("2.0")),
            minDecimal = BigDecimal("0.8"),
            maxDecimal = BigDecimal("1.6")
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun mismatchedPolicySchemaIsRejected() {
        SettingsResolver.resolve(
            definition = themeDefinition,
            policy = SettingsPolicy(schemaVersion = 2)
        )
    }
}
