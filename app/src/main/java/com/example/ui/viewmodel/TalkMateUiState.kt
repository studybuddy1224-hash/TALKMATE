package com.example.ui.viewmodel

import com.example.audio.RoomSoundMonitorState
import com.example.bluetooth.BuzzerAlertPattern
import com.example.bluetooth.BuzzerChildBanner
import com.example.bluetooth.BuzzerConnectionState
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
import com.example.devices.ExternalDeviceUiModel
import com.example.music.MusicPlayerState
import com.example.data.model.AccentPreset
import com.example.data.model.AppLanguage
import com.example.data.model.AutoSmsChildBanner
import com.example.data.model.CardIconKey
import com.example.data.model.ChildSymbolCategory
import com.example.data.model.CommunicationCardItem
import com.example.data.model.CommunicationContext
import com.example.data.model.ConfigurableSmsSymbol
import com.example.data.model.ElevenLabsVoiceOption
import com.example.data.model.FeelingCardItem
import com.example.data.model.HelpCardItem
import com.example.data.model.MultilingualText
import com.example.data.model.SentenceCategory
import com.example.data.model.SentenceWordItem
import com.example.data.model.SymbolSmsMessageBuilder
import com.example.data.model.TalkMateCatalog
import com.example.speech.TtsStatus
import com.example.ui.theme.ThemeMode

data class ChildSessionState(
    val activeMessage: String = "",
    val activeSubMessage: String = "",
    val messageQueue: List<String> = emptyList(),
    val selectedCardId: String? = null,
    val selectedFeeling: FeelingCardItem? = null,
    val sentenceTokens: List<SentenceWordItem> = emptyList(),
    val lastQuickResponse: String? = null,
    val activeHelpCard: HelpCardItem? = null,
    val showCaregiverCard: Boolean = false,
    val inspectingChangeAlert: ChangeAlertEntity? = null,
    val feedbackBanner: String? = null,
    val autoSmsBanner: AutoSmsChildBanner? = null,
    val autoBuzzerBanner: BuzzerChildBanner? = null
)

data class ElevenLabsUiState(
    val sessionApiKey: String = "",
    val isTesting: Boolean = false,
    val isConnected: Boolean = false,
    val statusMessage: String = "Not tested yet. Native Android TTS handles speech offline.",
    val voices: List<ElevenLabsVoiceOption> = emptyList(),
    val characterCount: Int? = null,
    val characterLimit: Int? = null
)

data class SosSessionState(
    val isCountdownActive: Boolean = false,
    val secondsRemaining: Int = 5,
    val isSending: Boolean = false,
    val lastOutcome: String? = null
)

data class TalkMateUiState(
    val profile: ChildProfileEntity = ChildProfileEntity(),
    val allProfiles: List<ChildProfileEntity> = listOf(ChildProfileEntity()),
    val settings: ParentSettingsEntity = ParentSettingsEntity(),
    val routines: List<RoutineActivityEntity> = emptyList(),
    val changeAlerts: List<ChangeAlertEntity> = emptyList(),
    val customVocab: List<CustomVocabEntity> = emptyList(),
    val myWorldCards: List<MyWorldCardEntity> = emptyList(),
    val favoriteSentences: List<FavoriteSentenceEntity> = emptyList(),
    val emergencyContacts: List<EmergencyContactEntity> = emptyList(),
    val smsLogs: List<SmsLogEntity> = emptyList(),
    val symbolSmsRules: List<SymbolSmsRuleEntity> = emptyList(),
    val categorySmsRules: List<CategorySmsRuleEntity> = emptyList(),
    val symbolBuzzerRules: List<SymbolBuzzerRuleEntity> = emptyList(),
    val categoryBuzzerRules: List<CategoryBuzzerRuleEntity> = emptyList(),
    val buzzerAlertLogs: List<BuzzerAlertLogEntity> = emptyList(),
    val soundAlerts: List<SoundAlertEntity> = emptyList(),
    val surveySubmissions: List<SurveySubmissionEntity> = emptyList(),
    val feedbackItems: List<FeedbackItemEntity> = emptyList(),
    val guideVideoAttachments: List<GuideVideoAttachmentEntity> = emptyList(),
    val savedExternalDevices: List<SavedExternalDeviceEntity> = emptyList(),
    val externalDevices: List<ExternalDeviceUiModel> = emptyList(),
    val musicTracks: List<MusicTrackEntity> = emptyList(),
    val musicPlaylists: List<MusicPlaylistEntity> = emptyList(),
    val spotifyLinks: List<SpotifyLinkEntity> = emptyList(),
    val musicPlayerState: MusicPlayerState = MusicPlayerState(),
    val soundMonitorState: RoomSoundMonitorState = RoomSoundMonitorState(),
    val buzzerConnectionState: BuzzerConnectionState = BuzzerConnectionState(),
    val elevenLabsState: ElevenLabsUiState = ElevenLabsUiState(),
    val sosState: SosSessionState = SosSessionState(),
    val session: ChildSessionState = ChildSessionState(),
    val ttsStatus: TtsStatus = TtsStatus()
) {
    val activeLanguage: AppLanguage get() = settings.language
    val activeContext: CommunicationContext get() = settings.activeContext
    val themeMode: ThemeMode get() = settings.resolvedThemeMode
    val activeChangeAlerts: List<ChangeAlertEntity> get() = changeAlerts.filter { it.isActive }
    val primaryEmergencyContact: EmergencyContactEntity?
        get() = emergencyContacts.firstOrNull { it.primaryContact } ?: emergencyContacts.firstOrNull()
    val autoSmsRecipients: List<EmergencyContactEntity>
        get() = emergencyContacts.filter { it.verified && it.receiveAutoSms }

    fun favoriteGameIds(): Set<String> = settings.favoriteGameIdsCsv
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .toSet()

    fun isCategoryAutoSmsEnabled(categoryKey: String): Boolean =
        categorySmsRules.firstOrNull { it.categoryKey.equals(categoryKey, ignoreCase = true) }?.enabled ?: true

    fun symbolSmsRuleFor(symbolId: String): SymbolSmsRuleEntity? =
        symbolSmsRules.firstOrNull { it.symbolId == symbolId }

    fun isSymbolIndividuallyEnabled(symbolId: String): Boolean =
        symbolSmsRuleFor(symbolId)?.enabled ?: (symbolId in SymbolSmsMessageBuilder.defaultEnabledSymbolIds)

    fun isSymbolAutoSmsEnabled(symbolId: String, categoryKey: String): Boolean =
        settings.autoSmsOnSymbolTapEnabled &&
            isCategoryAutoSmsEnabled(categoryKey) &&
            isSymbolIndividuallyEnabled(symbolId)

    fun resolvedSymbolSmsMessage(symbolId: String, symbolLabel: String, spokenEn: String): String =
        SymbolSmsMessageBuilder.buildDynamicMessage(
            symbolId = symbolId,
            symbolLabel = symbolLabel,
            spokenEn = spokenEn,
            childName = profile.name,
            customMessage = symbolSmsRuleFor(symbolId)?.customMessage.orEmpty()
        )

    fun configurableSmsSymbols(): List<ConfigurableSmsSymbol> =
        SymbolSmsMessageBuilder.allConfigurableSymbols(customVocab, myWorldCards)

    fun isCategoryBuzzerEnabled(categoryKey: String): Boolean =
        categoryBuzzerRules.firstOrNull { it.categoryKey.equals(categoryKey, ignoreCase = true) }?.enabled ?: true

    fun symbolBuzzerRuleFor(symbolId: String): SymbolBuzzerRuleEntity? =
        symbolBuzzerRules.firstOrNull { it.symbolId == symbolId }

    fun isSymbolIndividuallyBuzzerEnabled(symbolId: String): Boolean =
        symbolBuzzerRuleFor(symbolId)?.enabled ?: true

    fun isSymbolBuzzerEnabled(symbolId: String, categoryKey: String): Boolean =
        settings.buzzerEnabled &&
            (settings.buzzerAllSymbolsEnabled ||
                (isCategoryBuzzerEnabled(categoryKey) && isSymbolIndividuallyBuzzerEnabled(symbolId)))

    fun isSymbolHardwareTriggerActive(symbolId: String, categoryKey: String): Boolean =
        settings.autoHardwareAlertsEnabled &&
            (settings.buzzerAllSymbolsEnabled ||
                (isCategoryBuzzerEnabled(categoryKey) && isSymbolIndividuallyBuzzerEnabled(symbolId)))

    fun isLedColorEnabled(color: com.example.bluetooth.HardwareLedColor): Boolean = when (color) {
        com.example.bluetooth.HardwareLedColor.YELLOW -> settings.ledYellowEnabled
        com.example.bluetooth.HardwareLedColor.GREEN -> settings.ledGreenEnabled
        com.example.bluetooth.HardwareLedColor.BLUE -> settings.ledBlueEnabled
        com.example.bluetooth.HardwareLedColor.RED -> settings.ledRedEnabled
        com.example.bluetooth.HardwareLedColor.ALL ->
            settings.ledYellowEnabled || settings.ledGreenEnabled || settings.ledBlueEnabled || settings.ledRedEnabled
        com.example.bluetooth.HardwareLedColor.NONE -> false
    }

    fun hardwareLedMask(): Int {
        var mask = 0
        if (settings.ledYellowEnabled) mask = mask or 1
        if (settings.ledGreenEnabled) mask = mask or 2
        if (settings.ledBlueEnabled) mask = mask or 4
        if (settings.ledRedEnabled) mask = mask or 8
        return mask
    }

    fun resolvedSymbolLedColor(
        symbolId: String,
        categoryKey: String
    ): com.example.bluetooth.HardwareLedColor {
        val overrideKey = symbolBuzzerRuleFor(symbolId)?.ledOverride.orEmpty().trim()
        val chosen = if (overrideKey.isNotEmpty()) {
            com.example.bluetooth.HardwareLedColor.fromKey(overrideKey)
        } else {
            com.example.bluetooth.DefaultSymbolLedMapper.defaultLedFor(symbolId, categoryKey)
        }
        return if (isLedColorEnabled(chosen)) chosen else com.example.bluetooth.HardwareLedColor.NONE
    }

    fun resolvedSymbolBuzzerMode(symbolId: String): String {
        val raw = symbolBuzzerRuleFor(symbolId)?.buzzerMode.orEmpty().uppercase()
        return if (raw in setOf("AUTO", "ON", "OFF")) raw else "AUTO"
    }

    fun resolvedSymbolBuzzerPattern(symbolId: String): BuzzerAlertPattern {
        val override = symbolBuzzerRuleFor(symbolId)?.patternOverride.orEmpty()
        return if (override.isNotBlank()) {
            BuzzerAlertPattern.fromKey(override)
        } else if (symbolId.startsWith("help_") || symbolId.contains("hurt")) {
            BuzzerAlertPattern.URGENT_BEACON
        } else {
            BuzzerAlertPattern.fromKey(settings.buzzerDefaultPattern)
        }
    }

    fun resolvedSymbolTargetAddress(symbolId: String): String {
        val ruleTarget = symbolBuzzerRuleFor(symbolId)?.targetDeviceAddress.orEmpty().trim()
        return ruleTarget.ifBlank { settings.preferredTargetDeviceAddress.trim() }
    }

    fun customNeedsCards(): List<CommunicationCardItem> =
        customVocab.filter { it.sectionType == "NEEDS" }.map { it.toCommunicationCard() }

    fun contextBoardCards(context: CommunicationContext = activeContext): List<CommunicationCardItem> {
        val builtIn = TalkMateCatalog.contextCards(context)
        val customForContext = customVocab
            .filter { it.sectionType == "CONTEXT" && it.subCategory.equals(context.key, ignoreCase = true) }
            .map { it.toCommunicationCard(context = context) }
        return customForContext + builtIn
    }

    fun categoryBoardCards(category: ChildSymbolCategory): List<CommunicationCardItem> {
        val builtIn = TalkMateCatalog.categoryCards(category)
        val customForCategory = customVocab
            .filter {
                (category == ChildSymbolCategory.CUSTOM_SYMBOLS && it.sectionType != "SENTENCE") ||
                    (it.subCategory.equals(category.key, ignoreCase = true))
            }
            .map { it.toCommunicationCard(category = category) }
        return customForCategory + builtIn
    }

    fun resolvedRecentlyUsedCards(limit: Int = 8): List<CommunicationCardItem> {
        val ids = settings.recentSymbolIdsCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (ids.isEmpty()) return emptyList()

        val byId = LinkedHashMap<String, CommunicationCardItem>()
        TalkMateCatalog.coreNeedsCards.forEach { byId[it.id] = it }
        CommunicationContext.entries.forEach { ctx ->
            contextBoardCards(ctx).forEach { byId.putIfAbsent(it.id, it) }
        }
        ChildSymbolCategory.entries.forEach { cat ->
            categoryBoardCards(cat).forEach { byId.putIfAbsent(it.id, it) }
        }
        TalkMateCatalog.feelingsCards.forEach { feeling ->
            byId.putIfAbsent(
                feeling.id,
                CommunicationCardItem(
                    id = feeling.id,
                    label = feeling.label,
                    spokenText = feeling.spokenText,
                    iconKey = CardIconKey.HEART,
                    startColor = feeling.primaryColor,
                    endColor = feeling.secondaryColor,
                    category = ChildSymbolCategory.FEELINGS
                )
            )
        }
        TalkMateCatalog.helpCards.forEach { help ->
            byId.putIfAbsent(
                help.id,
                CommunicationCardItem(
                    id = help.id,
                    label = help.label,
                    spokenText = help.spokenText,
                    iconKey = help.iconKey,
                    startColor = help.startColor,
                    endColor = help.endColor,
                    category = ChildSymbolCategory.HEALTH_COMFORT
                )
            )
        }

        return ids.mapNotNull { byId[it] }.take(limit)
    }

    fun allSentenceWords(): List<SentenceWordItem> {
        val customWords = customVocab
            .filter { it.sectionType == "SENTENCE" }
            .map { entity ->
                SentenceWordItem(
                    id = "custom_word_${entity.id}",
                    category = SentenceCategory.fromKey(entity.subCategory),
                    word = MultilingualText(
                        en = entity.labelEn,
                        te = entity.labelTe.ifBlank { entity.labelEn },
                        hi = entity.labelHi.ifBlank { entity.labelEn },
                        kn = entity.labelKn.ifBlank { entity.labelEn },
                        ta = entity.labelTa.ifBlank { entity.labelEn },
                        ml = entity.labelMl.ifBlank { entity.labelEn },
                        es = entity.labelEs.ifBlank { entity.labelEn },
                        fr = entity.labelFr.ifBlank { entity.labelEn }
                    ),
                    iconKey = CardIconKey.fromKey(entity.iconKey),
                    isCustom = true
                )
            }
        return TalkMateCatalog.sentenceWords + customWords
    }

    private fun CustomVocabEntity.toCommunicationCard(
        context: CommunicationContext? = null,
        category: ChildSymbolCategory = ChildSymbolCategory.CUSTOM_SYMBOLS
    ): CommunicationCardItem {
        val preset = AccentPreset.fromKey(accentPresetKey)
        return CommunicationCardItem(
            id = "custom_${id}",
            label = MultilingualText(
                en = labelEn,
                te = labelTe.ifBlank { labelEn },
                hi = labelHi.ifBlank { labelEn },
                kn = labelKn.ifBlank { labelEn },
                ta = labelTa.ifBlank { labelEn },
                ml = labelMl.ifBlank { labelEn },
                es = labelEs.ifBlank { labelEn },
                fr = labelFr.ifBlank { labelEn }
            ),
            spokenText = MultilingualText(
                en = spokenEn,
                te = spokenTe.ifBlank { spokenEn },
                hi = spokenHi.ifBlank { spokenEn },
                kn = spokenKn.ifBlank { spokenEn },
                ta = spokenTa.ifBlank { spokenEn },
                ml = spokenMl.ifBlank { spokenEn },
                es = spokenEs.ifBlank { spokenEn },
                fr = spokenFr.ifBlank { spokenEn }
            ),
            iconKey = CardIconKey.fromKey(iconKey),
            startColor = preset.startColor,
            endColor = preset.endColor,
            context = context,
            category = category,
            isCustom = true
        )
    }
}
