package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TalkMateDao {

    // Child Profiles (Single default + Multi-child switcher)
    @Query("SELECT * FROM child_profile ORDER BY id ASC")
    fun observeAllChildProfiles(): Flow<List<ChildProfileEntity>>

    @Query("SELECT * FROM child_profile ORDER BY id ASC LIMIT 1")
    fun observeChildProfile(): Flow<ChildProfileEntity?>

    @Query("SELECT * FROM child_profile WHERE id = :id LIMIT 1")
    suspend fun getChildProfileById(id: Int): ChildProfileEntity?

    @Query("SELECT * FROM child_profile ORDER BY id ASC LIMIT 1")
    suspend fun getChildProfileOnce(): ChildProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChildProfile(profile: ChildProfileEntity): Long

    @Query("DELETE FROM child_profile WHERE id = :id")
    suspend fun deleteChildProfile(id: Int)

    // Parent Settings
    @Query("SELECT * FROM parent_settings WHERE id = 1")
    fun observeParentSettings(): Flow<ParentSettingsEntity?>

    @Query("SELECT * FROM parent_settings WHERE id = 1")
    suspend fun getParentSettingsOnce(): ParentSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertParentSettings(settings: ParentSettingsEntity)

    // Daily Routine
    @Query("SELECT * FROM routine_activities ORDER BY sortOrder ASC, id ASC")
    fun observeRoutineActivities(): Flow<List<RoutineActivityEntity>>

    @Query("SELECT COUNT(*) FROM routine_activities")
    suspend fun getRoutineCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineActivity(activity: RoutineActivityEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineActivities(activities: List<RoutineActivityEntity>)

    @Update
    suspend fun updateRoutineActivity(activity: RoutineActivityEntity)

    @Query("UPDATE routine_activities SET isCompleted = :completed WHERE id = :id")
    suspend fun setRoutineCompleted(id: Int, completed: Boolean)

    @Query("UPDATE routine_activities SET isCompleted = 0")
    suspend fun resetAllRoutineCompletion()

    @Query("DELETE FROM routine_activities WHERE id = :id")
    suspend fun deleteRoutineActivity(id: Int)

    @Query("DELETE FROM routine_activities")
    suspend fun clearAllRoutines()

    // Change Alerts
    @Query("SELECT * FROM change_alerts ORDER BY isActive DESC, createdAt DESC")
    fun observeChangeAlerts(): Flow<List<ChangeAlertEntity>>

    @Query("SELECT COUNT(*) FROM change_alerts")
    suspend fun getChangeAlertCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChangeAlert(alert: ChangeAlertEntity)

    @Update
    suspend fun updateChangeAlert(alert: ChangeAlertEntity)

    @Query("UPDATE change_alerts SET isActive = :active WHERE id = :id")
    suspend fun setChangeAlertActive(id: Int, active: Boolean)

    @Query("DELETE FROM change_alerts WHERE id = :id")
    suspend fun deleteChangeAlert(id: Int)

    @Query("DELETE FROM change_alerts")
    suspend fun clearAllChangeAlerts()

    // Custom Vocabulary & School Connect
    @Query("SELECT * FROM custom_vocabulary ORDER BY id DESC")
    fun observeCustomVocab(): Flow<List<CustomVocabEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomVocab(item: CustomVocabEntity): Long

    @Update
    suspend fun updateCustomVocab(item: CustomVocabEntity)

    @Query("DELETE FROM custom_vocabulary WHERE id = :id")
    suspend fun deleteCustomVocab(id: Int)

    @Query("DELETE FROM custom_vocabulary")
    suspend fun clearAllCustomVocab()

    // My World Personal Photo Cards
    @Query("SELECT * FROM my_world_cards ORDER BY createdAt DESC")
    fun observeMyWorldCards(): Flow<List<MyWorldCardEntity>>

    @Query("SELECT * FROM my_world_cards")
    suspend fun getAllMyWorldCardsOnce(): List<MyWorldCardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMyWorldCard(card: MyWorldCardEntity)

    @Update
    suspend fun updateMyWorldCard(card: MyWorldCardEntity)

    @Delete
    suspend fun deleteMyWorldCard(card: MyWorldCardEntity)

    @Query("DELETE FROM my_world_cards")
    suspend fun clearAllMyWorldCards()

    // Favorite Sentences
    @Query("SELECT * FROM favorite_sentences ORDER BY createdAt DESC")
    fun observeFavoriteSentences(): Flow<List<FavoriteSentenceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteSentence(sentence: FavoriteSentenceEntity)

    @Query("DELETE FROM favorite_sentences WHERE id = :id")
    suspend fun deleteFavoriteSentence(id: Int)

    @Query("DELETE FROM favorite_sentences")
    suspend fun clearAllFavoriteSentences()

    // Emergency Contacts
    @Query("SELECT * FROM emergency_contacts ORDER BY primaryContact DESC, createdAt ASC")
    fun observeEmergencyContacts(): Flow<List<EmergencyContactEntity>>

    @Query("SELECT * FROM emergency_contacts ORDER BY primaryContact DESC, createdAt ASC")
    suspend fun getEmergencyContactsOnce(): List<EmergencyContactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmergencyContact(contact: EmergencyContactEntity): Long

    @Query("UPDATE emergency_contacts SET primaryContact = 0")
    suspend fun clearPrimaryContacts()

    @Query("DELETE FROM emergency_contacts WHERE id = :id")
    suspend fun deleteEmergencyContact(id: Int)

    @Query("DELETE FROM emergency_contacts")
    suspend fun clearAllEmergencyContacts()

    // SMS Logs
    @Query("SELECT * FROM sms_logs ORDER BY createdAt DESC")
    fun observeSmsLogs(): Flow<List<SmsLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSmsLog(log: SmsLogEntity): Long

    @Query("DELETE FROM sms_logs")
    suspend fun clearAllSmsLogs()

    // Symbol Auto-SMS Rules
    @Query("SELECT * FROM symbol_sms_rules ORDER BY symbolLabel ASC")
    fun observeSymbolSmsRules(): Flow<List<SymbolSmsRuleEntity>>

    @Query("SELECT COUNT(*) FROM symbol_sms_rules")
    suspend fun getSymbolSmsRuleCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSymbolSmsRule(rule: SymbolSmsRuleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSymbolSmsRules(rules: List<SymbolSmsRuleEntity>)

    @Query("DELETE FROM symbol_sms_rules")
    suspend fun clearAllSymbolSmsRules()

    // Category Auto-SMS Rules
    @Query("SELECT * FROM category_sms_rules")
    fun observeCategorySmsRules(): Flow<List<CategorySmsRuleEntity>>

    @Query("SELECT COUNT(*) FROM category_sms_rules")
    suspend fun getCategorySmsRuleCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategorySmsRule(rule: CategorySmsRuleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategorySmsRules(rules: List<CategorySmsRuleEntity>)

    @Query("DELETE FROM category_sms_rules")
    suspend fun clearAllCategorySmsRules()

    // Sound Monitor Alerts
    @Query("SELECT * FROM sound_alerts ORDER BY createdAt DESC")
    fun observeSoundAlerts(): Flow<List<SoundAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSoundAlert(alert: SoundAlertEntity): Long

    @Query("DELETE FROM sound_alerts")
    suspend fun clearSoundAlerts()

    // Survey Submissions
    @Query("SELECT * FROM survey_submissions ORDER BY createdAt DESC")
    fun observeSurveySubmissions(): Flow<List<SurveySubmissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurveySubmission(submission: SurveySubmissionEntity): Long

    // Feedback Submissions
    @Query("SELECT * FROM feedback_items ORDER BY createdAt DESC")
    fun observeFeedbackItems(): Flow<List<FeedbackItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedbackItem(item: FeedbackItemEntity): Long

    // Guide Video Attachments
    @Query("SELECT * FROM guide_video_attachments")
    fun observeGuideVideoAttachments(): Flow<List<GuideVideoAttachmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGuideVideoAttachment(attachment: GuideVideoAttachmentEntity)

    @Query("DELETE FROM guide_video_attachments WHERE topicId = :topicId")
    suspend fun deleteGuideVideoAttachment(topicId: String)

    // External Buzzer Rules & Alert History
    @Query("SELECT * FROM symbol_buzzer_rules ORDER BY symbolLabel ASC")
    fun observeSymbolBuzzerRules(): Flow<List<SymbolBuzzerRuleEntity>>

    @Query("SELECT * FROM symbol_buzzer_rules WHERE symbolId = :symbolId LIMIT 1")
    suspend fun getSymbolBuzzerRuleOnce(symbolId: String): SymbolBuzzerRuleEntity?

    @Query("SELECT COUNT(*) FROM symbol_buzzer_rules")
    suspend fun getSymbolBuzzerRuleCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSymbolBuzzerRule(rule: SymbolBuzzerRuleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSymbolBuzzerRules(rules: List<SymbolBuzzerRuleEntity>)

    @Query("DELETE FROM symbol_buzzer_rules")
    suspend fun clearAllSymbolBuzzerRules()

    @Query("SELECT * FROM category_buzzer_rules")
    fun observeCategoryBuzzerRules(): Flow<List<CategoryBuzzerRuleEntity>>

    @Query("SELECT COUNT(*) FROM category_buzzer_rules")
    suspend fun getCategoryBuzzerRuleCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategoryBuzzerRule(rule: CategoryBuzzerRuleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategoryBuzzerRules(rules: List<CategoryBuzzerRuleEntity>)

    @Query("DELETE FROM category_buzzer_rules")
    suspend fun clearAllCategoryBuzzerRules()

    @Query("SELECT * FROM buzzer_alert_logs ORDER BY createdAt DESC")
    fun observeBuzzerAlertLogs(): Flow<List<BuzzerAlertLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuzzerAlertLog(log: BuzzerAlertLogEntity): Long

    @Query("DELETE FROM buzzer_alert_logs")
    suspend fun clearBuzzerAlertLogs()

    // Saved External Devices
    @Query("SELECT * FROM saved_external_devices ORDER BY isPreferredTarget DESC, lastConnectedAt DESC, name ASC")
    fun observeSavedExternalDevices(): Flow<List<SavedExternalDeviceEntity>>

    @Query("SELECT * FROM saved_external_devices")
    suspend fun getSavedExternalDevicesOnce(): List<SavedExternalDeviceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedExternalDevice(device: SavedExternalDeviceEntity)

    @Query("UPDATE saved_external_devices SET isPreferredTarget = 0")
    suspend fun clearPreferredExternalTargets()

    @Query("DELETE FROM saved_external_devices WHERE address = :address")
    suspend fun deleteSavedExternalDevice(address: String)

    @Query("DELETE FROM saved_external_devices")
    suspend fun clearSavedExternalDevices()

    // Music Centre Tracks
    @Query("SELECT * FROM music_tracks ORDER BY isFavorite DESC, lastPlayedAt DESC, createdAt ASC")
    fun observeMusicTracks(): Flow<List<MusicTrackEntity>>

    @Query("SELECT * FROM music_tracks")
    suspend fun getMusicTracksOnce(): List<MusicTrackEntity>

    @Query("SELECT COUNT(*) FROM music_tracks")
    suspend fun getMusicTrackCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMusicTrack(track: MusicTrackEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMusicTracks(tracks: List<MusicTrackEntity>)

    @Query("DELETE FROM music_tracks WHERE id = :id")
    suspend fun deleteMusicTrack(id: String)

    @Query("DELETE FROM music_tracks")
    suspend fun clearMusicTracks()

    // Music Centre Playlists
    @Query("SELECT * FROM music_playlists ORDER BY id ASC")
    fun observeMusicPlaylists(): Flow<List<MusicPlaylistEntity>>

    @Query("SELECT COUNT(*) FROM music_playlists")
    suspend fun getMusicPlaylistCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMusicPlaylist(playlist: MusicPlaylistEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMusicPlaylists(playlists: List<MusicPlaylistEntity>)

    @Query("DELETE FROM music_playlists WHERE id = :id")
    suspend fun deleteMusicPlaylist(id: Int)

    @Query("DELETE FROM music_playlists")
    suspend fun clearMusicPlaylists()

    // Spotify Parent-Approved Links
    @Query("SELECT * FROM spotify_links ORDER BY isFavorite DESC, lastPlayedAt DESC, createdAt ASC")
    fun observeSpotifyLinks(): Flow<List<SpotifyLinkEntity>>

    @Query("SELECT * FROM spotify_links WHERE id = :id LIMIT 1")
    suspend fun getSpotifyLinkById(id: String): SpotifyLinkEntity?

    @Query("UPDATE spotify_links SET isFavorite = CASE WHEN isFavorite = 1 THEN 0 ELSE 1 END WHERE id = :id")
    suspend fun toggleSpotifyFavoriteAtomic(id: String)

    @Query("UPDATE spotify_links SET playCount = playCount + 1, lastPlayedAt = :playedAtMs WHERE id = :id")
    suspend fun markSpotifyPlayedAtomic(id: String, playedAtMs: Long)

    @Query("SELECT COUNT(*) FROM spotify_links")
    suspend fun getSpotifyLinkCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSpotifyLink(link: SpotifyLinkEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSpotifyLinks(links: List<SpotifyLinkEntity>)

    @Query("DELETE FROM spotify_links WHERE id = :id")
    suspend fun deleteSpotifyLink(id: String)

    @Query("DELETE FROM spotify_links")
    suspend fun clearSpotifyLinks()
}
