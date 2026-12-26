package com.hindimate.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HindiMateDatabaseTest {

    private lateinit var db: HindiMateDatabase
    private lateinit var dao: TranslationHistoryDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, HindiMateDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.translationHistoryDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertSearchDeleteAndClearWorkCorrectly() = runTest {
        val id1 = dao.insert(
            TranslationHistoryEntity(
                sourceText = "Good morning",
                translatedText = "सुप्रभात",
                sourceLanguage = "en",
                targetLanguage = "hi",
                createdAt = 100L
            )
        )
        dao.insert(
            TranslationHistoryEntity(
                sourceText = "Dinner at 8",
                translatedText = "रात 8 बजे डिनर",
                sourceLanguage = "en",
                targetLanguage = "hi",
                createdAt = 200L
            )
        )

        assertEquals(2, dao.observeCount().first())
        val recent = dao.observeRecent(1).first()
        assertEquals("Dinner at 8", recent.first().sourceText)

        val searchResults = dao.search("morning").first()
        assertEquals(1, searchResults.size)

        dao.deleteById(id1)
        assertEquals(1, dao.observeCount().first())

        dao.clearAll()
        assertEquals(0, dao.observeCount().first())
    }
}
