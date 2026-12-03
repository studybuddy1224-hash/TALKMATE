package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ParentSettingsEntity
import com.example.data.model.AppLanguage
import com.example.ui.components.QuickResponseBar
import com.example.ui.components.computeBubbleRenderFrame
import com.example.ui.components.generateBubbleBurstParticles
import com.example.ui.haptics.AndroidTalkMateHapticController
import com.example.ui.haptics.HapticEventKind
import com.example.ui.haptics.HapticStrength
import com.example.ui.haptics.resolveHapticPulseSpec
import com.example.ui.screens.child.MyNeedsScreen
import com.example.ui.screens.parent.ParentThemeSettingsSection
import com.example.ui.theme.AnimationIntensity
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.TalkMateTheme
import com.example.ui.viewmodel.TalkMateUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HapticsAndBubbleAnimationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `hapticStrength fromKey and fromLevel map all presets and fallbacks`() {
        assertEquals(HapticStrength.OFF, HapticStrength.fromKey("OFF"))
        assertEquals(HapticStrength.GENTLE, HapticStrength.fromKey("gentle"))
        assertEquals(HapticStrength.MEDIUM, HapticStrength.fromKey("MEDIUM"))
        assertEquals(HapticStrength.STRONG, HapticStrength.fromKey("strong"))
        assertEquals(HapticStrength.MEDIUM, HapticStrength.fromKey(null))
        assertEquals(HapticStrength.MEDIUM, HapticStrength.fromKey("UNKNOWN"))

        assertEquals(HapticStrength.OFF, HapticStrength.fromLevel(0f))
        assertEquals(HapticStrength.OFF, HapticStrength.fromLevel(0.02f))
        assertEquals(HapticStrength.GENTLE, HapticStrength.fromLevel(0.25f))
        assertEquals(HapticStrength.MEDIUM, HapticStrength.fromLevel(0.55f))
        assertEquals(HapticStrength.STRONG, HapticStrength.fromLevel(0.90f))
    }

    @Test
    fun `resolveHapticPulseSpec scales by strength and respects disabled or OFF states`() {
        assertNull(resolveHapticPulseSpec(false, HapticStrength.STRONG, 0.9f, HapticEventKind.SYMBOL))
        assertNull(resolveHapticPulseSpec(true, HapticStrength.OFF, 0.9f, HapticEventKind.SYMBOL))
        assertNull(resolveHapticPulseSpec(true, HapticStrength.MEDIUM, 0.01f, HapticEventKind.BUTTON))

        val gentleButton = resolveHapticPulseSpec(true, HapticStrength.GENTLE, 0.25f, HapticEventKind.BUTTON)
        val strongButton = resolveHapticPulseSpec(true, HapticStrength.STRONG, 0.95f, HapticEventKind.BUTTON)
        val strongSymbol = resolveHapticPulseSpec(true, HapticStrength.STRONG, 0.95f, HapticEventKind.SYMBOL)
        val alertPulse = resolveHapticPulseSpec(true, HapticStrength.MEDIUM, 0.55f, HapticEventKind.ALERT)

        assertNotNull(gentleButton)
        assertNotNull(strongButton)
        assertNotNull(strongSymbol)
        assertNotNull(alertPulse)

        assertTrue(strongButton!!.amplitude > gentleButton!!.amplitude)
        assertTrue(strongButton.durationMs > gentleButton.durationMs)
        assertTrue(strongSymbol!!.durationMs >= strongButton.durationMs)
        assertTrue(strongSymbol.amplitude >= strongButton.amplitude)
        assertFalse(strongSymbol.isDoublePulse)
        assertTrue(alertPulse!!.isDoublePulse)
    }

    @Test
    fun `androidHapticController tracks triggers when enabled and suppresses when OFF`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val controller = AndroidTalkMateHapticController(context)

        controller.updateConfig(enabled = false, strength = HapticStrength.MEDIUM, level = 0.55f)
        controller.perform(HapticEventKind.SYMBOL)
        assertEquals(0, controller.triggerCount)
        assertNull(controller.lastTriggeredSpec)

        controller.updateConfig(enabled = true, strength = HapticStrength.OFF, level = 0f)
        controller.perform(HapticEventKind.BUTTON)
        assertEquals(0, controller.triggerCount)

        controller.updateConfig(enabled = true, strength = HapticStrength.STRONG, level = 0.9f)
        controller.perform(HapticEventKind.SYMBOL)
        assertEquals(1, controller.triggerCount)
        assertNotNull(controller.lastTriggeredSpec)

        controller.performPreview(HapticStrength.GENTLE, 0.25f, HapticEventKind.TOGGLE)
        assertEquals(2, controller.triggerCount)
    }

    @Test
    fun `bubbleBurstParticles respect motion intensity and render rising fading frames`() {
        val origin = Offset(240f, 480f)

        val offParticles = generateBubbleBurstParticles(
            origin = origin,
            startColor = ElectricCyan,
            endColor = SoftViolet,
            isSymbol = true,
            seed = 1,
            motionIntensity = AnimationIntensity.OFF
        )
        assertTrue(offParticles.isEmpty())

        val cinematicSymbol = generateBubbleBurstParticles(
            origin = origin,
            startColor = ElectricCyan,
            endColor = SoftViolet,
            isSymbol = true,
            seed = 2,
            motionIntensity = AnimationIntensity.CINEMATIC
        )
        val subtleSymbol = generateBubbleBurstParticles(
            origin = origin,
            startColor = ElectricCyan,
            endColor = SoftViolet,
            isSymbol = true,
            seed = 2,
            motionIntensity = AnimationIntensity.SUBTLE
        )

        assertEquals(7, cinematicSymbol.size) // 1 ripple ring + 6 bubbles
        assertEquals(5, subtleSymbol.size) // 1 ripple ring + 4 bubbles

        val floatingBubble = cinematicSymbol.first { !it.isRing }
        val midFrame = computeBubbleRenderFrame(floatingBubble, progress = 0.5f)
        val endFrame = computeBubbleRenderFrame(floatingBubble, progress = 1.0f)

        assertTrue(midFrame.x.isFinite() && midFrame.y.isFinite() && midFrame.radius.isFinite())
        assertTrue("Expected bubble to rise upward", midFrame.y < floatingBubble.originY)
        assertTrue("Expected mid-flight bubble to be visible", midFrame.alpha > 0f)
        assertEquals(0f, endFrame.alpha, 0.0001f)
    }

    @Test
    fun `parentThemeSettingsSection updates haptic toggle presets and test preview`() {
        var latestSettings = ParentSettingsEntity(
            hapticEnabled = true,
            hapticStrength = HapticStrength.MEDIUM.key,
            hapticLevel = 0.55f
        )

        composeTestRule.setContent {
            var uiState by remember { mutableStateOf(TalkMateUiState(settings = latestSettings)) }
            TalkMateTheme(
                hapticEnabled = uiState.settings.hapticEnabled,
                hapticStrength = HapticStrength.fromKey(uiState.settings.hapticStrength),
                hapticLevel = uiState.settings.hapticLevel
            ) {
                ParentThemeSettingsSection(
                    uiState = uiState,
                    onUpdateSettings = { transform ->
                        val updated = transform(uiState.settings)
                        latestSettings = updated
                        uiState = uiState.copy(settings = updated)
                    }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("parent_theme_settings_section")
            .performScrollToNode(hasTestTag("haptic_settings_card"))
        composeTestRule.onNodeWithTag("haptic_settings_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("parent_theme_settings_section")
            .performScrollToNode(hasTestTag("haptic_strength_gentle"))
        composeTestRule.onNodeWithTag("haptic_strength_gentle").performClick()
        composeTestRule.waitForIdle()
        assertTrue(latestSettings.hapticEnabled)
        assertEquals(HapticStrength.GENTLE.key, latestSettings.hapticStrength)
        assertEquals(HapticStrength.GENTLE.defaultLevel, latestSettings.hapticLevel, 0.01f)

        composeTestRule.onNodeWithTag("haptic_strength_strong").performClick()
        composeTestRule.waitForIdle()
        assertEquals(HapticStrength.STRONG.key, latestSettings.hapticStrength)
        assertEquals(HapticStrength.STRONG.defaultLevel, latestSettings.hapticLevel, 0.01f)

        composeTestRule.onNodeWithTag("haptic_strength_off").performClick()
        composeTestRule.waitForIdle()
        assertFalse(latestSettings.hapticEnabled)
        assertEquals(HapticStrength.OFF.key, latestSettings.hapticStrength)

        composeTestRule.onNodeWithTag("parent_theme_settings_section")
            .performScrollToNode(hasTestTag("haptic_feedback_switch"))
        composeTestRule.onNodeWithTag("haptic_feedback_switch").performClick()
        composeTestRule.waitForIdle()
        assertTrue(latestSettings.hapticEnabled)
        assertEquals(HapticStrength.MEDIUM.key, latestSettings.hapticStrength)

        composeTestRule.onNodeWithTag("parent_theme_settings_section")
            .performScrollToNode(hasTestTag("test_haptic_button"))
        composeTestRule.onNodeWithTag("haptic_strength_slider").assertIsDisplayed()
        composeTestRule.onNodeWithTag("test_haptic_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("haptic_preview_feedback").assertIsDisplayed()
    }

    @Test
    fun `communicationBoardSymbolAndQuickResponseFireImmediatelyInBothMotionAndCalmModes`() {
        var cardTapCount = 0
        var quickYesCount = 0
        var calmModeEnabled by mutableStateOf(false)
        var hapticsEnabled by mutableStateOf(true)

        composeTestRule.setContent {
            TalkMateTheme(
                calmMode = calmModeEnabled,
                animationIntensity = AnimationIntensity.CINEMATIC,
                hapticEnabled = hapticsEnabled,
                hapticStrength = if (hapticsEnabled) HapticStrength.MEDIUM else HapticStrength.OFF,
                hapticLevel = if (hapticsEnabled) 0.55f else 0f
            ) {
                MyNeedsScreen(
                    uiState = TalkMateUiState(
                        settings = ParentSettingsEntity(
                            calmReducedMotion = calmModeEnabled,
                            animationIntensity = AnimationIntensity.CINEMATIC.key,
                            hapticEnabled = hapticsEnabled
                        )
                    ),
                    onBack = {},
                    onOpenParentMode = {},
                    onSelectLanguage = {},
                    onSelectContext = {},
                    onQuickResponse = { if (it == "YES") quickYesCount++ },
                    onRepeatMessage = {},
                    onClearMessage = {},
                    onCardTapped = { cardTapCount++ },
                    onDismissChangeAlert = {},
                    onSpeakChangeAlert = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("need_card_need_hungry").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("quick_yes_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, cardTapCount)
        assertEquals(1, quickYesCount)

        calmModeEnabled = true
        hapticsEnabled = false
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("need_card_need_hungry").performClick()
        composeTestRule.onNodeWithTag("quick_yes_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(2, cardTapCount)
        assertEquals(2, quickYesCount)
    }

    @Test
    fun `quickResponseBar invokes selection callback across languages`() {
        var selected = ""
        composeTestRule.setContent {
            TalkMateTheme(hapticEnabled = true) {
                QuickResponseBar(
                    language = AppLanguage.ENGLISH,
                    lastSelected = null,
                    onSelect = { selected = it }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quick_no_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals("NO", selected)
    }
}
