package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.RoomSoundMonitorEngine
import com.example.audio.RoomSoundMonitorState
import com.example.bluetooth.BuzzerBleController
import com.example.bluetooth.BuzzerConnectionState
import com.example.bluetooth.HardwareLedColor
import com.example.data.firebase.TalkMateAuthRepository
import com.example.data.local.BuzzerAlertLogEntity
import com.example.data.local.CategoryBuzzerRuleEntity
import com.example.data.local.CategorySmsRuleEntity
import com.example.data.local.ChangeAlertEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.CustomVocabEntity
import com.example.data.local.EmergencyContactEntity
import com.example.data.local.FavoriteSentenceEntity
import com.example.data.local.FeedbackItemEntity
import com.example.data.local.GuideVideoAttachmentEntity
import com.example.data.local.MusicPlaylistEntity
import com.example.data.local.MusicTrackEntity
import com.example.data.local.MyWorldCardEntity
import com.example.data.local.ParentSettingsEntity
import com.example.data.local.RoutineActivityEntity
import com.example.data.local.SavedExternalDeviceEntity
import com.example.data.local.SmsLogEntity
import com.example.data.local.SoundAlertEntity
import com.example.data.local.SpotifyLinkEntity
import com.example.data.local.SurveySubmissionEntity
import com.example.data.local.SymbolBuzzerRuleEntity
import com.example.data.local.SymbolSmsRuleEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AutoSmsBannerStatus
import com.example.data.model.AutoSmsChildBanner
import com.example.data.model.ChildSymbolCategory
import com.example.data.model.CommunicationCardItem
import com.example.data.model.CommunicationContext
import com.example.data.model.ConfigurableSmsSymbol
import com.example.data.model.ElevenLabsVoiceOption
import com.example.data.model.FeelingCardItem
import com.example.data.model.HelpCardItem
import com.example.data.model.SentenceWordItem
import com.example.data.model.SmsDeliveryStatus
import com.example.data.model.SurveySpec
import com.example.data.model.SymbolSmsMessageBuilder
import com.example.data.model.TalkMateCatalog
import com.example.data.remote.ElevenLabsClient
import com.example.data.remote.SmsBackendClient
import com.example.data.repository.TalkMateRepository
import com.example.data.repository.getParentSettingsSnapshot
import com.example.devices.AudioDeviceSnapshot
import com.example.devices.DiscoveredExternalCandidate
import com.example.devices.ExternalDeviceMerger
import com.example.devices.ExternalDeviceMonitor
import com.example.devices.ExternalDeviceUiModel
import com.example.location.CoarseLocationHelper
import com.example.music.MusicPlayerState
import com.example.music.MusicRepeatMode
import com.example.music.TalkMateMusicController
import com.example.speech.ElevenLabsVoiceConfig
import com.example.speech.TalkMateTtsManager
import com.example.speech.TtsStatus
import java.util.Calendar
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class TalkMateViewModel(
    private val repository: TalkMateRepository,
    private val ttsManager: TalkMateTtsManager,
    private val authRepository: TalkMateAuthRepository? = null,
    private val elevenLabsClient: ElevenLabsClient? = null,
    private val smsBackendClient: SmsBackendClient = SmsBackendClient(),
    private val soundMonitorEngine: RoomSoundMonitorEngine? = null,
    private val locationHelper: CoarseLocationHelper? = null,
    private val buzzerController: BuzzerBleController? = null,
    private val clockMs: () -> Long = { System.currentTimeMillis() },
    private val minuteOfDayProvider: () -> Int = { defaultMinuteOfDay() },
    private val externalDeviceMonitor: ExternalDeviceMonitor? = null,
    private val musicController: TalkMateMusicController? = null
) : ViewModel() {

    private val _session = MutableStateFlow(ChildSessionState())
    private val _elevenLabsState = MutableStateFlow(ElevenLabsUiState())
    private val _sosState = MutableStateFlow(SosSessionState())
    private val _localMonitorState = MutableStateFlow(RoomSoundMonitorState())
    private val _localBuzzerState = MutableStateFlow(BuzzerConnectionState())
    private val _localAudioOutputs = MutableStateFlow<List<AudioDeviceSnapshot>>(emptyList())
    private val _localBondedExtras = MutableStateFlow<List<DiscoveredExternalCandidate>>(emptyList())
    private val _localMusicPlayerState = MutableStateFlow(MusicPlayerState())
    private var sosCountdownJob: Job? = null
    private val lastSymbolSmsDispatchMs = mutableMapOf<String, Long>()
    private val settingsMutex = Mutex()

    private val monitorStateFlow: StateFlow<RoomSoundMonitorState>
        get() = soundMonitorEngine?.state ?: _localMonitorState

    private val buzzerStateFlow: StateFlow<BuzzerConnectionState>
        get() = buzzerController?.state ?: _localBuzzerState

    private val audioOutputsFlow: StateFlow<List<AudioDeviceSnapshot>>
        get() = externalDeviceMonitor?.audioOutputs ?: _localAudioOutputs

    private val bondedExtrasFlow: StateFlow<List<DiscoveredExternalCandidate>>
        get() = externalDeviceMonitor?.bondedExtras ?: _localBondedExtras

    private val musicPlayerStateFlow: StateFlow<MusicPlayerState>
        get() = musicController?.state ?: _localMusicPlayerState

    private val coreFlow = combine(
        repository.childProfile,
        repository.allChildProfiles,
        repository.parentSettings,
        repository.routineActivities,
        repository.changeAlerts
    ) { profile, allProfiles, settings, routines, alerts ->
        CoreGroup(profile, allProfiles, settings, routines, alerts)
    }

    private val contentFlow = combine(
        repository.customVocab,
        repository.myWorldCards,
        repository.favoriteSentences,
        repository.emergencyContacts,
        repository.smsLogs
    ) { vocab, worldCards, favorites, contacts, smsLogs ->
        ContentGroup(vocab, worldCards, favorites, contacts, smsLogs)
    }

    private val communityFlow = combine(
        repository.soundAlerts,
        repository.surveySubmissions,
        repository.feedbackItems,
        repository.guideVideoAttachments
    ) { soundAlerts, surveys, feedback, videos ->
        CommunityGroup(soundAlerts, surveys, feedback, videos)
    }

    private val liveStateFlow = combine(
        monitorStateFlow,
        buzzerStateFlow,
        _elevenLabsState,
        _sosState,
        combine(_session, ttsManager.status) { session, tts -> session to tts }
    ) { monitor, buzzer, eleven, sos, sessionAndTts ->
        LiveGroup(monitor, buzzer, eleven, sos, sessionAndTts.first, sessionAndTts.second)
    }

    private val rulesFlow = combine(
        repository.symbolSmsRules,
        repository.categorySmsRules,
        repository.symbolBuzzerRules,
        repository.categoryBuzzerRules,
        repository.buzzerAlertLogs
    ) { symbolSms, catSms, symbolBuzz, catBuzz, buzzLogs ->
        RulesGroup(symbolSms, catSms, symbolBuzz, catBuzz, buzzLogs)
    }

    private val upgradeDataFlow = combine(
        repository.savedExternalDevices,
        audioOutputsFlow,
        bondedExtrasFlow,
        repository.musicTracks,
        repository.musicPlaylists
    ) { savedDevices, audioOutputs, bondedExtras, tracks, playlists ->
        UpgradeDataGroup(savedDevices, audioOutputs, bondedExtras, tracks, playlists)
    }

    private val rulesAndUpgradeFlow = combine(
        rulesFlow,
        upgradeDataFlow,
        musicPlayerStateFlow,
        repository.spotifyLinks
    ) { rules, upg, musicState, spotifyLinks ->
        RulesUpgradeBundle(rules, upg, musicState, spotifyLinks)
    }

    val uiState: StateFlow<TalkMateUiState> = combine(
        coreFlow,
        contentFlow,
        communityFlow,
        liveStateFlow,
        rulesAndUpgradeFlow
    ) { core, content, community, live, bundle ->
        val rules = bundle.rules
        val upg = bundle.upgrade
        val musicState = bundle.musicPlayerState
        val mergedDevices = ExternalDeviceMerger.mergeDevices(
            bleState = live.buzzer,
            bondedExtras = upg.bondedExtras,
            audioOutputs = upg.audioOutputs,
            savedDevices = upg.savedDevices,
            preferredTargetAddress = core.settings.preferredTargetDeviceAddress
        )
        TalkMateUiState(
            profile = core.profile,
            allProfiles = core.allProfiles,
            settings = core.settings,
            routines = core.routines,
            changeAlerts = core.alerts,
            customVocab = content.vocab,
            myWorldCards = content.worldCards,
            favoriteSentences = content.favorites,
            emergencyContacts = content.contacts,
            smsLogs = content.smsLogs,
            symbolSmsRules = rules.symbolSmsRules,
            categorySmsRules = rules.categorySmsRules,
            symbolBuzzerRules = rules.symbolBuzzerRules,
            categoryBuzzerRules = rules.categoryBuzzerRules,
            buzzerAlertLogs = rules.buzzerAlertLogs,
            soundAlerts = community.soundAlerts,
            surveySubmissions = community.surveys,
            feedbackItems = community.feedback,
            guideVideoAttachments = community.videos,
            savedExternalDevices = upg.savedDevices,
            externalDevices = mergedDevices,
            musicTracks = upg.musicTracks,
            musicPlaylists = upg.musicPlaylists,
            spotifyLinks = bundle.spotifyLinks,
            musicPlayerState = musicState,
            soundMonitorState = live.monitor,
            buzzerConnectionState = live.buzzer,
            elevenLabsState = live.eleven,
            sosState = live.sos,
            session = live.session,
            ttsStatus = live.tts
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TalkMateUiState()
    )

    private val buzzerCoordinator = TalkMateBuzzerCoordinator(
        repository = repository,
        controller = buzzerController,
        scope = viewModelScope,
        uiStateProvider = { uiState.value },
        sessionState = _session,
        showFeedback = ::showFeedback,
        clockMs = clockMs,
        minuteOfDayProvider = minuteOfDayProvider
    )

    private val devicesCoordinator = TalkMateDevicesCoordinator(
        repository = repository,
        buzzerController = buzzerController,
        externalDeviceMonitor = externalDeviceMonitor,
        scope = viewModelScope,
        showFeedback = ::showFeedback
    )

    private val musicCoordinator = TalkMateMusicCoordinator(
        repository = repository,
        musicController = musicController,
        scope = viewModelScope,
        uiStateProvider = { uiState.value },
        mutateSettings = ::updateParentSettings,
        showFeedback = ::showFeedback,
        clockMs = clockMs
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultsSeeded()
        }
        musicCoordinator.seedMusicLibrary()
        buzzerCoordinator.startObservingConnection()
        buzzerController?.refreshEnvironmentStatus()
        externalDeviceMonitor?.refresh()
        viewModelScope.launch {
            repository.parentSettings.collect { settings ->
                ttsManager.applyVoiceSettings(
                    language = settings.language,
                    rate = settings.speechRate,
                    pitch = settings.speechPitch
                )
                ttsManager.updateElevenLabsConfig(
                    ElevenLabsVoiceConfig(
                        enabled = settings.elevenLabsEnabled,
                        backendProxyUrl = settings.elevenLabsBackendUrl,
                        sessionApiKey = _elevenLabsState.value.sessionApiKey,
                        voiceId = settings.elevenLabsVoiceId,
                        voiceName = settings.elevenLabsVoiceName,
                        speed = settings.elevenLabsSpeed,
                        stability = settings.elevenLabsStability,
                        similarity = settings.elevenLabsSimilarity
                    )
                )
                soundMonitorEngine?.updateConfig(
                    thresholdDb = settings.soundMonitorThresholdDb,
                    sensitivity = settings.soundMonitorSensitivity,
                    alertsEnabled = settings.soundMonitorAlertsEnabled
                )
                musicController?.let { mc ->
                    mc.setVolume(settings.musicVolume)
                    mc.setRepeatMode(MusicRepeatMode.fromKey(settings.musicRepeatMode))
                    mc.setShuffleEnabled(settings.musicShuffleEnabled)
                    mc.setBackgroundPlayback(settings.musicBackgroundPlayback)
                }
            }
        }
    }

    fun syncSignedInAccount(displayName: String, email: String) {
        viewModelScope.launch {
            repository.syncParentAccountOnLogin(displayName, email)
        }
    }

    // --- SPEECH & CHILD COMMUNICATION ---

    fun speakText(text: String, forceSpeak: Boolean = true) {
        val state = uiState.value
        if (forceSpeak || state.settings.autoSpeakOnTap) {
            ttsManager.speak(text, state.activeLanguage)
        }
    }

    fun speakTalkyGreeting() {
        val state = uiState.value
        val greeting = TalkMateCatalog.talkyGreeting.get(state.activeLanguage)
        _session.update { it.copy(activeMessage = greeting) }
        ttsManager.speak(greeting, state.activeLanguage)
    }

    fun selectQuickResponse(type: String) {
        val lang = uiState.value.activeLanguage
        val text = when (type) {
            "YES" -> TalkMateCatalog.quickYes.get(lang)
            "NO" -> TalkMateCatalog.quickNo.get(lang)
            else -> TalkMateCatalog.quickNotSure.get(lang)
        }
        _session.update {
            it.copy(
                activeMessage = text,
                activeSubMessage = if (lang != AppLanguage.ENGLISH) {
                    when (type) {
                        "YES" -> "YES"
                        "NO" -> "NO"
                        else -> "NOT SURE"
                    }
                } else "",
                lastQuickResponse = type
            )
        }
        ttsManager.speak(text, lang)
    }

    fun onNeedCardTapped(card: CommunicationCardItem) {
        val state = uiState.value
        val lang = state.activeLanguage
        val spoken = card.spokenText.get(lang)
        val subtitle = if (lang != AppLanguage.ENGLISH && state.settings.showEnglishSubtitle) {
            card.spokenText.en
        } else ""

        _session.update { current ->
            val updatedQueue = (current.messageQueue + spoken).takeLast(6)
            current.copy(
                selectedCardId = card.id,
                activeMessage = spoken,
                activeSubMessage = subtitle,
                messageQueue = updatedQueue
            )
        }
        if (state.settings.autoSpeakOnTap) {
            runCatching { ttsManager.speak(spoken, lang) }
        }
        buzzerCoordinator.triggerForSymbol(
            symbolId = card.id,
            symbolLabel = card.label.en,
            categoryKey = card.category.key
        )
        triggerAutoSmsForSymbol(
            symbolId = card.id,
            symbolLabel = card.label.en,
            spokenEn = card.spokenText.en,
            categoryKey = card.category.key
        )
        recordRecentSymbol(card.id)
    }

    fun onRecentSymbolTapped(card: CommunicationCardItem) {
        val feeling = TalkMateCatalog.feelingsCards.firstOrNull { it.id == card.id }
        if (feeling != null) {
            onFeelingSelected(feeling)
            return
        }
        val help = TalkMateCatalog.helpCards.firstOrNull { it.id == card.id }
        if (help != null) {
            onHelpCardTapped(help)
            return
        }
        onNeedCardTapped(card)
    }

    private fun recordRecentSymbol(symbolId: String) {
        val cleanId = symbolId.trim()
        if (cleanId.isBlank()) return
        viewModelScope.launch {
            settingsMutex.withLock {
                val prev = repository.getParentSettingsSnapshot()
                val existing = prev.recentSymbolIdsCsv
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() && it != cleanId }
                val updatedCsv = (listOf(cleanId) + existing).take(12).joinToString(",")
                if (updatedCsv != prev.recentSymbolIdsCsv) {
                    repository.saveParentSettings(prev.copy(recentSymbolIdsCsv = updatedCsv))
                }
            }
        }
    }

    fun repeatActiveMessage() {
        val state = uiState.value
        val message = if (state.session.messageQueue.isNotEmpty()) {
            state.session.messageQueue.joinToString(" ")
        } else {
            state.session.activeMessage
        }
        if (message.isNotBlank()) {
            ttsManager.speak(message, state.activeLanguage)
        }
    }

    fun clearActiveMessage() {
        ttsManager.stop()
        _session.update {
            it.copy(
                activeMessage = "",
                activeSubMessage = "",
                messageQueue = emptyList(),
                selectedCardId = null,
                selectedFeeling = null,
                activeHelpCard = null,
                lastQuickResponse = null
            )
        }
    }

    fun onFeelingSelected(feeling: FeelingCardItem) {
        val state = uiState.value
        val lang = state.activeLanguage
        val spoken = feeling.spokenText.get(lang)
        val subtitle = if (lang != AppLanguage.ENGLISH && state.settings.showEnglishSubtitle) {
            feeling.spokenText.en
        } else ""
        _session.update {
            it.copy(
                selectedFeeling = feeling,
                activeMessage = spoken,
                activeSubMessage = subtitle,
                messageQueue = listOf(spoken)
            )
        }
        if (state.settings.autoSpeakOnTap) {
            runCatching { ttsManager.speak(spoken, lang) }
        }
        buzzerCoordinator.triggerForSymbol(
            symbolId = feeling.id,
            symbolLabel = feeling.label.en,
            categoryKey = ChildSymbolCategory.FEELINGS.key
        )
        triggerAutoSmsForSymbol(
            symbolId = feeling.id,
            symbolLabel = feeling.label.en,
            spokenEn = feeling.spokenText.en,
            categoryKey = ChildSymbolCategory.FEELINGS.key
        )
        recordRecentSymbol(feeling.id)
    }

    fun onHelpCardTapped(card: HelpCardItem) {
        val state = uiState.value
        val lang = state.activeLanguage
        val spoken = card.spokenText.get(lang)
        val subtitle = if (lang != AppLanguage.ENGLISH && state.settings.showEnglishSubtitle) {
            card.spokenText.en
        } else ""
        _session.update {
            it.copy(
                activeHelpCard = card,
                activeMessage = spoken,
                activeSubMessage = subtitle,
                messageQueue = listOf(spoken)
            )
        }
        runCatching { ttsManager.speak(spoken, lang) }
        buzzerCoordinator.triggerForSymbol(
            symbolId = card.id,
            symbolLabel = card.label.en,
            categoryKey = SymbolSmsMessageBuilder.CATEGORY_HELP
        )
        triggerAutoSmsForSymbol(
            symbolId = card.id,
            symbolLabel = card.label.en,
            spokenEn = card.spokenText.en,
            categoryKey = SymbolSmsMessageBuilder.CATEGORY_HELP
        )
        recordRecentSymbol(card.id)
    }

    fun setShowCaregiverCard(show: Boolean) {
        _session.update { it.copy(showCaregiverCard = show) }
    }

    fun onMyWorldCardTapped(card: MyWorldCardEntity) {
        val state = uiState.value
        val lang = state.activeLanguage
        val spoken = card.localizedSpoken(lang)
        val subtitle = if (lang != AppLanguage.ENGLISH && state.settings.showEnglishSubtitle) {
            card.spokenMessageEn
        } else ""
        _session.update { current ->
            val updatedQueue = (current.messageQueue + spoken).takeLast(5)
            current.copy(
                selectedCardId = "world_${card.id}",
                activeMessage = spoken,
                activeSubMessage = subtitle,
                messageQueue = updatedQueue
            )
        }
        if (state.settings.autoSpeakOnTap) {
            runCatching { ttsManager.speak(spoken, lang) }
        }
        buzzerCoordinator.triggerForSymbol(
            symbolId = "world_${card.id}",
            symbolLabel = card.title,
            categoryKey = SymbolSmsMessageBuilder.CATEGORY_MY_WORLD
        )
        triggerAutoSmsForSymbol(
            symbolId = "world_${card.id}",
            symbolLabel = card.title,
            spokenEn = card.spokenMessageEn,
            categoryKey = SymbolSmsMessageBuilder.CATEGORY_MY_WORLD
        )
    }

    // --- BUILD MY SENTENCE ---

    fun appendSentenceWord(word: SentenceWordItem) {
        val state = uiState.value
        val lang = state.activeLanguage
        val wordText = word.word.get(lang)
        _session.update { current ->
            val updated = current.sentenceTokens + word
            current.copy(
                sentenceTokens = updated,
                activeMessage = updated.joinToString(" ") { it.word.get(lang) }
            )
        }
        if (state.settings.autoSpeakOnTap) {
            ttsManager.speak(wordText, lang)
        }
    }

    fun removeLastSentenceWord() {
        val lang = uiState.value.activeLanguage
        _session.update { current ->
            if (current.sentenceTokens.isEmpty()) current
            else {
                val updated = current.sentenceTokens.dropLast(1)
                current.copy(
                    sentenceTokens = updated,
                    activeMessage = updated.joinToString(" ") { it.word.get(lang) }
                )
            }
        }
    }

    fun clearSentenceBuilder() {
        ttsManager.stop()
        _session.update { it.copy(sentenceTokens = emptyList(), activeMessage = "") }
    }

    fun speakConstructedSentence() {
        val state = uiState.value
        val lang = state.activeLanguage
        val fullSentence = state.session.sentenceTokens.joinToString(" ") { it.word.get(lang) }
        if (fullSentence.isNotBlank()) {
            _session.update { it.copy(activeMessage = fullSentence) }
            ttsManager.speak(fullSentence, lang)
        }
    }

    fun saveCurrentSentenceAsFavorite() {
        val state = uiState.value
        val lang = state.activeLanguage
        val fullSentence = state.session.sentenceTokens.joinToString(" ") { it.word.get(lang) }
        if (fullSentence.isBlank()) return
        viewModelScope.launch {
            repository.saveFavoriteSentence(fullSentence, lang.code)
            showFeedback("Saved to Favourite Sentences!")
        }
    }

    fun speakFavoriteSentence(sentence: FavoriteSentenceEntity) {
        val lang = AppLanguage.fromCode(sentence.languageCode)
        _session.update { it.copy(activeMessage = sentence.sentenceText) }
        ttsManager.speak(sentence.sentenceText, lang)
    }

    fun deleteFavoriteSentence(id: Int) {
        viewModelScope.launch { repository.deleteFavoriteSentence(id) }
    }

    // --- DAILY ROUTINE & CHANGE ALERTS ---

    fun onRoutineCardTapped(activity: RoutineActivityEntity) {
        val state = uiState.value
        val lang = state.activeLanguage
        val title = activity.localizedTitle(lang)
        val spoken = "$title — ${activity.timeLabel}"
        _session.update { it.copy(activeMessage = spoken) }
        if (state.settings.autoSpeakOnTap) {
            ttsManager.speak(spoken, lang)
        }
    }

    fun toggleRoutineCompleted(activity: RoutineActivityEntity) {
        viewModelScope.launch {
            repository.toggleRoutineCompleted(activity.id, !activity.isCompleted)
        }
    }

    fun resetTodayRoutine() {
        viewModelScope.launch {
            repository.resetTodayRoutine()
            showFeedback("Today's routine progress reset.")
        }
    }

    fun openChangeAlert(alert: ChangeAlertEntity?) {
        _session.update { it.copy(inspectingChangeAlert = alert) }
        if (alert != null) {
            val spoken = "${alert.title}. Instead of ${alert.usualActivity}, today we will do ${alert.newActivity}. ${alert.reassuranceMessage}"
            ttsManager.speak(spoken, uiState.value.activeLanguage)
        }
    }

    // --- CONTEXT & LANGUAGE ---

    fun setContext(context: CommunicationContext) {
        viewModelScope.launch {
            repository.saveParentSettings(uiState.value.settings.copy(activeContextKey = context.key))
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.saveParentSettings(uiState.value.settings.copy(languageCode = language.code))
        }
    }

    // --- PARENT PROFILE & SETTINGS ---

    fun verifyPin(enteredPin: String): Boolean {
        val settings = uiState.value.settings
        return !settings.pinEnabled || enteredPin == settings.parentPin
    }

    fun saveChildProfile(profile: ChildProfileEntity) {
        viewModelScope.launch {
            val savedId = repository.saveChildProfile(profile)
            if (profile.id == 0) {
                repository.switchActiveChild(savedId)
            }
            showFeedback("Child profile saved & synced.")
        }
    }

    fun switchActiveChild(childId: Int) {
        viewModelScope.launch {
            repository.switchActiveChild(childId)
            showFeedback("Switched active child profile.")
        }
    }

    fun deleteChildProfile(childId: Int) {
        viewModelScope.launch {
            repository.deleteChildProfile(childId)
            showFeedback("Child profile removed.")
        }
    }

    fun updateParentSettings(transform: (ParentSettingsEntity) -> ParentSettingsEntity) {
        viewModelScope.launch {
            settingsMutex.withLock {
                val prev = repository.getParentSettingsSnapshot()
                val updated = transform(prev)
                repository.saveParentSettings(updated)
                if (prev.hardwareQuietModeEnabled != updated.hardwareQuietModeEnabled ||
                    prev.buzzerEnabled != updated.buzzerEnabled ||
                    prev.ledYellowEnabled != updated.ledYellowEnabled ||
                    prev.ledGreenEnabled != updated.ledGreenEnabled ||
                    prev.ledBlueEnabled != updated.ledBlueEnabled ||
                    prev.ledRedEnabled != updated.ledRedEnabled
                ) {
                    buzzerCoordinator.syncConfigToConnectedEsp32(updated)
                }
            }
        }
    }

    fun testVoice() {
        val lang = uiState.value.activeLanguage
        ttsManager.speak(TalkMateCatalog.talkyGreeting.get(lang), lang)
    }

    // --- ELEVENLABS API CENTRE ---

    fun updateElevenLabsSessionKey(key: String) {
        _elevenLabsState.update { it.copy(sessionApiKey = key) }
        val s = uiState.value.settings
        ttsManager.updateElevenLabsConfig(
            ElevenLabsVoiceConfig(
                enabled = s.elevenLabsEnabled,
                backendProxyUrl = s.elevenLabsBackendUrl,
                sessionApiKey = key,
                voiceId = s.elevenLabsVoiceId,
                voiceName = s.elevenLabsVoiceName,
                speed = s.elevenLabsSpeed,
                stability = s.elevenLabsStability,
                similarity = s.elevenLabsSimilarity
            )
        )
    }

    fun testElevenLabsConnection() {
        val client = elevenLabsClient ?: return
        val settings = uiState.value.settings
        val key = _elevenLabsState.value.sessionApiKey
        viewModelScope.launch {
            _elevenLabsState.update { it.copy(isTesting = true, statusMessage = "Testing ElevenLabs connection…") }
            val result = client.testConnectionAndLoadVoices(settings.elevenLabsBackendUrl, key)
            _elevenLabsState.update {
                it.copy(
                    isTesting = false,
                    isConnected = result.success,
                    statusMessage = result.statusMessage,
                    voices = if (result.voices.isNotEmpty()) result.voices else it.voices,
                    characterCount = result.characterCount,
                    characterLimit = result.characterLimit
                )
            }
            showFeedback(result.statusMessage)
        }
    }

    fun selectElevenLabsVoice(voice: ElevenLabsVoiceOption) {
        updateParentSettings {
            it.copy(elevenLabsVoiceId = voice.voiceId, elevenLabsVoiceName = voice.name)
        }
    }

    // --- EMERGENCY CONTACTS & AUTOMATIC SYMBOL SMS ---

    fun saveEmergencyContact(contact: EmergencyContactEntity) {
        viewModelScope.launch {
            val validFormat = SmsBackendClient.isValidPhoneFormat(contact.countryCode, contact.phoneNumber)
            val savedVerified = if (contact.verified && validFormat) true else validFormat
            repository.saveEmergencyContact(contact.copy(verified = savedVerified))
            showFeedback(if (validFormat) "Emergency contact saved." else "Contact saved (check phone format).")
        }
    }

    fun verifyEmergencyContact(contact: EmergencyContactEntity) {
        viewModelScope.launch {
            val settings = uiState.value.settings
            val token = authRepository?.getIdToken()
            val result = smsBackendClient.verifyPhoneNumber(
                backendUrl = settings.smsBackendUrl,
                firebaseIdToken = token,
                countryCode = contact.countryCode,
                phoneNumber = contact.phoneNumber
            )
            repository.saveEmergencyContact(contact.copy(verified = result.verified))
            showFeedback(result.message)
        }
    }

    fun toggleContactAutoSms(contact: EmergencyContactEntity, receiveAutoSms: Boolean) {
        viewModelScope.launch {
            repository.saveEmergencyContact(contact.copy(receiveAutoSms = receiveAutoSms))
            showFeedback(
                if (receiveAutoSms) "${contact.name} enabled for symbol alerts."
                else "${contact.name} paused from symbol alerts."
            )
        }
    }

    fun deleteEmergencyContact(id: Int) {
        viewModelScope.launch {
            repository.deleteEmergencyContact(id)
            showFeedback("Emergency contact removed.")
        }
    }

    fun toggleSymbolAutoSms(symbol: ConfigurableSmsSymbol, enabled: Boolean) {
        viewModelScope.launch {
            val existing = uiState.value.symbolSmsRuleFor(symbol.symbolId)
            repository.saveSymbolSmsRule(
                SymbolSmsRuleEntity(
                    symbolId = symbol.symbolId,
                    symbolLabel = symbol.label,
                    categoryKey = symbol.categoryKey,
                    enabled = enabled,
                    customMessage = existing?.customMessage.orEmpty()
                )
            )
        }
    }

    fun updateSymbolCustomMessage(symbol: ConfigurableSmsSymbol, customMessage: String) {
        viewModelScope.launch {
            val existing = uiState.value.symbolSmsRuleFor(symbol.symbolId)
            val currentEnabled = existing?.enabled ?: symbol.defaultEnabled
            repository.saveSymbolSmsRule(
                SymbolSmsRuleEntity(
                    symbolId = symbol.symbolId,
                    symbolLabel = symbol.label,
                    categoryKey = symbol.categoryKey,
                    enabled = currentEnabled,
                    customMessage = customMessage.trim().take(450)
                )
            )
            showFeedback("Custom SMS message saved for ${symbol.label}.")
        }
    }

    fun toggleCategoryAutoSms(categoryKey: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.saveCategorySmsRule(
                CategorySmsRuleEntity(categoryKey = categoryKey, enabled = enabled)
            )
            val title = SymbolSmsMessageBuilder.categoryTitle(categoryKey)
            showFeedback("$title automatic SMS ${if (enabled) "enabled" else "paused"}.")
        }
    }

    fun dismissAutoSmsBanner() {
        _session.update { it.copy(autoSmsBanner = null) }
    }

    private fun triggerAutoSmsForSymbol(
        symbolId: String,
        symbolLabel: String,
        spokenEn: String,
        categoryKey: String
    ) {
        val state = uiState.value
        if (!state.settings.autoSmsOnSymbolTapEnabled) return
        if (!state.isCategoryAutoSmsEnabled(categoryKey)) return
        if (!state.isSymbolIndividuallyEnabled(symbolId)) return

        val now = clockMs()
        val cooldownMs = state.settings.autoSmsCooldownSeconds.coerceIn(5, 300) * 1000L
        val lastAt = lastSymbolSmsDispatchMs[symbolId]
        if (lastAt != null && (now - lastAt) < cooldownMs) {
            _session.update {
                it.copy(
                    autoSmsBanner = AutoSmsChildBanner(
                        symbolId = symbolId,
                        symbolLabel = symbolLabel,
                        status = AutoSmsBannerStatus.COOLDOWN,
                        messageText = "Already notified just now",
                        timestampMs = now
                    )
                )
            }
            return
        }
        lastSymbolSmsDispatchMs[symbolId] = now

        val baseMessage = state.resolvedSymbolSmsMessage(symbolId, symbolLabel, spokenEn)
        viewModelScope.launch {
            val settings = uiState.value.settings
            val childName = uiState.value.profile.name
            val location = if (settings.smsIncludeLocation) locationHelper?.getApproximateLocationLabel() else null
            val composed = if (!location.isNullOrBlank()) "$baseMessage\n$location" else baseMessage

            val contacts = uiState.value.emergencyContacts.ifEmpty { repository.getEmergencyContactsOnce() }
            val recipients = contacts.filter { it.verified && it.receiveAutoSms }

            if (recipients.isEmpty()) {
                repository.recordSmsLog(
                    SmsLogEntity(
                        contactName = "Auto-SMS Setup",
                        phoneNumber = "Not verified",
                        message = composed,
                        deliveryStatus = SmsDeliveryStatus.FAILED.key,
                        providerResponse = "No verified recipient selected for automatic symbol SMS.",
                        symbolId = symbolId,
                        symbolLabel = symbolLabel,
                        autoTriggered = true,
                        emergency = false
                    )
                )
                _session.update {
                    it.copy(
                        autoSmsBanner = AutoSmsChildBanner(
                            symbolId = symbolId,
                            symbolLabel = symbolLabel,
                            status = AutoSmsBannerStatus.SETUP_REQUIRED,
                            messageText = "Ask parent to add a verified phone",
                            timestampMs = clockMs()
                        )
                    )
                }
                return@launch
            }

            if (settings.smsBackendUrl.isBlank() || !ElevenLabsClient.isValidEndpointUrl(settings.smsBackendUrl)) {
                val primaryTarget = recipients.first()
                repository.recordSmsLog(
                    SmsLogEntity(
                        contactName = primaryTarget.name,
                        phoneNumber = primaryTarget.fullPhoneNumber,
                        message = composed,
                        deliveryStatus = SmsDeliveryStatus.FAILED.key,
                        providerResponse = "SMS gateway HTTPS webhook URL not configured in Parent Mode.",
                        symbolId = symbolId,
                        symbolLabel = symbolLabel,
                        autoTriggered = true,
                        emergency = false
                    )
                )
                _session.update {
                    it.copy(
                        autoSmsBanner = AutoSmsChildBanner(
                            symbolId = symbolId,
                            symbolLabel = symbolLabel,
                            status = AutoSmsBannerStatus.SETUP_REQUIRED,
                            messageText = "Parent SMS gateway needs setup",
                            timestampMs = clockMs()
                        )
                    )
                }
                return@launch
            }

            _session.update {
                it.copy(
                    autoSmsBanner = AutoSmsChildBanner(
                        symbolId = symbolId,
                        symbolLabel = symbolLabel,
                        status = AutoSmsBannerStatus.SENDING,
                        messageText = "Sending note to ${recipients.first().name}…",
                        timestampMs = clockMs()
                    )
                )
            }

            val idToken = authRepository?.getIdToken()
            val succeededContacts = mutableListOf<String>()
            var lastFailureReason = ""
            for (recipient in recipients) {
                val res = smsBackendClient.sendSmsNotification(
                    backendUrl = settings.smsBackendUrl,
                    firebaseIdToken = idToken,
                    contactName = recipient.name,
                    countryCode = recipient.countryCode,
                    phoneNumber = recipient.phoneNumber,
                    message = composed,
                    isEmergency = false,
                    childName = childName,
                    locationSummary = location,
                    symbolId = symbolId,
                    symbolLabel = symbolLabel
                )
                repository.recordSmsLog(
                    SmsLogEntity(
                        contactName = recipient.name,
                        phoneNumber = recipient.fullPhoneNumber,
                        message = composed,
                        deliveryStatus = res.status.key,
                        providerResponse = res.providerResponse,
                        providerMessageId = res.providerMessageId,
                        symbolId = symbolId,
                        symbolLabel = symbolLabel,
                        autoTriggered = true,
                        emergency = false
                    )
                )
                if (res.status != SmsDeliveryStatus.FAILED) {
                    succeededContacts += recipient.name
                } else {
                    lastFailureReason = res.providerResponse
                }
            }

            val banner = if (succeededContacts.isNotEmpty()) {
                val summaryNames = when {
                    succeededContacts.size == 1 -> succeededContacts.first()
                    succeededContacts.size == 2 -> "${succeededContacts[0]} & ${succeededContacts[1]}"
                    else -> "${succeededContacts[0]} +${succeededContacts.size - 1}"
                }
                AutoSmsChildBanner(
                    symbolId = symbolId,
                    symbolLabel = symbolLabel,
                    status = AutoSmsBannerStatus.SENT,
                    messageText = "Sent to $summaryNames",
                    timestampMs = clockMs()
                )
            } else {
                AutoSmsChildBanner(
                    symbolId = symbolId,
                    symbolLabel = symbolLabel,
                    status = AutoSmsBannerStatus.FAILED,
                    messageText = if (lastFailureReason.contains("429")) "Busy right now — try shortly" else "Could not send note",
                    timestampMs = clockMs()
                )
            }
            _session.update { it.copy(autoSmsBanner = banner) }
        }
    }

    fun sendSmsNotification(
        contact: EmergencyContactEntity,
        message: String,
        isEmergency: Boolean
    ) {
        viewModelScope.launch {
            val settings = uiState.value.settings
            val childName = uiState.value.profile.name
            val location = if (settings.smsIncludeLocation || (isEmergency && settings.sosShareLocation)) {
                locationHelper?.getApproximateLocationLabel()
            } else null
            val composed = if (!location.isNullOrBlank()) "$message\n$location" else message
            val idToken = authRepository?.getIdToken()

            val result = smsBackendClient.sendSmsNotification(
                backendUrl = settings.smsBackendUrl,
                firebaseIdToken = idToken,
                contactName = contact.name,
                countryCode = contact.countryCode,
                phoneNumber = contact.phoneNumber,
                message = composed,
                isEmergency = isEmergency,
                childName = childName,
                locationSummary = location
            )

            repository.recordSmsLog(
                SmsLogEntity(
                    contactName = contact.name,
                    phoneNumber = contact.fullPhoneNumber,
                    message = composed,
                    deliveryStatus = result.status.key,
                    providerResponse = result.providerResponse,
                    providerMessageId = result.providerMessageId,
                    emergency = isEmergency
                )
            )
            val feedbackText = when (result.status) {
                SmsDeliveryStatus.DELIVERED -> "SMS delivered to ${contact.name}."
                SmsDeliveryStatus.SENT -> "SMS accepted by gateway for ${contact.name}."
                SmsDeliveryStatus.PENDING -> "SMS queued for ${contact.name}."
                SmsDeliveryStatus.FAILED -> "SMS failed: ${result.providerResponse}"
            }
            showFeedback(feedbackText)
        }
    }

    // --- SOS EMERGENCY FEATURE ---

    fun startSosCountdown() {
        val countdown = uiState.value.settings.sosCountdownSeconds.coerceIn(3, 15)
        sosCountdownJob?.cancel()
        _sosState.value = SosSessionState(
            isCountdownActive = true,
            secondsRemaining = countdown,
            isSending = false
        )
        sosCountdownJob = viewModelScope.launch {
            var remaining = countdown
            while (remaining > 0) {
                delay(1000L)
                remaining--
                _sosState.update { it.copy(secondsRemaining = remaining) }
            }
            fireSosAlertNow()
        }
    }

    fun cancelSosCountdown() {
        sosCountdownJob?.cancel()
        sosCountdownJob = null
        _sosState.update { it.copy(isCountdownActive = false, isSending = false, lastOutcome = "SOS cancelled safely.") }
    }

    fun fireSosAlertNow() {
        sosCountdownJob?.cancel()
        sosCountdownJob = null
        buzzerCoordinator.triggerSosHardwareAlert()
        viewModelScope.launch {
            val state = uiState.value
            val contacts = repository.getEmergencyContactsOnce()
            val targetContacts = contacts.filter { it.primaryContact }.ifEmpty { contacts.take(1) }
            _sosState.update { it.copy(isCountdownActive = false, isSending = true) }

            if (targetContacts.isEmpty()) {
                _sosState.update {
                    it.copy(
                        isSending = false,
                        lastOutcome = "No emergency contacts configured. Please add a contact in Emergency Contacts or use the Call button."
                    )
                }
                return@launch
            }

            val baseMsg = state.settings.sosDefaultMessage.ifBlank {
                "Emergency alert: Your child needs assistance. Please contact the parent immediately."
            }
            val location = if (state.settings.sosShareLocation) locationHelper?.getApproximateLocationLabel() else null
            val finalMsg = if (!location.isNullOrBlank()) "$baseMsg\n$location" else baseMsg
            val token = authRepository?.getIdToken()

            var sentCount = 0
            var lastNote = ""
            for (contact in targetContacts) {
                val res = smsBackendClient.sendSmsNotification(
                    backendUrl = state.settings.smsBackendUrl,
                    firebaseIdToken = token,
                    contactName = contact.name,
                    countryCode = contact.countryCode,
                    phoneNumber = contact.phoneNumber,
                    message = finalMsg,
                    isEmergency = true,
                    childName = state.profile.name,
                    locationSummary = location
                )
                repository.recordSmsLog(
                    SmsLogEntity(
                        contactName = contact.name,
                        phoneNumber = contact.fullPhoneNumber,
                        message = finalMsg,
                        deliveryStatus = res.status.key,
                        providerResponse = res.providerResponse,
                        providerMessageId = res.providerMessageId,
                        emergency = true
                    )
                )
                if (res.status != SmsDeliveryStatus.FAILED) sentCount++
                lastNote = res.providerResponse
            }

            val outcome = if (sentCount > 0) {
                "SOS sent to $sentCount contact(s) via configured SMS gateway."
            } else {
                "Gateway status: $lastNote Use 'Open SMS App' or 'Call Caregiver' below."
            }
            _sosState.update { it.copy(isSending = false, lastOutcome = outcome) }
            showFeedback(outcome)
        }
    }

    fun dismissSosOutcome() {
        _sosState.update { it.copy(lastOutcome = null) }
    }

    // --- ROOM SOUND MONITOR ---

    fun startSoundMonitor() {
        val engine = soundMonitorEngine ?: return
        engine.startMonitoring { detected ->
            viewModelScope.launch {
                repository.recordSoundAlert(
                    SoundAlertEntity(
                        alertType = detected.alertType,
                        decibelLevel = detected.decibelLevel,
                        thresholdDb = detected.thresholdDb,
                        summary = detected.summary
                    )
                )
            }
        }
    }

    fun stopSoundMonitor() {
        soundMonitorEngine?.stopMonitoring()
    }

    fun clearSoundAlerts() {
        viewModelScope.launch {
            repository.clearSoundAlertHistory()
            showFeedback("Sound alert history cleared.")
        }
    }

    // --- EXTERNAL BLUETOOTH BUZZER ---

    fun buzzerRequiredPermissions(): Array<String> =
        buzzerController?.requiredPermissions() ?: emptyArray()

    fun refreshBuzzerEnvironment() {
        buzzerController?.refreshEnvironmentStatus()
    }

    fun onBuzzerPermissionsResult(granted: Boolean) {
        buzzerController?.onPermissionsResult(granted)
    }

    fun startBuzzerScan() {
        buzzerController?.startScan()
    }

    fun stopBuzzerScan() {
        buzzerController?.stopScan()
    }

    fun pairBuzzerDevice(address: String) {
        buzzerController?.pairDevice(address)
    }

    fun connectBuzzerDevice(address: String, displayNameHint: String = "") {
        buzzerController?.connect(address, displayNameHint)
    }

    fun reconnectLastBuzzer() {
        val settings = uiState.value.settings
        buzzerController?.reconnectLast(
            savedAddress = settings.buzzerDeviceAddress,
            savedName = settings.buzzerDeviceName,
            savedLastConnectedAt = settings.buzzerLastConnectedAt
        )
    }

    fun disconnectBuzzer() {
        buzzerController?.disconnect()
    }

    fun refreshBuzzerBattery() {
        buzzerController?.refreshBatteryLevel()
    }

    fun refreshBuzzerSignalStrength() {
        buzzerCoordinator.refreshSignalStrength()
    }

    fun testBuzzerAlert() {
        buzzerCoordinator.testBuzzerAlert()
    }

    fun testHardwareLed(color: HardwareLedColor) {
        buzzerCoordinator.testLed(color)
    }

    fun testAllHardware() {
        buzzerCoordinator.testAllHardware()
    }

    fun stopHardwareBuzzer() {
        buzzerCoordinator.stopHardwareBuzzer()
    }

    fun allHardwareOff() {
        buzzerCoordinator.allHardwareOff()
    }

    fun sendCustomHardwareTestAlert(symbolLabel: String, ledColor: HardwareLedColor, includeBuzzer: Boolean) {
        buzzerCoordinator.sendCustomTestAlert(symbolLabel, ledColor, includeBuzzer)
    }

    fun requestHardwareStatus() {
        buzzerCoordinator.requestHardwareStatus()
    }

    fun pingHardware() {
        buzzerCoordinator.pingHardware()
    }

    fun toggleCategoryBuzzer(categoryKey: String, enabled: Boolean) {
        buzzerCoordinator.toggleCategoryRule(categoryKey, enabled)
    }

    fun toggleSymbolBuzzer(symbol: ConfigurableSmsSymbol, enabled: Boolean) {
        buzzerCoordinator.toggleSymbolRule(symbol, enabled)
    }

    fun updateSymbolBuzzerPattern(symbol: ConfigurableSmsSymbol, patternKey: String) {
        buzzerCoordinator.updateSymbolPatternOverride(symbol, patternKey)
    }

    fun updateSymbolLedOverride(symbol: ConfigurableSmsSymbol, ledKey: String) {
        buzzerCoordinator.updateSymbolLedOverride(symbol, ledKey)
    }

    fun updateSymbolBuzzerMode(symbol: ConfigurableSmsSymbol, mode: String) {
        buzzerCoordinator.updateSymbolBuzzerMode(symbol, mode)
    }

    fun updateSymbolTargetDevice(symbol: ConfigurableSmsSymbol, targetAddress: String) {
        buzzerCoordinator.updateSymbolTargetDevice(symbol, targetAddress)
    }

    fun clearBuzzerHistory() {
        buzzerCoordinator.clearHistory()
    }

    fun dismissAutoBuzzerBanner() {
        _session.update { it.copy(autoBuzzerBanner = null) }
    }

    // --- EXTERNAL DEVICES DASHBOARD ---

    fun refreshExternalDevices() {
        devicesCoordinator.refreshDevices()
    }

    fun connectOrPairExternalDevice(device: ExternalDeviceUiModel) {
        devicesCoordinator.connectOrPairDevice(device)
    }

    fun setPreferredExternalTarget(address: String, displayName: String) {
        devicesCoordinator.setPreferredTarget(address, displayName)
    }

    fun clearPreferredExternalTarget() {
        devicesCoordinator.clearPreferredTarget()
    }

    fun removeSavedExternalDevice(address: String, displayName: String) {
        devicesCoordinator.removeSavedDevice(address, displayName)
    }

    // --- TALKMATE MUSIC CENTRE ---

    fun playMusicTrack(track: MusicTrackEntity, queue: List<MusicTrackEntity> = uiState.value.musicTracks) {
        musicCoordinator.playTrack(track, queue)
    }

    fun toggleMusicPlayPause() {
        musicCoordinator.togglePlayPause()
    }

    fun pauseMusic() {
        musicCoordinator.pause()
    }

    fun stopMusic() {
        musicCoordinator.stop()
    }

    fun playNextMusicTrack() {
        musicCoordinator.nextTrack()
    }

    fun playPreviousMusicTrack() {
        musicCoordinator.previousTrack()
    }

    fun seekMusicTo(positionMs: Long) {
        musicCoordinator.seekTo(positionMs)
    }

    fun setMusicVolume(volume: Float) {
        musicCoordinator.setVolume(volume)
    }

    fun cycleMusicRepeatMode() {
        musicCoordinator.cycleRepeatMode()
    }

    fun toggleMusicShuffle() {
        musicCoordinator.toggleShuffle()
    }

    fun setMusicSleepTimer(minutes: Int) {
        musicCoordinator.setSleepTimer(minutes)
    }

    fun setMusicBackgroundPlayback(enabled: Boolean) {
        musicCoordinator.setBackgroundPlayback(enabled)
    }

    fun toggleMusicFavorite(track: MusicTrackEntity) {
        musicCoordinator.toggleFavorite(track)
    }

    fun updateMusicTrackCategory(track: MusicTrackEntity, categoryKey: String) {
        musicCoordinator.updateTrackCategory(track, categoryKey)
    }

    fun importMusicAudioUris(uris: List<Uri>, categoryKey: String = "IMPORTED_AUDIO") {
        musicCoordinator.importAudioUris(uris, categoryKey)
    }

    fun removeImportedMusicTrack(track: MusicTrackEntity) {
        musicCoordinator.removeImportedTrack(track)
    }

    fun saveMusicPlaylist(playlist: MusicPlaylistEntity) {
        musicCoordinator.savePlaylist(playlist)
    }

    fun deleteMusicPlaylist(playlistId: Int) {
        musicCoordinator.deletePlaylist(playlistId)
    }

    fun addTrackToMusicPlaylist(trackId: String, playlist: MusicPlaylistEntity) {
        musicCoordinator.addTrackToPlaylist(trackId, playlist)
    }

    fun removeTrackFromMusicPlaylist(trackId: String, playlist: MusicPlaylistEntity) {
        musicCoordinator.removeTrackFromPlaylist(trackId, playlist)
    }

    // --- GAMES FAVORITES & SPOTIFY PARENT LINKS ---

    fun toggleFavoriteGame(gameId: String) {
        val clean = gameId.trim()
        if (clean.isBlank()) return
        updateParentSettings { settings ->
            val current = settings.favoriteGameIdsCsv
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toMutableSet()
            if (clean in current) current.remove(clean) else current.add(clean)
            settings.copy(favoriteGameIdsCsv = current.joinToString(","))
        }
    }

    fun addApprovedSpotifyLink(
        title: String,
        subtitle: String,
        rawUrl: String,
        categoryKey: String
    ): Boolean = musicCoordinator.addApprovedSpotifyLink(title, subtitle, rawUrl, categoryKey)

    fun toggleSpotifyFavorite(link: SpotifyLinkEntity) {
        musicCoordinator.toggleSpotifyFavorite(link)
    }

    fun markSpotifyPlayed(link: SpotifyLinkEntity) {
        musicCoordinator.markSpotifyPlayed(link)
    }

    fun deleteSpotifyLink(linkId: String) {
        musicCoordinator.deleteSpotifyLink(linkId)
    }

    // --- SURVEYS, FEEDBACK, GUIDE VIDEOS ---

    fun submitSurvey(spec: SurveySpec, rating: Int, choice: String, writtenNotes: String) {
        viewModelScope.launch {
            val res = repository.submitSurvey(
                SurveySubmissionEntity(
                    surveyId = spec.id,
                    surveyTitle = spec.title,
                    rating = rating.coerceIn(1, 5),
                    multipleChoiceAnswer = choice,
                    writtenFeedback = writtenNotes.trim()
                )
            )
            showFeedback(
                if (res.isSuccess) "Thank you! '${spec.title}' submitted."
                else "Saved locally; cloud sync pending (${res.exceptionOrNull()?.message})."
            )
        }
    }

    fun submitFeedback(category: String, description: String, attachmentUri: Uri?, attachmentName: String) {
        if (description.trim().length < 3) {
            showFeedback("Please enter at least a few words describing your feedback.")
            return
        }
        viewModelScope.launch {
            val savedPath = if (attachmentUri != null) {
                repository.savePhotoLocally(attachmentUri).getOrNull()
            } else null
            val res = repository.submitFeedback(
                FeedbackItemEntity(
                    category = category,
                    description = description.trim(),
                    attachmentName = attachmentName.ifBlank { if (savedPath != null) "attached_photo.jpg" else "" },
                    attachmentPath = savedPath,
                    status = "SUBMITTED"
                )
            )
            showFeedback(
                if (res.isSuccess) "Feedback submitted. Thank you for helping improve TalkMate!"
                else "Saved locally; cloud sync pending."
            )
        }
    }

    fun saveGuideVideoAttachment(topicId: String, uriOrUrl: String, isLocal: Boolean) {
        viewModelScope.launch {
            repository.saveGuideVideoAttachment(topicId, uriOrUrl, isLocal)
            showFeedback("Guide video source linked.")
        }
    }

    fun clearGuideVideoAttachment(topicId: String) {
        viewModelScope.launch {
            repository.clearGuideVideoAttachment(topicId)
            showFeedback("Guide video link removed.")
        }
    }

    // --- EXISTING ROUTINE / VOCAB / MY WORLD / RESET ACTIONS ---

    fun saveRoutineActivity(activity: RoutineActivityEntity) {
        viewModelScope.launch {
            if (activity.id == 0) {
                val nextOrder = (uiState.value.routines.maxOfOrNull { it.sortOrder } ?: -1) + 1
                repository.addRoutineActivity(activity.copy(sortOrder = nextOrder))
                showFeedback("Routine activity added.")
            } else {
                repository.updateRoutineActivity(activity)
                showFeedback("Routine activity updated.")
            }
        }
    }

    fun deleteRoutineActivity(id: Int) {
        viewModelScope.launch {
            repository.deleteRoutineActivity(id)
            showFeedback("Routine activity deleted.")
        }
    }

    fun saveChangeAlert(alert: ChangeAlertEntity) {
        viewModelScope.launch {
            if (alert.id == 0) {
                repository.addChangeAlert(alert)
                showFeedback("Change Alert created.")
            } else {
                repository.updateChangeAlert(alert)
                showFeedback("Change Alert updated.")
            }
        }
    }

    fun toggleChangeAlertActive(alert: ChangeAlertEntity) {
        viewModelScope.launch { repository.setChangeAlertActive(alert.id, !alert.isActive) }
    }

    fun deleteChangeAlert(id: Int) {
        viewModelScope.launch {
            repository.deleteChangeAlert(id)
            showFeedback("Change Alert removed.")
        }
    }

    fun saveCustomVocab(item: CustomVocabEntity) {
        viewModelScope.launch {
            if (item.id == 0) {
                repository.addCustomVocab(item)
                showFeedback("Custom symbol saved.")
            } else {
                repository.updateCustomVocab(item)
                showFeedback("Custom symbol updated.")
            }
        }
    }

    fun deleteCustomVocab(id: Int) {
        viewModelScope.launch {
            repository.deleteCustomVocab(id)
            showFeedback("Custom symbol deleted.")
        }
    }

    fun uploadPhotoAndSaveMyWorldCard(
        existingId: Int = 0,
        existingPhotoPath: String? = null,
        selectedUri: Uri?,
        title: String,
        spokenEn: String,
        spokenTe: String,
        spokenHi: String,
        categoryKey: String,
        iconKey: String,
        accentPresetKey: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val finalPath = if (selectedUri != null) {
                val result = repository.savePhotoLocally(selectedUri)
                if (result.isFailure) {
                    showFeedback("Could not save selected photo. Please try another image.")
                    onComplete(false)
                    return@launch
                }
                result.getOrNull()
            } else existingPhotoPath

            val entity = MyWorldCardEntity(
                id = existingId,
                title = title.trim(),
                spokenMessageEn = spokenEn.trim().ifBlank { title.trim() },
                spokenMessageTe = spokenTe.trim(),
                spokenMessageHi = spokenHi.trim(),
                categoryKey = categoryKey,
                photoPath = finalPath,
                iconKey = iconKey,
                accentPresetKey = accentPresetKey
            )
            if (existingId == 0) {
                repository.addMyWorldCard(entity)
                showFeedback("My World photo card added!")
            } else {
                repository.updateMyWorldCard(entity)
                showFeedback("My World photo card updated!")
            }
            onComplete(true)
        }
    }

    fun deleteMyWorldCard(card: MyWorldCardEntity) {
        viewModelScope.launch {
            repository.deleteMyWorldCard(card)
            showFeedback("Photo card removed.")
        }
    }

    fun deleteAllPersonalPhotos() {
        viewModelScope.launch {
            repository.deleteAllMyWorldPhotos()
            showFeedback("All personal photos removed from device.")
        }
    }

    fun resetAllToDefaults() {
        viewModelScope.launch {
            repository.resetAllToDefaults()
            clearActiveMessage()
            showFeedback("TalkMate reset to default settings.")
        }
    }

    fun buildShareablePassportText(): String {
        val p = uiState.value.profile
        val s = uiState.value.settings
        return buildString {
            appendLine("=== TALKMATE COMMUNICATION PASSPORT ===")
            appendLine("Name: ${p.name}" + if (p.nickname.isNotBlank()) " (${p.nickname})" else "")
            if (p.age.isNotBlank()) appendLine("Age: ${p.age}")
            appendLine("Preferred Language: ${s.language.displayName} (${s.language.nativeName})")
            appendLine()
            appendLine("How I Communicate:")
            appendLine(p.communicationStyle.ifBlank { "Uses TalkMate picture cards and YES/NO buttons." })
            appendLine()
            appendLine("What Helps Me Feel Comfortable:")
            appendLine(p.sensoryComforts.ifBlank { "Calm voice, patience, and visual support." })
            appendLine()
            appendLine("Things That Can Feel Difficult / Triggers:")
            appendLine(p.dislikesTriggers.ifBlank { "Sudden loud noises or unexpected changes." })
            appendLine()
            appendLine("Best Ways to Support Me:")
            appendLine(p.bestWaysToHelp.ifBlank { "Give me extra time to respond using TalkMate." })
            if (s.schoolTeacherNotes.isNotBlank()) {
                appendLine()
                appendLine("School & Classroom Notes:")
                appendLine(s.schoolTeacherNotes)
            }
            if (p.medicalNotes.isNotBlank()) {
                appendLine()
                appendLine("Medical / Allergy Notes:")
                appendLine(p.medicalNotes)
            }
            val contact = uiState.value.primaryEmergencyContact
            if (contact != null) {
                appendLine()
                appendLine("Primary Emergency Contact: ${contact.name} (${contact.fullPhoneNumber})")
            } else if (p.emergencyContactName.isNotBlank() || p.emergencyContactPhone.isNotBlank()) {
                appendLine()
                appendLine("Emergency Caregiver: ${p.emergencyContactName} ${p.emergencyContactPhone}".trim())
            }
            appendLine()
            append("Created with TalkMate — Every Child Deserves a Voice.")
        }
    }

    fun showFeedback(message: String) {
        _session.update { it.copy(feedbackBanner = message) }
    }

    fun dismissFeedback() {
        _session.update { it.copy(feedbackBanner = null) }
    }

    override fun onCleared() {
        super.onCleared()
        sosCountdownJob?.cancel()
        soundMonitorEngine?.release()
        buzzerController?.release()
        externalDeviceMonitor?.release()
        musicController?.release()
        ttsManager.shutdown()
    }

    private data class CoreGroup(
        val profile: ChildProfileEntity,
        val allProfiles: List<ChildProfileEntity>,
        val settings: ParentSettingsEntity,
        val routines: List<RoutineActivityEntity>,
        val alerts: List<ChangeAlertEntity>
    )

    private data class ContentGroup(
        val vocab: List<CustomVocabEntity>,
        val worldCards: List<MyWorldCardEntity>,
        val favorites: List<FavoriteSentenceEntity>,
        val contacts: List<EmergencyContactEntity>,
        val smsLogs: List<SmsLogEntity>
    )

    private data class CommunityGroup(
        val soundAlerts: List<SoundAlertEntity>,
        val surveys: List<SurveySubmissionEntity>,
        val feedback: List<FeedbackItemEntity>,
        val videos: List<GuideVideoAttachmentEntity>
    )

    private data class LiveGroup(
        val monitor: RoomSoundMonitorState,
        val buzzer: BuzzerConnectionState,
        val eleven: ElevenLabsUiState,
        val sos: SosSessionState,
        val session: ChildSessionState,
        val tts: TtsStatus
    )

    private data class RulesGroup(
        val symbolSmsRules: List<SymbolSmsRuleEntity>,
        val categorySmsRules: List<CategorySmsRuleEntity>,
        val symbolBuzzerRules: List<SymbolBuzzerRuleEntity>,
        val categoryBuzzerRules: List<CategoryBuzzerRuleEntity>,
        val buzzerAlertLogs: List<BuzzerAlertLogEntity>
    )

    private data class UpgradeDataGroup(
        val savedDevices: List<SavedExternalDeviceEntity>,
        val audioOutputs: List<AudioDeviceSnapshot>,
        val bondedExtras: List<DiscoveredExternalCandidate>,
        val musicTracks: List<MusicTrackEntity>,
        val musicPlaylists: List<MusicPlaylistEntity>
    )

    private data class RulesUpgradeBundle(
        val rules: RulesGroup,
        val upgrade: UpgradeDataGroup,
        val musicPlayerState: MusicPlayerState,
        val spotifyLinks: List<SpotifyLinkEntity>
    )

    companion object {
        fun defaultMinuteOfDay(): Int {
            val cal = Calendar.getInstance()
            return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        }
    }
}

class TalkMateViewModelFactory(
    private val repository: TalkMateRepository,
    private val ttsManager: TalkMateTtsManager,
    private val authRepository: TalkMateAuthRepository? = null,
    private val elevenLabsClient: ElevenLabsClient? = null,
    private val smsBackendClient: SmsBackendClient = SmsBackendClient(),
    private val soundMonitorEngine: RoomSoundMonitorEngine? = null,
    private val locationHelper: CoarseLocationHelper? = null,
    private val buzzerController: BuzzerBleController? = null,
    private val externalDeviceMonitor: ExternalDeviceMonitor? = null,
    private val musicController: TalkMateMusicController? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TalkMateViewModel::class.java)) {
            return TalkMateViewModel(
                repository = repository,
                ttsManager = ttsManager,
                authRepository = authRepository,
                elevenLabsClient = elevenLabsClient,
                smsBackendClient = smsBackendClient,
                soundMonitorEngine = soundMonitorEngine,
                locationHelper = locationHelper,
                buzzerController = buzzerController,
                externalDeviceMonitor = externalDeviceMonitor,
                musicController = musicController
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
