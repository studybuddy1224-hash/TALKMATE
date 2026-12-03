package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import com.example.data.local.CustomVocabEntity
import com.example.data.local.EmergencyContactEntity
import com.example.data.local.ParentSettingsEntity
import com.example.data.local.RoutineActivityEntity
import com.example.data.model.CommunicationCardItem
import com.example.ui.screens.child.ChildDashboardScreen
import com.example.ui.screens.child.DailyRoutineScreen
import com.example.ui.screens.parent.ParentEmergencyContactsSection
import com.example.ui.screens.parent.ParentThemeSettingsSection
import com.example.ui.screens.parent.ParentVocabSchoolTab
import com.example.ui.screens.welcome.WelcomeScreen
import com.example.ui.theme.SymbolSizePreset
import com.example.ui.theme.SymbolSpacingPreset
import com.example.ui.theme.TalkMateOsStyle
import com.example.ui.theme.TalkMateTheme
import com.example.ui.viewmodel.TalkMateUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FinalMasterUpgradeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `welcomeScreen displays tagline and creator credit`() {
        composeTestRule.setContent {
            TalkMateTheme(calmMode = true) {
                WelcomeScreen(
                    uiState = TalkMateUiState(),
                    onGetStarted = {},
                    onEnterChildMode = {},
                    onEnterParentMode = {},
                    onTalkyTapped = {},
                    onLanguageSelected = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("welcome_creator_credit")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("Every Child Deserves a Voice.", substring = true)
            .assertTextContains("Created by Akhilesh Charan.", substring = true)
    }

    @Test
    fun `parentThemeSettingsSection switches OS style symbol size and spacing presets`() {
        var latestSettings = ParentSettingsEntity()

        composeTestRule.setContent {
            var uiState by remember { mutableStateOf(TalkMateUiState(settings = latestSettings)) }
            TalkMateTheme(
                osStyle = TalkMateOsStyle.fromKey(uiState.settings.osDesignStyle),
                symbolSizePreset = SymbolSizePreset.fromKey(uiState.settings.symbolSizePreset),
                symbolSpacingPreset = SymbolSpacingPreset.fromKey(uiState.settings.symbolSpacingPreset)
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
            .performScrollToNode(hasTestTag("os_style_ios"))
        composeTestRule.onNodeWithTag("os_style_ios").performClick()
        composeTestRule.waitForIdle()
        assertEquals(TalkMateOsStyle.IOS.key, latestSettings.osDesignStyle)

        composeTestRule.onNodeWithTag("os_style_android").performClick()
        composeTestRule.waitForIdle()
        assertEquals(TalkMateOsStyle.ANDROID.key, latestSettings.osDesignStyle)

        composeTestRule.onNodeWithTag("os_style_fusion").performClick()
        composeTestRule.waitForIdle()
        assertEquals(TalkMateOsStyle.FUSION.key, latestSettings.osDesignStyle)

        composeTestRule.onNodeWithTag("parent_theme_settings_section")
            .performScrollToNode(hasTestTag("symbol_size_large"))
        composeTestRule.onNodeWithTag("symbol_size_large").performClick()
        composeTestRule.waitForIdle()
        assertEquals(SymbolSizePreset.LARGE.key, latestSettings.symbolSizePreset)

        composeTestRule.onNodeWithTag("parent_theme_settings_section")
            .performScrollToNode(hasTestTag("symbol_spacing_relaxed"))
        composeTestRule.onNodeWithTag("symbol_spacing_relaxed").performClick()
        composeTestRule.waitForIdle()
        assertEquals(SymbolSpacingPreset.RELAXED.key, latestSettings.symbolSpacingPreset)
    }

    @Test
    fun `childDashboardScreen resolves and triggers recently used symbols in MRU order`() {
        var tappedRecent: CommunicationCardItem? = null
        val uiState = TalkMateUiState(
            settings = ParentSettingsEntity(
                recentSymbolIdsCsv = "need_water,need_hungry"
            )
        )

        val resolved = uiState.resolvedRecentlyUsedCards()
        assertEquals(listOf("need_water", "need_hungry"), resolved.map { it.id })

        composeTestRule.setContent {
            TalkMateTheme(calmMode = true) {
                ChildDashboardScreen(
                    uiState = uiState,
                    onBackToWelcome = {},
                    onOpenParentMode = {},
                    onTriggerSos = {},
                    onSelectLanguage = {},
                    onSelectContext = {},
                    onQuickResponse = {},
                    onRepeatMessage = {},
                    onClearMessage = {},
                    onTalkyTapped = {},
                    onOpenNeeds = {},
                    onOpenFeelings = {},
                    onOpenSentenceBuilder = {},
                    onOpenDailyRoutine = {},
                    onOpenNeedHelp = {},
                    onOpenMyWorld = {},
                    onOpenMusicCentre = {},
                    onOpenCategory = {},
                    onContextCardTapped = {},
                    onRecentCardTapped = { tappedRecent = it },
                    onInspectChangeAlert = {},
                    onDismissChangeAlert = {},
                    onSpeakChangeAlert = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("recently_used_symbols_row").assertIsDisplayed()
        composeTestRule.onNodeWithTag("recent_symbol_card_need_water").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        assertEquals("need_water", tappedRecent?.id)
    }

    @Test
    fun `dailyRoutineScreen requires confirmation before resetting today checkmarks`() {
        var resetCalls = 0
        composeTestRule.setContent {
            TalkMateTheme(calmMode = true) {
                DailyRoutineScreen(
                    uiState = TalkMateUiState(
                        routines = listOf(
                            RoutineActivityEntity(
                                id = 1,
                                titleEn = "Breakfast",
                                timeLabel = "08:00 AM",
                                iconKey = "BREAKFAST",
                                isCompleted = true,
                                sortOrder = 1
                            )
                        )
                    ),
                    onBack = {},
                    onOpenParentMode = {},
                    onSelectLanguage = {},
                    onQuickResponse = {},
                    onRepeatMessage = {},
                    onClearMessage = {},
                    onRoutineTapped = {},
                    onToggleCompleted = {},
                    onResetToday = { resetCalls++ },
                    onInspectChangeAlert = {},
                    onDismissChangeAlert = {},
                    onSpeakChangeAlert = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("routine_reset_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(0, resetCalls)

        composeTestRule.onNodeWithTag("confirm_reset_routine_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, resetCalls)
    }

    @Test
    fun `parentVocabDeleteRequiresConfirmation`() {
        var deletedVocabCount = 0

        composeTestRule.setContent {
            TalkMateTheme(calmMode = true) {
                ParentVocabSchoolTab(
                    uiState = TalkMateUiState(
                        customVocab = listOf(
                            CustomVocabEntity(
                                id = 7,
                                labelEn = "Weighted Blanket",
                                spokenEn = "I want my weighted blanket",
                                sectionType = "CATEGORY",
                                subCategory = "CUSTOM_SYMBOLS"
                            )
                        )
                    ),
                    onSaveVocab = {},
                    onDeleteVocab = { deletedVocabCount++ },
                    onSaveTeacherNotes = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("parent_vocab_school_tab")
            .performScrollToNode(hasTestTag("delete_vocab_7"))
        composeTestRule.onNodeWithTag("delete_vocab_7").performClick()
        composeTestRule.waitForIdle()
        assertEquals(0, deletedVocabCount)

        composeTestRule.onNodeWithTag("confirm_delete_vocab_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, deletedVocabCount)
    }

    @Test
    fun `parentEmergencyContactDeleteRequiresConfirmation`() {
        var deletedContactCount = 0

        composeTestRule.setContent {
            TalkMateTheme(calmMode = true) {
                ParentEmergencyContactsSection(
                    uiState = TalkMateUiState(
                        emergencyContacts = listOf(
                            EmergencyContactEntity(
                                id = 9,
                                name = "Mom",
                                countryCode = "+91",
                                phoneNumber = "9876543210",
                                primaryContact = true,
                                verified = true
                            )
                        )
                    ),
                    onSaveContact = {},
                    onVerifyContact = {},
                    onToggleAutoSmsRecipient = { _, _ -> },
                    onDeleteContact = { deletedContactCount++ }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("parent_emergency_contacts_section")
            .performScrollToNode(hasTestTag("delete_contact_9"))
        composeTestRule.onNodeWithTag("delete_contact_9").performClick()
        composeTestRule.waitForIdle()
        assertTrue(deletedContactCount == 0)

        composeTestRule.onNodeWithTag("confirm_delete_contact_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, deletedContactCount)
    }
}
