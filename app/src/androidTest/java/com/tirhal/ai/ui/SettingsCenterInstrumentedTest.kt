package com.tirhal.ai.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.tirhal.ai.ui.screens.SettingsCenterSection
import com.tirhal.ai.ui.theme.TirhalAITheme
import org.junit.Rule
import org.junit.Test

class SettingsCenterInstrumentedTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun settingsCenterRendersInsideAppTheme() {
        compose.setContent {
            TirhalAITheme {
                Column(Modifier.verticalScroll(rememberScrollState())) { SettingsCenterSection() }
            }
        }
        compose.onNodeWithText("مركز إعدادات المظهر وإمكانية الوصول").assertIsDisplayed()
    }
}
