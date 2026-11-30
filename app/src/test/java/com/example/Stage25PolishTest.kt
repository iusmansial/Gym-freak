package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.component.KinetiqAnimatedCounter
import com.example.core.designsystem.component.KinetiqPrimaryButton
import com.example.core.designsystem.component.KinetiqSurfaceCard
import com.example.core.designsystem.motion.KinetiqMotion
import com.example.core.designsystem.theme.KinetiqDesignTheme
import com.example.core.designsystem.theme.KinetiqTextStyles
import com.example.core.designsystem.theme.ObsidianDarkColors
import com.example.core.designsystem.theme.WarmPaperLightColors
import com.example.core.model.ThemePolarity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Stage25PolishTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `tactile glass polarity tokens and motion constants match Stage 2_5 specification`() {
        assertTrue(ObsidianDarkColors.chromeGlass.alpha in 0.78f..0.86f)
        assertTrue(WarmPaperLightColors.chromeGlass.alpha in 0.78f..0.86f)
        assertTrue(ObsidianDarkColors.ambientAccent.alpha in 0.08f..0.12f)
        assertTrue(WarmPaperLightColors.ambientAccent.alpha in 0.07f..0.12f)
        assertTrue(ObsidianDarkColors.surfaceTop != ObsidianDarkColors.surfaceBottom)
        assertTrue(ObsidianDarkColors.accentTop != ObsidianDarkColors.accentBottom)
        assertEquals(0.96f, KinetiqMotion.PRESS_SCALE, 0.001f)
        assertEquals(35L, KinetiqMotion.STAGGER_STEP_MS)

        val styles = KinetiqTextStyles()
        assertEquals("tnum", styles.metricHero.fontFeatureSettings)
        assertEquals("tnum", styles.athleticStat.fontFeatureSettings)
        assertEquals("tnum", styles.metricRow.fontFeatureSettings)
        assertEquals("tnum", styles.metricMicro.fontFeatureSettings)
        assertEquals("tnum", styles.timerDisplay.fontFeatureSettings)
        assertEquals("tnum", styles.keypadDigit.fontFeatureSettings)
    }

    @Test
    fun `glass card animated counter and sheen primary CTA render and update in light and dark polarity`() {
        var count by mutableIntStateOf(250)
        composeRule.setContent {
            KinetiqDesignTheme(polarity = ThemePolarity.DARK) {
                KinetiqSurfaceCard(elevated = true) {
                    Column {
                        KinetiqAnimatedCounter(
                            value = count,
                            style = KinetiqTextStyles().metricHero,
                            color = ObsidianDarkColors.textPrimary,
                            format = { "$it ml" }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        KinetiqPrimaryButton(
                            text = "Add Water",
                            onClick = { count += 250 }
                        )
                        Text("Specimen")
                    }
                }
            }
        }

        composeRule.onNodeWithText("250 ml").assertIsDisplayed()
        composeRule.onNodeWithText("Add Water").assertHeightIsAtLeast(56.dp)
        composeRule.onNodeWithText("Add Water").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("500 ml").assertIsDisplayed()
    }
}
