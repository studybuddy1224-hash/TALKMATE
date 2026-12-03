package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ChangeAlertEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.CustomVocabEntity
import com.example.data.local.MyWorldCardEntity
import com.example.data.local.PhotoStorageHelper
import com.example.data.local.TalkMateDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.CommunicationContext
import com.example.data.model.MyWorldCategory
import com.example.data.model.SentenceCategory
import com.example.data.model.TalkMateCatalog
import com.example.data.repository.TalkMateRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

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
    fun `read string from context`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("TalkMate", appName)
    }

    @Test
    fun `default seeding populates all 9 routine activities and default settings`() = runTest {
        repository.ensureDefaultsSeeded()
        val routines = repository.routineActivities.first()
        val settings = repository.parentSettings.first()
        assertEquals(9, routines.size)
        assertEquals("Wake Up", routines.first().titleEn)
        assertEquals("Sleep", routines.last().titleEn)
        assertEquals("1234", settings.parentPin)
        assertEquals(AppLanguage.ENGLISH, settings.language)
    }

    @Test
    fun `catalog contains all required needs feelings and help phrases in EN TE HI`() {
        assertEquals(11, TalkMateCatalog.coreNeedsCards.size)
        assertEquals(9, TalkMateCatalog.feelingsCards.size)
        assertEquals(6, TalkMateCatalog.helpCards.size)

        TalkMateCatalog.coreNeedsCards.forEach { card ->
            assertTrue(card.spokenText.get(AppLanguage.ENGLISH).isNotBlank())
            assertTrue(card.spokenText.get(AppLanguage.TELUGU).isNotBlank())
            assertTrue(card.spokenText.get(AppLanguage.HINDI).isNotBlank())
        }

        CommunicationContext.entries.forEach { ctx ->
            assertTrue(TalkMateCatalog.contextCards(ctx).isNotEmpty())
        }

        SentenceCategory.entries.forEach { cat ->
            assertTrue(TalkMateCatalog.sentenceWords.any { it.category == cat })
        }
    }

    @Test
    fun `profile routine custom vocab my world and change alert persist cleanly`() = runTest {
        repository.ensureDefaultsSeeded()

        repository.saveChildProfile(ChildProfileEntity(name = "Aarav", age = "6"))
        assertEquals("Aarav", repository.childProfile.first().name)

        repository.addMyWorldCard(
            MyWorldCardEntity(
                title = "Amma",
                spokenMessageEn = "I want Amma",
                categoryKey = MyWorldCategory.FAMILY.key
            )
        )
        assertEquals(1, repository.myWorldCards.first().size)

        repository.addCustomVocab(
            CustomVocabEntity(
                labelEn = "Quiet Headphones",
                spokenEn = "I need my quiet headphones",
                sectionType = "CONTEXT",
                subCategory = CommunicationContext.SCHOOL.key
            )
        )
        assertEquals(1, repository.customVocab.first().size)

        repository.saveFavoriteSentence("I WANT WATER", AppLanguage.ENGLISH.code)
        assertEquals("I WANT WATER", repository.favoriteSentences.first().first().sentenceText)

        repository.addChangeAlert(
            ChangeAlertEntity(
                title = "Bus Change",
                usualActivity = "School Bus",
                newActivity = "Dad Driving",
                timeLabel = "03:00 PM",
                reassuranceMessage = "Dad will wait near the gate.",
                isActive = true
            )
        )
        assertTrue(repository.changeAlerts.first().any { it.isActive && it.title == "Bus Change" })
    }
}
