package com.tirhal.ai.data.settings.data

import com.tirhal.ai.data.settings.domain.SettingScope
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsStorageKeyTest {
    @Test
    fun dottedOwnerAndSettingComponentsCannotCollide() {
        val first = SettingsStorageKey.create(
            scope = SettingScope.USER,
            ownerId = "staff.alpha",
            settingKey = "appearance.theme_mode"
        )
        val second = SettingsStorageKey.create(
            scope = SettingScope.USER,
            ownerId = "staff",
            settingKey = "alpha.appearance.theme_mode"
        )

        assertNotEquals(first, second)
    }

    @Test
    fun userAndDeviceNamespacesAreDifferent() {
        val userKey = SettingsStorageKey.create(
            SettingScope.USER, "same-owner", "appearance.theme_mode"
        )
        val deviceKey = SettingsStorageKey.create(
            SettingScope.DEVICE, "same-owner", "appearance.theme_mode"
        )

        assertNotEquals(userKey, deviceKey)
    }

    @Test
    fun encodedKeyDoesNotExposeRawOwnerOrSettingText() {
        val key = SettingsStorageKey.create(
            SettingScope.USER, "staff.alpha", "appearance.theme_mode"
        )

        assertTrue(key.startsWith("setting.v2.user."))
        assertTrue(!key.contains("staff.alpha"))
        assertTrue(!key.contains("appearance.theme_mode"))
    }
}
