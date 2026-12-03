package com.example

import android.content.Context
import android.graphics.Matrix
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.ui.components.ExpandableHelpPill
import com.example.ui.screens.welcome.IntroPlaybackMode
import com.example.ui.screens.welcome.IntroSplashScreen
import com.example.ui.screens.welcome.computeCenterCropMatrix
import com.example.ui.screens.welcome.resolveInitialIntroMode
import com.example.ui.theme.TalkMateTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class IntroSplashAndUiUpgradeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `raw talkmate_intro mp4 asset exists and is non-empty`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bytes = context.resources.openRawResource(R.raw.talkmate_intro).use { stream ->
            stream.readBytes()
        }
        assertTrue("Expected talkmate_intro.mp4 to have substantial content", bytes.size > 300_000)
        // Verify MP4 ftyp header box signature
        val headerString = bytes.copyOfRange(4, minOf(12, bytes.size)).decodeToString()
        assertTrue("Expected valid MP4 container header", headerString.contains("ftyp"))
    }

    @Test
    fun `resolveInitialIntroMode selects reduced motion only when calmReducedMotion is enabled`() {
        assertEquals(IntroPlaybackMode.REDUCED_MOTION, resolveInitialIntroMode(calmReducedMotion = true))
        assertEquals(IntroPlaybackMode.VIDEO, resolveInitialIntroMode(calmReducedMotion = false))
    }

    @Test
    fun `computeCenterCropMatrix covers 9_16 portrait edge-to-edge without distortion`() {
        // Zero bounds -> identity matrix
        val zeroValues = FloatArray(9)
        computeCenterCropMatrix(0, 2400, 1282, 720).getValues(zeroValues)
        assertEquals(1f, zeroValues[Matrix.MSCALE_X], 0.0001f)
        assertEquals(1f, zeroValues[Matrix.MSCALE_Y], 0.0001f)

        // Portrait 9:16 phone (1080 x 2400) with 1282x720 video -> height fills (scaleY == 1f), width expands proportionally to preserve ratio
        val portraitValues = FloatArray(9)
        computeCenterCropMatrix(1080, 2400, 1282, 720).getValues(portraitValues)
        val expectedPortraitScaleX = (2400f * (1282f / 720f)) / 1080f
        assertEquals(expectedPortraitScaleX, portraitValues[Matrix.MSCALE_X], 0.001f)
        assertEquals(1f, portraitValues[Matrix.MSCALE_Y], 0.0001f)
        // Centered pivot horizontally shifts left edge negative so frame covers edge-to-edge cleanly
        assertTrue(portraitValues[Matrix.MTRANS_X] < 0f)
        assertEquals(0f, portraitValues[Matrix.MTRANS_Y], 0.01f)

        // Landscape tablet (2400 x 1080) with 1282x720 video -> width fills (scaleX == 1f), height expands proportionally
        val landscapeValues = FloatArray(9)
        computeCenterCropMatrix(2400, 1080, 1282, 720).getValues(landscapeValues)
        val expectedLandscapeScaleY = (2400f * (720f / 1282f)) / 1080f
        assertEquals(1f, landscapeValues[Matrix.MSCALE_X], 0.0001f)
        assertEquals(expectedLandscapeScaleY, landscapeValues[Matrix.MSCALE_Y], 0.001f)
        assertEquals(0f, landscapeValues[Matrix.MTRANS_X], 0.01f)
        assertTrue(landscapeValues[Matrix.MTRANS_Y] < 0f)
    }

    @Test
    fun `introSplashScreen shows calm hero without skip overlay when reduced motion is enabled`() {
        composeTestRule.setContent {
            TalkMateTheme(calmMode = true) {
                IntroSplashScreen(
                    calmReducedMotion = true,
                    onIntroFinished = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("intro_splash_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_fallback_hero").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_skip_button").assertDoesNotExist()
    }

    @Test
    fun `introSplashScreen renders full-screen video surface with zero overlay controls`() {
        composeTestRule.setContent {
            TalkMateTheme(calmMode = false) {
                IntroSplashScreen(
                    calmReducedMotion = false,
                    onIntroFinished = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("intro_splash_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("intro_video_view").assertExists()
        composeTestRule.onNodeWithTag("intro_skip_button").assertDoesNotExist()
    }

    @Test
    fun `expandableHelpPill starts collapsed and expands on tap`() {
        composeTestRule.setContent {
            TalkMateTheme(calmMode = true) {
                ExpandableHelpPill(
                    label = "Important OS SOS Info",
                    body = "TalkMate SOS notifies trusted contacts."
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Important OS SOS Info").assertIsDisplayed()
        composeTestRule.onNodeWithText("TalkMate SOS notifies trusted contacts.").assertDoesNotExist()

        composeTestRule.onNodeWithText("Important OS SOS Info").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("TalkMate SOS notifies trusted contacts.").assertIsDisplayed()
    }
}
