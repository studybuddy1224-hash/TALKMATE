package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.AppLanguage
import com.example.data.model.CommunicationContext
import com.example.data.model.MultilingualText
import com.example.data.model.SmsDeliveryStatus
import com.example.ui.theme.ThemeMode

@Entity(tableName = "child_profile")
data class ChildProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 1,
    val name: String = "Little Star",
    val nickname: String = "",
    val age: String = "",
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val communicationStyle: String = "Uses visual cards, short phrases, and YES/NO buttons",
    val sensoryComforts: String = "Calm voice, quiet corners, gentle countdowns before transitions",
    val dislikesTriggers: String = "Sudden loud noises, unexpected routine changes",
    val bestWaysToHelp: String = "Give extra response time, offer choices visually, speak softly",
    val medicalNotes: String = ""
)

@Entity(tableName = "parent_settings")
data class ParentSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val activeChildId: Int = 1,
    val languageCode: String = AppLanguage.ENGLISH.code,
    val themeMode: String = ThemeMode.DARK.key,
    val highContrastMode: Boolean = false,
    val showEnglishSubtitle: Boolean = true,
    val speechRate: Float = 0.92f,
    val speechPitch: Float = 1.05f,
    val autoSpeakOnTap: Boolean = true,
    val largeTextMode: Boolean = false,
    val calmReducedMotion: Boolean = false,
    val showQuickResponseBar: Boolean = true,
    val lockLanguageInChildMode: Boolean = false,
    val activeContextKey: String = CommunicationContext.HOME.key,
    val pinEnabled: Boolean = true,
    val parentPin: String = "1234",
    val schoolTeacherNotes: String = "Allow visual schedule check-ins and quiet headphone breaks whenever requested.",
    // SOS Settings
    val sosEnabledInChildMode: Boolean = true,
    val sosDefaultMessage: String = "Emergency alert: Your child needs assistance. Please contact the parent immediately.",
    val sosShareLocation: Boolean = false,
    val sosCountdownSeconds: Int = 5,
    // ElevenLabs API Centre Settings (API key stays server-side in backend proxy or runtime session memory)
    val elevenLabsEnabled: Boolean = false,
    val elevenLabsBackendUrl: String = "",
    val elevenLabsVoiceId: String = "21m00Tcm4TlvDq8ikWAM",
    val elevenLabsVoiceName: String = "Rachel (Default)",
    val elevenLabsLanguageCode: String = "en",
    val elevenLabsSpeed: Float = 1.0f,
    val elevenLabsStability: Float = 0.55f,
    val elevenLabsSimilarity: Float = 0.75f,
    // SMS Gateway Backend Settings
    val smsBackendUrl: String = "",
    val smsIncludeLocation: Boolean = false,
    val autoSmsOnSymbolTapEnabled: Boolean = true,
    val autoSmsCooldownSeconds: Int = 30,
    // Room Sound Monitor Settings
    val soundMonitorThresholdDb: Int = 72,
    val soundMonitorSensitivity: Float = 1.0f,
    val soundMonitorAlertsEnabled: Boolean = true,
    // External BLE & ESP32 Hardware Settings
    val buzzerEnabled: Boolean = true,
    val buzzerAllSymbolsEnabled: Boolean = true,
    val buzzerDeviceName: String = "",
    val buzzerDeviceAddress: String = "",
    val buzzerLastConnectedAt: Long = 0L,
    val buzzerVolume: Int = 80,
    val buzzerDurationMs: Int = 1200,
    val buzzerDefaultPattern: String = "PULSE",
    val buzzerQuietHoursEnabled: Boolean = false,
    val buzzerQuietStartMinutes: Int = 22 * 60,
    val buzzerQuietEndMinutes: Int = 7 * 60,
    val autoHardwareAlertsEnabled: Boolean = true,
    val ledYellowEnabled: Boolean = true,
    val ledGreenEnabled: Boolean = true,
    val ledBlueEnabled: Boolean = true,
    val ledRedEnabled: Boolean = true,
    val hardwareQuietModeEnabled: Boolean = false,
    val sosPriorityModeEnabled: Boolean = true,
    val hardwareTestModeEnabled: Boolean = false,
    // External Devices Target Routing & ESP32 Buzzer Pin
    val preferredTargetDeviceAddress: String = "",
    val preferredTargetDeviceName: String = "",
    val esp32BuzzerPin: Int = 25,
    // Animation Intensity & Music Centre Preferences
    val animationIntensity: String = "CINEMATIC",
    val childMusicEnabled: Boolean = true,
    val musicBackgroundPlayback: Boolean = true,
    val musicVolume: Float = 0.75f,
    val musicRepeatMode: String = "ALL",
    val musicShuffleEnabled: Boolean = false,
    val musicDefaultCategory: String = "ALL",
    val musicSleepTimerMinutes: Int = 0,
    // Sensory Haptic Feedback Preferences
    val hapticEnabled: Boolean = true,
    val hapticStrength: String = "MEDIUM",
    val hapticLevel: Float = 0.55f,
    // Dual-Native OS Experience, Symbol Sizing & Recently Used Symbols
    val osDesignStyle: String = "FUSION",
    val symbolSizePreset: String = "STANDARD",
    val symbolSpacingPreset: String = "STANDARD",
    val recentSymbolIdsCsv: String = "",
    // Games & Spotify Preferences
    val childGamesEnabled: Boolean = true,
    val spotifyEnabled: Boolean = true,
    val favoriteGameIdsCsv: String = ""
) {
    val language: AppLanguage get() = AppLanguage.fromCode(languageCode)
    val activeContext: CommunicationContext get() = CommunicationContext.fromKey(activeContextKey)
    val resolvedThemeMode: ThemeMode get() = ThemeMode.fromKey(themeMode)
}

@Entity(tableName = "routine_activities")
data class RoutineActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titleEn: String,
    val titleTe: String = "",
    val titleHi: String = "",
    val timeLabel: String,
    val iconKey: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0,
    val notes: String = ""
) {
    fun localizedTitle(language: AppLanguage): String =
        MultilingualText(titleEn, titleTe, titleHi).get(language)
}

@Entity(tableName = "change_alerts")
data class ChangeAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val usualActivity: String,
    val newActivity: String,
    val timeLabel: String,
    val reassuranceMessage: String,
    val isActive: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_vocabulary")
data class CustomVocabEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val labelEn: String,
    val labelTe: String = "",
    val labelHi: String = "",
    val labelKn: String = "",
    val labelTa: String = "",
    val labelMl: String = "",
    val labelEs: String = "",
    val labelFr: String = "",
    val spokenEn: String,
    val spokenTe: String = "",
    val spokenHi: String = "",
    val spokenKn: String = "",
    val spokenTa: String = "",
    val spokenMl: String = "",
    val spokenEs: String = "",
    val spokenFr: String = "",
    /** "NEEDS", "SENTENCE", "CONTEXT", or "CATEGORY" */
    val sectionType: String,
    /** SentenceCategory key, CommunicationContext key, ChildSymbolCategory key, or "CORE" */
    val subCategory: String,
    val iconKey: String = "STAR",
    val accentPresetKey: String = "VIOLET",
    val favorite: Boolean = false
) {
    fun localizedLabel(language: AppLanguage): String =
        MultilingualText(
            en = labelEn,
            te = labelTe,
            hi = labelHi,
            kn = labelKn,
            ta = labelTa,
            ml = labelMl,
            es = labelEs,
            fr = labelFr
        ).get(language)

    fun localizedSpoken(language: AppLanguage): String =
        MultilingualText(
            en = spokenEn,
            te = spokenTe,
            hi = spokenHi,
            kn = spokenKn,
            ta = spokenTa,
            ml = spokenMl,
            es = spokenEs,
            fr = spokenFr
        ).get(language)
}

@Entity(tableName = "my_world_cards")
data class MyWorldCardEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val spokenMessageEn: String,
    val spokenMessageTe: String = "",
    val spokenMessageHi: String = "",
    val categoryKey: String,
    val photoPath: String? = null,
    val iconKey: String = "HEART",
    val accentPresetKey: String = "ROSE",
    val createdAt: Long = System.currentTimeMillis()
) {
    fun localizedSpoken(language: AppLanguage): String =
        MultilingualText(spokenMessageEn, spokenMessageTe, spokenMessageHi).get(language)
}

@Entity(tableName = "favorite_sentences")
data class FavoriteSentenceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sentenceText: String,
    val languageCode: String = AppLanguage.ENGLISH.code,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val countryCode: String = "+91",
    val phoneNumber: String,
    val relationship: String = "Parent",
    val primaryContact: Boolean = false,
    val verified: Boolean = false,
    val receiveAutoSms: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    val fullPhoneNumber: String
        get() = "${countryCode.trim()}${phoneNumber.filter { it.isDigit() }}"
}

@Entity(tableName = "sms_logs")
data class SmsLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val contactName: String,
    val phoneNumber: String,
    val message: String,
    val deliveryStatus: String = SmsDeliveryStatus.PENDING.key,
    val providerResponse: String = "",
    val providerMessageId: String = "",
    val symbolId: String = "",
    val symbolLabel: String = "",
    val autoTriggered: Boolean = false,
    val emergency: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "symbol_sms_rules")
data class SymbolSmsRuleEntity(
    @PrimaryKey val symbolId: String,
    val symbolLabel: String,
    val categoryKey: String,
    val enabled: Boolean = false,
    val customMessage: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "category_sms_rules")
data class CategorySmsRuleEntity(
    @PrimaryKey val categoryKey: String,
    val enabled: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sound_alerts")
data class SoundAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val alertType: String,
    val decibelLevel: Int,
    val thresholdDb: Int,
    val summary: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "survey_submissions")
data class SurveySubmissionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val surveyId: String,
    val surveyTitle: String,
    val rating: Int,
    val multipleChoiceAnswer: String,
    val writtenFeedback: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "feedback_items")
data class FeedbackItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val description: String,
    val attachmentName: String = "",
    val attachmentPath: String? = null,
    val status: String = "SUBMITTED",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "guide_video_attachments")
data class GuideVideoAttachmentEntity(
    @PrimaryKey val topicId: String,
    val videoSourceUri: String,
    val isLocalFile: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "symbol_buzzer_rules")
data class SymbolBuzzerRuleEntity(
    @PrimaryKey val symbolId: String,
    val symbolLabel: String,
    val categoryKey: String,
    val enabled: Boolean = true,
    val patternOverride: String = "",
    val ledOverride: String = "",
    val buzzerMode: String = "AUTO",
    val targetDeviceAddress: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "category_buzzer_rules")
data class CategoryBuzzerRuleEntity(
    @PrimaryKey val categoryKey: String,
    val enabled: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "buzzer_alert_logs")
data class BuzzerAlertLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val symbolId: String,
    val symbolLabel: String,
    val categoryKey: String = "",
    val deviceName: String = "",
    val pattern: String = "PULSE",
    val status: String = "TRIGGERED",
    val detail: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_external_devices")
data class SavedExternalDeviceEntity(
    @PrimaryKey val address: String,
    val name: String,
    val categoryKey: String,
    val protocolHint: String = "",
    val lastConnectedAt: Long = 0L,
    val batteryPercent: Int? = null,
    val rssiDbm: Int? = null,
    val isPreferredTarget: Boolean = false,
    val notes: String = ""
)

@Entity(tableName = "music_tracks")
data class MusicTrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val categoryKey: String,
    val sourceType: String,
    val uriOrPath: String,
    val durationMs: Long,
    val isFavorite: Boolean = false,
    val playCount: Int = 0,
    val lastPlayedAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "music_playlists")
data class MusicPlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String = "",
    val categoryKey: String = "RECOMMENDED",
    val trackIdsCsv: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "spotify_links")
data class SpotifyLinkEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String = "",
    val categoryKey: String = "CALM",
    val spotifyUrl: String,
    val embedUrl: String,
    val contentType: String = "playlist",
    val isFavorite: Boolean = false,
    val isParentApproved: Boolean = true,
    val playCount: Int = 0,
    val lastPlayedAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)


