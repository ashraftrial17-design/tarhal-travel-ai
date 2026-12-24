package com.tirhal.ai.data.settings.domain

import kotlinx.coroutines.flow.Flow

/** Application-facing API for locally persisted USER and DEVICE preferences. */
interface SettingsRepository {
    fun observeResolved(
        definition: SettingDefinition,
        policy: SettingsPolicy = SettingsPolicy(),
        userId: String,
        deviceId: String
    ): Flow<SettingsResolution>

    suspend fun setUserOverride(definition: SettingDefinition, policy: SettingsPolicy = SettingsPolicy(), userId: String, value: SettingValue)
    suspend fun setDeviceOverride(definition: SettingDefinition, policy: SettingsPolicy = SettingsPolicy(), deviceId: String, value: SettingValue)
    suspend fun clearUserOverride(definition: SettingDefinition, userId: String)
    suspend fun clearDeviceOverride(definition: SettingDefinition, deviceId: String)
}
