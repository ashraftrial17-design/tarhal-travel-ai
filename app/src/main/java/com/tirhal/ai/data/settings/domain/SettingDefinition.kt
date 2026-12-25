package com.tirhal.ai.data.settings.domain

import java.math.BigDecimal

/**
 * Static contract for one setting. Definitions are code-owned and versioned;
 * remote policy may change values but must not redefine the value's type.
 */
data class SettingDefinition(
    val key: String,
    val scope: SettingScope,
    val dataType: SettingDataType,
    val defaultValue: SettingValue,
    val schemaVersion: Int = 1,
    val minInteger: Int? = null,
    val maxInteger: Int? = null,
    val minDecimal: BigDecimal? = null,
    val maxDecimal: BigDecimal? = null,
    val maxLength: Int? = null,
    val allowedValues: Set<SettingValue> = emptySet()
) {
    init {
        require(KEY_PATTERN.matches(key)) { "Invalid setting key: $key" }
        require(schemaVersion > 0) { "schemaVersion must be positive" }
        require(defaultValue.dataType == dataType) { "Default value type does not match $dataType" }
        require(minInteger == null || maxInteger == null || minInteger <= maxInteger)
        require(minDecimal == null || maxDecimal == null || minDecimal <= maxDecimal)
        require(maxLength == null || maxLength >= 0)
        require(allowedValues.all { it.dataType == dataType }) {
            "Allowed values must match $dataType"
        }

        val defaultValidation = SettingsValidation.validate(this, defaultValue)
        require(defaultValidation.isValid) {
            "Definition default is invalid: ${defaultValidation.errors.joinToString()}"
        }
        allowedValues.forEach { allowedValue ->
            val validation = SettingsValidation.validate(this, allowedValue)
            require(validation.isValid) {
                "An allowed value violates definition constraints: ${validation.errors.joinToString()}"
            }
        }
    }

    companion object {
        private val KEY_PATTERN = Regex("[a-z][a-z0-9]*(\\.[a-z][a-z0-9_]*)+")
    }
}
