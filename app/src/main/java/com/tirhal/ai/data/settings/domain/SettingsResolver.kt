package com.tirhal.ai.data.settings.domain

/**
 * Resolves one effective value.
 *
 * Order:
 * 1. A valid enforced administrative value always wins.
 * 2. A valid device override wins only for DEVICE-scoped definitions.
 * 3. A valid user override wins only when policy permits customization and
 *    the setting is not DEVICE-scoped.
 * 4. The policy default, or the definition default, is used otherwise.
 *
 * This resolver is a presentation/configuration rule only. It never grants
 * business permissions and must not be used as an authorization boundary.
 */
object SettingsResolver {

    fun resolve(
        definition: SettingDefinition,
        policy: SettingsPolicy = SettingsPolicy(),
        userOverride: SettingValue? = null,
        deviceOverride: SettingValue? = null
    ): SettingsResolution {
        require(policy.schemaVersion == definition.schemaVersion) {
            "Policy schema version does not match setting definition"
        }

        val policyDefault = policy.defaultValue ?: definition.defaultValue
        requireValid(definition, policyDefault, "Policy default")

        val enforced = policy.enforcedValue
        if (enforced != null) {
            requireValid(definition, enforced, "Enforced value")
            return SettingsResolution(
                value = enforced,
                source = SettingsValueSource.ENFORCED_POLICY,
                customizationAllowed = false,
                policyRevision = policy.revision
            )
        }

        if (policy.allowedToCustomize && definition.scope == SettingScope.DEVICE) {
            if (deviceOverride != null && SettingsValidation.validate(definition, deviceOverride).isValid) {
                return SettingsResolution(
                    value = deviceOverride,
                    source = SettingsValueSource.DEVICE_OVERRIDE,
                    customizationAllowed = true,
                    policyRevision = policy.revision
                )
            }
        }

        if (policy.allowedToCustomize && definition.scope != SettingScope.DEVICE) {
            if (userOverride != null && SettingsValidation.validate(definition, userOverride).isValid) {
                return SettingsResolution(
                    value = userOverride,
                    source = SettingsValueSource.USER_OVERRIDE,
                    customizationAllowed = true,
                    policyRevision = policy.revision
                )
            }
        }

        return SettingsResolution(
            value = policyDefault,
            source = if (policy.defaultValue == null) {
                SettingsValueSource.DEFINITION_DEFAULT
            } else {
                SettingsValueSource.POLICY_DEFAULT
            },
            customizationAllowed = policy.allowedToCustomize,
            policyRevision = policy.revision
        )
    }

    private fun requireValid(
        definition: SettingDefinition,
        value: SettingValue,
        label: String
    ) {
        val result = SettingsValidation.validate(definition, value)
        require(result.isValid) { "$label is invalid: ${result.errors.joinToString()}" }
    }
}
