package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class ParentAccountFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val activeChildId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChildProfileFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val nickname: String = "",
    val age: String = "",
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val communicationStyle: String = "",
    val sensoryComforts: String = "",
    val dislikesTriggers: String = "",
    val bestWaysToHelp: String = "",
    val medicalNotes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserSettingsFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val languageCode: String = "en",
    val themeMode: String = "DARK",
    val highContrastMode: Boolean = false,
    val showEnglishSubtitle: Boolean = true,
    val speechRate: Double = 0.92,
    val speechPitch: Double = 1.05,
    val autoSpeakOnTap: Boolean = true,
    val largeTextMode: Boolean = false,
    val calmReducedMotion: Boolean = false,
    val showQuickResponseBar: Boolean = true,
    val lockLanguageInChildMode: Boolean = false,
    val activeContextKey: String = "HOME",
    val pinEnabled: Boolean = true,
    val parentPin: String = "1234",
    val schoolTeacherNotes: String = "",
    val sosEnabledInChildMode: Boolean = true,
    val sosDefaultMessage: String = "Emergency alert: Your child needs assistance. Please contact the parent immediately.",
    val sosShareLocation: Boolean = false,
    val sosCountdownSeconds: Int = 5,
    val elevenLabsEnabled: Boolean = false,
    val elevenLabsBackendUrl: String = "",
    val elevenLabsVoiceId: String = "21m00Tcm4TlvDq8ikWAM",
    val elevenLabsVoiceName: String = "Rachel (Default)",
    val elevenLabsLanguageCode: String = "en",
    val elevenLabsSpeed: Double = 1.0,
    val elevenLabsStability: Double = 0.55,
    val elevenLabsSimilarity: Double = 0.75,
    val smsBackendUrl: String = "",
    val smsIncludeLocation: Boolean = false,
    val autoSmsOnSymbolTapEnabled: Boolean = true,
    val autoSmsCooldownSeconds: Int = 30,
    val soundMonitorThresholdDb: Int = 72,
    val soundMonitorSensitivity: Double = 1.0,
    val soundMonitorAlertsEnabled: Boolean = true,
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
    val preferredTargetDeviceAddress: String = "",
    val preferredTargetDeviceName: String = "",
    val esp32BuzzerPin: Int = 25,
    val animationIntensity: String = "CINEMATIC",
    val childMusicEnabled: Boolean = true,
    val musicBackgroundPlayback: Boolean = true,
    val musicVolume: Double = 0.75,
    val musicRepeatMode: String = "ALL",
    val musicShuffleEnabled: Boolean = false,
    val musicDefaultCategory: String = "ALL",
    val musicSleepTimerMinutes: Int = 0,
    val hapticEnabled: Boolean = true,
    val hapticStrength: String = "MEDIUM",
    val hapticLevel: Double = 0.55,
    val osDesignStyle: String = "FUSION",
    val symbolSizePreset: String = "STANDARD",
    val symbolSpacingPreset: String = "STANDARD",
    val recentSymbolIdsCsv: String = "",
    val childGamesEnabled: Boolean = true,
    val spotifyEnabled: Boolean = true,
    val favoriteGameIdsCsv: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomSymbolFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val categoryKey: String = "CUSTOM_SYMBOLS",
    val labelEn: String = "",
    val labelTe: String = "",
    val labelHi: String = "",
    val labelKn: String = "",
    val labelTa: String = "",
    val labelMl: String = "",
    val labelEs: String = "",
    val labelFr: String = "",
    val spokenEn: String = "",
    val spokenTe: String = "",
    val spokenHi: String = "",
    val spokenKn: String = "",
    val spokenTa: String = "",
    val spokenMl: String = "",
    val spokenEs: String = "",
    val spokenFr: String = "",
    val iconKey: String = "STAR",
    val accentPresetKey: String = "VIOLET",
    val favorite: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EmergencyContactFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val countryCode: String = "+91",
    val phoneNumber: String = "",
    val relationship: String = "",
    val primaryContact: Boolean = false,
    val verified: Boolean = false,
    val receiveAutoSms: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SmsNotificationLogFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val contactName: String = "",
    val phoneNumber: String = "",
    val message: String = "",
    val deliveryStatus: String = "PENDING",
    val providerResponse: String = "",
    val providerMessageId: String = "",
    val symbolId: String = "",
    val symbolLabel: String = "",
    val autoTriggered: Boolean = false,
    val emergency: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SymbolSmsRuleFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val symbolId: String = "",
    val symbolLabel: String = "",
    val categoryKey: String = "",
    val enabled: Boolean = false,
    val customMessage: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CategorySmsRuleFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val categoryKey: String = "",
    val enabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SoundAlertLogFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val alertType: String = "",
    val decibelLevel: Int = 0,
    val thresholdDb: Int = 72,
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SurveySubmissionFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val surveyType: String = "",
    val rating: Int = 5,
    val multipleChoiceAnswer: String = "",
    val writtenFeedback: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FeedbackItemFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "",
    val description: String = "",
    val attachmentName: String = "",
    val status: String = "SUBMITTED",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SymbolBuzzerRuleFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val symbolId: String = "",
    val symbolLabel: String = "",
    val categoryKey: String = "",
    val enabled: Boolean = true,
    val patternOverride: String = "",
    val ledOverride: String = "",
    val buzzerMode: String = "AUTO",
    val targetDeviceAddress: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CategoryBuzzerRuleFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val categoryKey: String = "",
    val enabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BuzzerAlertLogFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val symbolId: String = "",
    val symbolLabel: String = "",
    val categoryKey: String = "",
    val deviceName: String = "",
    val pattern: String = "PULSE",
    val status: String = "TRIGGERED",
    val detail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedExternalDeviceFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val address: String = "",
    val name: String = "",
    val categoryKey: String = "BLUETOOTH",
    val protocolHint: String = "",
    val lastConnectedAt: Long = 0L,
    val batteryPercent: Int? = null,
    val rssiDbm: Int? = null,
    val isPreferredTarget: Boolean = false,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MusicTrackFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val trackId: String = "",
    val title: String = "",
    val artist: String = "",
    val categoryKey: String = "RELAXATION",
    val sourceType: String = "BUNDLED_CALM",
    val uriOrPath: String = "",
    val durationMs: Long = 0L,
    val isFavorite: Boolean = false,
    val playCount: Int = 0,
    val lastPlayedAt: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MusicPlaylistFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playlistId: Int = 0,
    val name: String = "",
    val description: String = "",
    val categoryKey: String = "RECOMMENDED",
    val trackIdsCsv: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SpotifyLinkFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val linkId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val categoryKey: String = "CALM",
    val spotifyUrl: String = "",
    val embedUrl: String = "",
    val contentType: String = "playlist",
    val isFavorite: Boolean = false,
    val isParentApproved: Boolean = true,
    val playCount: Int = 0,
    val lastPlayedAt: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

