package com.tirhal.ai.data.settings.domain

/** Validation result is explicit so callers can show a useful message instead of silently coercing values. */
data class SettingsValidationResult(
    val isValid: Boolean,
    val errors: List<String> = emptyList()
)

object SettingsValidation {
    private val colorPattern = Regex("#(?:[0-9a-fA-F]{6}|[0-9a-fA-F]{8})")

    fun validate(
        definition: SettingDefinition,
        value: SettingValue
    ): SettingsValidationResult {
        val errors = mutableListOf<String>()

        if (value.dataType != definition.dataType) {
            return SettingsValidationResult(
                isValid = false,
                errors = listOf("Expected ${definition.dataType}, received ${value.dataType}")
            )
        }

        when (value) {
            is SettingValue.IntegerValue -> {
                if (definition.minInteger != null && value.value < definition.minInteger) {
                    errors += "Value is below the minimum"
                }
                if (definition.maxInteger != null && value.value > definition.maxInteger) {
                    errors += "Value is above the maximum"
                }
            }
            is SettingValue.DecimalValue -> {
                if (definition.minDecimal != null && value.value < definition.minDecimal) {
                    errors += "Value is below the minimum"
                }
                if (definition.maxDecimal != null && value.value > definition.maxDecimal) {
                    errors += "Value is above the maximum"
                }
            }
            is SettingValue.StringValue -> {
                if (definition.maxLength != null && value.value.length > definition.maxLength) {
                    errors += "Text exceeds the maximum length"
                }
            }
            is SettingValue.EnumValue -> {
                if (definition.allowedValues.isNotEmpty() && value !in definition.allowedValues) {
                    errors += "Value is not an allowed option"
                }
            }
            is SettingValue.ColorValue -> {
                if (!colorPattern.matches(value.value)) {
                    errors += "Color must use #RRGGBB or #AARRGGBB"
                }
            }
            is SettingValue.BooleanValue -> Unit
        }

        if (definition.allowedValues.isNotEmpty() && value !in definition.allowedValues) {
            errors += "Value is not in the allowed values set"
        }

        return SettingsValidationResult(errors.isEmpty(), errors)
    }
}
