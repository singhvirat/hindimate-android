package com.hindimate.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration

@Database(
    entities = [TranslationHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HindiMateDatabase : RoomDatabase() {
    abstract fun translationHistoryDao(): TranslationHistoryDao

    companion object {
        const val DATABASE_NAME = "hindimate.db"

        /**
         * Explicit migration registry so future schema versions preserve user history
         * cleanly without destructive drops.
         */
        val ALL_MIGRATIONS: Array<Migration> = emptyArray()
    }
}
