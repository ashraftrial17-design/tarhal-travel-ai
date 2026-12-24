package com.tirhal.ai.data.settings.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tirhal.ai.data.settings.domain.SettingDefinition
import com.tirhal.ai.data.settings.domain.SettingScope
import com.tirhal.ai.data.settings.domain.SettingValue
import com.tirhal.ai.data.settings.domain.SettingsValidation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

private val Context.tarhalSettingsDataStore by preferencesDataStore(name = "tarhal_settings")

/**
 * Offline-first storage. Keys are namespaced by scope and owner so employee and
 * installation preferences cannot overwrite one another.
 */
class DataStoreLocalSettingsStore(context: Context) : LocalSettingsStore {
    private val dataStore = context.applicationContext.tarhalSettingsDataStore

    override fun observeOverride(
        definition: SettingDefinition,
        scope: SettingScope,
        ownerId: String
    ): Flow<SettingValue?> {
        requireSupportedScope(scope)
        validateOwnerId(ownerId)
        val key = preferenceKey(definition, scope, ownerId)
        return dataStore.data.map { preferences ->
            preferences[key]?.let { SettingValueCodec.decode(it, definition.dataType) }
                ?.takeIf { SettingsValidation.validate(definition, it).isValid }
        }
    }

    override suspend fun putOverride(
        definition: SettingDefinition,
        scope: SettingScope,
        ownerId: String,
        value: SettingValue
    ) {
        requireSupportedScope(scope)
        validateOwnerId(ownerId)
        require(definition.scope == scope) { "Definition scope does not match storage scope" }
        val validation = SettingsValidation.validate(definition, value)
        require(validation.isValid) { validation.errors.joinToString() }
        val key = preferenceKey(definition, scope, ownerId)
        dataStore.edit { preferences -> preferences[key] = SettingValueCodec.encode(value) }
    }

    override suspend fun removeOverride(
        definition: SettingDefinition,
        scope: SettingScope,
        ownerId: String
    ) {
        requireSupportedScope(scope)
        validateOwnerId(ownerId)
        require(definition.scope == scope) { "Definition scope does not match storage scope" }
        val key = preferenceKey(definition, scope, ownerId)
        dataStore.edit { preferences -> preferences.remove(key) }
    }

    private fun preferenceKey(definition: SettingDefinition, scope: SettingScope, ownerId: String) =
        stringPreferencesKey("setting.v1.${scope.name.lowercase(Locale.ROOT)}.$ownerId.${definition.key}")

    private fun requireSupportedScope(scope: SettingScope) {
        require(scope == SettingScope.USER || scope == SettingScope.DEVICE) {
            "Only USER and DEVICE settings are stored locally"
        }
    }

    private fun validateOwnerId(ownerId: String) {
        require(OWNER_ID_PATTERN.matches(ownerId)) { "Invalid settings owner identifier" }
    }

    private companion object {
        val OWNER_ID_PATTERN = Regex("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
    }
}
