package com.tirhal.ai.data.settings.data

import com.tirhal.ai.data.settings.domain.SettingDefinition
import com.tirhal.ai.data.settings.domain.SettingScope
import com.tirhal.ai.data.settings.domain.SettingValue
import kotlinx.coroutines.flow.Flow

/** Storage boundary; USER and DEVICE namespaces must remain isolated. */
interface LocalSettingsStore {
    fun observeOverride(definition: SettingDefinition, scope: SettingScope, ownerId: String): Flow<SettingValue?>
    suspend fun putOverride(definition: SettingDefinition, scope: SettingScope, ownerId: String, value: SettingValue)
    suspend fun removeOverride(definition: SettingDefinition, scope: SettingScope, ownerId: String)
}
