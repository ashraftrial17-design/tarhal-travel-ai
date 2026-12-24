package com.tirhal.ai.data.settings.data

import com.tirhal.ai.data.settings.domain.SettingDataType
import com.tirhal.ai.data.settings.domain.SettingDefinition
import com.tirhal.ai.data.settings.domain.SettingScope
import com.tirhal.ai.data.settings.domain.SettingValue
import com.tirhal.ai.data.settings.domain.SettingsPolicy
import com.tirhal.ai.data.settings.domain.SettingsValueSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SettingsRepositoryTest {
    private val definition = SettingDefinition(
        key = "appearance.theme_mode",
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
    fun userOverrideIsPersistedAndResolved() = runBlocking {
        val store = FakeLocalSettingsStore()
        val repository = DefaultSettingsRepository(store)
        repository.setUserOverride(definition, userId = "staff-1", value = SettingValue.EnumValue("dark"))

        val result = repository.observeResolved(definition, userId = "staff-1", deviceId = "device-1").first()
        assertEquals(SettingValue.EnumValue("dark"), result.value)
        assertEquals(SettingsValueSource.USER_OVERRIDE, result.source)
    }

    @Test
    fun clearingOverrideRestoresDefinitionDefault() = runBlocking {
        val repository = DefaultSettingsRepository(FakeLocalSettingsStore())
        repository.setUserOverride(definition, userId = "staff-1", value = SettingValue.EnumValue("dark"))
        repository.clearUserOverride(definition, userId = "staff-1")

        val result = repository.observeResolved(definition, userId = "staff-1", deviceId = "device-1").first()
        assertEquals(definition.defaultValue, result.value)
        assertEquals(SettingsValueSource.DEFINITION_DEFAULT, result.source)
    }

    @Test
    fun employeeNamespacesAreIsolated() = runBlocking {
        val repository = DefaultSettingsRepository(FakeLocalSettingsStore())
        repository.setUserOverride(definition, userId = "staff-1", value = SettingValue.EnumValue("dark"))

        val otherEmployee = repository.observeResolved(
            definition, userId = "staff-2", deviceId = "device-1"
        ).first()
        assertEquals(definition.defaultValue, otherEmployee.value)
        assertEquals(SettingsValueSource.DEFINITION_DEFAULT, otherEmployee.source)
    }

    @Test
    fun administrativePolicyBlocksLocalWrites() = runBlocking {
        val repository = DefaultSettingsRepository(FakeLocalSettingsStore())
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                repository.setUserOverride(
                    definition,
                    policy = SettingsPolicy(allowedToCustomize = false),
                    userId = "staff-1",
                    value = SettingValue.EnumValue("dark")
                )
            }
        }
    }

    @Test
    fun invalidValuesAreRejectedBeforeStorage() = runBlocking {
        val repository = DefaultSettingsRepository(FakeLocalSettingsStore())
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                repository.setUserOverride(
                    definition, userId = "staff-1", value = SettingValue.EnumValue("sepia")
                )
            }
        }
    }

    @Test
    fun deviceDefinitionCannotBeWrittenToUserNamespace() = runBlocking {
        val repository = DefaultSettingsRepository(FakeLocalSettingsStore())
        val deviceDefinition = definition.copy(scope = SettingScope.DEVICE)
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                repository.setUserOverride(
                    deviceDefinition,
                    userId = "staff-1",
                    value = SettingValue.EnumValue("dark")
                )
            }
        }
    }

    private class FakeLocalSettingsStore : LocalSettingsStore {
        private val values = mutableMapOf<String, MutableStateFlow<SettingValue?>>()

        override fun observeOverride(
            definition: SettingDefinition,
            scope: SettingScope,
            ownerId: String
        ): Flow<SettingValue?> = state(definition, scope, ownerId)

        override suspend fun putOverride(
            definition: SettingDefinition,
            scope: SettingScope,
            ownerId: String,
            value: SettingValue
        ) {
            state(definition, scope, ownerId).value = value
        }

        override suspend fun removeOverride(
            definition: SettingDefinition,
            scope: SettingScope,
            ownerId: String
        ) {
            state(definition, scope, ownerId).value = null
        }

        private fun state(
            definition: SettingDefinition,
            scope: SettingScope,
            ownerId: String
        ) = values.getOrPut("${scope.name}:$ownerId:${definition.key}") {
            MutableStateFlow(null)
        }
    }
}
