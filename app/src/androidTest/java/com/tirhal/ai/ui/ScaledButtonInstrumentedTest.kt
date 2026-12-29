package com.tirhal.ai.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.tirhal.ai.ui.components.LocalButtonScale
import com.tirhal.ai.ui.components.ScaledButton
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ScaledButtonInstrumentedTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun buttonScaleChangesRenderedHeight() {
        compose.setContent {
            listOf(1f to "normal", 1.25f to "large").forEach { (scale, tag) ->
                CompositionLocalProvider(LocalButtonScale provides scale) {
                    ScaledButton(onClick = {}, modifier = Modifier.testTag(tag)) { Text("زر") }
                }
            }
        }
        val normal = compose.onNodeWithTag("normal").fetchSemanticsNode().size.height
        val large = compose.onNodeWithTag("large").fetchSemanticsNode().size.height
        assertTrue("normal=$normal large=$large", large >= normal * 1.2f)
    }
}
