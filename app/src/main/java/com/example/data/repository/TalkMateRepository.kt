package com.example.data.repository

import android.net.Uri
import com.example.data.firebase.CategorySmsRuleFs
import com.example.data.firebase.ChildProfileFs
import com.example.data.firebase.CustomSymbolFs
import com.example.data.firebase.EmergencyContactFs
import com.example.data.firebase.FeedbackItemFs
import com.example.data.firebase.SmsNotificationLogFs
import com.example.data.firebase.SoundAlertLogFs
import com.example.data.firebase.SurveySubmissionFs
import com.example.data.firebase.SymbolSmsRuleFs
import com.example.data.firebase.TalkMateFirestoreRepository
import com.example.data.firebase.UserSettingsFs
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
import com.example.data.local.PhotoStorageHelper
import com.example.data.local.RoutineActivityEntity
import com.example.data.local.SavedExternalDeviceEntity
import com.example.data.local.SmsLogEntity
import com.example.data.local.SoundAlertEntity
import com.example.data.local.SpotifyLinkEntity
import com.example.data.local.SurveySubmissionEntity
import com.example.data.local.SymbolBuzzerRuleEntity
import com.example.data.local.SymbolSmsRuleEntity
import com.example.data.local.TalkMateDao
import com.example.data.model.SymbolSmsMessageBuilder
import com.example.data.model.TalkMateCatalog
import com.example.music.SpotifyLinkHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class TalkMateRepository(
    private val dao: TalkMateDao,
    private val photoStorageHelper: PhotoStorageHelper,
    private val firestore: TalkMateFirestoreRepository? = null
) {
    internal val daoRef: TalkMateDao get() = dao
    internal val firestoreRef: TalkMateFirestoreRepository? get() = firestore
    val allChildProfiles: Flow<List<ChildProfileEntity>> =
        dao.observeAllChildProfiles().map { list ->
            list.ifEmpty { listOf(ChildProfileEntity()) }
        }

    val parentSettings: Flow<ParentSettingsEntity> =
        dao.observeParentSettings().map { it ?: ParentSettingsEntity() }

    val childProfile: Flow<ChildProfileEntity> =
        combine(dao.observeAllChildProfiles(), parentSettings) { profiles, settings ->
            profiles.firstOrNull { it.id == settings.activeChildId }
                ?: profiles.firstOrNull()
                ?: ChildProfileEntity()
        }

    val routineActivities: Flow<List<RoutineActivityEntity>> =
        dao.observeRoutineActivities()

    val changeAlerts: Flow<List<ChangeAlertEntity>> =
        dao.observeChangeAlerts()

    val customVocab: Flow<List<CustomVocabEntity>> =
        dao.observeCustomVocab()

    val myWorldCards: Flow<List<MyWorldCardEntity>> =
        dao.observeMyWorldCards()

    val favoriteSentences: Flow<List<FavoriteSentenceEntity>> =
        dao.observeFavoriteSentences()

    val emergencyContacts: Flow<List<EmergencyContactEntity>> =
        dao.observeEmergencyContacts()

    val smsLogs: Flow<List<SmsLogEntity>> =
        dao.observeSmsLogs()

    val symbolSmsRules: Flow<List<SymbolSmsRuleEntity>> =
        dao.observeSymbolSmsRules()

    val categorySmsRules: Flow<List<CategorySmsRuleEntity>> =
        dao.observeCategorySmsRules()

    val soundAlerts: Flow<List<SoundAlertEntity>> =
        dao.observeSoundAlerts()

    val surveySubmissions: Flow<List<SurveySubmissionEntity>> =
        dao.observeSurveySubmissions()

    val feedbackItems: Flow<List<FeedbackItemEntity>> =
        dao.observeFeedbackItems()

    val guideVideoAttachments: Flow<List<GuideVideoAttachmentEntity>> =
        dao.observeGuideVideoAttachments()

    val symbolBuzzerRules: Flow<List<SymbolBuzzerRuleEntity>> =
        dao.observeSymbolBuzzerRules()

    val categoryBuzzerRules: Flow<List<CategoryBuzzerRuleEntity>> =
        dao.observeCategoryBuzzerRules()

    val buzzerAlertLogs: Flow<List<BuzzerAlertLogEntity>> =
        dao.observeBuzzerAlertLogs()

    val savedExternalDevices: Flow<List<SavedExternalDeviceEntity>> =
        dao.observeSavedExternalDevices()

    val musicTracks: Flow<List<MusicTrackEntity>> =
        dao.observeMusicTracks()

    val musicPlaylists: Flow<List<MusicPlaylistEntity>> =
        dao.observeMusicPlaylists()

    val spotifyLinks: Flow<List<SpotifyLinkEntity>> =
        dao.observeSpotifyLinks()

    suspend fun ensureDefaultsSeeded() {
        if (dao.getChildProfileOnce() == null) {
            dao.upsertChildProfile(ChildProfileEntity(id = 1))
        }
        if (dao.getParentSettingsOnce() == null) {
            dao.upsertParentSettings(ParentSettingsEntity(id = 1))
        }
        if (dao.getRoutineCount() == 0) {
            val seededRoutines = TalkMateCatalog.defaultRoutineSeeds.mapIndexed { index, seed ->
                RoutineActivityEntity(
                    titleEn = seed.titleEn,
                    titleTe = seed.titleTe,
                    titleHi = seed.titleHi,
                    timeLabel = seed.timeLabel,
                    iconKey = seed.iconKey,
                    isCompleted = false,
                    sortOrder = index,
                    notes = seed.notes
                )
            }
            dao.insertRoutineActivities(seededRoutines)
        }
        if (dao.getChangeAlertCount() == 0) {
            dao.insertChangeAlert(
                ChangeAlertEntity(
                    title = "Evening Routine Change",
                    usualActivity = "Playtime at Home (04:00 PM)",
                    newActivity = "Visit to the Park with Family",
                    timeLabel = "04:00 PM",
                    reassuranceMessage = "You can bring your favourite toy, and we will return home for dinner just like usual.",
                    isActive = false
                )
            )
        }
        if (dao.getCategorySmsRuleCount() == 0) {
            dao.upsertCategorySmsRules(
                SymbolSmsMessageBuilder.allSmsCategories.map { cat ->
                    CategorySmsRuleEntity(categoryKey = cat.key, enabled = true)
                }
            )
        }
        if (dao.getSymbolSmsRuleCount() == 0) {
            dao.upsertSymbolSmsRules(
                SymbolSmsMessageBuilder.allBuiltInSymbols().map { sym ->
                    SymbolSmsRuleEntity(
                        symbolId = sym.symbolId,
                        symbolLabel = sym.label,
                        categoryKey = sym.categoryKey,
                        enabled = sym.defaultEnabled,
                        customMessage = ""
                    )
                }
            )
        }
        if (dao.getCategoryBuzzerRuleCount() == 0) {
            dao.upsertCategoryBuzzerRules(
                SymbolSmsMessageBuilder.allSmsCategories.map { cat ->
                    CategoryBuzzerRuleEntity(categoryKey = cat.key, enabled = true)
                }
            )
        }
        if (dao.getSymbolBuzzerRuleCount() == 0) {
            dao.upsertSymbolBuzzerRules(
                SymbolSmsMessageBuilder.allBuiltInSymbols().map { sym ->
                    SymbolBuzzerRuleEntity(
                        symbolId = sym.symbolId,
                        symbolLabel = sym.label,
                        categoryKey = sym.categoryKey,
                        enabled = true,
                        patternOverride = ""
                    )
                }
            )
        }
        if (dao.getSpotifyLinkCount() == 0) {
            dao.upsertSpotifyLinks(SpotifyLinkHelper.defaultSpotifySeeds)
        }
    }

    suspend fun syncParentAccountOnLogin(displayName: String, email: String) {
        val settings = dao.getParentSettingsOnce() ?: ParentSettingsEntity()
        firestore?.upsertParentAccount(
            displayName = displayName,
            email = email,
            activeChildId = "child_${settings.activeChildId}"
        )
        // Hydrate settings from cloud if user previously synced on another session
        val cloudSettings = firestore?.fetchLatestSettingsOnce()
        if (cloudSettings != null) {
            val local = dao.getParentSettingsOnce() ?: ParentSettingsEntity()
            dao.upsertParentSettings(
                local.copy(
                    languageCode = cloudSettings.languageCode,
                    themeMode = cloudSettings.themeMode,
                    highContrastMode = cloudSettings.highContrastMode,
                    showEnglishSubtitle = cloudSettings.showEnglishSubtitle,
                    speechRate = cloudSettings.speechRate.toFloat(),
                    speechPitch = cloudSettings.speechPitch.toFloat(),
                    autoSpeakOnTap = cloudSettings.autoSpeakOnTap,
                    largeTextMode = cloudSettings.largeTextMode,
                    calmReducedMotion = cloudSettings.calmReducedMotion,
                    showQuickResponseBar = cloudSettings.showQuickResponseBar,
                    lockLanguageInChildMode = cloudSettings.lockLanguageInChildMode,
                    activeContextKey = cloudSettings.activeContextKey,
                    pinEnabled = cloudSettings.pinEnabled,
                    parentPin = cloudSettings.parentPin.ifBlank { local.parentPin },
                    schoolTeacherNotes = cloudSettings.schoolTeacherNotes,
                    sosEnabledInChildMode = cloudSettings.sosEnabledInChildMode,
                    sosDefaultMessage = cloudSettings.sosDefaultMessage.ifBlank { local.sosDefaultMessage },
                    sosShareLocation = cloudSettings.sosShareLocation,
                    sosCountdownSeconds = cloudSettings.sosCountdownSeconds,
                    elevenLabsEnabled = cloudSettings.elevenLabsEnabled,
                    elevenLabsBackendUrl = cloudSettings.elevenLabsBackendUrl,
                    elevenLabsVoiceId = cloudSettings.elevenLabsVoiceId.ifBlank { local.elevenLabsVoiceId },
                    elevenLabsVoiceName = cloudSettings.elevenLabsVoiceName.ifBlank { local.elevenLabsVoiceName },
                    elevenLabsLanguageCode = cloudSettings.elevenLabsLanguageCode,
                    elevenLabsSpeed = cloudSettings.elevenLabsSpeed.toFloat(),
                    elevenLabsStability = cloudSettings.elevenLabsStability.toFloat(),
                    elevenLabsSimilarity = cloudSettings.elevenLabsSimilarity.toFloat(),
                    smsBackendUrl = cloudSettings.smsBackendUrl,
                    smsIncludeLocation = cloudSettings.smsIncludeLocation,
                    autoSmsOnSymbolTapEnabled = cloudSettings.autoSmsOnSymbolTapEnabled,
                    autoSmsCooldownSeconds = cloudSettings.autoSmsCooldownSeconds.coerceIn(5, 300),
                    soundMonitorThresholdDb = cloudSettings.soundMonitorThresholdDb,
                    soundMonitorSensitivity = cloudSettings.soundMonitorSensitivity.toFloat(),
                    soundMonitorAlertsEnabled = cloudSettings.soundMonitorAlertsEnabled,
                    buzzerEnabled = cloudSettings.buzzerEnabled,
                    buzzerAllSymbolsEnabled = cloudSettings.buzzerAllSymbolsEnabled,
                    buzzerDeviceName = cloudSettings.buzzerDeviceName.ifBlank { local.buzzerDeviceName },
                    buzzerDeviceAddress = cloudSettings.buzzerDeviceAddress.ifBlank { local.buzzerDeviceAddress },
                    buzzerLastConnectedAt = maxOf(cloudSettings.buzzerLastConnectedAt, local.buzzerLastConnectedAt),
                    buzzerVolume = cloudSettings.buzzerVolume.coerceIn(10, 100),
                    buzzerDurationMs = cloudSettings.buzzerDurationMs.coerceIn(300, 5000),
                    buzzerDefaultPattern = cloudSettings.buzzerDefaultPattern.ifBlank { local.buzzerDefaultPattern },
                    buzzerQuietHoursEnabled = cloudSettings.buzzerQuietHoursEnabled,
                    buzzerQuietStartMinutes = cloudSettings.buzzerQuietStartMinutes.coerceIn(0, 1439),
                    buzzerQuietEndMinutes = cloudSettings.buzzerQuietEndMinutes.coerceIn(0, 1439),
                    autoHardwareAlertsEnabled = cloudSettings.autoHardwareAlertsEnabled,
                    ledYellowEnabled = cloudSettings.ledYellowEnabled,
                    ledGreenEnabled = cloudSettings.ledGreenEnabled,
                    ledBlueEnabled = cloudSettings.ledBlueEnabled,
                    ledRedEnabled = cloudSettings.ledRedEnabled,
                    hardwareQuietModeEnabled = cloudSettings.hardwareQuietModeEnabled,
                    sosPriorityModeEnabled = cloudSettings.sosPriorityModeEnabled,
                    hardwareTestModeEnabled = cloudSettings.hardwareTestModeEnabled,
                    preferredTargetDeviceAddress = cloudSettings.preferredTargetDeviceAddress.ifBlank { local.preferredTargetDeviceAddress },
                    preferredTargetDeviceName = cloudSettings.preferredTargetDeviceName.ifBlank { local.preferredTargetDeviceName },
                    esp32BuzzerPin = cloudSettings.esp32BuzzerPin.takeIf { it in 1..39 } ?: local.esp32BuzzerPin,
                    animationIntensity = cloudSettings.animationIntensity.ifBlank { local.animationIntensity },
                    childMusicEnabled = cloudSettings.childMusicEnabled,
                    musicBackgroundPlayback = cloudSettings.musicBackgroundPlayback,
                    musicVolume = cloudSettings.musicVolume.toFloat().coerceIn(0f, 1f),
                    musicRepeatMode = cloudSettings.musicRepeatMode.ifBlank { local.musicRepeatMode },
                    musicShuffleEnabled = cloudSettings.musicShuffleEnabled,
                    musicDefaultCategory = cloudSettings.musicDefaultCategory.ifBlank { local.musicDefaultCategory },
                    musicSleepTimerMinutes = cloudSettings.musicSleepTimerMinutes.coerceIn(0, 120),
                    hapticEnabled = cloudSettings.hapticEnabled,
                    hapticStrength = cloudSettings.hapticStrength.ifBlank { local.hapticStrength },
                    hapticLevel = cloudSettings.hapticLevel.toFloat().coerceIn(0f, 1f),
                    osDesignStyle = cloudSettings.osDesignStyle.ifBlank { local.osDesignStyle },
                    symbolSizePreset = cloudSettings.symbolSizePreset.ifBlank { local.symbolSizePreset },
                    symbolSpacingPreset = cloudSettings.symbolSpacingPreset.ifBlank { local.symbolSpacingPreset },
                    recentSymbolIdsCsv = cloudSettings.recentSymbolIdsCsv.ifBlank { local.recentSymbolIdsCsv },
                    childGamesEnabled = cloudSettings.childGamesEnabled,
                    spotifyEnabled = cloudSettings.spotifyEnabled,
                    favoriteGameIdsCsv = cloudSettings.favoriteGameIdsCsv.ifBlank { local.favoriteGameIdsCsv }
                )
            )
        }
    }

    // Profiles & Switching
    suspend fun saveChildProfile(profile: ChildProfileEntity): Int {
        val insertedId = dao.upsertChildProfile(profile).toInt()
        val finalId = if (profile.id == 0) insertedId else profile.id
        firestore?.upsertChildProfile(
            docId = "child_$finalId",
            profile = ChildProfileFs(
                name = profile.name,
                nickname = profile.nickname,
                age = profile.age,
                emergencyContactName = profile.emergencyContactName,
                emergencyContactPhone = profile.emergencyContactPhone,
                communicationStyle = profile.communicationStyle,
                sensoryComforts = profile.sensoryComforts,
                dislikesTriggers = profile.dislikesTriggers,
                bestWaysToHelp = profile.bestWaysToHelp,
                medicalNotes = profile.medicalNotes
            )
        )
        return finalId
    }

    suspend fun switchActiveChild(childId: Int) {
        val current = dao.getParentSettingsOnce() ?: ParentSettingsEntity()
        saveParentSettings(current.copy(activeChildId = childId))
    }

    suspend fun deleteChildProfile(childId: Int) {
        if (childId == 1) return
        dao.deleteChildProfile(childId)
        val current = dao.getParentSettingsOnce() ?: ParentSettingsEntity()
        if (current.activeChildId == childId) {
            saveParentSettings(current.copy(activeChildId = 1))
        }
        firestore?.deleteSubDoc("childProfiles", "child_$childId")
    }

    suspend fun saveParentSettings(settings: ParentSettingsEntity) {
        val clean = settings.copy(id = 1)
        dao.upsertParentSettings(clean)
        firestore?.upsertSettings(
            UserSettingsFs(
                languageCode = clean.languageCode,
                themeMode = clean.themeMode,
                highContrastMode = clean.highContrastMode,
                showEnglishSubtitle = clean.showEnglishSubtitle,
                speechRate = clean.speechRate.toDouble(),
                speechPitch = clean.speechPitch.toDouble(),
                autoSpeakOnTap = clean.autoSpeakOnTap,
                largeTextMode = clean.largeTextMode,
                calmReducedMotion = clean.calmReducedMotion,
                showQuickResponseBar = clean.showQuickResponseBar,
                lockLanguageInChildMode = clean.lockLanguageInChildMode,
                activeContextKey = clean.activeContextKey,
                pinEnabled = clean.pinEnabled,
                parentPin = clean.parentPin,
                schoolTeacherNotes = clean.schoolTeacherNotes,
                sosEnabledInChildMode = clean.sosEnabledInChildMode,
                sosDefaultMessage = clean.sosDefaultMessage,
                sosShareLocation = clean.sosShareLocation,
                sosCountdownSeconds = clean.sosCountdownSeconds,
                elevenLabsEnabled = clean.elevenLabsEnabled,
                elevenLabsBackendUrl = clean.elevenLabsBackendUrl,
                elevenLabsVoiceId = clean.elevenLabsVoiceId,
                elevenLabsVoiceName = clean.elevenLabsVoiceName,
                elevenLabsLanguageCode = clean.elevenLabsLanguageCode,
                elevenLabsSpeed = clean.elevenLabsSpeed.toDouble(),
                elevenLabsStability = clean.elevenLabsStability.toDouble(),
                elevenLabsSimilarity = clean.elevenLabsSimilarity.toDouble(),
                smsBackendUrl = clean.smsBackendUrl,
                smsIncludeLocation = clean.smsIncludeLocation,
                autoSmsOnSymbolTapEnabled = clean.autoSmsOnSymbolTapEnabled,
                autoSmsCooldownSeconds = clean.autoSmsCooldownSeconds.coerceIn(5, 300),
                soundMonitorThresholdDb = clean.soundMonitorThresholdDb,
                soundMonitorSensitivity = clean.soundMonitorSensitivity.toDouble(),
                soundMonitorAlertsEnabled = clean.soundMonitorAlertsEnabled,
                buzzerEnabled = clean.buzzerEnabled,
                buzzerAllSymbolsEnabled = clean.buzzerAllSymbolsEnabled,
                buzzerDeviceName = clean.buzzerDeviceName,
                buzzerDeviceAddress = clean.buzzerDeviceAddress,
                buzzerLastConnectedAt = clean.buzzerLastConnectedAt,
                buzzerVolume = clean.buzzerVolume.coerceIn(10, 100),
                buzzerDurationMs = clean.buzzerDurationMs.coerceIn(300, 5000),
                buzzerDefaultPattern = clean.buzzerDefaultPattern,
                buzzerQuietHoursEnabled = clean.buzzerQuietHoursEnabled,
                buzzerQuietStartMinutes = clean.buzzerQuietStartMinutes.coerceIn(0, 1439),
                buzzerQuietEndMinutes = clean.buzzerQuietEndMinutes.coerceIn(0, 1439),
                autoHardwareAlertsEnabled = clean.autoHardwareAlertsEnabled,
                ledYellowEnabled = clean.ledYellowEnabled,
                ledGreenEnabled = clean.ledGreenEnabled,
                ledBlueEnabled = clean.ledBlueEnabled,
                ledRedEnabled = clean.ledRedEnabled,
                hardwareQuietModeEnabled = clean.hardwareQuietModeEnabled,
                sosPriorityModeEnabled = clean.sosPriorityModeEnabled,
                hardwareTestModeEnabled = clean.hardwareTestModeEnabled,
                preferredTargetDeviceAddress = clean.preferredTargetDeviceAddress,
                preferredTargetDeviceName = clean.preferredTargetDeviceName,
                esp32BuzzerPin = clean.esp32BuzzerPin,
                animationIntensity = clean.animationIntensity,
                childMusicEnabled = clean.childMusicEnabled,
                musicBackgroundPlayback = clean.musicBackgroundPlayback,
                musicVolume = clean.musicVolume.toDouble(),
                musicRepeatMode = clean.musicRepeatMode,
                musicShuffleEnabled = clean.musicShuffleEnabled,
                musicDefaultCategory = clean.musicDefaultCategory,
                musicSleepTimerMinutes = clean.musicSleepTimerMinutes,
                hapticEnabled = clean.hapticEnabled,
                hapticStrength = clean.hapticStrength,
                hapticLevel = clean.hapticLevel.toDouble(),
                osDesignStyle = clean.osDesignStyle,
                symbolSizePreset = clean.symbolSizePreset,
                symbolSpacingPreset = clean.symbolSpacingPreset,
                recentSymbolIdsCsv = clean.recentSymbolIdsCsv,
                childGamesEnabled = clean.childGamesEnabled,
                spotifyEnabled = clean.spotifyEnabled,
                favoriteGameIdsCsv = clean.favoriteGameIdsCsv
            )
        )
    }

    // Routine
    suspend fun addRoutineActivity(activity: RoutineActivityEntity) = dao.insertRoutineActivity(activity)
    suspend fun updateRoutineActivity(activity: RoutineActivityEntity) = dao.updateRoutineActivity(activity)
    suspend fun toggleRoutineCompleted(id: Int, completed: Boolean) = dao.setRoutineCompleted(id, completed)
    suspend fun resetTodayRoutine() = dao.resetAllRoutineCompletion()
    suspend fun deleteRoutineActivity(id: Int) = dao.deleteRoutineActivity(id)

    // Change Alerts
    suspend fun addChangeAlert(alert: ChangeAlertEntity) = dao.insertChangeAlert(alert)
    suspend fun updateChangeAlert(alert: ChangeAlertEntity) = dao.updateChangeAlert(alert)
    suspend fun setChangeAlertActive(id: Int, active: Boolean) = dao.setChangeAlertActive(id, active)
    suspend fun deleteChangeAlert(id: Int) = dao.deleteChangeAlert(id)

    // Custom Vocabulary & Symbols (8 languages + Firestore sync)
    suspend fun addCustomVocab(item: CustomVocabEntity) {
        val newId = dao.insertCustomVocab(item).toInt()
        syncCustomSymbol(item.copy(id = newId))
    }

    suspend fun updateCustomVocab(item: CustomVocabEntity) {
        dao.updateCustomVocab(item)
        syncCustomSymbol(item)
    }

    suspend fun deleteCustomVocab(id: Int) {
        dao.deleteCustomVocab(id)
        firestore?.deleteCustomSymbol("sym_$id")
    }

    private suspend fun syncCustomSymbol(item: CustomVocabEntity) {
        firestore?.upsertCustomSymbol(
            docId = "sym_${item.id}",
            symbol = CustomSymbolFs(
                categoryKey = item.subCategory.ifBlank { item.sectionType },
                labelEn = item.labelEn,
                labelTe = item.labelTe,
                labelHi = item.labelHi,
                labelKn = item.labelKn,
                labelTa = item.labelTa,
                labelMl = item.labelMl,
                labelEs = item.labelEs,
                labelFr = item.labelFr,
                spokenEn = item.spokenEn,
                spokenTe = item.spokenTe,
                spokenHi = item.spokenHi,
                spokenKn = item.spokenKn,
                spokenTa = item.spokenTa,
                spokenMl = item.spokenMl,
                spokenEs = item.spokenEs,
                spokenFr = item.spokenFr,
                iconKey = item.iconKey,
                accentPresetKey = item.accentPresetKey,
                favorite = item.favorite
            )
        )
    }

    // My World Photos
    suspend fun savePhotoLocally(uri: Uri): Result<String> = photoStorageHelper.savePhotoFromUri(uri)
    suspend fun addMyWorldCard(card: MyWorldCardEntity) = dao.insertMyWorldCard(card)
    suspend fun updateMyWorldCard(card: MyWorldCardEntity) = dao.updateMyWorldCard(card)

    suspend fun deleteMyWorldCard(card: MyWorldCardEntity) {
        photoStorageHelper.deletePhoto(card.photoPath)
        dao.deleteMyWorldCard(card)
    }

    suspend fun deleteAllMyWorldPhotos() {
        val cards = dao.getAllMyWorldCardsOnce()
        cards.forEach { photoStorageHelper.deletePhoto(it.photoPath) }
        photoStorageHelper.deleteAllPhotos()
        dao.clearAllMyWorldCards()
    }

    // Favorite Sentences
    suspend fun saveFavoriteSentence(sentence: String, languageCode: String) {
        if (sentence.isNotBlank()) {
            dao.insertFavoriteSentence(
                FavoriteSentenceEntity(sentenceText = sentence.trim(), languageCode = languageCode)
            )
        }
    }

    suspend fun deleteFavoriteSentence(id: Int) = dao.deleteFavoriteSentence(id)

    // Emergency Contacts
    suspend fun saveEmergencyContact(contact: EmergencyContactEntity): Int {
        if (contact.primaryContact) {
            dao.clearPrimaryContacts()
        }
        val rowId = dao.insertEmergencyContact(contact).toInt()
        val finalId = if (contact.id == 0) rowId else contact.id
        firestore?.upsertEmergencyContact(
            docId = "ec_$finalId",
            contact = EmergencyContactFs(
                name = contact.name,
                countryCode = contact.countryCode,
                phoneNumber = contact.phoneNumber,
                relationship = contact.relationship,
                primaryContact = contact.primaryContact,
                verified = contact.verified,
                receiveAutoSms = contact.receiveAutoSms
            )
        )
        return finalId
    }

    suspend fun deleteEmergencyContact(id: Int) {
        dao.deleteEmergencyContact(id)
        firestore?.deleteEmergencyContact("ec_$id")
    }

    suspend fun getEmergencyContactsOnce(): List<EmergencyContactEntity> =
        dao.getEmergencyContactsOnce()

    // SMS Logs & Auto-SMS Rules
    suspend fun recordSmsLog(log: SmsLogEntity): Long {
        val rowId = dao.insertSmsLog(log)
        firestore?.addSmsLog(
            docId = "sms_${log.createdAt}_$rowId",
            log = SmsNotificationLogFs(
                contactName = log.contactName,
                phoneNumber = log.phoneNumber,
                message = log.message,
                deliveryStatus = log.deliveryStatus,
                providerResponse = log.providerResponse,
                providerMessageId = log.providerMessageId,
                symbolId = log.symbolId,
                symbolLabel = log.symbolLabel,
                autoTriggered = log.autoTriggered,
                emergency = log.emergency
            )
        )
        return rowId
    }

    suspend fun saveSymbolSmsRule(rule: SymbolSmsRuleEntity) {
        val clean = rule.copy(updatedAt = System.currentTimeMillis())
        dao.upsertSymbolSmsRule(clean)
        firestore?.upsertSymbolSmsRule(
            SymbolSmsRuleFs(
                symbolId = clean.symbolId,
                symbolLabel = clean.symbolLabel,
                categoryKey = clean.categoryKey,
                enabled = clean.enabled,
                customMessage = clean.customMessage
            )
        )
    }

    suspend fun saveCategorySmsRule(rule: CategorySmsRuleEntity) {
        val clean = rule.copy(updatedAt = System.currentTimeMillis())
        dao.upsertCategorySmsRule(clean)
        firestore?.upsertCategorySmsRule(
            CategorySmsRuleFs(
                categoryKey = clean.categoryKey,
                enabled = clean.enabled
            )
        )
    }

    // Sound Alerts
    suspend fun recordSoundAlert(alert: SoundAlertEntity) {
        val rowId = dao.insertSoundAlert(alert)
        firestore?.addSoundAlert(
            docId = "snd_${alert.createdAt}_$rowId",
            alert = SoundAlertLogFs(
                alertType = alert.alertType,
                decibelLevel = alert.decibelLevel,
                thresholdDb = alert.thresholdDb,
                summary = alert.summary
            )
        )
    }

    suspend fun clearSoundAlertHistory() = dao.clearSoundAlerts()

    // Surveys
    suspend fun submitSurvey(submission: SurveySubmissionEntity): Result<Unit> {
        val rowId = dao.insertSurveySubmission(submission)
        val cloudResult = firestore?.addSurveySubmission(
            docId = "srv_${submission.createdAt}_$rowId",
            submission = SurveySubmissionFs(
                surveyType = submission.surveyTitle,
                rating = submission.rating,
                multipleChoiceAnswer = submission.multipleChoiceAnswer,
                writtenFeedback = submission.writtenFeedback
            )
        )
        return cloudResult ?: Result.success(Unit)
    }

    // Feedback
    suspend fun submitFeedback(item: FeedbackItemEntity): Result<Unit> {
        val rowId = dao.insertFeedbackItem(item)
        val cloudResult = firestore?.addFeedbackItem(
            docId = "fb_${item.createdAt}_$rowId",
            item = FeedbackItemFs(
                category = item.category,
                description = item.description,
                attachmentName = item.attachmentName,
                status = item.status
            )
        )
        return cloudResult ?: Result.success(Unit)
    }

    // Guide Video Attachments
    suspend fun saveGuideVideoAttachment(topicId: String, uriOrUrl: String, isLocal: Boolean) {
        dao.upsertGuideVideoAttachment(
            GuideVideoAttachmentEntity(
                topicId = topicId,
                videoSourceUri = uriOrUrl.trim(),
                isLocalFile = isLocal
            )
        )
    }

    suspend fun clearGuideVideoAttachment(topicId: String) =
        dao.deleteGuideVideoAttachment(topicId)

    // Reset all data safely to defaults
    suspend fun resetAllToDefaults() {
        deleteAllMyWorldPhotos()
        dao.clearAllCustomVocab()
        dao.clearAllFavoriteSentences()
        dao.clearAllChangeAlerts()
        dao.clearAllRoutines()
        dao.clearAllEmergencyContacts()
        dao.clearAllSmsLogs()
        dao.clearAllSymbolSmsRules()
        dao.clearAllCategorySmsRules()
        dao.clearSoundAlerts()
        dao.clearAllSymbolBuzzerRules()
        dao.clearAllCategoryBuzzerRules()
        dao.clearBuzzerAlertLogs()
        dao.clearSavedExternalDevices()
        dao.clearMusicPlaylists()
        dao.clearSpotifyLinks()
        dao.upsertChildProfile(ChildProfileEntity(id = 1))
        dao.upsertParentSettings(ParentSettingsEntity(id = 1))
        ensureDefaultsSeeded()
    }
}
