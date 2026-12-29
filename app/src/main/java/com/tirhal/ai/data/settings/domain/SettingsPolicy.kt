package com.tirhal.ai.data.settings.domain

/**
 * Effective administrative policy received for the setting's organization/branch context.
 * A null defaultValue means use the code-owned definition default.
 */
data class SettingsPolicy(
    val defaultValue: SettingValue? = null,
    val enforcedValue: SettingValue? = null,
    val allowedToCustomize: Boolean = true,
    val policyVersion: Long = 0,
    val revision: Long = 0,
    val updatedAtEpochMillis: Long? = null,
    val updatedBy: String? = null,
    val schemaVersion: Int = 1
) {
    init {
        require(policyVersion >= 0)
        require(revision >= 0)
        require(schemaVersion > 0)
    }
}

enum class SettingsValueSource {
    DEFINITION_DEFAULT,
    POLICY_DEFAULT,
    USER_OVERRIDE,
    DEVICE_OVERRIDE,
    ENFORCED_POLICY
}

data class SettingsResolution(
    val value: SettingValue,
    val source: SettingsValueSource,
    val customizationAllowed: Boolean,
    val policyRevision: Long
)
