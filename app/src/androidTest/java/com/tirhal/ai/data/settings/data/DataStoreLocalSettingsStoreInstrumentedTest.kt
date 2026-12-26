package com.tirhal.ai.data.settings.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tirhal.ai.data.settings.domain.SettingDataType
import com.tirhal.ai.data.settings.domain.SettingDefinition
import com.tirhal.ai.data.settings.domain.SettingScope
import com.tirhal.ai.data.settings.domain.SettingValue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DataStoreLocalSettingsStoreInstrumentedTest {

    @Test
    fun persistsReadsSeparatesOwnersAndScopesAndClearsOverrides() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = DataStoreLocalSettingsStore(context)

        val userDefinition = SettingDefinition(
            key = "test.instrumented.user_value",
            scope = SettingScope.USER,
            dataType = SettingDataType.STRING,
            defaultValue = SettingValue.StringValue("default")
        )
        val deviceDefinition = SettingDefinition(
            key = "test.instrumented.user_value",
            scope = SettingScope.DEVICE,
            dataType = SettingDataType.STRING,
            defaultValue = SettingValue.StringValue("device-default")
        )

        val userId = "instrumented-staff"
        val otherUserId = "instrumented-other-staff"
        // Intentionally reuse the same owner string to prove scope is part of the storage namespace.
        val deviceId = userId

        store.removeOverride(userDefinition, SettingScope.USER, userId)
        store.removeOverride(userDefinition, SettingScope.USER, otherUserId)
        store.removeOverride(deviceDefinition, SettingScope.DEVICE, deviceId)

        assertNull(store.observeOverride(userDefinition, SettingScope.USER, userId).first())

        val userValue = SettingValue.StringValue("persisted-user-preference")
        store.putOverride(userDefinition, SettingScope.USER, userId, userValue)

        assertEquals(userValue, store.observeOverride(userDefinition, SettingScope.USER, userId).first())
        assertNull(store.observeOverride(userDefinition, SettingScope.USER, otherUserId).first())

        val deviceValue = SettingValue.StringValue("device-only-preference")
        store.putOverride(deviceDefinition, SettingScope.DEVICE, deviceId, deviceValue)
        assertEquals(deviceValue, store.observeOverride(deviceDefinition, SettingScope.DEVICE, deviceId).first())
        assertEquals(userValue, store.observeOverride(userDefinition, SettingScope.USER, userId).first())

        store.removeOverride(userDefinition, SettingScope.USER, userId)
        store.removeOverride(deviceDefinition, SettingScope.DEVICE, deviceId)

        assertNull(store.observeOverride(userDefinition, SettingScope.USER, userId).first())
        assertNull(store.observeOverride(deviceDefinition, SettingScope.DEVICE, deviceId).first())
    }
}
