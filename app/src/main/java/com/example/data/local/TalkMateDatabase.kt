package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChildProfileEntity::class,
        ParentSettingsEntity::class,
        RoutineActivityEntity::class,
        ChangeAlertEntity::class,
        CustomVocabEntity::class,
        MyWorldCardEntity::class,
        FavoriteSentenceEntity::class,
        EmergencyContactEntity::class,
        SmsLogEntity::class,
        SoundAlertEntity::class,
        SurveySubmissionEntity::class,
        FeedbackItemEntity::class,
        GuideVideoAttachmentEntity::class,
        SymbolSmsRuleEntity::class,
        CategorySmsRuleEntity::class,
        SymbolBuzzerRuleEntity::class,
        CategoryBuzzerRuleEntity::class,
        BuzzerAlertLogEntity::class,
        SavedExternalDeviceEntity::class,
        MusicTrackEntity::class,
        MusicPlaylistEntity::class,
        SpotifyLinkEntity::class
    ],
    version = 9,
    exportSchema = false
)
abstract class TalkMateDatabase : RoomDatabase() {
    abstract fun talkMateDao(): TalkMateDao

    companion object {
        @Volatile
        private var INSTANCE: TalkMateDatabase? = null

        fun getInstance(context: Context): TalkMateDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TalkMateDatabase::class.java,
                    "talkmate_local.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
