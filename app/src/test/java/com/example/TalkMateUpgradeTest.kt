package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.RoomSoundMonitorEngine
import com.example.data.local.CategorySmsRuleEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.CustomVocabEntity
import com.example.data.local.EmergencyContactEntity
import com.example.data.local.FeedbackItemEntity
import com.example.data.local.ParentSettingsEntity
import com.example.data.local.PhotoStorageHelper
import com.example.data.local.SmsLogEntity
import com.example.data.local.SoundAlertEntity
import com.example.data.local.SurveySubmissionEntity
import com.example.data.local.SymbolSmsRuleEntity
import com.example.data.local.TalkMateDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.AutoSmsBannerStatus
import com.example.data.model.ChildSymbolCategory
import com.example.data.model.ParentSection
import com.example.data.model.SmsDeliveryStatus
import com.example.data.model.SymbolSmsMessageBuilder
import com.example.data.model.TalkMateCatalog
import com.example.data.model.TalkMateExtendedCatalog
import com.example.data.remote.ElevenLabsClient
import com.example.data.remote.SmsBackendClient
import com.example.data.repository.TalkMateRepository
import com.example.speech.TalkMateTtsManager
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.TalkMateUiState
import com.example.ui.viewmodel.TalkMateViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.json.JSONObject
import android.os.Looper
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TalkMateUpgradeTest {

    private lateinit var context: Context
    private lateinit var db: TalkMateDatabase
    private lateinit var repository: TalkMateRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, TalkMateDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TalkMateRepository(db.talkMateDao(), PhotoStorageHelper(context))
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `all 8 languages have non-blank core phrases feelings help and sentence words`() {
        assertEquals(8, AppLanguage.entries.size)
        assertEquals(6, TalkMateExtendedCatalog.surveyCatalog.size)
        assertEquals(6, TalkMateExtendedCatalog.feedbackCategories.size)
        assertEquals(12, TalkMateExtendedCatalog.guideVideoTopics.size)
        assertEquals(18, ParentSection.entries.size)

        AppLanguage.entries.forEach { lang ->
            TalkMateCatalog.coreNeedsCards.forEach { card ->
                assertTrue(card.label.get(lang).isNotBlank())
                assertTrue(card.spokenText.get(lang).isNotBlank())
            }
            TalkMateExtendedCatalog.feelingsCards.forEach { feeling ->
                assertTrue(feeling.label.get(lang).isNotBlank())
                assertTrue(feeling.spokenText.get(lang).isNotBlank())
            }
            TalkMateExtendedCatalog.helpCards.forEach { help ->
                assertTrue(help.label.get(lang).isNotBlank())
                assertTrue(help.spokenText.get(lang).isNotBlank())
            }
            TalkMateExtendedCatalog.sentenceWords.forEach { word ->
                assertTrue(word.word.get(lang).isNotBlank())
            }
        }
    }

    @Test
    fun `all child categories return symbols and custom symbols merge into chosen category`() {
        val custom = CustomVocabEntity(
            id = 42,
            labelEn = "Mango Shake",
            spokenEn = "I want mango shake",
            sectionType = "CATEGORY",
            subCategory = ChildSymbolCategory.FOOD_DRINKS.key
        )
        val state = TalkMateUiState(customVocab = listOf(custom))

        val foodCards = state.categoryBoardCards(ChildSymbolCategory.FOOD_DRINKS)
        assertTrue(foodCards.any { it.isCustom && it.label.en == "Mango Shake" })

        val customTabCards = state.categoryBoardCards(ChildSymbolCategory.CUSTOM_SYMBOLS)
        assertTrue(customTabCards.any { it.label.en == "Mango Shake" })

        ChildSymbolCategory.entries
            .filter { it != ChildSymbolCategory.CUSTOM_SYMBOLS }
            .forEach { cat ->
                assertTrue("Expected cards for ${cat.key}", state.categoryBoardCards(cat).isNotEmpty())
            }
    }

    @Test
    fun `theme mode enum and sms phone validation behave accurately`() {
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromKey("LIGHT"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromKey("SYSTEM"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromKey("unknown"))

        assertTrue(SmsBackendClient.isValidPhoneFormat("+91", "9876543210"))
        assertFalse(SmsBackendClient.isValidPhoneFormat("+91", "123"))
        assertEquals("+919876543210", SmsBackendClient.formatE164("+91", "987-654-3210"))
    }

    @Test
    fun `sms client never fakes delivery without configured https backend and handles 429`() = runTest {
        val client = SmsBackendClient()
        val missingUrl = client.sendSmsNotification(
            backendUrl = "",
            firebaseIdToken = null,
            contactName = "Mom",
            countryCode = "+91",
            phoneNumber = "9876543210",
            message = "Test",
            isEmergency = true,
            childName = "Aarav",
            locationSummary = null
        )
        assertEquals(SmsDeliveryStatus.FAILED, missingUrl.status)

        val insecureUrl = client.sendSmsNotification(
            backendUrl = "http://example.com/sms",
            firebaseIdToken = null,
            contactName = "Mom",
            countryCode = "+91",
            phoneNumber = "9876543210",
            message = "Test",
            isEmergency = true,
            childName = "Aarav",
            locationSummary = null
        )
        assertEquals(SmsDeliveryStatus.FAILED, insecureUrl.status)

        val rateLimitedClient = SmsBackendClient(
            OkHttpClient.Builder()
                .addInterceptor(Interceptor { chain ->
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(429)
                        .message("Too Many Requests")
                        .body("""{"error":"rate_limited"}""".toResponseBody("application/json".toMediaType()))
                        .build()
                })
                .build()
        )
        val rateLimitedResult = rateLimitedClient.sendSmsNotification(
            backendUrl = "https://sms.example.com/send",
            firebaseIdToken = null,
            contactName = "Mom",
            countryCode = "+91",
            phoneNumber = "9876543210",
            message = "Little Star needs water.",
            isEmergency = false,
            childName = "Little Star",
            locationSummary = null
        )
        assertEquals(SmsDeliveryStatus.FAILED, rateLimitedResult.status)
        assertTrue(rateLimitedResult.isRateLimited)
    }

    @Test
    fun `dynamic symbol sms message generation supports defaults and custom placeholders`() {
        assertEquals(
            "Little Star is hungry and needs food. Please help.",
            SymbolSmsMessageBuilder.buildDynamicMessage("need_hungry", "I am hungry", "I am hungry.", "Little Star", "")
        )
        assertEquals(
            "Aarav needs water.",
            SymbolSmsMessageBuilder.buildDynamicMessage("need_water", "I want water", "I want water.", "Aarav", "")
        )
        assertEquals(
            "Maya is experiencing pain and needs help.",
            SymbolSmsMessageBuilder.buildDynamicMessage("ctx_hosp_hurts", "It hurts here", "It hurts here.", "Maya", "")
        )
        assertEquals(
            "Little Star is feeling happy.",
            SymbolSmsMessageBuilder.buildDynamicMessage("feel_happy", "Happy", "I am feeling happy.", "Little Star", "")
        )
        assertEquals(
            "Please bring Maya's blue cup immediately!",
            SymbolSmsMessageBuilder.buildDynamicMessage(
                "need_water",
                "I want water",
                "I want water.",
                "Maya",
                "Please bring {childName}'s blue cup immediately!"
            )
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `symbol tap speaks independently and dispatches auto sms only for verified recipients and enabled rules`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            var fakeNowMs = 100_000L
            val spokenPhrases = mutableListOf<String>()
            val ttsSpy = object : TalkMateTtsManager(context) {
                override fun speak(text: String, language: AppLanguage) {
                    spokenPhrases += text
                }
            }

            val sentPayloads = mutableListOf<JSONObject>()
            var responseCode = 200
            val mockSmsClient = SmsBackendClient(
                client = OkHttpClient.Builder()
                    .addInterceptor(Interceptor { chain ->
                        val bodyBuffer = okio.Buffer()
                        chain.request().body?.writeTo(bodyBuffer)
                        val bodyStr = bodyBuffer.readUtf8()
                        if (bodyStr.isNotBlank()) {
                            sentPayloads += JSONObject(bodyStr)
                        }
                        val respBody = if (responseCode == 200) {
                            """{"status":"sent","sid":"SM_TEST_123","message":"Dispatched via Twilio"}"""
                        } else {
                            """{"error":"gateway_error"}"""
                        }
                        Response.Builder()
                            .request(chain.request())
                            .protocol(Protocol.HTTP_1_1)
                            .code(responseCode)
                            .message(if (responseCode == 200) "OK" else "Error")
                            .body(respBody.toResponseBody("application/json".toMediaType()))
                            .build()
                    })
                    .build(),
                ioDispatcher = dispatcher
            )

            suspend fun awaitCondition(timeoutMs: Long = 5_000L, condition: () -> Boolean) {
                val deadline = System.currentTimeMillis() + timeoutMs
                while (!condition() && System.currentTimeMillis() < deadline) {
                    advanceUntilIdle()
                    Shadows.shadowOf(Looper.getMainLooper()).idle()
                    if (!condition()) Thread.sleep(10)
                }
                advanceUntilIdle()
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                assertTrue("Timed out waiting for async ViewModel/Room state", condition())
            }

            repository.ensureDefaultsSeeded()
            repository.saveChildProfile(ChildProfileEntity(id = 1, name = "Aarav"))
            repository.saveParentSettings(
                ParentSettingsEntity(
                    id = 1,
                    smsBackendUrl = "https://gateway.example.com/sms",
                    autoSmsOnSymbolTapEnabled = true,
                    autoSmsCooldownSeconds = 30
                )
            )
            // Verified + opted-in contact
            repository.saveEmergencyContact(
                EmergencyContactEntity(name = "Mom", countryCode = "+91", phoneNumber = "9876543210", primaryContact = true, verified = true, receiveAutoSms = true)
            )
            // Verified + opted-in second contact
            repository.saveEmergencyContact(
                EmergencyContactEntity(name = "Dad", countryCode = "+91", phoneNumber = "9123456789", primaryContact = false, verified = true, receiveAutoSms = true)
            )
            // Unverified contact MUST NOT receive auto-SMS
            repository.saveEmergencyContact(
                EmergencyContactEntity(name = "Unverified Aunt", countryCode = "+91", phoneNumber = "9000011111", verified = false, receiveAutoSms = true)
            )

            val viewModel = TalkMateViewModel(
                repository = repository,
                ttsManager = ttsSpy,
                smsBackendClient = mockSmsClient,
                clockMs = { fakeNowMs }
            )
            val collectJob = launch { viewModel.uiState.collect {} }
            awaitCondition {
                val s = viewModel.uiState.value
                s.profile.name == "Aarav" &&
                    s.settings.autoSmsOnSymbolTapEnabled &&
                    s.emergencyContacts.size == 3 &&
                    s.symbolSmsRules.isNotEmpty()
            }

            // 1. Tap enabled symbol (HUNGRY) -> speaks + sends to both verified contacts
            val hungryCard = TalkMateCatalog.coreNeedsCards.first { it.id == "need_hungry" }
            viewModel.onNeedCardTapped(hungryCard)
            awaitCondition {
                sentPayloads.size == 2 &&
                    viewModel.uiState.value.session.autoSmsBanner?.status == AutoSmsBannerStatus.SENT &&
                    viewModel.uiState.value.smsLogs.size == 2
            }

            assertEquals(listOf("I am hungry."), spokenPhrases)
            assertEquals(2, sentPayloads.size)
            assertTrue(sentPayloads.all { it.getString("message") == "Aarav is hungry and needs food. Please help." })
            assertTrue(sentPayloads.none { it.getString("to") == "+919000011111" })
            assertEquals(AutoSmsBannerStatus.SENT, viewModel.uiState.value.session.autoSmsBanner?.status)
            assertEquals("SM_TEST_123", repository.smsLogs.first().first().providerMessageId)

            // 2. Immediate repeat tap within cooldown (5s < 30s) -> speaks again, suppresses duplicate SMS
            fakeNowMs += 5_000L
            viewModel.onNeedCardTapped(hungryCard)
            advanceUntilIdle()
            assertEquals(2, spokenPhrases.size)
            assertEquals(2, sentPayloads.size)
            assertEquals(AutoSmsBannerStatus.COOLDOWN, viewModel.uiState.value.session.autoSmsBanner?.status)

            // 3. Tap disabled symbol (PLAY) -> speaks, sends NO SMS
            val playCard = TalkMateCatalog.coreNeedsCards.first { it.id == "need_play" }
            viewModel.onNeedCardTapped(playCard)
            advanceUntilIdle()
            assertEquals(3, spokenPhrases.size)
            assertEquals(2, sentPayloads.size)

            // 4. Disable FOOD_DRINKS category -> tapping WATER speaks, sends NO SMS
            repository.saveCategorySmsRule(CategorySmsRuleEntity(categoryKey = ChildSymbolCategory.FOOD_DRINKS.key, enabled = false))
            awaitCondition { !viewModel.uiState.value.isCategoryAutoSmsEnabled(ChildSymbolCategory.FOOD_DRINKS.key) }
            val waterCard = TalkMateCatalog.coreNeedsCards.first { it.id == "need_water" }
            viewModel.onNeedCardTapped(waterCard)
            advanceUntilIdle()
            assertEquals(4, spokenPhrases.size)
            assertEquals(2, sentPayloads.size)

            // 5. Re-enable FOOD_DRINKS + set custom message for WATER + test HTTP 500 failure -> speaks, logs FAILED honestly
            repository.saveCategorySmsRule(CategorySmsRuleEntity(categoryKey = ChildSymbolCategory.FOOD_DRINKS.key, enabled = true))
            repository.saveSymbolSmsRule(
                SymbolSmsRuleEntity(
                    symbolId = "need_water",
                    symbolLabel = "I want water",
                    categoryKey = ChildSymbolCategory.FOOD_DRINKS.key,
                    enabled = true,
                    customMessage = "Custom alert: {childName} requested warm water."
                )
            )
            awaitCondition {
                viewModel.uiState.value.isCategoryAutoSmsEnabled(ChildSymbolCategory.FOOD_DRINKS.key) &&
                    viewModel.uiState.value.symbolSmsRuleFor("need_water")?.customMessage?.contains("warm water") == true
            }
            responseCode = 500
            fakeNowMs += 40_000L
            viewModel.onNeedCardTapped(waterCard)
            awaitCondition {
                sentPayloads.size == 4 &&
                    viewModel.uiState.value.session.autoSmsBanner?.status == AutoSmsBannerStatus.FAILED &&
                    viewModel.uiState.value.smsLogs.size >= 4
            }

            assertEquals(5, spokenPhrases.size)
            assertEquals(4, sentPayloads.size)
            assertEquals("Custom alert: Aarav requested warm water.", sentPayloads.last().getString("message"))
            assertEquals(AutoSmsBannerStatus.FAILED, viewModel.uiState.value.session.autoSmsBanner?.status)
            assertEquals(SmsDeliveryStatus.FAILED.key, repository.smsLogs.first().first().deliveryStatus)

            collectJob.cancel()
        } finally {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `elevenlabs url validation and voice parsing work correctly`() {
        assertTrue(ElevenLabsClient.isValidEndpointUrl("https://proxy.example.com"))
        assertTrue(ElevenLabsClient.isValidEndpointUrl("http://10.0.2.2:8080"))
        assertFalse(ElevenLabsClient.isValidEndpointUrl("http://api.elevenlabs.io"))

        val parsed = ElevenLabsClient.parseVoicesJson(
            """{"voices":[{"voice_id":"v1","name":"Rachel","category":"premade"},{"voice_id":"v2","name":"Adam"}]}"""
        )
        assertEquals(2, parsed.size)
        assertEquals("Rachel", parsed[0].name)
        assertEquals("v2", parsed[1].voiceId)
    }

    @Test
    fun `sound monitor db calculation and alert classification behave accurately`() {
        val quietBuffer = ShortArray(256) { 5 }
        val loudBuffer = ShortArray(256) { 18000 }
        val quietDb = RoomSoundMonitorEngine.calculateCalibratedDb(quietBuffer, quietBuffer.size, 1.0f)
        val loudDb = RoomSoundMonitorEngine.calculateCalibratedDb(loudBuffer, loudBuffer.size, 1.0f)
        assertTrue(loudDb > quietDb)

        assertEquals("Sudden spike detected", RoomSoundMonitorEngine.classifyAlert(75, 22, 72, 1, 1))
        assertEquals("Continuous high-volume sound", RoomSoundMonitorEngine.classifyAlert(70, 2, 72, 14, 1))
        assertEquals("Unusual sound bursts", RoomSoundMonitorEngine.classifyAlert(76, 4, 72, 2, 6))
        assertEquals("Loud sound detected", RoomSoundMonitorEngine.classifyAlert(80, 4, 72, 1, 1))
        assertNull(RoomSoundMonitorEngine.classifyAlert(45, 2, 72, 0, 0))
    }

    @Test
    fun `multi child switching contacts sms logs sound alerts surveys feedback and guide videos persist`() = runTest {
        repository.ensureDefaultsSeeded()

        val secondId = repository.saveChildProfile(ChildProfileEntity(id = 0, name = "Maya", age = "8"))
        repository.switchActiveChild(secondId)
        assertEquals("Maya", repository.childProfile.first().name)
        assertEquals(2, repository.allChildProfiles.first().size)

        repository.saveEmergencyContact(
            EmergencyContactEntity(name = "Mom", countryCode = "+91", phoneNumber = "9876543210", primaryContact = true, verified = true)
        )
        repository.saveEmergencyContact(
            EmergencyContactEntity(name = "Dad", countryCode = "+91", phoneNumber = "9123456789", primaryContact = true, verified = true)
        )
        val contacts = repository.emergencyContacts.first()
        assertEquals(2, contacts.size)
        assertEquals(1, contacts.count { it.primaryContact })
        assertEquals("Dad", contacts.first { it.primaryContact }.name)

        repository.recordSmsLog(
            SmsLogEntity(contactName = "Dad", phoneNumber = "+919123456789", message = "Help", deliveryStatus = "FAILED", providerResponse = "No gateway")
        )
        assertEquals(1, repository.smsLogs.first().size)

        repository.recordSoundAlert(
            SoundAlertEntity(alertType = "Loud sound detected", decibelLevel = 81, thresholdDb = 72, summary = "81 dB")
        )
        assertEquals(1, repository.soundAlerts.first().size)

        val srvResult = repository.submitSurvey(
            SurveySubmissionEntity(surveyId = "voice_quality", surveyTitle = "Voice quality survey", rating = 5, multipleChoiceAnswer = "Very clear")
        )
        assertTrue(srvResult.isSuccess)
        assertEquals(1, repository.surveySubmissions.first().size)

        val fbResult = repository.submitFeedback(
            FeedbackItemEntity(category = "Feature suggestion", description = "Great Telugu cards!")
        )
        assertTrue(fbResult.isSuccess)
        assertEquals(1, repository.feedbackItems.first().size)

        repository.saveGuideVideoAttachment("gv_sos", "https://cdn.example.com/sos_guide.mp4", false)
        val attachment = repository.guideVideoAttachments.first().firstOrNull { it.topicId == "gv_sos" }
        assertNotNull(attachment)
        assertEquals("https://cdn.example.com/sos_guide.mp4", attachment?.videoSourceUri)
    }
}
