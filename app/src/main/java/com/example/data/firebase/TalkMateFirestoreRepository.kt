package com.example.data.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.tasks.await

class TalkMateFirestoreRepository(context: Context) {

    internal val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id)
    )

    internal fun requireUserId(): String =
        Firebase.auth.currentUser?.uid ?: throw IllegalStateException("Parent sign-in required for cloud sync")

    internal fun userDoc(uid: String) = db.collection("users").document(uid)

    suspend fun upsertParentAccount(displayName: String, email: String, activeChildId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            val snap = ref.get().await()
            if (snap.exists()) {
                val updates = mapOf<String, Any?>(
                    "displayName" to displayName.ifBlank { "Parent" }.take(100),
                    "email" to email.take(160),
                    "activeChildId" to activeChildId.take(128),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                @Suppress("UNCHECKED_CAST")
                ref.update(updates as Map<String, Any>).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName.ifBlank { "Parent" }.take(100),
                    "email" to email.take(160),
                    "activeChildId" to activeChildId.take(128),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.WRITE, "users"))
        }
    }

    suspend fun upsertChildProfile(docId: String, profile: ChildProfileFs): Result<Unit> {
        return try {
            val uid = requireUserId()
            val cleanId = sanitizeId(docId)
            val ref = userDoc(uid).collection("childProfiles").document(cleanId)
            val snap = ref.get().await()
            if (snap.exists()) {
                val updates = mapOf(
                    "name" to profile.name.take(80).ifBlank { "Child" },
                    "nickname" to profile.nickname.take(60),
                    "age" to profile.age.take(20),
                    "emergencyContactName" to profile.emergencyContactName.take(80),
                    "emergencyContactPhone" to profile.emergencyContactPhone.take(32),
                    "communicationStyle" to profile.communicationStyle.take(400),
                    "sensoryComforts" to profile.sensoryComforts.take(400),
                    "dislikesTriggers" to profile.dislikesTriggers.take(400),
                    "bestWaysToHelp" to profile.bestWaysToHelp.take(400),
                    "medicalNotes" to profile.medicalNotes.take(400),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "name" to profile.name.take(80).ifBlank { "Child" },
                    "nickname" to profile.nickname.take(60),
                    "age" to profile.age.take(20),
                    "emergencyContactName" to profile.emergencyContactName.take(80),
                    "emergencyContactPhone" to profile.emergencyContactPhone.take(32),
                    "communicationStyle" to profile.communicationStyle.take(400),
                    "sensoryComforts" to profile.sensoryComforts.take(400),
                    "dislikesTriggers" to profile.dislikesTriggers.take(400),
                    "bestWaysToHelp" to profile.bestWaysToHelp.take(400),
                    "medicalNotes" to profile.medicalNotes.take(400),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.WRITE, "childProfiles/$docId"))
        }
    }

    suspend fun upsertSettings(settings: UserSettingsFs): Result<Unit> {
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("settings").document("preferences")
            val snap = ref.get().await()
            val common = mapOf(
                "languageCode" to settings.languageCode,
                "themeMode" to settings.themeMode,
                "highContrastMode" to settings.highContrastMode,
                "showEnglishSubtitle" to settings.showEnglishSubtitle,
                "speechRate" to settings.speechRate.coerceIn(0.4, 2.0),
                "speechPitch" to settings.speechPitch.coerceIn(0.5, 2.0),
                "autoSpeakOnTap" to settings.autoSpeakOnTap,
                "largeTextMode" to settings.largeTextMode,
                "calmReducedMotion" to settings.calmReducedMotion,
                "showQuickResponseBar" to settings.showQuickResponseBar,
                "lockLanguageInChildMode" to settings.lockLanguageInChildMode,
                "activeContextKey" to settings.activeContextKey.take(32),
                "pinEnabled" to settings.pinEnabled,
                "parentPin" to settings.parentPin.take(12),
                "schoolTeacherNotes" to settings.schoolTeacherNotes.take(500),
                "sosEnabledInChildMode" to settings.sosEnabledInChildMode,
                "sosDefaultMessage" to settings.sosDefaultMessage.take(320),
                "sosShareLocation" to settings.sosShareLocation,
                "sosCountdownSeconds" to settings.sosCountdownSeconds.coerceIn(3, 15),
                "elevenLabsEnabled" to settings.elevenLabsEnabled,
                "elevenLabsBackendUrl" to settings.elevenLabsBackendUrl.take(300),
                "elevenLabsVoiceId" to settings.elevenLabsVoiceId.take(100),
                "elevenLabsVoiceName" to settings.elevenLabsVoiceName.take(100),
                "elevenLabsLanguageCode" to settings.elevenLabsLanguageCode.take(16),
                "elevenLabsSpeed" to settings.elevenLabsSpeed.coerceIn(0.5, 1.5),
                "elevenLabsStability" to settings.elevenLabsStability.coerceIn(0.0, 1.0),
                "elevenLabsSimilarity" to settings.elevenLabsSimilarity.coerceIn(0.0, 1.0),
                "smsBackendUrl" to settings.smsBackendUrl.take(300),
                "smsIncludeLocation" to settings.smsIncludeLocation,
                "autoSmsOnSymbolTapEnabled" to settings.autoSmsOnSymbolTapEnabled,
                "autoSmsCooldownSeconds" to settings.autoSmsCooldownSeconds.coerceIn(5, 300),
                "soundMonitorThresholdDb" to settings.soundMonitorThresholdDb.coerceIn(30, 110),
                "soundMonitorSensitivity" to settings.soundMonitorSensitivity.coerceIn(0.1, 2.0),
                "soundMonitorAlertsEnabled" to settings.soundMonitorAlertsEnabled,
                "buzzerEnabled" to settings.buzzerEnabled,
                "buzzerAllSymbolsEnabled" to settings.buzzerAllSymbolsEnabled,
                "buzzerDeviceName" to settings.buzzerDeviceName.take(80),
                "buzzerDeviceAddress" to settings.buzzerDeviceAddress.take(32),
                "buzzerLastConnectedAt" to settings.buzzerLastConnectedAt.coerceAtLeast(0L),
                "buzzerVolume" to settings.buzzerVolume.coerceIn(10, 100),
                "buzzerDurationMs" to settings.buzzerDurationMs.coerceIn(300, 5000),
                "buzzerDefaultPattern" to settings.buzzerDefaultPattern.take(32),
                "buzzerQuietHoursEnabled" to settings.buzzerQuietHoursEnabled,
                "buzzerQuietStartMinutes" to settings.buzzerQuietStartMinutes.coerceIn(0, 1439),
                "buzzerQuietEndMinutes" to settings.buzzerQuietEndMinutes.coerceIn(0, 1439),
                "autoHardwareAlertsEnabled" to settings.autoHardwareAlertsEnabled,
                "ledYellowEnabled" to settings.ledYellowEnabled,
                "ledGreenEnabled" to settings.ledGreenEnabled,
                "ledBlueEnabled" to settings.ledBlueEnabled,
                "ledRedEnabled" to settings.ledRedEnabled,
                "hardwareQuietModeEnabled" to settings.hardwareQuietModeEnabled,
                "sosPriorityModeEnabled" to settings.sosPriorityModeEnabled,
                "hardwareTestModeEnabled" to settings.hardwareTestModeEnabled,
                "preferredTargetDeviceAddress" to settings.preferredTargetDeviceAddress.take(32),
                "preferredTargetDeviceName" to settings.preferredTargetDeviceName.take(80),
                "esp32BuzzerPin" to settings.esp32BuzzerPin.coerceIn(1, 39),
                "animationIntensity" to settings.animationIntensity.take(16),
                "childMusicEnabled" to settings.childMusicEnabled,
                "musicBackgroundPlayback" to settings.musicBackgroundPlayback,
                "musicVolume" to settings.musicVolume.coerceIn(0.0, 1.0),
                "musicRepeatMode" to settings.musicRepeatMode.take(12),
                "musicShuffleEnabled" to settings.musicShuffleEnabled,
                "musicDefaultCategory" to settings.musicDefaultCategory.take(32),
                "musicSleepTimerMinutes" to settings.musicSleepTimerMinutes.coerceIn(0, 120),
                "hapticEnabled" to settings.hapticEnabled,
                "hapticStrength" to settings.hapticStrength.take(16).ifBlank { "MEDIUM" },
                "hapticLevel" to settings.hapticLevel.coerceIn(0.0, 1.0),
                "osDesignStyle" to settings.osDesignStyle.take(16).ifBlank { "FUSION" },
                "symbolSizePreset" to settings.symbolSizePreset.take(16).ifBlank { "STANDARD" },
                "symbolSpacingPreset" to settings.symbolSpacingPreset.take(16).ifBlank { "STANDARD" },
                "recentSymbolIdsCsv" to settings.recentSymbolIdsCsv.take(500),
                "childGamesEnabled" to settings.childGamesEnabled,
                "spotifyEnabled" to settings.spotifyEnabled,
                "favoriteGameIdsCsv" to settings.favoriteGameIdsCsv.take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                ref.update(common).await()
            } else {
                val createMap = HashMap(common).apply {
                    put("userId", uid)
                    put("createdAt", FieldValue.serverTimestamp())
                }
                ref.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.WRITE, "settings/preferences"))
        }
    }

    suspend fun upsertCustomSymbol(docId: String, symbol: CustomSymbolFs): Result<Unit> {
        return try {
            val uid = requireUserId()
            val cleanId = sanitizeId(docId)
            val ref = userDoc(uid).collection("customSymbols").document(cleanId)
            val snap = ref.get().await()
            val common = mapOf(
                "categoryKey" to symbol.categoryKey.take(40).ifBlank { "CUSTOM_SYMBOLS" },
                "labelEn" to symbol.labelEn.take(80).ifBlank { "Symbol" },
                "labelTe" to symbol.labelTe.take(80),
                "labelHi" to symbol.labelHi.take(80),
                "labelKn" to symbol.labelKn.take(80),
                "labelTa" to symbol.labelTa.take(80),
                "labelMl" to symbol.labelMl.take(80),
                "labelEs" to symbol.labelEs.take(80),
                "labelFr" to symbol.labelFr.take(80),
                "spokenEn" to symbol.spokenEn.take(240).ifBlank { symbol.labelEn.take(80).ifBlank { "Symbol" } },
                "spokenTe" to symbol.spokenTe.take(240),
                "spokenHi" to symbol.spokenHi.take(240),
                "spokenKn" to symbol.spokenKn.take(240),
                "spokenTa" to symbol.spokenTa.take(240),
                "spokenMl" to symbol.spokenMl.take(240),
                "spokenEs" to symbol.spokenEs.take(240),
                "spokenFr" to symbol.spokenFr.take(240),
                "iconKey" to symbol.iconKey.take(40),
                "accentPresetKey" to symbol.accentPresetKey.take(32),
                "favorite" to symbol.favorite,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                ref.update(common).await()
            } else {
                val createMap = HashMap(common).apply {
                    put("userId", uid)
                    put("createdAt", FieldValue.serverTimestamp())
                }
                ref.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.WRITE, "customSymbols/$docId"))
        }
    }

    suspend fun deleteCustomSymbol(docId: String): Result<Unit> = deleteSubDoc("customSymbols", docId)

    suspend fun upsertEmergencyContact(docId: String, contact: EmergencyContactFs): Result<Unit> {
        return try {
            val uid = requireUserId()
            val cleanId = sanitizeId(docId)
            val ref = userDoc(uid).collection("emergencyContacts").document(cleanId)
            val snap = ref.get().await()
            val common = mapOf(
                "name" to contact.name.take(80).ifBlank { "Caregiver" },
                "countryCode" to contact.countryCode.take(8).ifBlank { "+91" },
                "phoneNumber" to contact.phoneNumber.take(24),
                "relationship" to contact.relationship.take(60),
                "primaryContact" to contact.primaryContact,
                "verified" to contact.verified,
                "receiveAutoSms" to contact.receiveAutoSms,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                ref.update(common).await()
            } else {
                val createMap = HashMap(common).apply {
                    put("userId", uid)
                    put("createdAt", FieldValue.serverTimestamp())
                }
                ref.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.WRITE, "emergencyContacts/$docId"))
        }
    }

    suspend fun deleteEmergencyContact(docId: String): Result<Unit> = deleteSubDoc("emergencyContacts", docId)

    suspend fun addSmsLog(docId: String, log: SmsNotificationLogFs): Result<Unit> {
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("smsLogs").document(sanitizeId(docId))
            val payload = mapOf(
                "userId" to uid,
                "contactName" to log.contactName.take(80).ifBlank { "Contact" },
                "phoneNumber" to log.phoneNumber.take(32),
                "message" to log.message.take(500),
                "deliveryStatus" to log.deliveryStatus,
                "providerResponse" to log.providerResponse.take(400),
                "providerMessageId" to log.providerMessageId.take(128),
                "symbolId" to log.symbolId.take(80),
                "symbolLabel" to log.symbolLabel.take(80),
                "autoTriggered" to log.autoTriggered,
                "emergency" to log.emergency,
                "createdAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.CREATE, "smsLogs/$docId"))
        }
    }

    suspend fun upsertSymbolSmsRule(rule: SymbolSmsRuleFs): Result<Unit> {
        return try {
            val uid = requireUserId()
            val cleanId = sanitizeId(rule.symbolId)
            val ref = userDoc(uid).collection("symbolSmsRules").document(cleanId)
            val snap = ref.get().await()
            val common = mapOf(
                "symbolId" to rule.symbolId.take(80).ifBlank { cleanId },
                "symbolLabel" to rule.symbolLabel.take(80).ifBlank { "Symbol" },
                "categoryKey" to rule.categoryKey.take(40).ifBlank { "NEEDS_WANTS" },
                "enabled" to rule.enabled,
                "customMessage" to rule.customMessage.take(450),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                ref.update(common).await()
            } else {
                val createMap = HashMap(common).apply {
                    put("userId", uid)
                    put("createdAt", FieldValue.serverTimestamp())
                }
                ref.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.WRITE, "symbolSmsRules/${rule.symbolId}"))
        }
    }

    suspend fun upsertCategorySmsRule(rule: CategorySmsRuleFs): Result<Unit> {
        return try {
            val uid = requireUserId()
            val cleanId = sanitizeId(rule.categoryKey)
            val ref = userDoc(uid).collection("categorySmsRules").document(cleanId)
            val snap = ref.get().await()
            val common = mapOf(
                "categoryKey" to rule.categoryKey.take(40).ifBlank { cleanId },
                "enabled" to rule.enabled,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                ref.update(common).await()
            } else {
                val createMap = HashMap(common).apply {
                    put("userId", uid)
                    put("createdAt", FieldValue.serverTimestamp())
                }
                ref.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.WRITE, "categorySmsRules/${rule.categoryKey}"))
        }
    }

    suspend fun addSoundAlert(docId: String, alert: SoundAlertLogFs): Result<Unit> {
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("soundAlerts").document(sanitizeId(docId))
            val payload = mapOf(
                "userId" to uid,
                "alertType" to alert.alertType.take(60),
                "decibelLevel" to alert.decibelLevel.coerceIn(0, 160),
                "thresholdDb" to alert.thresholdDb.coerceIn(20, 130),
                "summary" to alert.summary.take(240),
                "createdAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.CREATE, "soundAlerts/$docId"))
        }
    }

    suspend fun addSurveySubmission(docId: String, submission: SurveySubmissionFs): Result<Unit> {
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("surveys").document(sanitizeId(docId))
            val payload = mapOf(
                "userId" to uid,
                "surveyType" to submission.surveyType.take(80),
                "rating" to submission.rating.coerceIn(1, 5),
                "multipleChoiceAnswer" to submission.multipleChoiceAnswer.take(160),
                "writtenFeedback" to submission.writtenFeedback.take(800),
                "createdAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.CREATE, "surveys/$docId"))
        }
    }

    suspend fun addFeedbackItem(docId: String, item: FeedbackItemFs): Result<Unit> {
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("feedback").document(sanitizeId(docId))
            val payload = mapOf(
                "userId" to uid,
                "category" to item.category.take(80),
                "description" to item.description.take(1200),
                "attachmentName" to item.attachmentName.take(200),
                "status" to "SUBMITTED",
                "createdAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.CREATE, "feedback/$docId"))
        }
    }

    suspend fun deleteSubDoc(collection: String, docId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            userDoc(uid).collection(collection).document(sanitizeId(docId)).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.DELETE, "$collection/$docId"))
        }
    }

    suspend fun fetchLatestSettingsOnce(): UserSettingsFs? {
        return try {
            val uid = requireUserId()
            val snap = userDoc(uid).collection("settings").document("preferences").get().await()
            snap.toObject(UserSettingsFs::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    fun observeSurveys(): Flow<List<SurveySubmissionFs>> = observeSubCollection("surveys")
    fun observeFeedback(): Flow<List<FeedbackItemFs>> = observeSubCollection("feedback")

    private inline fun <reified T : Any> observeSubCollection(collection: String): Flow<List<T>> = callbackFlow {
        val uid = Firebase.auth.currentUser?.uid
        if (uid == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val listener = userDoc(uid)
            .collection(collection)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    close(handleFirestoreError(err, OperationType.LIST, "users/$uid/$collection"))
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull {
                    it.toObject(T::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }.orEmpty()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }.catch { e ->
        if (e is CancellationException) throw e
        emit(emptyList())
    }

    internal fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128).ifBlank { "doc_1" }
}
