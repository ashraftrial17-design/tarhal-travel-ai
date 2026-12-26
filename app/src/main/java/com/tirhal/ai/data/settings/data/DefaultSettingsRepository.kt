package com.tirhal.ai.data.settings.data

import com.tirhal.ai.data.settings.domain.SettingDefinition
import com.tirhal.ai.data.settings.domain.SettingScope
import com.tirhal.ai.data.settings.domain.SettingValue
import com.tirhal.ai.data.settings.domain.SettingsPolicy
import com.tirhal.ai.data.settings.domain.SettingsRepository
import com.tirhal.ai.data.settings.domain.SettingsResolution
import com.tirhal.ai.data.settings.domain.SettingsResolver
import com.tirhal.ai.data.settings.domain.SettingsValidation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

/** Resolves local overrides against supplied policy; it does not fetch policy or grant access. */
class DefaultSettingsRepository(private val localStore: LocalSettingsStore) : SettingsRepository {
    override fun observeResolved(
        definition: SettingDefinition,
        policy: SettingsPolicy,
        userId: String,
        deviceId: String
    ): Flow<SettingsResolution> {
        validateContext(definition, userId, deviceId)
        val userFlow = if (definition.scope == SettingScope.USER) {
            localStore.observeOverride(definition, SettingScope.USER, userId)
        } else flowOf(null)
        val deviceFlow = if (definition.scope == SettingScope.DEVICE) {
            localStore.observeOverride(definition, SettingScope.DEVICE, deviceId)
        } else flowOf(null)

        return combine(userFlow, deviceFlow) { userOverride, deviceOverride ->
            SettingsResolver.resolve(definition, policy, userOverride, deviceOverride)
        }
    }

    override suspend fun setUserOverride(
        definition: SettingDefinition,
        policy: SettingsPolicy,
        userId: String,
        value: SettingValue
    ) {
        require(definition.scope == SettingScope.USER) { "Setting is not USER-scoped" }
        validateCanCustomize(definition, policy, value)
        validateOwnerId(userId)
        localStore.putOverride(definition, SettingScope.USER, userId, value)
    }

    override suspend fun setDeviceOverride(
        definition: SettingDefinition,
        policy: SettingsPolicy,
        deviceId: String,
        value: SettingValue
    ) {
        require(definition.scope == SettingScope.DEVICE) { "Setting is not DEVICE-scoped" }
        validateCanCustomize(definition, policy, value)
        validateOwnerId(deviceId)
        localStore.putOverride(definition, SettingScope.DEVICE, deviceId, value)
    }

    override suspend fun clearUserOverride(definition: SettingDefinition, userId: String) {
        require(definition.scope == SettingScope.USER)
        validateOwnerId(userId)
        localStore.removeOverride(definition, SettingScope.USER, userId)
    }

    override suspend fun clearDeviceOverride(definition: SettingDefinition, deviceId: String) {
        require(definition.scope == SettingScope.DEVICE)
        validateOwnerId(deviceId)
        localStore.removeOverride(definition, SettingScope.DEVICE, deviceId)
    }

    private fun validateCanCustomize(definition: SettingDefinition, policy: SettingsPolicy, value: SettingValue) {
        require(policy.schemaVersion == definition.schemaVersion) { "Policy schema version mismatch" }
        require(policy.allowedToCustomize && policy.enforcedValue == null) {
            "This setting is controlled by organization or branch policy"
        }
        val validation = SettingsValidation.validate(definition, value)
        require(validation.isValid) { validation.errors.joinToString() }
    }

    private fun validateContext(definition: SettingDefinition, userId: String, deviceId: String) {
        require(definition.scope == SettingScope.USER || definition.scope == SettingScope.DEVICE) {
            "Only USER and DEVICE settings are supported by local preferences"
        }
        if (definition.scope == SettingScope.USER) validateOwnerId(userId)
        if (definition.scope == SettingScope.DEVICE) validateOwnerId(deviceId)
    }

    private fun validateOwnerId(ownerId: String) {
        require(OWNER_ID_PATTERN.matches(ownerId)) { "Invalid settings owner identifier" }
    }

    private companion object {
        val OWNER_ID_PATTERN = Regex("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
    }
}
